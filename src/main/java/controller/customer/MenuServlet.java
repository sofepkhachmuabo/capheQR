package controller.customer;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.SeasonalConfigDao;
import entity.Category;
import entity.Drink;
import entity.SeasonalConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.OnlineVisitTracker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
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

    private DrinkDao drinkDao;
    private CategoryDao categoryDao;
    private SeasonalConfigDao seasonalConfigDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
        seasonalConfigDao = new SeasonalConfigDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Drink> drinks = drinkDao.findActive();
        List<Category> categories = categoryDao.findAll();
        SeasonalConfig seasonalConfig = seasonalConfigDao.getActiveConfig();
        List<Drink> seasonalDrinks = (seasonalConfig != null && seasonalConfig.isDangBat())
                ? drinkDao.findSeasonalActive()
                : Collections.emptyList();
        List<Drink> bestSellerDrinks = drinkDao.findBestSellersActive(4);
        Set<Integer> bestSellerIds = new LinkedHashSet<>();
        for (Drink bs : bestSellerDrinks) {
            bestSellerIds.add(bs.getMaSanPham());
        }

        dao.TableDao tableDao = new dao.TableDao();
        HttpSession session = request.getSession(true);

        boolean forceOnlineRoute = "/menu-online".equals(request.getServletPath());
        String tableParam = null;
        if (!forceOnlineRoute) {
            tableParam = request.getParameter("table");
            if (!isNotBlank(tableParam)) tableParam = request.getParameter("tableId");
            if (!isNotBlank(tableParam)) tableParam = request.getParameter("qr");
        }

        entity.Table matchedTable = null;
        if (isNotBlank(tableParam)) {
            tableParam = tableParam.trim();
            try {
                int tableId = Integer.parseInt(tableParam);
                matchedTable = tableDao.findById(tableId);
            } catch (NumberFormatException e) {
                matchedTable = tableDao.findByQR(tableParam);
                if (matchedTable == null) {
                    matchedTable = tableDao.findByTenBan(tableParam);
                }
            }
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
            List<entity.Table> tables = tableDao.findAll();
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
}
