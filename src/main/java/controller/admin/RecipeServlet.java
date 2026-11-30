package controller.admin;

import dao.DrinkDao;
import dao.MaterialDao;
import dao.ProductRecipeDao;
import entity.Drink;
import entity.Material;
import entity.ProductRecipe;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet quản lý Giao diện Công thức nước (Định lượng 1 ly) & Bảng Nguyên liệu chuẩn cho Admin.
 */
@WebServlet("/admin/recipes")
public class RecipeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(RecipeServlet.class.getName());

    private DrinkDao drinkDao;
    private MaterialDao materialDao;
    private ProductRecipeDao recipeDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        materialDao = new MaterialDao();
        recipeDao = new ProductRecipeDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Drink> drinks = drinkDao.findNonComboDrinks();
            List<Material> materials = materialDao.findAll();
            List<ProductRecipe> allRecipes = recipeDao.findAll();

            Map<Integer, List<ProductRecipe>> recipesByDrink = new LinkedHashMap<>();
            for (Drink d : drinks) {
                recipesByDrink.put(d.getMaSanPham(), new ArrayList<>());
            }
            for (ProductRecipe r : allRecipes) {
                if (r.getDrink() != null) {
                    recipesByDrink.computeIfAbsent(r.getDrink().getMaSanPham(), k -> new ArrayList<>()).add(r);
                }
            }

            Integer selectedDrinkId = parseIntSafe(request.getParameter("drinkId"));
            if (selectedDrinkId == null && !drinks.isEmpty()) {
                selectedDrinkId = drinks.get(0).getMaSanPham();
            }

            Integer editMatId = parseIntSafe(request.getParameter("editMatId"));
            if (editMatId != null) {
                request.setAttribute("editingMaterial", materialDao.findById(editMatId));
            }

            request.setAttribute("drinks", drinks);
            request.setAttribute("materials", materials);
            request.setAttribute("recipesByDrink", recipesByDrink);
            request.setAttribute("selectedDrinkId", selectedDrinkId);
            request.setAttribute("totalRecipesCount", allRecipes.size());

            request.getRequestDispatcher("/admin/recipes.jsp").forward(request, response);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi tải trang Quản lý Công thức nước", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể tải dữ liệu công thức nước.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        String action = trimOrDefault(request.getParameter("action"), "");
        String drinkIdParam = trimOrDefault(request.getParameter("drinkId"), "");

        try {
            switch (action) {
                case "save-recipe":
                    handleSaveRecipe(request, session);
                    break;
                case "delete-recipe":
                    handleDeleteRecipe(request, session);
                    break;
                case "save-material":
                    handleSaveMaterial(request, session);
                    break;
                case "refill-material":
                    handleRefillMaterial(request, session);
                    break;
                case "delete-material":
                    handleDeleteMaterial(request, session);
                    break;
                default:
                    session.setAttribute("recipeError", "Thao tác không hợp lệ.");
                    break;
            }
        } catch (IllegalArgumentException iae) {
            session.setAttribute("recipeError", iae.getMessage());
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý POST /admin/recipes action=" + action, ex);
            session.setAttribute("recipeError", "Không thể lưu thay đổi. Vui lòng kiểm tra lại dữ liệu.");
        }

        String redirect = request.getContextPath() + "/admin/recipes";
        if (drinkIdParam.matches("\\d+")) {
            redirect += "?drinkId=" + drinkIdParam;
        }
        response.sendRedirect(redirect);
    }

    private void handleSaveRecipe(HttpServletRequest request, HttpSession session) {
        Integer drinkId = parseIntSafe(request.getParameter("drinkId"));
        Integer materialId = parseIntSafe(request.getParameter("materialId"));
        Double dinhLuong = parseDoubleSafe(request.getParameter("dinhLuong"));
        String ghiChu = trimOrNull(request.getParameter("ghiChu"));

        if (drinkId == null || materialId == null) {
            throw new IllegalArgumentException("Vui lòng chọn món nước và nguyên liệu.");
        }
        if (dinhLuong == null || dinhLuong <= 0) {
            throw new IllegalArgumentException("Định lượng cho 1 ly phải lớn hơn 0.");
        }
        recipeDao.saveOrUpdate(drinkId, materialId, dinhLuong, ghiChu);
        session.setAttribute("recipeSuccess", "Đã lưu định lượng công thức món thành công!");
    }

    private void handleDeleteRecipe(HttpServletRequest request, HttpSession session) {
        Integer recipeId = parseIntSafe(request.getParameter("recipeId"));
        if (recipeId == null) {
            throw new IllegalArgumentException("Mã định lượng cần xóa không hợp lệ.");
        }
        recipeDao.delete(recipeId);
        session.setAttribute("recipeSuccess", "Đã xóa nguyên liệu khỏi công thức món!");
    }

    private void handleSaveMaterial(HttpServletRequest request, HttpSession session) {
        Integer matId = parseIntSafe(request.getParameter("materialId"));
        String name = trimOrNull(request.getParameter("tenNguyenLieu"));
        String unit = trimOrNull(request.getParameter("donViTinh"));
        Double currentStock = parseDoubleSafe(request.getParameter("tonKhoHienTai"));
        Double refillStock = parseDoubleSafe(request.getParameter("tonKhoRefill"));
        Double warningLevel = parseDoubleSafe(request.getParameter("mucCanhBao"));

        if (name == null || name.isEmpty() || name.length() > 120) {
            throw new IllegalArgumentException("Tên nguyên liệu phải từ 1 đến 120 ký tự.");
        }
        if (unit == null || unit.isEmpty() || unit.length() > 30) {
            throw new IllegalArgumentException("Đơn vị tính không hợp lệ (tối đa 30 ký tự).");
        }
        if (refillStock == null || refillStock < 0 || warningLevel == null || warningLevel < 0) {
            throw new IllegalArgumentException("Tồn kho khi refill và mức cảnh báo không được âm.");
        }
        double safeCurrent = currentStock != null ? currentStock : refillStock;
        if (safeCurrent < 0) {
            throw new IllegalArgumentException("Tồn kho hiện tại không được âm.");
        }

        Material dup = materialDao.findByNameIgnoreCase(name);
        if (dup != null && (matId == null || dup.getMaNguyenLieu() != matId)) {
            throw new IllegalArgumentException("Nguyên liệu '" + name + "' đã tồn tại.");
        }

        String status = resolveStockStatus(safeCurrent, warningLevel);
        if (matId == null) {
            materialDao.create(new Material(name, unit, safeCurrent, refillStock, warningLevel, status));
            session.setAttribute("recipeSuccess", "Đã thêm nguyên liệu '" + name + "'!");
        } else {
            Material existing = materialDao.findById(matId);
            if (existing == null) {
                throw new IllegalArgumentException("Không tìm thấy nguyên liệu cần sửa.");
            }
            existing.setTenNguyenLieu(name);
            existing.setDonViTinh(unit);
            existing.setTonKhoHienTai(safeCurrent);
            existing.setTonKhoRefill(refillStock);
            existing.setMucCanhBao(warningLevel);
            existing.setTrangThai(status);
            existing.setNgayCapNhat(new Date());
            materialDao.update(existing);
            session.setAttribute("recipeSuccess", "Đã cập nhật nguyên liệu '" + name + "'!");
        }
    }

    private void handleRefillMaterial(HttpServletRequest request, HttpSession session) {
        Integer matId = parseIntSafe(request.getParameter("materialId"));
        if (matId == null) {
            throw new IllegalArgumentException("Mã nguyên liệu không hợp lệ.");
        }
        Material mat = materialDao.findById(matId);
        if (mat == null) {
            throw new IllegalArgumentException("Không tìm thấy nguyên liệu để refill.");
        }
        mat.setTonKhoHienTai(mat.getTonKhoRefill());
        mat.setTrangThai(resolveStockStatus(mat.getTonKhoRefill(), mat.getMucCanhBao()));
        mat.setNgayCapNhat(new Date());
        materialDao.update(mat);
        session.setAttribute("recipeSuccess", "Đã refill '" + mat.getTenNguyenLieu() + "' về mức chuẩn!");
    }

    private void handleDeleteMaterial(HttpServletRequest request, HttpSession session) {
        Integer matId = parseIntSafe(request.getParameter("materialId"));
        if (matId == null) {
            throw new IllegalArgumentException("Mã nguyên liệu không hợp lệ.");
        }
        materialDao.delete(matId);
        session.setAttribute("recipeSuccess", "Đã xóa nguyên liệu thành công!");
    }

    private static String resolveStockStatus(double stock, double warn) {
        if (stock <= 0.0001) return "HetHang";
        if (warn > 0.0 && stock <= warn) return "SapHet";
        return "ConHang";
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

    private static String trimOrNull(String raw) {
        return raw != null ? raw.trim() : null;
    }

    private static String trimOrDefault(String raw, String fallback) {
        return (raw == null || raw.trim().isEmpty()) ? fallback : raw.trim();
    }
}
