# Bite-sized Implementation Tasks

- [x] Task 1 (TDD Red): Viết `src/test/java/utils/ImageValidationUtilsTest.java` & bổ sung test từ chối ảnh sai định dạng trong `ComboService`; chạy `mvn test` xác nhận FAIL (Red).
- [x] Task 2 (Backend Green): Implement `src/main/java/utils/ImageValidationUtils.java` và tích hợp vào `DrinkServlet.java`, `ComboService.java`, `EmployeeServlet.java`; chạy `mvn test` xác nhận PASS (Green).
- [x] Task 3 (Shared JS): Viết `src/main/webapp/js/image-upload-validator.js` với kiểm tra extension, MIME, size $\le$ 5MB, binary magic bytes PNG/JPEG và inline error UI.
- [x] Task 4 (JSP Integration): Cập nhật `admin/drinks.jsp`, `admin/drink-form.jsp`, `admin/categories.jsp`, `admin/employees.jsp`, `staff/combos.jsp` sử dụng `accept=".png,.jpg,.jpeg,image/png,image/jpeg"` và `CowImageValidator`.
- [x] Task 5 (Converge & Redeploy): Chạy `mvn clean test package`, cập nhật WAR lên Tomcat 11 (`capheQR.war`), kiểm tra log sạch và đồng bộ Memory Bank.
