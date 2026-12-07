# Plan 006: Kiến trúc Tìm kiếm & Phân trang Nhân viên + Đồ uống

## 1. Kiến trúc Module
- `src/main/java/utils/PageResult.java`:
  - Hằng số `DEFAULT_PAGE_SIZE = 5`, `MAX_PAGE_SIZE = 50`.
  - Helper `normalizePage(Integer/String)` và `normalizePageSize(Integer/String)`.
  - Generic DTO chứa `items`, `page`, `pageSize`, `totalItems`, `totalPages`, `startItem`, `endItem`.
- `src/main/java/dao/UserDao.java`:
  - Thêm `searchEmployees(String name, String email, String status, int page, int pageSize)` trả về `PageResult<User>`.
  - Whitelist status: `"HoatDong"`, `"Khoa"`.
  - Dùng `COUNT(u)` trước; nếu `totalItems == 0` trả về list rỗng luôn; sau đó tính `effectivePage` (clamp về `totalPages`) rồi query danh sách kèm `LEFT JOIN FETCH u.role` + `setFirstResult`/`setMaxResults`.
- `src/main/java/dao/DrinkDao.java`:
  - Thêm `searchDrinks(String keyword, Integer categoryId, String status, int page, int pageSize)` trả về `PageResult<Drink>`.
  - Whitelist status: `"DangBan"`, `"NgungBan"`.
  - Query `COUNT(d)` rồi query trang `d` có `LEFT JOIN FETCH d.category ORDER BY d.maSanPham ASC`.
- `src/main/java/controller/admin/EmployeeServlet.java` & `DrinkServlet.java`:
  - Nạp tham số `GET` (`name`, `email`, `status` cho Employee; `keyword`, `categoryId`, `status` cho Drink) + `page`, `size`.
  - Truyền `pageResult` và các attribute filter xuống JSP. Khi `edit` hoặc sau `POST` có lỗi validation vẫn giữ danh sách theo trang hiện tại.
- `src/main/webapp/admin/employees.jsp` & `admin/drinks.jsp`:
  - Form `GET` tìm kiếm kết hợp, dropdown `size` (`5`, `10`, `20`), nút "Tìm kiếm" và "Đặt lại".
  - Thanh phân trang Bootstrap `pagination` dùng `<c:url>` + `<c:param>` để tự động encode tiếng Việt & giữ nguyên bộ lọc an toàn XSS.
