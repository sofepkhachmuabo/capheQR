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
import jakarta.persistence.Persistence;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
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
        int status = HttpServletResponse.SC_OK;
        int errorStatus = -1;
        String errorMessage;
        String redirectLocation;
        String contentType;
        final Map<String, String> headers = new HashMap<>();
        final StringWriter bodyWriter = new StringWriter();
        final PrintWriter printWriter = new PrintWriter(bodyWriter);

        String getBody() {
            printWriter.flush();
            return bodyWriter.toString();
        }

        HttpServletResponse asProxy() {
            return (HttpServletResponse) Proxy.newProxyInstance(
                    HttpServletResponse.class.getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("sendError".equals(name)) {
                            errorStatus = (Integer) args[0];
                            status = errorStatus;
                            if (args.length > 1) {
                                errorMessage = (String) args[1];
                            }
                            return null;
                        }
                        if ("setStatus".equals(name)) {
                            status = (Integer) args[0];
                            return null;
                        }
                        if ("sendRedirect".equals(name)) {
                            redirectLocation = (String) args[0];
                            return null;
                        }
                        if ("setContentType".equals(name)) {
                            contentType = (String) args[0];
                            return null;
                        }
                        if ("setHeader".equals(name)) {
                            headers.put((String) args[0], (String) args[1]);
                            return null;
                        }
                        if ("getWriter".equals(name)) {
                            return printWriter;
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

    // ==================== PERFORMANCE & DETAIL API TESTS ====================

    @Test
    void findSummariesByDateRangeReturnsPaginatedOrdersWithoutLoadingDetails() {
        Category cat = categoryDao.create(new Category("Cà Phê Perf", "", "Thuong", 1));
        Drink drink = drinkDao.create(new Drink(
                "Cà phê muối", 39000.0, "data:image/png;base64,iVBORw0KGgoAAAANSUhEUg==", "", "DangBan", cat));

        long now = System.currentTimeMillis();
        Order o1 = createOrderWithDetail(drink, "DaThanhToan", "ChuaThanhToan", 39000.0, new Date(now - 3000), "M", "Ghi chú 1");
        Order o2 = createOrderWithDetail(drink, "ChoThanhToan", "ChuaThanhToan", 78000.0, new Date(now - 2000), "L", "Ghi chú 2");
        Order o3 = createOrderWithDetail(drink, "DaHuy", "ChuaThanhToan", 39000.0, new Date(now - 1000), "M", "Ghi chú 3");

        List<Order> page1 = orderDao.findSummariesByDateRange(null, null, "All", 0, 2);
        assertEquals(2, page1.size());
        assertEquals(o3.getMaHoaDon(), page1.get(0).getMaHoaDon());
        assertEquals(o2.getMaHoaDon(), page1.get(1).getMaHoaDon());
        for (Order summary : page1) {
            assertFalse(Persistence.getPersistenceUtil().isLoaded(summary, "orderDetails"),
                    "findSummariesByDateRange không được tải lazy collection orderDetails");
        }

        List<Order> page2 = orderDao.findSummariesByDateRange(null, null, "All", 2, 2);
        assertEquals(1, page2.size());
        assertEquals(o1.getMaHoaDon(), page2.get(0).getMaHoaDon());
        assertFalse(Persistence.getPersistenceUtil().isLoaded(page2.get(0), "orderDetails"));

        // findById vẫn phải nạp đầy đủ orderDetails + drink.hinhAnh cho màn hình xem chi tiết
        Order fullOrder = orderDao.findById(o3.getMaHoaDon());
        assertNotNull(fullOrder);
        assertTrue(Persistence.getPersistenceUtil().isLoaded(fullOrder, "orderDetails"));
        assertEquals(1, fullOrder.getOrderDetails().size());
        assertEquals("data:image/png;base64,iVBORw0KGgoAAAANSUhEUg==",
                fullOrder.getOrderDetails().get(0).getDrink().getHinhAnh());
    }

    @Test
    void findActiveDrinkOptionsExcludesInactiveDrinksAndLoadsLightweightColumns() {
        Category cat = categoryDao.create(new Category("Danh mục Test", "", "Thuong", 1));
        Drink regularActive = drinkDao.create(new Drink(
                "Bạc xỉu", 32000.0, "data:image/jpeg;base64,AAAA", "", "DangBan", cat));

        Drink comboActive = new Drink("Combo Sáng", 55000.0, "data:image/jpeg;base64,BBBB", "", "DangBan", cat);
        comboActive.setLaCombo(true);
        comboActive = drinkDao.create(comboActive);

        drinkDao.create(new Drink("Món ngừng bán", 40000.0, "data:image/jpeg;base64,CCCC", "", "NgungBan", cat));

        List<Object[]> options = drinkDao.findActiveDrinkOptions();
        assertEquals(2, options.size());

        assertEquals(3, options.get(0).length);
        assertEquals(regularActive.getMaSanPham(), ((Number) options.get(0)[0]).intValue());
        assertEquals("Bạc xỉu", options.get(0)[1]);
        assertEquals(32000.0, ((Number) options.get(0)[2]).doubleValue(), 0.01);

        assertEquals(3, options.get(1).length);
        assertEquals(comboActive.getMaSanPham(), ((Number) options.get(1)[0]).intValue());
        assertEquals("Combo Sáng", options.get(1)[1]);
        assertEquals(55000.0, ((Number) options.get(1)[2]).doubleValue(), 0.01);
    }

    @Test
    void getDetailReturnsOrderItemsJsonIncludingBase64ImageAndHandlesInvalidOrMissingId() throws Exception {
        Category cat = categoryDao.create(new Category("Cà Phê Detail", "", "Thuong", 1));
        String base64Img = "data:image/jpeg;base64,/9j/4AAQSkZJRg==";
        Drink drink = drinkDao.create(new Drink("Cacao sữa muối", 44000.0, base64Img, "", "DangBan", cat));
        Order order = createOrderWithDetail(drink, "DaThanhToan", "ChuaThanhToan", 88000.0, new Date(), "L", "Ít đá");

        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();

        // Invalid ID (non-numeric) -> 400
        Map<String, String[]> badIdParams = new HashMap<>();
        badIdParams.put("action", new String[]{"detail"});
        badIdParams.put("id", new String[]{"abc"});
        StubResponseState badResp = new StubResponseState();
        servlet.doGet(createRequest(badIdParams, session), badResp.asProxy());
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, badResp.status);
        assertTrue(badResp.getBody().contains("\"error\""));

        // Invalid ID (<= 0) -> 400
        Map<String, String[]> negIdParams = new HashMap<>();
        negIdParams.put("action", new String[]{"detail"});
        negIdParams.put("id", new String[]{"-5"});
        StubResponseState negResp = new StubResponseState();
        servlet.doGet(createRequest(negIdParams, session), negResp.asProxy());
        assertEquals(HttpServletResponse.SC_BAD_REQUEST, negResp.status);
        assertTrue(negResp.getBody().contains("\"error\""));

        // Missing ID -> 404
        Map<String, String[]> missingParams = new HashMap<>();
        missingParams.put("action", new String[]{"detail"});
        missingParams.put("id", new String[]{"999999"});
        StubResponseState missingResp = new StubResponseState();
        servlet.doGet(createRequest(missingParams, session), missingResp.asProxy());
        assertEquals(HttpServletResponse.SC_NOT_FOUND, missingResp.status);
        assertTrue(missingResp.getBody().contains("\"error\""));

        // Valid ID -> 200 with full JSON including base64 image
        Map<String, String[]> validParams = new HashMap<>();
        validParams.put("action", new String[]{"detail"});
        validParams.put("id", new String[]{String.valueOf(order.getMaHoaDon())});
        StubResponseState okResp = new StubResponseState();
        servlet.doGet(createRequest(validParams, session), okResp.asProxy());
        assertEquals(HttpServletResponse.SC_OK, okResp.status);
        assertNotNull(okResp.contentType);
        assertTrue(okResp.contentType.startsWith("application/json"));
        assertEquals("no-store", okResp.headers.get("Cache-Control"));

        String json = okResp.getBody();
        assertTrue(json.contains("\"id\":" + order.getMaHoaDon()), json);
        assertTrue(json.contains("\"status\":\"DaThanhToan\""), json);
        assertTrue(json.contains("\"total\":88000"), json);
        assertTrue(json.contains("\"items\":["), json);
        assertTrue(json.contains("\"name\":\"Cacao sữa muối\""), json);
        assertTrue(json.contains("\"image\":\"" + base64Img + "\""), json);
        assertTrue(json.contains("\"size\":\"L\""), json);
        assertTrue(json.contains("\"unitPrice\":44000"), json);
        assertTrue(json.contains("\"quantity\":2"), json);
        assertTrue(json.contains("\"subtotal\":88000"), json);
        assertTrue(json.contains("\"note\":\"Ít đá\""), json);
    }

    @Test
    void loadMoreReturnsLightweightSummariesWithDeletableFlag() throws Exception {
        long now = System.currentTimeMillis();
        Order paidCash = seedOrderAt("DaThanhToan", "ChuaThanhToan", 45000.0, new Date(now - 3000));
        Order paidOnline = seedOrderAt("ChoThanhToan", "DaThanhToanOnline", 55000.0, new Date(now - 2000));
        Order pendingCash = seedOrderAt("ChoThanhToan", "ChuaThanhToan", 30000.0, new Date(now - 1000));

        StubSessionState sessionState = new StubSessionState();
        HttpSession session = sessionState.asProxy();

        // Page 1 (limit 2 of 3)
        Map<String, String[]> page1Params = new HashMap<>();
        page1Params.put("action", new String[]{"load-more"});
        page1Params.put("date", new String[]{"all"});
        page1Params.put("status", new String[]{"All"});
        page1Params.put("offset", new String[]{"0"});
        page1Params.put("limit", new String[]{"2"});
        StubResponseState page1Resp = new StubResponseState();
        servlet.doGet(createRequest(page1Params, session), page1Resp.asProxy());

        assertEquals(HttpServletResponse.SC_OK, page1Resp.status);
        String body1 = page1Resp.getBody();
        assertTrue(body1.contains("\"totalCount\":3"), body1);
        assertTrue(body1.contains("\"loadedCount\":2"), body1);
        assertTrue(body1.contains("\"hasMore\":true"), body1);
        assertFalse(body1.contains("\"itemsHtml\""), "load-more không được trả trường itemsHtml nặng");

        // All 3 orders to verify deletable flag for each
        Map<String, String[]> allParams = new HashMap<>();
        allParams.put("action", new String[]{"load-more"});
        allParams.put("date", new String[]{"all"});
        allParams.put("status", new String[]{"All"});
        allParams.put("offset", new String[]{"0"});
        allParams.put("limit", new String[]{"10"});
        StubResponseState allResp = new StubResponseState();
        servlet.doGet(createRequest(allParams, session), allResp.asProxy());

        String allBody = allResp.getBody();
        assertTrue(allBody.contains("\"hasMore\":false"), allBody);
        assertTrue(extractOrderSegment(allBody, pendingCash.getMaHoaDon()).contains("\"deletable\":true"), allBody);
        assertTrue(extractOrderSegment(allBody, paidOnline.getMaHoaDon()).contains("\"deletable\":false"), allBody);
        assertTrue(extractOrderSegment(allBody, paidCash.getMaHoaDon()).contains("\"deletable\":false"), allBody);
    }

    private Order seedOrderAt(String trangThai, String trangThaiThanhToan, double total, Date ngayTao) {
        Order order = new Order();
        order.setNgayTao(ngayTao);
        order.setTrangThai(trangThai);
        order.setTrangThaiThanhToan(trangThaiThanhToan);
        order.setLoaiHoaDon("TaiCho");
        order.setTongTien(total);
        order.setOrderDetails(new ArrayList<>());
        return orderDao.create(order);
    }

    private Order createOrderWithDetail(
            Drink drink, String trangThai, String trangThaiThanhToan, double total, Date ngayTao, String size, String note) {
        Order order = new Order();
        order.setNgayTao(ngayTao);
        order.setTrangThai(trangThai);
        order.setTrangThaiThanhToan(trangThaiThanhToan);
        order.setLoaiHoaDon("TaiCho");
        order.setTongTien(total);

        int qty = (int) Math.max(1, Math.round(total / drink.getGiaCoBan()));
        OrderDetail detail = new OrderDetail(qty, drink.getGiaCoBan(), note, order, drink);
        detail.setSizeNuoc(size);
        List<OrderDetail> details = new ArrayList<>();
        details.add(detail);
        order.setOrderDetails(details);
        return orderDao.create(order);
    }

    private String extractOrderSegment(String json, int orderId) {
        String marker = "\"id\":" + orderId + ",";
        int start = json.indexOf(marker);
        assertTrue(start >= 0, "Không tìm thấy hóa đơn id=" + orderId + " trong JSON: " + json);
        int end = json.indexOf("}", start);
        assertTrue(end > start, "JSON không hợp lệ cho hóa đơn id=" + orderId);
        return json.substring(start, end + 1);
    }
}
