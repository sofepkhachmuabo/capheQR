# Spec 006: Tìm kiếm kết hợp Phân trang Nhân viên & Đồ uống

## 1. Mục tiêu
Xây dựng chức năng tìm kiếm đa tiêu chí kết hợp phân trang phía Server/Database cho 2 màn hình quản trị:
1. **Quản lý Nhân viên (`/admin/employees`)**:
   - Tìm kiếm kết hợp theo **Tên nhân viên** (`name`), **Email** (`email`), và **Trạng thái** (`status`: `HoatDong` / `Khoa` / tất cả).
   - Phân trang với kích thước mặc định **5** bản ghi/trang (tùy chọn `5`, `10`, `20`, giới hạn tối đa `50` ở Server).
2. **Quản lý Đồ uống (`/admin/drinks`)**:
   - Tìm kiếm kết hợp theo **Tên món** (`keyword`), **Danh mục** (`categoryId`), và **Trạng thái** (`status`: `DangBan` / `NgungBan` / tất cả).
   - Phân trang với kích thước mặc định **5** bản ghi/trang (tùy chọn `5`, `10`, `20`, giới hạn tối đa `50` ở Server).

## 2. Tiêu chí Nghiệm thu (Acceptance Criteria)
- **AC-1 (Chuẩn hóa & giới hạn phân trang)**: `PageResult.normalizePage` luôn ép `page >= 1`; `PageResult.normalizePageSize` ép `size` trong `[1, 50]` (mặc định `5`). Nếu `page` vượt `totalPages`, tự động điều chỉnh về trang hợp lệ cuối cùng.
- **AC-2 (Tìm kiếm Nhân viên chuẩn xác)**: `UserDao.searchEmployees(name, email, status, page, size)` tìm kiếm không phân biệt hoa/thường (`LOWER LIKE`) với `name` và `email`, lọc chính xác `status` (`HoatDong` hoặc `Khoa`), bỏ qua giá trị rỗng/không hợp lệ (whitelist), sắp xếp ổn định và phân trang chính xác.
- **AC-3 (Tìm kiếm Đồ uống chuẩn xác)**: `DrinkDao.searchDrinks(keyword, categoryId, status, page, size)` tìm kiếm không phân biệt hoa/thường với `tenSanPham`, lọc theo `categoryId` và `status` (`DangBan` hoặc `NgungBan`), giữ đầy đủ `category` (không lỗi `LazyInitializationException`).
- **AC-4 (Bảo mật Parameterized Query & Chống DoS)**: Toàn bộ câu truy vấn dùng JPQL Parameterized Queries (`:name`, `:email`, `:status`...), cấm cộng chuỗi đầu vào vào query; `pageSize` bị chặn cứng tối đa `50`.
- **AC-5 (Giao diện Admin & Trạng thái UI)**:
  - Thanh tìm kiếm + lọc giữ nguyên giá trị vừa nhập sau khi submit (`GET`).
  - Liên kết phân trang (`1, 2, 3...`, Trước/Sau) và các nút Sửa/Xóa giữ nguyên query filter hiện hành.
  - Khi không có kết quả khớp bộ lọc, hiển thị trạng thái **Empty** rõ ràng kèm nút "Xóa bộ lọc".
