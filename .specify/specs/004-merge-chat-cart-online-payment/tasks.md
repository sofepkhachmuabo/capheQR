# Implementation Tasks

- [x] Task 1: Trích xuất 21 file tính năng mới (Chat + Cart/Online Payment + menu-online/qr) từ `(10).zip` vào workspace (không lấy 17 ảnh cũ).
- [x] Task 2: Hợp nhất `Order.java`, `PlaceOrderServlet.java`, `StaffOrderServlet.java`, `MenuServlet.java`.
- [x] Task 3: Hợp nhất `header.jsp`, `footer.jsp`, `staff-header.jsp`, `staff-footer.jsp`, `staff/orders.jsp`, `customer/order-success.jsp`, `customer/menu.jsp`.
- [x] Task 4: Tích hợp khối Theo mùa/Event, Combo & ảnh Base64/fallback mới vào `customer/menu-online.jsp`, `customer/menu-qr.jsp`, `customer/cart.jsp`.
- [x] Task 5: Bổ sung test JUnit 5 cho `Order` fields mới, cập nhật `database_postgres.sql` + đồng bộ an toàn Supabase (`HoaDon` columns + `PhienChat`/`TinNhanChat` + RLS), chạy `mvn clean test package` & deploy Tomcat 11.
