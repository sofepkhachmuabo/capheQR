package utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp tiện ích quản lý kết nối và cung cấp EntityManager cho dự án sử dụng JPA / Hibernate.
 */
public class JpaUtils {
    private static final Logger LOGGER = Logger.getLogger(JpaUtils.class.getName());
    private static final String DEFAULT_PERSISTENCE_UNIT_NAME = "CoffeeShopPU";
    private static final EntityManagerFactory factory;

    static {
        try {
            String puName = resolveConfig("JPA_PU_NAME");
            if (puName == null) {
                puName = DEFAULT_PERSISTENCE_UNIT_NAME;
            }
            Map<String, Object> overrides = buildConnectionOverrides();
            if (overrides.isEmpty()) {
                factory = Persistence.createEntityManagerFactory(puName);
            } else {
                factory = Persistence.createEntityManagerFactory(puName, overrides);
            }
        } catch (Throwable ex) {
            LOGGER.log(Level.SEVERE, "Khởi tạo EntityManagerFactory thất bại.", ex);
            throw new ExceptionInInitializerError(ex);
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
        if (factory == null || !factory.isOpen()) {
            throw new IllegalStateException("EntityManagerFactory chưa sẵn sàng hoặc đã đóng.");
        }
        return factory.createEntityManager();
    }

    /**
     * Giải phóng tài nguyên của EntityManagerFactory khi đóng ứng dụng.
     */
    public static void shutdown() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
