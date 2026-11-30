package utils;

import entity.ChatMessage;
import entity.ChatSession;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Helper chuyển đổi đối tượng ChatSession / ChatMessage sang JSON an toàn, tránh trùng lặp giữa các Servlet.
 */
public final class ChatJsonUtils {

    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private ChatJsonUtils() {
    }

    public static String formatTime(Date date) {
        if (date == null) {
            return "";
        }
        return Instant.ofEpochMilli(date.getTime()).atZone(DEFAULT_ZONE).format(TIME_FMT);
    }

    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return Instant.ofEpochMilli(date.getTime()).atZone(DEFAULT_ZONE).format(DATE_TIME_FMT);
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
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        return list.stream().map(ChatJsonUtils::toMessageJson).collect(Collectors.joining(",", "[", "]"));
    }

    public static String toSessionListJson(List<ChatSession> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        return list.stream().map(ChatJsonUtils::toSessionJson).collect(Collectors.joining(",", "[", "]"));
    }
}
