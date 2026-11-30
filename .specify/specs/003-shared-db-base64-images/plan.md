# Architecture Plan: Shared Base64 Images in Supabase

1. **Shared JS (`src/main/webapp/js/image-upload-validator.js`)**:
   - Nén mọi ảnh upload hợp lệ (`.png`, `.jpg`, `.jpeg`, kiểm tra magic bytes, $\le 5\text{MB}$) về max dimension `560px`, fill `#FFFFFF` cho kênh alpha PNG, xuất `data:image/jpeg;base64,...` quality `0.82`.
   - Thêm hàm `CowImageValidator.applyPresetAsBase64(presetSrc, opts)` chuyển ảnh mẫu `/images/<file>.jpg` sang `data:image/jpeg;base64,...` (fallback tên file nếu load lỗi).
2. **JSP Rendering Fixes**:
   - Sửa 4 thẻ `<img>` trong `admin/categories.jsp` (dòng Combo & Theo mùa) và `admin/recipes.jsp` (list món & header chi tiết) kiểm tra `startsWith('http') || startsWith('data:') || startsWith('/')` trước khi thêm prefix `/images/`.
   - Cập nhật `admin/drinks.jsp`, `admin/drink-form.jsp`, `admin/categories.jsp`, `staff/combos.jsp` gọi `applyPresetAsBase64` cho nút chọn ảnh mẫu và ảnh Combo mặc định.
3. **Database Sync**:
   - Dùng `javax.imageio.ImageIO` (JDK 26) nén 13 ảnh trong `src/main/webapp/images/` xuống max `560px` JPEG quality `0.82f` và cập nhật trực tiếp lên bảng `SanPham` của Supabase DB.
