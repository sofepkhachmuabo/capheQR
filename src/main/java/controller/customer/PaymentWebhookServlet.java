package controller.customer;

import dao.OnlinePaymentDao;
import dao.OnlinePaymentDao.PaymentIntentView;
import dao.OnlinePaymentDao.WebhookConfirmResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.JsonUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Webhook nhận thông báo biến động số dư từ cổng SePay (/api/payment/webhook)
 * và endpoint Sandbox có khóa trên localhost (/api/payment/sandbox-confirm) để test E2E.
 */
@WebServlet({"/api/payment/webhook", "/api/payment/sandbox-confirm"})
public class PaymentWebhookServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(PaymentWebhookServlet.class.getName());
    private static final int MAX_BODY_BYTES = 64 * 1024;

    private OnlinePaymentDao onlinePaymentDao;

    @Override
    public void init() throws ServletException {
        onlinePaymentDao = new OnlinePaymentDao();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String path = request.getServletPath();
        if ("/api/payment/sandbox-confirm".equals(path)) {
            handleSandboxConfirm(request, response);
            return;
        }
        handleSePayWebhook(request, response);
    }

    private void handleSePayWebhook(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String expectedSecret = OnlinePaymentDao.getConfig("PAYMENT_WEBHOOK_SECRET", "");
        if (expectedSecret.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().write("{\"success\":false,\"error\":\"Webhook secret chưa được cấu hình trên server.\"}");
            return;
        }

        String providedSecret = extractWebhookSecret(request);
        if (providedSecret.isEmpty() || !constantTimeEquals(expectedSecret, providedSecret)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\":false,\"error\":\"Xác thực Webhook thất bại.\"}");
            return;
        }

        String rawBody = readLimitedBody(request);
        Map<String, String> payload = parseSimpleJsonObject(rawBody);

        String transferType = firstNonEmpty(payload.get("transferType"), request.getParameter("transferType"));
        if (!transferType.isEmpty() && !"in".equalsIgnoreCase(transferType)) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"success\":true,\"ignored\":true,\"reason\":\"Bỏ qua giao dịch tiền ra.\"}");
            return;
        }

        long amount = parsePositiveLong(firstNonEmpty(payload.get("transferAmount"), request.getParameter("transferAmount")));
        String content = firstNonEmpty(payload.get("code"), payload.get("content"),
                payload.get("description"), request.getParameter("content"), request.getParameter("code"));
        String bankRef = firstNonEmpty(payload.get("referenceCode"), payload.get("id"),
                request.getParameter("referenceCode"), request.getParameter("id"));
        String gateway = firstNonEmpty(payload.get("gateway"), request.getParameter("gateway"), "SePay");

        try {
            WebhookConfirmResult res = onlinePaymentDao.confirmPaymentFromBank(content, amount, bankRef, gateway);
            response.setStatus(HttpServletResponse.SC_OK);
            writeConfirmResultJson(response, res);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý SePay Webhook", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"error\":\"Lỗi xử lý giao dịch Webhook.\"}");
        }
    }

    private void handleSandboxConfirm(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!OnlinePaymentServlet.isSandboxAllowed(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"success\":false,\"error\":\"Sandbox Simulator bị khóa ngoài môi trường local.\"}");
            return;
        }

        String txCode = request.getParameter("txCode");
        String token = request.getParameter("token");
        PaymentIntentView intent = onlinePaymentDao.getIntentStatus(txCode, token);
        if (intent == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"success\":false,\"error\":\"Không tìm thấy phiên thanh toán hoặc token không hợp lệ.\"}");
            return;
        }

        long amount = intent.amount;
        String customAmount = request.getParameter("amount");
        if (customAmount != null && !customAmount.trim().isEmpty()) {
            long parsed = parsePositiveLong(customAmount);
            if (parsed > 0) {
                amount = parsed;
            }
        }

        String bankRef = request.getParameter("bankRef");
        if (bankRef == null || bankRef.trim().isEmpty()) {
            bankRef = "SIM-" + intent.txCode;
        }

        try {
            WebhookConfirmResult res = onlinePaymentDao.confirmPaymentFromBank(intent.txCode, amount, bankRef, "SANDBOX_MB");
            writeConfirmResultJson(response, res);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Lỗi Sandbox Confirm cho " + txCode, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"error\":\"Lỗi mô phỏng xác nhận ngân hàng.\"}");
        }
    }

    private static void writeConfirmResultJson(HttpServletResponse response, WebhookConfirmResult res) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":true,");
        json.append("\"matched\":").append(res.matched).append(",");
        json.append("\"duplicate\":").append(res.duplicate).append(",");
        json.append("\"txCode\":\"").append(JsonUtils.escape(res.txCode)).append("\",");
        json.append("\"status\":\"").append(JsonUtils.escape(res.status)).append("\",");
        json.append("\"orderId\":").append(res.createdOrderId != null ? res.createdOrderId : "null").append(",");
        json.append("\"message\":\"").append(JsonUtils.escape(res.message)).append("\"");
        json.append("}");
        response.getWriter().write(json.toString());
    }

    private static String extractWebhookSecret(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && !auth.trim().isEmpty()) {
            String trimmed = auth.trim();
            if (trimmed.regionMatches(true, 0, "Apikey ", 0, 7)) {
                return trimmed.substring(7).trim();
            }
            if (trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
                return trimmed.substring(7).trim();
            }
            return trimmed;
        }
        String customHeader = request.getHeader("X-Webhook-Secret");
        return customHeader != null ? customHeader.trim() : "";
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private static String readLimitedBody(HttpServletRequest request) throws IOException {
        InputStream in = request.getInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[2048];
        int total = 0;
        int read;
        while ((read = in.read(buf)) != -1) {
            total += read;
            if (total > MAX_BODY_BYTES) {
                throw new IOException("Request body vượt quá giới hạn cho phép.");
            }
            out.write(buf, 0, read);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseSimpleJsonObject(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return map;
        }
        Pattern pairPattern = Pattern.compile(
                "\"([A-Za-z0-9_]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(-?\\d+(?:\\.\\d+)?)|true|false|null)"
        );
        Matcher m = pairPattern.matcher(json);
        while (m.find()) {
            String key = m.group(1);
            String strVal = m.group(2);
            String numVal = m.group(3);
            if (strVal != null) {
                map.put(key, unescapeJson(strVal));
            } else if (numVal != null) {
                map.put(key, numVal);
            }
        }
        return map;
    }

    private static String unescapeJson(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static long parsePositiveLong(String raw) {
        if (raw == null || raw.trim().isEmpty()) return 0L;
        try {
            return Math.max(0L, Math.round(Double.parseDouble(raw.trim())));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }
}
