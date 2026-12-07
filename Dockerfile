# ==============================================================================
# Stage 1: Build WAR artifact with Maven & Eclipse Temurin JDK 25
# ==============================================================================
FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /app

# Cache Maven dependencies before copying application source
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

# Copy source code (real persistence.xml is excluded via .dockerignore)
COPY src ./src

# Fallback to template persistence.xml; runtime credentials are injected via env vars in JpaUtils
RUN test -f src/main/java/META-INF/persistence.xml \
    || cp src/main/java/META-INF/persistence.xml.example src/main/java/META-INF/persistence.xml \
    && mvn -B -DskipTests clean package

# ==============================================================================
# Stage 2: Production runtime with Apache Tomcat 11 + JDK 25
# ==============================================================================
FROM tomcat:11.0-jdk25-temurin

# Required runtime environment variables on Render.com / Railway (DO NOT hardcode secrets here):
#   - DB_URL                  (e.g. jdbc:postgresql://<host>:5432/<db>?sslmode=require)
#   - DB_USER                 (Database username)
#   - DB_PASSWORD             (Database password)
#   - PAYMENT_WEBHOOK_SECRET  (Optional: SePay webhook verification token)
#   - PORT                    (Automatically injected by Render/Railway; defaults to 8080)

ENV CATALINA_OPTS="-XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

# Install curl for container HEALTHCHECK and clean apt cache
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Remove default Tomcat webapps and deploy application as ROOT.war (served at /)
RUN rm -rf /usr/local/tomcat/webapps/* \
    && cp /usr/local/tomcat/conf/server.xml /usr/local/tomcat/conf/server.xml.orig
COPY --from=builder /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

# Create and switch to a non-root user for Tomcat runtime security
RUN groupadd -r tomcat \
    && useradd -r -g tomcat -d /usr/local/tomcat -s /sbin/nologin tomcat \
    && chown -R tomcat:tomcat /usr/local/tomcat

USER tomcat

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD sh -c 'curl -fsS "http://127.0.0.1:${PORT:-8080}/menu" >/dev/null || exit 1'

# Dynamically bind Tomcat HTTP connector to Render/Railway PORT before starting
CMD ["sh", "-c", "sed \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/g\" /usr/local/tomcat/conf/server.xml.orig > /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
