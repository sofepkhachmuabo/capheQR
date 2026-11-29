package controller.customer;

import dao.ChatDao;
import entity.ChatMessage;
import entity.ChatSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.ChatJsonUtils;
import utils.JsonUtils;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * API Chat phía Khách hàng (Không yêu cầu đăng nhập, định danh an toàn qua UUID session token).
 */
@WebServlet("/chat/customer")
public class CustomerChatServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String SESSION_TOKEN_ATTR = "customerChatToken";
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );

    private ChatDao chatDao;

    @Override
    public void init() throws ServletException {
        chatDao = new ChatDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = request.getParameter("action");
        HttpSession httpSession = request.getSession(true);
        String token = resolveToken(httpSession, request.getParameter("token"), false);

        if ("sync-context".equalsIgnoreCase(action)) {
            if (token != null) {
                boolean clearTable = "true".equalsIgnoreCase(request.getParameter("clearTable"));
                Integer tableId = clearTable ? null : resolveTableId(request, httpSession);
                String custName = sanitizeText(request.getParameter("customerName"), 100);
                String custPhone = sanitizePhone(request.getParameter("customerPhone"));
                chatDao.updateSessionContext(token, tableId, clearTable, custName, custPhone);
            }
            response.getWriter().write("{\"success\":true}");
            return;
        }

        // Mặc định: poll tin nhắn
        if (token == null) {
            response.getWriter().write("{\"exists\":false,\"unreadCount\":0,\"messages\":[]}");
            return;
        }

        ChatSession chatSession = chatDao.findSessionByToken(token);
        if (chatSession == null) {
            response.getWriter().write("{\"exists\":false,\"token\":\"" + JsonUtils.escape(token) + "\",\"unreadCount\":0,\"messages\":[]}");
            return;
        }

        // Tự động gửi tin nhắn trấn an nếu khách đã đợi > 15s chưa có nhân viên phản hồi
        chatDao.checkAndSendWaitAutoReply(chatSession.getMaPhien());
        chatSession = chatDao.findSessionById(chatSession.getMaPhien());

        int afterId = parseIntSafe(request.getParameter("afterId"), 0);
        boolean markRead = "true".equalsIgnoreCase(request.getParameter("markRead"));
        if (markRead && chatSession.getChuaDocKhach() > 0) {
            chatDao.markReadByCustomer(chatSession.getMaPhien());
            chatSession.setChuaDocKhach(0);
        }

        List<ChatMessage> messages = chatDao.getMessages(chatSession.getMaPhien(), afterId);

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"exists\":true,");
        json.append("\"token\":\"").append(JsonUtils.escape(token)).append("\",");
        json.append("\"sessionId\":").append(chatSession.getMaPhien()).append(",");
        json.append("\"status\":\"").append(JsonUtils.escape(chatSession.getTrangThai())).append("\",");
        json.append("\"channel\":\"").append(JsonUtils.escape(chatSession.getChannelType())).append("\",");
        json.append("\"tableId\":").append(chatSession.getMaBan() != null ? chatSession.getMaBan() : "null").append(",");
        json.append("\"tableName\":\"").append(JsonUtils.escape(chatSession.getTenBan())).append("\",");
        json.append("\"customerName\":\"").append(JsonUtils.escape(chatSession.getTenKhachHang())).append("\",");
        json.append("\"unreadCount\":").append(chatSession.getChuaDocKhach()).append(",");
        json.append("\"messages\":").append(ChatJsonUtils.toMessageListJson(messages));
        json.append("}");
        response.getWriter().write(json.toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = request.getParameter("action");
        HttpSession httpSession = request.getSession(true);

        if ("reset".equalsIgnoreCase(action)) {
            String freshToken = UUID.randomUUID().toString();
            httpSession.setAttribute(SESSION_TOKEN_ATTR, freshToken);
            response.getWriter().write("{\"success\":true,\"token\":\"" + JsonUtils.escape(freshToken) + "\"}");
            return;
        }

        if ("mark-read".equalsIgnoreCase(action)) {
            String token = resolveToken(httpSession, request.getParameter("token"), false);
            if (token != null) {
                ChatSession chatSession = chatDao.findSessionByToken(token);
                if (chatSession != null) {
                    chatDao.markReadByCustomer(chatSession.getMaPhien());
                }
            }
            response.getWriter().write("{\"success\":true}");
            return;
        }

        // action = send
        String content = sanitizeMessage(request.getParameter("message"));
        if (content == null || content.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Vui lòng nhập nội dung tin nhắn.\"}");
            return;
        }
        if (content.length() > 1000) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Tin nhắn tối đa 1000 ký tự.\"}");
            return;
        }

        String token = resolveToken(httpSession, request.getParameter("token"), true);
        boolean clearTable = "true".equalsIgnoreCase(request.getParameter("clearTable"));
        Integer tableId = clearTable ? null : resolveTableId(request, httpSession);
        String customerName = sanitizeText(request.getParameter("customerName"), 100);
        String customerPhone = sanitizePhone(request.getParameter("customerPhone"));
        String dishName = sanitizeText(request.getParameter("dishName"), 120);

        try {
            ChatMessage saved = chatDao.addCustomerMessage(token, tableId, customerName, customerPhone, dishName, content);
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"success\":true,");
            json.append("\"token\":\"").append(JsonUtils.escape(token)).append("\",");
            json.append("\"sessionId\":").append(saved.getMaPhien()).append(",");
            json.append("\"message\":").append(ChatJsonUtils.toMessageJson(saved));
            json.append("}");
            response.getWriter().write(json.toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"error\":\"Không thể gửi tin nhắn lúc này. Vui lòng thử lại.\"}");
        }
    }

    private String resolveToken(HttpSession httpSession, String clientToken, boolean createIfMissing) {
        Object sessObj = httpSession.getAttribute(SESSION_TOKEN_ATTR);
        if (sessObj instanceof String && UUID_PATTERN.matcher((String) sessObj).matches()) {
            return (String) sessObj;
        }
        if (clientToken != null && UUID_PATTERN.matcher(clientToken.trim()).matches()) {
            String valid = clientToken.trim();
            httpSession.setAttribute(SESSION_TOKEN_ATTR, valid);
            return valid;
        }
        if (createIfMissing) {
            String generated = UUID.randomUUID().toString();
            httpSession.setAttribute(SESSION_TOKEN_ATTR, generated);
            return generated;
        }
        return null;
    }

    private Integer resolveTableId(HttpServletRequest request, HttpSession httpSession) {
        String tableParam = request.getParameter("tableId");
        if (tableParam != null && !tableParam.trim().isEmpty()) {
            int parsed = parseIntSafe(tableParam, 0);
            if (parsed > 0) return parsed;
        }
        Object sessTable = httpSession.getAttribute("sessionTableId");
        if (sessTable instanceof Number) {
            int id = ((Number) sessTable).intValue();
            return id > 0 ? id : null;
        }
        if (sessTable != null) {
            int parsed = parseIntSafe(String.valueOf(sessTable), 0);
            return parsed > 0 ? parsed : null;
        }
        return null;
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String sanitizeMessage(String raw) {
        if (raw == null) return null;
        String cleaned = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        return cleaned.isEmpty() ? null : cleaned;
    }

    private static String sanitizeText(String raw, int maxLen) {
        if (raw == null) return null;
        String cleaned = raw.replaceAll("<[^>]*>", "").replaceAll("\\s+", " ").trim();
        if (cleaned.isEmpty()) return null;
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }

    private static String sanitizePhone(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("[^0-9+]", "").trim();
        if (digits.isEmpty()) return null;
        return digits.length() > 15 ? digits.substring(0, 15) : digits;
    }
}
