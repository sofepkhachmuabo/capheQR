package controller.admin;

import dao.RoleDao;
import dao.UserDao;
import entity.Role;
import entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.JpaUtils;
import utils.PageResult;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet xử lý các chức năng Thêm, Sửa, Xóa, Hiển thị (CRUD) cho đối tượng Nhân viên (Users / NguoiDung).
 */
@WebServlet("/admin/employees")
public class EmployeeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(EmployeeServlet.class.getName());

    private UserDao userDao;
    private RoleDao roleDao;

    @Override
    public void init() throws ServletException {
        userDao = new UserDao();
        roleDao = new RoleDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String view = request.getParameter("view");
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            if ("roles".equals(view) && "list".equals(action)) {
                listRoles(request, response);
                return;
            }
            if ("top".equals(view) && "list".equals(action)) {
                showTopEmployees(request, response);
                return;
            }

            switch (action) {
                case "edit":
                    showEditForm(request, response);
                    break;
                case "delete":
                    deleteEmployee(request, response);
                    break;
                case "list":
                default:
                    listEmployees(request, response);
                    break;
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý GET /admin/employees", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi hệ thống.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) {
            action = "insert";
        }

        try {
            switch (action) {
                case "insert":
                    insertEmployee(request, response);
                    break;
                case "update":
                    updateEmployee(request, response);
                    break;
                default:
                    listEmployees(request, response);
                    break;
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý POST /admin/employees", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi hệ thống.");
        }
    }

    // Hiển thị danh sách phân quyền & đếm số nhân viên theo vai trò (1 lượt duyệt, không N+1)
    private void listRoles(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Role> roles = roleDao.findAll();
        List<User> users = userDao.findAll();
        Map<String, Long> userCountByRole = new HashMap<>();

        for (User u : users) {
            if (u.getRole() != null && u.getRole().getMaVaiTro() != null) {
                String roleCode = u.getRole().getMaVaiTro();
                userCountByRole.put(roleCode, userCountByRole.getOrDefault(roleCode, 0L) + 1L);
            }
        }

        request.setAttribute("roles", roles);
        request.setAttribute("userCountByRole", userCountByRole);
        request.getRequestDispatcher("/admin/roles.jsp").forward(request, response);
    }

    private static final Set<String> ALLOWED_SEARCH_STATUSES = Set.of("HoatDong", "Khoa");

    // Helper dùng chung nạp danh sách nhân viên (có tìm kiếm + phân trang) + vai trò và forward sang JSP
    private void listEmployees(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String searchName = trimOrNull(request.getParameter("searchName"));
        String searchEmail = trimOrNull(request.getParameter("searchEmail"));
        String searchStatus = PageResult.normalizeWhitelistedValue(
                request.getParameter("searchStatus"), ALLOWED_SEARCH_STATUSES);
        int page = PageResult.normalizePage(request.getParameter("page"));
        int pageSize = PageResult.normalizePageSize(request.getParameter("size"));

        PageResult<User> pageResult = userDao.searchEmployees(
                searchName, searchEmail, searchStatus, page, pageSize);

        request.setAttribute("employees", pageResult.getItems());
        request.setAttribute("empPageResult", pageResult);
        request.setAttribute("searchName", searchName != null ? searchName : "");
        request.setAttribute("searchEmail", searchEmail != null ? searchEmail : "");
        request.setAttribute("searchStatus", searchStatus != null ? searchStatus : "");
        request.setAttribute("hasEmpFilter",
                searchName != null || searchEmail != null || searchStatus != null);
        request.setAttribute("roles", roleDao.findAll());
        request.getRequestDispatcher("/admin/employees.jsp").forward(request, response);
    }

    // Đổ dữ liệu nhân viên cần sửa lên Form
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/employees");
            return;
        }

        User existingUser = userDao.findById(id);
        if (existingUser == null) {
            response.sendRedirect(request.getContextPath() + "/admin/employees");
            return;
        }

        request.setAttribute("selectedEmployee", existingUser);
        request.setAttribute("isEdit", true);
        listEmployees(request, response);
    }

    // Thêm mới nhân viên
    private void insertEmployee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String hoTen = trimOrNull(request.getParameter("hoTen"));
        String email = trimOrNull(request.getParameter("email"));
        String soDienThoai = trimOrNull(request.getParameter("soDienThoai"));
        String matKhau = request.getParameter("matKhau");
        String hinhAnh = trimOrNull(request.getParameter("hinhAnh"));
        String trangThai = trimOrNull(request.getParameter("trangThai"));
        String maVaiTro = trimOrNull(request.getParameter("maVaiTro"));

        if (trangThai == null || trangThai.isEmpty()) trangThai = "HoatDong";
        Role role = roleDao.findById(maVaiTro);

        User newUser = new User(hoTen, email, soDienThoai, matKhau, trangThai, role);
        newUser.setHinhAnh(hinhAnh);

        String validationError = validateEmployee(hoTen, email, matKhau, hinhAnh, role, null, true);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.setAttribute("selectedEmployee", newUser);
            listEmployees(request, response);
            return;
        }

        try {
            userDao.create(newUser);
            response.sendRedirect(request.getContextPath() + "/admin/employees");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi thêm mới nhân viên", ex);
            request.setAttribute("errorMessage", "Không thể thêm nhân viên. Email hoặc số điện thoại có thể đã tồn tại trong hệ thống.");
            request.setAttribute("selectedEmployee", newUser);
            listEmployees(request, response);
        }
    }

    // Cập nhật thông tin nhân viên
    private void updateEmployee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/employees");
            return;
        }

        User user = userDao.findById(id);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/admin/employees");
            return;
        }

        String hoTen = trimOrNull(request.getParameter("hoTen"));
        String email = trimOrNull(request.getParameter("email"));
        String soDienThoai = trimOrNull(request.getParameter("soDienThoai"));
        String matKhau = request.getParameter("matKhau");
        String hinhAnh = trimOrNull(request.getParameter("hinhAnh"));
        String trangThai = trimOrNull(request.getParameter("trangThai"));
        String maVaiTro = trimOrNull(request.getParameter("maVaiTro"));

        if (trangThai == null || trangThai.isEmpty()) trangThai = "HoatDong";
        Role role = roleDao.findById(maVaiTro);

        user.setHoTen(hoTen);
        user.setEmail(email);
        user.setSoDienThoai(soDienThoai);
        if (matKhau != null && !matKhau.trim().isEmpty()) {
            user.setMatKhau(matKhau);
        }
        user.setHinhAnh(hinhAnh);
        user.setTrangThai(trangThai);
        user.setRole(role);

        String validationError = validateEmployee(hoTen, email, matKhau, hinhAnh, role, id, false);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.setAttribute("selectedEmployee", user);
            request.setAttribute("isEdit", true);
            listEmployees(request, response);
            return;
        }

        try {
            userDao.update(user);
            response.sendRedirect(request.getContextPath() + "/admin/employees");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật nhân viên id=" + id, ex);
            request.setAttribute("errorMessage", "Không thể cập nhật nhân viên. Email hoặc số điện thoại có thể đã trùng với tài khoản khác.");
            request.setAttribute("selectedEmployee", user);
            request.setAttribute("isEdit", true);
            listEmployees(request, response);
        }
    }

    // Xóa nhân viên
    private void deleteEmployee(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/employees");
            return;
        }

        try {
            userDao.delete(id);
            response.sendRedirect(request.getContextPath() + "/admin/employees");
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Không thể xóa nhân viên id=" + id, ex);
            request.setAttribute("errorMessage", "Không thể xóa nhân viên này vì đã có dữ liệu chấm công hoặc hóa đơn liên quan.");
            listEmployees(request, response);
        }
    }

    private String validateEmployee(String hoTen, String email, String matKhau, String hinhAnh, Role role,
                                    Integer excludeUserId, boolean isInsert) {
        if (hoTen == null || hoTen.isEmpty()) {
            return "Họ tên nhân viên không được để trống!";
        }
        if (email == null || email.isEmpty()) {
            return "Email nhân viên không được để trống!";
        }
        if (isInsert && (matKhau == null || matKhau.trim().isEmpty())) {
            return "Mật khẩu không được để trống khi tạo tài khoản mới!";
        }
        String imageError = utils.ImageValidationUtils.validateImageReference(hinhAnh);
        if (imageError != null) {
            return imageError;
        }
        if (role == null) {
            return "Vui lòng chọn vai trò hợp lệ!";
        }
        User existingByEmail = userDao.findByEmail(email);
        if (existingByEmail != null && (excludeUserId == null || existingByEmail.getMaNguoiDung() != excludeUserId)) {
            return "Email '" + email + "' đã được sử dụng bởi nhân viên khác!";
        }
        return null;
    }

    private static String trimOrNull(String val) {
        return val != null ? val.trim() : null;
    }

    // Thống kê Nhân Viên Xuất Sắc Nhất theo khoảng ngày và phạm vi đơn hàng
    private void showTopEmployees(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);

        LocalDate localStart = parseLocalDateSafe(request.getParameter("startDate"));
        LocalDate localEnd = parseLocalDateSafe(request.getParameter("endDate"));
        if (localStart != null && localEnd != null && localStart.isAfter(localEnd)) {
            LocalDate tmp = localStart;
            localStart = localEnd;
            localEnd = tmp;
        }

        Date queryStart = localStart != null ? Date.from(localStart.atStartOfDay(zone).toInstant()) : null;
        Date queryEnd = localEnd != null ? Date.from(localEnd.plusDays(1).atStartOfDay(zone).toInstant()) : null;

        String scopeParam = request.getParameter("scope");
        String selectedScope = "paid".equals(scopeParam) ? "paid" : "non_cancelled";

        StringBuilder whereClause = new StringBuilder("o.user IS NOT NULL AND ");
        whereClause.append("paid".equals(selectedScope)
                ? "o.trangThai = 'DaThanhToan'"
                : "o.trangThai <> 'DaHuy'");
        if (queryStart != null) {
            whereClause.append(" AND o.ngayTao >= :startDate");
        }
        if (queryEnd != null) {
            whereClause.append(" AND o.ngayTao < :endDate");
        }

        List<Map<String, Object>> topEmployees = new ArrayList<>();
        long totalOrdersHandled = 0L;
        double totalEmployeeRevenue = 0.0;
        String topEmployeeName = "Chưa có dữ liệu";
        long topEmployeeOrders = 0L;

        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT u.maNguoiDung, u.hoTen, COALESCE(r.tenVaiTro, 'Nhân viên'), u.hinhAnh, " +
                    "COUNT(o.maHoaDon), COALESCE(SUM(o.tongTien), 0.0) " +
                    "FROM Order o JOIN o.user u LEFT JOIN u.role r " +
                    "WHERE " + whereClause + " " +
                    "GROUP BY u.maNguoiDung, u.hoTen, r.tenVaiTro, u.hinhAnh " +
                    "ORDER BY COUNT(o.maHoaDon) DESC, SUM(o.tongTien) DESC";

            TypedQuery<Object[]> query = em.createQuery(jpql, Object[].class);
            if (queryStart != null) {
                query.setParameter("startDate", queryStart);
            }
            if (queryEnd != null) {
                query.setParameter("endDate", queryEnd);
            }

            List<Object[]> rows = query.getResultList();
            for (Object[] row : rows) {
                long orderCount = row[4] != null ? ((Number) row[4]).longValue() : 0L;
                double revenue = row[5] != null ? ((Number) row[5]).doubleValue() : 0.0;
                totalOrdersHandled += orderCount;
                totalEmployeeRevenue += revenue;
            }

            for (int i = 0; i < rows.size(); i++) {
                Object[] row = rows.get(i);
                int id = row[0] != null ? ((Number) row[0]).intValue() : 0;
                String name = row[1] != null ? String.valueOf(row[1]) : "";
                String roleName = row[2] != null ? String.valueOf(row[2]) : "Nhân viên";
                String avatar = row[3] != null ? String.valueOf(row[3]).trim() : "";
                if (avatar.isEmpty()) {
                    avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100";
                } else if (!avatar.startsWith("http") && !avatar.startsWith("data:") && !avatar.startsWith("/")) {
                    avatar = request.getContextPath() + "/admin/images/" + avatar;
                }

                long orderCount = row[4] != null ? ((Number) row[4]).longValue() : 0L;
                double revenue = row[5] != null ? ((Number) row[5]).doubleValue() : 0.0;
                double avgOrderValue = orderCount > 0 ? revenue / orderCount : 0.0;
                double sharePercent = totalOrdersHandled > 0
                        ? Math.round((orderCount * 1000.0) / totalOrdersHandled) / 10.0
                        : 0.0;

                if (i == 0) {
                    topEmployeeName = name;
                    topEmployeeOrders = orderCount;
                }

                Map<String, Object> item = new HashMap<>();
                item.put("rank", i + 1);
                item.put("id", id);
                item.put("name", name);
                item.put("role", roleName);
                item.put("avatar", avatar);
                item.put("orderCount", orderCount);
                item.put("avgOrderValue", avgOrderValue);
                item.put("sharePercent", sharePercent);
                item.put("revenue", revenue);
                topEmployees.add(item);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi thống kê nhân viên xuất sắc nhất", ex);
            request.setAttribute("errorMessage", "Không thể tải dữ liệu thống kê nhân viên xuất sắc. Vui lòng thử lại.");
        } finally {
            em.close();
        }

        // Dựng JSON biểu đồ (Top 8 cho cột & doanh thu, Top 5 + Khác cho tròn Doughnut)
        StringBuilder labelsJson = new StringBuilder("[");
        StringBuilder ordersJson = new StringBuilder("[");
        StringBuilder revenueJson = new StringBuilder("[");
        int barLimit = Math.min(8, topEmployees.size());
        for (int i = 0; i < barLimit; i++) {
            Map<String, Object> emp = topEmployees.get(i);
            if (i > 0) {
                labelsJson.append(',');
                ordersJson.append(',');
                revenueJson.append(',');
            }
            labelsJson.append('"').append(escapeJson((String) emp.get("name"))).append('"');
            ordersJson.append(emp.get("orderCount"));
            double rev = ((Number) emp.get("revenue")).doubleValue();
            revenueJson.append(BigDecimal.valueOf(rev).stripTrailingZeros().toPlainString());
        }
        labelsJson.append(']');
        ordersJson.append(']');
        revenueJson.append(']');

        StringBuilder shareJson = new StringBuilder("[");
        int shareLimit = Math.min(5, topEmployees.size());
        long top5OrdersSum = 0L;
        for (int i = 0; i < shareLimit; i++) {
            Map<String, Object> emp = topEmployees.get(i);
            long orders = ((Number) emp.get("orderCount")).longValue();
            top5OrdersSum += orders;
            double pct = totalOrdersHandled > 0
                    ? Math.round((orders * 1000.0) / totalOrdersHandled) / 10.0
                    : 0.0;
            if (i > 0) shareJson.append(',');
            shareJson.append("{\"label\":\"").append(escapeJson((String) emp.get("name")))
                     .append("\",\"orders\":").append(orders)
                     .append(",\"pct\":").append(pct).append('}');
        }
        if (topEmployees.size() > 5) {
            long otherOrders = Math.max(0L, totalOrdersHandled - top5OrdersSum);
            double otherPct = totalOrdersHandled > 0
                    ? Math.round((otherOrders * 1000.0) / totalOrdersHandled) / 10.0
                    : 0.0;
            shareJson.append(",{\"label\":\"Khác\",\"orders\":").append(otherOrders)
                     .append(",\"pct\":").append(otherPct).append('}');
        }
        shareJson.append(']');

        request.setAttribute("startDateStr", localStart != null ? localStart.toString() : "");
        request.setAttribute("endDateStr", localEnd != null ? localEnd.toString() : "");
        request.setAttribute("currentMonthStart", today.withDayOfMonth(1).toString());
        request.setAttribute("currentMonthEnd", today.toString());
        request.setAttribute("selectedScope", selectedScope);
        request.setAttribute("topEmployees", topEmployees);
        request.setAttribute("rankedStaffCount", topEmployees.size());
        request.setAttribute("totalOrdersHandled", totalOrdersHandled);
        request.setAttribute("totalEmployeeRevenue", totalEmployeeRevenue);
        request.setAttribute("topEmployeeName", topEmployeeName);
        request.setAttribute("topEmployeeOrders", topEmployeeOrders);
        request.setAttribute("chartLabelsJson", labelsJson.toString());
        request.setAttribute("chartOrdersJson", ordersJson.toString());
        request.setAttribute("chartRevenueJson", revenueJson.toString());
        request.setAttribute("chartShareJson", shareJson.toString());

        request.getRequestDispatcher("/admin/employee-top.jsp").forward(request, response);
    }

    private static LocalDate parseLocalDateSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '/': sb.append("\\/"); break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < ' ') {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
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
