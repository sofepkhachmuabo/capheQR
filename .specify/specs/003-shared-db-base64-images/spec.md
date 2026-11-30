# Feature Specification: Shared Database Base64 Image Storage & Upload Sync

## 1. Mục tiêu
Đồng bộ toàn bộ hình ảnh sản phẩm lên cột `HinhAnh` (`TEXT`) của cơ sở dữ liệu Supabase dùng chung dưới dạng **Base64 Data URL nén nhẹ (`data:image/jpeg;base64,...`, tối đa 560px, ~30-60KB/ảnh)** để mọi thành viên trong nhóm kết nối chung Supabase DB đều nhìn thấy ảnh ngay mà không cần gửi file ảnh cục bộ cho nhau.

## 2. Acceptance Criteria
- **AC-1**: Toàn bộ 13 món `DangBan` (12 món đơn + 1 Combo) trên Supabase DB lưu chuỗi `data:image/jpeg;base64,...` hợp lệ trong cột `SanPham.HinhAnh`.
- **AC-2**: Upload file PNG/JPG (giữ kiểm định whitelist `.png/.jpg/.jpeg`, magic bytes, $\le$ 5MB) luôn nén tối ưu ($\le 560\text{px}$, nền trắng cho PNG trong suốt, JPEG `0.82`) thành `data:image/jpeg;base64,...` đưa vào form lưu thẳng lên DB chung.
- **AC-3**: Khi Admin/Nhân viên bấm chọn ảnh mẫu Preset (`selectPresetImage` / `setStaffComboImg`) hoặc tạo Combo mới mặc định, JS tự chuyển ảnh mẫu đó sang `data:image/jpeg;base64,...` điền vào `hinhAnh` lưu thẳng lên DB chung.
- **AC-4**: Toàn bộ 100% thẻ `<img>` hiển thị `SanPham.hinhAnh` trên mọi trang Admin, Staff và Menu khách hàng (bao gồm `admin/categories.jsp` và `admin/recipes.jsp`) xử lý đúng chuỗi `data:image/...` và `https://...` mà không ghép sai tiền tố `/images/`.
- **AC-5**: Unit Tests JUnit 5 (H2) PASS 100%, đóng gói WAR thành công và deploy lên Tomcat 11 (`capheQR.war`).
