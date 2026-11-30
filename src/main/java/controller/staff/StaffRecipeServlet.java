package controller.staff;

import dao.DrinkDao;
import dao.ProductRecipeDao;
import entity.Drink;
import entity.ProductRecipe;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet hiển thị Giao diện Công thức pha chế chuẩn (định lượng 1 ly) dành cho Nhân viên quầy.
 */
@WebServlet("/staff/recipes")
public class StaffRecipeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(StaffRecipeServlet.class.getName());

    private DrinkDao drinkDao;
    private ProductRecipeDao recipeDao;

    @Override
    public void init() throws ServletException {
        drinkDao = new DrinkDao();
        recipeDao = new ProductRecipeDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Drink> drinks = drinkDao.findNonComboDrinks();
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

            request.setAttribute("drinks", drinks);
            request.setAttribute("recipesByDrink", recipesByDrink);
            request.setAttribute("currentTab", "recipes");
            request.getRequestDispatcher("/staff/recipes.jsp").forward(request, response);
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi tải giao diện công thức nước cho nhân viên", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể tải công thức pha chế.");
        }
    }
}
