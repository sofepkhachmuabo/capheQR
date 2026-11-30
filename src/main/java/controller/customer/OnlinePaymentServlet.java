package controller.customer;

import dao.OnlinePaymentDao;
import dao.OnlinePaymentDao.PaymentIntentView;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.JsonUtils;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet quản lý vòng đời phiên Thanh toán Online (Tạo/Tái sử dụng QR với đếm ngược 5 phút,
 * kiểm tra trạng thái xác nhận ngân hàng, hủy phiên) và khóa endpoint tự xác nhận cũ.
 */
@WebServlet({"/payment/online/create", "/payment/online/status", "/payment/online/cancel", "/verify-online-payment"})
public class OnlinePaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(OnlinePaymentServlet.class.getName());

    private OnlinePaymentDao onlinePaymentDao;

    @Override
    public void init() throws ServletException {
        onlinePaymentDao = new OnlinePaymentDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        prepareJsonResponse(response);

        String path = request.getServletPath();
        if (!"/payment/online/status".equals(path)) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            response.getWriter().write("{\"success\":false,\"error\":\"Phương thức không được hỗ trợ.\"}");
            return;
        }

        String txCode = request.getParameter("txCode");
        String token = request.getParameter("token");
        PaymentIntentView view = onlinePaymentDao.getIntentStatus(txCode, token);
        if (view == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"success\":false,\"error\":\"Không tìm thấy phiên thanh toán hoặc token không khớp.\"}");
            return;
        }

        if ("PAID".equals(view.status)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("sessionCustomerName");
                session.removeAttribute("sessionCustomerPhone");
            }
        }

        writeIntentJson(response, view, isSandboxAllowed(request));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        prepareJsonResponse(response);

        String path = request.getServletPath();
        if ("/verify-online-payment".equals(path)) {
            response.setStatus(HttpServletResponse.SC_GONE);
            response.getWriter().write("{\"success\":false,\"error\":\"Luồng tự xác nhận cũ đã bị vô hiệu hóa. Vui lòng quét QR và chờ ngân hàng xác nhận.\"}");
            return;
        }

        if ("/payment/online/cancel".equals(path)) {
            String txCode = request.getParameter("txCode");
            String token = request.getParameter("token");
            PaymentIntentView view = onlinePaymentDao.cancelIntent(txCode, token);
            if (view == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"success\":false,\"error\":\"Không tìm thấy phiên thanh toán để hủy.\"}");
                return;
            }
            writeIntentJson(response, view, isSandboxAllowed(request));
            return;
        }

        if ("/payment/online/create".equals(path)) {
            handleCreateOrReuse(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        response.getWriter().write("{\"success\":false,\"error\":\"Endpoint không tồn tại.\"}");
    }

    private void handleCreateOrReuse(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(true);
        String orderChannel = request.getParameter("orderChannel");
        boolean isQrMode = "qr".equalsIgnoreCase(orderChannel)
                && "qr".equals(session.getAttribute("menuMode"));

        String tableIdStr = request.getParameter("tableId");
        if ((tableIdStr == null || tableIdStr.trim().isEmpty()) && isQrMode) {
            Object sessTableId = session.getAttribute("sessionTableId");
            if (sessTableId != null) {
                tableIdStr = String.valueOf(sessTableId);
            }
        }

        int requestedPoints = 0;
        try {
            String pts = request.getParameter("usePoints");
            if (pts != null && !pts.trim().isEmpty()) {
                requestedPoints = Integer.parseInt(pts.trim());
            }
        } catch (NumberFormatException ignored) {
            requestedPoints = 0;
        }

        try {
            PaymentIntentView view = onlinePaymentDao.createOrReuseIntent(
                    request.getParameter("idempotencyKey"),
                    request.getParameter("customerName"),
                    request.getParameter("customerPhone"),
                    request.getParameter("note"),
                    isQrMode,
                    request.getParameter("orderType"),
                    tableIdStr,
                    requestedPoints,
                    request.getParameterValues("drinkIds"),
                    request.getParameterValues("quantities"),
                    request.getParameterValues("sizes")
            );
            writeIntentJson(response, view, isSandboxAllowed(request));
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"" + JsonUtils.escape(e.getMessage()) + "\"}");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi khởi tạo thanh toán Online", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"error\":\"Hệ thống đang bận, chưa thể tạo mã thanh toán Online.\"}");
        }
    }

    /**
     * Chỉ bật chế độ giả lập Sandbox khi request xuất phát từ localhost VÀ
     * (đã đăng nhập Admin hoặc bật PAYMENT_DEV_SIMULATOR=true hoặc chưa cấu hình Webhook secret trên môi trường dev).
     */
    public static boolean isSandboxAllowed(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        String remote = request.getRemoteAddr();
        boolean isLoopback = "127.0.0.1".equals(remote)
                || "0:0:0:0:0:0:0:1".equals(remote)
                || "::1".equals(remote);
        if (!isLoopback) {
            return false;
        }
        HttpSession session = request.getSession(false);
        boolean isAdminSession = session != null && (Boolean.TRUE.equals(session.getAttribute("hasAdminAccess"))
                || session.getAttribute("adminEmail") != null
                || session.getAttribute("adminUser") != null);
        boolean simulatorFlag = "true".equalsIgnoreCase(OnlinePaymentDao.getConfig("PAYMENT_DEV_SIMULATOR", "false"));
        boolean noProdSecret = OnlinePaymentDao.getConfig("PAYMENT_WEBHOOK_SECRET", "").isEmpty();
        return isAdminSession || simulatorFlag || noProdSecret;
    }

    private static void prepareJsonResponse(HttpServletResponse response) {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    }

    private static void writeIntentJson(HttpServletResponse response, PaymentIntentView view, boolean sandboxEnabled)
            throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":true,");
        json.append("\"txCode\":\"").append(JsonUtils.escape(view.txCode)).append("\",");
        json.append("\"statusToken\":\"").append(JsonUtils.escape(view.statusToken)).append("\",");
        json.append("\"status\":\"").append(JsonUtils.escape(view.status)).append("\",");
        json.append("\"amount\":").append(view.amount).append(",");
        json.append("\"receivedAmount\":").append(view.receivedAmount != null ? view.receivedAmount : "null").append(",");
        json.append("\"orderId\":").append(view.orderId != null ? view.orderId : "null").append(",");
        json.append("\"expiresAt\":").append(view.expiresAtMs).append(",");
        json.append("\"serverNow\":").append(view.serverNowMs).append(",");
        json.append("\"qrUrl\":\"").append(JsonUtils.escape(view.qrUrl)).append("\",");
        json.append("\"bankCode\":\"").append(JsonUtils.escape(view.bankCode)).append("\",");
        json.append("\"bankAccount\":\"").append(JsonUtils.escape(view.bankAccount)).append("\",");
        json.append("\"bankOwner\":\"").append(JsonUtils.escape(view.bankOwner)).append("\",");
        json.append("\"reused\":").append(view.reused).append(",");
        json.append("\"sandboxEnabled\":").append(sandboxEnabled);
        json.append("}");
        response.getWriter().write(json.toString());
    }
}
