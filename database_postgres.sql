-- SQL Script khởi tạo CSDL PostgreSQL cho Supabase (Không dùng ngoặc kép để PostgreSQL tự khớp tên bảng với Hibernate)
-- Dự án: QRCoffeePoly

-- 0. Xóa các bảng cũ nếu tồn tại
DROP TABLE IF EXISTS TinNhanChat CASCADE;
DROP TABLE IF EXISTS PhienChat CASCADE;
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
    MoTa VARCHAR(255)
);

-- 5. Bảng Sản phẩm (SanPham)
CREATE TABLE SanPham (
    MaSanPham SERIAL PRIMARY KEY,
    TenSanPham VARCHAR(100) NOT NULL,
    GiaCoBan DECIMAL(18,2) NOT NULL CHECK (GiaCoBan >= 0),
    HinhAnh TEXT,
    MoTa TEXT,
    TrangThai VARCHAR(20) DEFAULT 'DangBan',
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

-- ===================================================
-- 11. Bảng Phiên Chat Khách hàng - Nhân viên (PhienChat)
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

-- 12. Bảng Tin nhắn Chat (TinNhanChat)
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
INSERT INTO DanhMuc (TenDanhMuc, MoTa) VALUES 
('Cà Phê', 'Các món nước chế biến từ hạt cà phê chất lượng cao'),
('Trà Sữa', 'Trà sữa béo ngậy kèm các loại topping phong phú'),
('Nước Ép & Sinh Tố', 'Nước trái cây tươi mát, giàu vitamin');

-- 4. Chèn sản phẩm
INSERT INTO SanPham (TenSanPham, GiaCoBan, HinhAnh, MoTa, TrangThai, MaDanhMuc) VALUES 
('Cà Phê Sữa Đá', 29000, 'https://images.unsplash.com/photo-1541167760496-1628856ab772?w=500', 'Cà phê sữa đá truyền thống đậm vị.', 'DangBan', 1),
('Cà Phê Đen Đá', 25000, 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=500', 'Cà phê đen nguyên chất không đường.', 'DangBan', 1),
('Trà Sữa Trân Châu Hoàng Kim', 39000, 'https://images.unsplash.com/photo-1541658016709-82535e94bc69?w=500', 'Trà sữa béo ngậy và trân châu hoàng kim.', 'DangBan', 2),
('Trà Đào Cam Sả', 35000, 'https://images.unsplash.com/photo-1497534446932-c925b458314e?w=500', 'Trà đào hương cam sả thanh ngọt.', 'DangBan', 2),
('Nước Ép Cam Tươi', 32000, 'https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?w=500', 'Nước cam vắt giàu vitamin C.', 'DangBan', 3),
('Sinh Tố Bơ', 42000, 'https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=500', 'Sinh tố bơ sáp béo ngậy.', 'DangBan', 3);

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
(2, 3, 3, 39000.0),
(3, 4, 1, 35000.0),
(4, 1, 1, 29000.0),
(4, 3, 1, 39000.0),
(5, 3, 1, 39000.0);

-- 9. Chèn dữ liệu chấm công mẫu
INSERT INTO ChamCong (MaNguoiDung, NgayChamCong, TenCa, GioVao, GioRa, SoGioLam, TrangThai, GhiChu) VALUES
(2, CURRENT_DATE, 'Ca Sáng (07:00 - 13:00)', CURRENT_DATE + TIME '06:55:00', CURRENT_DATE + TIME '13:00:00', 6.0, 'CoMat', 'Đúng giờ, chăm chỉ'),
(3, CURRENT_DATE, 'Ca Chiều (14:00 - 19:00)', CURRENT_DATE + TIME '14:15:00', NULL, 0.0, 'DiMuon', 'Kẹt xe 15 phút'),
(1, CURRENT_DATE, 'Ca Sáng (07:00 - 13:00)', CURRENT_DATE + TIME '07:00:00', CURRENT_DATE + TIME '13:00:00', 6.0, 'CoMat', 'Quản lý ca sáng');

-- 10. Tạo Index
CREATE INDEX IX_HoaDon_NgayTao_TrangThai ON HoaDon(NgayTao, TrangThai);
CREATE INDEX IX_SanPham_TrangThai ON SanPham(TrangThai);
CREATE UNIQUE INDEX UX_KhachHang_Email ON KhachHang(Email) WHERE Email IS NOT NULL;
CREATE INDEX IX_ChamCong_NgayChamCong ON ChamCong(NgayChamCong);
CREATE INDEX IX_ChamCong_NguoiDung ON ChamCong(MaNguoiDung);
CREATE INDEX idx_khachhang_tongdiemtichluy ON KhachHang(TongDiemTichLuy DESC);
CREATE INDEX IX_PhienChat_CapNhatLuc ON PhienChat(CapNhatLuc DESC);
CREATE INDEX IX_PhienChat_TrangThai ON PhienChat(TrangThai);
CREATE INDEX IX_TinNhanChat_MaPhien_Id ON TinNhanChat(MaPhien, MaTinNhan ASC);
