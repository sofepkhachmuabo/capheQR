package dao;

import entity.Table;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import utils.DrinkSizeUtils;
import utils.JpaUtils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lớp DAO quản lý giao dịch thanh toán Online (VietQR + Webhook ngân hàng SePay).
 * Sử dụng Native SQL qua JpaUtils (không cần sửa persistence.xml),
 * áp dụng Idempotency-Key + SELECT FOR UPDATE để chống x2 tiền và tự động tạo HoaDon khi tiền về.
 */
public class OnlinePaymentDao {

    private static final Logger LOGGER = Logger.getLogger(OnlinePaymentDao.class.getName());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TX_ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final Pattern TX_WORD_PATTERN = Pattern.compile("\\b(COW[A-Z0-9]{6,12})\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TX_ANY_PATTERN = Pattern.compile("(COW[A-Z0-9]{6,12})", Pattern.CASE_INSENSITIVE);

    private static volatile boolean schemaEnsured = false;

    public static final class PaymentIntentView {
        public int maGiaoDich;
        public String idempotencyKey;
        public String txCode;
        public String statusToken;
        public String status;
        public long amount;
        public Long receivedAmount;
        public Integer orderId;
        public long createdAtMs;
        public long expiresAtMs;
        public long serverNowMs;
        public String qrUrl;
        public String bankCode;
        public String bankAccount;
        public String bankOwner;
        public boolean reused;
    }

    public static final class WebhookConfirmResult {
        public boolean matched;
        public boolean duplicate;
        public Integer createdOrderId;
        public String status;
        public String txCode;
        public long amount;
        public String message;
    }

    private static final class CartLine {
        final int drinkId;
        final int qty;
        final double unitPrice;
        final String sizeNuoc;

        CartLine(int drinkId, int qty, double unitPrice, String sizeNuoc) {
            this.drinkId = drinkId;
            this.qty = qty;
            this.unitPrice = unitPrice;
            this.sizeNuoc = sizeNuoc;
        }
    }

    public static String getConfig(String key, String defaultVal) {
        String prop = System.getProperty(key);
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String env = System.getenv(key);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return defaultVal;
    }

    public static int getTimeoutSeconds() {
        try {
            int val = Integer.parseInt(getConfig("PAYMENT_TIMEOUT_SECONDS", "300"));
            return Math.max(30, Math.min(val, 1800));
        } catch (NumberFormatException e) {
            return 300;
        }
    }

    public static int getGraceSeconds() {
        try {
            int val = Integer.parseInt(getConfig("PAYMENT_GRACE_SECONDS", "30"));
            return Math.max(0, Math.min(val, 300));
        } catch (NumberFormatException e) {
            return 30;
        }
    }

    public static String getBankCode() {
        return getConfig("PAYMENT_BANK_CODE", "MB");
    }

    public static String getBankAccount() {
        return getConfig("PAYMENT_BANK_ACCOUNT", "0381234567");
    }

    public static String getBankOwner() {
        return getConfig("PAYMENT_BANK_OWNER", "THE COW COFFEE");
    }

    /**
     * Đảm bảo bảng GiaoDichThanhToan và 2 cột thanh toán trên HoaDon tồn tại trong PostgreSQL.
     */
    public static void ensureSchema() {
        if (schemaEnsured) {
            return;
        }
        synchronized (OnlinePaymentDao.class) {
            if (schemaEnsured) {
                return;
            }
            EntityManager em = null;
            EntityTransaction tx = null;
            try {
                em = JpaUtils.getEntityManager();
                tx = em.getTransaction();
                tx.begin();

                em.createNativeQuery(
                        "CREATE TABLE IF NOT EXISTS GiaoDichThanhToan (" +
                        "MaGiaoDich SERIAL PRIMARY KEY, " +
                        "IdempotencyKey VARCHAR(80) UNIQUE NOT NULL, " +
                        "MaThamChieu VARCHAR(32) UNIQUE NOT NULL, " +
                        "StatusToken VARCHAR(64) NOT NULL, " +
                        "TrangThai VARCHAR(24) NOT NULL DEFAULT 'PENDING', " +
                        "SoTienCanThanhToan NUMERIC(14,2) NOT NULL CHECK (SoTienCanThanhToan > 0), " +
                        "SoTienThucNhan NUMERIC(14,2) NULL, " +
                        "MaGiaoDichNganHang VARCHAR(120) UNIQUE NULL, " +
                        "KenhDat VARCHAR(16) NOT NULL DEFAULT 'online', " +
                        "LoaiHoaDon VARCHAR(20) NOT NULL DEFAULT 'MangVe', " +
                        "MaBan INT NULL REFERENCES Ban(MaBan) ON DELETE SET NULL, " +
                        "MaKhachHang INT NOT NULL REFERENCES KhachHang(MaKhachHang) ON DELETE RESTRICT, " +
                        "TenKhachHang VARCHAR(100) NOT NULL, " +
                        "SoDienThoai VARCHAR(15) NOT NULL, " +
                        "SoDiemSuDung INT NOT NULL DEFAULT 0, " +
                        "GhiChuKhach VARCHAR(255) NULL, " +
                        "CartSnapshot TEXT NOT NULL, " +
                        "CartHash VARCHAR(64) NOT NULL, " +
                        "MaHoaDon INT NULL REFERENCES HoaDon(MaHoaDon) ON DELETE SET NULL, " +
                        "NgayTao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "HanThanhToan TIMESTAMP NOT NULL, " +
                        "ThoiGianXacNhan TIMESTAMP NULL" +
                        ")"
                ).executeUpdate();

                em.createNativeQuery("ALTER TABLE HoaDon ADD COLUMN IF NOT EXISTS PhuongThucThanhToan VARCHAR(20) DEFAULT 'TienMat'").executeUpdate();
                em.createNativeQuery("ALTER TABLE HoaDon ADD COLUMN IF NOT EXISTS TrangThaiThanhToan VARCHAR(30) DEFAULT 'ChuaThanhToan'").executeUpdate();

                em.createNativeQuery("CREATE INDEX IF NOT EXISTS IX_GDTT_TrangThai_Han ON GiaoDichThanhToan(TrangThai, HanThanhToan)").executeUpdate();
                em.createNativeQuery("CREATE INDEX IF NOT EXISTS IX_GDTT_MaHoaDon ON GiaoDichThanhToan(MaHoaDon)").executeUpdate();

                tx.commit();
                schemaEnsured = true;
            } catch (Exception e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                LOGGER.log(Level.WARNING, "Không thể tự khởi tạo schema GiaoDichThanhToan.", e);
            } finally {
                if (em != null && em.isOpen()) {
                    em.close();
                }
            }
        }
    }

    /**
     * Tạo mới hoặc tái sử dụng phiên chờ thanh toán Online (tương thích chữ ký cũ, mặc định size M cho món đơn).
     */
    public PaymentIntentView createOrReuseIntent(
            String rawIdempotencyKey,
            String rawCustomerName,
            String rawCustomerPhone,
            String rawNote,
            boolean isQrMode,
            String rawOrderType,
            String rawTableIdOrCode,
            int requestedPoints,
            String[] drinkIds,
            String[] quantities) {
        return createOrReuseIntent(
                rawIdempotencyKey, rawCustomerName, rawCustomerPhone, rawNote,
                isQrMode, rawOrderType, rawTableIdOrCode, requestedPoints,
                drinkIds, quantities, null
        );
    }

    /**
     * Tạo mới hoặc tái sử dụng phiên chờ thanh toán Online (chống tạo 2 mã QR gây x2 tiền), hỗ trợ Size M/L.
     */
    public PaymentIntentView createOrReuseIntent(
            String rawIdempotencyKey,
            String rawCustomerName,
            String rawCustomerPhone,
            String rawNote,
            boolean isQrMode,
            String rawOrderType,
            String rawTableIdOrCode,
            int requestedPoints,
            String[] drinkIds,
            String[] quantities,
            String[] sizes) {

        ensureSchema();

        String customerName = rawCustomerName == null ? "" : rawCustomerName.replaceAll("<[^>]*>", "").trim();
        String customerPhone = rawCustomerPhone == null ? "" : rawCustomerPhone.trim();
        if (customerName.length() < 2 || customerName.length() > 100) {
            throw new IllegalArgumentException("Tên khách hàng không hợp lệ (2-100 ký tự).");
        }
        if (!customerPhone.matches("^(03|05|07|08|09)\\d{8}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (10 chữ số đầu 03, 05, 07, 08 hoặc 09).");
        }
        if (drinkIds == null || drinkIds.length == 0 || quantities == null || drinkIds.length != quantities.length) {
            throw new IllegalArgumentException("Giỏ hàng trống hoặc không hợp lệ.");
        }

        // Gộp và sắp xếp món theo (MaSanPham, Size) một cách deterministic
        Map<String, Integer> mergedQtyByKey = new TreeMap<>();
        Map<Integer, Boolean> uniqueDrinkIds = new TreeMap<>();
        for (int i = 0; i < drinkIds.length; i++) {
            Integer dId = parseIntSafe(drinkIds[i]);
            Integer qty = parseIntSafe(quantities[i]);
            if (dId == null || dId <= 0 || qty == null || qty <= 0) {
                continue;
            }
            if (qty > 999) {
                throw new IllegalArgumentException("Số lượng mỗi món không hợp lệ.");
            }
            String rawSz = (sizes != null && i < sizes.length) ? sizes[i] : null;
            String normSz = DrinkSizeUtils.SIZE_L.equalsIgnoreCase(rawSz != null ? rawSz.trim() : "")
                    ? DrinkSizeUtils.SIZE_L
                    : DrinkSizeUtils.SIZE_M;
            String lineKey = String.format(Locale.ROOT, "%09d:%s", dId, normSz);
            mergedQtyByKey.merge(lineKey, qty, Integer::sum);
            uniqueDrinkIds.put(dId, Boolean.TRUE);
        }
        if (mergedQtyByKey.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng của bạn không có món hợp lệ.");
        }

        // Xác định kênh đặt & bàn phục vụ
        String channel = isQrMode ? "qr" : "online";
        String finalOrderType = (isQrMode && !"MangVe".equalsIgnoreCase(rawOrderType)) ? "TaiCho" : "MangVe";
        Integer selectedTableId = null;
        if ("TaiCho".equals(finalOrderType)) {
            Table resolvedTable = resolveTable(rawTableIdOrCode);
            if (resolvedTable == null) {
                throw new IllegalArgumentException("Vui lòng chọn số bàn quý khách đang ngồi!");
            }
            selectedTableId = resolvedTable.getMaBan();
        }

        String cleanNote = rawNote == null ? "" : rawNote.replaceAll("[\\r\\n]+", " ").trim();
        if (cleanNote.length() > 160) {
            cleanNote = cleanNote.substring(0, 160);
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // 1. Nạp danh sách món đang bán trong 1 truy vấn (chống N+1)
            List<Integer> idList = new ArrayList<>(uniqueDrinkIds.keySet());
            @SuppressWarnings("unchecked")
            List<Object[]> drinkRows = em.createNativeQuery(
                    "SELECT MaSanPham, GiaCoBan, TrangThai, COALESCE(LaCombo, false) FROM SanPham WHERE MaSanPham IN :ids"
            ).setParameter("ids", idList).getResultList();

            Map<Integer, Double> priceByDrink = new LinkedHashMap<>();
            Map<Integer, Boolean> comboByDrink = new LinkedHashMap<>();
            for (Object[] r : drinkRows) {
                int id = ((Number) r[0]).intValue();
                double price = ((Number) r[1]).doubleValue();
                String st = r[2] != null ? String.valueOf(r[2]).trim() : "";
                boolean isCombo = r[3] != null && Boolean.parseBoolean(String.valueOf(r[3]));
                if ("DangBan".equals(st) && price >= 0) {
                    priceByDrink.put(id, price);
                    comboByDrink.put(id, isCombo);
                }
            }

            // Gộp lại lần nữa nếu là Combo (Combo luôn không có size, tránh tách dòng)
            Map<String, CartLine> groupedLines = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> entry : mergedQtyByKey.entrySet()) {
                String[] parts = entry.getKey().split(":");
                int dId = Integer.parseInt(parts[0]);
                String reqSize = parts[1];
                Double basePrice = priceByDrink.get(dId);
                if (basePrice == null) {
                    continue;
                }
                boolean isCombo = Boolean.TRUE.equals(comboByDrink.get(dId));
                String normalizedSize = DrinkSizeUtils.normalizeSize(reqSize, isCombo);
                double unitPrice = DrinkSizeUtils.calculateUnitPrice(basePrice, normalizedSize, isCombo);
                int qty = entry.getValue();
                String finalKey = dId + ":" + (normalizedSize != null ? normalizedSize : "");
                CartLine prev = groupedLines.get(finalKey);
                if (prev == null) {
                    groupedLines.put(finalKey, new CartLine(dId, qty, unitPrice, normalizedSize));
                } else {
                    groupedLines.put(finalKey, new CartLine(dId, prev.qty + qty, unitPrice, normalizedSize));
                }
            }

            List<CartLine> validLines = new ArrayList<>(groupedLines.values());
            double subtotal = 0.0;
            StringBuilder snapshotBuilder = new StringBuilder();
            for (CartLine cl : validLines) {
                subtotal += cl.unitPrice * cl.qty;
                if (snapshotBuilder.length() > 0) {
                    snapshotBuilder.append(";");
                }
                snapshotBuilder.append(cl.drinkId).append(":").append(cl.qty).append(":")
                        .append(String.format(Locale.US, "%.2f", cl.unitPrice)).append(":")
                        .append(cl.sizeNuoc != null ? cl.sizeNuoc : "");
            }
            if (validLines.isEmpty()) {
                throw new IllegalArgumentException("Giỏ hàng của bạn không có món nào đang bán!");
            }

            // 2. Tìm hoặc tạo khách hàng (row-lock nếu đã có để đọc đúng điểm khả dụng)
            @SuppressWarnings("unchecked")
            List<Object[]> custRows = em.createNativeQuery(
                    "SELECT MaKhachHang, HoTen, COALESCE(DiemTichLuy, 0) FROM KhachHang WHERE SoDienThoai = ?1 FOR UPDATE"
            ).setParameter(1, customerPhone).getResultList();

            int customerId;
            String storedCustomerName;
            int availablePoints;
            if (custRows.isEmpty()) {
                Object[] newCust = (Object[]) em.createNativeQuery(
                        "INSERT INTO KhachHang (HoTen, SoDienThoai, Email, DiemTichLuy, TongDiemTichLuy, TrangThai, NgayDangKy) " +
                        "VALUES (?1, ?2, ?3, 0, 0, 'HoatDong', CURRENT_TIMESTAMP) " +
                        "RETURNING MaKhachHang, HoTen, DiemTichLuy"
                ).setParameter(1, customerName)
                 .setParameter(2, customerPhone)
                 .setParameter(3, customerPhone + "@guest.coffeepoly.com")
                 .getSingleResult();
                customerId = ((Number) newCust[0]).intValue();
                storedCustomerName = String.valueOf(newCust[1]);
                availablePoints = 0;
            } else {
                Object[] cr = custRows.get(0);
                customerId = ((Number) cr[0]).intValue();
                storedCustomerName = cr[1] != null ? String.valueOf(cr[1]) : customerName;
                availablePoints = ((Number) cr[2]).intValue();
            }

            // 3. Tính giảm giá & tổng thanh toán chuẩn phía Server
            int usedPoints = 0;
            int safeRequested = Math.max(0, requestedPoints);
            if (availablePoints >= 50 && safeRequested >= 50) {
                int maxCanUse = Math.min(200, Math.min(safeRequested, availablePoints));
                usedPoints = (maxCanUse / 50) * 50;
            }
            double discountPercent = (usedPoints / 50.0) * 7.0;
            double discountAmount = Math.round(subtotal * (discountPercent / 100.0));
            long finalTotal = Math.max(0L, Math.round(subtotal - discountAmount));
            if (finalTotal <= 0L) {
                throw new IllegalArgumentException("Số tiền thanh toán Online phải lớn hơn 0đ.");
            }

            String cartSnapshot = snapshotBuilder.toString();
            String cartHashInput = customerPhone + "|" + channel + "|" + finalOrderType + "|"
                    + (selectedTableId != null ? selectedTableId : 0) + "|" + usedPoints + "|"
                    + cleanNote + "|" + cartSnapshot + "|" + finalTotal;
            String cartHash = sha256Hex(cartHashInput);

            String idemKey = sanitizeKey(rawIdempotencyKey, 72);
            if (idemKey.isEmpty()) {
                idemKey = "CART-" + cartHash.substring(0, 24);
            }

            // 4. Hết hạn các phiên PENDING đã quá HanThanhToan của idemKey này
            em.createNativeQuery(
                    "UPDATE GiaoDichThanhToan SET TrangThai = 'EXPIRED' " +
                    "WHERE IdempotencyKey = ?1 AND TrangThai = 'PENDING' AND HanThanhToan <= CURRENT_TIMESTAMP"
            ).setParameter(1, idemKey).executeUpdate();

            // 5. Khóa dòng theo IdempotencyKey để chống race condition tạo 2 mã QR cùng lúc
            @SuppressWarnings("unchecked")
            List<Object[]> existingRows = em.createNativeQuery(
                    "SELECT MaGiaoDich, MaThamChieu, StatusToken, TrangThai, SoTienCanThanhToan, " +
                    "SoTienThucNhan, MaHoaDon, CartHash, " +
                    "EXTRACT(EPOCH FROM (HanThanhToan - CURRENT_TIMESTAMP)) * 1000.0, " +
                    "EXTRACT(EPOCH FROM NgayTao) * 1000.0 " +
                    "FROM GiaoDichThanhToan WHERE IdempotencyKey = ?1 FOR UPDATE"
            ).setParameter(1, idemKey).getResultList();

            if (!existingRows.isEmpty()) {
                Object[] row = existingRows.get(0);
                int existingId = ((Number) row[0]).intValue();
                String existingTx = String.valueOf(row[1]);
                String existingStatusToken = String.valueOf(row[2]);
                String existingStatus = String.valueOf(row[3]).trim();
                long existingAmount = Math.round(((Number) row[4]).doubleValue());
                Long existingReceived = row[5] != null ? Math.round(((Number) row[5]).doubleValue()) : null;
                Integer existingOrderId = row[6] != null ? ((Number) row[6]).intValue() : null;
                String existingCartHash = String.valueOf(row[7]);
                long remainingMs = row[8] != null ? Math.round(((Number) row[8]).doubleValue()) : 0L;
                long createdAtMs = row[9] != null ? Math.round(((Number) row[9]).doubleValue()) : System.currentTimeMillis();

                // Nếu phiên đã PAID / LATE_PAID_REFUND / UNDERPAID -> trả về luôn để chặn thanh toán lặp
                if ("PAID".equals(existingStatus) || "LATE_PAID_REFUND".equals(existingStatus) || "UNDERPAID".equals(existingStatus)) {
                    tx.commit();
                    return buildIntentView(existingId, idemKey, existingTx, existingStatusToken,
                            existingStatus, existingAmount, existingReceived, existingOrderId,
                            createdAtMs, remainingMs, true);
                }

                // Nếu vẫn đang PENDING còn hạn VÀ cùng nội dung giỏ hàng -> tái sử dụng đúng 1 mã QR
                if ("PENDING".equals(existingStatus) && remainingMs > 0L && cartHash.equals(existingCartHash)) {
                    tx.commit();
                    return buildIntentView(existingId, idemKey, existingTx, existingStatusToken,
                            existingStatus, existingAmount, existingReceived, existingOrderId,
                            createdAtMs, remainingMs, true);
                }

                // Nếu đã EXPIRED, CANCELLED hoặc giỏ hàng thay đổi -> archive key cũ để giữ audit trail MaThamChieu
                String nextStatus = "PENDING".equals(existingStatus) ? "CANCELLED" : existingStatus;
                em.createNativeQuery(
                        "UPDATE GiaoDichThanhToan " +
                        "SET TrangThai = ?1, IdempotencyKey = LEFT('ARC_' || MaGiaoDich || '_' || IdempotencyKey, 80) " +
                        "WHERE MaGiaoDich = ?2"
                ).setParameter(1, nextStatus)
                 .setParameter(2, existingId)
                 .executeUpdate();
            }

            // 6. Tạo mới phiên chờ thanh toán với thời gian chờ 5 phút (300s)
            String txCode = generateUniqueTxCode(em);
            String statusToken = UUID.randomUUID().toString();
            int timeoutSeconds = getTimeoutSeconds();

            Object[] inserted = (Object[]) em.createNativeQuery(
                    "INSERT INTO GiaoDichThanhToan (" +
                    "IdempotencyKey, MaThamChieu, StatusToken, TrangThai, SoTienCanThanhToan, " +
                    "KenhDat, LoaiHoaDon, MaBan, MaKhachHang, TenKhachHang, SoDienThoai, " +
                    "SoDiemSuDung, GhiChuKhach, CartSnapshot, CartHash, NgayTao, HanThanhToan" +
                    ") VALUES (" +
                    "?1, ?2, ?3, 'PENDING', ?4, " +
                    "?5, ?6, CAST(?7 AS INTEGER), ?8, ?9, ?10, " +
                    "?11, CAST(?12 AS VARCHAR), ?13, ?14, CURRENT_TIMESTAMP, " +
                    "(CURRENT_TIMESTAMP + make_interval(secs => CAST(?15 AS INTEGER)))" +
                    ") RETURNING MaGiaoDich, EXTRACT(EPOCH FROM (HanThanhToan - CURRENT_TIMESTAMP)) * 1000.0, EXTRACT(EPOCH FROM NgayTao) * 1000.0"
            ).setParameter(1, idemKey)
             .setParameter(2, txCode)
             .setParameter(3, statusToken)
             .setParameter(4, BigDecimal.valueOf(finalTotal))
             .setParameter(5, channel)
             .setParameter(6, finalOrderType)
             .setParameter(7, selectedTableId)
             .setParameter(8, customerId)
             .setParameter(9, storedCustomerName.length() > 100 ? storedCustomerName.substring(0, 100) : storedCustomerName)
             .setParameter(10, customerPhone)
             .setParameter(11, usedPoints)
             .setParameter(12, cleanNote.isEmpty() ? null : cleanNote)
             .setParameter(13, cartSnapshot)
             .setParameter(14, cartHash)
             .setParameter(15, timeoutSeconds)
             .getSingleResult();

            int newId = ((Number) inserted[0]).intValue();
            long remainingMs = inserted[1] != null ? Math.round(((Number) inserted[1]).doubleValue()) : (timeoutSeconds * 1000L);
            long createdAtMs = inserted[2] != null ? Math.round(((Number) inserted[2]).doubleValue()) : System.currentTimeMillis();

            tx.commit();
            return buildIntentView(newId, idemKey, txCode, statusToken, "PENDING",
                    finalTotal, null, null, createdAtMs, remainingMs, false);
        } catch (IllegalArgumentException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi tạo phiên thanh toán Online.", e);
            throw new RuntimeException("Không thể khởi tạo phiên thanh toán Online.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Truy vấn trạng thái giao dịch cho Frontend polling (yêu cầu khớp cả txCode + statusToken chống BOLA).
     */
    public PaymentIntentView getIntentStatus(String rawTxCode, String rawStatusToken) {
        ensureSchema();
        String txCode = normalizeTxCode(rawTxCode);
        String token = rawStatusToken == null ? "" : rawStatusToken.trim();
        if (txCode.isEmpty() || token.isEmpty()) {
            return null;
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            @SuppressWarnings("unchecked")
            List<Object[]> rows = em.createNativeQuery(
                    "SELECT MaGiaoDich, IdempotencyKey, MaThamChieu, StatusToken, TrangThai, " +
                    "SoTienCanThanhToan, SoTienThucNhan, MaHoaDon, " +
                    "EXTRACT(EPOCH FROM (HanThanhToan - CURRENT_TIMESTAMP)) * 1000.0, " +
                    "EXTRACT(EPOCH FROM NgayTao) * 1000.0 " +
                    "FROM GiaoDichThanhToan WHERE MaThamChieu = ?1 AND StatusToken = ?2 FOR UPDATE"
            ).setParameter(1, txCode)
             .setParameter(2, token)
             .getResultList();

            if (rows.isEmpty()) {
                tx.rollback();
                return null;
            }

            Object[] row = rows.get(0);
            int id = ((Number) row[0]).intValue();
            String idemKey = String.valueOf(row[1]);
            String foundTx = String.valueOf(row[2]);
            String foundToken = String.valueOf(row[3]);
            String status = String.valueOf(row[4]).trim();
            long amount = Math.round(((Number) row[5]).doubleValue());
            Long received = row[6] != null ? Math.round(((Number) row[6]).doubleValue()) : null;
            Integer orderId = row[7] != null ? ((Number) row[7]).intValue() : null;
            long remainingMs = row[8] != null ? Math.round(((Number) row[8]).doubleValue()) : 0L;
            long createdAtMs = row[9] != null ? Math.round(((Number) row[9]).doubleValue()) : System.currentTimeMillis();

            if ("PENDING".equals(status) && remainingMs <= 0L) {
                em.createNativeQuery(
                        "UPDATE GiaoDichThanhToan SET TrangThai = 'EXPIRED' " +
                        "WHERE MaGiaoDich = ?1 AND TrangThai = 'PENDING' AND HanThanhToan <= CURRENT_TIMESTAMP"
                ).setParameter(1, id).executeUpdate();
                status = "EXPIRED";
                remainingMs = 0L;
            }

            tx.commit();
            return buildIntentView(id, idemKey, foundTx, foundToken, status, amount,
                    received, orderId, createdAtMs, remainingMs, true);
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi kiểm tra trạng thái giao dịch " + txCode, e);
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Hủy phiên chờ thanh toán khi khách chuyển về Tiền mặt hoặc đóng phiên (không hủy nếu đã PAID).
     */
    public PaymentIntentView cancelIntent(String rawTxCode, String rawStatusToken) {
        ensureSchema();
        String txCode = normalizeTxCode(rawTxCode);
        String token = rawStatusToken == null ? "" : rawStatusToken.trim();
        if (txCode.isEmpty() || token.isEmpty()) {
            return null;
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            @SuppressWarnings("unchecked")
            List<Object[]> rows = em.createNativeQuery(
                    "SELECT MaGiaoDich, IdempotencyKey, TrangThai, SoTienCanThanhToan, SoTienThucNhan, MaHoaDon, " +
                    "EXTRACT(EPOCH FROM (HanThanhToan - CURRENT_TIMESTAMP)) * 1000.0, " +
                    "EXTRACT(EPOCH FROM NgayTao) * 1000.0 " +
                    "FROM GiaoDichThanhToan WHERE MaThamChieu = ?1 AND StatusToken = ?2 FOR UPDATE"
            ).setParameter(1, txCode)
             .setParameter(2, token)
             .getResultList();

            if (rows.isEmpty()) {
                tx.rollback();
                return null;
            }
            Object[] row = rows.get(0);
            int id = ((Number) row[0]).intValue();
            String idemKey = String.valueOf(row[1]);
            String status = String.valueOf(row[2]).trim();
            long amount = Math.round(((Number) row[3]).doubleValue());
            Long received = row[4] != null ? Math.round(((Number) row[4]).doubleValue()) : null;
            Integer orderId = row[5] != null ? ((Number) row[5]).intValue() : null;
            long remainingMs = row[6] != null ? Math.round(((Number) row[6]).doubleValue()) : 0L;
            long createdAtMs = row[7] != null ? Math.round(((Number) row[7]).doubleValue()) : System.currentTimeMillis();

            if ("PENDING".equals(status)) {
                em.createNativeQuery(
                        "UPDATE GiaoDichThanhToan SET TrangThai = 'CANCELLED' WHERE MaGiaoDich = ?1"
                ).setParameter(1, id).executeUpdate();
                status = "CANCELLED";
                remainingMs = 0L;
            }
            tx.commit();
            return buildIntentView(id, idemKey, txCode, token, status, amount,
                    received, orderId, createdAtMs, remainingMs, true);
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi hủy giao dịch " + txCode, e);
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Xác nhận giao dịch từ Webhook ngân hàng (Transaction + Row-lock + Idempotent theo MaGiaoDichNganHang).
     * Khi hợp lệ -> tự động tạo HoaDon (DaThanhToanOnline) & trừ/cộng điểm khách hàng để đẩy sang nhân viên.
     */
    public WebhookConfirmResult confirmPaymentFromBank(
            String rawContentOrTxCode,
            long transferAmount,
            String rawBankTxId,
            String bankGateway) {

        ensureSchema();
        WebhookConfirmResult result = new WebhookConfirmResult();
        result.amount = transferAmount;

        String txCode = extractTxCode(rawContentOrTxCode);
        result.txCode = txCode;

        if (txCode.isEmpty() || transferAmount <= 0) {
            result.matched = false;
            result.status = "IGNORED";
            result.message = "Không tìm thấy mã tham chiếu hợp lệ (COW...) hoặc số tiền <= 0.";
            return result;
        }

        String bankTxId = sanitizeKey(rawBankTxId, 115);
        if (bankTxId.isEmpty()) {
            bankTxId = "AUTO-" + txCode + "-" + transferAmount;
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // 1. Chống Webhook retry trùng lặp theo MaGiaoDichNganHang
            @SuppressWarnings("unchecked")
            List<Object[]> dupBankRows = em.createNativeQuery(
                    "SELECT MaGiaoDich, TrangThai, MaHoaDon, MaThamChieu FROM GiaoDichThanhToan WHERE MaGiaoDichNganHang = ?1"
            ).setParameter(1, bankTxId).getResultList();

            if (!dupBankRows.isEmpty()) {
                Object[] dr = dupBankRows.get(0);
                result.matched = true;
                result.duplicate = true;
                result.status = String.valueOf(dr[1]).trim();
                result.createdOrderId = dr[2] != null ? ((Number) dr[2]).intValue() : null;
                result.txCode = dr[3] != null ? String.valueOf(dr[3]) : txCode;
                result.message = "Giao dịch ngân hàng đã được xử lý trước đó (idempotent).";
                tx.commit();
                return result;
            }

            // 2. Khóa dòng GiaoDichThanhToan theo MaThamChieu
            @SuppressWarnings("unchecked")
            List<Object[]> intentRows = em.createNativeQuery(
                    "SELECT g.MaGiaoDich, g.TrangThai, g.SoTienCanThanhToan, g.KenhDat, g.LoaiHoaDon, " +
                    "g.MaBan, b.TenBan, g.MaKhachHang, g.SoDiemSuDung, g.GhiChuKhach, g.CartSnapshot, g.MaHoaDon, " +
                    "(CASE WHEN CURRENT_TIMESTAMP > (g.HanThanhToan + make_interval(secs => CAST(?2 AS INTEGER))) THEN TRUE ELSE FALSE END) AS PastGrace " +
                    "FROM GiaoDichThanhToan g LEFT JOIN Ban b ON g.MaBan = b.MaBan " +
                    "WHERE g.MaThamChieu = ?1 FOR UPDATE OF g"
            ).setParameter(1, txCode)
             .setParameter(2, getGraceSeconds())
             .getResultList();

            if (intentRows.isEmpty()) {
                tx.rollback();
                result.matched = false;
                result.status = "NOT_FOUND";
                result.message = "Không khớp giao dịch nào trong hệ thống cho mã " + txCode;
                return result;
            }

            Object[] row = intentRows.get(0);
            int gdId = ((Number) row[0]).intValue();
            String currentStatus = String.valueOf(row[1]).trim();
            long expectedAmount = Math.round(((Number) row[2]).doubleValue());
            String loaiHoaDon = row[4] != null ? String.valueOf(row[4]).trim() : "MangVe";
            Integer maBan = row[5] != null ? ((Number) row[5]).intValue() : null;
            String tenBan = row[6] != null ? String.valueOf(row[6]) : null;
            int maKhachHang = ((Number) row[7]).intValue();
            int usedPoints = row[8] != null ? ((Number) row[8]).intValue() : 0;
            String customerNote = row[9] != null ? String.valueOf(row[9]).trim() : "";
            String cartSnapshot = String.valueOf(row[10]);
            Integer existingOrderId = row[11] != null ? ((Number) row[11]).intValue() : null;
            boolean pastGrace = row[12] instanceof Boolean && (Boolean) row[12];

            result.matched = true;

            // Đã PAID trước đó -> idempotent, tuyệt đối không tạo HoaDon thứ 2
            if ("PAID".equals(currentStatus) && existingOrderId != null) {
                tx.commit();
                result.duplicate = true;
                result.status = "PAID";
                result.createdOrderId = existingOrderId;
                result.message = "Đơn #" + existingOrderId + " đã được thanh toán và ghi nhận trước đó.";
                return result;
            }

            // Kiểm tra chuyển thiếu tiền
            if (transferAmount < expectedAmount) {
                em.createNativeQuery(
                        "UPDATE GiaoDichThanhToan SET TrangThai = 'UNDERPAID', SoTienThucNhan = ?1, " +
                        "MaGiaoDichNganHang = ?2, ThoiGianXacNhan = CURRENT_TIMESTAMP WHERE MaGiaoDich = ?3"
                ).setParameter(1, BigDecimal.valueOf(transferAmount))
                 .setParameter(2, bankTxId)
                 .setParameter(3, gdId)
                 .executeUpdate();
                tx.commit();
                result.status = "UNDERPAID";
                result.message = "Số tiền nhận (" + transferAmount + "đ) nhỏ hơn số tiền cần thanh toán (" + expectedAmount + "đ).";
                LOGGER.log(Level.WARNING, "[OnlinePayment] Chuyển thiếu tiền mã {0}: nhận {1}, cần {2}",
                        new Object[]{txCode, transferAmount, expectedAmount});
                return result;
            }

            // Kiểm tra quá hạn hoặc đã hủy trước khi tiền về -> cờ hoàn tiền / đối soát, KHÔNG tạo đơn đúp
            boolean isInvalidTiming = pastGrace || "EXPIRED".equals(currentStatus) || "CANCELLED".equals(currentStatus);
            if (isInvalidTiming || !"PENDING".equals(currentStatus)) {
                em.createNativeQuery(
                        "UPDATE GiaoDichThanhToan SET TrangThai = 'LATE_PAID_REFUND', SoTienThucNhan = ?1, " +
                        "MaGiaoDichNganHang = ?2, ThoiGianXacNhan = CURRENT_TIMESTAMP WHERE MaGiaoDich = ?3"
                ).setParameter(1, BigDecimal.valueOf(transferAmount))
                 .setParameter(2, bankTxId)
                 .setParameter(3, gdId)
                 .executeUpdate();
                tx.commit();
                result.status = "LATE_PAID_REFUND";
                result.message = "Tiền về sau khi mã QR đã hết hạn/hủy — đã đánh dấu đối soát hoàn tiền để tránh tính x2.";
                LOGGER.log(Level.WARNING, "[OnlinePayment] Tiền về trễ sau hết hạn cho mã {0}, bankRef={1}, amount={2}",
                        new Object[]{txCode, bankTxId, transferAmount});
                return result;
            }

            // 3. Hợp lệ (PENDING, còn hạn, đủ tiền) -> Parse CartSnapshot và tạo HoaDon + ChiTietHoaDon trong cùng TX
            List<CartLine> lines = parseCartSnapshot(cartSnapshot);
            if (lines.isEmpty()) {
                throw new IllegalStateException("Dữ liệu giỏ hàng snapshot bị rỗng cho giao dịch " + txCode);
            }

            double subtotal = 0.0;
            for (CartLine l : lines) {
                subtotal += l.unitPrice * l.qty;
            }
            double discountPercent = (usedPoints / 50.0) * 7.0;
            double discountAmount = Math.round(subtotal * (discountPercent / 100.0));

            String orderNote = buildOrderNote(tenBan, customerNote, usedPoints, discountPercent, discountAmount, txCode, bankTxId, bankGateway);

            Object insertedOrderId = em.createNativeQuery(
                    "INSERT INTO HoaDon (" +
                    "NgayTao, TongTien, TrangThai, LoaiHoaDon, PhuongThucThanhToan, TrangThaiThanhToan, " +
                    "GhiChu, MaBan, MaNguoiDung, MaKhachHang" +
                    ") VALUES (" +
                    "CURRENT_TIMESTAMP, ?1, 'ChoThanhToan', ?2, 'Online', 'DaThanhToanOnline', " +
                    "?3, CAST(?4 AS INTEGER), NULL, ?5" +
                    ") RETURNING MaHoaDon"
            ).setParameter(1, BigDecimal.valueOf(expectedAmount))
             .setParameter(2, loaiHoaDon)
             .setParameter(3, orderNote)
             .setParameter(4, maBan)
             .setParameter(5, maKhachHang)
             .getSingleResult();

            int newOrderId = ((Number) insertedOrderId).intValue();

            for (CartLine l : lines) {
                em.createNativeQuery(
                        "INSERT INTO ChiTietHoaDon (SoLuong, DonGia, SizeNuoc, GhiChu, MaHoaDon, MaSanPham) " +
                        "VALUES (?1, ?2, ?3, '', ?4, ?5)"
                ).setParameter(1, l.qty)
                 .setParameter(2, BigDecimal.valueOf(l.unitPrice))
                 .setParameter(3, l.sizeNuoc)
                 .setParameter(4, newOrderId)
                 .setParameter(5, l.drinkId)
                 .executeUpdate();
            }

            // 4. Cập nhật điểm tích lũy 1 lần duy nhất (SELECT FOR UPDATE trên KhachHang)
            Object[] custPts = (Object[]) em.createNativeQuery(
                    "SELECT COALESCE(DiemTichLuy, 0), COALESCE(TongDiemTichLuy, 0) FROM KhachHang WHERE MaKhachHang = ?1 FOR UPDATE"
            ).setParameter(1, maKhachHang).getSingleResult();

            int curPts = ((Number) custPts[0]).intValue();
            int lifetimePts = ((Number) custPts[1]).intValue();
            int remainingPts = Math.max(0, curPts - usedPoints);
            int earnedPts = (int) (expectedAmount / 10000L);

            em.createNativeQuery(
                    "UPDATE KhachHang SET DiemTichLuy = ?1, TongDiemTichLuy = ?2 WHERE MaKhachHang = ?3"
            ).setParameter(1, remainingPts + earnedPts)
             .setParameter(2, lifetimePts + earnedPts)
             .setParameter(3, maKhachHang)
             .executeUpdate();

            // 5. Đánh dấu GiaoDichThanhToan = PAID và liên kết MaHoaDon
            em.createNativeQuery(
                    "UPDATE GiaoDichThanhToan SET TrangThai = 'PAID', SoTienThucNhan = ?1, " +
                    "MaGiaoDichNganHang = ?2, MaHoaDon = ?3, ThoiGianXacNhan = CURRENT_TIMESTAMP " +
                    "WHERE MaGiaoDich = ?4"
            ).setParameter(1, BigDecimal.valueOf(transferAmount))
             .setParameter(2, bankTxId)
             .setParameter(3, newOrderId)
             .setParameter(4, gdId)
             .executeUpdate();

            tx.commit();

            result.duplicate = false;
            result.status = "PAID";
            result.createdOrderId = newOrderId;
            result.message = "Xác nhận thanh toán Online thành công! Đơn #" + newOrderId + " đã chuyển sang nhân viên.";
            return result;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi xác nhận thanh toán ngân hàng cho mã " + txCode, e);
            throw new RuntimeException("Lỗi xử lý xác nhận thanh toán ngân hàng.", e);
        } finally {
            em.close();
        }
    }

    private PaymentIntentView buildIntentView(
            int id,
            String idemKey,
            String txCode,
            String statusToken,
            String status,
            long amount,
            Long receivedAmount,
            Integer orderId,
            long createdAtMs,
            long remainingMs,
            boolean reused) {

        long now = System.currentTimeMillis();
        PaymentIntentView view = new PaymentIntentView();
        view.maGiaoDich = id;
        view.idempotencyKey = idemKey;
        view.txCode = txCode;
        view.statusToken = statusToken;
        view.status = status;
        view.amount = amount;
        view.receivedAmount = receivedAmount;
        view.orderId = orderId;
        view.createdAtMs = createdAtMs;
        view.serverNowMs = now;
        view.expiresAtMs = now + remainingMs;
        view.bankCode = getBankCode();
        view.bankAccount = getBankAccount();
        view.bankOwner = getBankOwner();
        view.qrUrl = "https://img.vietqr.io/image/"
                + URLEncoder.encode(view.bankCode, StandardCharsets.UTF_8)
                + "-" + URLEncoder.encode(view.bankAccount, StandardCharsets.UTF_8)
                + "-compact2.png?amount=" + amount
                + "&addInfo=" + URLEncoder.encode(txCode, StandardCharsets.UTF_8)
                + "&accountName=" + URLEncoder.encode(view.bankOwner, StandardCharsets.UTF_8);
        view.reused = reused;
        return view;
    }

    private static Table resolveTable(String tableIdStr) {
        if (tableIdStr == null || tableIdStr.trim().isEmpty()) {
            return null;
        }
        String trimmed = tableIdStr.trim();
        TableDao tableDao = new TableDao();
        try {
            int id = Integer.parseInt(trimmed);
            return tableDao.findById(id);
        } catch (NumberFormatException ex) {
            Table t = tableDao.findByQR(trimmed);
            if (t == null) {
                t = tableDao.findByTenBan(trimmed);
            }
            return t;
        }
    }

    private static String generateUniqueTxCode(EntityManager em) {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder sb = new StringBuilder("COW");
            for (int i = 0; i < 7; i++) {
                sb.append(TX_ALPHABET.charAt(SECURE_RANDOM.nextInt(TX_ALPHABET.length())));
            }
            String candidate = sb.toString();
            Object count = em.createNativeQuery(
                    "SELECT COUNT(*) FROM GiaoDichThanhToan WHERE MaThamChieu = ?1"
            ).setParameter(1, candidate).getSingleResult();
            if (((Number) count).longValue() == 0L) {
                return candidate;
            }
        }
        return "COW" + Long.toString(Math.abs(SECURE_RANDOM.nextLong()), 36).toUpperCase(Locale.ROOT).substring(0, 8);
    }

    private static List<CartLine> parseCartSnapshot(String snapshot) {
        List<CartLine> lines = new ArrayList<>();
        if (snapshot == null || snapshot.trim().isEmpty()) {
            return lines;
        }
        String[] parts = snapshot.split(";");
        for (String part : parts) {
            if (part.trim().isEmpty()) continue;
            String[] cols = part.split(":");
            if (cols.length < 3) continue;
            int drinkId = Integer.parseInt(cols[0].trim());
            int qty = Integer.parseInt(cols[1].trim());
            double unitPrice = Double.parseDouble(cols[2].trim());
            String sizeNuoc = (cols.length >= 4 && !cols[3].trim().isEmpty()) ? cols[3].trim() : null;
            if (drinkId > 0 && qty > 0 && unitPrice >= 0) {
                lines.add(new CartLine(drinkId, qty, unitPrice, sizeNuoc));
            }
        }
        return lines;
    }

    private static String buildOrderNote(
            String tenBan,
            String customerNote,
            int usedPoints,
            double discountPercent,
            double discountAmount,
            String txCode,
            String bankTxId,
            String bankGateway) {

        StringBuilder sb = new StringBuilder();
        if (tenBan != null && !tenBan.trim().isEmpty()) {
            sb.append("[Vị trí: ").append(tenBan.trim()).append("]");
        }
        if (customerNote != null && !customerNote.trim().isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(customerNote.trim());
        }
        if (usedPoints > 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("[Dùng ").append(usedPoints).append(" điểm giảm ")
              .append(String.format(Locale.US, "%.1f", discountPercent))
              .append("% (-").append((long) discountAmount).append("đ)]");
        }
        String shortRef = bankTxId != null && bankTxId.length() > 24 ? bankTxId.substring(0, 24) : bankTxId;
        String gw = (bankGateway != null && !bankGateway.trim().isEmpty()) ? bankGateway.trim() : "NH";
        String payNote = "[TT Online - " + gw + " xác nhận | GD: " + txCode + " | Ref: " + shortRef + "]";
        if (sb.length() > 0) sb.append(" ");
        sb.append(payNote);

        String note = sb.toString();
        if (note.length() > 255) {
            note = note.substring(0, 252) + "...";
        }
        return note;
    }

    public static String extractTxCode(String rawContent) {
        if (rawContent == null || rawContent.trim().isEmpty()) {
            return "";
        }
        String upper = rawContent.toUpperCase(Locale.ROOT);
        Matcher m1 = TX_WORD_PATTERN.matcher(upper);
        if (m1.find()) {
            return m1.group(1);
        }
        Matcher m2 = TX_ANY_PATTERN.matcher(upper);
        if (m2.find()) {
            return m2.group(1);
        }
        return "";
    }

    private static String normalizeTxCode(String raw) {
        if (raw == null) return "";
        String clean = raw.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT).trim();
        if (clean.length() > 32) {
            clean = clean.substring(0, 32);
        }
        return clean;
    }

    private static String sanitizeKey(String raw, int maxLen) {
        if (raw == null) return "";
        String clean = raw.replaceAll("[^A-Za-z0-9_-]", "").trim();
        return clean.length() > maxLen ? clean.substring(0, maxLen) : clean;
    }

    private static Integer parseIntSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Không thể băm SHA-256.", e);
        }
    }
}
