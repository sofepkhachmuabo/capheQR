package utils;

import entity.Category;
import entity.Drink;
import entity.SeasonalConfig;
import entity.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Bộ đệm RAM có giới hạn dung lượng và TTL cho dữ liệu thực đơn khách hàng (/menu, /menu-online)
 * và nhị phân ảnh đồ uống (/drink-image), tự động vô hiệu hóa ngay khi dữ liệu thay đổi qua DAO/Service.
 */
public final class MenuCache {

    public static final long MENU_TTL_MS = 60_000L;
    public static final long BEST_SELLER_TTL_MS = 300_000L;
    public static final long IMAGE_TTL_MS = 600_000L;
    public static final int MAX_CACHED_IMAGES = 200;
    public static final int MAX_CACHED_IMAGE_BYTES = 2 * 1024 * 1024;
    private static final int MAX_MAP_KEYS = 16;

    private static final AtomicLong IMAGE_VERSION = new AtomicLong(System.currentTimeMillis());

    private static final ConcurrentHashMap<String, CacheEntry<List<Drink>>> DRINKS_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, CacheEntry<List<Integer>>> BEST_SELLER_CACHE = new ConcurrentHashMap<>();

    private static volatile CacheEntry<List<Category>> categoriesEntry;
    private static volatile CacheEntry<SeasonalConfig> seasonalConfigEntry;
    private static volatile CacheEntry<List<Table>> tablesEntry;

    private static final Object IMAGE_LOCK = new Object();
    private static final Map<Integer, CachedImage> IMAGE_CACHE =
            new LinkedHashMap<>(64, 0.75f, true) {
                private static final long serialVersionUID = 1L;

                @Override
                protected boolean removeEldestEntry(Map.Entry<Integer, CachedImage> eldest) {
                    return size() > MAX_CACHED_IMAGES;
                }
            };

    private MenuCache() {
    }

    public static final class CachedImage {
        private final byte[] data;
        private final String contentType;
        private final String eTag;
        private final long cachedAtMillis;

        public CachedImage(byte[] data, String contentType, String eTag, long cachedAtMillis) {
            this.data = data;
            this.contentType = contentType;
            this.eTag = eTag;
            this.cachedAtMillis = cachedAtMillis;
        }

        public byte[] getData() {
            return data;
        }

        public String getContentType() {
            return contentType;
        }

        public String getETag() {
            return eTag;
        }

        public long getCachedAtMillis() {
            return cachedAtMillis;
        }
    }

    private static final class CacheEntry<T> {
        private final T value;
        private final long cachedAtMillis;

        private CacheEntry(T value, long cachedAtMillis) {
            this.value = value;
            this.cachedAtMillis = cachedAtMillis;
        }

        private boolean isExpired(long ttlMs) {
            return (System.currentTimeMillis() - cachedAtMillis) > ttlMs;
        }
    }

    public static String normalizeContextPath(String contextPath) {
        if (contextPath == null) {
            return "";
        }
        String trimmed = contextPath.trim();
        if (trimmed.isEmpty() || "/".equals(trimmed)) {
            return "";
        }
        if (!trimmed.startsWith("/")) {
            trimmed = "/" + trimmed;
        }
        while (trimmed.endsWith("/") && trimmed.length() > 1) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return "/".equals(trimmed) ? "" : trimmed;
    }

    public static long getImageVersion() {
        return IMAGE_VERSION.get();
    }

    public static List<Drink> getDrinks(String contextPath) {
        String key = normalizeContextPath(contextPath);
        CacheEntry<List<Drink>> entry = DRINKS_CACHE.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(MENU_TTL_MS)) {
            DRINKS_CACHE.remove(key, entry);
            return null;
        }
        return entry.value;
    }

    public static void putDrinks(String contextPath, List<Drink> drinks) {
        if (drinks == null) {
            return;
        }
        String key = normalizeContextPath(contextPath);
        if (DRINKS_CACHE.size() >= MAX_MAP_KEYS && !DRINKS_CACHE.containsKey(key)) {
            DRINKS_CACHE.clear();
        }
        DRINKS_CACHE.put(key, new CacheEntry<>(Collections.unmodifiableList(new ArrayList<>(drinks)), System.currentTimeMillis()));
    }

    public static List<Category> getCategories() {
        CacheEntry<List<Category>> entry = categoriesEntry;
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(MENU_TTL_MS)) {
            categoriesEntry = null;
            return null;
        }
        return entry.value;
    }

    public static void putCategories(List<Category> categories) {
        if (categories == null) {
            return;
        }
        categoriesEntry = new CacheEntry<>(Collections.unmodifiableList(new ArrayList<>(categories)), System.currentTimeMillis());
    }

    public static SeasonalConfig getSeasonalConfig() {
        CacheEntry<SeasonalConfig> entry = seasonalConfigEntry;
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(MENU_TTL_MS)) {
            seasonalConfigEntry = null;
            return null;
        }
        return entry.value;
    }

    public static void putSeasonalConfig(SeasonalConfig config) {
        if (config == null) {
            return;
        }
        seasonalConfigEntry = new CacheEntry<>(config, System.currentTimeMillis());
    }

    public static List<Table> getTables() {
        CacheEntry<List<Table>> entry = tablesEntry;
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(MENU_TTL_MS)) {
            tablesEntry = null;
            return null;
        }
        return entry.value;
    }

    public static void putTables(List<Table> tables) {
        if (tables == null) {
            return;
        }
        tablesEntry = new CacheEntry<>(Collections.unmodifiableList(new ArrayList<>(tables)), System.currentTimeMillis());
    }

    public static List<Integer> getBestSellerIds(int limit) {
        CacheEntry<List<Integer>> entry = BEST_SELLER_CACHE.get(limit);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(BEST_SELLER_TTL_MS)) {
            BEST_SELLER_CACHE.remove(limit, entry);
            return null;
        }
        return entry.value;
    }

    public static void putBestSellerIds(int limit, List<Integer> ids) {
        if (ids == null) {
            return;
        }
        if (BEST_SELLER_CACHE.size() >= MAX_MAP_KEYS && !BEST_SELLER_CACHE.containsKey(limit)) {
            BEST_SELLER_CACHE.clear();
        }
        BEST_SELLER_CACHE.put(limit, new CacheEntry<>(Collections.unmodifiableList(new ArrayList<>(ids)), System.currentTimeMillis()));
    }

    public static CachedImage getImage(int drinkId) {
        if (drinkId <= 0) {
            return null;
        }
        long now = System.currentTimeMillis();
        synchronized (IMAGE_LOCK) {
            CachedImage entry = IMAGE_CACHE.get(drinkId);
            if (entry == null) {
                return null;
            }
            if ((now - entry.cachedAtMillis) > IMAGE_TTL_MS) {
                IMAGE_CACHE.remove(drinkId);
                return null;
            }
            return entry;
        }
    }

    public static void putImage(int drinkId, byte[] data, String contentType, String eTag) {
        if (drinkId <= 0 || data == null || data.length == 0 || data.length > MAX_CACHED_IMAGE_BYTES
                || contentType == null || contentType.isBlank() || eTag == null || eTag.isBlank()) {
            return;
        }
        CachedImage entry = new CachedImage(data, contentType, eTag, System.currentTimeMillis());
        synchronized (IMAGE_LOCK) {
            IMAGE_CACHE.put(drinkId, entry);
        }
    }

    public static void invalidateDrinks() {
        DRINKS_CACHE.clear();
        BEST_SELLER_CACHE.clear();
        synchronized (IMAGE_LOCK) {
            IMAGE_CACHE.clear();
        }
        IMAGE_VERSION.incrementAndGet();
    }

    public static void invalidateDrink(Integer drinkId) {
        if (drinkId != null) {
            synchronized (IMAGE_LOCK) {
                IMAGE_CACHE.remove(drinkId);
            }
        }
        DRINKS_CACHE.clear();
        BEST_SELLER_CACHE.clear();
        IMAGE_VERSION.incrementAndGet();
    }

    public static void invalidateMenu() {
        DRINKS_CACHE.clear();
        BEST_SELLER_CACHE.clear();
        categoriesEntry = null;
        seasonalConfigEntry = null;
    }

    public static void invalidateTables() {
        tablesEntry = null;
    }

    public static void clearAll() {
        DRINKS_CACHE.clear();
        BEST_SELLER_CACHE.clear();
        categoriesEntry = null;
        seasonalConfigEntry = null;
        tablesEntry = null;
        synchronized (IMAGE_LOCK) {
            IMAGE_CACHE.clear();
        }
        IMAGE_VERSION.incrementAndGet();
    }
}
