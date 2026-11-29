package utils;

import entity.ChatMessage;
import entity.ChatSession;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Helper chuyển đổi đối tượng ChatSession / ChatMessage sang JSON an toàn, tránh trùng lặp giữa các Servlet.
 */
public final class ChatJsonUtils {

    private ChatJsonUtils() {
    }

    public static String formatTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("HH:mm").format(date);
    }

    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM HH:mm").format(date);
    }

    public static String toSessionJson(ChatSession s) {
        if (s == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(320);
        sb.append("{");
        sb.append("\"id\":").append(s.getMaPhien()).append(",");
        sb.append("\"tableId\":").append(s.getMaBan() != null ? s.getMaBan() : "null").append(",");
        sb.append("\"tableName\":\"").append(JsonUtils.escape(s.getTenBan())).append("\",");
        sb.append("\"channel\":\"").append(JsonUtils.escape(s.getChannelType())).append("\",");
        sb.append("\"customerName\":\"").append(JsonUtils.escape(s.getTenKhachHang())).append("\",");
        sb.append("\"customerPhone\":\"").append(JsonUtils.escape(s.getSoDienThoai())).append("\",");
        sb.append("\"displayLabel\":\"").append(JsonUtils.escape(s.getDisplayLabel())).append("\",");
        sb.append("\"returningCustomer\":").append(s.isKhachCu()).append(",");
        sb.append("\"previousOrders\":").append(s.getSoDonCu()).append(",");
        sb.append("\"loyaltyPoints\":").append(s.getDiemTichLuy()).append(",");
        sb.append("\"status\":\"").append(JsonUtils.escape(s.getTrangThai())).append("\",");
        sb.append("\"staffName\":\"").append(JsonUtils.escape(s.getTenNhanVienPhuTrach())).append("\",");
        sb.append("\"lastMessage\":\"").append(JsonUtils.escape(s.getTinNhanCuoi())).append("\",");
        sb.append("\"unreadStaff\":").append(s.getChuaDocNhanVien()).append(",");
        sb.append("\"unreadCustomer\":").append(s.getChuaDocKhach()).append(",");
        sb.append("\"updatedTime\":\"").append(JsonUtils.escape(formatTime(s.getCapNhatLuc()))).append("\",");
        sb.append("\"updatedDateTime\":\"").append(JsonUtils.escape(formatDateTime(s.getCapNhatLuc()))).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toMessageJson(ChatMessage m) {
        if (m == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(256);
        sb.append("{");
        sb.append("\"id\":").append(m.getMaTinNhan()).append(",");
        sb.append("\"sessionId\":").append(m.getMaPhien()).append(",");
        sb.append("\"sender\":\"").append(JsonUtils.escape(m.getNguoiGui())).append("\",");
        sb.append("\"senderName\":\"").append(JsonUtils.escape(m.getTenNguoiGui())).append("\",");
        sb.append("\"dishName\":\"").append(JsonUtils.escape(m.getTenMonLienQuan())).append("\",");
        sb.append("\"content\":\"").append(JsonUtils.escape(m.getNoiDung())).append("\",");
        sb.append("\"read\":").append(m.isDaDoc()).append(",");
        sb.append("\"time\":\"").append(JsonUtils.escape(formatTime(m.getThoiGianGui()))).append("\",");
        sb.append("\"dateTime\":\"").append(JsonUtils.escape(formatDateTime(m.getThoiGianGui()))).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toMessageListJson(List<ChatMessage> list) {
        StringBuilder sb = new StringBuilder("[");
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toMessageJson(list.get(i)));
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public static String toSessionListJson(List<ChatSession> list) {
        StringBuilder sb = new StringBuilder("[");
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toSessionJson(list.get(i)));
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
