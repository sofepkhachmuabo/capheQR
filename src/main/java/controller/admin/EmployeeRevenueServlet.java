package controller.admin;

import dao.UserDao;
import entity.Order;
import entity.User;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.JpaUtils;
import utils.JsonUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet quản lý và thống kê doanh thu theo từng nhân viên (/admin/employee-revenue).
 * Hỗ trợ lọc theo khoảng thời gian và lọc chi tiết theo nhân viên.
 */
@WebServlet("/admin/employee-revenue")
public class EmployeeRevenueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(EmployeeRevenueServlet.class.getName());
    private static final DateTimeFormatter DATE_PARAM_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        userDao = new UserDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String startStr = request.getParameter("startDate");
        String endStr = request.getParameter("endDate");
        String empIdStr = request.getParameter("employeeId");

        Integer selectedEmpId = null;
        if (empIdStr != null && !empIdStr.trim().isEmpty() && !"all".equalsIgnoreCase(empIdStr.trim())) {
            try {
                selectedEmpId = Integer.parseInt(empIdStr.trim());
            } catch (NumberFormatException ignored) {
                selectedEmpId = null;
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate startLocal = parseLocalDateOrDefault(startStr, today.withDayOfMonth(1));
        LocalDate endLocal = parseLocalDateOrDefault(endStr, today);
        if (startLocal.isAfter(endLocal)) {
            LocalDate tmp = startLocal;
            startLocal = endLocal;
            endLocal = tmp;
        }

        ZoneId zone = ZoneId.systemDefault();
        Date startDate = Date.from(startLocal.atStartOfDay(zone).toInstant());
        Date endDate = Date.from(endLocal.atTime(LocalTime.MAX).atZone(zone).toInstant());

        request.setAttribute("startDateStr", DATE_PARAM_FMT.format(startLocal));
        request.setAttribute("endDateStr", DATE_PARAM_FMT.format(endLocal));
        request.setAttribute("selectedEmpId", selectedEmpId);

        List<User> employeeList = userDao.findAll();
        request.setAttribute("employeeList", employeeList);

        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpqlEmpStats = "SELECT o.user.maNguoiDung, COUNT(o), COALESCE(SUM(o.tongTien), 0.0) " +
                                  "FROM Order o " +
                                  "WHERE o.trangThai = 'DaThanhToan' " +
                                  "AND o.user IS NOT NULL " +
                                  "AND o.ngayTao >= :startDate AND o.ngayTao <= :endDate " +
                                  "GROUP BY o.user.maNguoiDung";

            List<Object[]> empStatsRaw = em.createQuery(jpqlEmpStats, Object[].class)
                                           .setParameter("startDate", startDate)
                                           .setParameter("endDate", endDate)
                                           .getResultList();

            Map<Integer, Long> ordersMap = new HashMap<>();
            Map<Integer, Double> revenueMap = new HashMap<>();
            for (Object[] row : empStatsRaw) {
                Integer empId = (Integer) row[0];
                Long orders = ((Number) row[1]).longValue();
                Double revenue = ((Number) row[2]).doubleValue();
                ordersMap.put(empId, orders);
                revenueMap.put(empId, revenue);
            }

            String jpqlCancelled = "SELECT o.user.maNguoiDung, COUNT(o) FROM Order o " +
                                   "WHERE o.trangThai = 'DaHuy' " +
                                   "AND o.user IS NOT NULL " +
                                   "AND o.ngayTao >= :startDate AND o.ngayTao <= :endDate " +
                                   "GROUP BY o.user.maNguoiDung";

            List<Object[]> cancelledRaw = em.createQuery(jpqlCancelled, Object[].class)
                                            .setParameter("startDate", startDate)
                                            .setParameter("endDate", endDate)
                                            .getResultList();

            Map<Integer, Long> cancelledMap = new HashMap<>();
            for (Object[] row : cancelledRaw) {
                cancelledMap.put((Integer) row[0], ((Number) row[1]).longValue());
            }

            String jpqlQrOnly = "SELECT COUNT(o), COALESCE(SUM(o.tongTien), 0.0) FROM Order o " +
                                "WHERE o.trangThai = 'DaThanhToan' " +
                                "AND o.user IS NULL " +
                                "AND o.ngayTao >= :startDate AND o.ngayTao <= :endDate";
            Object[] qrResult = em.createQuery(jpqlQrOnly, Object[].class)
                                  .setParameter("startDate", startDate)
                                  .setParameter("endDate", endDate)
                                  .getSingleResult();

            long qrOrders = qrResult[0] != null ? ((Number) qrResult[0]).longValue() : 0L;
            double qrRevenue = qrResult[1] != null ? ((Number) qrResult[1]).doubleValue() : 0.0;
            request.setAttribute("qrOrders", qrOrders);
            request.setAttribute("qrRevenue", qrRevenue);

            double totalStaffRevenue = 0.0;
            long totalStaffOrders = 0L;
            List<Map<String, Object>> staffReportList = new ArrayList<>();
            String topSellerName = "Chưa có";
            double maxRevenue = 0.0;

            for (User u : employeeList) {
                int id = u.getMaNguoiDung();
                long completedCount = ordersMap.getOrDefault(id, 0L);
                double rev = revenueMap.getOrDefault(id, 0.0);
                long cancelCount = cancelledMap.getOrDefault(id, 0L);

                totalStaffRevenue += rev;
                totalStaffOrders += completedCount;

                if (rev > maxRevenue) {
                    maxRevenue = rev;
                    topSellerName = u.getHoTen();
                }

                Map<String, Object> empRow = new HashMap<>();
                empRow.put("id", id);
                empRow.put("name", u.getHoTen());
                empRow.put("email", u.getEmail());
                empRow.put("phone", u.getSoDienThoai());
                empRow.put("role", u.getRole() != null ? u.getRole().getTenVaiTro() : "Nhân viên");
                empRow.put("avatar", u.getHinhAnh());
                empRow.put("completedOrders", completedCount);
                empRow.put("cancelledOrders", cancelCount);
                empRow.put("revenue", rev);
                empRow.put("aov", completedCount > 0 ? rev / completedCount : 0.0);
                staffReportList.add(empRow);
            }

            staffReportList.sort((a, b) -> Double.compare((Double) b.get("revenue"), (Double) a.get("revenue")));

            for (Map<String, Object> empRow : staffReportList) {
                double rev = (Double) empRow.get("revenue");
                double pct = totalStaffRevenue > 0 ? (rev / totalStaffRevenue) * 100.0 : 0.0;
                empRow.put("percentage", Math.round(pct * 10.0) / 10.0);
            }

            request.setAttribute("staffReportList", staffReportList);
            request.setAttribute("totalStaffRevenue", totalStaffRevenue);
            request.setAttribute("totalStaffOrders", totalStaffOrders);
            request.setAttribute("topSellerName", topSellerName);
            request.setAttribute("avgAov", totalStaffOrders > 0 ? totalStaffRevenue / totalStaffOrders : 0.0);

            StringBuilder labelsJson = new StringBuilder("[");
            StringBuilder revenueJson = new StringBuilder("[");
            StringBuilder ordersJson = new StringBuilder("[");
            boolean first = true;
            for (Map<String, Object> row : staffReportList) {
                double rev = (Double) row.get("revenue");
                long comp = (Long) row.get("completedOrders");
                if (rev > 0 || comp > 0) {
                    if (!first) {
                        labelsJson.append(",");
                        revenueJson.append(",");
                        ordersJson.append(",");
                    }
                    first = false;
                    labelsJson.append("\"").append(JsonUtils.escape(String.valueOf(row.get("name")))).append("\"");
                    revenueJson.append(Math.round(rev));
                    ordersJson.append(comp);
                }
            }
            labelsJson.append("]");
            revenueJson.append("]");
            ordersJson.append("]");

            request.setAttribute("chartLabelsJson", labelsJson.toString());
            request.setAttribute("chartRevenueJson", revenueJson.toString());
            request.setAttribute("chartOrdersJson", ordersJson.toString());

            StringBuilder jpqlOrders = new StringBuilder(
                "SELECT DISTINCT o FROM Order o " +
                "LEFT JOIN FETCH o.table " +
                "LEFT JOIN FETCH o.user " +
                "LEFT JOIN FETCH o.customer " +
                "WHERE o.ngayTao >= :startDate AND o.ngayTao <= :endDate "
            );
            if (selectedEmpId != null) {
                jpqlOrders.append("AND o.user.maNguoiDung = :selectedEmpId ");
            }
            jpqlOrders.append("ORDER BY o.ngayTao DESC");

            var queryOrders = em.createQuery(jpqlOrders.toString(), Order.class)
                                .setParameter("startDate", startDate)
                                .setParameter("endDate", endDate);
            if (selectedEmpId != null) {
                queryOrders.setParameter("selectedEmpId", selectedEmpId);
            }
            queryOrders.setMaxResults(200);
            request.setAttribute("detailedOrders", queryOrders.getResultList());

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi truy vấn báo cáo doanh thu theo nhân viên", ex);
            request.setAttribute("errorMessage", "Không thể tải dữ liệu báo cáo doanh thu theo nhân viên lúc này.");
            request.setAttribute("chartLabelsJson", "[]");
            request.setAttribute("chartRevenueJson", "[]");
            request.setAttribute("chartOrdersJson", "[]");
        } finally {
            em.close();
        }

        request.getRequestDispatcher("/admin/employee-revenue.jsp").forward(request, response);
    }

    private static LocalDate parseLocalDateOrDefault(String raw, LocalDate fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            return LocalDate.parse(raw.trim(), DATE_PARAM_FMT);
        } catch (Exception e) {
            return fallback;
        }
    }
}
