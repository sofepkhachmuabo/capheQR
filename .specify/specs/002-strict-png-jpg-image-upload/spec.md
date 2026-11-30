# Feature Specification: Strict PNG/JPG Image Upload & Input Validation

## 1. Mục tiêu
Giới hạn toàn bộ các điểm tải lên và nhập đường dẫn hình ảnh (Đồ uống, Combo của Admin & Nhân viên, Ảnh đại diện Nhân viên) chỉ chấp nhận định dạng **`.png`, `.jpg`, `.jpeg`**, dung lượng **$\le$ 5MB**, chống file giả mạo phần mở rộng (magic bytes) và chống chuỗi/MIME không an toàn (`SVG`, `GIF`, `WebP`, `../`, XSS).

## 2. Phạm vi áp dụng
- Đồ uống Admin: `admin/drinks.jsp`, `admin/drink-form.jsp`, `DrinkServlet.java`
- Combo Admin & Nhân viên: `admin/categories.jsp`, `staff/combos.jsp`, `ComboService.java`
- Nhân viên Admin: `admin/employees.jsp`, `EmployeeServlet.java`
- Helper dùng chung: `utils.ImageValidationUtils` (Java), `js/image-upload-validator.js` (Frontend)

## 3. Acceptance Criteria
- **AC-1**: Mọi `<input type="file">` sử dụng `accept=".png,.jpg,.jpeg,image/png,image/jpeg"`.
- **AC-2**: Frontend kiểm tra phần mở rộng (`.png`, `.jpg`, `.jpeg`), MIME (`image/png`, `image/jpeg`), kích thước $\le$ 5MB và **magic bytes** header (PNG `89 50 4E 47 0D 0A 1A 0A`, JPEG `FF D8 FF`) trước khi nhận ảnh; từ chối tức thì và hiển thị thông báo lỗi inline thân thiện (không dùng `alert` gây gián đoạn), giữ đúng MIME `image/png` hoặc `image/jpeg` khi nén qua Canvas.
- **AC-3**: Ô nhập tên file / URL chỉ chấp nhận đuôi `.png`, `.jpg`, `.jpeg` hoặc Data URL `data:image/png;base64,...` / `data:image/jpeg;base64,...`, chặn trước khi submit form nếu sai định dạng.
- **AC-4**: Backend (`DrinkServlet`, `ComboService`, `EmployeeServlet` qua `ImageValidationUtils`) validate 100% dữ liệu `hinhAnh` trước khi lưu DB; từ chối các định dạng khác (`.gif`, `.webp`, `.svg`, `data:image/svg+xml`, path traversal `../`) và trả thông báo lỗi rõ ràng.
- **AC-5**: Unit Test JUnit 5 (`ImageValidationUtilsTest` & `CategoryComboSeasonalTest`) PASS 100%, đóng gói WAR thành công và cập nhật lên Tomcat 11 đang chạy.
