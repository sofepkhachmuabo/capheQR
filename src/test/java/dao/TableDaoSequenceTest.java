package dao;

import entity.Table;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.JpaUtils;

import static org.junit.jupiter.api.Assertions.*;

class TableDaoSequenceTest {

    private TableDao tableDao;

    @BeforeAll
    static void initTestPu() {
        System.setProperty("JPA_PU_NAME", "CoffeeShopTestPU");
    }

    @BeforeEach
    void setUp() {
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM OrderDetail").executeUpdate();
            em.createQuery("DELETE FROM Order").executeUpdate();
            em.createQuery("DELETE FROM Table").executeUpdate();
            tx.commit();
        } finally {
            if (tx.isActive()) {
                tx.rollback();
            }
            em.close();
        }
        tableDao = new TableDao();
    }

    @Test
    void deletingTrailingTablesResetsSequenceSoNextInsertReusesExpectedId() {
        Table t1 = tableDao.create(new Table("Bàn 1", "QR_SEQ_1", "Trong"));
        Table t2 = tableDao.create(new Table("Bàn 2", "QR_SEQ_2", "Trong"));
        Table t3 = tableDao.create(new Table("Bàn 3", "QR_SEQ_3", "Trong"));

        int id1 = t1.getMaBan();
        int id2 = t2.getMaBan();
        int id3 = t3.getMaBan();
        assertTrue(id1 < id2 && id2 < id3);

        tableDao.delete(id3);
        tableDao.delete(id2);

        Table recreated = tableDao.create(new Table("Bàn 2 Mới", "QR_SEQ_2_NEW", "Trong"));
        assertEquals(id2, recreated.getMaBan(),
                "Xóa bàn ở cuối phải đồng bộ sequence về MAX(MaBan) để bàn tạo lại nhận đúng ID kế tiếp");
    }

    @Test
    void deletingMiddleTableKeepsMaxIdAndDoesNotRecycleMiddleId() {
        Table t1 = tableDao.create(new Table("Bàn A", "QR_MID_1", "Trong"));
        Table t2 = tableDao.create(new Table("Bàn B", "QR_MID_2", "Trong"));
        Table t3 = tableDao.create(new Table("Bàn C", "QR_MID_3", "Trong"));

        int id1 = t1.getMaBan();
        int id2 = t2.getMaBan();
        int id3 = t3.getMaBan();
        assertTrue(id1 < id2 && id2 < id3);

        tableDao.delete(id2);

        Table created = tableDao.create(new Table("Bàn D", "QR_MID_4", "Trong"));
        assertEquals(id3 + 1, created.getMaBan(),
                "Xóa bàn ở giữa không được tái sử dụng ID ở giữa để tránh trùng QR cũ");
    }
}
