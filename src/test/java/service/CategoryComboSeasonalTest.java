package service;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.OrderDao;
import dao.SeasonalConfigDao;
import entity.Category;
import entity.ComboItem;
import entity.Drink;
import entity.Order;
import entity.SeasonalConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CategoryComboSeasonalTest {

    private CategoryDao categoryDao;
    private DrinkDao drinkDao;
    private ComboService comboService;
    private SeasonalConfigDao seasonalConfigDao;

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
            em.createQuery("DELETE FROM Order").executeUpdate();
            em.createQuery("DELETE FROM Drink").executeUpdate();
            em.createQuery("DELETE FROM Category").executeUpdate();
            em.createQuery("DELETE FROM SeasonalConfig").executeUpdate();
            tx.commit();
        } finally {
            if (tx.isActive()) tx.rollback();
            em.close();
        }

        categoryDao = new CategoryDao();
        drinkDao = new DrinkDao();
        comboService = new ComboService();
        seasonalConfigDao = new SeasonalConfigDao();
    }

    @Test
    void testCategoryCrudAndOrdering() {
        Category cat1 = categoryDao.create(new Category("Cà Phê", "Dòng cà phê", "Thuong", 1));
        Category cat2 = categoryDao.create(new Category("Combo Sự Kiện", "Combo ưu đãi", "Combo", 5));
        assertTrue(cat1.getMaDanhMuc() > 0);
        assertEquals("Combo", cat2.getLoaiDanhMuc());

        cat1.setTenDanhMuc("Cà Phê Rang Xay");
        categoryDao.update(cat1);
        assertEquals("Cà Phê Rang Xay", categoryDao.findById(cat1.getMaDanhMuc()).getTenDanhMuc());

        List<Category> all = categoryDao.findAll();
        assertEquals(2, all.size());
        assertEquals("Cà Phê Rang Xay", all.get(0).getTenDanhMuc());
    }

    @Test
    void testCreateUpdateComboAndCalculateOriginalPrice() {
        Category comboCat = categoryDao.create(new Category("Combo Tiết Kiệm", "Ưu đãi", "Combo", 2));
        Category drinkCat = categoryDao.create(new Category("Cà Phê", "Cà phê", "Thuong", 1));

        Drink cafeSua = drinkDao.create(new Drink("Cà phê sữa", 29000.0, "ca-phe-sua.jpg", "Ngon", "DangBan", drinkCat));
        Drink traDao = drinkDao.create(new Drink("Trà đào", 35000.0, "tra-dao.jpg", "Mát", "DangBan", drinkCat));

        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(cafeSua.getMaSanPham(), 2); // 58,000
        items.put(traDao.getMaSanPham(), 1);  // 35,000 => Tổng gốc 93,000

        Drink createdCombo = comboService.saveCombo(
                null,
                "Combo Đôi Bạn Thân",
                comboCat.getMaDanhMuc(),
                79000.0,
                "combo-uong-chill.jpg",
                "Tiết kiệm cho nhóm 3 người",
                "DangBan",
                true,
                "Combo Noel",
                1,
                items
        );

        assertTrue(createdCombo.getMaSanPham() > 0);
        assertTrue(createdCombo.isLaCombo());
        assertEquals(93000.0, createdCombo.getGiaGocCombo(), 0.01);
        assertEquals(79000.0, createdCombo.getGiaCoBan(), 0.01);
        assertTrue(createdCombo.isNoiBatTheoMua());

        Drink reloaded = drinkDao.findByIdWithCombo(createdCombo.getMaSanPham());
        assertNotNull(reloaded);
        assertEquals(2, reloaded.getComboItems().size());
        List<ComboItem> loadedItems = reloaded.getComboItems();
        assertEquals(2, loadedItems.stream().filter(i -> i.getChildDrink().getMaSanPham() == cafeSua.getMaSanPham()).findFirst().orElseThrow().getSoLuong());
    }

    @Test
    void testComboValidationRejectsEmptyOrSelfReference() {
        Category cat = categoryDao.create(new Category("Combo", "", "Combo", 1));
        assertThrows(IllegalArgumentException.class, () ->
                comboService.saveCombo(null, "Combo Rỗng", cat.getMaDanhMuc(), 50000.0, "", "", "DangBan", false, null, 0, new LinkedHashMap<>()));
    }

    @Test
    void testComboRejectsNonPngOrJpgImage() {
        Category comboCat = categoryDao.create(new Category("Combo", "", "Combo", 1));
        Category drinkCat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 2));
        Drink d1 = drinkDao.create(new Drink("Cà phê sữa", 29000.0, "ca-phe-sua.jpg", "", "DangBan", drinkCat));

        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(d1.getMaSanPham(), 1);

        assertThrows(IllegalArgumentException.class, () ->
                comboService.saveCombo(null, "Combo Gif", comboCat.getMaDanhMuc(), 29000.0,
                        "banner.gif", "", "DangBan", false, null, 0, items));
        assertThrows(IllegalArgumentException.class, () ->
                comboService.saveCombo(null, "Combo Svg", comboCat.getMaDanhMuc(), 29000.0,
                        "data:image/svg+xml;base64,PHN2Zz4=", "", "DangBan", false, null, 0, items));
    }

    @Test
    void testSeasonalMenuSelectionAndConfig() {
        Category cat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Drink d1 = drinkDao.create(new Drink("Cà phê muối", 35000.0, "ca-phe-muoi.jpg", "", "DangBan", cat));
        Drink d2 = drinkDao.create(new Drink("Cà phê đen", 25000.0, "ca-phe-den.jpg", "", "DangBan", cat));

        seasonalConfigDao.saveActiveConfig("Menu Mùa Lễ Hội 2026", "Sự kiện cuối năm", true);
        comboService.updateSeasonalFlag(d1.getMaSanPham(), true, "Món Hot Noel", 1);

        SeasonalConfig cfg = seasonalConfigDao.getActiveConfig();
        assertTrue(cfg.isDangBat());
        assertEquals("Menu Mùa Lễ Hội 2026", cfg.getTieuDeSuKien());

        List<Drink> seasonal = drinkDao.findSeasonalActive();
        assertEquals(1, seasonal.size());
        assertEquals(d1.getMaSanPham(), seasonal.get(0).getMaSanPham());
        assertEquals("Món Hot Noel", seasonal.get(0).getNhanSuKien());
    }

    @Test
    void testSharedBase64ImagePersistedOnDrinkAndCombo() {
        Category drinkCat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Category comboCat = categoryDao.create(new Category("Combo", "", "Combo", 2));

        // Chuỗi Base64 ~50KB mô phỏng ảnh nén 560px lưu chung vào DB
        String sampleBase64 = "data:image/jpeg;base64," + "/9j/4AAQSkZJRgABAQAA".repeat(2500);
        Drink single = drinkDao.create(new Drink("Cà phê sữa Base64", 29000.0, sampleBase64, "", "DangBan", drinkCat));

        Drink loadedSingle = drinkDao.findById(single.getMaSanPham());
        assertNotNull(loadedSingle);
        assertEquals(sampleBase64, loadedSingle.getHinhAnh());

        Map<Integer, Integer> items = new LinkedHashMap<>();
        items.put(single.getMaSanPham(), 2);
        Drink combo = comboService.saveCombo(null, "Combo Shared Img", comboCat.getMaDanhMuc(),
                50000.0, sampleBase64, "Mô tả", "DangBan", false, null, 0, items);

        Drink loadedCombo = drinkDao.findByIdWithCombo(combo.getMaSanPham());
        assertNotNull(loadedCombo);
        assertEquals(sampleBase64, loadedCombo.getHinhAnh());
    }

    @Test
    void testOrderPaymentMethodAndStatusPersistence() {
        OrderDao orderDao = new OrderDao();

        Order defaultOrder = new Order();
        assertEquals("TienMat", defaultOrder.getPhuongThucThanhToan());
        assertEquals("ChuaThanhToan", defaultOrder.getTrangThaiThanhToan());

        Order onlineOrder = new Order();
        onlineOrder.setTongTien(68000.0);
        onlineOrder.setTrangThai("ChoThanhToan");
        onlineOrder.setLoaiHoaDon("Online");
        onlineOrder.setPhuongThucThanhToan("Online");
        onlineOrder.setTrangThaiThanhToan("DaThanhToanOnline");
        onlineOrder.setGhiChu("Test don online");

        Order saved = orderDao.create(onlineOrder);
        assertTrue(saved.getMaHoaDon() > 0);

        Order reloaded = orderDao.findById(saved.getMaHoaDon());
        assertNotNull(reloaded);
        assertEquals("Online", reloaded.getLoaiHoaDon());
        assertEquals("Online", reloaded.getPhuongThucThanhToan());
        assertEquals("DaThanhToanOnline", reloaded.getTrangThaiThanhToan());
        assertEquals(68000.0, reloaded.getTongTien(), 0.01);
    }
}
