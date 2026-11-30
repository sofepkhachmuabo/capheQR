package controller.staff;

import dao.CategoryDao;
import dao.DrinkDao;
import entity.Category;
import entity.Drink;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.ComboService;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet cho phép Nhân viên (và Admin) tạo & quản lý Combo đồ uống trực tiếp ở khu vực Staff.
 */
@WebServlet("/staff/combos")
public class StaffComboServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(StaffComboServlet.class.getName());

    private DrinkDao drinkDao;
    private CategoryDao categoryDao;
    private ComboService comboService;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        categoryDao = new CategoryDao();
        comboService = new ComboService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Category> categories = categoryDao.findAll();
            List<Drink> combos = drinkDao.findCombos();
            List<Drink> singleDrinks = drinkDao.findNonComboDrinks();

            Integer editComboId = parseIntSafe(request.getParameter("editId"));
            if (editComboId != null) {
                Drink editingCombo = drinkDao.findByIdWithCombo(editComboId);
                if (editingCombo != null && editingCombo.isLaCombo()) {
                    request.setAttribute("editingCombo", editingCombo);
                    Map<Integer, Integer> editQtyMap = new LinkedHashMap<>();
                    if (editingCombo.getComboItems() != null) {
                        editingCombo.getComboItems().forEach(ci -> {
                            if (ci.getChildDrink() != null) {
                                editQtyMap.put(ci.getChildDrink().getMaSanPham(), ci.getSoLuong());
                            }
                        });
                    }
                    request.setAttribute("editingComboQtyMap", editQtyMap);
                }
            }

            request.setAttribute("categories", categories);
            request.setAttribute("combos", combos);
            request.setAttribute("singleDrinks", singleDrinks);
            request.setAttribute("currentTab", "combos");
            request.getRequestDispatcher("/staff/combos.jsp").forward(request, response);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi tải trang Quản lý Combo cho nhân viên", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể tải danh sách combo.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        String action = request.getParameter("action");

        try {
            if ("save-combo".equals(action)) {
                Integer comboId = parseIntSafe(request.getParameter("comboId"));
                String name = request.getParameter("tenSanPham");
                Integer categoryId = parseIntSafe(request.getParameter("maDanhMuc"));
                Double comboPrice = parseDoubleSafe(request.getParameter("giaCoBan"));
                String image = request.getParameter("hinhAnh");
                String description = request.getParameter("moTa");
                String status = request.getParameter("trangThai");
                boolean seasonalHighlight = "true".equalsIgnoreCase(request.getParameter("noiBatTheoMua"))
                        || "on".equalsIgnoreCase(request.getParameter("noiBatTheoMua"));
                String eventLabel = request.getParameter("nhanSuKien");
                Integer seasonalOrder = parseIntSafe(request.getParameter("thuTuTheoMua"));

                if (categoryId == null) {
                    throw new IllegalArgumentException("Vui lòng chọn danh mục cho combo.");
                }
                if (comboPrice == null) {
                    throw new IllegalArgumentException("Vui lòng nhập giá bán combo hợp lệ.");
                }

                Map<Integer, Integer> childQuantities = extractChildQuantities(request);
                Drink saved = comboService.saveCombo(
                        comboId,
                        name,
                        categoryId,
                        comboPrice,
                        image,
                        description,
                        status,
                        seasonalHighlight,
                        eventLabel,
                        seasonalOrder != null ? seasonalOrder : 0,
                        childQuantities
                );
                session.setAttribute("staffComboSuccess",
                        (comboId == null ? "Đã tạo combo mới '" : "Đã cập nhật combo '") + saved.getTenSanPham() + "'!");
            } else if ("toggle-status".equals(action)) {
                Integer comboId = parseIntSafe(request.getParameter("comboId"));
                if (comboId == null) {
                    throw new IllegalArgumentException("Mã combo không hợp lệ.");
                }
                Drink combo = drinkDao.findById(comboId);
                if (combo == null || !combo.isLaCombo()) {
                    throw new IllegalArgumentException("Không tìm thấy combo.");
                }
                String nextStatus = "DangBan".equals(combo.getTrangThai()) ? "NgungBan" : "DangBan";
                combo.setTrangThai(nextStatus);
                drinkDao.update(combo);
                session.setAttribute("staffComboSuccess", "Đã chuyển trạng thái combo '" + combo.getTenSanPham() + "' sang " + ("DangBan".equals(nextStatus) ? "Đang bán" : "Ngừng bán") + "!");
            } else if ("delete-combo".equals(action)) {
                Integer comboId = parseIntSafe(request.getParameter("comboId"));
                if (comboId == null) {
                    throw new IllegalArgumentException("Mã combo cần xóa không hợp lệ.");
                }
                drinkDao.delete(comboId);
                session.setAttribute("staffComboSuccess", "Đã xóa combo thành công!");
            }
        } catch (IllegalArgumentException iae) {
            session.setAttribute("staffComboError", iae.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý POST /staff/combos", ex);
            session.setAttribute("staffComboError", "Không thể xử lý combo (có thể combo đã phát sinh hóa đơn).");
        }

        response.sendRedirect(request.getContextPath() + "/staff/combos");
    }

    private Map<Integer, Integer> extractChildQuantities(HttpServletRequest request) {
        String[] childIds = request.getParameterValues("childDrinkId");
        String[] childQtys = request.getParameterValues("childQty");
        Map<Integer, Integer> map = new LinkedHashMap<>();
        if (childIds != null && childQtys != null) {
            for (int i = 0; i < childIds.length && i < childQtys.length; i++) {
                Integer cid = parseIntSafe(childIds[i]);
                Integer qty = parseIntSafe(childQtys[i]);
                if (cid != null && qty != null && qty > 0) {
                    map.merge(cid, qty, Integer::sum);
                }
            }
        }
        return map;
    }

    private static Integer parseIntSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double parseDoubleSafe(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            double val = Double.parseDouble(raw.trim());
            return (Double.isNaN(val) || Double.isInfinite(val)) ? null : val;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
