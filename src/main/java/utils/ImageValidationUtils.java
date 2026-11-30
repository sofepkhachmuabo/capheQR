package utils;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Helper kiểm định đường dẫn, tên file và dữ liệu Base64 hình ảnh theo whitelist an toàn:
 * chỉ chấp nhận định dạng PNG, JPG hoặc JPEG (dung lượng tối đa ~5MB).
 */
public final class ImageValidationUtils {

    /**
     * Ngưỡng độ dài chuỗi Base64 Data URL tương ứng tối đa 5MB nhị phân (~6.99MB sau mã hóa Base64 + header).
     */
    public static final int MAX_BASE64_DATA_URL_LENGTH = 7_200_000;

    private static final Pattern BASE64_BODY_PATTERN = Pattern.compile("^[A-Za-z0-9+/=]+$");
    private static final String ERROR_FORMAT_MESSAGE =
            "Hình ảnh không hợp lệ! Chỉ chấp nhận file hoặc đường dẫn định dạng .PNG, .JPG, .JPEG (tối đa 5MB).";
    private static final String ERROR_SIZE_MESSAGE =
            "Dung lượng ảnh tải lên vượt quá giới hạn tối đa 5MB (chỉ nhận PNG/JPG).";

    private ImageValidationUtils() {
    }

    /**
     * Kiểm tra chuỗi {@code hinhAnh} trước khi lưu vào CSDL.
     *
     * @param rawImage Tên file cục bộ, URL http/https, hoặc Base64 Data URL (cho phép null/rỗng để dùng mặc định).
     * @return {@code null} nếu hợp lệ; chuỗi thông báo lỗi Tiếng Việt nếu không hợp lệ.
     */
    public static String validateImageReference(String rawImage) {
        if (rawImage == null || rawImage.trim().isEmpty()) {
            return null;
        }

        String val = rawImage.trim();
        if (containsUnsafeCharacters(val)) {
            return ERROR_FORMAT_MESSAGE;
        }

        String lower = val.toLowerCase(Locale.ROOT);
        if (lower.startsWith("data:")) {
            return validateBase64DataUrl(val, lower);
        }

        if (lower.contains("javascript:") || lower.contains("vbscript:")) {
            return ERROR_FORMAT_MESSAGE;
        }

        if (hasWhitespace(val)) {
            return ERROR_FORMAT_MESSAGE;
        }

        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return validateUrlExtension(lower);
        }

        return validateLocalPathExtension(lower);
    }

    private static String validateBase64DataUrl(String val, String lower) {
        if (val.length() > MAX_BASE64_DATA_URL_LENGTH) {
            return ERROR_SIZE_MESSAGE;
        }
        String prefix;
        if (lower.startsWith("data:image/png;base64,")) {
            prefix = "data:image/png;base64,";
        } else if (lower.startsWith("data:image/jpeg;base64,")) {
            prefix = "data:image/jpeg;base64,";
        } else {
            return ERROR_FORMAT_MESSAGE;
        }

        String body = val.substring(prefix.length());
        if (body.isEmpty() || !BASE64_BODY_PATTERN.matcher(body).matches()) {
            return ERROR_FORMAT_MESSAGE;
        }
        return null;
    }

    private static String validateUrlExtension(String lowerUrl) {
        int schemeEnd = lowerUrl.indexOf("://");
        String afterScheme = lowerUrl.substring(schemeEnd + 3);
        int pathStart = afterScheme.indexOf('/');
        if (pathStart < 0) {
            return ERROR_FORMAT_MESSAGE;
        }
        String pathOnly = stripQueryAndFragment(afterScheme.substring(pathStart));
        return hasAllowedExtension(pathOnly) ? null : ERROR_FORMAT_MESSAGE;
    }

    private static String validateLocalPathExtension(String lowerPath) {
        String pathOnly = stripQueryAndFragment(lowerPath);
        return hasAllowedExtension(pathOnly) ? null : ERROR_FORMAT_MESSAGE;
    }

    private static String stripQueryAndFragment(String path) {
        int qIdx = path.indexOf('?');
        int hIdx = path.indexOf('#');
        int cutIdx = -1;
        if (qIdx >= 0 && hIdx >= 0) {
            cutIdx = Math.min(qIdx, hIdx);
        } else if (qIdx >= 0) {
            cutIdx = qIdx;
        } else if (hIdx >= 0) {
            cutIdx = hIdx;
        }
        return cutIdx >= 0 ? path.substring(0, cutIdx) : path;
    }

    private static boolean hasAllowedExtension(String cleanPath) {
        if (cleanPath.isEmpty()) {
            return false;
        }
        String fileName = cleanPath;
        int lastSlash = cleanPath.lastIndexOf('/');
        if (lastSlash >= 0) {
            fileName = cleanPath.substring(lastSlash + 1);
        }
        if (fileName.length() <= 4) {
            return false;
        }
        return fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg");
    }

    private static boolean containsUnsafeCharacters(String val) {
        if (val.contains("..") || val.indexOf('\\') >= 0 || val.indexOf('<') >= 0
                || val.indexOf('>') >= 0 || val.indexOf('"') >= 0 || val.indexOf('\'') >= 0) {
            return true;
        }
        for (int i = 0; i < val.length(); i++) {
            if (Character.isISOControl(val.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasWhitespace(String val) {
        for (int i = 0; i < val.length(); i++) {
            if (Character.isWhitespace(val.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
