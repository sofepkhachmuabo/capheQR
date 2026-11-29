package controller.notify;

import dao.ChatDao;
import entity.ChatMessage;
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
 * Servlet phục vụ Real-time Polling thông báo tin nhắn mới từ khách hàng cho Nhân viên và Admin.
 */
@WebServlet("/notify/chat/poll")
public class ChatPollServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private ChatDao chatDao;

    @Override
    public void init() throws ServletException {
        chatDao = new ChatDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        HttpSession session = request.getSession(false);
        boolean authenticated = session != null && (
                session.getAttribute("staffUser") != null ||
                session.getAttribute("adminUser") != null ||
                session.getAttribute("adminEmail") != null
        );
        if (!authenticated) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }

        int lastMessageId = 0;
        String lastMsgParam = request.getParameter("lastMessageId");
        if (lastMsgParam != null && !lastMsgParam.trim().isEmpty()) {
            try {
                lastMessageId = Integer.parseInt(lastMsgParam.trim());
            } catch (NumberFormatException ignored) {
                lastMessageId = 0;
            }
        }

        int maxMessageId = chatDao.getMaxCustomerMessageId();
        int totalUnread = chatDao.countTotalUnreadForStaff();
        int openCount = chatDao.countOpenSessions();
        boolean hasNew = (lastMessageId > 0) && (maxMessageId > lastMessageId);

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"maxMessageId\":").append(maxMessageId).append(",");
        json.append("\"totalUnread\":").append(totalUnread).append(",");
        json.append("\"openCount\":").append(openCount).append(",");
        json.append("\"hasNew\":").append(hasNew);

        if (hasNew) {
            List<ChatMessage> newMsgs = chatDao.getNewCustomerMessagesAfter(lastMessageId, 5);
            json.append(",\"newMessages\":[");
            for (int i = 0; i < newMsgs.size(); i++) {
                ChatMessage m = newMsgs.get(i);
                if (i > 0) json.append(",");
                String customerLabel = m.getTenKhachHang() != null && !m.getTenKhachHang().trim().isEmpty()
                        ? m.getTenKhachHang().trim()
                        : (m.getTenBan() != null ? "Khách " + m.getTenBan() : m.getTenNguoiGui());
                json.append("{");
                json.append("\"id\":").append(m.getMaTinNhan()).append(",");
                json.append("\"sessionId\":").append(m.getMaPhien()).append(",");
                json.append("\"customer\":\"").append(JsonUtils.escape(customerLabel)).append("\",");
                json.append("\"tableName\":\"").append(JsonUtils.escape(m.getTenBan())).append("\",");
                json.append("\"dishName\":\"").append(JsonUtils.escape(m.getTenMonLienQuan())).append("\",");
                json.append("\"content\":\"").append(JsonUtils.escape(m.getNoiDung())).append("\",");
                json.append("\"time\":\"").append(JsonUtils.escape(ChatJsonUtils.formatTime(m.getThoiGianGui()))).append("\"");
                json.append("}");
            }
            json.append("]");
        }

        json.append("}");
        response.getWriter().write(json.toString());
    }
}
