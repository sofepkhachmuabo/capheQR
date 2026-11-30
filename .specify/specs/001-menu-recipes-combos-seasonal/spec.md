# Feature Specification: Menu Revamp, Drink Recipes, Integrated Category-Combo-Seasonal & Product Images

## 1. Mục tiêu
Nâng cấp hệ thống thực đơn The Cow Coffee theo 5 hạng mục:
1. **Làm lại 12 món nước chuẩn** kèm **19 nguyên liệu** và **Công thức định lượng cho 1 ly**.
2. **Giao diện Công thức nước**: Admin quản lý định mức nguyên liệu từng món + thông số refill/cảnh báo nguyên liệu; Nhân viên xem công thức pha chế chuẩn trên giao diện Staff.
3. **Quản lý Danh mục + Combo + Nước theo mùa tích hợp cho Admin**: Ngay trong trang Quản lý Danh mục (`/admin/drinks?view=categories`), Admin có thể Thêm/Sửa/Xóa Danh mục, Tạo/Sửa/Xóa Combo (gồm nhiều món thành phần, tính giá gốc -> giá ưu đãi combo), và Chọn các món/combo đưa lên mục **Theo Mùa / Sự Kiện (Event)** trên Menu. Không tách trang Combo riêng trên sidebar Admin.
4. **Mục Tạo Combo cho Nhân viên**: Nhân viên (`/staff/combos`) cũng có thể tạo/quản lý Combo nhanh ngoài quầy.
5. **Menu Khách hàng (`/menu`) & Thay mới ảnh**: Hiển thị khu vực **"Nước Ngon Theo Mùa / Event"** ở đầu thực đơn (theo cấu hình Admin đưa lên), hiển thị chi tiết món thành phần trên các thẻ Combo, sử dụng bộ ảnh mới đồng bộ cho 12 món nước & Combo, dọn bỏ ảnh cũ trùng lặp.

## 2. Acceptance Criteria
- **AC-1**: CSDL và `database_postgres.sql` chứa đủ 12 món nước mới, 19 nguyên liệu (với `TonKhoRefill`, `MucCanhBao`), bảng `CongThucMon` khớp chính xác định lượng từng ly (`Trà sữa trân châu hoàng kim` dùng `Bột sữa: 25g`).
- **AC-2**: Admin CRUD được Danh mục (`DanhMuc`), Tạo/Sửa/Xóa Combo (`SanPham` với `LaCombo = true` + `ComboChiTiet`), và chọn/bỏ chọn món/combo đưa lên mục **Theo Mùa / Event** ngay trên trang `/admin/drinks?view=categories`.
- **AC-3**: Nhân viên xem được Giao diện Công thức pha chế (`/staff/recipes`) và tạo/quản lý Combo (`/staff/combos`).
- **AC-4**: Trang `/menu` hiển thị đúng tiêu đề sự kiện/mùa, danh sách món theo mùa được Admin đưa lên, danh sách Combo kèm thành phần, và 12 món nước mới với ảnh mới hợp lệ (không ảnh vỡ).
- **AC-5**: Bộ test JUnit 5 (H2) đạt PASS 100%, `mvn clean test package` thành công, `persistence.xml` cục bộ (gitignored) hoạt động và Supabase được đồng bộ an toàn (bảo toàn hóa đơn cũ).
