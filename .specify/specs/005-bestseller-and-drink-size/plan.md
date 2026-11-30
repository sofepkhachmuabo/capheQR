# Architectural Plan: Best Seller Top 4 & Drink Size M/L

## Data & Domain Layer
1. **`utils/DrinkSizeUtils.java`**:
   - Khai báo hằng số `SIZE_M = "M"`, `SIZE_L = "L"`, `SIZE_L_SURCHARGE = 5000.0`.
   - `normalizeSize(String rawSize, boolean isCombo)`: trả `null` nếu Combo; trả `"L"` nếu `"L"` (ignore-case), mặc định `"M"`.
   - `calculateUnitPrice(double basePrice, String normalizedSize, boolean isCombo)`: cộng `5000.0` khi `!isCombo && "L".equals(normalizedSize)`.
2. **`entity/OrderDetail.java` & `database_postgres.sql` & `ChatDao.ensureSchema()`**:
   - Thêm cột `@Column(name = "SizeNuoc", length = 10) private String sizeNuoc = "M";` trên `OrderDetail` và `ChiTietHoaDon`.
   - Cập nhật `ChatDao.ensureSchema()` tự động chạy `ALTER TABLE ChiTietHoaDon ADD COLUMN IF NOT EXISTS SizeNuoc VARCHAR(10) DEFAULT 'M';`.
3. **`dao/DrinkDao.java`**:
   - Bổ sung `findBestSellersActive(int limit)` truy vấn JPQL tổng `SUM(od.soLuong)` từ `OrderDetail` (`o.trangThai IS NULL OR o.trangThai <> 'DaHuy'`) chỉ lấy món `d.trangThai = 'DangBan'`, giữ nguyên thứ tự xếp hạng và gọi `fetchComboItems`.

## Controller & Security Layer (`hardened-backend-security`)
- **`controller/customer/MenuServlet.java`**: Gọi `drinkDao.findBestSellersActive(4)`, gán `bestSellerDrinks` và `bestSellerIds` (`Set<Integer>`).
- **`controller/customer/PlaceOrderServlet.java`**: Đọc `sizes = request.getParameterValues("sizes")`, kiểm tra độ dài khớp `drinkIds`, dùng `DrinkSizeUtils` chuẩn hóa size & tính lại `unitPrice` phía server (không đọc giá từ client).
- **`controller/staff/StaffOrderServlet.java`**: Đưa badge `Size M` / `Size L` vào HTML chi tiết đơn (`itemsHtml`) & summary (`itemsSummary`).

## Presentation Layer (`ui-ux-pro-architect`)
- **`menu-online.jsp` & `menu-qr.jsp`**:
  - Pill lọc `🔥 Best Seller`, mục `Món Best Seller Được Yêu Thích` (Top 4), badge `🔥 Best Seller` góc trên trái ảnh món, modal `#drinkSizeModal` hỗ trợ chọn Size M / Size L (`+5.000đ`) & Số lượng (bẫy focus Bootstrap, `Esc`, nút đóng rõ ràng), lưu giỏ theo `cartKey = id + '_' + size`.
- **`cart.jsp`**: Chuyển định danh dòng giỏ hàng sang `cartKey`, hiển thị badge Size & nút chuyển nhanh `M | L` cho món đơn, gửi `drinkIds[]`, `quantities[]`, `sizes[]`.
- **`order-success.jsp` & `staff/orders.jsp`**: Hiển thị badge `Size M` / `Size L` rõ ràng cho khách và nhân viên pha chế.
