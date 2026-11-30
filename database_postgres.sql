-- SQL Script khởi tạo CSDL PostgreSQL cho Supabase (Không dùng ngoặc kép để PostgreSQL tự khớp tên bảng với Hibernate)
-- Dự án: QRCoffeePoly

-- 0. Xóa các bảng cũ nếu tồn tại
DROP TABLE IF EXISTS TinNhanChat CASCADE;
DROP TABLE IF EXISTS PhienChat CASCADE;
DROP TABLE IF EXISTS CauHinhMua CASCADE;
DROP TABLE IF EXISTS ComboChiTiet CASCADE;
DROP TABLE IF EXISTS CongThucMon CASCADE;
DROP TABLE IF EXISTS NguyenLieu CASCADE;
DROP TABLE IF EXISTS LuotTruyCapOnline CASCADE;
DROP TABLE IF EXISTS ChiTietHoaDon CASCADE;
DROP TABLE IF EXISTS HoaDon CASCADE;
DROP TABLE IF EXISTS Ban CASCADE;
DROP TABLE IF EXISTS ChamCong CASCADE;
DROP TABLE IF EXISTS NguoiDung CASCADE;
DROP TABLE IF EXISTS VaiTro CASCADE;
DROP TABLE IF EXISTS SanPham CASCADE;
DROP TABLE IF EXISTS DanhMuc CASCADE;
DROP TABLE IF EXISTS KhachHang CASCADE;

-- 1. Bảng Vai trò (VaiTro)
CREATE TABLE VaiTro (
    MaVaiTro VARCHAR(20) PRIMARY KEY,
    TenVaiTro VARCHAR(50) NOT NULL
);

-- 2. Bảng Người dùng / Nhân viên (NguoiDung)
CREATE TABLE NguoiDung (
    MaNguoiDung SERIAL PRIMARY KEY,
    HoTen VARCHAR(100) NOT NULL,
    Email VARCHAR(100) UNIQUE,
    SoDienThoai VARCHAR(15) UNIQUE,
    MatKhau VARCHAR(255) NOT NULL,
    TrangThai VARCHAR(20) DEFAULT 'HoatDong',
    MaVaiTro VARCHAR(20) REFERENCES VaiTro(MaVaiTro),
    HinhAnh TEXT
);

-- 3. Bảng Bàn ăn (Ban)
CREATE TABLE Ban (
    MaBan SERIAL PRIMARY KEY,
    TenBan VARCHAR(50) NOT NULL,
    MaCodeQR VARCHAR(255) UNIQUE,
    TrangThai VARCHAR(20) DEFAULT 'Trong'
);

-- 4. Bảng Danh mục (DanhMuc)
CREATE TABLE DanhMuc (
    MaDanhMuc SERIAL PRIMARY KEY,
    TenDanhMuc VARCHAR(100) NOT NULL,
    MoTa VARCHAR(255),
    LoaiDanhMuc VARCHAR(30) NOT NULL DEFAULT 'Thuong',
    ThuTu INT NOT NULL DEFAULT 0
);

-- 5. Bảng Sản phẩm / Nước uống / Combo (SanPham)
CREATE TABLE SanPham (
    MaSanPham SERIAL PRIMARY KEY,
    TenSanPham VARCHAR(100) NOT NULL,
    GiaCoBan DECIMAL(18,2) NOT NULL CHECK (GiaCoBan >= 0),
    HinhAnh TEXT,
    MoTa TEXT,
    TrangThai VARCHAR(20) DEFAULT 'DangBan',
    LaCombo BOOLEAN NOT NULL DEFAULT FALSE,
    GiaGocCombo DECIMAL(18,2) NULL,
    NoiBatTheoMua BOOLEAN NOT NULL DEFAULT FALSE,
    NhanSuKien VARCHAR(60) NULL,
    ThuTuTheoMua INT NOT NULL DEFAULT 0,
    MaDanhMuc INT REFERENCES DanhMuc(MaDanhMuc) ON DELETE SET NULL
);

-- 6. Bảng Khách hàng (KhachHang)
CREATE TABLE KhachHang (
    MaKhachHang SERIAL PRIMARY KEY,
    HoTen VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) UNIQUE NOT NULL,
    Email VARCHAR(100) NULL,
    DiemTichLuy INT DEFAULT 0 CHECK (DiemTichLuy >= 0),
    TongDiemTichLuy INT NOT NULL DEFAULT 0 CHECK (TongDiemTichLuy >= 0),
    TrangThai VARCHAR(20) DEFAULT 'HoatDong',
    NgayDangKy TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. Bảng Hóa đơn (HoaDon)
CREATE TABLE HoaDon (
    MaHoaDon SERIAL PRIMARY KEY,
    NgayTao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    MaBan INT NULL REFERENCES Ban(MaBan) ON DELETE SET NULL,
    MaNguoiDung INT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE SET NULL,
    MaKhachHang INT NULL REFERENCES KhachHang(MaKhachHang) ON DELETE SET NULL,
    TongTien DECIMAL(18,2) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    TrangThai VARCHAR(50) DEFAULT 'ChoThanhToan',
    LoaiHoaDon VARCHAR(20) DEFAULT 'TaiCho',
    PhuongThucThanhToan VARCHAR(20) DEFAULT 'TienMat',
    TrangThaiThanhToan VARCHAR(30) DEFAULT 'ChuaThanhToan',
    GhiChu VARCHAR(255)
);

-- 8. Bảng Chi tiết hóa đơn (ChiTietHoaDon)
CREATE TABLE ChiTietHoaDon (
    MaChiTiet SERIAL PRIMARY KEY,
    MaHoaDon INT NOT NULL REFERENCES HoaDon(MaHoaDon) ON DELETE CASCADE,
    MaSanPham INT NOT NULL REFERENCES SanPham(MaSanPham) ON DELETE RESTRICT,
    SoLuong INT NOT NULL CHECK (SoLuong > 0),
    DonGia DECIMAL(18,2) NOT NULL CHECK (DonGia >= 0),
    SizeNuoc VARCHAR(10),
    GhiChu VARCHAR(255)
);

-- 9. Bảng Chấm công & Tính ca (ChamCong)
CREATE TABLE ChamCong (
    MaChamCong SERIAL PRIMARY KEY,
    MaNguoiDung INT NOT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    NgayChamCong DATE NOT NULL DEFAULT CURRENT_DATE,
    TenCa VARCHAR(50) NOT NULL DEFAULT 'Ca Sáng (07:00 - 13:00)',
    GioVao TIMESTAMP NULL,
    GioRa TIMESTAMP NULL,
    SoGioLam DECIMAL(5,2) DEFAULT 0 CHECK (SoGioLam >= 0),
    TrangThai VARCHAR(30) DEFAULT 'CoMat', -- CoMat, DiMuon, VeSom, Vang, NghiPhep
    GhiChu VARCHAR(255) NULL
);

-- 10. Bảng Lượt truy cập Online (LuotTruyCapOnline)
CREATE TABLE LuotTruyCapOnline (
    NgayTruyCap DATE PRIMARY KEY,
    SoLuot BIGINT NOT NULL DEFAULT 0 CHECK (SoLuot >= 0),
    CapNhatLuc TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 11. Bảng Nguyên liệu pha chế (NguyenLieu)
CREATE TABLE NguyenLieu (
    MaNguyenLieu SERIAL PRIMARY KEY,
    TenNguyenLieu VARCHAR(120) UNIQUE NOT NULL,
    DonViTinh VARCHAR(30) NOT NULL,
    TonKhoHienTai DECIMAL(18,3) NOT NULL DEFAULT 0 CHECK (TonKhoHienTai >= 0),
    TonKhoRefill DECIMAL(18,3) NOT NULL DEFAULT 0 CHECK (TonKhoRefill >= 0),
    MucCanhBao DECIMAL(18,3) NOT NULL DEFAULT 0 CHECK (MucCanhBao >= 0),
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'ConHang',
    NgayCapNhat TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 12. Bảng Công thức định lượng nước cho 1 ly (CongThucMon)
CREATE TABLE CongThucMon (
    MaCongThuc SERIAL PRIMARY KEY,
    MaSanPham INT NOT NULL REFERENCES SanPham(MaSanPham) ON DELETE CASCADE,
    MaNguyenLieu INT NOT NULL REFERENCES NguyenLieu(MaNguyenLieu) ON DELETE RESTRICT,
    DinhLuong DECIMAL(18,3) NOT NULL CHECK (DinhLuong > 0),
    GhiChu VARCHAR(255),
    UNIQUE (MaSanPham, MaNguyenLieu)
);

-- 13. Bảng Chi tiết Combo (ComboChiTiet)
CREATE TABLE ComboChiTiet (
    MaComboChiTiet SERIAL PRIMARY KEY,
    MaCombo INT NOT NULL REFERENCES SanPham(MaSanPham) ON DELETE CASCADE,
    MaMonThanhPhan INT NOT NULL REFERENCES SanPham(MaSanPham) ON DELETE RESTRICT,
    SoLuong INT NOT NULL DEFAULT 1 CHECK (SoLuong > 0),
    UNIQUE (MaCombo, MaMonThanhPhan)
);

-- 14. Bảng Cấu hình Menu Theo Mùa / Sự Kiện (CauHinhMua)
CREATE TABLE CauHinhMua (
    MaCauHinh VARCHAR(30) PRIMARY KEY,
    TieuDeSuKien VARCHAR(120) NOT NULL,
    MoTaSuKien VARCHAR(255),
    DangBat BOOLEAN NOT NULL DEFAULT TRUE,
    NgayCapNhat TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 15. Bảng Phiên Chat Khách hàng - Nhân viên (PhienChat)
CREATE TABLE PhienChat (
    MaPhien SERIAL PRIMARY KEY,
    MaTokenPhien VARCHAR(64) UNIQUE NOT NULL,
    MaBan INT NULL REFERENCES Ban(MaBan) ON DELETE SET NULL,
    TenKhachHang VARCHAR(100) NULL,
    SoDienThoai VARCHAR(15) NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'DangMo',
    MaNhanVienPhuTrach INT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE SET NULL,
    TinNhanCuoi TEXT NULL,
    ChuaDocNhanVien INT NOT NULL DEFAULT 0 CHECK (ChuaDocNhanVien >= 0),
    ChuaDocKhach INT NOT NULL DEFAULT 0 CHECK (ChuaDocKhach >= 0),
    DaGuiNhacDoi BOOLEAN NOT NULL DEFAULT FALSE,
    NgayTao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CapNhatLuc TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 16. Bảng Tin nhắn Chat (TinNhanChat)
CREATE TABLE TinNhanChat (
    MaTinNhan SERIAL PRIMARY KEY,
    MaPhien INT NOT NULL REFERENCES PhienChat(MaPhien) ON DELETE CASCADE,
    NguoiGui VARCHAR(20) NOT NULL, -- 'KHACH' hoặc 'NHANVIEN'
    MaNguoiDung INT NULL REFERENCES NguoiDung(MaNguoiDung) ON DELETE SET NULL,
    TenNguoiGui VARCHAR(100) NOT NULL,
    TenMonLienQuan VARCHAR(120) NULL,
    NoiDung TEXT NOT NULL,
    DaDoc BOOLEAN NOT NULL DEFAULT FALSE,
    ThoiGianGui TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ===================================================
-- CHÈN DỮ LIỆU MẪU (SEED DATA)
-- ===================================================

-- 1. Chèn vai trò
INSERT INTO VaiTro (MaVaiTro, TenVaiTro) VALUES 
('ADMIN', 'Quản trị viên'),
('NHANVIEN', 'Nhân viên bán hàng');

-- 2. Chèn người dùng (dữ liệu mẫu ẩn danh)
INSERT INTO NguoiDung (HoTen, Email, SoDienThoai, MatKhau, TrangThai, MaVaiTro) VALUES
('Nguyễn Văn Anh', 'admin@example.com', '0000000001', 'admin123', 'HoatDong', 'ADMIN'),
('Trần Thị Bình', 'binh.tt@example.com', '0000000002', 'staff123', 'HoatDong', 'NHANVIEN'),
('Lê Văn Cường', 'cuong.lv@example.com', '0000000003', 'staff123', 'HoatDong', 'NHANVIEN');

-- 3. Chèn danh mục
INSERT INTO DanhMuc (TenDanhMuc, MoTa, LoaiDanhMuc, ThuTu) VALUES 
('Cà Phê', 'Các món cà phê pha phin, pha máy và cà phê muối đặc trưng', 'Thuong', 1),
('Cacao & Matcha', 'Dòng thức uống cacao và matcha nguyên chất béo ngậy', 'Thuong', 2),
('Trà & Trà Sữa', 'Trà trái cây thanh mát và trà sữa trân châu hoàng kim', 'Thuong', 3),
('Sữa Chua', 'Sữa chua trái cây tươi mát, bổ dưỡng', 'Thuong', 4),
('Combo Tiết Kiệm', 'Các gói combo đồ uống ưu đãi theo nhóm và sự kiện', 'Combo', 5);

-- 4. Chèn 12 món nước chuẩn theo bảng định lượng + 1 Combo mẫu
INSERT INTO SanPham (TenSanPham, GiaCoBan, HinhAnh, MoTa, TrangThai, LaCombo, GiaGocCombo, NoiBatTheoMua, NhanSuKien, ThuTuTheoMua, MaDanhMuc) VALUES 
('Cà phê sữa', 29000, 'ca-phe-sua.jpg', 'Cà phê rang xay nguyên chất hòa quyện sữa đặc béo ngọt.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 1),
('Cà phê đen', 25000, 'ca-phe-den.jpg', 'Cà phê rang xay đậm vị truyền thống với chút đường ngọt dịu.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 1),
('Cà phê muối', 35000, 'ca-phe-muoi.jpg', 'Cà phê sữa kết hợp lớp kem béo vị muối biển mịn màng.', 'DangBan', FALSE, NULL, TRUE, 'Món Hot Theo Mùa', 1, 1),
('Matcha latte', 42000, 'matcha-latte.jpg', 'Bột matcha Nhật Bản hòa quyện sữa tươi không đường và sữa đặc.', 'DangBan', FALSE, NULL, TRUE, 'Best Seller Mùa Này', 2, 2),
('Cacao sữa', 35000, 'cacao-sua.jpg', 'Cacao nguyên chất pha cùng sữa đặc và sữa tươi thanh mát.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 2),
('Cacao sữa muối', 39000, 'cacao-sua-muoi.jpg', 'Cacao sữa đậm đà phủ lớp kem béo vị muối độc đáo.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 2),
('Bạc xỉu', 32000, 'bac-xiu.jpg', 'Nhiều sữa tươi và sữa đặc cùng hương cà phê dịu nhẹ.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 1),
('Trà đào', 35000, 'tra-dao.jpg', 'Trà đen ủ thơm kết hợp siro đào thanh ngọt và 3 miếng đào ngâm giòn.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 3),
('Trà sữa trân châu hoàng kim', 39000, 'tra-sua-hoang-kim.jpg', 'Trà lài thơm nhẹ kết hợp bột sữa béo mịn và trân châu hoàng kim dẻo dai.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 3),
('Sữa chua việt quất', 39000, 'sua-chua-viet-quat.jpg', 'Sữa chua sánh mịn hòa quyện siro việt quất chua ngọt dịu nhẹ.', 'DangBan', FALSE, NULL, TRUE, 'Giải Nhiệt Trái Cây', 3, 4),
('Sữa chua đào', 39000, 'sua-chua-dao.jpg', 'Sữa chua tươi mát kết hợp hương đào chín thơm lừng.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 4),
('Sữa chua dâu', 39000, 'sua-chua-dau.jpg', 'Sữa chua béo mịn hòa cùng siro dâu tây đỏ mọng.', 'DangBan', FALSE, NULL, FALSE, NULL, 0, 4),
('Combo Chill Cà Phê & Trà Đào', 55000, 'combo-uong-chill.jpg', 'Gồm 1x Cà phê sữa + 1x Trà đào, tiết kiệm 9.000đ cho cặp đôi.', 'DangBan', TRUE, 64000, TRUE, 'Combo Event', 4, 5);

-- 4b. Chi tiết combo mẫu
INSERT INTO ComboChiTiet (MaCombo, MaMonThanhPhan, SoLuong) VALUES
(13, 1, 1),
(13, 8, 1);

-- 4c. Cấu hình Menu Theo Mùa / Sự Kiện
INSERT INTO CauHinhMua (MaCauHinh, TieuDeSuKien, MoTaSuKien, DangBat) VALUES
('ACTIVE_SEASON', 'Menu Ngon Theo Mùa & Sự Kiện', 'Các món nước và combo được tuyển chọn riêng cho mùa lễ hội tại The Cow Coffee.', TRUE);

-- 4d. Chèn 19 nguyên liệu chuẩn theo bảng định lượng
INSERT INTO NguyenLieu (TenNguyenLieu, DonViTinh, TonKhoHienTai, TonKhoRefill, MucCanhBao, TrangThai) VALUES
('Bột cà phê rang xay', 'Gram', 5000, 5000, 500, 'ConHang'),
('Bột matcha', 'Gram', 500, 500, 100, 'ConHang'),
('Bột cacao', 'Gram', 1000, 1000, 200, 'ConHang'),
('Trà đen', 'Gram', 1000, 1000, 200, 'ConHang'),
('Trà lài', 'Gram', 1000, 1000, 200, 'ConHang'),
('Bột sữa', 'Gram', 2000, 2000, 300, 'ConHang'),
('Sữa đặc', 'ml', 5000, 5000, 500, 'ConHang'),
('Sữa tươi không đường', 'ml', 10000, 10000, 1000, 'ConHang'),
('Kem béo', 'ml', 2000, 2000, 300, 'ConHang'),
('Muối', 'Gram', 500, 500, 50, 'ConHang'),
('Đường', 'Gram', 3000, 3000, 400, 'ConHang'),
('Sữa chua', 'Hộp', 60, 60, 10, 'ConHang'),
('Siro hương dâu', 'ml', 1500, 1500, 200, 'ConHang'),
('Siro hương đào', 'ml', 1500, 1500, 200, 'ConHang'),
('Siro hương việt quất', 'ml', 1500, 1500, 200, 'ConHang'),
('Đào ngâm', 'Miếng', 60, 60, 10, 'ConHang'),
('Trân châu hoàng kim', 'Gram', 3000, 3000, 400, 'ConHang'),
('Ly nhựa + nắp + ống hút', 'Bộ', 500, 500, 50, 'ConHang'),
('Nước đường', 'ml', 3000, 3000, 300, 'ConHang');

-- 4e. Định lượng công thức nước (cho 1 ly)
INSERT INTO CongThucMon (MaSanPham, MaNguyenLieu, DinhLuong, GhiChu) VALUES
-- 1. Cà phê sữa
(1, 1, 25, 'Cà phê nguyên chất'),
(1, 7, 20, 'Sữa đặc'),
(1, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 2. Cà phê đen
(2, 1, 25, 'Cà phê nguyên chất'),
(2, 11, 10, 'Đường'),
(2, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 3. Cà phê muối
(3, 1, 25, 'Bột cà phê nguyên chất'),
(3, 7, 25, 'Sữa đặc'),
(3, 9, 35, 'Kem béo'),
(3, 10, 2, 'Muối'),
(3, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 4. Matcha latte
(4, 2, 5, 'Bột matcha'),
(4, 8, 120, 'Sữa tươi không đường'),
(4, 7, 25, 'Sữa đặc'),
(4, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 5. Cacao sữa
(5, 3, 15, 'Bột cacao'),
(5, 7, 30, 'Sữa đặc'),
(5, 8, 80, 'Sữa tươi không đường'),
(5, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 6. Cacao sữa muối
(6, 3, 15, 'Bột cacao'),
(6, 7, 30, 'Sữa đặc'),
(6, 8, 70, 'Sữa tươi không đường'),
(6, 9, 35, 'Kem béo'),
(6, 10, 3, 'Muối'),
(6, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 7. Bạc xỉu
(7, 1, 15, 'Cà phê nguyên chất'),
(7, 7, 35, 'Sữa đặc'),
(7, 8, 80, 'Sữa tươi không đường'),
(7, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 8. Trà đào
(8, 4, 10, 'Trà đen'),
(8, 14, 25, 'Siro hương đào'),
(8, 19, 20, 'Nước đường'),
(8, 16, 3, 'Đào ngâm'),
(8, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 9. Trà sữa trân châu hoàng kim
(9, 5, 10, 'Trà lài'),
(9, 6, 25, 'Bột sữa'),
(9, 11, 15, 'Đường'),
(9, 17, 50, 'Trân châu hoàng kim'),
(9, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 10. Sữa chua việt quất
(10, 12, 1, 'Sữa chua'),
(10, 15, 30, 'Siro hương việt quất'),
(10, 7, 25, 'Sữa đặc'),
(10, 8, 30, 'Sữa tươi không đường'),
(10, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 11. Sữa chua đào
(11, 12, 1, 'Sữa chua'),
(11, 14, 30, 'Siro hương đào'),
(11, 7, 25, 'Sữa đặc'),
(11, 8, 30, 'Sữa tươi không đường'),
(11, 18, 1, 'Ly nhựa + nắp + ống hút'),
-- 12. Sữa chua dâu
(12, 12, 1, 'Sữa chua'),
(12, 13, 30, 'Siro hương dâu'),
(12, 7, 25, 'Sữa đặc'),
(12, 8, 30, 'Sữa tươi không đường'),
(12, 18, 1, 'Ly nhựa + nắp + ống hút');

-- 5. Chèn bàn ăn (đồng bộ trạng thái với hóa đơn mẫu: Bàn 5 đang có hóa đơn ChoThanhToan)
INSERT INTO Ban (TenBan, MaCodeQR, TrangThai) VALUES
('Bàn 1', 'TABLE_01', 'Trong'),
('Bàn 2', 'TABLE_02', 'Trong'),
('Bàn 3', 'TABLE_03', 'Trong'),
('Bàn 4', 'TABLE_04', 'Trong'),
('Bàn 5', 'TABLE_05', 'CoKhach'),
('Bàn 6', 'TABLE_06', 'DatTruoc'),
('Bàn 7', 'TABLE_07', 'Trong'),
('Bàn 8', 'TABLE_08', 'Trong');

-- 6. Chèn khách hàng (dữ liệu mẫu ẩn danh)
INSERT INTO KhachHang (HoTen, SoDienThoai, Email, DiemTichLuy, TongDiemTichLuy) VALUES
('Nguyễn Thị Mai', '0000000101', 'mai.nt@example.com', 150, 150),
('Phạm Văn Nam', '0000000102', 'nam.pv@example.com', 80, 80),
('Lê Hoàng Long', '0000000103', 'long.lh@example.com', 320, 320);

-- 7. Chèn hóa đơn mẫu
INSERT INTO HoaDon (NgayTao, MaBan, MaNguoiDung, MaKhachHang, TongTien, TrangThai, LoaiHoaDon) VALUES
(CURRENT_TIMESTAMP, 1, 2, 1, 58000.0, 'DaThanhToan', 'TaiCho'),
(CURRENT_TIMESTAMP, 3, 2, 2, 117000.0, 'DaThanhToan', 'TaiCho'),
(CURRENT_TIMESTAMP, 8, 3, 3, 35000.0, 'DaThanhToan', 'TaiCho'),
(CURRENT_TIMESTAMP - INTERVAL '1 day', 2, 3, NULL, 68000.0, 'DaThanhToan', 'TaiCho'),
(CURRENT_TIMESTAMP, 5, 2, NULL, 39000.0, 'ChoThanhToan', 'TaiCho');

-- 8. Chèn chi tiết hóa đơn
INSERT INTO ChiTietHoaDon (MaHoaDon, MaSanPham, SoLuong, DonGia) VALUES
(1, 1, 2, 29000.0),
(2, 9, 3, 39000.0),
(3, 8, 1, 35000.0),
(4, 1, 1, 29000.0),
(4, 9, 1, 39000.0),
(5, 9, 1, 39000.0);

-- 9. Chèn dữ liệu chấm công mẫu
INSERT INTO ChamCong (MaNguoiDung, NgayChamCong, TenCa, GioVao, GioRa, SoGioLam, TrangThai, GhiChu) VALUES
(2, CURRENT_DATE, 'Ca Sáng (07:00 - 13:00)', CURRENT_DATE + TIME '06:55:00', CURRENT_DATE + TIME '13:00:00', 6.0, 'CoMat', 'Đúng giờ, chăm chỉ'),
(3, CURRENT_DATE, 'Ca Chiều (14:00 - 19:00)', CURRENT_DATE + TIME '14:15:00', NULL, 0.0, 'DiMuon', 'Kẹt xe 15 phút'),
(1, CURRENT_DATE, 'Ca Sáng (07:00 - 13:00)', CURRENT_DATE + TIME '07:00:00', CURRENT_DATE + TIME '13:00:00', 6.0, 'CoMat', 'Quản lý ca sáng');

-- 10. Tạo Index
CREATE INDEX IX_HoaDon_NgayTao_TrangThai ON HoaDon(NgayTao, TrangThai);
CREATE INDEX IX_SanPham_TrangThai ON SanPham(TrangThai);
CREATE INDEX IX_SanPham_NoiBatTheoMua ON SanPham(NoiBatTheoMua, ThuTuTheoMua);
CREATE INDEX IX_CongThucMon_SanPham ON CongThucMon(MaSanPham);
CREATE INDEX IX_ComboChiTiet_Combo ON ComboChiTiet(MaCombo);
CREATE UNIQUE INDEX UX_KhachHang_Email ON KhachHang(Email) WHERE Email IS NOT NULL;
CREATE INDEX IX_ChamCong_NgayChamCong ON ChamCong(NgayChamCong);
CREATE INDEX IX_ChamCong_NguoiDung ON ChamCong(MaNguoiDung);
CREATE INDEX idx_khachhang_tongdiemtichluy ON KhachHang(TongDiemTichLuy DESC);
CREATE INDEX IX_PhienChat_CapNhatLuc ON PhienChat(CapNhatLuc DESC);
CREATE INDEX IX_PhienChat_TrangThai ON PhienChat(TrangThai);
CREATE INDEX IX_TinNhanChat_MaPhien_Id ON TinNhanChat(MaPhien, MaTinNhan ASC);

-- 11. Bật Row Level Security (RLS) chuẩn Default-Deny cho toàn bộ bảng trên Supabase
ALTER TABLE VaiTro ENABLE ROW LEVEL SECURITY;
ALTER TABLE NguoiDung ENABLE ROW LEVEL SECURITY;
ALTER TABLE Ban ENABLE ROW LEVEL SECURITY;
ALTER TABLE DanhMuc ENABLE ROW LEVEL SECURITY;
ALTER TABLE SanPham ENABLE ROW LEVEL SECURITY;
ALTER TABLE KhachHang ENABLE ROW LEVEL SECURITY;
ALTER TABLE HoaDon ENABLE ROW LEVEL SECURITY;
ALTER TABLE ChiTietHoaDon ENABLE ROW LEVEL SECURITY;
ALTER TABLE ChamCong ENABLE ROW LEVEL SECURITY;
ALTER TABLE LuotTruyCapOnline ENABLE ROW LEVEL SECURITY;
ALTER TABLE NguyenLieu ENABLE ROW LEVEL SECURITY;
ALTER TABLE CongThucMon ENABLE ROW LEVEL SECURITY;
ALTER TABLE ComboChiTiet ENABLE ROW LEVEL SECURITY;
ALTER TABLE CauHinhMua ENABLE ROW LEVEL SECURITY;
ALTER TABLE PhienChat ENABLE ROW LEVEL SECURITY;
ALTER TABLE TinNhanChat ENABLE ROW LEVEL SECURITY;
