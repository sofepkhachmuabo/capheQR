package dao;

import entity.Table;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import org.hibernate.Session;
import utils.JpaUtils;
import utils.MenuCache;

import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO thực hiện các truy vấn trên bảng Ban (Bàn ăn / Bàn nước).
 */
public class TableDao {

    private static final Logger LOGGER = Logger.getLogger(TableDao.class.getName());

    /**
     * Lấy toàn bộ danh sách bàn.
     * 
     * @return List<Table>
     */
    public List<Table> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT t FROM Table t ORDER BY t.maBan ASC";
            TypedQuery<Table> query = em.createQuery(jpql, Table.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm bàn dựa trên mã Code QR.
     * 
     * @param qrCode Mã Code QR của bàn (Ví dụ: TABLE_01)
     * @return Table đối tượng bàn tìm thấy hoặc null nếu không tồn tại
     */
    public Table findByQR(String qrCode) {
        if (qrCode == null || qrCode.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT t FROM Table t WHERE t.maCodeQR = :qrCode";
            TypedQuery<Table> query = em.createQuery(jpql, Table.class);
            query.setParameter("qrCode", qrCode.trim());
            List<Table> list = query.getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Tìm bàn theo mã bàn (ID).
     * 
     * @param id Mã bàn
     * @return Table
     */
    public Table findById(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            return em.find(Table.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Tìm bàn theo tên bàn (Ví dụ: Bàn 01).
     */
    public Table findByTenBan(String tenBan) {
        if (tenBan == null || tenBan.trim().isEmpty()) return null;
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT t FROM Table t WHERE LOWER(t.tenBan) = LOWER(:tenBan)";
            TypedQuery<Table> query = em.createQuery(jpql, Table.class);
            query.setParameter("tenBan", tenBan.trim());
            List<Table> list = query.getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Định danh bàn linh hoạt theo ID số, mã QR hoặc tên bàn.
     */
    public Table resolve(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String trimmed = raw.trim();
        try {
            return findById(Integer.parseInt(trimmed));
        } catch (NumberFormatException ex) {
            Table t = findByQR(trimmed);
            return t != null ? t : findByTenBan(trimmed);
        }
    }

    /**
     * Thêm mới một bàn ăn.
     */
    public Table create(Table table) {
        if (table == null) {
            throw new IllegalArgumentException("Đối tượng bàn không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(table);
            tx.commit();
            MenuCache.invalidateTables();
            return table;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi thêm bàn mới.", e);
            throw new RuntimeException("Lỗi khi thêm bàn mới.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin bàn ăn.
     */
    public Table update(Table table) {
        if (table == null) {
            throw new IllegalArgumentException("Đối tượng bàn không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Table merged = em.merge(table);
            tx.commit();
            MenuCache.invalidateTables();
            return merged;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi cập nhật bàn.", e);
            throw new RuntimeException("Lỗi khi cập nhật bàn.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Xóa bàn ăn theo ID.
     */
    public void delete(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Table table = em.find(Table.class, id);
            if (table != null) {
                em.remove(table);
                em.flush();
                syncSequenceToMaxId(em);
            }
            tx.commit();
            MenuCache.invalidateTables();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi xóa bàn id=" + id, e);
            throw new RuntimeException("Lỗi khi xóa bàn.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Đồng bộ lại bộ đếm tự tăng (MaBan) về MAX(MaBan) sau khi xóa bàn.
     * - Xóa bàn ở cuối danh sách: sequence lùi về MAX(MaBan) để bàn tạo mới nhận đúng ID kế tiếp.
     * - Xóa bàn ở giữa danh sách: MAX(MaBan) giữ nguyên nên không tái sử dụng ID cũ tránh trùng QR.
     */
    private void syncSequenceToMaxId(EntityManager em) {
        try {
            String productName = em.unwrap(Session.class).doReturningWork(conn -> {
                String name = conn.getMetaData().getDatabaseProductName();
                return name != null ? name.toLowerCase(Locale.ROOT) : "";
            });

            if (productName.contains("postgresql")) {
                Object seqName = em.createNativeQuery("SELECT pg_get_serial_sequence('ban', 'maban')")
                        .getSingleResult();
                if (seqName != null && !seqName.toString().trim().isEmpty()) {
                    em.createNativeQuery(
                            "SELECT setval(pg_get_serial_sequence('ban', 'maban'), " +
                            "COALESCE((SELECT MAX(maban) FROM ban), 1), " +
                            "(SELECT COUNT(*) > 0 FROM ban))"
                    ).getSingleResult();
                }
            } else if (productName.contains("h2")) {
                Number maxObj = em.createQuery("SELECT COALESCE(MAX(t.maBan), 0) FROM Table t", Number.class)
                        .getSingleResult();
                long nextId = (maxObj != null ? maxObj.longValue() : 0L) + 1L;
                em.createNativeQuery("ALTER TABLE Ban ALTER COLUMN MaBan RESTART WITH " + nextId)
                        .executeUpdate();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Không thể đồng bộ sequence MaBan sau khi xóa bàn.", e);
        }
    }
}
