package service;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.OrderDao;
import entity.Category;
import entity.Drink;
import entity.Order;
import entity.OrderDetail;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.DrinkSizeUtils;
import utils.JpaUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BestSellerAndSizeTest {

    private CategoryDao categoryDao;
    private DrinkDao drinkDao;
    private OrderDao orderDao;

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
        orderDao = new OrderDao();
    }

    @Test
    void testDrinkSizeNormalizationAndSurcharge() {
        assertEquals("M", DrinkSizeUtils.normalizeSize("M", false));
        assertEquals("M", DrinkSizeUtils.normalizeSize(null, false));
        assertEquals("M", DrinkSizeUtils.normalizeSize("XL", false));
        assertEquals("L", DrinkSizeUtils.normalizeSize("l", false));
        assertNull(DrinkSizeUtils.normalizeSize("L", true));

        assertEquals(35000.0, DrinkSizeUtils.calculateUnitPrice(35000.0, "M", false), 0.01);
        assertEquals(40000.0, DrinkSizeUtils.calculateUnitPrice(35000.0, "L", false), 0.01);
        assertEquals(55000.0, DrinkSizeUtils.calculateUnitPrice(55000.0, "L", true), 0.01);
    }

    @Test
    void testFindBestSellersActiveTop4ExcludesCancelledAndInactive() {
        Category cat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Drink d1 = drinkDao.create(new Drink("Matcha Latte", 42000.0, "matcha-latte.jpg", "", "DangBan", cat));
        Drink d2 = drinkDao.create(new Drink("Cà phê muối", 35000.0, "ca-phe-muoi.jpg", "", "DangBan", cat));
        Drink d3 = drinkDao.create(new Drink("Cà phê sữa", 29000.0, "ca-phe-sua.jpg", "", "DangBan", cat));
        Drink d4 = drinkDao.create(new Drink("Trà đào", 35000.0, "tra-dao.jpg", "", "DangBan", cat));
        Drink d5 = drinkDao.create(new Drink("Cà phê đen", 25000.0, "ca-phe-den.jpg", "", "DangBan", cat));
        Drink dInactive = drinkDao.create(new Drink("Món ngừng bán", 30000.0, "ca-phe-sua.jpg", "", "NgungBan", cat));

        // Đơn hoàn tất: d1=10, d2=8, d3=6, d4=4, d5=2, dInactive=20 (phải bị loại vì NgungBan)
        Order paid = new Order();
        paid.setNgayTao(new Date());
        paid.setTrangThai("DaThanhToan");
        paid.setLoaiHoaDon("Online");
        paid.setTongTien(100000.0);
        List<OrderDetail> paidDetails = new ArrayList<>();
        paidDetails.add(new OrderDetail(10, d1.getGiaCoBan(), "", paid, d1));
        paidDetails.add(new OrderDetail(8, d2.getGiaCoBan(), "", paid, d2));
        paidDetails.add(new OrderDetail(6, d3.getGiaCoBan(), "", paid, d3));
        paidDetails.add(new OrderDetail(4, d4.getGiaCoBan(), "", paid, d4));
        paidDetails.add(new OrderDetail(2, d5.getGiaCoBan(), "", paid, d5));
        paidDetails.add(new OrderDetail(20, dInactive.getGiaCoBan(), "", paid, dInactive));
        paid.setOrderDetails(paidDetails);
        orderDao.create(paid);

        // Đơn bị hủy với số lượng lớn cho d5 (phải bị bỏ qua)
        Order cancelled = new Order();
        cancelled.setNgayTao(new Date());
        cancelled.setTrangThai("DaHuy");
        cancelled.setLoaiHoaDon("Online");
        cancelled.setTongTien(50000.0);
        List<OrderDetail> cancelDetails = new ArrayList<>();
        cancelDetails.add(new OrderDetail(50, d5.getGiaCoBan(), "", cancelled, d5));
        cancelled.setOrderDetails(cancelDetails);
        orderDao.create(cancelled);

        List<Drink> top4 = drinkDao.findBestSellersActive(4);
        assertEquals(4, top4.size());
        assertEquals(d1.getMaSanPham(), top4.get(0).getMaSanPham());
        assertEquals(d2.getMaSanPham(), top4.get(1).getMaSanPham());
        assertEquals(d3.getMaSanPham(), top4.get(2).getMaSanPham());
        assertEquals(d4.getMaSanPham(), top4.get(3).getMaSanPham());
    }

    @Test
    void testOrderDetailPersistsSizeNuocAndComputedPrice() {
        Category cat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Drink d = drinkDao.create(new Drink("Cà phê muối", 35000.0, "ca-phe-muoi.jpg", "", "DangBan", cat));

        Order order = new Order();
        order.setNgayTao(new Date());
        order.setTrangThai("ChoThanhToan");
        order.setLoaiHoaDon("Online");

        String sizeM = DrinkSizeUtils.normalizeSize("M", false);
        String sizeL = DrinkSizeUtils.normalizeSize("L", false);

        OrderDetail odM = new OrderDetail(1, DrinkSizeUtils.calculateUnitPrice(d.getGiaCoBan(), sizeM, false), "", order, d);
        odM.setSizeNuoc(sizeM);

        OrderDetail odL = new OrderDetail(2, DrinkSizeUtils.calculateUnitPrice(d.getGiaCoBan(), sizeL, false), "", order, d);
        odL.setSizeNuoc(sizeL);

        List<OrderDetail> details = new ArrayList<>();
        details.add(odM);
        details.add(odL);
        order.setOrderDetails(details);
        order.setTongTien(35000.0 + 40000.0 * 2);

        Order saved = orderDao.create(order);
        Order reloaded = orderDao.findById(saved.getMaHoaDon());
        assertNotNull(reloaded);
        assertEquals(2, reloaded.getOrderDetails().size());
        assertTrue(reloaded.getOrderDetails().stream().anyMatch(x -> "M".equals(x.getSizeNuoc()) && Math.abs(x.getDonGia() - 35000.0) < 0.01));
        assertTrue(reloaded.getOrderDetails().stream().anyMatch(x -> "L".equals(x.getSizeNuoc()) && Math.abs(x.getDonGia() - 40000.0) < 0.01));
    }
}
