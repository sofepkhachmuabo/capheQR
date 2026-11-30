# Architecture & Implementation Plan: Strict PNG/JPG Image Validation

## 1. Backend Architecture (`hardened-backend-security`)
- Tạo `src/main/java/utils/ImageValidationUtils.java` với hàm tĩnh `String validateImageReference(String rawImage)`:
  - Cho phép `null` hoặc chuỗi rỗng (dùng ảnh mặc định của hệ thống).
  - Chặn ký tự nguy hiểm (`..`, `<`, `>`, `"`, `'`, `\`, ký tự điều khiển) và các giao thức không an toàn (`javascript:`, `vbscript:`).
  - Hỗ trợ 3 dạng đầu vào hợp lệ:
    1. Data URL Base64: chỉ `^data:image/(png|jpeg);base64,[A-Za-z0-9+/=]+$` và độ dài chuỗi $\le 7\_200\_000$ ký tự ($\sim$ 5MB ảnh nhị phân).
    2. URL `http://` hoặc `https://`: phần path (trước `?` / `#`) phải kết thúc bằng `.png`, `.jpg` hoặc `.jpeg` (không phân biệt hoa thường).
    3. Đường dẫn/tên file nội bộ: không chứa khoảng trắng, phần path (trước `?` / `#`) phải kết thúc bằng `.png`, `.jpg` hoặc `.jpeg`.
  - Tích hợp kiểm tra vào `DrinkServlet.bindAndValidateDrink()`, `ComboService.saveCombo()` và `EmployeeServlet.validateEmployee()`.

## 2. Frontend Shared Module (`ui-ux-pro-architect`)
- Tạo `src/main/webapp/js/image-upload-validator.js` dùng chung cho cả Admin và Staff JSPs (`CowImageValidator`):
  - `handleFileInput(inputEl, opts)`: kiểm tra extension + MIME + size $\le$ 5MB + binary magic bytes (`readAsArrayBuffer` 8 bytes đầu) rồi nén Canvas giữ nguyên `image/png` hoặc `image/jpeg`.
  - `validateTextInput(inputEl, errorEl)`: kiểm tra live/submit trên ô text `hinhAnh`.
  - Hiển thị/ẩn thông báo lỗi inline (`role="alert"`) rõ ràng bên dưới vùng upload.
