# Tasks 006: Tìm kiếm & Phân trang Nhân viên + Đồ uống

- [x] Task 1 (TDD Red): Tạo `SearchAndPaginationTest.java` kiểm thử `PageResult`, `UserDao.searchEmployees` (Tên, Email, Trạng thái, phân trang), `DrinkDao.searchDrinks` (Tên món, Danh mục, Trạng thái, phân trang) và chạy xác nhận FAIL.
- [x] Task 2 (TDD Green): Tạo `utils/PageResult.java`, implement `UserDao.searchEmployees` và `DrinkDao.searchDrinks`, chạy `SearchAndPaginationTest` xác nhận PASS.
- [x] Task 3: Cập nhật `EmployeeServlet.java` & `admin/employees.jsp` (tìm theo Tên, Email, Trạng thái + phân trang 5/10/20).
- [x] Task 4: Cập nhật `DrinkServlet.java` & `admin/drinks.jsp` (tìm theo Tên món, Danh mục, Trạng thái + phân trang 5/10/20).
- [x] Task 5: Chạy `mvn clean test package` PASS 100%, deploy Tomcat 11, smoke test HTTP 200 và cập nhật Memory Bank.
