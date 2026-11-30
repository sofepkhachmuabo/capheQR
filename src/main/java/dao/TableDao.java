package dao;

import entity.Table;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;

import java.util.List;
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
            }
            tx.commit();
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
}
