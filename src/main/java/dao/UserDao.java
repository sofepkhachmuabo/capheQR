package dao;

import entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;
import utils.PageResult;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO thực hiện các thao tác CRUD trên bảng NguoiDung (Người dùng / Tài khoản nhân viên).
 */
public class UserDao {

    private static final Logger LOGGER = Logger.getLogger(UserDao.class.getName());
    private static final Set<String> ALLOWED_STATUSES = Set.of("HoatDong", "Khoa");

    /**
     * Tìm kiếm nhân viên kết hợp theo Tên, Email, Trạng thái và phân trang an toàn phía DB.
     */
    public PageResult<User> searchEmployees(String name, String email, String status, int page, int pageSize) {
        int safeSize = PageResult.normalizePageSize(pageSize);
        int requestedPage = PageResult.normalizePage(page);
        String namePattern = PageResult.toLikePattern(name);
        String emailPattern = PageResult.toLikePattern(email);
        String safeStatus = PageResult.normalizeWhitelistedValue(status, ALLOWED_STATUSES);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();
        if (namePattern != null) {
            where.append(" AND LOWER(u.hoTen) LIKE :namePattern ESCAPE '!'");
            params.put("namePattern", namePattern);
        }
        if (emailPattern != null) {
            where.append(" AND LOWER(u.email) LIKE :emailPattern ESCAPE '!'");
            params.put("emailPattern", emailPattern);
        }
        if (safeStatus != null) {
            where.append(" AND u.trangThai = :status");
            params.put("status", safeStatus);
        }

        EntityManager em = JpaUtils.getEntityManager();
        try {
            TypedQuery<Long> countQuery = em.createQuery("SELECT COUNT(u) FROM User u" + where, Long.class);
            params.forEach(countQuery::setParameter);
            long totalItems = countQuery.getSingleResult();

            if (totalItems == 0L) {
                return new PageResult<>(Collections.emptyList(), 1, safeSize, 0L);
            }

            int effectivePage = PageResult.clampPage(requestedPage, totalItems, safeSize);
            String dataJpql = "SELECT u FROM User u LEFT JOIN FETCH u.role" + where + " ORDER BY u.maNguoiDung ASC";
            TypedQuery<User> dataQuery = em.createQuery(dataJpql, User.class);
            params.forEach(dataQuery::setParameter);
            dataQuery.setFirstResult((effectivePage - 1) * safeSize);
            dataQuery.setMaxResults(safeSize);

            return new PageResult<>(dataQuery.getResultList(), effectivePage, safeSize, totalItems);
        } finally {
            em.close();
        }
    }

    /**
     * Lấy danh sách toàn bộ người dùng.
     * 
     * @return List<User>
     */
    public List<User> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT u FROM User u LEFT JOIN FETCH u.role";
            TypedQuery<User> query = em.createQuery(jpql, User.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Tìm người dùng theo mã định danh.
     * 
     * @param id Mã người dùng
     * @return User
     */
    public User findById(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            return em.find(User.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Tìm người dùng theo Email.
     * 
     * @param email Email đăng nhập
     * @return User hoặc null nếu không tìm thấy
     */
    public User findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT u FROM User u LEFT JOIN FETCH u.role WHERE u.email = :email";
            TypedQuery<User> query = em.createQuery(jpql, User.class);
            query.setParameter("email", email.trim());
            List<User> list = query.getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Thêm mới một người dùng vào cơ sở dữ liệu.
     * 
     * @param user Đối tượng người dùng cần thêm
     * @return User đối tượng sau khi lưu
     */
    public User create(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Đối tượng người dùng không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(user);
            tx.commit();
            return user;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi thêm người dùng.", e);
            throw new RuntimeException("Lỗi khi thêm người dùng.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Cập nhật thông tin người dùng.
     * 
     * @param user Đối tượng người dùng chứa thông tin mới
     * @return User đối tượng sau khi cập nhật
     */
    public User update(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Đối tượng người dùng không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User updated = em.merge(user);
            tx.commit();
            return updated;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi cập nhật người dùng.", e);
            throw new RuntimeException("Lỗi khi cập nhật người dùng.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Xóa người dùng theo mã định danh.
     * 
     * @param id Mã người dùng cần xóa
     */
    public void delete(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = em.find(User.class, id);
            if (user != null) {
                em.remove(user);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            LOGGER.log(Level.SEVERE, "Lỗi khi xóa người dùng id=" + id, e);
            throw new RuntimeException("Lỗi khi xóa người dùng.", e);
        } finally {
            em.close();
        }
    }
}
