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
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * API Chat phía Khách hàng (Không yêu cầu đăng nhập, định danh an toàn qua danh sách UUID token thuộc HttpSession).
 */
@WebServlet("/chat/customer")
public class CustomerChatServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String SESSION_OWNED_TOKENS_ATTR = "ownedChatTokens";
    private static final int MAX_OWNED_TOKENS = 20;
    private static final String INVALID_TOKEN_MSG = "Phiên trò chuyện không hợp lệ hoặc đã hết hạn.";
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
        prepareJson(request, response);

        String action = request.getParameter("action");
        HttpSession existingSession = request.getSession(false);
        String clientToken = normalizeUuid(request.getParameter("token"));

        if ("sync-context".equalsIgnoreCase(action)) {
            if (clientToken == null) {
                response.getWriter().write("{\"success\":true}");
                return;
            }
            if (!isOwnedToken(existingSession, clientToken)) {
                writeForbiddenReset(response, false);
                return;
            }
            boolean clearTable = "true".equalsIgnoreCase(request.getParameter("clearTable"));
            Integer tableId = clearTable ? null : resolveTableId(request, existingSession);
            String custName = sanitizeText(request.getParameter("customerName"), 100);
            String custPhone = sanitizePhone(request.getParameter("customerPhone"));
            chatDao.updateSessionContext(clientToken, tableId, clearTable, custName, custPhone);
            response.getWriter().write("{\"success\":true}");
            return;
        }

        // Mặc định: poll tin nhắn (tuyệt đối không đọc fallback token từ HttpSession)
        if (clientToken == null) {
            response.getWriter().write("{\"exists\":false,\"unreadCount\":0,\"messages\":[]}");
            return;
        }
        if (!isOwnedToken(existingSession, clientToken)) {
            writeForbiddenReset(response, true);
            return;
        }

        ChatSession chatSession = chatDao.findSessionByToken(clientToken);
        if (chatSession == null) {
            response.getWriter().write("{\"exists\":false,\"token\":\"" + JsonUtils.escape(clientToken) + "\",\"unreadCount\":0,\"messages\":[]}");
            return;
        }

        // Tự động gửi tin nhắn trấn an nếu khách đã đợi > 15s chưa có nhân viên phản hồi
        if (chatDao.checkAndSendWaitAutoReply(chatSession.getMaPhien())) {
            chatSession = chatDao.findSessionById(chatSession.getMaPhien());
        }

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
        json.append("\"token\":\"").append(JsonUtils.escape(clientToken)).append("\",");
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
        prepareJson(request, response);

        String action = request.getParameter("action");

        if ("reset".equalsIgnoreCase(action)) {
            String oldToken = normalizeUuid(request.getParameter("token"));
            revokeOwnedToken(request.getSession(false), oldToken);
            response.getWriter().write("{\"success\":true}");
            return;
        }

        if ("mark-read".equalsIgnoreCase(action)) {
            String clientToken = normalizeUuid(request.getParameter("token"));
            if (clientToken == null) {
                response.getWriter().write("{\"success\":true}");
                return;
            }
            if (!isOwnedToken(request.getSession(false), clientToken)) {
                writeForbiddenReset(response, false);
                return;
            }
            ChatSession chatSession = chatDao.findSessionByToken(clientToken);
            if (chatSession != null) {
                chatDao.markReadByCustomer(chatSession.getMaPhien());
            }
            response.getWriter().write("{\"success\":true}");
            return;
        }

        // action = send
        String content = sanitizeMessage(request.getParameter("message"));
        if (content == null || content.isEmpty()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Vui lòng nhập nội dung tin nhắn.");
            return;
        }
        if (content.length() > 1000) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Tin nhắn tối đa 1000 ký tự.");
            return;
        }

        HttpSession httpSession = request.getSession(true);
        String clientToken = normalizeUuid(request.getParameter("token"));
        String token;
        if (clientToken != null) {
            if (!isOwnedToken(httpSession, clientToken)) {
                writeForbiddenReset(response, false);
                return;
            }
            token = clientToken;
        } else {
            token = UUID.randomUUID().toString();
            registerOwnedToken(httpSession, token);
        }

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
            writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể gửi tin nhắn lúc này. Vui lòng thử lại.");
        }
    }

    private static void prepareJson(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    }

    private static void writeError(HttpServletResponse response, int status, String msg) throws IOException {
        response.setStatus(status);
        response.getWriter().write("{\"success\":false,\"error\":\"" + JsonUtils.escape(msg) + "\"}");
    }

    private static void writeForbiddenReset(HttpServletResponse response, boolean pollFormat) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        if (pollFormat) {
            response.getWriter().write("{\"exists\":false,\"resetRequired\":true,\"unreadCount\":0,\"messages\":[],\"error\":\"" + INVALID_TOKEN_MSG + "\"}");
        } else {
            response.getWriter().write("{\"success\":false,\"resetRequired\":true,\"error\":\"" + INVALID_TOKEN_MSG + "\"}");
        }
    }

    private static String normalizeUuid(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        return UUID_PATTERN.matcher(trimmed).matches() ? trimmed : null;
    }

    @SuppressWarnings("unchecked")
    private static LinkedHashSet<String> getOwnedTokenSet(HttpSession session, boolean create) {
        if (session == null) {
            return null;
        }
        synchronized (session) {
            Object attr = session.getAttribute(SESSION_OWNED_TOKENS_ATTR);
            if (attr instanceof LinkedHashSet<?>) {
                return (LinkedHashSet<String>) attr;
            }
            if (!create) {
                return null;
            }
            LinkedHashSet<String> created = new LinkedHashSet<>();
            session.setAttribute(SESSION_OWNED_TOKENS_ATTR, created);
            return created;
        }
    }

    private static void registerOwnedToken(HttpSession session, String token) {
        if (session == null || token == null) {
            return;
        }
        LinkedHashSet<String> tokens = getOwnedTokenSet(session, true);
        synchronized (tokens) {
            if (tokens.contains(token)) {
                tokens.remove(token);
            } else {
                while (tokens.size() >= MAX_OWNED_TOKENS) {
                    Iterator<String> it = tokens.iterator();
                    if (!it.hasNext()) {
                        break;
                    }
                    it.next();
                    it.remove();
                }
            }
            tokens.add(token);
        }
    }

    private static boolean isOwnedToken(HttpSession session, String token) {
        if (session == null || token == null) {
            return false;
        }
        LinkedHashSet<String> tokens = getOwnedTokenSet(session, false);
        if (tokens == null) {
            return false;
        }
        synchronized (tokens) {
            return tokens.contains(token);
        }
    }

    private static void revokeOwnedToken(HttpSession session, String token) {
        if (session == null) {
            return;
        }
        if (token != null) {
            LinkedHashSet<String> tokens = getOwnedTokenSet(session, false);
            if (tokens != null) {
                synchronized (tokens) {
                    tokens.remove(token);
                }
            }
        }
        session.removeAttribute("customerChatToken");
    }

    private Integer resolveTableId(HttpServletRequest request, HttpSession httpSession) {
        String tableParam = request.getParameter("tableId");
        if (tableParam != null && !tableParam.trim().isEmpty()) {
            int parsed = parseIntSafe(tableParam, 0);
            if (parsed > 0) return parsed;
        }
        if (httpSession == null) {
            return null;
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
