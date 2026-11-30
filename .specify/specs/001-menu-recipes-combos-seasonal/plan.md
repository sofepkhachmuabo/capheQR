# Architectural Plan: 001-menu-recipes-combos-seasonal

## 1. Cấu trúc dữ liệu & Entities
- **Mở rộng `DanhMuc` (`entity.Category`)**:
  - Giữ `MaDanhMuc`, `TenDanhMuc`, `MoTa`; bổ sung `LoaiDanhMuc` (`Thuong`, `Combo`, `TheoMua`) và `ThuTu` (INT DEFAULT 0).
- **Mở rộng `SanPham` (`entity.Drink`)**:
  - Bổ sung `LaCombo` (BOOLEAN DEFAULT FALSE), `NoiBatTheoMua` (BOOLEAN DEFAULT FALSE), `NhanSuKien` (VARCHAR(60) NULL), `ThuTuTheoMua` (INT DEFAULT 0), `GiaGocCombo` (DECIMAL(18,2) NULL).
  - Thêm `@OneToMany` sang `ComboItem` để tải thành phần combo nhanh không N+1.
- **Bảng mới**:
  - `NguyenLieu` (`entity.Material`): `MaNguyenLieu`, `TenNguyenLieu` (UNIQUE), `DonViTinh`, `TonKhoHienTai`, `TonKhoRefill`, `MucCanhBao`, `TrangThai`, `NgayCapNhat`.
  - `CongThucMon` (`entity.ProductRecipe`): `MaCongThuc`, `MaSanPham` (FK -> SanPham), `MaNguyenLieu` (FK -> NguyenLieu), `DinhLuong`, `GhiChu`, UNIQUE(`MaSanPham`, `MaNguyenLieu`).
  - `ComboChiTiet` (`entity.ComboItem`): `MaComboChiTiet`, `MaCombo` (FK -> SanPham), `MaMonThanhPhan` (FK -> SanPham), `SoLuong`, UNIQUE(`MaCombo`, `MaMonThanhPhan`).
  - `CauHinhMua` (`entity.SeasonalConfig`): `MaCauHinh` (VARCHAR(30) PK, mặc định `'ACTIVE_SEASON'`), `TieuDeSuKien` (VARCHAR(120)), `MoTaSuKien` (VARCHAR(255)), `DangBat` (BOOLEAN DEFAULT TRUE), `NgayCapNhat` (TIMESTAMP).

## 2. Tầng Service, DAO & Servlet
- `CategoryDao`: thêm `create`, `update`, `delete`, `findAllOrdered()`.
- `DrinkDao`: nạp trước `comboItems` + `childDrink` (JOIN FETCH tránh N+1), thêm `findNonComboActive()`, `findSeasonalActive()`.
- `MaterialDao`, `ProductRecipeDao`, `ComboItemDao`, `SeasonalConfigDao`.
- `service.ComboService`: validate danh sách món con (`>= 1` món, không cho combo lồng vòng lặp chính nó, số lượng `> 0`), tính tổng `giaGocCombo`, kiểm tra giá combo `>= 0`, lưu giao dịch 2 bảng `SanPham` + `ComboChiTiet` trong 1 Transaction.
- `service.MenuRecipeService`: quản lý CRUD công thức định lượng món và nhóm công thức theo từng món để hiển thị trên Admin & Staff.
- **Servlets**:
  - `DrinkServlet` (`/admin/drinks`):
    - Mở rộng `view=categories` (GET/POST): thêm/sửa/xóa Danh mục, tạo/sửa/xóa Combo ngay trong cùng màn hình, cập nhật tên Sự kiện/Mùa (`CauHinhMua`) và bật/tắt `NoiBatTheoMua` cho từng món/combo.
  - `RecipeServlet` (`/admin/recipes`): giao diện Công thức nước & Bảng 19 nguyên liệu cho Admin.
  - `StaffRecipeServlet` (`/staff/recipes`): giao diện xem Công thức pha chế chuẩn cho Nhân viên.
  - `StaffComboServlet` (`/staff/combos`): mục cho Nhân viên tạo & quản lý Combo.
  - `MenuServlet` (`/menu`): nạp `seasonalConfig`, `seasonalDrinks`, `drinks` (kèm `comboItems`), `categories`.
