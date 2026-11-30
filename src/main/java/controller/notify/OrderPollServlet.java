package controller.notify;

import entity.Order;
import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.JpaUtils;
import utils.JsonUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servlet phục vụ tự động kiểm tra và thông báo đơn hàng mới / đơn gộp / thay đổi hóa đơn (Real-time polling).
 * Cho phép cả trang Admin và Nhân viên nhận thông báo và cập nhật dữ liệu tự động mà không cần bấm F5.
 */
@WebServlet("/notify/orders/poll")
public class OrderPollServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        int lastOrderId = parsePositiveInt(request.getParameter("lastOrderId"));
        int lastDetailId = parsePositiveInt(request.getParameter("lastDetailId"));

        EntityManager em = JpaUtils.getEntityManager();
        try {
            // 1. Gom 7 chỉ số Order vào 1 câu JPQL aggregate + 2 chỉ số OrderDetail vào 1 câu JPQL
            Object[] orderStats = em.createQuery(
                    "SELECT COALESCE(MAX(o.maHoaDon), 0), " +
                    "COALESCE(SUM(CASE WHEN o.trangThai NOT IN ('DaThanhToan', 'DaHuy') THEN o.tongTien ELSE 0.0 END), 0.0), " +
                    "SUM(CASE WHEN o.trangThai = 'ChoThanhToan' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN o.trangThai = 'DangCheBien' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN o.trangThai = 'DaGiao' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN o.trangThai = 'DaThanhToan' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN o.trangThai = 'DaHuy' THEN 1 ELSE 0 END) " +
                    "FROM Order o",
                    Object[].class
            ).getSingleResult();

            Object[] detailStats = em.createQuery(
                    "SELECT COALESCE(MAX(d.maChiTiet), 0), COUNT(d) FROM OrderDetail d",
                    Object[].class
            ).getSingleResult();

            int maxOrderId = toInt(orderStats[0]);
            long activeTotalSum = orderStats[1] != null ? Math.round(((Number) orderStats[1]).doubleValue()) : 0L;
            long choThanhToan = toLong(orderStats[2]);
            long dangCheBien = toLong(orderStats[3]);
            long daGiao = toLong(orderStats[4]);
            long daThanhToan = toLong(orderStats[5]);
            long daHuy = toLong(orderStats[6]);

            int maxDetailId = toInt(detailStats[0]);
            long detailCount = toLong(detailStats[1]);

            long activeCount = choThanhToan + dangCheBien + daGiao;
            long pendingCount = choThanhToan;

            // 2. Tạo chuỗi hash trạng thái toàn diện (bao gồm cả thay đổi khi gộp món / chuyển tiền giữa 2 bill)
            String statusHash = maxOrderId + "_" + maxDetailId + "_" + detailCount + "_" + activeTotalSum + "_"
                    + choThanhToan + "_" + dangCheBien + "_" + daGiao + "_" + daThanhToan + "_" + daHuy;

            boolean hasNew = (maxOrderId > lastOrderId) && (lastOrderId > 0);
            boolean hasMerged = (maxDetailId > lastDetailId) && (lastDetailId > 0) && (lastOrderId > 0);

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"maxOrderId\":").append(maxOrderId).append(",");
            json.append("\"maxDetailId\":").append(maxDetailId).append(",");
            json.append("\"activeCount\":").append(activeCount).append(",");
            json.append("\"pendingCount\":").append(pendingCount).append(",");
            json.append("\"statusHash\":\"").append(statusHash).append("\",");
            json.append("\"hasNew\":").append(hasNew).append(",");
            json.append("\"hasMerged\":").append(hasMerged);

            if (hasNew) {
                String jpqlNewOrders = "SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.table "
                        + "WHERE o.maHoaDon > :lastId ORDER BY o.maHoaDon DESC";
                List<Order> newOrders = em.createQuery(jpqlNewOrders, Order.class)
                                          .setParameter("lastId", lastOrderId)
                                          .getResultList();
                json.append(",\"newOrders\":");
                appendOrderArrayJson(json, newOrders);
            }

            if (hasMerged) {
                String jpqlMergedOrders = "SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.table "
                        + "WHERE o.maHoaDon IN ("
                        + "SELECT DISTINCT d.order.maHoaDon FROM OrderDetail d "
                        + "WHERE d.maChiTiet > :lastDetailId AND d.order.maHoaDon <= :lastOrderId"
                        + ") ORDER BY o.maHoaDon DESC";
                List<Order> mergedOrders = em.createQuery(jpqlMergedOrders, Order.class)
                                             .setParameter("lastDetailId", lastDetailId)
                                             .setParameter("lastOrderId", lastOrderId)
                                             .getResultList();
                json.append(",\"mergedOrders\":");
                appendOrderArrayJson(json, mergedOrders);
            }

            json.append("}");

            PrintWriter out = response.getWriter();
            out.print(json.toString());
            out.flush();
        } finally {
            em.close();
        }
    }

    private static void appendOrderArrayJson(StringBuilder json, List<Order> orders) {
        json.append("[");
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            if (i > 0) json.append(",");
            String customerName = o.getCustomer() != null ? o.getCustomer().getHoTen() : "Khách vãng lai";
            String tableName = ("TaiCho".equals(o.getLoaiHoaDon()) && o.getTable() != null)
                    ? o.getTable().getTenBan()
                    : "";
            boolean paidOnline = "Online".equals(o.getPhuongThucThanhToan())
                    && "DaThanhToanOnline".equals(o.getTrangThaiThanhToan());
            Instant instant = o.getNgayTao() != null ? Instant.ofEpochMilli(o.getNgayTao().getTime()) : Instant.now();
            String timeStr = instant.atZone(DEFAULT_ZONE).format(TIME_FMT);

            json.append("{");
            json.append("\"id\":").append(o.getMaHoaDon()).append(",");
            json.append("\"customer\":\"").append(JsonUtils.escape(customerName)).append("\",");
            json.append("\"table\":\"").append(JsonUtils.escape(tableName)).append("\",");
            json.append("\"total\":").append(Math.round(o.getTongTien())).append(",");
            json.append("\"type\":\"").append("TaiCho".equals(o.getLoaiHoaDon()) ? "Tại quán" : "Mang về").append("\",");
            json.append("\"paidOnline\":").append(paidOnline).append(",");
            json.append("\"time\":\"").append(JsonUtils.escape(timeStr)).append("\"");
            json.append("}");
        }
        json.append("]");
    }

    private static int toInt(Object val) {
        return val != null ? ((Number) val).intValue() : 0;
    }

    private static long toLong(Object val) {
        return val != null ? ((Number) val).longValue() : 0L;
    }

    private static int parsePositiveInt(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0;
        }
        try {
            int v = Integer.parseInt(raw.trim());
            return Math.max(0, v);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
