package utils;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Đối tượng bao gói kết quả phân trang dùng chung cho DAO, Servlet và JSP,
 * kèm các hàm chuẩn hóa tham số phân trang và bộ lọc an toàn chống DoS / Injection.
 */
public class PageResult<T> {

    public static final int DEFAULT_PAGE_SIZE = 5;
    public static final int MAX_PAGE_SIZE = 50;

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final long totalItems;
    private final int totalPages;

    public PageResult(List<T> items, int page, int pageSize, long totalItems) {
        this.pageSize = normalizePageSize(pageSize);
        this.totalItems = Math.max(0L, totalItems);
        this.totalPages = this.totalItems == 0L ? 0 : (int) Math.ceil((double) this.totalItems / this.pageSize);
        int normalizedPage = normalizePage(page);
        if (this.totalPages > 0 && normalizedPage > this.totalPages) {
            normalizedPage = this.totalPages;
        }
        this.page = normalizedPage;
        this.items = items == null ? Collections.emptyList() : Collections.unmodifiableList(items);
    }

    public static int normalizePage(String rawPage) {
        if (rawPage == null || rawPage.trim().isEmpty()) {
            return 1;
        }
        try {
            return normalizePage(Integer.parseInt(rawPage.trim()));
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    public static int normalizePage(int rawPage) {
        return Math.max(1, rawPage);
    }

    public static int normalizePageSize(String rawSize) {
        if (rawSize == null || rawSize.trim().isEmpty()) {
            return DEFAULT_PAGE_SIZE;
        }
        try {
            return normalizePageSize(Integer.parseInt(rawSize.trim()));
        } catch (NumberFormatException ex) {
            return DEFAULT_PAGE_SIZE;
        }
    }

    public static int normalizePageSize(int rawSize) {
        if (rawSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(rawSize, MAX_PAGE_SIZE);
    }

    /**
     * Chuẩn hóa từ khóa tìm kiếm và chuyển sang pattern LIKE không phân biệt hoa/thường,
     * thoát ký tự wildcard để chống lạm dụng % hoặc _.
     */
    public static String toLikePattern(String rawTerm) {
        if (rawTerm == null) {
            return null;
        }
        String trimmed = rawTerm.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        String escaped = trimmed.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + escaped + "%";
    }

    /**
     * Lọc trạng thái theo danh sách whitelist; trả về null nếu rỗng hoặc không hợp lệ.
     */
    public static String normalizeWhitelistedValue(String rawValue, Set<String> allowedValues) {
        if (rawValue == null || allowedValues == null) {
            return null;
        }
        String trimmed = rawValue.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return allowedValues.contains(trimmed) ? trimmed : null;
    }

    public static int clampPage(int requestedPage, long totalItems, int pageSize) {
        int safeSize = normalizePageSize(pageSize);
        int safePage = normalizePage(requestedPage);
        if (totalItems <= 0L) {
            return 1;
        }
        int maxPages = (int) Math.ceil((double) totalItems / safeSize);
        return Math.min(safePage, Math.max(1, maxPages));
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getStartItem() {
        if (totalItems == 0L || items.isEmpty()) {
            return 0;
        }
        return (page - 1) * pageSize + 1;
    }

    public int getEndItem() {
        if (totalItems == 0L || items.isEmpty()) {
            return 0;
        }
        return (page - 1) * pageSize + items.size();
    }

    public boolean isHasPrevious() {
        return page > 1 && totalPages > 0;
    }

    public boolean isHasNext() {
        return page < totalPages;
    }
}
