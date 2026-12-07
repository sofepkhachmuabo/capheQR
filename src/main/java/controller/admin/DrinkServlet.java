package controller.admin;

import dao.CategoryDao;
import dao.DrinkDao;
import dao.SeasonalConfigDao;
import entity.Category;
import entity.Drink;
import entity.SeasonalConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.ComboService;
import utils.JpaUtils;
import utils.PageResult;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet xử lý các chức năng Thêm, Sửa, Xóa, Hiển thị (CRUD) cho đối tượng Thức uống (Drinks / SanPham).
 */
@WebServlet("/admin/drinks")
public class DrinkServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(DrinkServlet.class.getName());

    private DrinkDao drinkDao;
    private CategoryDao categoryDao;
    private ComboService comboService;
    private SeasonalConfigDao seasonalConfigDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
        comboService = new ComboService();
        seasonalConfigDao = new SeasonalConfigDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String view = request.getParameter("view");
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            if ("categories".equals(view) && "list".equals(action)) {
                listCategories(request, response);
                return;
            }
            if ("bestsellers".equals(view) && "list".equals(action)) {
                showBestSellers(request, response);
                return;
            }

            switch (action) {
                case "new":
                    request.setAttribute("categories", categoryDao.findAll());
                    request.setAttribute("isEdit", false);
                    request.getRequestDispatcher("/admin/drink-form.jsp").forward(request, response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                case "delete":
                    deleteDrink(request, response);
                    break;
                case "list":
                default:
                    listDrinks(request, response);
                    break;
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý GET /admin/drinks", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi hệ thống.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) {
            action = "insert";
        }

        try {
            switch (action) {
                case "insert":
                    insertDrink(request, response);
                    break;
                case "update":
                    updateDrink(request, response);
                    break;
                case "save-category":
                    saveCategory(request, response);
                    break;
                case "delete-category":
                    deleteCategory(request, response);
                    break;
                case "save-combo":
                    saveCombo(request, response);
                    break;
                case "delete-combo":
                    deleteCombo(request, response);
                    break;
                case "save-seasonal-config":
                    saveSeasonalConfig(request, response);
                    break;
                case "toggle-seasonal":
                    toggleSeasonal(request, response);
                    break;
                default:
                    listDrinks(request, response);
                    break;
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý POST /admin/drinks", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi hệ thống.");
        }
    }

    // Hiển thị danh sách danh mục tích hợp Quản lý Combo & Nước Theo Mùa / Sự Kiện (không tách trang riêng)
    private void listCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> categories = categoryDao.findAll();
        List<Drink> allDrinks = drinkDao.findAll();
        List<Drink> singleDrinks = new ArrayList<>();
        List<Drink> combos = new ArrayList<>();
        Map<Integer, Long> drinkCountByCategory = new HashMap<>();

        List<Drink> activeDrinks = new ArrayList<>();
        for (Drink d : allDrinks) {
            if (d.getCategory() != null) {
                int catId = d.getCategory().getMaDanhMuc();
                drinkCountByCategory.put(catId, drinkCountByCategory.getOrDefault(catId, 0L) + 1L);
            }
            if (d.isLaCombo()) {
                combos.add(d);
            } else if ("DangBan".equals(d.getTrangThai())) {
                singleDrinks.add(d);
            }
            if ("DangBan".equals(d.getTrangThai())) {
                activeDrinks.add(d);
            }
        }

        Integer editCatId = parseIntSafe(request.getParameter("editCatId"));
        if (editCatId != null) {
            request.setAttribute("editingCategory", categoryDao.findById(editCatId));
        }

        Integer editComboId = parseIntSafe(request.getParameter("editComboId"));
        if (editComboId != null) {
            Drink editingCombo = drinkDao.findByIdWithCombo(editComboId);
            if (editingCombo != null && editingCombo.isLaCombo()) {
                request.setAttribute("editingCombo", editingCombo);
                Map<Integer, Integer> editComboQtyMap = new LinkedHashMap<>();
                if (editingCombo.getComboItems() != null) {
                    editingCombo.getComboItems().forEach(ci -> {
                        if (ci.getChildDrink() != null) {
                            editComboQtyMap.put(ci.getChildDrink().getMaSanPham(), ci.getSoLuong());
                        }
                    });
                }
                request.setAttribute("editingComboQtyMap", editComboQtyMap);
            }
        }

        SeasonalConfig seasonalConfig = seasonalConfigDao.getActiveConfig();

        request.setAttribute("categories", categories);
        request.setAttribute("allDrinks", activeDrinks);
        request.setAttribute("singleDrinks", singleDrinks);
        request.setAttribute("combos", combos);
        request.setAttribute("drinkCountByCategory", drinkCountByCategory);
        request.setAttribute("seasonalConfig", seasonalConfig);
        request.getRequestDispatcher("/admin/categories.jsp").forward(request, response);
    }

    private void saveCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Integer id = parseIntSafe(request.getParameter("categoryId"));
        String name = request.getParameter("tenDanhMuc");
        String desc = request.getParameter("moTa");
        String type = request.getParameter("loaiDanhMuc");
        Integer order = parseIntSafe(request.getParameter("thuTu"));

        String trimmedName = name != null ? name.trim() : "";
        String trimmedType = (type != null && ("Combo".equals(type.trim()) || "TheoMua".equals(type.trim())))
                ? type.trim()
                : "Thuong";

        try {
            if (trimmedName.isEmpty() || trimmedName.length() > 100) {
                throw new IllegalArgumentException("Tên danh mục phải từ 1 đến 100 ký tự.");
            }
            Category dup = categoryDao.findByNameIgnoreCase(trimmedName);
            if (dup != null && (id == null || dup.getMaDanhMuc() != id)) {
                throw new IllegalArgumentException("Danh mục '" + trimmedName + "' đã tồn tại.");
            }
            if (id == null) {
                categoryDao.create(new Category(
                        trimmedName,
                        desc != null ? desc.trim() : null,
                        trimmedType,
                        order != null ? order : 0
                ));
                session.setAttribute("categorySuccess", "Đã thêm danh mục mới '" + trimmedName + "'!");
            } else {
                Category existing = categoryDao.findById(id);
                if (existing == null) {
                    throw new IllegalArgumentException("Không tìm thấy danh mục cần sửa.");
                }
                existing.setTenDanhMuc(trimmedName);
                existing.setMoTa(desc != null ? desc.trim() : null);
                existing.setLoaiDanhMuc(trimmedType);
                existing.setThuTu(order != null ? order : 0);
                categoryDao.update(existing);
                session.setAttribute("categorySuccess", "Đã cập nhật danh mục '" + trimmedName + "'!");
            }
        } catch (IllegalArgumentException iae) {
            session.setAttribute("categoryError", iae.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi lưu danh mục", ex);
            session.setAttribute("categoryError", "Không thể lưu danh mục. Vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories");
    }

    private void deleteCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Integer id = parseIntSafe(request.getParameter("categoryId"));
        try {
            if (id == null) {
                throw new IllegalArgumentException("Mã danh mục cần xóa không hợp lệ.");
            }
            categoryDao.delete(id);
            session.setAttribute("categorySuccess", "Đã xóa danh mục thành công!");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            session.setAttribute("categoryError", ex.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xóa danh mục id=" + id, ex);
            session.setAttribute("categoryError", "Không thể xóa danh mục này.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories");
    }

    private void saveCombo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        try {
            Integer comboId = parseIntSafe(request.getParameter("comboId"));
            String name = request.getParameter("tenSanPham");
            Integer categoryId = parseIntSafe(request.getParameter("maDanhMuc"));
            String priceStr = request.getParameter("giaCoBan");
            String image = request.getParameter("hinhAnh");
            String desc = request.getParameter("moTa");
            String status = request.getParameter("trangThai");
            boolean seasonal = "true".equalsIgnoreCase(request.getParameter("noiBatTheoMua"))
                    || "on".equalsIgnoreCase(request.getParameter("noiBatTheoMua"));
            String eventLabel = request.getParameter("nhanSuKien");
            Integer seasonalOrder = parseIntSafe(request.getParameter("thuTuTheoMua"));

            if (categoryId == null) {
                throw new IllegalArgumentException("Vui lòng chọn danh mục cho combo.");
            }
            double price;
            try {
                price = priceStr != null ? Double.parseDouble(priceStr.trim()) : -1;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Giá bán combo không hợp lệ.");
            }

            String[] childIds = request.getParameterValues("childDrinkId");
            String[] childQtys = request.getParameterValues("childQty");
            Map<Integer, Integer> childQtyMap = new LinkedHashMap<>();
            if (childIds != null && childQtys != null) {
                for (int i = 0; i < childIds.length && i < childQtys.length; i++) {
                    Integer cid = parseIntSafe(childIds[i]);
                    Integer qty = parseIntSafe(childQtys[i]);
                    if (cid != null && qty != null && qty > 0) {
                        childQtyMap.merge(cid, qty, Integer::sum);
                    }
                }
            }

            Drink saved = comboService.saveCombo(
                    comboId, name, categoryId, price, image, desc, status,
                    seasonal, eventLabel, seasonalOrder != null ? seasonalOrder : 0, childQtyMap
            );
            session.setAttribute("categorySuccess",
                    (comboId == null ? "Đã tạo combo mới '" : "Đã cập nhật combo '") + saved.getTenSanPham() + "'!");
        } catch (IllegalArgumentException iae) {
            session.setAttribute("categoryError", iae.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi lưu combo tại màn hình Danh mục", ex);
            session.setAttribute("categoryError", "Không thể lưu combo. Vui lòng thử lại.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories#comboSection");
    }

    private void deleteCombo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Integer comboId = parseIntSafe(request.getParameter("comboId"));
        try {
            if (comboId == null) {
                throw new IllegalArgumentException("Mã combo không hợp lệ.");
            }
            drinkDao.delete(comboId);
            session.setAttribute("categorySuccess", "Đã xóa combo thành công!");
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Không thể xóa combo id=" + comboId, ex);
            session.setAttribute("categoryError", "Không thể xóa combo đã phát sinh hóa đơn (bạn có thể chuyển sang Ngừng bán).");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories#comboSection");
    }

    private void saveSeasonalConfig(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        try {
            String title = request.getParameter("tieuDeSuKien");
            String desc = request.getParameter("moTaSuKien");
            boolean enabled = "true".equalsIgnoreCase(request.getParameter("dangBat"))
                    || "on".equalsIgnoreCase(request.getParameter("dangBat"));
            seasonalConfigDao.saveActiveConfig(title, desc, enabled);
            session.setAttribute("categorySuccess", "Đã cập nhật cấu hình Menu Theo Mùa / Sự Kiện!");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật cấu hình mùa", ex);
            session.setAttribute("categoryError", "Không thể lưu cấu hình theo mùa.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories#seasonalSection");
    }

    private void toggleSeasonal(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        try {
            Integer drinkId = parseIntSafe(request.getParameter("drinkId"));
            boolean highlight = "true".equalsIgnoreCase(request.getParameter("noiBatTheoMua"))
                    || "on".equalsIgnoreCase(request.getParameter("noiBatTheoMua"));
            String eventLabel = request.getParameter("nhanSuKien");
            Integer orderIndex = parseIntSafe(request.getParameter("thuTuTheoMua"));

            if (drinkId == null) {
                throw new IllegalArgumentException("Mã sản phẩm không hợp lệ.");
            }
            Drink updated = comboService.updateSeasonalFlag(
                    drinkId,
                    highlight,
                    eventLabel,
                    orderIndex != null ? orderIndex : 0
            );
            session.setAttribute("categorySuccess",
                    highlight
                            ? "Đã đưa '" + updated.getTenSanPham() + "' lên mục Theo Mùa / Event!"
                            : "Đã gỡ '" + updated.getTenSanPham() + "' khỏi mục Theo Mùa / Event.");
        } catch (IllegalArgumentException iae) {
            session.setAttribute("categoryError", iae.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật món theo mùa", ex);
            session.setAttribute("categoryError", "Không thể cập nhật trạng thái theo mùa.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks?view=categories#seasonalSection");
    }

    private static final Set<String> ALLOWED_SEARCH_STATUSES = Set.of("DangBan", "NgungBan");

    // Hiển thị danh sách đồ uống (có tìm kiếm kết hợp + phân trang phía DB)
    private void listDrinks(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String rawKeyword = request.getParameter("keyword");
        String keyword = (rawKeyword != null && !rawKeyword.trim().isEmpty()) ? rawKeyword.trim() : null;
        Integer categoryId = parseIntSafe(request.getParameter("categoryId"));
        if (categoryId != null && categoryId <= 0) {
            categoryId = null;
        }
        String status = PageResult.normalizeWhitelistedValue(
                request.getParameter("status"), ALLOWED_SEARCH_STATUSES);
        int page = PageResult.normalizePage(request.getParameter("page"));
        int pageSize = PageResult.normalizePageSize(request.getParameter("size"));

        PageResult<Drink> pageResult = drinkDao.searchDrinks(keyword, categoryId, status, page, pageSize);

        request.setAttribute("drinks", pageResult.getItems());
        request.setAttribute("drinkPageResult", pageResult);
        request.setAttribute("searchKeyword", keyword != null ? keyword : "");
        request.setAttribute("searchCategoryId", categoryId);
        request.setAttribute("searchDrinkStatus", status != null ? status : "");
        request.setAttribute("hasDrinkFilter",
                keyword != null || categoryId != null || status != null);
        request.setAttribute("categories", categoryDao.findAll());
        request.getRequestDispatcher("/admin/drinks.jsp").forward(request, response);
    }

    // Đổ dữ liệu món cần sửa lên Form (hỗ trợ cả /admin/drinks.jsp và /admin/drink-form.jsp)
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
            return;
        }

        Drink existingDrink = drinkDao.findById(id);
        if (existingDrink == null) {
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
            return;
        }

        request.setAttribute("selectedDrink", existingDrink);
        request.setAttribute("isEdit", true);

        if ("form".equals(request.getParameter("view"))) {
            request.setAttribute("categories", categoryDao.findAll());
            request.getRequestDispatcher("/admin/drink-form.jsp").forward(request, response);
        } else {
            listDrinks(request, response);
        }
    }

    // Thêm mới món nước
    private void insertDrink(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Drink draft = new Drink();
        String error = bindAndValidateDrink(request, draft);
        if (error != null) {
            forwardFormError(request, response, error, draft, false);
            return;
        }

        try {
            drinkDao.create(draft);
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi thêm mới đồ uống", ex);
            forwardFormError(request, response, "Không thể thêm món uống. Vui lòng thử lại.", draft, false);
        }
    }

    // Cập nhật thông tin món nước
    private void updateDrink(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
            return;
        }

        Drink drink = drinkDao.findById(id);
        if (drink == null) {
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
            return;
        }

        String error = bindAndValidateDrink(request, drink);
        if (error != null) {
            forwardFormError(request, response, error, drink, true);
            return;
        }

        try {
            drinkDao.update(drink);
            response.sendRedirect(request.getContextPath() + "/admin/drinks");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật đồ uống id=" + id, ex);
            forwardFormError(request, response, "Không thể cập nhật món uống. Vui lòng thử lại.", drink, true);
        }
    }

    // Xóa món nước
    private void deleteDrink(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Integer id = parseIntSafe(request.getParameter("id"));
        if (id != null) {
            try {
                drinkDao.delete(id);
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Không thể xóa đồ uống id=" + id, ex);
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/drinks");
    }

    private String bindAndValidateDrink(HttpServletRequest request, Drink target) {
        String name = request.getParameter("tenSanPham");
        String priceStr = request.getParameter("giaCoBan");
        String image = request.getParameter("hinhAnh");
        String desc = request.getParameter("moTa");
        String status = request.getParameter("trangThai");
        String catStr = request.getParameter("maDanhMuc");

        String trimmedName = name != null ? name.trim() : "";
        String trimmedImage = image != null ? image.trim() : null;
        target.setTenSanPham(trimmedName);
        target.setHinhAnh(trimmedImage);
        target.setMoTa(desc != null ? desc.trim() : null);
        target.setTrangThai((status != null && !status.trim().isEmpty()) ? status.trim() : "DangBan");

        if (trimmedName.isEmpty()) {
            return "Tên món uống không được để trống!";
        }

        String imageError = utils.ImageValidationUtils.validateImageReference(trimmedImage);
        if (imageError != null) {
            return imageError;
        }

        double price;
        try {
            price = priceStr != null ? Double.parseDouble(priceStr.trim()) : -1;
        } catch (NumberFormatException e) {
            return "Giá bán không hợp lệ! Vui lòng nhập số >= 0.";
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            return "Giá bán phải là số lớn hơn hoặc bằng 0!";
        }
        target.setGiaCoBan(price);

        Integer categoryId = parseIntSafe(catStr);
        Category category = categoryId != null ? categoryDao.findById(categoryId) : null;
        if (category == null) {
            return "Vui lòng chọn danh mục hợp lệ!";
        }
        target.setCategory(category);

        if (request.getParameter("seasonalFieldsPresent") != null) {
            boolean highlight = "true".equalsIgnoreCase(request.getParameter("noiBatTheoMua"))
                    || "on".equalsIgnoreCase(request.getParameter("noiBatTheoMua"));
            String eventLabel = request.getParameter("nhanSuKien");
            Integer orderIndex = parseIntSafe(request.getParameter("thuTuTheoMua"));
            target.setNoiBatTheoMua(highlight);
            target.setNhanSuKien((eventLabel != null && !eventLabel.trim().isEmpty()) ? eventLabel.trim() : null);
            target.setThuTuTheoMua(orderIndex != null ? Math.max(0, orderIndex) : 0);
        }
        return null;
    }

    private void forwardFormError(HttpServletRequest request, HttpServletResponse response,
                                  String error, Drink drink, boolean isEdit)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", error);
        request.setAttribute("selectedDrink", drink);
        request.setAttribute("isEdit", isEdit);
        if ("form".equals(request.getParameter("view"))) {
            request.setAttribute("categories", categoryDao.findAll());
            request.getRequestDispatcher("/admin/drink-form.jsp").forward(request, response);
        } else {
            listDrinks(request, response);
        }
    }

    // Thống kê Nước Bán Chạy Nhất theo khoảng ngày (startDate - endDate) và phạm vi đơn hàng
    private void showBestSellers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        YearMonth nowYm = YearMonth.from(today);

        List<String> availableMonths = new ArrayList<>(12);
        for (int i = 0; i < 12; i++) {
            availableMonths.add(nowYm.minusMonths(i).toString());
        }

        LocalDate localStart = parseLocalDateSafe(request.getParameter("startDate"));
        LocalDate localEnd = parseLocalDateSafe(request.getParameter("endDate"));

        String periodParam = request.getParameter("period");
        String selectedPeriod = "all";
        if (localStart == null && localEnd == null
                && periodParam != null && periodParam.trim().matches("\\d{4}-\\d{2}")) {
            try {
                YearMonth ym = YearMonth.parse(periodParam.trim());
                selectedPeriod = ym.toString();
                localStart = ym.atDay(1);
                localEnd = ym.atEndOfMonth();
            } catch (DateTimeParseException ignored) {
                // Giữ mặc định toàn thời gian nếu tham số period không hợp lệ
            }
        }

        if (localStart != null && localEnd != null && localStart.isAfter(localEnd)) {
            LocalDate tmp = localStart;
            localStart = localEnd;
            localEnd = tmp;
        }

        Date queryStart = localStart != null ? Date.from(localStart.atStartOfDay(zone).toInstant()) : null;
        Date queryEnd = localEnd != null ? Date.from(localEnd.plusDays(1).atStartOfDay(zone).toInstant()) : null;

        String scopeParam = request.getParameter("scope");
        String selectedScope = "paid".equals(scopeParam) ? "paid" : "non_cancelled";

        StringBuilder whereClause = new StringBuilder();
        whereClause.append("paid".equals(selectedScope)
                ? "od.order.trangThai = 'DaThanhToan'"
                : "od.order.trangThai <> 'DaHuy'");
        if (queryStart != null) {
            whereClause.append(" AND od.order.ngayTao >= :startDate");
        }
        if (queryEnd != null) {
            whereClause.append(" AND od.order.ngayTao < :endDate");
        }

        List<Map<String, Object>> bestSellers = new ArrayList<>();
        long totalCupsSold = 0L;
        long totalOrderSelections = 0L;
        long totalDrinkOrderCounts = 0L;
        double totalDrinkRevenue = 0.0;
        String topDrinkName = "Chưa có dữ liệu";
        long topDrinkQty = 0L;

        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpqlStats = "SELECT d.maSanPham, d.tenSanPham, COALESCE(c.tenDanhMuc, 'Chưa phân loại'), " +
                    "d.hinhAnh, COALESCE(SUM(od.soLuong), 0), COUNT(DISTINCT od.order.maHoaDon), " +
                    "COALESCE(SUM(od.soLuong * od.donGia), 0.0) " +
                    "FROM OrderDetail od JOIN od.drink d LEFT JOIN d.category c " +
                    "WHERE " + whereClause + " " +
                    "GROUP BY d.maSanPham, d.tenSanPham, c.tenDanhMuc, d.hinhAnh " +
                    "ORDER BY SUM(od.soLuong) DESC, COUNT(DISTINCT od.order.maHoaDon) DESC";

            TypedQuery<Object[]> statsQuery = em.createQuery(jpqlStats, Object[].class);
            String jpqlTotalOrders = "SELECT COUNT(DISTINCT od.order.maHoaDon) FROM OrderDetail od WHERE " + whereClause;
            TypedQuery<Long> totalOrdersQuery = em.createQuery(jpqlTotalOrders, Long.class);

            if (queryStart != null) {
                statsQuery.setParameter("startDate", queryStart);
                totalOrdersQuery.setParameter("startDate", queryStart);
            }
            if (queryEnd != null) {
                statsQuery.setParameter("endDate", queryEnd);
                totalOrdersQuery.setParameter("endDate", queryEnd);
            }

            List<Object[]> rows = statsQuery.getResultList();
            Long totalOrdersRaw = totalOrdersQuery.getSingleResult();
            totalOrderSelections = totalOrdersRaw != null ? totalOrdersRaw : 0L;

            for (Object[] row : rows) {
                long soldQty = row[4] != null ? ((Number) row[4]).longValue() : 0L;
                long orderCount = row[5] != null ? ((Number) row[5]).longValue() : 0L;
                double revenue = row[6] != null ? ((Number) row[6]).doubleValue() : 0.0;
                totalCupsSold += soldQty;
                totalDrinkOrderCounts += orderCount;
                totalDrinkRevenue += revenue;
            }

            for (int i = 0; i < rows.size(); i++) {
                Object[] row = rows.get(i);
                int id = row[0] != null ? ((Number) row[0]).intValue() : 0;
                String name = row[1] != null ? String.valueOf(row[1]) : "";
                String category = row[2] != null ? String.valueOf(row[2]) : "Chưa phân loại";
                String image = row[3] != null ? String.valueOf(row[3]) : "";
                long soldQty = row[4] != null ? ((Number) row[4]).longValue() : 0L;
                long orderCount = row[5] != null ? ((Number) row[5]).longValue() : 0L;
                double revenue = row[6] != null ? ((Number) row[6]).doubleValue() : 0.0;
                double sharePercent = totalOrderSelections > 0
                        ? Math.round((orderCount * 1000.0) / totalOrderSelections) / 10.0
                        : 0.0;

                if (i == 0) {
                    topDrinkName = name;
                    topDrinkQty = soldQty;
                }

                Map<String, Object> item = new HashMap<>();
                item.put("rank", i + 1);
                item.put("id", id);
                item.put("name", name);
                item.put("category", category);
                item.put("image", image);
                item.put("soldQty", soldQty);
                item.put("orderCount", orderCount);
                item.put("sharePercent", sharePercent);
                item.put("revenue", revenue);
                bestSellers.add(item);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi thống kê đồ uống bán chạy nhất", ex);
            request.setAttribute("errorMessage", "Không thể tải dữ liệu thống kê nước bán chạy. Vui lòng thử lại.");
        } finally {
            em.close();
        }

        // JSON cho biểu đồ cột (Top 8) và biểu đồ tròn Doughnut (Top 5 + Khác)
        StringBuilder labelsJson = new StringBuilder("[");
        StringBuilder qtyJson = new StringBuilder("[");
        StringBuilder orderCountJson = new StringBuilder("[");
        int barLimit = Math.min(8, bestSellers.size());
        for (int i = 0; i < barLimit; i++) {
            Map<String, Object> item = bestSellers.get(i);
            if (i > 0) {
                labelsJson.append(',');
                qtyJson.append(',');
                orderCountJson.append(',');
            }
            labelsJson.append('"').append(escapeJson((String) item.get("name"))).append('"');
            qtyJson.append(item.get("soldQty"));
            orderCountJson.append(item.get("orderCount"));
        }
        labelsJson.append(']');
        qtyJson.append(']');
        orderCountJson.append(']');

        StringBuilder shareJson = new StringBuilder("[");
        int shareLimit = Math.min(5, bestSellers.size());
        long top5OrdersSum = 0L;
        for (int i = 0; i < shareLimit; i++) {
            Map<String, Object> item = bestSellers.get(i);
            long orders = ((Number) item.get("orderCount")).longValue();
            top5OrdersSum += orders;
            double pct = totalDrinkOrderCounts > 0
                    ? Math.round((orders * 1000.0) / totalDrinkOrderCounts) / 10.0
                    : 0.0;
            if (i > 0) shareJson.append(',');
            shareJson.append("{\"label\":\"").append(escapeJson((String) item.get("name")))
                     .append("\",\"orders\":").append(orders)
                     .append(",\"pct\":").append(pct).append('}');
        }
        if (bestSellers.size() > 5) {
            long otherOrders = Math.max(0L, totalDrinkOrderCounts - top5OrdersSum);
            double otherPct = totalDrinkOrderCounts > 0
                    ? Math.round((otherOrders * 1000.0) / totalDrinkOrderCounts) / 10.0
                    : 0.0;
            shareJson.append(",{\"label\":\"Khác\",\"orders\":").append(otherOrders)
                     .append(",\"pct\":").append(otherPct).append('}');
        }
        shareJson.append(']');

        request.setAttribute("bestSellers", bestSellers);
        request.setAttribute("totalCupsSold", totalCupsSold);
        request.setAttribute("totalOrderSelections", totalOrderSelections);
        request.setAttribute("totalDrinkRevenue", totalDrinkRevenue);
        request.setAttribute("topDrinkName", topDrinkName);
        request.setAttribute("topDrinkQty", topDrinkQty);
        request.setAttribute("selectedPeriod", selectedPeriod);
        request.setAttribute("selectedScope", selectedScope);
        request.setAttribute("availableMonths", availableMonths);
        request.setAttribute("startDateStr", localStart != null ? localStart.toString() : "");
        request.setAttribute("endDateStr", localEnd != null ? localEnd.toString() : "");
        request.setAttribute("currentMonthStart", today.withDayOfMonth(1).toString());
        request.setAttribute("currentMonthEnd", today.toString());
        request.setAttribute("chartLabelsJson", labelsJson.toString());
        request.setAttribute("chartQtyJson", qtyJson.toString());
        request.setAttribute("chartOrderCountJson", orderCountJson.toString());
        request.setAttribute("chartShareJson", shareJson.toString());

        request.getRequestDispatcher("/admin/drink-bestsellers.jsp").forward(request, response);
    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '/': sb.append("\\/"); break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < ' ') {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    private static LocalDate parseLocalDateSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Integer parseIntSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
