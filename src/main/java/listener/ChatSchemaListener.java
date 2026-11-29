package listener;

import dao.ChatDao;
import dao.OnlinePaymentDao;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tự động kiểm tra và tạo bảng chat (PhienChat, TinNhanChat) khi khởi động ứng dụng.
 */
@WebListener
public class ChatSchemaListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(ChatSchemaListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            ChatDao.ensureSchema();
            LOGGER.info("[ChatSchemaListener] Đã kiểm tra sẵn sàng bảng PhienChat & TinNhanChat.");
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "[ChatSchemaListener] Chưa thể kiểm tra schema chat lúc khởi động, sẽ thử lại khi có request.", t);
        }
        try {
            OnlinePaymentDao.ensureSchema();
            LOGGER.info("[ChatSchemaListener] Đã kiểm tra sẵn sàng bảng GiaoDichThanhToan.");
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "[ChatSchemaListener] Chưa thể kiểm tra schema thanh toán Online lúc khởi động, sẽ thử lại khi có request.", t);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Không cần giải phóng tài nguyên riêng
    }
}
