package controller.customer;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.SeasonalConfigDao;
import dao.TableDao;
import entity.Category;
import entity.Drink;
import entity.SeasonalConfig;
import entity.Table;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.MenuCache;
import utils.OnlineVisitTracker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet hiển thị thực đơn đồ uống cho khách hàng (Không cần đăng nhập).
 * Hợp nhất tách 2 luồng (/menu QR tại quán vs /menu-online) cùng cấu hình Theo Mùa & Combo:
 * - Online (/menu không có tableId hoặc /menu-online): Chỉ Mang về, không chọn bàn -> forward /customer/menu-online.jsp.
 * - Tại quán / QR (/menu?tableId=...): Khách quét QR vào bàn -> forward /customer/menu-qr.jsp.
 */
@WebServlet(urlPatterns = {"/menu", "/menu-online"})
public class MenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(MenuServlet.class.getName());

    private transient DrinkDao drinkDao;
    private transient CategoryDao categoryDao;
    private transient SeasonalConfigDao seasonalConfigDao;
    private transient TableDao tableDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
        seasonalConfigDao = new SeasonalConfigDao();
        tableDao = new TableDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String contextPath = MenuCache.normalizeContextPath(request.getContextPath());

        List<Drink> drinks = MenuCache.getDrinks(contextPath);
        if (drinks == null) {
            drinks = drinkDao.findActiveForMenu(contextPath);
            MenuCache.putDrinks(contextPath, drinks);
        }

        List<Category> categories = MenuCache.getCategories();
        if (categories == null) {
            categories = categoryDao.findAll();
            MenuCache.putCategories(categories);
        }

        SeasonalConfig seasonalConfig = MenuCache.getSeasonalConfig();
        if (seasonalConfig == null) {
            seasonalConfig = seasonalConfigDao.getActiveConfig();
            MenuCache.putSeasonalConfig(seasonalConfig);
        }

        List<Drink> seasonalDrinks;
        if (seasonalConfig != null && seasonalConfig.isDangBat()) {
            List<Drink> filteredSeasonal = new ArrayList<>();
            for (Drink d : drinks) {
                if (d.isNoiBatTheoMua()) {
                    filteredSeasonal.add(d);
                }
            }
            filteredSeasonal.sort(
                    Comparator.comparingInt(Drink::getThuTuTheoMua)
                              .thenComparingInt(Drink::getMaSanPham)
            );
            seasonalDrinks = filteredSeasonal;
        } else {
            seasonalDrinks = Collections.emptyList();
        }

        final int bestSellerLimit = 4;
        List<Integer> cachedBestSellerIds = MenuCache.getBestSellerIds(bestSellerLimit);
        if (cachedBestSellerIds == null) {
            cachedBestSellerIds = drinkDao.findBestSellerIdsActive(bestSellerLimit);
            MenuCache.putBestSellerIds(bestSellerLimit, cachedBestSellerIds);
        }

        Map<Integer, Drink> drinksById = new HashMap<>(drinks.size() * 2 + 1);
        for (Drink d : drinks) {
            drinksById.put(d.getMaSanPham(), d);
        }
        List<Drink> bestSellerDrinks = new ArrayList<>(cachedBestSellerIds.size());
        Set<Integer> bestSellerIds = new LinkedHashSet<>();
        for (Integer bsId : cachedBestSellerIds) {
            Drink match = drinksById.get(bsId);
            if (match != null) {
                bestSellerDrinks.add(match);
                bestSellerIds.add(match.getMaSanPham());
            }
        }

        HttpSession session = request.getSession(true);

        boolean forceOnlineRoute = "/menu-online".equals(request.getServletPath());
        String tableParam = null;
        if (!forceOnlineRoute) {
            tableParam = request.getParameter("table");
            if (!isNotBlank(tableParam)) tableParam = request.getParameter("tableId");
            if (!isNotBlank(tableParam)) tableParam = request.getParameter("qr");
        }

        List<Table> tables = null;
        Table matchedTable = null;
        if (isNotBlank(tableParam)) {
            tables = MenuCache.getTables();
            if (tables == null) {
                tables = tableDao.findAll();
                MenuCache.putTables(tables);
            }
            matchedTable = resolveTableInRam(tables, tableParam.trim());
        }

        Cookie[] allCookies = request.getCookies();
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        if (allCookies != null) {
            for (Cookie c : allCookies) {
                if ("coffee_cust_name".equals(c.getName()) || "coffee_cust_phone".equals(c.getName())) {
                    Cookie cleanCookie = new Cookie(c.getName(), "");
                    cleanCookie.setMaxAge(0);
                    cleanCookie.setPath(cookiePath);
                    response.addCookie(cleanCookie);
                }
            }
        }

        request.setAttribute("drinks", drinks);
        request.setAttribute("categories", categories);
        request.setAttribute("seasonalConfig", seasonalConfig);
        request.setAttribute("seasonalDrinks", seasonalDrinks);
        request.setAttribute("bestSellerDrinks", bestSellerDrinks);
        request.setAttribute("bestSellerIds", bestSellerIds);

        if (matchedTable != null) {
            request.setAttribute("tables", tables);
            request.setAttribute("scannedTable", matchedTable);
            request.setAttribute("menuMode", "qr");

            session.setAttribute("menuMode", "qr");
            session.setAttribute("sessionTableId", matchedTable.getMaBan());
            session.setAttribute("sessionTableName", matchedTable.getTenBan());

            request.getRequestDispatcher("/customer/menu-qr.jsp").forward(request, response);
            return;
        }

        try {
            LocalDate today = LocalDate.now();
            String todayStr = today.toString();
            if (!todayStr.equals(session.getAttribute("onlineVisitCountedDate"))) {
                OnlineVisitTracker.recordVisit(today);
                session.setAttribute("onlineVisitCountedDate", todayStr);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Không thể ghi nhận lượt truy cập online tại /menu", ex);
        }

        session.removeAttribute("sessionTableId");
        session.removeAttribute("sessionTableName");
        session.setAttribute("menuMode", "online");

        Cookie clearTableCookie = new Cookie("coffee_table_id", "");
        clearTableCookie.setMaxAge(0);
        clearTableCookie.setPath(cookiePath);
        response.addCookie(clearTableCookie);

        request.setAttribute("menuMode", "online");
        request.getRequestDispatcher("/customer/menu-online.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static Table resolveTableInRam(List<Table> tables, String trimmedParam) {
        if (tables == null || tables.isEmpty() || trimmedParam.isEmpty()) {
            return null;
        }
        try {
            int tableId = Integer.parseInt(trimmedParam);
            for (Table t : tables) {
                if (t.getMaBan() == tableId) {
                    return t;
                }
            }
            return null;
        } catch (NumberFormatException ignored) {
            for (Table t : tables) {
                if (t.getMaCodeQR() != null && t.getMaCodeQR().trim().equalsIgnoreCase(trimmedParam)) {
                    return t;
                }
            }
            for (Table t : tables) {
                if (t.getTenBan() != null && t.getTenBan().trim().equalsIgnoreCase(trimmedParam)) {
                    return t;
                }
            }
            return null;
        }
    }
}
