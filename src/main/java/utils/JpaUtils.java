package utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.net.UnknownHostException;
import java.sql.SQLTransientConnectionException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Lớp tiện ích quản lý kết nối và cung cấp EntityManager cho dự án sử dụng JPA / Hibernate.
 * Hỗ trợ lazy-init có retry và tự động chuyển dự phòng từ Supabase IPv4 Pooler sang IPv6 Direct (:5432).
 */
public class JpaUtils {
    private static final Logger LOGGER = Logger.getLogger(JpaUtils.class.getName());
    private static final String DEFAULT_PERSISTENCE_UNIT_NAME = "CoffeeShopPU";
    private static final String PERSISTENCE_XML_PATH = "META-INF/persistence.xml";
    private static final String JDBC_POSTGRES_PREFIX = "jdbc:postgresql://";
    private static final String SUPABASE_POOLER_SUFFIX = ".pooler.supabase.com";
    private static final String POSTGRES_USER_PREFIX = "postgres.";
    private static final Pattern PROJECT_REF_PATTERN = Pattern.compile("^[a-z0-9-]{1,63}$");
    private static final Pattern SAFE_DB_PATH_PATTERN = Pattern.compile("^/[A-Za-z0-9_-]+$");
    private static final int POOLER_PROBE_TIMEOUT_MS = 2500;
    private static final int MAX_CAUSE_DEPTH = 20;
    private static final long RESET_COOLDOWN_MS = 30_000L;

    private static final Object FACTORY_LOCK = new Object();
    private static volatile EntityManagerFactory factory;
    private static volatile long lastResetAtMs = 0L;

    private static EntityManagerFactory getOrInitFactory() {
        EntityManagerFactory current = factory;
        if (current != null && current.isOpen()) {
            return current;
        }
        synchronized (FACTORY_LOCK) {
            if (factory != null && factory.isOpen()) {
                return factory;
            }
            try {
                String puName = resolveConfig("JPA_PU_NAME");
                if (puName == null) {
                    puName = DEFAULT_PERSISTENCE_UNIT_NAME;
                }
                Map<String, Object> overrides = buildConnectionOverrides();
                EntityManagerFactory created;
                if (overrides.isEmpty()) {
                    created = createFactoryWithSupabaseFallback(puName);
                } else {
                    created = Persistence.createEntityManagerFactory(puName, overrides);
                }
                factory = created;
                return created;
            } catch (Throwable ex) {
                LOGGER.log(Level.SEVERE, "Khởi tạo EntityManagerFactory thất bại (sẽ tự thử lại ở request tiếp theo).", ex);
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu. Vui lòng thử lại sau.", ex);
            }
        }
    }

    private static EntityManagerFactory createFactoryWithSupabaseFallback(String puName) {
        String[] urlAndUser = readPersistenceUrlAndUser(puName);
        Map<String, Object> fallback = buildSupabaseIpv6Fallback(urlAndUser[0], urlAndUser[1]);
        if (fallback.isEmpty()) {
            return Persistence.createEntityManagerFactory(puName);
        }

        String[] hostPort = extractHostAndPort(urlAndUser[0]);
        if (hostPort != null && !isTcpReachable(hostPort[0], Integer.parseInt(hostPort[1]), POOLER_PROBE_TIMEOUT_MS)) {
            LOGGER.log(Level.WARNING, "Pooler IPv4 không khả dụng, tự động chuyển sang kết nối trực tiếp IPv6 (:5432).");
            return Persistence.createEntityManagerFactory(puName, fallback);
        }

        try {
            return Persistence.createEntityManagerFactory(puName);
        } catch (Throwable primaryEx) {
            if (isNetworkFailure(primaryEx)) {
                LOGGER.log(Level.WARNING, "Kết nối Pooler IPv4 gặp lỗi mạng, tự động chuyển sang kết nối trực tiếp IPv6 (:5432).");
                return Persistence.createEntityManagerFactory(puName, fallback);
            }
            throw primaryEx;
        }
    }

    static Map<String, Object> buildSupabaseIpv6Fallback(String url, String user) {
        if (url == null || user == null) {
            return Collections.emptyMap();
        }
        String trimmedUrl = url.trim();
        String trimmedUser = user.trim();
        if (!trimmedUrl.toLowerCase(Locale.ROOT).startsWith(JDBC_POSTGRES_PREFIX)
                || !trimmedUser.startsWith(POSTGRES_USER_PREFIX)) {
            return Collections.emptyMap();
        }

        String projectRef = trimmedUser.substring(POSTGRES_USER_PREFIX.length());
        if (!PROJECT_REF_PATTERN.matcher(projectRef).matches()) {
            return Collections.emptyMap();
        }

        URI uri;
        try {
            uri = URI.create(trimmedUrl.substring("jdbc:".length()));
        } catch (IllegalArgumentException e) {
            return Collections.emptyMap();
        }

        String host = uri.getHost();
        if (host == null || !host.toLowerCase(Locale.ROOT).endsWith(SUPABASE_POOLER_SUFFIX)) {
            return Collections.emptyMap();
        }

        String rawPath = uri.getPath();
        String dbPath = (rawPath != null && SAFE_DB_PATH_PATTERN.matcher(rawPath).matches())
                ? rawPath
                : "/postgres";

        String directUrl = JDBC_POSTGRES_PREFIX + "db." + projectRef + ".supabase.co:5432" + dbPath + "?sslmode=require";
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("jakarta.persistence.jdbc.url", directUrl);
        fallback.put("jakarta.persistence.jdbc.user", "postgres");
        return fallback;
    }

    static boolean isNetworkFailure(Throwable t) {
        Throwable current = t;
        int depth = 0;
        while (current != null && depth < MAX_CAUSE_DEPTH) {
            if (current instanceof UnknownHostException
                    || current instanceof SocketException
                    || current instanceof ConnectException
                    || current instanceof NoRouteToHostException
                    || current instanceof SocketTimeoutException
                    || current instanceof SQLTransientConnectionException) {
                return true;
            }
            String msg = current.getMessage();
            if (msg != null && (msg.contains("This connection has been closed")
                    || msg.contains("Connection reset")
                    || msg.contains("Connect timed out")
                    || msg.contains("An I/O error occurred while sending to the backend"))) {
                return true;
            }
            Throwable next = current.getCause();
            if (next == current) {
                break;
            }
            current = next;
            depth++;
        }
        return false;
    }

    /**
     * Giải phóng EntityManagerFactory hiện tại khi phát hiện lỗi mạng/pool chết trong runtime
     * (có cooldown 30 giây chống đóng pool liên tục khi nhiều request lỗi đồng thời).
     */
    public static boolean resetFactoryOnNetworkFailure(Throwable ex) {
        if (!isNetworkFailure(ex)) {
            return false;
        }
        synchronized (FACTORY_LOCK) {
            long now = System.currentTimeMillis();
            if (lastResetAtMs > 0L && (now - lastResetAtMs) < RESET_COOLDOWN_MS) {
                return false;
            }
            lastResetAtMs = now;
            EntityManagerFactory oldFactory = factory;
            factory = null;
            if (oldFactory != null && oldFactory.isOpen()) {
                try {
                    oldFactory.close();
                } catch (Throwable ignored) {
                    // Đảm bảo không làm che khuất lỗi gốc khi đóng pool cũ đã mất kết nối
                }
            }
            LOGGER.log(Level.WARNING,
                    "Phát hiện lỗi mạng DB, đã giải phóng EntityManagerFactory để tự động kết nối lại ở request kế tiếp.");
            return true;
        }
    }

    static String[] readPersistenceUrlAndUser(String puName) {
        String[] result = new String[]{null, null};
        if (puName == null || puName.trim().isEmpty()) {
            return result;
        }
        String targetPu = puName.trim();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = JpaUtils.class.getClassLoader();
        }
        if (cl == null) {
            return result;
        }

        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            dbf.setXIncludeAware(false);
            dbf.setExpandEntityReferences(false);

            Enumeration<URL> resources = cl.getResources(PERSISTENCE_XML_PATH);
            while (resources.hasMoreElements()) {
                URL resourceUrl = resources.nextElement();
                try (InputStream is = resourceUrl.openStream()) {
                    Document doc = dbf.newDocumentBuilder().parse(is);
                    NodeList units = doc.getElementsByTagName("persistence-unit");
                    for (int i = 0; i < units.getLength(); i++) {
                        Element unit = (Element) units.item(i);
                        if (!targetPu.equals(unit.getAttribute("name"))) {
                            continue;
                        }
                        String url = null;
                        String user = null;
                        NodeList props = unit.getElementsByTagName("property");
                        for (int j = 0; j < props.getLength(); j++) {
                            Element prop = (Element) props.item(j);
                            String name = prop.getAttribute("name");
                            if ("jakarta.persistence.jdbc.url".equals(name)
                                    || "javax.persistence.jdbc.url".equals(name)) {
                                url = prop.getAttribute("value");
                            } else if ("jakarta.persistence.jdbc.user".equals(name)
                                    || "javax.persistence.jdbc.user".equals(name)) {
                                user = prop.getAttribute("value");
                            }
                        }
                        return new String[]{url, user};
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Không thể đọc cấu hình kết nối từ persistence.xml cho PU: " + targetPu);
        }
        return result;
    }

    static boolean isTcpReachable(String host, int port, int timeoutMs) {
        if (host == null || host.trim().isEmpty() || port <= 0 || port > 65535 || timeoutMs <= 0) {
            return false;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.trim(), port), timeoutMs);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static String[] extractHostAndPort(String jdbcUrl) {
        if (jdbcUrl == null || !jdbcUrl.trim().toLowerCase(Locale.ROOT).startsWith("jdbc:")) {
            return null;
        }
        try {
            URI uri = URI.create(jdbcUrl.trim().substring("jdbc:".length()));
            String host = uri.getHost();
            if (host == null || host.isEmpty()) {
                return null;
            }
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            return new String[]{host, String.valueOf(port)};
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Map<String, Object> buildConnectionOverrides() {
        Map<String, Object> overrides = new HashMap<>();
        String dbUrl = resolveConfig("DB_URL");
        String dbUser = resolveConfig("DB_USER");
        String dbPassword = resolveConfig("DB_PASSWORD");

        if (dbUrl != null) {
            overrides.put("jakarta.persistence.jdbc.url", dbUrl);
        }
        if (dbUser != null) {
            overrides.put("jakarta.persistence.jdbc.user", dbUser);
        }
        if (dbPassword != null) {
            overrides.put("jakarta.persistence.jdbc.password", dbPassword);
        }
        return overrides;
    }

    private static String resolveConfig(String key) {
        String value = System.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(key);
        }
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }

    /**
     * Tạo và trả về một EntityManager mới.
     * Cần đóng (close) EntityManager sau khi hoàn thành phiên làm việc với Database để giải phóng tài nguyên.
     *
     * @return EntityManager đối tượng dùng để thực hiện các thao tác CRUD.
     */
    public static EntityManager getEntityManager() {
        return getOrInitFactory().createEntityManager();
    }

    /**
     * Giải phóng tài nguyên của EntityManagerFactory khi đóng ứng dụng.
     */
    public static void shutdown() {
        synchronized (FACTORY_LOCK) {
            if (factory != null && factory.isOpen()) {
                factory.close();
            }
            factory = null;
        }
    }
}
