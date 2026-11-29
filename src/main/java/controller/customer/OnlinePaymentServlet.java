package controller.customer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.JsonUtils;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet tạo và xác thực phiên thanh toán Online trước khi khách hàng được phép gửi đơn vào bếp.
 */
@WebServlet("/verify-online-payment")
public class OnlinePaymentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static final String SESS_PAYMENT_TOKEN = "pendingOnlinePaymentToken";
    public static final String SESS_PAYMENT_TX = "pendingOnlinePaymentTx";
    public static final String SESS_PAYMENT_AMOUNT = "pendingOnlinePaymentAmount";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        double amount = 0;
        try {
            amount = Double.parseDouble(request.getParameter("amount"));
        } catch (Exception ignored) {
            amount = 0;
        }

        if (amount <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Số tiền thanh toán không hợp lệ.\"}");
            return;
        }

        String txCode = request.getParameter("transactionCode");
        if (txCode == null || txCode.trim().isEmpty()) {
            txCode = "COW" + (System.currentTimeMillis() % 1000000L);
        } else {
            txCode = txCode.replaceAll("[^A-Za-z0-9_-]", "").trim();
            if (txCode.length() > 32) txCode = txCode.substring(0, 32);
        }

        String token = UUID.randomUUID().toString();
        HttpSession session = request.getSession(true);
        session.setAttribute(SESS_PAYMENT_TOKEN, token);
        session.setAttribute(SESS_PAYMENT_TX, txCode);
        session.setAttribute(SESS_PAYMENT_AMOUNT, amount);

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":true,");
        json.append("\"paymentToken\":\"").append(JsonUtils.escape(token)).append("\",");
        json.append("\"transactionCode\":\"").append(JsonUtils.escape(txCode)).append("\",");
        json.append("\"amount\":").append(Math.round(amount));
        json.append("}");
        response.getWriter().write(json.toString());
    }
}
