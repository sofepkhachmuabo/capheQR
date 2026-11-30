package dao;

import entity.Material;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO quản lý bảng NguyenLieu (Nguyên liệu pha chế & định mức refill).
 */
public class MaterialDao {

    private static final Logger LOGGER = Logger.getLogger(MaterialDao.class.getName());
    private static final int MAX_LIMIT = 200;

    public List<Material> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT m FROM Material m ORDER BY m.maNguyenLieu ASC";
            TypedQuery<Material> query = em.createQuery(jpql, Material.class);
            query.setMaxResults(MAX_LIMIT);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Material findById(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            return em.find(Material.class, id);
        } finally {
            em.close();
        }
    }

    public Material findByNameIgnoreCase(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT m FROM Material m WHERE LOWER(m.tenNguyenLieu) = LOWER(:name)";
            List<Material> list = em.createQuery(jpql, Material.class)
                                    .setParameter("name", name.trim())
                                    .setMaxResults(1)
                                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public Material create(Material material) {
        if (material == null) {
            throw new IllegalArgumentException("Đối tượng nguyên liệu không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(material);
            tx.commit();
            return material;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi thêm nguyên liệu mới.", e);
            throw new RuntimeException("Lỗi thêm nguyên liệu mới.", e);
        } finally {
            em.close();
        }
    }

    public Material update(Material material) {
        if (material == null) {
            throw new IllegalArgumentException("Đối tượng nguyên liệu không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Material merged = em.merge(material);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật nguyên liệu id=" + material.getMaNguyenLieu(), e);
            throw new RuntimeException("Lỗi cập nhật nguyên liệu.", e);
        } finally {
            em.close();
        }
    }

    public void delete(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Material m = em.find(Material.class, id);
            if (m != null) {
                em.remove(m);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Không thể xóa nguyên liệu id=" + id, e);
            throw new RuntimeException("Không thể xóa nguyên liệu đang được dùng trong công thức món.", e);
        } finally {
            em.close();
        }
    }
}
