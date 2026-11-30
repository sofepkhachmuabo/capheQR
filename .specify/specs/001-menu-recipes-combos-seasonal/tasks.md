# Tasks Breakdown: 001-menu-recipes-combos-seasonal

- [ ] **Task 1**: Tạo bộ 13 ảnh mới bằng `image-generator` (12 món + 1 Combo), dọn ảnh trùng/cũ và đồng bộ `images/` & `admin/images/`.
- [ ] **Task 2**: Cập nhật `pom.xml` (JUnit 5 + H2 scope test), `database_postgres.sql` (schema + 19 nguyên liệu + 12 món + công thức + cấu hình mùa), `persistence.xml.example`, `JpaUtils.java`.
- [ ] **Task 3**: Cập nhật `Category.java`, `Drink.java` và tạo Entities `Material.java`, `ProductRecipe.java`, `ComboItem.java`, `SeasonalConfig.java`.
- [ ] **Task 4**: Viết bộ TDD JUnit 5 Tests (Red Phase) cho Category CRUD, ComboService (tạo combo, tính giá gốc, chống tự tham chiếu), Recipe định lượng, Seasonal Menu selection.
- [ ] **Task 5**: Implement DAOs, `ComboService`, `MenuRecipeService`, và các Servlets (`DrinkServlet`, `RecipeServlet`, `StaffRecipeServlet`, `StaffComboServlet`, `MenuServlet`). Xác nhận TDD Green Phase.
- [ ] **Task 6**: Cập nhật `admin/categories.jsp` (tích hợp Thêm/Sửa/Xóa Danh mục + Tạo/Quản lý Combo + Chọn Nước Theo Mùa/Event), `admin/drinks.jsp`, `admin/drink-form.jsp`, `admin/recipes.jsp`, `admin/common/header.jsp`, `staff/recipes.jsp`, `staff/combos.jsp`, `staff/common/staff-header.jsp`, `customer/menu.jsp`.
- [ ] **Task 7**: Chạy `mvn clean test package` PASS 100%, cấu hình `persistence.xml` cục bộ (gitignored) và đồng bộ an toàn schema + dữ liệu mới lên Supabase.
