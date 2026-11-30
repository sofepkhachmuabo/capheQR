# Implementation Tasks

- [x] Task 1 (TDD): Bổ sung test lưu & đọc lại chuỗi `data:image/jpeg;base64,...` qua Hibernate (`CategoryComboSeasonalTest`) + test `ImageValidationUtils`.
- [x] Task 2 (JS Helper): Cập nhật `src/main/webapp/js/image-upload-validator.js` nén max 560px + `#FFFFFF` alpha fill + `applyPresetAsBase64`.
- [x] Task 3 (JSPs): Sửa 4 thẻ `<img>` trong `admin/categories.jsp`, `admin/recipes.jsp` và cập nhật Preset -> Base64 trên `drinks.jsp`, `drink-form.jsp`, `categories.jsp`, `staff/combos.jsp`.
- [x] Task 4 (Supabase Sync): Chạy script cập nhật 13 ảnh Base64 nén nhẹ lên Supabase DB và kiểm chứng bằng `JpaVerifyTool`.
- [x] Task 5 (Converge & Redeploy): Chạy `mvn clean test package` PASS 100%, deploy WAR lên Tomcat 11 và cập nhật Memory Bank.
