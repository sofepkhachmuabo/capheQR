package service;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.MaterialDao;
import dao.ProductRecipeDao;
import entity.Category;
import entity.Drink;
import entity.Material;
import entity.ProductRecipe;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuRecipeServiceTest {

    private CategoryDao categoryDao;
    private DrinkDao drinkDao;
    private MaterialDao materialDao;
    private ProductRecipeDao recipeDao;

    @BeforeAll
    static void initTestPu() {
        System.setProperty("JPA_PU_NAME", "CoffeeShopTestPU");
    }

    @BeforeEach
    void resetDb() {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM ComboItem").executeUpdate();
            em.createQuery("DELETE FROM ProductRecipe").executeUpdate();
            em.createQuery("DELETE FROM OrderDetail").executeUpdate();
            em.createQuery("DELETE FROM Material").executeUpdate();
            em.createQuery("DELETE FROM Drink").executeUpdate();
            em.createQuery("DELETE FROM Category").executeUpdate();
            tx.commit();
        } finally {
            if (tx.isActive()) tx.rollback();
            em.close();
        }

        categoryDao = new CategoryDao();
        drinkDao = new DrinkDao();
        materialDao = new MaterialDao();
        recipeDao = new ProductRecipeDao();
    }

    @Test
    void testMaterialAndDrinkRecipeCrudUpsert() {
        Category cat = categoryDao.create(new Category("Trà & Trà Sữa", "", "Thuong", 1));
        Drink milkTea = drinkDao.create(new Drink("Trà sữa trân châu hoàng kim", 39000.0, "tra-sua-hoang-kim.jpg", "", "DangBan", cat));

        Material jasmineTea = materialDao.create(new Material("Trà lài", "Gram", 1000.0, 1000.0, 200.0, "ConHang"));
        Material milkPowder = materialDao.create(new Material("Bột sữa", "Gram", 2000.0, 2000.0, 300.0, "ConHang"));
        Material pearl = materialDao.create(new Material("Trân châu hoàng kim", "Gram", 3000.0, 3000.0, 400.0, "ConHang"));

        recipeDao.saveOrUpdate(milkTea.getMaSanPham(), jasmineTea.getMaNguyenLieu(), 10.0, "Ủ nóng");
        recipeDao.saveOrUpdate(milkTea.getMaSanPham(), milkPowder.getMaNguyenLieu(), 25.0, "Khuấy tan");
        recipeDao.saveOrUpdate(milkTea.getMaSanPham(), pearl.getMaNguyenLieu(), 50.0, "Topping");

        // Upsert lại định lượng cho Trà lài (không tạo dòng trùng)
        recipeDao.saveOrUpdate(milkTea.getMaSanPham(), jasmineTea.getMaNguyenLieu(), 12.0, "Đậm vị");

        List<ProductRecipe> list = recipeDao.findByDrinkId(milkTea.getMaSanPham());
        assertEquals(3, list.size());
        ProductRecipe teaItem = list.stream()
                .filter(r -> r.getMaterial().getMaNguyenLieu() == jasmineTea.getMaNguyenLieu())
                .findFirst().orElseThrow();
        assertEquals(12.0, teaItem.getDinhLuong(), 0.001);
        assertEquals("Đậm vị", teaItem.getGhiChu());

        // Định lượng <= 0 phải báo lỗi
        assertThrows(IllegalArgumentException.class,
                () -> recipeDao.saveOrUpdate(milkTea.getMaSanPham(), milkPowder.getMaNguyenLieu(), 0.0, ""));
    }
}
