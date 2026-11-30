package controller.customer;

import dao.TableDao;
import entity.Table;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Trang Giỏ hàng & Thanh toán riêng cho khách hàng (/cart).
 * Giữ nguyên ngữ cảnh kênh đặt món (Online chỉ Mang về vs Quét QR tại quán chọn linh hoạt).
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        TableDao tableDao = new TableDao();
        HttpSession session = request.getSession(true);

        String tableParam = request.getParameter("table");
        if (!isNotBlank(tableParam)) tableParam = request.getParameter("tableId");
        if (!isNotBlank(tableParam)) tableParam = request.getParameter("qr");

        // Nếu URL không truyền tableId, chỉ fallback khi phiên hiện tại đang ở chế độ QR
        if (!isNotBlank(tableParam) && "qr".equals(session.getAttribute("menuMode"))) {
            Object sessTableIdObj = session.getAttribute("sessionTableId");
            if (sessTableIdObj != null) {
                tableParam = String.valueOf(sessTableIdObj);
            }
        }

        Table matchedTable = tableDao.resolve(tableParam);

        // Xóa cookie khách hàng cũ nếu có
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        for (String name : new String[]{"coffee_cust_name", "coffee_cust_phone"}) {
            Cookie cleanCookie = new Cookie(name, "");
            cleanCookie.setMaxAge(0);
            cleanCookie.setPath(cookiePath);
            response.addCookie(cleanCookie);
        }

        if (matchedTable != null) {
            List<Table> tables = tableDao.findAll();
            request.setAttribute("tables", tables);
            request.setAttribute("scannedTable", matchedTable);
            request.setAttribute("menuMode", "qr");

            session.setAttribute("menuMode", "qr");
            session.setAttribute("sessionTableId", matchedTable.getMaBan());
            session.setAttribute("sessionTableName", matchedTable.getTenBan());
        } else {
            session.removeAttribute("sessionTableId");
            session.removeAttribute("sessionTableName");
            session.setAttribute("menuMode", "online");
            request.setAttribute("menuMode", "online");
        }

        request.getRequestDispatcher("/customer/cart.jsp").forward(request, response);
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
