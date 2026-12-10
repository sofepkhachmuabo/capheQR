package service;

import entity.Category;
import entity.ComboItem;
import entity.Drink;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import utils.JpaUtils;
import utils.MenuCache;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dịch vụ quản lý tạo/sửa Combo đồ uống và cấu hình đưa món/combo lên mục Theo Mùa / Sự Kiện.
 */
public class ComboService {

    private static final Logger LOGGER = Logger.getLogger(ComboService.class.getName());

    /**
     * Lưu (tạo mới hoặc cập nhật) một Combo đồ uống kèm danh sách các món thành phần trong 1 Transaction.
     */
    public Drink saveCombo(Integer comboId, String name, int categoryId, double comboPrice,
                          String image, String description, String status,
                          boolean seasonalHighlight, String eventLabel, int seasonalOrder,
                          Map<Integer, Integer> childQuantities) {
        String trimmedName = name != null ? name.trim() : "";
        if (trimmedName.isEmpty() || trimmedName.length() > 100) {
            throw new IllegalArgumentException("Tên combo phải từ 1 đến 100 ký tự.");
        }
        if (Double.isNaN(comboPrice) || Double.isInfinite(comboPrice) || comboPrice < 0) {
            throw new IllegalArgumentException("Giá bán combo phải lớn hơn hoặc bằng 0.");
        }
        String imageError = utils.ImageValidationUtils.validateImageReference(image);
        if (imageError != null) {
            throw new IllegalArgumentException(imageError);
        }
        if (childQuantities == null || childQuantities.isEmpty()) {
            throw new IllegalArgumentException("Combo phải có ít nhất 1 món nước thành phần.");
        }

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Category category = em.find(Category.class, categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Vui lòng chọn danh mục hợp lệ cho combo.");
            }

            Drink combo;
            if (comboId == null) {
                combo = new Drink();
                combo.setComboItems(new ArrayList<>());
            } else {
                List<Drink> found = em.createQuery(
                                "SELECT DISTINCT d FROM Drink d LEFT JOIN FETCH d.comboItems WHERE d.maSanPham = :id",
                                Drink.class)
                        .setParameter("id", comboId)
                        .getResultList();
                if (found.isEmpty()) {
                    throw new IllegalArgumentException("Không tìm thấy combo cần cập nhật.");
                }
                combo = found.get(0);
                if (combo.getComboItems() == null) {
                    combo.setComboItems(new ArrayList<>());
                }
            }

            double originalTotal = 0.0;
            List<ComboItem> newItems = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : childQuantities.entrySet()) {
                Integer childId = entry.getKey();
                Integer qty = entry.getValue();
                if (childId == null || qty == null || qty <= 0) {
                    continue;
                }
                if (comboId != null && childId.intValue() == comboId.intValue()) {
                    throw new IllegalArgumentException("Combo không thể tự chứa chính nó.");
                }
                Drink child = em.find(Drink.class, childId);
                if (child == null) {
                    throw new IllegalArgumentException("Món thành phần #" + childId + " không tồn tại.");
                }
                if (child.isLaCombo()) {
                    throw new IllegalArgumentException("Không thể lồng combo '" + child.getTenSanPham() + "' vào bên trong combo khác.");
                }
                originalTotal += child.getGiaCoBan() * qty;
                newItems.add(new ComboItem(combo, child, qty));
            }

            if (newItems.isEmpty()) {
                throw new IllegalArgumentException("Combo phải có ít nhất 1 món nước với số lượng > 0.");
            }

            combo.setTenSanPham(trimmedName);
            combo.setCategory(category);
            combo.setGiaCoBan(comboPrice);
            combo.setGiaGocCombo(originalTotal);
            combo.setLaCombo(true);
            combo.setTrangThai((status != null && !status.trim().isEmpty()) ? status.trim() : "DangBan");
            combo.setHinhAnh((image != null && !image.trim().isEmpty()) ? image.trim() : "combo-uong-chill.jpg");
            combo.setMoTa(description != null ? description.trim() : "");
            combo.setNoiBatTheoMua(seasonalHighlight);
            combo.setNhanSuKien((eventLabel != null && !eventLabel.trim().isEmpty()) ? trimMax(eventLabel.trim(), 60) : null);
            combo.setThuTuTheoMua(Math.max(0, seasonalOrder));

            if (comboId == null) {
                combo.getComboItems().addAll(newItems);
                em.persist(combo);
            } else {
                combo.getComboItems().clear();
                em.flush();
                combo.getComboItems().addAll(newItems);
                combo = em.merge(combo);
            }

            tx.commit();
            MenuCache.invalidateDrinks();
            return combo;
        } catch (IllegalArgumentException iae) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw iae;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi lưu combo đồ uống.", e);
            throw new RuntimeException("Không thể lưu combo đồ uống.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Bật/tắt đưa món nước hoặc combo lên khu vực Nổi bật Theo Mùa / Sự Kiện trên Menu.
     */
    public Drink updateSeasonalFlag(int drinkId, boolean highlight, String eventLabel, int seasonalOrder) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Drink drink = em.find(Drink.class, drinkId);
            if (drink == null) {
                throw new IllegalArgumentException("Không tìm thấy sản phẩm #" + drinkId);
            }
            drink.setNoiBatTheoMua(highlight);
            drink.setNhanSuKien((eventLabel != null && !eventLabel.trim().isEmpty()) ? trimMax(eventLabel.trim(), 60) : null);
            drink.setThuTuTheoMua(Math.max(0, seasonalOrder));
            Drink updated = em.merge(drink);
            tx.commit();
            MenuCache.invalidateDrinks();
            return updated;
        } catch (IllegalArgumentException iae) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw iae;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi cập nhật trạng thái theo mùa cho sản phẩm id=" + drinkId, e);
            throw new RuntimeException("Lỗi cập nhật cấu hình theo mùa.", e);
        } finally {
            em.close();
        }
    }

    private static String trimMax(String val, int maxLen) {
        return val.length() > maxLen ? val.substring(0, maxLen) : val;
    }
}
