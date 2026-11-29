package controller.staff;

import dao.ChatDao;
import dao.UserDao;
import entity.ChatMessage;
import entity.ChatSession;
import entity.User;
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

/**
 * Servlet quản lý & phản hồi Chat Khách hàng dành cho Nhân viên (/staff/chat) và Quản trị viên (/admin/chat).
 */
@WebServlet(urlPatterns = {"/staff/chat", "/admin/chat"})
public class StaffChatServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private ChatDao chatDao;
    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        chatDao = new ChatDao();
        userDao = new UserDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if ("sessions".equalsIgnoreCase(action)) {
            response.setContentType("application/json;charset=UTF-8");
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

            String status = request.getParameter("status");
            String channel = request.getParameter("channel");
            String keyword = request.getParameter("q");
            List<ChatSession> sessions = chatDao.listSessionsForStaff(status, channel, keyword, 60);
            int totalUnread = chatDao.countTotalUnreadForStaff();
            int openCount = chatDao.countOpenSessions();

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"totalUnread\":").append(totalUnread).append(",");
            json.append("\"openCount\":").append(openCount).append(",");
            json.append("\"sessions\":").append(ChatJsonUtils.toSessionListJson(sessions));
            json.append("}");
            response.getWriter().write(json.toString());
            return;
        }

        if ("messages".equalsIgnoreCase(action)) {
            response.setContentType("application/json;charset=UTF-8");
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

            int sessionId = parseIntSafe(request.getParameter("sessionId"), 0);
            int afterId = parseIntSafe(request.getParameter("afterId"), 0);
            boolean markRead = !"false".equalsIgnoreCase(request.getParameter("markRead"));

            ChatSession chatSession = sessionId > 0 ? chatDao.findSessionById(sessionId) : null;
            if (chatSession == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"error\":\"Không tìm thấy phiên trò chuyện.\"}");
                return;
            }

            if (markRead && chatSession.getChuaDocNhanVien() > 0) {
                chatDao.markReadByStaff(sessionId);
                chatSession.setChuaDocNhanVien(0);
            }

            List<ChatMessage> messages = chatDao.getMessages(sessionId, afterId);
            int totalUnread = chatDao.countTotalUnreadForStaff();

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"totalUnread\":").append(totalUnread).append(",");
            json.append("\"session\":").append(ChatJsonUtils.toSessionJson(chatSession)).append(",");
            json.append("\"messages\":").append(ChatJsonUtils.toMessageListJson(messages));
            json.append("}");
            response.getWriter().write(json.toString());
            return;
        }

        // Hiển thị trang giao diện Chat
        request.setAttribute("currentTab", "chat");
        request.setAttribute("totalChatUnread", chatDao.countTotalUnreadForStaff());
        request.setAttribute("initialSessionId", parseIntSafe(request.getParameter("sessionId"), 0));

        String servletPath = request.getServletPath();
        if ("/admin/chat".equals(servletPath)) {
            request.getRequestDispatcher("/admin/chat.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/staff/chat.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = request.getParameter("action");
        int sessionId = parseIntSafe(request.getParameter("sessionId"), 0);
        if (sessionId <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Thiếu mã phiên trò chuyện.\"}");
            return;
        }

        if ("mark-read".equalsIgnoreCase(action)) {
            chatDao.markReadByStaff(sessionId);
            response.getWriter().write("{\"success\":true,\"totalUnread\":" + chatDao.countTotalUnreadForStaff() + "}");
            return;
        }

        if ("toggle-status".equalsIgnoreCase(action)) {
            String nextStatus = request.getParameter("status");
            boolean ok = chatDao.updateSessionStatus(sessionId, nextStatus);
            String finalStatus = "DaDong".equalsIgnoreCase(nextStatus) ? "DaDong" : "DangMo";
            response.getWriter().write("{\"success\":" + ok + ",\"status\":\"" + finalStatus + "\"}");
            return;
        }

        // action = send
        User currentUser = resolveCurrentUser(request);
        if (currentUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\":false,\"error\":\"Phiên đăng nhập nhân viên đã hết hạn.\"}");
            return;
        }

        String rawMsg = request.getParameter("message");
        String content = rawMsg != null ? rawMsg.replace("\r\n", "\n").replace('\r', '\n').trim() : "";
        if (content.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Vui lòng nhập nội dung phản hồi.\"}");
            return;
        }
        if (content.length() > 1000) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"error\":\"Tin nhắn tối đa 1000 ký tự.\"}");
            return;
        }

        try {
            ChatMessage saved = chatDao.addStaffMessage(sessionId, currentUser.getMaNguoiDung(), currentUser.getHoTen(), content);
            if (saved == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"success\":false,\"error\":\"Không tìm thấy phiên trò chuyện.\"}");
                return;
            }
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"success\":true,");
            json.append("\"totalUnread\":").append(chatDao.countTotalUnreadForStaff()).append(",");
            json.append("\"message\":").append(ChatJsonUtils.toMessageJson(saved));
            json.append("}");
            response.getWriter().write(json.toString());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"error\":\"Lỗi hệ thống khi gửi phản hồi.\"}");
        }
    }

    private User resolveCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        boolean isAdminRoute = "/admin/chat".equals(request.getServletPath());
        String email = null;
        if (isAdminRoute) {
            email = firstNonBlank(
                    (String) session.getAttribute("adminEmail"),
                    (String) session.getAttribute("adminUser"),
                    (String) session.getAttribute("staffUser")
            );
        } else {
            email = firstNonBlank(
                    (String) session.getAttribute("staffUser"),
                    (String) session.getAttribute("adminEmail"),
                    (String) session.getAttribute("adminUser")
            );
        }
        if (email == null) {
            return null;
        }
        return userDao.findByEmail(email);
    }

    private static String firstNonBlank(String... candidates) {
        for (String c : candidates) {
            if (c != null && !c.trim().isEmpty()) {
                return c.trim();
            }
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
}
