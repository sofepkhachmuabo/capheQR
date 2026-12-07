package controller.admin;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.OrderDao;
import dao.OrderDao.DeleteOrderResult;
import entity.Category;
import entity.Drink;
import entity.Order;
import entity.OrderDetail;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceServletSecurityTest {

    private CategoryDao categoryDao;
    private DrinkDao drinkDao;
    private OrderDao orderDao;
    private InvoiceServlet servlet;

    @BeforeAll
    static void initTestPu() {
        System.setProperty("JPA_PU_NAME", "CoffeeShopTestPU");
    }

    @BeforeEach
    void setUp() throws Exception {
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
            if (tx.isActive()) {
                tx.rollback();
            }
            em.close();
        }

        categoryDao = new CategoryDao();
        drinkDao = new DrinkDao();
        orderDao = new OrderDao();
        servlet = new InvoiceServlet();
        servlet.init();
    }

    private static final class StubSessionState {
        final Map<String, Object> attrs = new HashMap<>();

        HttpSession asProxy() {
            return (HttpSession) Proxy.newProxyInstance(
                    HttpSession.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getAttribute".equals(name)) {
                            return attrs.get(args[0]);
                        }
                        if ("setAttribute".equals(name)) {
                            attrs.put((String) args[0], args[1]);
                            return null;
                        }
                        if ("removeAttribute".equals(name)) {
                            attrs.remove(args[0]);
                            return null;
                        }
                        if ("getId".equals(name)) {
                            return "test-session-id";
                        }
                        return null;
                    }
            );
        }
    }

    private static final class StubResponseState {
        int errorStatus = -1;
        String errorMessage;
        String redirectLocation;

        HttpServletResponse asProxy() {
            return (HttpServletResponse) Proxy.newProxyInstance(
                    HttpServletResponse.class.getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("sendError".equals(name)) {
                            errorStatus = (Integer) args[0];
                            if (args.length > 1) {
                                errorMessage = (String) args[1];
                            }
                            return null;
                        }
                        if ("sendRedirect".equals(name)) {
                            redirectLocation = (String) args[0];
                            return null;
                        }
                        return null;
                    }
            );
        }
    }

    private HttpServletRequest createRequest(Map<String, String[]> params, HttpSession session) {
        Map<String, Object> reqAttrs = new HashMap<>();
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("getParameter".equals(name)) {
                        String[] vals = params.get(args[0]);
                        return (vals != null && vals.length > 0) ? vals[0] : null;
                    }
                    if ("getParameterValues".equals(name)) {
                        return params.get(args[0]);
                    }
                    if ("getSession".equals(name)) {
                        if (args == null || args.length == 0) {
                            return session;
                        }
                        boolean create = (Boolean) args[0];
                        return session != null ? session : (create ? new StubSessionState().asProxy() : null);
                    }
                    if ("getContextPath".equals(name)) {
                        return "/QRCoffeePoly";
                    }
                    if ("getAttribute".equals(name)) {
                        return reqAttrs.get(args[0]);
                    }
                    if ("setAttribute".equals(name)) {
                        reqAttrs.put((String) args[0], args[1]);
                        return null;
                    }
                    return null;
                }
        );
    }

    private Drink seedDrink(String name, double price, String status) {
        Category cat = categoryDao.create(new Category("Cà Phê Test", "", "Thuong", 1));
        return drinkDao.create(new Drink(name, price, "ca-phe-sua.jpg", "", status, cat));
    }

    private Order seedOrder(String trangThai, String trangThaiThanhToan, double total) {
        Order order = new Order();
        order.setNgayTao(new Date());
        order.setTrangThai(trangThai);
        order.setTrangThaiThanhToan(trangThaiThanhToan);
        order.setLoaiHoaDon("TaiCho");
        order.setTongTien(total);
        order.setOrderDetails(new ArrayList<>());
        return orderDao.create(order);
    }

    // ==================== BUG-01 TESTS ====================

    @Test
    void testInsertRejectsEmptyItemsZeroQuantityAndNgungBanDrink() throws Exception {
        Drink activeDrink = seedDrink("Cà phê sữa", 29000.0, "DangBan");
        Drink stoppedDrink = seedDrink("Món ngừng bán", 35000.0, "NgungBan");

        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        String csrf = InvoiceServlet.getOrCreateCsrfToken(session);

        // Case 1: Không có món nào
        Map<String, String[]> emptyParams = new HashMap<>();
        emptyParams.put("action", new String[]{"insert"});
        emptyParams.put("csrfToken", new String[]{csrf});
        emptyParams.put("loaiHoaDon", new String[]{"TaiCho"});
        emptyParams.put("trangThai", new String[]{"ChoThanhToan"});
        StubResponseState resp1 = new StubResponseState();
        servlet.doPost(createRequest(emptyParams, session), resp1.asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertTrue(orderDao.findAll().isEmpty());

        // Case 2: quantity <= 0
        sessionState.attrs.remove("adminError");
        Map<String, String[]> zeroQtyParams = new HashMap<>();
        zeroQtyParams.put("action", new String[]{"insert"});
        zeroQtyParams.put("csrfToken", new String[]{csrf});
        zeroQtyParams.put("drinkId", new String[]{String.valueOf(activeDrink.getMaSanPham())});
        zeroQtyParams.put("quantity", new String[]{"0"});
        StubResponseState resp2 = new StubResponseState();
        servlet.doPost(createRequest(zeroQtyParams, session), resp2.asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertTrue(orderDao.findAll().isEmpty());

        // Case 3: Món NgungBan
        sessionState.attrs.remove("adminError");
        Map<String, String[]> stoppedParams = new HashMap<>();
        stoppedParams.put("action", new String[]{"insert"});
        stoppedParams.put("csrfToken", new String[]{csrf});
        stoppedParams.put("drinkId", new String[]{String.valueOf(stoppedDrink.getMaSanPham())});
        stoppedParams.put("quantity", new String[]{"2"});
        StubResponseState resp3 = new StubResponseState();
        servlet.doPost(createRequest(stoppedParams, session), resp3.asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertTrue(orderDao.findAll().isEmpty());

        // Case 4: Món DangBan hợp lệ -> tạo thành công
        sessionState.attrs.remove("adminError");
        Map<String, String[]> validParams = new HashMap<>();
        validParams.put("action", new String[]{"insert"});
        validParams.put("csrfToken", new String[]{csrf});
        validParams.put("loaiHoaDon", new String[]{"TaiCho"});
        validParams.put("trangThai", new String[]{"ChoThanhToan"});
        validParams.put("drinkId", new String[]{String.valueOf(activeDrink.getMaSanPham())});
        validParams.put("quantity", new String[]{"2"});
        StubResponseState resp4 = new StubResponseState();
        servlet.doPost(createRequest(validParams, session), resp4.asProxy());
        assertNull(sessionState.attrs.get("adminError"));
        assertNotNull(sessionState.attrs.get("adminSuccess"));
        List<Order> created = orderDao.findAll();
        assertEquals(1, created.size());
        assertEquals(58000.0, created.get(0).getTongTien(), 0.01);
    }

    @Test
    void testInsertRejectsOutOfWhitelistOrderTypeAndStatus() throws Exception {
        Drink activeDrink = seedDrink("Trà đào", 35000.0, "DangBan");
        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        String csrf = InvoiceServlet.getOrCreateCsrfToken(session);

        Map<String, String[]> badTypeParams = new HashMap<>();
        badTypeParams.put("action", new String[]{"insert"});
        badTypeParams.put("csrfToken", new String[]{csrf});
        badTypeParams.put("loaiHoaDon", new String[]{"ShipNgoaiWhitelist"});
        badTypeParams.put("trangThai", new String[]{"ChoThanhToan"});
        badTypeParams.put("drinkId", new String[]{String.valueOf(activeDrink.getMaSanPham())});
        badTypeParams.put("quantity", new String[]{"1"});
        servlet.doPost(createRequest(badTypeParams, session), new StubResponseState().asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertTrue(orderDao.findAll().isEmpty());

        sessionState.attrs.remove("adminError");
        Map<String, String[]> badStatusParams = new HashMap<>();
        badStatusParams.put("action", new String[]{"insert"});
        badStatusParams.put("csrfToken", new String[]{csrf});
        badStatusParams.put("loaiHoaDon", new String[]{"MangVe"});
        badStatusParams.put("trangThai", new String[]{"TrangThaiKhongHopLe"});
        badStatusParams.put("drinkId", new String[]{String.valueOf(activeDrink.getMaSanPham())});
        badStatusParams.put("quantity", new String[]{"1"});
        servlet.doPost(createRequest(badStatusParams, session), new StubResponseState().asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertTrue(orderDao.findAll().isEmpty());
    }

    // ==================== BUG-02 TESTS ====================

    @Test
    void testParseValidTotalAmountAndWhitelistHelpers() {
        assertNull(InvoiceServlet.parseValidTotalAmount(null));
        assertNull(InvoiceServlet.parseValidTotalAmount(""));
        assertNull(InvoiceServlet.parseValidTotalAmount("   "));
        assertNull(InvoiceServlet.parseValidTotalAmount("NaN"));
        assertNull(InvoiceServlet.parseValidTotalAmount("Infinity"));
        assertNull(InvoiceServlet.parseValidTotalAmount("-Infinity"));
        assertNull(InvoiceServlet.parseValidTotalAmount("-1000"));
        assertNull(InvoiceServlet.parseValidTotalAmount("abc"));

        assertEquals(0.0, InvoiceServlet.parseValidTotalAmount("0"), 0.001);
        assertEquals(45000.0, InvoiceServlet.parseValidTotalAmount("45000"), 0.001);

        assertFalse(InvoiceServlet.isValidStatus(null));
        assertFalse(InvoiceServlet.isValidStatus("TrangThaiKhongHopLe"));
        assertFalse(InvoiceServlet.isValidStatus("DaThanhToanOnline"));
        assertTrue(InvoiceServlet.isValidStatus("ChoThanhToan"));
        assertTrue(InvoiceServlet.isValidStatus("DangCheBien"));
        assertTrue(InvoiceServlet.isValidStatus("DaGiao"));
        assertTrue(InvoiceServlet.isValidStatus("DaThanhToan"));
        assertTrue(InvoiceServlet.isValidStatus("DaHuy"));

        assertTrue(InvoiceServlet.isValidOrderType("TaiCho"));
        assertTrue(InvoiceServlet.isValidOrderType("MangVe"));
        assertFalse(InvoiceServlet.isValidOrderType("Online"));
        assertFalse(InvoiceServlet.isValidOrderType(null));
    }

    @Test
    void testUpdateRejectsNaNTotalAndInvalidStatusInDatabase() throws Exception {
        Order seeded = seedOrder("ChoThanhToan", "ChuaThanhToan", 50000.0);
        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        String csrf = InvoiceServlet.getOrCreateCsrfToken(session);

        Map<String, String[]> nanParams = new HashMap<>();
        nanParams.put("action", new String[]{"update"});
        nanParams.put("id", new String[]{String.valueOf(seeded.getMaHoaDon())});
        nanParams.put("csrfToken", new String[]{csrf});
        nanParams.put("tongTien", new String[]{"NaN"});
        servlet.doPost(createRequest(nanParams, session), new StubResponseState().asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertEquals(50000.0, orderDao.findById(seeded.getMaHoaDon()).getTongTien(), 0.01);

        sessionState.attrs.remove("adminError");
        Map<String, String[]> badStatusParams = new HashMap<>();
        badStatusParams.put("action", new String[]{"update"});
        badStatusParams.put("id", new String[]{String.valueOf(seeded.getMaHoaDon())});
        badStatusParams.put("csrfToken", new String[]{csrf});
        badStatusParams.put("trangThai", new String[]{"TrangThaiKhongHopLe"});
        servlet.doPost(createRequest(badStatusParams, session), new StubResponseState().asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertEquals("ChoThanhToan", orderDao.findById(seeded.getMaHoaDon()).getTrangThai());
    }

    // ==================== BUG-03 TESTS ====================

    @Test
    void testCsrfHelperFailClosedAndMatch() {
        assertNull(InvoiceServlet.getOrCreateCsrfToken(null));
        assertFalse(InvoiceServlet.isValidCsrfToken(null, "abc"));

        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        assertFalse(InvoiceServlet.isValidCsrfToken(session, "abc"));

        String token = InvoiceServlet.getOrCreateCsrfToken(session);
        assertNotNull(token);
        assertEquals(64, token.length());
        assertEquals(token, InvoiceServlet.getOrCreateCsrfToken(session));

        assertFalse(InvoiceServlet.isValidCsrfToken(session, null));
        assertFalse(InvoiceServlet.isValidCsrfToken(session, ""));
        assertFalse(InvoiceServlet.isValidCsrfToken(session, "wrong-token"));
        assertTrue(InvoiceServlet.isValidCsrfToken(session, token));
    }

    @Test
    void testGetDeleteReturns405AndPostWithoutCsrfReturns403() throws Exception {
        Order seeded = seedOrder("ChoThanhToan", "ChuaThanhToan", 35000.0);
        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        InvoiceServlet.getOrCreateCsrfToken(session);

        // GET ?action=delete -> 405
        Map<String, String[]> getDeleteParams = new HashMap<>();
        getDeleteParams.put("action", new String[]{"delete"});
        getDeleteParams.put("id", new String[]{String.valueOf(seeded.getMaHoaDon())});
        StubResponseState getResp = new StubResponseState();
        servlet.doGet(createRequest(getDeleteParams, session), getResp.asProxy());
        assertEquals(HttpServletResponse.SC_METHOD_NOT_ALLOWED, getResp.errorStatus);
        assertNotNull(orderDao.findById(seeded.getMaHoaDon()));

        // POST action=delete missing CSRF -> 403
        Map<String, String[]> postNoCsrfParams = new HashMap<>();
        postNoCsrfParams.put("action", new String[]{"delete"});
        postNoCsrfParams.put("id", new String[]{String.valueOf(seeded.getMaHoaDon())});
        StubResponseState postResp = new StubResponseState();
        servlet.doPost(createRequest(postNoCsrfParams, session), postResp.asProxy());
        assertEquals(HttpServletResponse.SC_FORBIDDEN, postResp.errorStatus);
        assertNotNull(orderDao.findById(seeded.getMaHoaDon()));
    }

    @Test
    void testDeleteIfDeletableOnH2Db() {
        assertEquals(DeleteOrderResult.NOT_FOUND, orderDao.deleteIfDeletable(999999));

        Order paidCash = seedOrder("DaThanhToan", "ChuaThanhToan", 45000.0);
        assertEquals(DeleteOrderResult.PAID_NOT_DELETABLE, orderDao.deleteIfDeletable(paidCash.getMaHoaDon()));
        assertNotNull(orderDao.findById(paidCash.getMaHoaDon()));

        Order paidOnline = seedOrder("ChoThanhToan", "DaThanhToanOnline", 45000.0);
        assertEquals(DeleteOrderResult.PAID_NOT_DELETABLE, orderDao.deleteIfDeletable(paidOnline.getMaHoaDon()));
        assertNotNull(orderDao.findById(paidOnline.getMaHoaDon()));

        Order pendingOrder = seedOrder("ChoThanhToan", "ChuaThanhToan", 30000.0);
        assertEquals(DeleteOrderResult.DELETED, orderDao.deleteIfDeletable(pendingOrder.getMaHoaDon()));
        assertNull(orderDao.findById(pendingOrder.getMaHoaDon()));

        Order cancelledOrder = seedOrder("DaHuy", "ChuaThanhToan", 30000.0);
        assertEquals(DeleteOrderResult.DELETED, orderDao.deleteIfDeletable(cancelledOrder.getMaHoaDon()));
        assertNull(orderDao.findById(cancelledOrder.getMaHoaDon()));
    }

    @Test
    void testPostDeleteBlocksPaidOrderAndDeletesCancelledOrder() throws Exception {
        Order paidOrder = seedOrder("DaThanhToan", "ChuaThanhToan", 55000.0);
        Order cancelledOrder = seedOrder("DaHuy", "ChuaThanhToan", 35000.0);
        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();
        String csrf = InvoiceServlet.getOrCreateCsrfToken(session);

        Map<String, String[]> paidDeleteParams = new HashMap<>();
        paidDeleteParams.put("action", new String[]{"delete"});
        paidDeleteParams.put("id", new String[]{String.valueOf(paidOrder.getMaHoaDon())});
        paidDeleteParams.put("csrfToken", new String[]{csrf});
        servlet.doPost(createRequest(paidDeleteParams, session), new StubResponseState().asProxy());
        assertNotNull(sessionState.attrs.get("adminError"));
        assertNotNull(orderDao.findById(paidOrder.getMaHoaDon()));

        sessionState.attrs.remove("adminError");
        Map<String, String[]> cancelDeleteParams = new HashMap<>();
        cancelDeleteParams.put("action", new String[]{"delete"});
        cancelDeleteParams.put("id", new String[]{String.valueOf(cancelledOrder.getMaHoaDon())});
        cancelDeleteParams.put("csrfToken", new String[]{csrf});
        servlet.doPost(createRequest(cancelDeleteParams, session), new StubResponseState().asProxy());
        assertNull(sessionState.attrs.get("adminError"));
        assertNotNull(sessionState.attrs.get("adminSuccess"));
        assertNull(orderDao.findById(cancelledOrder.getMaHoaDon()));
    }
}
