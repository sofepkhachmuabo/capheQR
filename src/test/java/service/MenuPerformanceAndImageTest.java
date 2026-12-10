package service;

import controller.customer.DrinkImageServlet;
import controller.customer.MenuServlet;
import dao.CategoryDao;
import dao.DrinkDao;
import dao.OrderDao;
import dao.SeasonalConfigDao;
import dao.TableDao;
import entity.Category;
import entity.ComboItem;
import entity.Drink;
import entity.Order;
import entity.OrderDetail;
import entity.SeasonalConfig;
import entity.Table;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;
import utils.MenuCache;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MenuPerformanceAndImageTest {

    private static final byte[] PNG_BYTES_A = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01
    };

    private static final byte[] PNG_BYTES_B = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
            0x00, 0x00, 0x00, 0x02, 0x00, 0x00, 0x00, 0x02,
            0x08, 0x06, 0x00, 0x00, 0x00
    };

    private CategoryDao categoryDao;
    private DrinkDao drinkDao;
    private ComboService comboService;
    private SeasonalConfigDao seasonalConfigDao;
    private TableDao tableDao;
    private OrderDao orderDao;
    private MenuServlet menuServlet;
    private DrinkImageServlet imageServlet;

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
            em.createQuery("DELETE FROM Table").executeUpdate();
            tx.commit();
        } finally {
            if (tx.isActive()) {
                tx.rollback();
            }
            em.close();
        }

        MenuCache.clearAll();
        categoryDao = new CategoryDao();
        drinkDao = new DrinkDao();
        comboService = new ComboService();
        seasonalConfigDao = new SeasonalConfigDao();
        tableDao = new TableDao();
        orderDao = new OrderDao();
        menuServlet = new MenuServlet();
        menuServlet.init();
        imageServlet = new DrinkImageServlet();
        imageServlet.init();
    }

    private static String toPngDataUrl(byte[] bytes) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private static final class StubSession {
        final Map<String, Object> attrs = new HashMap<>();

        HttpSession asProxy() {
            return (HttpSession) Proxy.newProxyInstance(
                    HttpSession.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getAttribute".equals(name)) return attrs.get(args[0]);
                        if ("setAttribute".equals(name)) {
                            attrs.put((String) args[0], args[1]);
                            return null;
                        }
                        if ("removeAttribute".equals(name)) {
                            attrs.remove(args[0]);
                            return null;
                        }
                        if ("getId".equals(name)) return "menu-test-session";
                        return null;
                    }
            );
        }
    }

    private static final class StubRequest {
        final Map<String, String> params = new HashMap<>();
        final Map<String, String> headers = new HashMap<>();
        final Map<String, Object> attrs = new HashMap<>();
        final StubSession session = new StubSession();
        String contextPath = "/QRCoffeePoly";
        String servletPath = "/menu";
        String forwardedTo;

        HttpServletRequest asProxy() {
            HttpSession sessionProxy = session.asProxy();
            return (HttpServletRequest) Proxy.newProxyInstance(
                    HttpServletRequest.class.getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getMethod".equals(name)) return "GET";
                        if ("getParameter".equals(name)) return params.get(args[0]);
                        if ("getHeader".equals(name)) {
                            String target = (String) args[0];
                            for (Map.Entry<String, String> e : headers.entrySet()) {
                                if (e.getKey().equalsIgnoreCase(target)) {
                                    return e.getValue();
                                }
                            }
                            return null;
                        }
                        if ("getContextPath".equals(name)) return contextPath;
                        if ("getServletPath".equals(name)) return servletPath;
                        if ("getCookies".equals(name)) return new Cookie[0];
                        if ("getSession".equals(name)) {
                            if (args == null || args.length == 0 || Boolean.TRUE.equals(args[0])) {
                                return sessionProxy;
                            }
                            return sessionProxy;
                        }
                        if ("getAttribute".equals(name)) return attrs.get(args[0]);
                        if ("setAttribute".equals(name)) {
                            attrs.put((String) args[0], args[1]);
                            return null;
                        }
                        if ("getRequestDispatcher".equals(name)) {
                            String path = (String) args[0];
                            return (RequestDispatcher) Proxy.newProxyInstance(
                                    RequestDispatcher.class.getClassLoader(),
                                    new Class<?>[]{RequestDispatcher.class},
                                    (dProxy, dMethod, dArgs) -> {
                                        if ("forward".equals(dMethod.getName())) {
                                            forwardedTo = path;
                                        }
                                        return null;
                                    }
                            );
                        }
                        return null;
                    }
            );
        }
    }

    private static final class StubResponse {
        int status = HttpServletResponse.SC_OK;
        int errorStatus = -1;
        String redirectLocation;
        String contentType;
        int contentLength = -1;
        final Map<String, String> headers = new HashMap<>();
        final ByteArrayOutputStream body = new ByteArrayOutputStream();
        final ServletOutputStream outputStream = new ServletOutputStream() {
            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener writeListener) {
            }

            @Override
            public void write(int b) throws IOException {
                body.write(b);
            }
        };

        HttpServletResponse asProxy() {
            return (HttpServletResponse) Proxy.newProxyInstance(
                    HttpServletResponse.class.getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("setStatus".equals(name)) {
                            status = (Integer) args[0];
                            return null;
                        }
                        if ("sendError".equals(name)) {
                            errorStatus = (Integer) args[0];
                            status = errorStatus;
                            return null;
                        }
                        if ("sendRedirect".equals(name)) {
                            status = HttpServletResponse.SC_FOUND;
                            redirectLocation = (String) args[0];
                            return null;
                        }
                        if ("setContentType".equals(name)) {
                            contentType = (String) args[0];
                            return null;
                        }
                        if ("setContentLength".equals(name)) {
                            contentLength = (Integer) args[0];
                            return null;
                        }
                        if ("setHeader".equals(name) || "addHeader".equals(name)) {
                            headers.put((String) args[0], (String) args[1]);
                            return null;
                        }
                        if ("getOutputStream".equals(name)) {
                            return outputStream;
                        }
                        return null;
                    }
            );
        }
    }

    // Test 1: findActiveForMenu converts Base64 to /drink-image?id=...&v=..., preserves static & https, loads combo items without Base64
    @Test
    void testFindActiveForMenuRewritesBase64AndKeepsComboItemsLightweight() {
        Category cat = categoryDao.create(new Category("Cà Phê", "Mô tả", "Thuong", 1));
        Category comboCat = categoryDao.create(new Category("Combo", "Combo", "Combo", 2));

        Drink base64Drink = drinkDao.create(new Drink(
                "Cà phê Base64", 32000.0, toPngDataUrl(PNG_BYTES_A), "Ảnh Base64", "DangBan", cat));
        Drink staticDrink = drinkDao.create(new Drink(
                "Cà phê Tĩnh", 29000.0, "ca-phe-sua.jpg", "Ảnh tĩnh", "DangBan", cat));
        Drink httpsDrink = drinkDao.create(new Drink(
                "Trà URL", 35000.0, "https://cdn.example.com/tea.png", "Ảnh HTTPS", "DangBan", cat));
        Drink stoppedDrink = drinkDao.create(new Drink(
                "Món Ngừng Bán", 25000.0, toPngDataUrl(PNG_BYTES_A), "Ẩn", "NgungBan", cat));
        assertNotNull(stoppedDrink);

        Map<Integer, Integer> comboChildren = new LinkedHashMap<>();
        comboChildren.put(base64Drink.getMaSanPham(), 2);
        comboChildren.put(staticDrink.getMaSanPham(), 1);
        Drink combo = comboService.saveCombo(
                null, "Combo Đôi", comboCat.getMaDanhMuc(), 80000.0,
                toPngDataUrl(PNG_BYTES_B), "Combo ngon", "DangBan", true, "Hot", 1, comboChildren);

        List<Drink> menuDrinks = drinkDao.findActiveForMenu("/QRCoffeePoly");
        assertEquals(4, menuDrinks.size());

        Drink projectedBase64 = menuDrinks.stream()
                .filter(d -> d.getMaSanPham() == base64Drink.getMaSanPham()).findFirst().orElseThrow();
        assertTrue(projectedBase64.getHinhAnh().startsWith("/QRCoffeePoly/drink-image?id=" + base64Drink.getMaSanPham() + "&v="),
                "Base64 image must be rewritten to /drink-image URL, got: " + projectedBase64.getHinhAnh());
        assertFalse(projectedBase64.getHinhAnh().contains("data:image/"));

        Drink projectedStatic = menuDrinks.stream()
                .filter(d -> d.getMaSanPham() == staticDrink.getMaSanPham()).findFirst().orElseThrow();
        assertEquals("ca-phe-sua.jpg", projectedStatic.getHinhAnh());

        Drink projectedHttps = menuDrinks.stream()
                .filter(d -> d.getMaSanPham() == httpsDrink.getMaSanPham()).findFirst().orElseThrow();
        assertEquals("https://cdn.example.com/tea.png", projectedHttps.getHinhAnh());

        Drink projectedCombo = menuDrinks.stream()
                .filter(d -> d.getMaSanPham() == combo.getMaSanPham()).findFirst().orElseThrow();
        assertTrue(projectedCombo.isLaCombo());
        assertTrue(projectedCombo.getHinhAnh().startsWith("/QRCoffeePoly/drink-image?id=" + combo.getMaSanPham() + "&v="));
        assertNotNull(projectedCombo.getComboItems());
        assertEquals(2, projectedCombo.getComboItems().size());
        for (ComboItem ci : projectedCombo.getComboItems()) {
            assertNotNull(ci.getChildDrink());
            assertNotNull(ci.getChildDrink().getTenSanPham());
            assertNull(ci.getChildDrink().getHinhAnh(), "Child drink inside combo projection must not carry Base64");
        }
    }

    // Test 2: DrinkDao.create invalidates cache immediately; MenuServlet shows new drink; DrinkImageServlet serves PNG + headers
    @Test
    void testCreateDrinkInvalidatesCacheAndDrinkImageServletServesPngWithSecurityHeaders() throws Exception {
        Category cat = categoryDao.create(new Category("Trà", "", "Thuong", 1));
        drinkDao.create(new Drink("Trà Đào", 35000.0, "tra-dao.jpg", "", "DangBan", cat));

        // Warm MenuServlet cache
        StubRequest req1 = new StubRequest();
        StubResponse resp1 = new StubResponse();
        menuServlet.service(req1.asProxy(), resp1.asProxy());
        assertEquals("/customer/menu-online.jsp", req1.forwardedTo);
        @SuppressWarnings("unchecked")
        List<Drink> cachedDrinks1 = (List<Drink>) req1.attrs.get("drinks");
        assertEquals(1, cachedDrinks1.size());
        assertNotNull(MenuCache.getDrinks("/QRCoffeePoly"));

        // Create new drink with PNG Base64 -> cache must invalidate immediately
        Drink newDrink = drinkDao.create(new Drink(
                "Matcha Mới", 42000.0, toPngDataUrl(PNG_BYTES_A), "Mới", "DangBan", cat));
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"), "MenuCache drinks must be invalidated after DrinkDao.create");

        // MenuServlet returns new drink immediately
        StubRequest req2 = new StubRequest();
        StubResponse resp2 = new StubResponse();
        menuServlet.service(req2.asProxy(), resp2.asProxy());
        @SuppressWarnings("unchecked")
        List<Drink> cachedDrinks2 = (List<Drink>) req2.attrs.get("drinks");
        assertEquals(2, cachedDrinks2.size());
        assertTrue(cachedDrinks2.stream().anyMatch(d -> d.getMaSanPham() == newDrink.getMaSanPham()));

        // DrinkImageServlet returns HTTP 200 + exact PNG bytes + Content-Type + nosniff + ETag
        StubRequest imgReq = new StubRequest();
        imgReq.params.put("id", String.valueOf(newDrink.getMaSanPham()));
        imgReq.params.put("v", "123");
        StubResponse imgResp = new StubResponse();
        imageServlet.service(imgReq.asProxy(), imgResp.asProxy());

        assertEquals(HttpServletResponse.SC_OK, imgResp.status);
        assertEquals("image/png", imgResp.contentType);
        assertEquals(PNG_BYTES_A.length, imgResp.contentLength);
        assertArrayEquals(PNG_BYTES_A, imgResp.body.toByteArray());
        assertEquals("nosniff", imgResp.headers.get("X-Content-Type-Options"));
        assertEquals("public, max-age=86400", imgResp.headers.get("Cache-Control"));
        String eTag = imgResp.headers.get("ETag");
        assertNotNull(eTag);
        assertTrue(eTag.startsWith("\"") && eTag.endsWith("\"") && eTag.length() == 18,
                "ETag must be 16 hex chars wrapped in quotes, got: " + eTag);
        assertNotNull(MenuCache.getImage(newDrink.getMaSanPham()));
    }

    // Test 3: DrinkDao.update changes &v=..., evicts old cached image, DrinkImageServlet serves new bytes & 304 on If-None-Match
    @Test
    void testUpdateDrinkImageInvalidatesVersionAndImageCacheAndSupportsETag304() throws Exception {
        Category cat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Drink drink = drinkDao.create(new Drink(
                "Bạc Xỉu", 30000.0, toPngDataUrl(PNG_BYTES_A), "", "DangBan", cat));

        List<Drink> beforeList = drinkDao.findActiveForMenu("/QRCoffeePoly");
        String urlBefore = beforeList.get(0).getHinhAnh();

        // Warm image cache
        StubRequest imgReq1 = new StubRequest();
        imgReq1.params.put("id", String.valueOf(drink.getMaSanPham()));
        StubResponse imgResp1 = new StubResponse();
        imageServlet.service(imgReq1.asProxy(), imgResp1.asProxy());
        assertArrayEquals(PNG_BYTES_A, imgResp1.body.toByteArray());
        assertEquals("public, max-age=300", imgResp1.headers.get("Cache-Control"));
        String oldETag = imgResp1.headers.get("ETag");
        assertNotNull(MenuCache.getImage(drink.getMaSanPham()));

        // Update image to PNG_BYTES_B (load via findById like DrinkServlet does)
        Drink toUpdate = drinkDao.findById(drink.getMaSanPham());
        assertNotNull(toUpdate);
        toUpdate.setHinhAnh(toPngDataUrl(PNG_BYTES_B));
        drinkDao.update(toUpdate);

        assertNull(MenuCache.getImage(drink.getMaSanPham()), "Old cached image must be evicted on DrinkDao.update");

        List<Drink> afterList = drinkDao.findActiveForMenu("/QRCoffeePoly");
        String urlAfter = afterList.get(0).getHinhAnh();
        assertNotEquals(urlBefore, urlAfter, "URL &v=... must change after updating drink image");

        // DrinkImageServlet returns new bytes (not stale old image)
        StubRequest imgReq2 = new StubRequest();
        imgReq2.params.put("id", String.valueOf(drink.getMaSanPham()));
        imgReq2.params.put("v", "updated");
        StubResponse imgResp2 = new StubResponse();
        imageServlet.service(imgReq2.asProxy(), imgResp2.asProxy());

        assertEquals(HttpServletResponse.SC_OK, imgResp2.status);
        assertArrayEquals(PNG_BYTES_B, imgResp2.body.toByteArray());
        String newETag = imgResp2.headers.get("ETag");
        assertNotNull(newETag);
        assertNotEquals(oldETag, newETag);

        // Conditional GET with matching If-None-Match returns 304 Not Modified
        StubRequest imgReq304 = new StubRequest();
        imgReq304.params.put("id", String.valueOf(drink.getMaSanPham()));
        imgReq304.params.put("v", "updated");
        imgReq304.headers.put("If-None-Match", newETag);
        StubResponse imgResp304 = new StubResponse();
        imageServlet.service(imgReq304.asProxy(), imgResp304.asProxy());

        assertEquals(HttpServletResponse.SC_NOT_MODIFIED, imgResp304.status);
        assertEquals(newETag, imgResp304.headers.get("ETag"));
        assertEquals("public, max-age=86400", imgResp304.headers.get("Cache-Control"));
        assertEquals(0, imgResp304.body.size());
    }

    // Test 4: Delete / ComboService / CategoryDao / SeasonalConfigDao / TableDao auto-invalidate caches + MenuServlet QR mode
    @Test
    void testAutoInvalidationAcrossAllDaosAndServicesAndMenuServletQrMode() throws Exception {
        Category cat = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Drink drink1 = drinkDao.create(new Drink("Cà phê đen", 25000.0, toPngDataUrl(PNG_BYTES_A), "", "DangBan", cat));
        Drink drink2 = drinkDao.create(new Drink("Trà sữa", 35000.0, "tra-sua.jpg", "", "DangBan", cat));
        Table table = tableDao.create(new Table("Bàn 01", "QR_BAN_01", "Trong"));

        // Seed an order so bestSellerIds cache gets populated
        Order order = new Order();
        order.setNgayTao(new Date());
        order.setTrangThai("HoanThanh");
        order.setLoaiHoaDon("TaiCho");
        order.setTable(table);
        order.setTongTien(50000.0);
        List<OrderDetail> details = new ArrayList<>();
        OrderDetail od = new OrderDetail();
        od.setOrder(order);
        od.setDrink(drink1);
        od.setSoLuong(2);
        od.setDonGia(25000.0);
        details.add(od);
        order.setOrderDetails(details);
        orderDao.create(order);

        // Warm all MenuServlet caches via QR request by tenBan ignore-case
        StubRequest qrReq = new StubRequest();
        qrReq.params.put("table", "bàn 01");
        StubResponse qrResp = new StubResponse();
        menuServlet.service(qrReq.asProxy(), qrResp.asProxy());

        assertEquals("/customer/menu-qr.jsp", qrReq.forwardedTo);
        assertNotNull(qrReq.attrs.get("scannedTable"));
        assertEquals(table.getMaBan(), ((Table) qrReq.attrs.get("scannedTable")).getMaBan());
        assertNotNull(MenuCache.getDrinks("/QRCoffeePoly"));
        assertNotNull(MenuCache.getCategories());
        assertNotNull(MenuCache.getSeasonalConfig());
        assertNotNull(MenuCache.getTables());
        assertNotNull(MenuCache.getBestSellerIds(4));

        // 4a. DrinkDao.delete invalidates drinks, bestSellers, image, bumps version
        long v0 = MenuCache.getImageVersion();
        MenuCache.putImage(drink2.getMaSanPham(), PNG_BYTES_A, "image/png", "\"abcd1234abcd1234\"");
        drinkDao.delete(drink2.getMaSanPham());
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"));
        assertNull(MenuCache.getBestSellerIds(4));
        assertNull(MenuCache.getImage(drink2.getMaSanPham()));
        assertTrue(MenuCache.getImageVersion() > v0);

        // 4b. ComboService.updateSeasonalFlag invalidates drinks & bumps version
        MenuCache.putDrinks("/QRCoffeePoly", Collections.emptyList());
        long v1 = MenuCache.getImageVersion();
        comboService.updateSeasonalFlag(drink1.getMaSanPham(), true, "Mùa Hè", 1);
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"));
        assertTrue(MenuCache.getImageVersion() > v1);

        // 4c. ComboService.saveCombo invalidates drinks & bumps version
        MenuCache.putDrinks("/QRCoffeePoly", Collections.emptyList());
        long v2 = MenuCache.getImageVersion();
        comboService.saveCombo(null, "Combo Mới", cat.getMaDanhMuc(), 40000.0,
                "combo.jpg", "", "DangBan", false, null, 0, Map.of(drink1.getMaSanPham(), 2));
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"));
        assertTrue(MenuCache.getImageVersion() > v2);

        // 4d. CategoryDao create/update/delete invalidates menu
        MenuCache.putDrinks("/QRCoffeePoly", Collections.emptyList());
        MenuCache.putCategories(Collections.emptyList());
        Category tempCat = categoryDao.create(new Category("Temp", "", "Thuong", 9));
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"));
        assertNull(MenuCache.getCategories());

        MenuCache.putCategories(Collections.emptyList());
        tempCat.setTenDanhMuc("Temp Updated");
        categoryDao.update(tempCat);
        assertNull(MenuCache.getCategories());

        MenuCache.putCategories(Collections.emptyList());
        categoryDao.delete(tempCat.getMaDanhMuc());
        assertNull(MenuCache.getCategories());

        // 4e. SeasonalConfigDao.saveActiveConfig invalidates menu
        MenuCache.putSeasonalConfig(new SeasonalConfig());
        MenuCache.putDrinks("/QRCoffeePoly", Collections.emptyList());
        seasonalConfigDao.saveActiveConfig("Sự Kiện Tết", "Mô tả", true);
        assertNull(MenuCache.getSeasonalConfig());
        assertNull(MenuCache.getDrinks("/QRCoffeePoly"));

        // 4f. TableDao create/update/delete invalidates tables
        MenuCache.putTables(Collections.emptyList());
        Table t2 = tableDao.create(new Table("Bàn 99", "QR_99", "Trong"));
        assertNull(MenuCache.getTables());

        MenuCache.putTables(Collections.emptyList());
        t2.setTenBan("Bàn 99 Updated");
        tableDao.update(t2);
        assertNull(MenuCache.getTables());

        MenuCache.putTables(Collections.emptyList());
        tableDao.delete(t2.getMaBan());
        assertNull(MenuCache.getTables());
    }

    // Test 5: DrinkImageServlet security (400 invalid id, 415 SVG XSS, safe redirects, bounded LRU & 2MB limit)
    @Test
    void testDrinkImageServletSecurityAndBoundedCacheLimits() throws Exception {
        // Invalid id -> 400
        for (String badId : new String[]{null, "", "abc", "-1", "0"}) {
            StubRequest req = new StubRequest();
            if (badId != null) {
                req.params.put("id", badId);
            }
            StubResponse resp = new StubResponse();
            imageServlet.service(req.asProxy(), resp.asProxy());
            assertEquals(HttpServletResponse.SC_BAD_REQUEST, resp.errorStatus,
                    "Expected 400 for id=" + badId);
        }

        // SVG XSS Data URI -> 415 Unsupported Media Type
        Category cat = categoryDao.create(new Category("Test", "", "Thuong", 1));
        String svgPayload = "<svg xmlns='http://www.w3.org/2000/svg' onload='alert(1)'></svg>";
        String svgDataUrl = "data:image/svg+xml;base64," +
                Base64.getEncoder().encodeToString(svgPayload.getBytes(StandardCharsets.UTF_8));
        Drink svgDrink = drinkDao.create(new Drink("SVG XSS", 10000.0, svgDataUrl, "", "DangBan", cat));

        StubRequest svgReq = new StubRequest();
        svgReq.params.put("id", String.valueOf(svgDrink.getMaSanPham()));
        StubResponse svgResp = new StubResponse();
        imageServlet.service(svgReq.asProxy(), svgResp.asProxy());
        assertEquals(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, svgResp.errorStatus);
        assertEquals(0, svgResp.body.size());
        assertNull(MenuCache.getImage(svgDrink.getMaSanPham()));

        // Static filename -> 302 redirect
        Drink staticDrink = drinkDao.create(new Drink("Static", 10000.0, "ca-phe-sua.jpg", "", "DangBan", cat));
        StubRequest staticReq = new StubRequest();
        staticReq.params.put("id", String.valueOf(staticDrink.getMaSanPham()));
        StubResponse staticResp = new StubResponse();
        imageServlet.service(staticReq.asProxy(), staticResp.asProxy());
        assertEquals("/QRCoffeePoly/images/ca-phe-sua.jpg", staticResp.redirectLocation);

        // HTTPS URL -> 302 redirect
        Drink urlDrink = drinkDao.create(new Drink("HTTPS", 10000.0, "https://cdn.example.com/a.jpg", "", "DangBan", cat));
        StubRequest urlReq = new StubRequest();
        urlReq.params.put("id", String.valueOf(urlDrink.getMaSanPham()));
        StubResponse urlResp = new StubResponse();
        imageServlet.service(urlReq.asProxy(), urlResp.asProxy());
        assertEquals("https://cdn.example.com/a.jpg", urlResp.redirectLocation);

        // Missing drink -> 302 fallback
        StubRequest missingReq = new StubRequest();
        missingReq.params.put("id", "999999");
        StubResponse missingResp = new StubResponse();
        imageServlet.service(missingReq.asProxy(), missingResp.asProxy());
        assertEquals("/QRCoffeePoly/images/ca-phe-sua.jpg", missingResp.redirectLocation);

        // MenuCache 2MB size guard and 200-entry LRU bound
        byte[] over2Mb = new byte[2 * 1024 * 1024 + 1];
        MenuCache.putImage(1, over2Mb, "image/png", "\"oversized00000000\"");
        assertNull(MenuCache.getImage(1), "Images > 2MB must not be cached in RAM");

        for (int i = 100; i < 310; i++) {
            MenuCache.putImage(i, PNG_BYTES_A, "image/png", "\"etag000000000000\"");
        }
        assertNull(MenuCache.getImage(100), "Oldest entry beyond MAX_CACHED_IMAGES=200 must be evicted");
        assertNotNull(MenuCache.getImage(309), "Newest entry must remain cached");
    }
}
