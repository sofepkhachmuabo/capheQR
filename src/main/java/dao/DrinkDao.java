package dao;

import entity.Drink;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import utils.JpaUtils;
import utils.PageResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lớp DAO thực hiện các thao tác CRUD trên bảng SanPham (Đồ uống & Combo).
 */
public class DrinkDao {

    private static final Logger LOGGER = Logger.getLogger(DrinkDao.class.getName());
    private static final Set<String> ALLOWED_STATUSES = Set.of("DangBan", "NgungBan");

    /**
     * Tìm kiếm đồ uống kết hợp theo Tên món, Danh mục, Trạng thái và phân trang an toàn phía DB.
     */
    public PageResult<Drink> searchDrinks(String keyword, Integer categoryId, String status, int page, int pageSize) {
        int safeSize = PageResult.normalizePageSize(pageSize);
        int requestedPage = PageResult.normalizePage(page);
        String keywordPattern = PageResult.toLikePattern(keyword);
        String safeStatus = PageResult.normalizeWhitelistedValue(status, ALLOWED_STATUSES);

        StringBuilder where = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();
        if (keywordPattern != null) {
            where.append(" AND LOWER(d.tenSanPham) LIKE :keywordPattern ESCAPE '!'");
            params.put("keywordPattern", keywordPattern);
        }
        if (categoryId != null && categoryId > 0) {
            where.append(" AND d.category.maDanhMuc = :categoryId");
            params.put("categoryId", categoryId);
        }
        if (safeStatus != null) {
            where.append(" AND d.trangThai = :status");
            params.put("status", safeStatus);
        }

        EntityManager em = JpaUtils.getEntityManager();
        try {
            TypedQuery<Long> countQuery = em.createQuery("SELECT COUNT(d) FROM Drink d" + where, Long.class);
            params.forEach(countQuery::setParameter);
            long totalItems = countQuery.getSingleResult();

            if (totalItems == 0L) {
                return new PageResult<>(Collections.emptyList(), 1, safeSize, 0L);
            }

            int effectivePage = PageResult.clampPage(requestedPage, totalItems, safeSize);
            String dataJpql = "SELECT d FROM Drink d LEFT JOIN FETCH d.category"
                    + where + " ORDER BY d.laCombo ASC, d.maSanPham ASC";
            TypedQuery<Drink> dataQuery = em.createQuery(dataJpql, Drink.class);
            params.forEach(dataQuery::setParameter);
            dataQuery.setFirstResult((effectivePage - 1) * safeSize);
            dataQuery.setMaxResults(safeSize);

            List<Drink> items = dataQuery.getResultList();
            fetchComboItems(em, items);
            return new PageResult<>(items, effectivePage, safeSize, totalItems);
        } finally {
            em.close();
        }
    }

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
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            LOGGER.log(Level.SEVERE, "Lỗi khi xóa đồ uống id=" + id, e);
            throw new RuntimeException("Không thể xóa món đang thuộc hóa đơn hoặc combo.", e);
        } finally {
            em.close();
        }
    }
}
