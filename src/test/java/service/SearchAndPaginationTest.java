package service;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.RoleDao;
import dao.UserDao;
import entity.Category;
import entity.Drink;
import entity.Role;
import entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;
import utils.PageResult;

import static org.junit.jupiter.api.Assertions.*;

class SearchAndPaginationTest {

    private UserDao userDao;
    private RoleDao roleDao;
    private DrinkDao drinkDao;
    private CategoryDao categoryDao;

    @BeforeAll
    static void initTestPu() {
        System.setProperty("JPA_PU_NAME", "CoffeeShopTestPU");
    }

    @BeforeEach
    void resetDb() {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM Attendance").executeUpdate();
            em.createQuery("DELETE FROM ComboItem").executeUpdate();
            em.createQuery("DELETE FROM ProductRecipe").executeUpdate();
            em.createQuery("DELETE FROM OrderDetail").executeUpdate();
            em.createQuery("DELETE FROM Order").executeUpdate();
            em.createQuery("DELETE FROM Drink").executeUpdate();
            em.createQuery("DELETE FROM Category").executeUpdate();
            em.createQuery("DELETE FROM User").executeUpdate();
            em.createQuery("DELETE FROM Role").executeUpdate();
            tx.commit();
        } finally {
            if (tx.isActive()) tx.rollback();
            em.close();
        }

        userDao = new UserDao();
        roleDao = new RoleDao();
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
    }

    @Test
    void testPageResultNormalizationAndBounds() {
        assertEquals(1, PageResult.normalizePage(null));
        assertEquals(1, PageResult.normalizePage("abc"));
        assertEquals(1, PageResult.normalizePage("-5"));
        assertEquals(3, PageResult.normalizePage("3"));

        assertEquals(PageResult.DEFAULT_PAGE_SIZE, PageResult.normalizePageSize(null));
        assertEquals(PageResult.DEFAULT_PAGE_SIZE, PageResult.normalizePageSize("0"));
        assertEquals(10, PageResult.normalizePageSize("10"));
        assertEquals(PageResult.MAX_PAGE_SIZE, PageResult.normalizePageSize("999"));
    }

    @Test
    void testSearchEmployeesByNameEmailStatusAndPagination() {
        Role adminRole = new Role("ADMIN", "Quản trị viên");
        Role staffRole = new Role("NHANVIEN", "Nhân viên");
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(adminRole);
            em.persist(staffRole);
            tx.commit();
        } finally {
            if (tx.isActive()) tx.rollback();
            em.close();
        }

        userDao.create(new User("Nguyễn Văn An", "an.nv@example.com", "0900000001", "h1", "HoatDong", adminRole));
        userDao.create(new User("Trần Thị Bình", "binh.tt@example.com", "0900000002", "h2", "HoatDong", staffRole));
        userDao.create(new User("Lê Hoàng An", "an.lh@example.com", "0900000003", "h3", "Khoa", staffRole));
        userDao.create(new User("Phạm Minh Đức", "duc.pm@example.com", "0900000004", "h4", "HoatDong", staffRole));
        userDao.create(new User("Võ Thu Hà", "ha.vt@example.com", "0900000005", "h5", "HoatDong", staffRole));
        userDao.create(new User("Đặng Quốc Bảo", "bao.dq@example.com", "0900000006", "h6", "Khoa", staffRole));
        userDao.create(new User("Hoàng Gia Huy", "huy.hg@example.com", "0900000007", "h7", "HoatDong", staffRole));

        // 1. Phân trang toàn bộ (size=5 -> trang 1 có 5, trang 2 có 2)
        PageResult<User> page1 = userDao.searchEmployees(null, null, null, 1, 5);
        assertEquals(7L, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(5, page1.getItems().size());
        assertEquals(1, page1.getStartItem());
        assertEquals(5, page1.getEndItem());

        PageResult<User> page2 = userDao.searchEmployees(null, null, null, 2, 5);
        assertEquals(2, page2.getItems().size());
        assertEquals(6, page2.getStartItem());
        assertEquals(7, page2.getEndItem());

        // 2. Trang vượt quá totalPages tự động clamp về trang cuối
        PageResult<User> pageOverflow = userDao.searchEmployees(null, null, null, 99, 5);
        assertEquals(2, pageOverflow.getPage());
        assertEquals(2, pageOverflow.getItems().size());

        // 3. Tìm kết hợp Tên + Trạng thái (không phân biệt hoa/thường)
        PageResult<User> byNameActive = userDao.searchEmployees("an", null, "HoatDong", 1, 5);
        assertEquals(1L, byNameActive.getTotalItems());
        assertEquals("an.nv@example.com", byNameActive.getItems().get(0).getEmail());
        assertNotNull(byNameActive.getItems().get(0).getRole());

        // 4. Tìm kết hợp Tên + Email + Trạng thái Khoa
        PageResult<User> byNameEmailLocked = userDao.searchEmployees("an", "an.lh", "Khoa", 1, 5);
        assertEquals(1L, byNameEmailLocked.getTotalItems());
        assertEquals("Lê Hoàng An", byNameEmailLocked.getItems().get(0).getHoTen());

        // 5. Status lạ phải bị bỏ qua (whitelist -> không lọc status, vẫn parameterized an toàn)
        PageResult<User> invalidStatus = userDao.searchEmployees(null, "binh.tt", "Hacked'; DROP TABLE NguoiDung;--", 1, 5);
        assertEquals(1L, invalidStatus.getTotalItems());
        assertEquals("Trần Thị Bình", invalidStatus.getItems().get(0).getHoTen());
    }

    @Test
    void testSearchDrinksByKeywordCategoryStatusAndPagination() {
        Category catCoffee = categoryDao.create(new Category("Cà Phê", "", "Thuong", 1));
        Category catTea = categoryDao.create(new Category("Trà", "", "Thuong", 2));

        drinkDao.create(new Drink("Cà phê sữa", 29000.0, "ca-phe-sua.jpg", "", "DangBan", catCoffee));
        drinkDao.create(new Drink("Cà phê đen", 25000.0, "ca-phe-den.jpg", "", "DangBan", catCoffee));
        drinkDao.create(new Drink("Cà phê muối", 35000.0, "ca-phe-muoi.jpg", "", "NgungBan", catCoffee));
        drinkDao.create(new Drink("Bạc xỉu", 32000.0, "bac-xiu.jpg", "", "DangBan", catCoffee));
        drinkDao.create(new Drink("Trà đào", 35000.0, "tra-dao.jpg", "", "DangBan", catTea));
        drinkDao.create(new Drink("Trà sữa hoàng kim", 39000.0, "tra-sua-hoang-kim.jpg", "", "DangBan", catTea));
        drinkDao.create(new Drink("Trà vải", 36000.0, "tra-dao.jpg", "", "NgungBan", catTea));

        // 1. Toàn bộ size=5 -> 2 trang (5 + 2)
        PageResult<Drink> p1 = drinkDao.searchDrinks(null, null, null, 1, 5);
        assertEquals(7L, p1.getTotalItems());
        assertEquals(2, p1.getTotalPages());
        assertEquals(5, p1.getItems().size());
        assertNotNull(p1.getItems().get(0).getCategory().getTenDanhMuc());

        // 2. Tìm theo Tên + Danh mục + Trạng thái
        PageResult<Drink> coffeeActive = drinkDao.searchDrinks("cà phê", catCoffee.getMaDanhMuc(), "DangBan", 1, 5);
        assertEquals(2L, coffeeActive.getTotalItems());
        assertTrue(coffeeActive.getItems().stream().allMatch(d -> "DangBan".equals(d.getTrangThai())));

        // 3. Lọc món NgungBan trong danh mục Trà
        PageResult<Drink> teaStopped = drinkDao.searchDrinks(null, catTea.getMaDanhMuc(), "NgungBan", 1, 5);
        assertEquals(1L, teaStopped.getTotalItems());
        assertEquals("Trà vải", teaStopped.getItems().get(0).getTenSanPham());
    }
}
