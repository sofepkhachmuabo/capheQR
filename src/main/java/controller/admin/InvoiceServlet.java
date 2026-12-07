package controller.admin;

import dao.CustomerDao;
import dao.DrinkDao;
import dao.OrderDao;
import dao.TableDao;
import dao.UserDao;
import entity.Customer;
import entity.Drink;
import entity.Order;
import entity.OrderDetail;
import entity.Table;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet quản lý hóa đơn dành riêng cho Quản trị viên (Admin).
 * Cho phép xem theo ngày, lọc trạng thái, xem chi tiết, thêm mới, sửa và xóa hóa đơn.
 */
@WebServlet("/admin/invoices")
public class InvoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(InvoiceServlet.class.getName());

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FULL_DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final int MAX_PAGE_LIMIT = 100;
    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "ChoThanhToan", "DangCheBien", "DaGiao", "DaThanhToan", "DaHuy");
    private static final Set<String> ALLOWED_TYPES = Set.of("TaiCho", "MangVe");
    private static final String CSRF_SESSION_KEY = "invoiceCsrfToken";
    private static final SecureRandom CSRF_RANDOM = new SecureRandom();

    private OrderDao orderDao;
    private TableDao tableDao;
    private CustomerDao customerDao;
    private DrinkDao drinkDao;
    private UserDao userDao;

    private static final class DateRange {
        final String dateStr;
        final Date startDate;
        final Date endDate;

        DateRange(String dateStr, Date startDate, Date endDate) {
            this.dateStr = dateStr;
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }

    @Override
    public void init() throws ServletException {
        orderDao = new OrderDao();
        tableDao = new TableDao();
        customerDao = new CustomerDao();
        drinkDao = new DrinkDao();
        userDao = new UserDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                    "Thao tác xóa hóa đơn chỉ hỗ trợ phương thức POST.");
            return;
        } else if ("load-more".equals(action)) {
            loadMoreInvoices(request, response);
            return;
        }

        listInvoices(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if ("insert".equals(action) || "update".equals(action) || "delete".equals(action)) {
            if (!isValidCsrfToken(request.getSession(false), request.getParameter("csrfToken"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Yêu cầu không hợp lệ hoặc phiên làm việc đã hết hạn.");
                return;
            }
        }

        if ("insert".equals(action)) {
            insertInvoice(request, response);
        } else if ("update".equals(action)) {
            updateInvoice(request, response);
        } else if ("delete".equals(action)) {
            deleteInvoice(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/invoices");
        }
    }

    public static boolean isValidStatus(String status) {
        return status != null && ALLOWED_STATUSES.contains(status.trim());
    }

    public static boolean isValidOrderType(String orderType) {
        return orderType != null && ALLOWED_TYPES.contains(orderType.trim());
    }

    public static Double parseValidTotalAmount(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            double val = Double.parseDouble(raw.trim());
            if (!Double.isFinite(val) || val < 0) {
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String getOrCreateCsrfToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object existing = session.getAttribute(CSRF_SESSION_KEY);
        if (existing instanceof String && !((String) existing).isEmpty()) {
            return (String) existing;
        }
        byte[] bytes = new byte[32];
        CSRF_RANDOM.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        session.setAttribute(CSRF_SESSION_KEY, token);
        return token;
    }

    public static boolean isValidCsrfToken(HttpSession session, String submittedToken) {
        if (session == null || submittedToken == null || submittedToken.isEmpty()) {
            return false;
        }
        Object expected = session.getAttribute(CSRF_SESSION_KEY);
        if (!(expected instanceof String) || ((String) expected).isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                ((String) expected).getBytes(StandardCharsets.UTF_8),
                submittedToken.getBytes(StandardCharsets.UTF_8));
    }

    // Hiển thị danh sách hóa đơn theo ngày & trạng thái
    private void listInvoices(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DateRange range = parseDateRange(request.getParameter("date"));
        String statusParam = normalizeStatusParam(request.getParameter("status"));

        OrderDao.OrderStats stats = orderDao.getOrderStats(range.startDate, range.endDate, statusParam);
        List<Order> orders = orderDao.findByDateRange(range.startDate, range.endDate, statusParam);

        List<Table> tables = tableDao.findAll();
        List<Drink> drinks = drinkDao.findAll();
        List<User> users = userDao.findAll();

        request.setAttribute("orders", orders);
        request.setAttribute("selectedDate", range.dateStr);
        request.setAttribute("selectedStatus", statusParam);

        request.setAttribute("totalOrdersCount", stats.totalCount);
        request.setAttribute("totalRevenue", stats.totalRevenue);
        request.setAttribute("completedCount", stats.completedCount);
        request.setAttribute("pendingCount", stats.pendingCount);
        request.setAttribute("cancelledCount", stats.cancelledCount);

        request.setAttribute("tables", tables);
        request.setAttribute("drinks", drinks);
        request.setAttribute("users", users);
        request.setAttribute("invoiceCsrfToken", getOrCreateCsrfToken(request.getSession(true)));

        request.getRequestDispatcher("/admin/invoices.jsp").forward(request, response);
    }

    // Xử lý AJAX nạp thêm hóa đơn ngầm (Load More)
    private void loadMoreInvoices(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        int offset = 0;
        int limit = 15;
        Integer parsedOffset = parseIntSafe(request.getParameter("offset"));
        Integer parsedLimit = parseIntSafe(request.getParameter("limit"));
        if (parsedOffset != null) offset = parsedOffset;
        if (parsedLimit != null) limit = parsedLimit;

        offset = Math.max(0, offset);
        limit = Math.min(Math.max(1, limit), MAX_PAGE_LIMIT);

        DateRange range = parseDateRange(request.getParameter("date"));
        String statusParam = normalizeStatusParam(request.getParameter("status"));

        List<Order> orders = orderDao.findByDateRange(range.startDate, range.endDate, statusParam, offset, limit);
        long totalCount = orderDao.countByDateRange(range.startDate, range.endDate, statusParam);

        NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));
        ZoneId zone = ZoneId.systemDefault();

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"offset\":").append(offset).append(",");
        json.append("\"limit\":").append(limit).append(",");
        json.append("\"totalCount\":").append(totalCount).append(",");
        json.append("\"loadedCount\":").append(offset + orders.size()).append(",");
        json.append("\"hasMore\":").append((offset + orders.size()) < totalCount).append(",");
        json.append("\"orders\":[");

        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            if (i > 0) json.append(",");

            String customerName = o.getCustomer() != null ? o.getCustomer().getHoTen() : "Khách vãng lai";
            String customerPhone = o.getCustomer() != null ? o.getCustomer().getSoDienThoai() : "";
            String tableName = o.getTable() != null ? o.getTable().getTenBan() : "Mang về";
            String tableId = o.getTable() != null ? String.valueOf(o.getTable().getMaBan()) : "";
            String staffName = o.getUser() != null ? o.getUser().getHoTen() : "Hệ thống";

            StringBuilder itemsHtml = new StringBuilder();
            if (o.getOrderDetails() != null) {
                for (OrderDetail d : o.getOrderDetails()) {
                    String drinkName = d.getDrink() != null ? d.getDrink().getTenSanPham() : "N/A";
                    itemsHtml.append("<div class='d-flex justify-content-between align-items-center mb-2 pb-2 border-bottom'>")
                             .append("<div>")
                             .append("<div class='fw-bold text-dark'>").append(escapeHtml(drinkName)).append("</div>")
                             .append("<small class='text-muted'>").append((long) d.getDonGia()).append(" đ x ").append(d.getSoLuong()).append("</small>");
                    if (d.getGhiChu() != null && !d.getGhiChu().isEmpty()) {
                        itemsHtml.append("<br><small class='text-danger fst-italic'>Note: ").append(escapeHtml(d.getGhiChu())).append("</small>");
                    }
                    itemsHtml.append("</div>")
                             .append("<span class='fw-bold text-dark'>").append((long) (d.getDonGia() * d.getSoLuong())).append(" đ</span>")
                             .append("</div>");
                }
            }

            String dateStr = o.getNgayTao() != null
                    ? Instant.ofEpochMilli(o.getNgayTao().getTime()).atZone(zone).format(FULL_DATETIME_FMT)
                    : "";

            json.append("{");
            json.append("\"id\":").append(o.getMaHoaDon()).append(",");
            json.append("\"dateStr\":\"").append(escapeJson(dateStr)).append("\",");
            json.append("\"type\":\"").append(escapeJson(o.getLoaiHoaDon())).append("\",");
            json.append("\"tableName\":\"").append(escapeJson(tableName)).append("\",");
            json.append("\"tableId\":\"").append(escapeJson(tableId)).append("\",");
            json.append("\"customerName\":\"").append(escapeJson(customerName)).append("\",");
            json.append("\"customerPhone\":\"").append(escapeJson(customerPhone)).append("\",");
            json.append("\"staffName\":\"").append(escapeJson(staffName)).append("\",");
            json.append("\"total\":").append((long) o.getTongTien()).append(",");
            json.append("\"formattedTotal\":\"").append(escapeJson(currencyFmt.format(o.getTongTien()))).append("\",");
            json.append("\"status\":\"").append(escapeJson(o.getTrangThai())).append("\",");
            json.append("\"note\":\"").append(escapeJson(o.getGhiChu())).append("\",");
            json.append("\"itemsHtml\":\"").append(escapeJson(itemsHtml.toString())).append("\"");
            json.append("}");
        }

        json.append("]}");

        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }

    private DateRange parseDateRange(String dateParam) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate targetDate = null;
        String resolvedStr;

        if (dateParam == null || dateParam.trim().isEmpty()) {
            targetDate = LocalDate.now(zone);
            resolvedStr = targetDate.format(DATE_FMT);
        } else if ("all".equalsIgnoreCase(dateParam.trim())) {
            resolvedStr = "all";
        } else {
            try {
                targetDate = LocalDate.parse(dateParam.trim(), DATE_FMT);
                resolvedStr = targetDate.format(DATE_FMT);
            } catch (DateTimeParseException e) {
                targetDate = LocalDate.now(zone);
                resolvedStr = targetDate.format(DATE_FMT);
            }
        }

        Date startDate = null;
        Date endDate = null;
        if (targetDate != null) {
            startDate = Date.from(targetDate.atStartOfDay(zone).toInstant());
            endDate = Date.from(targetDate.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1));
        }
        return new DateRange(resolvedStr, startDate, endDate);
    }

    private String normalizeStatusParam(String statusParam) {
        return (statusParam == null || statusParam.trim().isEmpty()) ? "All" : statusParam.trim();
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < ' ') {
                        String hex = Integer.toHexString(ch);
                        sb.append("\\u");
                        for (int k = 0; k < 4 - hex.length(); k++) sb.append('0');
                        sb.append(hex);
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    // Thêm hóa đơn mới
    private void insertInvoice(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        try {
            String customerName = request.getParameter("customerName");
            String customerPhone = request.getParameter("customerPhone");
            String tableIdStr = request.getParameter("tableId");
            String loaiHoaDon = request.getParameter("loaiHoaDon");
            String trangThai = request.getParameter("trangThai");
            String ghiChu = request.getParameter("ghiChu");

            String resolvedType = (loaiHoaDon == null || loaiHoaDon.trim().isEmpty()) ? "TaiCho" : loaiHoaDon.trim();
            if (!isValidOrderType(resolvedType)) {
                session.setAttribute("adminError", "Loại hóa đơn không hợp lệ.");
                response.sendRedirect(buildRedirectUrl(request));
                return;
            }

            String resolvedStatus = (trangThai == null || trangThai.trim().isEmpty()) ? "ChoThanhToan" : trangThai.trim();
            if (!isValidStatus(resolvedStatus)) {
                session.setAttribute("adminError", "Trạng thái hóa đơn không hợp lệ.");
                response.sendRedirect(buildRedirectUrl(request));
                return;
            }

            Order order = new Order();
            order.setNgayTao(new Date());
            order.setLoaiHoaDon(resolvedType);
            order.setTrangThai(resolvedStatus);
            order.setGhiChu(ghiChu);

            String[] drinkIds = request.getParameterValues("drinkId");
            String[] quantities = request.getParameterValues("quantity");
            String[] notes = request.getParameterValues("itemNote");

            double totalAmount = 0.0;
            List<OrderDetail> details = new ArrayList<>();

            if (drinkIds != null && quantities != null) {
                for (int i = 0; i < drinkIds.length && i < quantities.length; i++) {
                    Integer drinkId = parseIntSafe(drinkIds[i]);
                    Integer qty = parseIntSafe(quantities[i]);
                    if (drinkId == null || qty == null || qty <= 0) continue;

                    Drink drink = drinkDao.findById(drinkId);
                    if (drink == null || "NgungBan".equalsIgnoreCase(drink.getTrangThai())) continue;

                    double price = drink.getGiaCoBan();
                    String itemNote = (notes != null && i < notes.length) ? notes[i] : null;
                    details.add(new OrderDetail(qty, price, itemNote, order, drink));
                    totalAmount += (price * qty);
                }
            }

            if (details.isEmpty() || !Double.isFinite(totalAmount) || totalAmount <= 0) {
                session.setAttribute("adminError", "Hóa đơn phải có ít nhất 1 món đang bán với số lượng lớn hơn 0.");
                response.sendRedirect(buildRedirectUrl(request));
                return;
            }

            Customer customer = null;
            if (customerPhone != null && !customerPhone.trim().isEmpty()) {
                String phone = customerPhone.trim();
                customer = customerDao.findByPhone(phone);
                if (customer == null && customerName != null && !customerName.trim().isEmpty()) {
                    customer = new Customer();
                    customer.setHoTen(customerName.trim());
                    customer.setSoDienThoai(phone);
                    customer.setEmail(phone + "@guest.coffeepoly.com");
                    customer.setDiemTichLuy(0);
                    customer.setTrangThai("HoatDong");
                    customer.setNgayDangKy(new Date());
                    customerDao.create(customer);
                } else if (customer != null && customerName != null && !customerName.trim().isEmpty()) {
                    if (!customer.getHoTen().equalsIgnoreCase(customerName.trim())) {
                        customer.setHoTen(customerName.trim());
                        customerDao.update(customer);
                    }
                }
            }

            Table table = null;
            Integer tableId = parseIntSafe(tableIdStr);
            if (tableId != null) {
                table = tableDao.findById(tableId);
            }

            User currentUser = null;
            String adminEmail = (String) session.getAttribute("adminEmail");
            if (adminEmail == null || adminEmail.trim().isEmpty()) {
                adminEmail = (String) session.getAttribute("adminUser");
            }
            if (adminEmail != null && !adminEmail.trim().isEmpty()) {
                currentUser = userDao.findByEmail(adminEmail.trim());
            }

            order.setCustomer(customer);
            order.setTable(table);
            order.setUser(currentUser);
            order.setTongTien(totalAmount);
            order.setOrderDetails(details);

            orderDao.create(order);
            session.setAttribute("adminSuccess", "Đã tạo hóa đơn mới #" + order.getMaHoaDon() + " thành công!");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi tạo hóa đơn mới", e);
            session.setAttribute("adminError", "Không thể tạo hóa đơn. Vui lòng kiểm tra lại dữ liệu nhập.");
        }

        response.sendRedirect(buildRedirectUrl(request));
    }

    // Cập nhật thông tin hóa đơn
    private void updateInvoice(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            session.setAttribute("adminError", "Mã hóa đơn không hợp lệ.");
            response.sendRedirect(buildRedirectUrl(request));
            return;
        }

        try {
            Order order = orderDao.findById(id);
            if (order != null) {
                String trangThai = request.getParameter("trangThai");
                String loaiHoaDon = request.getParameter("loaiHoaDon");
                String tableIdStr = request.getParameter("tableId");
                String customerPhone = request.getParameter("customerPhone");
                String ghiChu = request.getParameter("ghiChu");
                String tongTienStr = request.getParameter("tongTien");

                if (trangThai != null && !trangThai.trim().isEmpty()) {
                    String trimmedStatus = trangThai.trim();
                    if (!isValidStatus(trimmedStatus)) {
                        session.setAttribute("adminError", "Trạng thái hóa đơn không hợp lệ.");
                        response.sendRedirect(buildRedirectUrl(request));
                        return;
                    }
                    order.setTrangThai(trimmedStatus);
                }
                if (loaiHoaDon != null && !loaiHoaDon.trim().isEmpty()) {
                    String trimmedType = loaiHoaDon.trim();
                    if (!isValidOrderType(trimmedType)) {
                        session.setAttribute("adminError", "Loại hóa đơn không hợp lệ.");
                        response.sendRedirect(buildRedirectUrl(request));
                        return;
                    }
                    order.setLoaiHoaDon(trimmedType);
                }
                if (ghiChu != null) order.setGhiChu(ghiChu.trim());

                Integer tableId = parseIntSafe(tableIdStr);
                if (tableId != null) {
                    order.setTable(tableDao.findById(tableId));
                } else {
                    order.setTable(null);
                }

                if (customerPhone != null && !customerPhone.trim().isEmpty()) {
                    Customer customer = customerDao.findByPhone(customerPhone.trim());
                    if (customer != null) {
                        order.setCustomer(customer);
                    }
                }

                if (tongTienStr != null && !tongTienStr.trim().isEmpty()) {
                    Double parsedTotal = parseValidTotalAmount(tongTienStr);
                    if (parsedTotal == null) {
                        session.setAttribute("adminError", "Tổng tiền hóa đơn phải là số hợp lệ và không âm.");
                        response.sendRedirect(buildRedirectUrl(request));
                        return;
                    }
                    order.setTongTien(parsedTotal);
                }

                orderDao.update(order);
                session.setAttribute("adminSuccess", "Đã cập nhật thông tin hóa đơn #" + id + " thành công!");
            } else {
                session.setAttribute("adminError", "Không tìm thấy hóa đơn #" + id + ".");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi khi cập nhật hóa đơn id=" + id, e);
            session.setAttribute("adminError", "Không thể cập nhật hóa đơn. Vui lòng thử lại.");
        }

        response.sendRedirect(buildRedirectUrl(request));
    }

    // Xóa hóa đơn
    private void deleteInvoice(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            session.setAttribute("adminError", "Mã hóa đơn cần xóa không hợp lệ.");
            response.sendRedirect(buildRedirectUrl(request));
            return;
        }

        try {
            OrderDao.DeleteOrderResult result = orderDao.deleteIfDeletable(id);
            switch (result) {
                case DELETED -> session.setAttribute("adminSuccess", "Đã xóa hóa đơn #" + id + " khỏi hệ thống thành công!");
                case PAID_NOT_DELETABLE -> session.setAttribute("adminError", "Không thể xóa hóa đơn #" + id + " vì hóa đơn đã được thanh toán.");
                case NOT_FOUND -> session.setAttribute("adminError", "Không tìm thấy hóa đơn #" + id + ".");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Không thể xóa hóa đơn id=" + id, e);
            session.setAttribute("adminError", "Không thể xóa hóa đơn này (có thể hóa đơn đang liên kết dữ liệu).");
        }

        response.sendRedirect(buildRedirectUrl(request));
    }

    private String buildRedirectUrl(HttpServletRequest request) {
        String date = request.getParameter("date");
        if (date != null && !date.trim().isEmpty()) {
            String trimmed = date.trim();
            if ("all".equalsIgnoreCase(trimmed)) {
                return request.getContextPath() + "/admin/invoices?date=all";
            }
            try {
                LocalDate.parse(trimmed, DATE_FMT);
                return request.getContextPath() + "/admin/invoices?date=" + trimmed;
            } catch (DateTimeParseException ignored) {
                // Bỏ qua tham số date không hợp lệ để tránh injection vào URL redirect
            }
        }
        return request.getContextPath() + "/admin/invoices";
    }

    private static Integer parseIntSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
