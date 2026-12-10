package dao;

import entity.Category;
import entity.ComboItem;
import entity.Drink;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;
import utils.MenuCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO thực hiện các thao tác CRUD trên bảng SanPham (Đồ uống & Combo).
 */
public class DrinkDao {

    private static final Logger LOGGER = Logger.getLogger(DrinkDao.class.getName());

    private void fetchComboItems(EntityManager em, List<Drink> drinks) {
        if (drinks != null && !drinks.isEmpty()) {
            em.createQuery("SELECT DISTINCT d FROM Drink d " +
                           "LEFT JOIN FETCH d.comboItems ci " +
                           "LEFT JOIN FETCH ci.childDrink " +
                           "WHERE d IN :drinks", Drink.class)
              .setParameter("drinks", drinks)
              .getResultList();
        }
    }

    public List<Drink> findAll() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category ORDER BY d.laCombo ASC, d.maSanPham ASC";
            List<Drink> list = em.createQuery(jpql, Drink.class).getResultList();
            fetchComboItems(em, list);
            return list;
        } finally {
            em.close();
        }
    }

    public List<Drink> findActive() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category " +
                          "WHERE d.trangThai = 'DangBan' " +
                          "ORDER BY d.laCombo ASC, d.maSanPham ASC";
            List<Drink> list = em.createQuery(jpql, Drink.class).getResultList();
            fetchComboItems(em, list);
            return list;
        } finally {
            em.close();
        }
    }

    /**
     * Truy vấn nhẹ danh sách món đang bán cho Menu khách hàng mà không kéo chuỗi ảnh Base64.
     * Nếu HinhAnh là Base64 ('data:image/%') thì chuyển thành URL /drink-image?id=...&v=...
     */
    public List<Drink> findActiveForMenu(String contextPath) {
        String normalizedCtx = MenuCache.normalizeContextPath(contextPath);
        long imageVersion = MenuCache.getImageVersion();
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d.maSanPham, d.tenSanPham, d.giaCoBan, d.moTa, d.trangThai, " +
                          "d.laCombo, d.giaGocCombo, d.noiBatTheoMua, d.nhanSuKien, d.thuTuTheoMua, " +
                          "c.maDanhMuc, c.tenDanhMuc, " +
                          "CASE WHEN d.hinhAnh LIKE 'data:image/%' THEN '__BASE64__' ELSE d.hinhAnh END, " +
                          "COALESCE(LENGTH(d.hinhAnh), 0) " +
                          "FROM Drink d LEFT JOIN d.category c " +
                          "WHERE d.trangThai = 'DangBan' " +
                          "ORDER BY d.laCombo ASC, d.maSanPham ASC";
            List<Object[]> rows = em.createQuery(jpql, Object[].class).getResultList();
            if (rows.isEmpty()) {
                return Collections.emptyList();
            }

            List<Drink> drinks = new ArrayList<>(rows.size());
            List<Integer> comboIds = new ArrayList<>();
            Map<Integer, Drink> comboById = new HashMap<>();

            for (Object[] row : rows) {
                int id = ((Number) row[0]).intValue();
                Drink d = new Drink();
                d.setMaSanPham(id);
                d.setTenSanPham((String) row[1]);
                d.setGiaCoBan(((Number) row[2]).doubleValue());
                d.setMoTa((String) row[3]);
                d.setTrangThai((String) row[4]);
                boolean laCombo = Boolean.TRUE.equals(row[5]);
                d.setLaCombo(laCombo);
                d.setGiaGocCombo(row[6] != null ? ((Number) row[6]).doubleValue() : null);
                d.setNoiBatTheoMua(Boolean.TRUE.equals(row[7]));
                d.setNhanSuKien((String) row[8]);
                d.setThuTuTheoMua(row[9] != null ? ((Number) row[9]).intValue() : 0);

                if (row[10] != null) {
                    Category cat = new Category();
                    cat.setMaDanhMuc(((Number) row[10]).intValue());
                    cat.setTenDanhMuc((String) row[11]);
                    d.setCategory(cat);
                }

                String imgVal = (String) row[12];
                long imgLen = row[13] != null ? ((Number) row[13]).longValue() : 0L;
                if ("__BASE64__".equals(imgVal)) {
                    d.setHinhAnh(normalizedCtx + "/drink-image?id=" + id + "&v=" + imageVersion + "-" + imgLen);
                } else {
                    d.setHinhAnh(imgVal);
                }

                if (laCombo) {
                    d.setComboItems(new ArrayList<>());
                    comboIds.add(id);
                    comboById.put(id, d);
                }
                drinks.add(d);
            }

            if (!comboIds.isEmpty()) {
                List<Object[]> comboRows = em.createQuery(
                                "SELECT ci.comboDrink.maSanPham, ci.soLuong, cd.maSanPham, cd.tenSanPham " +
                                "FROM ComboItem ci " +
                                "JOIN ci.childDrink cd " +
                                "WHERE ci.comboDrink.maSanPham IN :comboIds " +
                                "ORDER BY ci.maComboChiTiet ASC",
                                Object[].class)
                        .setParameter("comboIds", comboIds)
                        .getResultList();
                for (Object[] cRow : comboRows) {
                    int parentId = ((Number) cRow[0]).intValue();
                    Drink parentCombo = comboById.get(parentId);
                    if (parentCombo != null) {
                        int qty = ((Number) cRow[1]).intValue();
                        Drink child = new Drink();
                        child.setMaSanPham(((Number) cRow[2]).intValue());
                        child.setTenSanPham((String) cRow[3]);
                        parentCombo.getComboItems().add(new ComboItem(parentCombo, child, qty));
                    }
                }
            }

            return drinks;
        } finally {
            em.close();
        }
    }

    /**
     * Chỉ trả về danh sách ID Top món bán chạy nhất (1 query GROUP BY) để ánh xạ từ cache Menu trong RAM.
     */
    public List<Integer> findBestSellerIdsActive(int limit) {
        int safeLimit = (limit <= 0 || limit > 20) ? 4 : limit;
        EntityManager em = JpaUtils.getEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                            "SELECT d.maSanPham, SUM(od.soLuong) " +
                            "FROM OrderDetail od " +
                            "JOIN od.order o " +
                            "JOIN od.drink d " +
                            "WHERE d.trangThai = 'DangBan' " +
                            "AND (o.trangThai IS NULL OR o.trangThai <> 'DaHuy') " +
                            "GROUP BY d.maSanPham " +
                            "ORDER BY SUM(od.soLuong) DESC, COUNT(od.maChiTiet) DESC, d.maSanPham ASC",
                            Object[].class)
                    .setMaxResults(safeLimit)
                    .getResultList();
            if (rows.isEmpty()) {
                return Collections.emptyList();
            }
            List<Integer> orderedIds = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                if (row[0] instanceof Number) {
                    orderedIds.add(((Number) row[0]).intValue());
                }
            }
            return orderedIds;
        } finally {
            em.close();
        }
    }

    /**
     * Chỉ lấy giá trị cột HinhAnh của 1 món theo ID phục vụ DrinkImageServlet.
     */
    public String findImageById(int id) {
        if (id <= 0) {
            return null;
        }
        EntityManager em = JpaUtils.getEntityManager();
        try {
            List<String> list = em.createQuery(
                            "SELECT d.hinhAnh FROM Drink d WHERE d.maSanPham = :id",
                            String.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Truy vấn nhẹ danh sách tùy chọn món đang bán [maSanPham, tenSanPham, giaCoBan].
     * Không tải cột HinhAnh TEXT Base64, Category hay ComboItems để tối ưu dropdown tạo hóa đơn.
     */
    public List<Object[]> findActiveDrinkOptions() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d.maSanPham, d.tenSanPham, d.giaCoBan " +
                          "FROM Drink d " +
                          "WHERE d.trangThai = 'DangBan' " +
                          "ORDER BY d.laCombo ASC, d.maSanPham ASC";
            return em.createQuery(jpql, Object[].class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Drink> findNonComboDrinks() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category " +
                          "WHERE d.laCombo = false AND d.trangThai = 'DangBan' " +
                          "ORDER BY d.maSanPham ASC";
            return em.createQuery(jpql, Drink.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Drink> findCombos() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category " +
                          "WHERE d.laCombo = true " +
                          "ORDER BY d.maSanPham DESC";
            List<Drink> list = em.createQuery(jpql, Drink.class).getResultList();
            fetchComboItems(em, list);
            return list;
        } finally {
            em.close();
        }
    }

    public List<Drink> findSeasonalActive() {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            String jpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category " +
                          "WHERE d.trangThai = 'DangBan' AND d.noiBatTheoMua = true " +
                          "ORDER BY d.thuTuTheoMua ASC, d.maSanPham ASC";
            List<Drink> list = em.createQuery(jpql, Drink.class).getResultList();
            fetchComboItems(em, list);
            return list;
        } finally {
            em.close();
        }
    }

    /**
     * Tự động thống kê Top món bán chạy nhất từ lịch sử ChiTietHoaDon (bỏ qua đơn DaHuy, chỉ lấy món DangBan).
     */
    public List<Drink> findBestSellersActive(int limit) {
        int safeLimit = (limit <= 0 || limit > 20) ? 4 : limit;
        EntityManager em = JpaUtils.getEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                            "SELECT d.maSanPham, SUM(od.soLuong) " +
                            "FROM OrderDetail od " +
                            "JOIN od.order o " +
                            "JOIN od.drink d " +
                            "WHERE d.trangThai = 'DangBan' " +
                            "AND (o.trangThai IS NULL OR o.trangThai <> 'DaHuy') " +
                            "GROUP BY d.maSanPham " +
                            "ORDER BY SUM(od.soLuong) DESC, COUNT(od.maChiTiet) DESC, d.maSanPham ASC",
                            Object[].class)
                    .setMaxResults(safeLimit)
                    .getResultList();

            if (rows.isEmpty()) {
                return Collections.emptyList();
            }

            List<Integer> orderedIds = new ArrayList<>();
            for (Object[] row : rows) {
                if (row[0] instanceof Number) {
                    orderedIds.add(((Number) row[0]).intValue());
                }
            }
            if (orderedIds.isEmpty()) {
                return Collections.emptyList();
            }

            List<Drink> fetched = em.createQuery(
                            "SELECT d FROM Drink d LEFT JOIN FETCH d.category WHERE d.maSanPham IN :ids",
                            Drink.class)
                    .setParameter("ids", orderedIds)
                    .getResultList();
            fetchComboItems(em, fetched);

            Map<Integer, Drink> byId = new HashMap<>();
            for (Drink d : fetched) {
                byId.put(d.getMaSanPham(), d);
            }

            List<Drink> ranked = new ArrayList<>();
            for (Integer id : orderedIds) {
                Drink match = byId.get(id);
                if (match != null) {
                    ranked.add(match);
                }
            }
            return ranked;
        } finally {
            em.close();
        }
    }

    public Drink findById(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            return em.find(Drink.class, id);
        } finally {
            em.close();
        }
    }

    public Drink findByIdWithCombo(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        try {
            List<Drink> list = em.createQuery(
                            "SELECT DISTINCT d FROM Drink d " +
                            "LEFT JOIN FETCH d.category " +
                            "LEFT JOIN FETCH d.comboItems ci " +
                            "LEFT JOIN FETCH ci.childDrink " +
                            "WHERE d.maSanPham = :id", Drink.class)
                    .setParameter("id", id)
                    .getResultList();
            return list.isEmpty() ? null : list.get(0);
        } finally {
            em.close();
        }
    }

    public Drink create(Drink drink) {
        if (drink == null) {
            throw new IllegalArgumentException("Đối tượng đồ uống không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(drink);
            tx.commit();
            MenuCache.invalidateDrink(drink.getMaSanPham());
            return drink;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi khi thêm đồ uống.", e);
            throw new RuntimeException("Lỗi khi thêm đồ uống.", e);
        } finally {
            em.close();
        }
    }

    public Drink update(Drink drink) {
        if (drink == null) {
            throw new IllegalArgumentException("Đối tượng đồ uống không được null.");
        }
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Drink updated = em.merge(drink);
            tx.commit();
            MenuCache.invalidateDrink(updated.getMaSanPham());
            return updated;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi khi cập nhật đồ uống.", e);
            throw new RuntimeException("Lỗi khi cập nhật đồ uống.", e);
        } finally {
            em.close();
        }
    }

    public void delete(int id) {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Drink drink = em.find(Drink.class, id);
            if (drink != null) {
                em.remove(drink);
            }
            tx.commit();
            MenuCache.invalidateDrink(id);
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi khi xóa đồ uống id=" + id, e);
            throw new RuntimeException("Không thể xóa món đang thuộc hóa đơn hoặc combo.", e);
        } finally {
            em.close();
        }
    }
}
