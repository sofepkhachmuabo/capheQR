package controller.customer;

import dao.CategoryDao;
import dao.DrinkDao;
import entity.Category;
import entity.Drink;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.OnlineVisitTracker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet hiển thị thực đơn đồ uống cho khách hàng (Không cần đăng nhập).
 * Tách 2 luồng rõ ràng:
 * - Online (/menu không có tableId hoặc /menu-online): Chỉ Mang về, không chọn bàn.
 * - Tại quán / QR (/menu?tableId=...): Khách quét QR vào bàn, tự do chọn Tại quán hoặc Mang đi.
 */
@WebServlet(urlPatterns = {"/menu", "/menu-online"})
public class MenuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(MenuServlet.class.getName());

    private DrinkDao drinkDao;
    private CategoryDao categoryDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Tải danh sách đồ uống đang bán và danh mục
        List<Drink> drinks = drinkDao.findActive();
        List<Category> categories = categoryDao.findAll();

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

        // Xóa sạch Cookie thông tin khách hàng cũ trên máy khách để tránh dùng nhầm tài khoản/điểm tích lũy
        jakarta.servlet.http.Cookie[] allCookies = request.getCookies();
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        if (allCookies != null) {
            for (jakarta.servlet.http.Cookie c : allCookies) {
                if ("coffee_cust_name".equals(c.getName()) || "coffee_cust_phone".equals(c.getName())) {
                    jakarta.servlet.http.Cookie cleanCookie = new jakarta.servlet.http.Cookie(c.getName(), "");
                    cleanCookie.setMaxAge(0);
                    cleanCookie.setPath(cookiePath);
                    response.addCookie(cleanCookie);
                }
            }
        }

        request.setAttribute("drinks", drinks);
        request.setAttribute("categories", categories);

        if (matchedTable != null) {
            // LUỒNG 2: KHÁCH QUÉT QR TẠI QUÁN (Có tableId hợp lệ trên URL)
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

        // LUỒNG 1: KHÁCH ĐẶT ONLINE (Không có tableId hợp lệ hoặc qua /menu-online)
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

        // Dọn sạch session & cookie bàn cũ để trang Online không bị dính bàn QR trước đó
        session.removeAttribute("sessionTableId");
        session.removeAttribute("sessionTableName");
        session.setAttribute("menuMode", "online");

        jakarta.servlet.http.Cookie clearTableCookie = new jakarta.servlet.http.Cookie("coffee_table_id", "");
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
