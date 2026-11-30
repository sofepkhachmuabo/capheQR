# Implementation Tasks

- [ ] Task 1 (TDD Red): Bổ sung test JUnit 5 cho `DrinkSizeUtils`, `DrinkDao.findBestSellersActive(4)` và tính giá `OrderDetail` Size M/L (+5.000đ, Combo cố định), xác nhận FAIL trước khi viết code.
- [ ] Task 2 (Backend & DB): Tạo `DrinkSizeUtils`, cập nhật `OrderDetail`, `database_postgres.sql`, `ChatDao.ensureSchema()`, `DrinkDao.findBestSellersActive(4)`, `MenuServlet`, `PlaceOrderServlet`, `StaffOrderServlet` để test PASS (Green).
- [ ] Task 3 (UI Customer & Staff): Cập nhật `menu-online.jsp`, `menu-qr.jsp`, `cart.jsp`, `order-success.jsp`, `staff/orders.jsp` cho Best Seller Top 4 + popup chọn Size M/L (+5.000đ).
- [ ] Task 4 (Verification & Deploy): Chạy `mvn clean test package`, kiểm chứng Supabase (`ChiTietHoaDon.SizeNuoc`, RLS `18/18`, Best Seller query), deploy lại Tomcat 11, cập nhật Memory Bank.
