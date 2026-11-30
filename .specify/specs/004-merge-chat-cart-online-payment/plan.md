# Architecture Plan: Two-Way Merge Zip (10)

1. Copy nguyên bản 21 file tính năng mới (Java + JSP/JS) từ `capheQR-main (10).zip` vào workspace (bỏ qua 17 file ảnh cũ trong `images/` & `admin/images/`).
2. Hợp nhất mã nguồn ở các file giao thoa:
   - `Order.java`, `PlaceOrderServlet.java`, `StaffOrderServlet.java`, `staff/orders.jsp`, `customer/order-success.jsp`.
   - `MenuServlet.java`: giữ tách luồng `/menu` & `/menu-online` và bổ sung `seasonalConfig`, `seasonalDrinks`.
   - `admin/common/header.jsp`, `admin/common/footer.jsp`, `staff/common/staff-header.jsp`, `staff/common/staff-footer.jsp`: hợp nhất mục `Chat Khách Hàng` + script `chat-auto-notifier.js` vào menu/footer đã nâng cấp.
   - `customer/menu-online.jsp`, `customer/menu-qr.jsp`, `customer/cart.jsp`: thêm khối Theo mùa/Combo + Base64 rendering + bỏ fallback Unsplash.
   - `database_postgres.sql`: bổ sung `PhuongThucThanhToan`, `TrangThaiThanhToan`, `PhienChat`, `TinNhanChat` + giữ nguyên 14 bảng & RLS.
3. Kiểm tra & bổ sung cột `HoaDon` + bật RLS trên Supabase, chạy toàn bộ JUnit 5 tests (`mvn clean test package`) và deploy WAR lên Tomcat 11.
