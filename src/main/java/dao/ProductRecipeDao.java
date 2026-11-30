package dao;

import entity.Drink;
import entity.Material;
import entity.ProductRecipe;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import utils.JpaUtils;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO quản lý bảng CongThucMon (Định lượng công thức nước cho 1 ly).
 */
public class ProductRecipeDao {

    private static final Logger LOGGER = Logger.getLogger(ProductRecipeDao.class.getName());

    public List<ProductRecipe> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT r FROM ProductRecipe r " +
                          "JOIN FETCH r.drink d " +
                          "JOIN FETCH r.material m " +
                          "ORDER BY d.maSanPham ASC, r.maCongThuc ASC";
            return em.createQuery(jpql, ProductRecipe.class).setMaxResults(500).getResultList();
        } finally {
            em.close();
        }
    }

    public List<ProductRecipe> findByDrinkId(int drinkId) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT r FROM ProductRecipe r " +
                          "JOIN FETCH r.material m " +
                          "WHERE r.drink.maSanPham = :drinkId " +
                          "ORDER BY r.maCongThuc ASC";
            return em.createQuery(jpql, ProductRecipe.class)
                     .setParameter("drinkId", drinkId)
                     .getResultList();
        } finally {
            em.close();
        }
    }

    public ProductRecipe saveOrUpdate(int drinkId, int materialId, double dinhLuong, String ghiChu) {
        if (dinhLuong <= 0 || Double.isNaN(dinhLuong) || Double.isInfinite(dinhLuong)) {
            throw new IllegalArgumentException("Định lượng nguyên liệu cho 1 ly phải lớn hơn 0.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Drink drink = em.find(Drink.class, drinkId);
            Material material = em.find(Material.class, materialId);
            if (drink == null || material == null) {
                throw new IllegalArgumentException("Món uống hoặc nguyên liệu không tồn tại.");
            }

            List<ProductRecipe> existing = em.createQuery(
                            "SELECT r FROM ProductRecipe r WHERE r.drink.maSanPham = :drinkId AND r.material.maNguyenLieu = :materialId",
                            ProductRecipe.class)
                    .setParameter("drinkId", drinkId)
                    .setParameter("materialId", materialId)
                    .setMaxResults(1)
                    .getResultList();

            ProductRecipe recipe;
            if (existing.isEmpty()) {
                recipe = new ProductRecipe(drink, material, dinhLuong, ghiChu != null ? ghiChu.trim() : null);
                em.persist(recipe);
            } else {
                recipe = existing.get(0);
                recipe.setDinhLuong(dinhLuong);
                recipe.setGhiChu(ghiChu != null ? ghiChu.trim() : null);
                recipe = em.merge(recipe);
            }
            tx.commit();
            return recipe;
        } catch (IllegalArgumentException iae) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw iae;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi lưu công thức món.", e);
            throw new RuntimeException("Lỗi lưu công thức món.", e);
        } finally {
            em.close();
        }
    }

    public void delete(int recipeId) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ProductRecipe recipe = em.find(ProductRecipe.class, recipeId);
            if (recipe != null) {
                em.remove(recipe);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi xóa định lượng công thức id=" + recipeId, e);
            throw new RuntimeException("Lỗi xóa định lượng công thức.", e);
        } finally {
            em.close();
        }
    }
}
