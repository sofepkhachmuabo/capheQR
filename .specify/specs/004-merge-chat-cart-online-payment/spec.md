# Feature Specification: Merge Zip (10) Chat & Online Payment / Split Menu

## 1. Mục tiêu
Hợp nhất đầy đủ 2 cụm tính năng mới từ `capheQR-main (10).zip`:
1. **Hệ thống Chat Realtime** (Khách hàng $\leftrightarrow$ Nhân viên / Admin) gồm Servlets, `ChatDao`, `ChatSession`, `ChatMessage`, `ChatSchemaListener`, `chat-workspace.jsp`, `customer-chat-widget.jsp`, badge unread trên Sidebar Admin & Navbar Staff.
2. **Tách luồng Menu Online / QR + Trang Giỏ Hàng `/cart` + Thanh Toán Online** (`CartServlet`, `OnlinePaymentServlet`, `menu-online.jsp`, `menu-qr.jsp`, `cart.jsp`, mở rộng `Order`, `PlaceOrderServlet`, `StaffOrderServlet`, `staff/orders.jsp`, `order-success.jsp`).
Trong khi **giữ nguyên 100%** toàn bộ công việc đã hoàn thành trước đó: thực đơn 12 món mới + 19 nguyên liệu + 54 công thức, Danh mục tích hợp Combo & Theo mùa, Staff Recipes & Combos, bộ 13 ảnh mới lưu Base64 trên Supabase DB, giới hạn ảnh PNG/JPG/JPEG ($\le$ 5MB), và Supabase RLS.

## 2. Acceptance Criteria
- **AC-1**: Cả 2 trang `menu-online.jsp` và `menu-qr.jsp` đều nhận `seasonalConfig` & `seasonalDrinks` từ `MenuServlet`, hiển thị mục Nổi Bật Theo Mùa / Event, thành phần Combo + giá gạch ngang, widget Chat khách hàng và ảnh Base64 `data:image/...` + fallback `ca-phe-sua.jpg` (không còn fallback Unsplash).
- **AC-2**: Sidebar Admin (`admin/common/header.jsp`) và Navbar Staff (`staff/common/staff-header.jsp`) có đầy đủ link **Chat Khách Hàng** kèm giữ nguyên các mục **Danh mục, Combo & Mùa**, **Công thức nước & NL**, **Công Thức Nước**, **Quản Lý Combo**.
- **AC-3**: Giỏ hàng `/cart` (`customer/cart.jsp`), thanh toán Online (`OnlinePaymentServlet`), `PlaceOrderServlet`, `StaffOrderServlet` và `Order` (`PhuongThucThanhToan`, `TrangThaiThanhToan`) hoạt động đồng bộ; Supabase `HoaDon`, `PhienChat`, `TinNhanChat` đủ cột/bảng và giữ `rls = true`.
- **AC-4**: Bộ test JUnit 5 (H2) PASS 100%, đóng gói WAR thành công và chạy mượt trên Tomcat 11.
