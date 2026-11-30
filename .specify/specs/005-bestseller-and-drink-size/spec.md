# Feature Specification: Best Seller Top 4 & Chọn Size M/L (+5.000đ)

## User Story
1. **Mục & Nhãn Best Seller tự động (Top 4)**:
   - Hệ thống tự động thống kê **Top 4 món bán chạy nhất** (đang ở trạng thái `DangBan`) từ lịch sử đơn hàng `ChiTietHoaDon` (bỏ qua đơn `DaHuy`) để hiển thị tại khu vực **Best Seller** và tab lọc **`Best Seller`** trên menu khách hàng (`/menu`, `/menu-online`).
   - Toàn bộ thẻ món nằm trong Top 4 đều được gắn huy hiệu vàng nổi bật **`🔥 Best Seller`** ở góc trên bên trái ảnh món (tương thích hoàn toàn với nút `Hỏi món` góc trên bên phải).
2. **Chọn Size M / L (+5.000đ)**:
   - Khi khách hàng nhấn `+ Chọn` / `+ Thêm món` đối với đồ uống đơn (`!laCombo`), mở hộp thoại chọn nhanh **Size M** (giá gốc) hoặc **Size L** (`+5.000đ`) cùng **Số lượng**.
   - Đối với **Combo** (`laCombo = true`), giữ nguyên mức giá ưu đãi cố định (không cộng phụ thu size `5.000đ`).
   - Giỏ hàng tách dòng theo từng cặp `(MaSanPham, Size)` để khách có thể đặt đồng thời cả Size M và Size L của cùng một món.
   - Server (`PlaceOrderServlet`) tự kiểm chứng lại `size` theo whitelist (`M` / `L`) và tự tính đơn giá thực (`giaCoBan` hoặc `giaCoBan + 5000`), lưu `SizeNuoc` vào `ChiTietHoaDon` và hiển thị rõ tại `/cart`, hóa đơn thành công, và trang `/staff/orders`.

## Acceptance Criteria
- [ ] AC1: `DrinkDao.findBestSellersActive(4)` trả về tối đa 4 món `DangBan` có tổng `SoLuong` bán cao nhất từ `ChiTietHoaDon` (không tính đơn `DaHuy`), theo đúng thứ tự giảm dần.
- [ ] AC2: `MenuServlet` truyền `bestSellerDrinks` và `bestSellerIds` sang `menu-online.jsp` và `menu-qr.jsp`.
- [ ] AC3: `menu-online.jsp` & `menu-qr.jsp` hiển thị mục/pill **Best Seller** và huy hiệu **`🔥 Best Seller`** trên ảnh các món Top 4 (không che nút `Hỏi món`).
- [ ] AC4: Nhấn `+ Chọn` / `+ Thêm món` ở món đơn mở popup chọn Size M / L (`+5.000đ`) & Số lượng; Combo giữ nguyên giá cố định.
- [ ] AC5: Giỏ hàng (`cart.jsp`) quản lý theo khóa `id + size`, hiển thị rõ Size M/L, cho phép đổi size hoặc tăng/giảm/xóa từng size riêng biệt, và truyền `sizes[]` lên `/place-order`.
- [ ] AC6: `PlaceOrderServlet` dùng `DrinkSizeUtils` kiểm tra whitelist `M`/`L`, tính giá server-side (`L` cộng `5000đ`, Combo luôn không cộng phụ thu dù client gửi `L`), và lưu `SizeNuoc` vào `OrderDetail`.
- [ ] AC7: `staff/orders.jsp`, `StaffOrderServlet` và `customer/order-success.jsp` hiển thị rõ badge `Size M` / `Size L` theo từng chi tiết món.
- [ ] AC8: Bộ JUnit 5 test PASS 100%, schema `ChiTietHoaDon.SizeNuoc` và RLS Supabase (`18/18` bảng) được kiểm chứng, deploy lại Tomcat 11 thành công.
