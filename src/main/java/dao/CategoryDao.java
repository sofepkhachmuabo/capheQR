package dao;

import entity.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;
import utils.MenuCache;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO thực hiện các thao tác CRUD trên bảng DanhMuc.
 */
public class CategoryDao {

    private static final Logger LOGGER = Logger.getLogger(CategoryDao.class.getName());

    public List<Category> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT c FROM Category c ORDER BY c.thuTu ASC, c.maDanhMuc ASC";
            TypedQuery<Category> query = em.createQuery(jpql, Category.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Category findById(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            return em.find(Category.class, id);
        } finally {
            em.close();
        }
    }

    public Category findByNameIgnoreCase(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT c FROM Category c WHERE LOWER(c.tenDanhMuc) = LOWER(:name)";
            List<Category> list = em.createQuery(jpql, Category.class)
                                    .setParameter("name", name.trim())
                                    .setMaxResults(1)
                                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public Category create(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Đối tượng danh mục không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(category);
            tx.commit();
            MenuCache.invalidateMenu();
            return category;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi thêm danh mục mới.", e);
            throw new RuntimeException("Lỗi thêm danh mục mới.", e);
        } finally {
            em.close();
        }
    }

    public Category update(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Đối tượng danh mục không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Category merged = em.merge(category);
            tx.commit();
            MenuCache.invalidateMenu();
            return merged;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật danh mục id=" + category.getMaDanhMuc(), e);
            throw new RuntimeException("Lỗi cập nhật danh mục.", e);
        } finally {
            em.close();
        }
    }

    public void delete(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Long drinkCount = em.createQuery(
                            "SELECT COUNT(d) FROM Drink d WHERE d.category.maDanhMuc = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (drinkCount != null && drinkCount > 0L) {
                throw new IllegalStateException("Không thể xóa danh mục đang chứa " + drinkCount + " sản phẩm.");
            }
            Category cat = em.find(Category.class, id);
            if (cat != null) {
                em.remove(cat);
            }
            tx.commit();
            MenuCache.invalidateMenu();
        } catch (IllegalStateException ise) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw ise;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi xóa danh mục id=" + id, e);
            throw new RuntimeException("Lỗi xóa danh mục.", e);
        } finally {
            em.close();
        }
    }
}
