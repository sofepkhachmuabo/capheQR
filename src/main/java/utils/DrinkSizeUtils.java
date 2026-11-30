package utils;

/**
 * Tiện ích chuẩn hóa kích cỡ đồ uống (Size M / Size L) và tính giá chuẩn phía Server.
 * Đảm bảo nguyên tắc bảo mật: mọi đơn giá được tính lại trên Server, không tin giá client gửi lên.
 */
public final class DrinkSizeUtils {

    public static final String SIZE_M = "M";
    public static final String SIZE_L = "L";
    public static final double SIZE_L_SURCHARGE = 5000.0;

    private DrinkSizeUtils() {
    }

    /**
     * Chuẩn hóa size theo whitelist ("M" hoặc "L").
     * Riêng Combo giữ giá trọn gói cố định nên trả về null (không áp dụng size đơn).
     */
    public static String normalizeSize(String rawSize, boolean isCombo) {
        if (isCombo) {
            return null;
        }
        if (rawSize != null && SIZE_L.equalsIgnoreCase(rawSize.trim())) {
            return SIZE_L;
        }
        return SIZE_M;
    }

    /**
     * Tính đơn giá 1 ly dựa trên giá gốc trong DB và size hợp lệ.
     */
    public static double calculateUnitPrice(double basePrice, String normalizedSize, boolean isCombo) {
        if (isCombo) {
            return basePrice;
        }
        String effectiveSize = normalizeSize(normalizedSize, false);
        return SIZE_L.equals(effectiveSize) ? basePrice + SIZE_L_SURCHARGE : basePrice;
    }
}
