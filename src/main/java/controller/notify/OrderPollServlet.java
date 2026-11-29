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
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Servlet phục vụ tự động kiểm tra và thông báo đơn hàng mới / đơn gộp / thay đổi hóa đơn (Real-time polling).
 * Cho phép cả trang Admin và Nhân viên nhận thông báo và cập nhật dữ liệu tự động mà không cần bấm F5.
 */
@WebServlet("/notify/orders/poll")
public class OrderPollServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        int lastOrderId = parsePositiveInt(request.getParameter("lastOrderId"));
        int lastDetailId = parsePositiveInt(request.getParameter("lastDetailId"));

        EntityManager em = JpaUtils.getEntityManager();
        try {
            // 1. Mã đơn lớn nhất, mã chi tiết món lớn nhất, tổng dòng món và tổng tiền các đơn đang mở
            Integer maxOrderId = em.createQuery("SELECT COALESCE(MAX(o.maHoaDon), 0) FROM Order o", Integer.class).getSingleResult();
            Integer maxDetailId = em.createQuery("SELECT COALESCE(MAX(d.maChiTiet), 0) FROM OrderDetail d", Integer.class).getSingleResult();
            Long detailCount = em.createQuery("SELECT COUNT(d) FROM OrderDetail d", Long.class).getSingleResult();
            Double activeTotalSumObj = em.createQuery(
                    "SELECT COALESCE(SUM(o.tongTien), 0.0) FROM Order o WHERE o.trangThai NOT IN ('DaThanhToan', 'DaHuy')",
                    Double.class
            ).getSingleResult();
            long activeTotalSum = activeTotalSumObj != null ? Math.round(activeTotalSumObj) : 0L;

            // 2. Đếm số lượng đơn hàng theo từng trạng thái cụ thể
            Long choThanhToan = em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.trangThai = 'ChoThanhToan'", Long.class).getSingleResult();
            Long dangCheBien = em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.trangThai = 'DangCheBien'", Long.class).getSingleResult();
            Long daGiao = em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.trangThai = 'DaGiao'", Long.class).getSingleResult();
            Long daThanhToan = em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.trangThai = 'DaThanhToan'", Long.class).getSingleResult();
            Long daHuy = em.createQuery("SELECT COUNT(o) FROM Order o WHERE o.trangThai = 'DaHuy'", Long.class).getSingleResult();

            Long activeCount = choThanhToan + dangCheBien + daGiao;
            Long pendingCount = choThanhToan;

            // 3. Tạo chuỗi hash trạng thái toàn diện (bao gồm cả thay đổi khi gộp món / chuyển tiền giữa 2 bill)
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

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

            if (hasNew) {
                String jpqlNewOrders = "SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.table "
                        + "WHERE o.maHoaDon > :lastId ORDER BY o.maHoaDon DESC";
                List<Order> newOrders = em.createQuery(jpqlNewOrders, Order.class)
                                          .setParameter("lastId", lastOrderId)
                                          .getResultList();
                json.append(",\"newOrders\":");
                appendOrderArrayJson(json, newOrders, sdf);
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
                appendOrderArrayJson(json, mergedOrders, sdf);
            }

            json.append("}");

            PrintWriter out = response.getWriter();
            out.print(json.toString());
            out.flush();
        } finally {
            em.close();
        }
    }

    private static void appendOrderArrayJson(StringBuilder json, List<Order> orders, SimpleDateFormat sdf) {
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
            String timeStr = o.getNgayTao() != null ? sdf.format(o.getNgayTao()) : sdf.format(new java.util.Date());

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
