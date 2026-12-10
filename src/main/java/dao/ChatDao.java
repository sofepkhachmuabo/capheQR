package dao;

import entity.ChatMessage;
import entity.ChatSession;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import utils.JpaUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO quản lý Phiên chat (PhienChat) và Tin nhắn (TinNhanChat) giữa Khách hàng và Nhân viên.
 * Sử dụng Native SQL qua JpaUtils để tự động tương thích với cấu hình persistence.xml hiện tại.
 */
public class ChatDao {

    private static final Logger LOGGER = Logger.getLogger(ChatDao.class.getName());
    private static volatile boolean schemaEnsured = false;

    private static final String AUTO_WELCOME_MSG =
            "Chào bạn! Tin nhắn của bạn đã được chuyển tới nhân viên quầy. Nhân viên sẽ phản hồi bạn trong giây lát nhé!";
    private static final String AUTO_WAIT_MSG =
            "Hiện tại quầy đang có nhiều đơn pha chế nên nhân viên phản hồi chậm hơn một chút ạ. " +
            "Mong bạn thông cảm đợi thêm giây lát, bạn có thể chọn sẵn chỗ ngồi và món trên menu nhé!";

    private static final String SESSION_SELECT_PREFIX =
            "SELECT p.MaPhien, p.MaTokenPhien, p.MaBan, b.TenBan, p.TenKhachHang, p.SoDienThoai, " +
            "p.TrangThai, p.MaNhanVienPhuTrach, u.HoTen, p.TinNhanCuoi, p.ChuaDocNhanVien, " +
            "p.ChuaDocKhach, p.DaGuiNhacDoi, " +
            "(CASE WHEN k.MaKhachHang IS NOT NULL THEN TRUE ELSE FALSE END) AS KhachCu, " +
            "COALESCE((SELECT COUNT(*) FROM HoaDon h WHERE h.MaKhachHang = k.MaKhachHang), 0) AS SoDonCu, " +
            "COALESCE(k.DiemTichLuy, 0) AS DiemTichLuy, " +
            "p.NgayTao, p.CapNhatLuc " +
            "FROM PhienChat p " +
            "LEFT JOIN Ban b ON p.MaBan = b.MaBan " +
            "LEFT JOIN NguoiDung u ON p.MaNhanVienPhuTrach = u.MaNguoiDung " +
            "LEFT JOIN KhachHang k ON p.SoDienThoai IS NOT NULL AND p.SoDienThoai <> '' AND k.SoDienThoai = p.SoDienThoai ";

    /**
     * Đảm bảo các bảng chat và các cột bổ sung cho thanh toán/chat tồn tại trong PostgreSQL.
     * Kiểm tra nhanh qua information_schema trước để tránh chạy 9 câu DDL khóa bảng HoaDon khi schema đã sẵn sàng.
     */
    public static void ensureSchema() {
        if (schemaEnsured) {
            return;
        }
        synchronized (ChatDao.class) {
            if (schemaEnsured) {
                return;
            }
            EntityManager em = null;
            EntityTransaction tx = null;
            try {
                em = JpaUtils.getEntityManager();
                if (isSchemaReady(em)) {
                    schemaEnsured = true;
                    return;
                }

                tx = em.getTransaction();
                tx.begin();

                em.createNativeQuery(
                        "CREATE TABLE IF NOT EXISTS PhienChat (" +
                        "MaPhien SERIAL PRIMARY KEY, " +
                        "MaTokenPhien VARCHAR(64) UNIQUE NOT NULL, " +
                        "MaBan INT NULL REFERENCES Ban(MaBan) ON DELETE SET NULL, " +
                        "TenKhachHang VARCHAR(100) NULL, " +
                        "SoDienThoai VARCHAR(15) NULL, " +
                        "TrangThai VARCHAR(20) NOT NULL DEFAULT 'DangMo', " +
                        "MaNhanVienPhuTrach INT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE SET NULL, " +
                        "TinNhanCuoi TEXT NULL, " +
                        "ChuaDocNhanVien INT NOT NULL DEFAULT 0 CHECK (ChuaDocNhanVien >= 0), " +
                        "ChuaDocKhach INT NOT NULL DEFAULT 0 CHECK (ChuaDocKhach >= 0), " +
                        "DaGuiNhacDoi BOOLEAN NOT NULL DEFAULT FALSE, " +
                        "NgayTao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                        "CapNhatLuc TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                        ")"
                ).executeUpdate();

                em.createNativeQuery(
                        "CREATE TABLE IF NOT EXISTS TinNhanChat (" +
                        "MaTinNhan SERIAL PRIMARY KEY, " +
                        "MaPhien INT NOT NULL REFERENCES PhienChat(MaPhien) ON DELETE CASCADE, " +
                        "NguoiGui VARCHAR(20) NOT NULL, " +
                        "MaNguoiDung INT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE SET NULL, " +
                        "TenNguoiGui VARCHAR(100) NOT NULL, " +
                        "TenMonLienQuan VARCHAR(120) NULL, " +
                        "NoiDung TEXT NOT NULL, " +
                        "DaDoc BOOLEAN NOT NULL DEFAULT FALSE, " +
                        "ThoiGianGui TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                        ")"
                ).executeUpdate();

                em.createNativeQuery("ALTER TABLE PhienChat ADD COLUMN IF NOT EXISTS DaGuiNhacDoi BOOLEAN NOT NULL DEFAULT FALSE").executeUpdate();
                em.createNativeQuery("ALTER TABLE HoaDon ADD COLUMN IF NOT EXISTS PhuongThucThanhToan VARCHAR(20) DEFAULT 'TienMat'").executeUpdate();
                em.createNativeQuery("ALTER TABLE HoaDon ADD COLUMN IF NOT EXISTS TrangThaiThanhToan VARCHAR(30) DEFAULT 'ChuaThanhToan'").executeUpdate();
                em.createNativeQuery("ALTER TABLE ChiTietHoaDon ADD COLUMN IF NOT EXISTS SizeNuoc VARCHAR(10)").executeUpdate();

                em.createNativeQuery("CREATE INDEX IF NOT EXISTS IX_PhienChat_CapNhatLuc ON PhienChat(CapNhatLuc DESC)").executeUpdate();
                em.createNativeQuery("CREATE INDEX IF NOT EXISTS IX_PhienChat_TrangThai ON PhienChat(TrangThai)").executeUpdate();
                em.createNativeQuery("CREATE INDEX IF NOT EXISTS IX_TinNhanChat_MaPhien_Id ON TinNhanChat(MaPhien, MaTinNhan ASC)").executeUpdate();

                tx.commit();
                schemaEnsured = true;
            } catch (Exception e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                LOGGER.log(Level.WARNING, "Không thể tự khởi tạo schema chat/payment.", e);
            } finally {
                if (em != null && em.isOpen()) {
                    em.close();
                }
            }
        }
    }

    private static boolean isSchemaReady(EntityManager em) {
        try {
            Object countObj = em.createNativeQuery(
                    "SELECT COUNT(DISTINCT LOWER(table_name) || '.' || LOWER(column_name)) " +
                    "FROM information_schema.columns " +
                    "WHERE (LOWER(table_name) = 'phienchat' AND LOWER(column_name) = 'daguinhacdoi') " +
                    "   OR (LOWER(table_name) = 'tinnhanchat' AND LOWER(column_name) = 'matinnhan') " +
                    "   OR (LOWER(table_name) = 'hoadon' AND LOWER(column_name) IN ('phuongthucthanhtoan', 'trangthaithanhtoan')) " +
                    "   OR (LOWER(table_name) = 'chitiethoadon' AND LOWER(column_name) = 'sizenuoc')"
            ).getSingleResult();
            return countObj instanceof Number && ((Number) countObj).intValue() >= 5;
        } catch (Exception ignored) {
            return false;
        }
    }

    public ChatSession findSessionByToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Query q = em.createNativeQuery(SESSION_SELECT_PREFIX + "WHERE p.MaTokenPhien = ?1");
            q.setParameter(1, token.trim());
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            return rows.isEmpty() ? null : mapSession(rows.get(0));
        } finally {
            em.close();
        }
    }

    public ChatSession findSessionById(int maPhien) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Query q = em.createNativeQuery(SESSION_SELECT_PREFIX + "WHERE p.MaPhien = ?1");
            q.setParameter(1, maPhien);
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            return rows.isEmpty() ? null : mapSession(rows.get(0));
        } finally {
            em.close();
        }
    }

    public void updateSessionContext(String token, Integer maBan, boolean clearTable, String tenKhachHang, String soDienThoai) {
        if (token == null || token.trim().isEmpty()) {
            return;
        }
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            TableInfo tableInfo = clearTable ? null : resolveTableInfo(em, maBan);
            Integer validBanId = tableInfo != null ? tableInfo.maBan : null;
            String cleanName = trimToNull(tenKhachHang, 100);
            String cleanPhone = trimToNull(soDienThoai, 15);

            Query updateQ = em.createNativeQuery(
                    "UPDATE PhienChat SET " +
                    "MaBan = CASE WHEN ?1 THEN NULL ELSE COALESCE(CAST(?2 AS INTEGER), MaBan) END, " +
                    "TenKhachHang = COALESCE(CAST(?3 AS VARCHAR), TenKhachHang), " +
                    "SoDienThoai = COALESCE(CAST(?4 AS VARCHAR), SoDienThoai) " +
                    "WHERE MaTokenPhien = ?5"
            );
            updateQ.setParameter(1, clearTable);
            updateQ.setParameter(2, validBanId);
            updateQ.setParameter(3, cleanName);
            updateQ.setParameter(4, cleanPhone);
            updateQ.setParameter(5, token.trim());
            updateQ.executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi cập nhật ngữ cảnh phiên chat.", e);
        } finally {
            em.close();
        }
    }

    public ChatMessage addCustomerMessage(String token, Integer maBan, String tenKhachHang,
                                          String soDienThoai, String tenMonLienQuan, String noiDung) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            TableInfo tableInfo = resolveTableInfo(em, maBan);
            Integer validBanId = tableInfo != null ? tableInfo.maBan : null;
            String cleanName = trimToNull(tenKhachHang, 100);
            String cleanPhone = trimToNull(soDienThoai, 15);
            String cleanDish = trimToNull(tenMonLienQuan, 120);
            String preview = buildPreview(cleanDish, noiDung);

            Query findQ = em.createNativeQuery(
                    "SELECT p.MaPhien, p.TenKhachHang, b.TenBan, p.TrangThai " +
                    "FROM PhienChat p LEFT JOIN Ban b ON p.MaBan = b.MaBan " +
                    "WHERE p.MaTokenPhien = ?1"
            );
            findQ.setParameter(1, token);
            @SuppressWarnings("unchecked")
            List<Object[]> existing = findQ.getResultList();

            int maPhien;
            boolean shouldSendWelcomeAuto = false;
            String effectiveName = cleanName;
            String effectiveTableName = tableInfo != null ? tableInfo.tenBan : null;

            if (existing.isEmpty()) {
                shouldSendWelcomeAuto = true;
                Query insertSessionQ = em.createNativeQuery(
                        "INSERT INTO PhienChat (MaTokenPhien, MaBan, TenKhachHang, SoDienThoai, TrangThai, TinNhanCuoi, ChuaDocNhanVien, ChuaDocKhach, DaGuiNhacDoi, NgayTao, CapNhatLuc) " +
                        "VALUES (?1, CAST(?2 AS INTEGER), CAST(?3 AS VARCHAR), CAST(?4 AS VARCHAR), 'DangMo', ?5, 1, 0, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP) " +
                        "RETURNING MaPhien"
                );
                insertSessionQ.setParameter(1, token);
                insertSessionQ.setParameter(2, validBanId);
                insertSessionQ.setParameter(3, cleanName);
                insertSessionQ.setParameter(4, cleanPhone);
                insertSessionQ.setParameter(5, preview);
                Object insertedId = insertSessionQ.getSingleResult();
                maPhien = ((Number) insertedId).intValue();
            } else {
                Object[] row = existing.get(0);
                maPhien = ((Number) row[0]).intValue();
                if (effectiveName == null && row[1] != null) {
                    effectiveName = String.valueOf(row[1]);
                }
                if (effectiveTableName == null && row[2] != null) {
                    effectiveTableName = String.valueOf(row[2]);
                }
                String oldStatus = row[3] != null ? String.valueOf(row[3]) : "DangMo";
                if ("DaDong".equalsIgnoreCase(oldStatus)) {
                    shouldSendWelcomeAuto = true;
                }

                Query updateSessionQ = em.createNativeQuery(
                        "UPDATE PhienChat SET " +
                        "MaBan = COALESCE(CAST(?1 AS INTEGER), MaBan), " +
                        "TenKhachHang = COALESCE(CAST(?2 AS VARCHAR), TenKhachHang), " +
                        "SoDienThoai = COALESCE(CAST(?3 AS VARCHAR), SoDienThoai), " +
                        "TrangThai = 'DangMo', " +
                        "TinNhanCuoi = ?4, " +
                        "ChuaDocNhanVien = ChuaDocNhanVien + 1, " +
                        "DaGuiNhacDoi = FALSE, " +
                        "CapNhatLuc = CURRENT_TIMESTAMP " +
                        "WHERE MaPhien = ?5"
                );
                updateSessionQ.setParameter(1, validBanId);
                updateSessionQ.setParameter(2, cleanName);
                updateSessionQ.setParameter(3, cleanPhone);
                updateSessionQ.setParameter(4, preview);
                updateSessionQ.setParameter(5, maPhien);
                updateSessionQ.executeUpdate();
            }

            String senderLabel;
            if (effectiveName != null && !effectiveName.isEmpty()) {
                senderLabel = effectiveTableName != null ? (effectiveName + " (" + effectiveTableName + ")") : effectiveName;
            } else if (effectiveTableName != null) {
                senderLabel = "Khách " + effectiveTableName;
            } else {
                senderLabel = "Khách Online";
            }
            senderLabel = trimToNull(senderLabel, 100);
            if (senderLabel == null) senderLabel = "Khách hàng";

            Query insertMsgQ = em.createNativeQuery(
                    "INSERT INTO TinNhanChat (MaPhien, NguoiGui, MaNguoiDung, TenNguoiGui, TenMonLienQuan, NoiDung, DaDoc, ThoiGianGui) " +
                    "VALUES (?1, 'KHACH', NULL, ?2, CAST(?3 AS VARCHAR), ?4, FALSE, CURRENT_TIMESTAMP) " +
                    "RETURNING MaTinNhan, ThoiGianGui"
            );
            insertMsgQ.setParameter(1, maPhien);
            insertMsgQ.setParameter(2, senderLabel);
            insertMsgQ.setParameter(3, cleanDish);
            insertMsgQ.setParameter(4, noiDung);
            Object[] msgRow = (Object[]) insertMsgQ.getSingleResult();

            // Tin nhắn tự động tiếp nhận khi khách bắt đầu nhắn (hoặc mở lại cuộc trò chuyện)
            if (shouldSendWelcomeAuto) {
                em.createNativeQuery(
                        "INSERT INTO TinNhanChat (MaPhien, NguoiGui, MaNguoiDung, TenNguoiGui, TenMonLienQuan, NoiDung, DaDoc, ThoiGianGui) " +
                        "VALUES (?1, 'HETHONG', NULL, 'Trợ lý Quán (Tự động)', NULL, ?2, TRUE, CURRENT_TIMESTAMP)"
                ).setParameter(1, maPhien).setParameter(2, AUTO_WELCOME_MSG).executeUpdate();
            }

            tx.commit();

            ChatMessage msg = new ChatMessage();
            msg.setMaTinNhan(((Number) msgRow[0]).intValue());
            msg.setMaPhien(maPhien);
            msg.setNguoiGui("KHACH");
            msg.setTenNguoiGui(senderLabel);
            msg.setTenMonLienQuan(cleanDish);
            msg.setNoiDung(noiDung);
            msg.setDaDoc(false);
            msg.setThoiGianGui(toDate(msgRow[1]));
            return msg;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi lưu tin nhắn từ khách hàng.", e);
            throw new RuntimeException("Không thể gửi tin nhắn.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Tự động gửi tin nhắn trấn an nếu khách đã đợi > 15 giây mà nhân viên chưa phản hồi.
     * @return true chỉ khi vừa chèn tin nhắn nhắc đợi mới
     */
    public boolean checkAndSendWaitAutoReply(int maPhien) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        boolean inserted = false;
        try {
            tx.begin();

            Query checkSessionQ = em.createNativeQuery(
                    "SELECT DaGuiNhacDoi, ChuaDocNhanVien, TrangThai FROM PhienChat WHERE MaPhien = ?1"
            );
            checkSessionQ.setParameter(1, maPhien);
            @SuppressWarnings("unchecked")
            List<Object[]> sessionRows = checkSessionQ.getResultList();
            if (sessionRows.isEmpty()) {
                tx.commit();
                return false;
            }
            Object[] sRow = sessionRows.get(0);
            boolean alreadySent = sRow[0] instanceof Boolean && (Boolean) sRow[0];
            int unreadStaff = sRow[1] != null ? ((Number) sRow[1]).intValue() : 0;
            String status = sRow[2] != null ? String.valueOf(sRow[2]) : "DangMo";
            if (alreadySent || unreadStaff <= 0 || "DaDong".equalsIgnoreCase(status)) {
                tx.commit();
                return false;
            }

            // Kiểm tra tin nhắn KHACH gần nhất có quá 15 giây chưa và sau đó đã có NHANVIEN trả lời chưa
            Query waitCheckQ = em.createNativeQuery(
                    "SELECT COUNT(*) FROM TinNhanChat m " +
                    "WHERE m.MaPhien = ?1 AND m.NguoiGui = 'KHACH' " +
                    "AND m.ThoiGianGui <= (CURRENT_TIMESTAMP - INTERVAL '15 seconds') " +
                    "AND NOT EXISTS (" +
                    "  SELECT 1 FROM TinNhanChat r WHERE r.MaPhien = ?1 AND r.NguoiGui = 'NHANVIEN' AND r.MaTinNhan > m.MaTinNhan" +
                    ")"
            );
            waitCheckQ.setParameter(1, maPhien);
            Object countObj = waitCheckQ.getSingleResult();
            long waitingCount = countObj != null ? ((Number) countObj).longValue() : 0L;

            if (waitingCount > 0L) {
                em.createNativeQuery(
                        "INSERT INTO TinNhanChat (MaPhien, NguoiGui, MaNguoiDung, TenNguoiGui, TenMonLienQuan, NoiDung, DaDoc, ThoiGianGui) " +
                        "VALUES (?1, 'HETHONG', NULL, 'Trợ lý Quán (Tự động)', NULL, ?2, FALSE, CURRENT_TIMESTAMP)"
                ).setParameter(1, maPhien).setParameter(2, AUTO_WAIT_MSG).executeUpdate();

                em.createNativeQuery(
                        "UPDATE PhienChat SET DaGuiNhacDoi = TRUE, ChuaDocKhach = ChuaDocKhach + 1 WHERE MaPhien = ?1"
                ).setParameter(1, maPhien).executeUpdate();
                inserted = true;
            }

            tx.commit();
            return inserted;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi kiểm tra tin nhắn tự động khi khách đợi.", e);
            return false;
        } finally {
            em.close();
        }
    }

    public ChatMessage addStaffMessage(int maPhien, int maNguoiDung, String tenNhanVien, String noiDung) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Query checkQ = em.createNativeQuery("SELECT MaPhien FROM PhienChat WHERE MaPhien = ?1");
            checkQ.setParameter(1, maPhien);
            if (checkQ.getResultList().isEmpty()) {
                tx.rollback();
                return null;
            }

            String senderName = trimToNull(tenNhanVien, 100);
            if (senderName == null) senderName = "Nhân viên";
            String preview = buildPreview(null, noiDung);

            Query insertMsgQ = em.createNativeQuery(
                    "INSERT INTO TinNhanChat (MaPhien, NguoiGui, MaNguoiDung, TenNguoiGui, TenMonLienQuan, NoiDung, DaDoc, ThoiGianGui) " +
                    "VALUES (?1, 'NHANVIEN', CAST(?2 AS INTEGER), ?3, NULL, ?4, FALSE, CURRENT_TIMESTAMP) " +
                    "RETURNING MaTinNhan, ThoiGianGui"
            );
            insertMsgQ.setParameter(1, maPhien);
            insertMsgQ.setParameter(2, maNguoiDung > 0 ? maNguoiDung : null);
            insertMsgQ.setParameter(3, senderName);
            insertMsgQ.setParameter(4, noiDung);
            Object[] msgRow = (Object[]) insertMsgQ.getSingleResult();

            em.createNativeQuery(
                    "UPDATE TinNhanChat SET DaDoc = TRUE WHERE MaPhien = ?1 AND NguoiGui = 'KHACH' AND DaDoc = FALSE"
            ).setParameter(1, maPhien).executeUpdate();

            Query updateSessionQ = em.createNativeQuery(
                    "UPDATE PhienChat SET " +
                    "MaNhanVienPhuTrach = CAST(?1 AS INTEGER), " +
                    "TinNhanCuoi = ?2, " +
                    "ChuaDocKhach = ChuaDocKhach + 1, " +
                    "ChuaDocNhanVien = 0, " +
                    "DaGuiNhacDoi = FALSE, " +
                    "TrangThai = 'DangMo', " +
                    "CapNhatLuc = CURRENT_TIMESTAMP " +
                    "WHERE MaPhien = ?3"
            );
            updateSessionQ.setParameter(1, maNguoiDung > 0 ? maNguoiDung : null);
            updateSessionQ.setParameter(2, preview);
            updateSessionQ.setParameter(3, maPhien);
            updateSessionQ.executeUpdate();

            tx.commit();

            ChatMessage msg = new ChatMessage();
            msg.setMaTinNhan(((Number) msgRow[0]).intValue());
            msg.setMaPhien(maPhien);
            msg.setNguoiGui("NHANVIEN");
            msg.setMaNguoiDung(maNguoiDung > 0 ? maNguoiDung : null);
            msg.setTenNguoiGui(senderName);
            msg.setNoiDung(noiDung);
            msg.setDaDoc(false);
            msg.setThoiGianGui(toDate(msgRow[1]));
            return msg;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi lưu tin nhắn phản hồi từ nhân viên.", e);
            throw new RuntimeException("Không thể gửi phản hồi.", e);
        } finally {
            em.close();
        }
    }

    public List<ChatMessage> getMessages(int maPhien, int afterMessageId) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Query q = em.createNativeQuery(
                    "SELECT MaTinNhan, MaPhien, NguoiGui, MaNguoiDung, TenNguoiGui, TenMonLienQuan, NoiDung, DaDoc, ThoiGianGui " +
                    "FROM TinNhanChat WHERE MaPhien = ?1 AND MaTinNhan > ?2 ORDER BY MaTinNhan ASC"
            );
            q.setParameter(1, maPhien);
            q.setParameter(2, Math.max(0, afterMessageId));
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            List<ChatMessage> result = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                result.add(mapMessage(row));
            }
            return result;
        } finally {
            em.close();
        }
    }

    public void markReadByStaff(int maPhien) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("UPDATE TinNhanChat SET DaDoc = TRUE WHERE MaPhien = ?1 AND NguoiGui = 'KHACH' AND DaDoc = FALSE")
                    .setParameter(1, maPhien).executeUpdate();
            em.createNativeQuery("UPDATE PhienChat SET ChuaDocNhanVien = 0 WHERE MaPhien = ?1 AND ChuaDocNhanVien > 0")
                    .setParameter(1, maPhien).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi đánh dấu đã đọc phía nhân viên.", e);
        } finally {
            em.close();
        }
    }

    public void markReadByCustomer(int maPhien) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createNativeQuery("UPDATE TinNhanChat SET DaDoc = TRUE WHERE MaPhien = ?1 AND NguoiGui IN ('NHANVIEN', 'HETHONG') AND DaDoc = FALSE")
                    .setParameter(1, maPhien).executeUpdate();
            em.createNativeQuery("UPDATE PhienChat SET ChuaDocKhach = 0 WHERE MaPhien = ?1 AND ChuaDocKhach > 0")
                    .setParameter(1, maPhien).executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi đánh dấu đã đọc phía khách hàng.", e);
        } finally {
            em.close();
        }
    }

    public boolean updateSessionStatus(int maPhien, String trangThai) {
        ensureSchema();
        String normalized = "DaDong".equalsIgnoreCase(trangThai) ? "DaDong" : "DangMo";
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createNativeQuery("UPDATE PhienChat SET TrangThai = ?1 WHERE MaPhien = ?2")
                    .setParameter(1, normalized)
                    .setParameter(2, maPhien)
                    .executeUpdate();
            tx.commit();
            return updated > 0;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            LOGGER.log(Level.WARNING, "Lỗi cập nhật trạng thái phiên chat.", e);
            return false;
        } finally {
            em.close();
        }
    }

    public List<ChatSession> listSessionsForStaff(String statusFilter, String channelFilter, String keyword, int limit) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            StringBuilder sql = new StringBuilder(SESSION_SELECT_PREFIX);
            sql.append("WHERE 1=1 ");

            boolean filterStatus = "DangMo".equalsIgnoreCase(statusFilter) || "DaDong".equalsIgnoreCase(statusFilter);
            String normalizedStatus = "DaDong".equalsIgnoreCase(statusFilter) ? "DaDong" : "DangMo";
            boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

            if ("TaiBan".equalsIgnoreCase(channelFilter)) {
                sql.append("AND p.MaBan IS NOT NULL ");
            } else if ("Online".equalsIgnoreCase(channelFilter)) {
                sql.append("AND p.MaBan IS NULL ");
            } else if ("Unread".equalsIgnoreCase(channelFilter)) {
                sql.append("AND p.ChuaDocNhanVien > 0 ");
            }

            int paramIdx = 1;
            if (filterStatus) {
                sql.append("AND p.TrangThai = ?").append(paramIdx++).append(" ");
            }
            if (hasKeyword) {
                sql.append("AND (LOWER(COALESCE(p.TenKhachHang, '')) LIKE ?").append(paramIdx)
                   .append(" OR LOWER(COALESCE(b.TenBan, '')) LIKE ?").append(paramIdx)
                   .append(" OR COALESCE(p.SoDienThoai, '') LIKE ?").append(paramIdx)
                   .append(" OR LOWER(COALESCE(p.TinNhanCuoi, '')) LIKE ?").append(paramIdx)
                   .append(") ");
                paramIdx++;
            }

            sql.append("ORDER BY (CASE WHEN p.ChuaDocNhanVien > 0 THEN 0 ELSE 1 END) ASC, p.CapNhatLuc DESC ");
            sql.append("LIMIT ?").append(paramIdx);

            Query q = em.createNativeQuery(sql.toString());
            int bindIdx = 1;
            if (filterStatus) {
                q.setParameter(bindIdx++, normalizedStatus);
            }
            if (hasKeyword) {
                q.setParameter(bindIdx++, "%" + keyword.trim().toLowerCase() + "%");
            }
            q.setParameter(bindIdx, Math.max(1, Math.min(limit, 100)));

            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            List<ChatSession> list = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                list.add(mapSession(row));
            }
            return list;
        } finally {
            em.close();
        }
    }

    public int countTotalUnreadForStaff() {
        return queryInt("SELECT COALESCE(SUM(ChuaDocNhanVien), 0) FROM PhienChat");
    }

    public int countOpenSessions() {
        return queryInt("SELECT COUNT(*) FROM PhienChat WHERE TrangThai = 'DangMo'");
    }

    public int getMaxCustomerMessageId() {
        return queryInt("SELECT COALESCE(MAX(MaTinNhan), 0) FROM TinNhanChat WHERE NguoiGui = 'KHACH'");
    }

    /**
     * Truy vấn tóm tắt polling trong 1 native query duy nhất: [maxCustomerMsgId, totalUnread, openCount].
     */
    public int[] getPollSummary() {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Object[] row = (Object[]) em.createNativeQuery(
                    "SELECT " +
                    "COALESCE((SELECT MAX(MaTinNhan) FROM TinNhanChat WHERE NguoiGui = 'KHACH'), 0), " +
                    "COALESCE(SUM(ChuaDocNhanVien), 0), " +
                    "COALESCE(SUM(CASE WHEN TrangThai = 'DangMo' THEN 1 ELSE 0 END), 0) " +
                    "FROM PhienChat"
            ).getSingleResult();
            return new int[]{
                    row[0] != null ? ((Number) row[0]).intValue() : 0,
                    row[1] != null ? ((Number) row[1]).intValue() : 0,
                    row[2] != null ? ((Number) row[2]).intValue() : 0
            };
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Lỗi truy vấn tóm tắt polling chat.", e);
            return new int[]{0, 0, 0};
        } finally {
            em.close();
        }
    }

    private int queryInt(String sql) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Object res = em.createNativeQuery(sql).getSingleResult();
            return res != null ? ((Number) res).intValue() : 0;
        } catch (Exception e) {
            return 0;
        } finally {
            em.close();
        }
    }

    public List<ChatMessage> getNewCustomerMessagesAfter(int afterId, int limit) {
        ensureSchema();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            Query q = em.createNativeQuery(
                    "SELECT m.MaTinNhan, m.MaPhien, m.TenNguoiGui, m.TenMonLienQuan, m.NoiDung, m.ThoiGianGui, " +
                    "b.TenBan, p.TenKhachHang " +
                    "FROM TinNhanChat m " +
                    "JOIN PhienChat p ON m.MaPhien = p.MaPhien " +
                    "LEFT JOIN Ban b ON p.MaBan = b.MaBan " +
                    "WHERE m.NguoiGui = 'KHACH' AND m.MaTinNhan > ?1 " +
                    "ORDER BY m.MaTinNhan DESC LIMIT ?2"
            );
            q.setParameter(1, Math.max(0, afterId));
            q.setParameter(2, Math.max(1, Math.min(limit, 10)));
            @SuppressWarnings("unchecked")
            List<Object[]> rows = q.getResultList();
            List<ChatMessage> list = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                ChatMessage msg = new ChatMessage();
                msg.setMaTinNhan(((Number) row[0]).intValue());
                msg.setMaPhien(((Number) row[1]).intValue());
                msg.setNguoiGui("KHACH");
                msg.setTenNguoiGui(row[2] != null ? String.valueOf(row[2]) : "Khách hàng");
                msg.setTenMonLienQuan(row[3] != null ? String.valueOf(row[3]) : null);
                msg.setNoiDung(row[4] != null ? String.valueOf(row[4]) : "");
                msg.setThoiGianGui(toDate(row[5]));
                msg.setTenBan(row[6] != null ? String.valueOf(row[6]) : null);
                msg.setTenKhachHang(row[7] != null ? String.valueOf(row[7]) : null);
                list.add(msg);
            }
            return list;
        } finally {
            em.close();
        }
    }

    private TableInfo resolveTableInfo(EntityManager em, Integer maBan) {
        if (maBan == null || maBan <= 0) {
            return null;
        }
        Query q = em.createNativeQuery("SELECT MaBan, TenBan FROM Ban WHERE MaBan = ?1");
        q.setParameter(1, maBan);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        if (rows.isEmpty()) {
            return null;
        }
        Object[] row = rows.get(0);
        return new TableInfo(((Number) row[0]).intValue(), row[1] != null ? String.valueOf(row[1]) : null);
    }

    private static final class TableInfo {
        final int maBan;
        final String tenBan;

        TableInfo(int maBan, String tenBan) {
            this.maBan = maBan;
            this.tenBan = tenBan;
        }
    }

    private static ChatSession mapSession(Object[] row) {
        ChatSession s = new ChatSession();
        s.setMaPhien(((Number) row[0]).intValue());
        s.setMaTokenPhien(row[1] != null ? String.valueOf(row[1]) : null);
        s.setMaBan(row[2] != null ? ((Number) row[2]).intValue() : null);
        s.setTenBan(row[3] != null ? String.valueOf(row[3]) : null);
        s.setTenKhachHang(row[4] != null ? String.valueOf(row[4]) : null);
        s.setSoDienThoai(row[5] != null ? String.valueOf(row[5]) : null);
        s.setTrangThai(row[6] != null ? String.valueOf(row[6]) : "DangMo");
        s.setMaNhanVienPhuTrach(row[7] != null ? ((Number) row[7]).intValue() : null);
        s.setTenNhanVienPhuTrach(row[8] != null ? String.valueOf(row[8]) : null);
        s.setTinNhanCuoi(row[9] != null ? String.valueOf(row[9]) : "");
        s.setChuaDocNhanVien(row[10] != null ? ((Number) row[10]).intValue() : 0);
        s.setChuaDocKhach(row[11] != null ? ((Number) row[11]).intValue() : 0);
        s.setDaGuiNhacDoi(row[12] instanceof Boolean && (Boolean) row[12]);
        s.setKhachCu(row[13] instanceof Boolean && (Boolean) row[13]);
        s.setSoDonCu(row[14] != null ? ((Number) row[14]).intValue() : 0);
        s.setDiemTichLuy(row[15] != null ? ((Number) row[15]).intValue() : 0);
        s.setNgayTao(toDate(row[16]));
        s.setCapNhatLuc(toDate(row[17]));
        return s;
    }

    private static ChatMessage mapMessage(Object[] row) {
        ChatMessage m = new ChatMessage();
        m.setMaTinNhan(((Number) row[0]).intValue());
        m.setMaPhien(((Number) row[1]).intValue());
        m.setNguoiGui(row[2] != null ? String.valueOf(row[2]) : "KHACH");
        m.setMaNguoiDung(row[3] != null ? ((Number) row[3]).intValue() : null);
        m.setTenNguoiGui(row[4] != null ? String.valueOf(row[4]) : "");
        m.setTenMonLienQuan(row[5] != null ? String.valueOf(row[5]) : null);
        m.setNoiDung(row[6] != null ? String.valueOf(row[6]) : "");
        m.setDaDoc(row[7] instanceof Boolean ? (Boolean) row[7] : false);
        m.setThoiGianGui(toDate(row[8]));
        return m;
    }

    private static Date toDate(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Date) return (Date) obj;
        if (obj instanceof LocalDateTime) return Timestamp.valueOf((LocalDateTime) obj);
        if (obj instanceof Instant) return Date.from((Instant) obj);
        return null;
    }

    private static String trimToNull(String val, int maxLen) {
        if (val == null) return null;
        String trimmed = val.trim();
        if (trimmed.isEmpty()) return null;
        return trimmed.length() > maxLen ? trimmed.substring(0, maxLen) : trimmed;
    }

    private static String buildPreview(String dishName, String content) {
        String text = content != null ? content.trim().replaceAll("\\s+", " ") : "";
        if (dishName != null && !dishName.isEmpty()) {
            text = "[" + dishName + "] " + text;
        }
        return text.length() > 140 ? text.substring(0, 137) + "..." : text;
    }
}
