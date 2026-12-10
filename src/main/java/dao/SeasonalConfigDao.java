package dao;

import entity.SeasonalConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import utils.JpaUtils;
import utils.MenuCache;

import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO quản lý cấu hình Menu Theo Mùa / Sự Kiện (CauHinhMua).
 */
public class SeasonalConfigDao {

    private static final Logger LOGGER = Logger.getLogger(SeasonalConfigDao.class.getName());

    public SeasonalConfig getActiveConfig() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            SeasonalConfig cfg = em.find(SeasonalConfig.class, SeasonalConfig.ACTIVE_KEY);
            if (cfg == null) {
                cfg = new SeasonalConfig(
                        SeasonalConfig.ACTIVE_KEY,
                        "Menu Ngon Theo Mùa & Sự Kiện",
                        "Tuyển chọn các món nước theo mùa và combo ưu đãi nổi bật.",
                        true
                );
            }
            return cfg;
        } finally {
            em.close();
        }
    }

    public SeasonalConfig saveActiveConfig(String tieuDeSuKien, String moTaSuKien, boolean dangBat) {
        String title = (tieuDeSuKien != null && !tieuDeSuKien.trim().isEmpty())
                ? tieuDeSuKien.trim()
                : "Menu Ngon Theo Mùa & Sự Kiện";
        if (title.length() > 120) {
            title = title.substring(0, 120);
        }
        String desc = (moTaSuKien != null && !moTaSuKien.trim().isEmpty())
                ? moTaSuKien.trim()
                : null;
        if (desc != null && desc.length() > 255) {
            desc = desc.substring(0, 255);
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            SeasonalConfig cfg = em.find(SeasonalConfig.class, SeasonalConfig.ACTIVE_KEY);
            if (cfg == null) {
                cfg = new SeasonalConfig(SeasonalConfig.ACTIVE_KEY, title, desc, dangBat);
                em.persist(cfg);
            } else {
                cfg.setTieuDeSuKien(title);
                cfg.setMoTaSuKien(desc);
                cfg.setDangBat(dangBat);
                cfg.setNgayCapNhat(new Date());
                cfg = em.merge(cfg);
            }
            tx.commit();
            MenuCache.invalidateMenu();
            return cfg;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi lưu cấu hình menu theo mùa.", e);
            throw new RuntimeException("Lỗi lưu cấu hình menu theo mùa.", e);
        } finally {
            em.close();
        }
    }
}
