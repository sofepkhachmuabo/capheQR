package controller.staff;

import dao.CustomerDao;
import dao.OrderDao;
import dao.UserDao;
import entity.Customer;
import entity.Order;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet xử lý chi tiết đơn hàng dành riêng cho nhân viên.
 * Cho phép xem chi tiết, xác nhận thanh toán, chuyển tiền sang bill khác hoặc hủy đơn hàng.
 */
@WebServlet("/staff/orders/detail")
public class StaffOrderDetailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(StaffOrderDetailServlet.class.getName());

    private OrderDao orderDao;
    private UserDao userDao;
    private CustomerDao customerDao;

    @Override
    public void init() throws ServletException {
        orderDao = new OrderDao();
        userDao = new UserDao();
        customerDao = new CustomerDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/staff/orders");
            return;
        }

        try {
            int orderId = Integer.parseInt(idStr.trim());
            Order order = orderDao.findById(orderId);

            if (order != null) {
                request.setAttribute("order", order);

                // Lấy danh sách các hóa đơn đang mở khác để phục vụ chuyển tiền thanh toán chung
                List<Order> activeList = orderDao.findActiveOrders(0, 100);
                List<Order> otherActiveOrders = new ArrayList<>();
                if (activeList != null) {
                    for (Order ao : activeList) {
                        if (ao.getMaHoaDon() != order.getMaHoaDon()
                                && !"DaHuy".equals(ao.getTrangThai())
                                && !"DaThanhToan".equals(ao.getTrangThai())) {
                            otherActiveOrders.add(ao);
                        }
                    }
                }
                request.setAttribute("otherActiveOrders", otherActiveOrders);

                request.getRequestDispatcher("/staff/order-detail.jsp").forward(request, response);
            } else {
                HttpSession session = request.getSession();
                session.setAttribute("orderError", "Không tìm thấy đơn hàng #" + orderId);
                response.sendRedirect(request.getContextPath() + "/staff/orders");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/staff/orders");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();

        String action = request.getParameter("action");
        if ("transfer-payment".equals(action)) {
            String sourceIdStr = request.getParameter("sourceOrderId");
            String targetIdStr = request.getParameter("targetOrderId");
            String amountStr = request.getParameter("amount");

            int sourceId = 0;
            try {
                sourceId = Integer.parseInt(sourceIdStr != null ? sourceIdStr.trim() : "0");
                int targetId = Integer.parseInt(targetIdStr != null ? targetIdStr.trim() : "0");
                double amount = Double.parseDouble(amountStr != null ? amountStr.trim().replace(",", "") : "0");

                String staffInfo = (String) session.getAttribute("staffName");
                if (staffInfo == null) staffInfo = (String) session.getAttribute("adminName");
                if (staffInfo == null) staffInfo = "Nhân viên";

                boolean ok = orderDao.transferBillPayment(sourceId, targetId, amount, staffInfo);
                if (ok) {
                    session.setAttribute("orderSuccess", "Đã chuyển thành công " + String.format("%,.0f", amount)
                            + "đ sang hóa đơn #HD" + targetId + " để thanh toán chung (giữ nguyên hóa đơn riêng)!");
                } else {
                    session.setAttribute("orderError", "Chuyển tiền thất bại. Vui lòng kiểm tra số tiền hoặc trạng thái của hai hóa đơn!");
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Lỗi xử lý chuyển tiền thanh toán giữa các bill", ex);
                session.setAttribute("orderError", "Số tiền hoặc hóa đơn chuyển thanh toán không hợp lệ.");
            }
            if (sourceId > 0) {
                response.sendRedirect(request.getContextPath() + "/staff/orders/detail?id=" + sourceId);
            } else {
                response.sendRedirect(request.getContextPath() + "/staff/orders");
            }
            return;
        }

        String idStr = request.getParameter("id");
        String status = request.getParameter("status");
        String note = request.getParameter("note");

        if (idStr != null && status != null) {
            try {
                int orderId = Integer.parseInt(idStr.trim());
                Order order = orderDao.findById(orderId);

                if (order != null) {
                    String oldStatus = order.getTrangThai();
                    
                    // Cập nhật trạng thái
                    order.setTrangThai(status);
                    
                    // Cập nhật ghi chú của nhân viên nếu có
                    if (note != null) {
                        order.setGhiChu(note.trim());
                    }

                    // Gán nhân viên xử lý hiện tại
                    String employeeEmail = (String) session.getAttribute("staffUser");
                    if (employeeEmail == null) employeeEmail = (String) session.getAttribute("adminEmail");
                    if (employeeEmail == null) employeeEmail = (String) session.getAttribute("adminUser");
                    if (employeeEmail != null) {
                        User currentUser = userDao.findByEmail(employeeEmail);
                        if (currentUser != null) {
                            order.setUser(currentUser);
                        }
                    }

                    // Xử lý hoàn điểm tích lũy khi hủy đơn hàng
                    if ("DaHuy".equals(status) && !"DaHuy".equals(oldStatus)) {
                        Customer customer = order.getCustomer();
                        if (customer != null) {
                            int pointsToDeduct = (int) (order.getTongTien() / 10000);
                            int currentPoints = customer.getDiemTichLuy();
                            int currentLifetimePoints = customer.getTongDiemTichLuy();
                            customer.setDiemTichLuy(Math.max(0, currentPoints - pointsToDeduct));
                            customer.setTongDiemTichLuy(Math.max(0, currentLifetimePoints - pointsToDeduct));
                            customerDao.update(customer);
                        }
                    }

                    orderDao.update(order);
                    session.setAttribute("orderSuccess", "Đã cập nhật đơn hàng #" + orderId + " thành công!");
                    
                    // Chuyển hướng lại trang danh sách đơn hàng hoặc chi tiết đơn hàng
                    if ("DaThanhToan".equals(status)) {
                        response.sendRedirect(request.getContextPath() + "/staff/orders?status=DaThanhToan");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/staff/orders/detail?id=" + orderId);
                    }
                    return;
                } else {
                    session.setAttribute("orderError", "Không tìm thấy đơn hàng #" + orderId);
                }
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("orderError", "Có lỗi xảy ra: " + e.getMessage());
            }
        }

        response.sendRedirect(request.getContextPath() + "/staff/orders");
    }
}
