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
    private static final Object FACTORY_LOCK = new Object();
    private static volatile EntityManagerFactory factory;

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
                EntityManagerFactory created = overrides.isEmpty()
                        ? Persistence.createEntityManagerFactory(puName)
                        : Persistence.createEntityManagerFactory(puName, overrides);
                factory = created;
                return created;
            } catch (Throwable ex) {
                LOGGER.log(Level.SEVERE, "Khởi tạo EntityManagerFactory thất bại (sẽ tự thử lại ở request tiếp theo).", ex);
                throw new IllegalStateException("Không thể kết nối cơ sở dữ liệu. Vui lòng thử lại sau.", ex);
            }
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
