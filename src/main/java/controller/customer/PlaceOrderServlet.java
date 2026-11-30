package controller.customer;

import dao.CustomerDao;
import dao.DrinkDao;
import dao.OrderDao;
import dao.TableDao;
import entity.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import utils.DrinkSizeUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet xử lý yêu cầu đặt món (đặt hàng) từ phía khách hàng (Không cần đăng nhập).
 */
@WebServlet("/place-order")
public class PlaceOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(PlaceOrderServlet.class.getName());

    private CustomerDao customerDao;
    private DrinkDao drinkDao;
    private OrderDao orderDao;

    @Override
    public void init() throws ServletException {
        customerDao = new CustomerDao();
        drinkDao = new DrinkDao();
        orderDao = new OrderDao();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession();

        // 1. Nhận thông tin khách hàng, kênh đặt món và hình thức phục vụ
        String customerName = request.getParameter("customerName");
        String customerPhone = request.getParameter("customerPhone");
        String note = request.getParameter("note");
        String orderChannel = request.getParameter("orderChannel"); // "online" hoặc "qr"
        String orderType = request.getParameter("orderType"); // "TaiCho" hoặc "MangVe"
        String usePointsStr = request.getParameter("usePoints"); // Số điểm khách muốn sử dụng
        String paymentMethod = request.getParameter("paymentMethod"); // "TienMat" hoặc "Online"

        boolean isQrMode = "qr".equalsIgnoreCase(orderChannel)
                && "qr".equals(session.getAttribute("menuMode"));
        String redirectMenuUrl = request.getContextPath() + "/cart";
        if (isQrMode) {
            Object sessTableId = session.getAttribute("sessionTableId");
            String rawTableParam = request.getParameter("tableId");
            Integer qrTableId = parseIntSafe(rawTableParam);
            if (qrTableId == null && sessTableId instanceof Number) {
                qrTableId = ((Number) sessTableId).intValue();
            } else if (qrTableId == null && sessTableId != null) {
                qrTableId = parseIntSafe(String.valueOf(sessTableId));
            }
            if (qrTableId != null && qrTableId > 0) {
                redirectMenuUrl = request.getContextPath() + "/cart?tableId=" + qrTableId;
            }
        }

        // 2. Nhận thông tin giỏ hàng
        String[] drinkIds = request.getParameterValues("drinkIds");
        String[] quantities = request.getParameterValues("quantities");
        String[] sizes = request.getParameterValues("sizes");

        // Kiểm tra hợp lệ dữ liệu cơ bản
        if (customerName == null || customerPhone == null ||
            drinkIds == null || drinkIds.length == 0 ||
            quantities == null || drinkIds.length != quantities.length ||
            (sizes != null && sizes.length != drinkIds.length)) {

            session.setAttribute("orderError", "Thông tin đặt món hoặc giỏ hàng không hợp lệ!");
            response.sendRedirect(redirectMenuUrl);
            return;
        }

        customerName = customerName.replaceAll("<[^>]*>", "").trim();
        customerPhone = customerPhone.trim();

        if (customerName.isEmpty() || customerPhone.isEmpty()) {
            session.setAttribute("orderError", "Thông tin đặt món hoặc giỏ hàng không hợp lệ!");
            response.sendRedirect(redirectMenuUrl);
            return;
        }

        if (!customerPhone.matches("^(03|05|07|08|09)\\d{8}$")) {
            session.setAttribute("orderError", "Số điện thoại không hợp lệ! Vui lòng nhập 10 chữ số bắt đầu bằng các đầu số 03, 05, 07, 08 hoặc 09 (Ví dụ: 0912345678, 0381234567).");
            response.sendRedirect(redirectMenuUrl);
            return;
        }

        try {
            // 3. Xử lý thông tin Khách hàng (giữ nguyên tên gốc theo SĐT đã có trong DB, không ghi đè)
            Customer customer = customerDao.findByPhone(customerPhone);
            if (customer == null) {
                // Tạo mới nếu SĐT chưa tồn tại trong hệ thống
                customer = new Customer();
                customer.setHoTen(customerName);
                customer.setSoDienThoai(customerPhone);
                // Tránh lỗi UNIQUE constraint của DB khi có nhiều khách hàng vãng lai không điền email
                customer.setEmail(customerPhone + "@guest.coffeepoly.com");
                customer.setDiemTichLuy(0);
                customer.setTongDiemTichLuy(0);
                customer.setTrangThai("HoatDong");
                customer.setNgayDangKy(new Date());
                customerDao.create(customer);
            }

            // 4. Xác định số điểm sử dụng & Giảm giá (Mới: Tối thiểu 50 điểm, 50 điểm = 7% giảm giá, tối đa 200 điểm/lần, mốc bội số 50)
            int rawPoints = 0;
            if (usePointsStr != null && !usePointsStr.trim().isEmpty()) {
                try {
                    rawPoints = Integer.parseInt(usePointsStr.trim());
                    if (rawPoints < 0) rawPoints = 0;
                } catch (Exception e) {
                    rawPoints = 0;
                }
            }

            int availablePoints = customer.getDiemTichLuy();
            int usedPoints = 0;

            // Yêu cầu tối thiểu từ 50 điểm tích lũy trở lên mới được đổi
            if (availablePoints >= 50 && rawPoints >= 50) {
                int maxCanUse = Math.min(rawPoints, availablePoints);
                maxCanUse = Math.min(200, maxCanUse); // Giới hạn tối đa 200 điểm/lần
                usedPoints = (maxCanUse / 50) * 50;   // Quy đổi theo từng mốc 50 điểm (50, 100, 150, 200)
            } else {
                usedPoints = 0;
            }

            // 5. Xác định Hình thức hóa đơn & Bàn phục vụ theo kênh (Online bắt buộc MangVe & không bàn; QR chọn linh hoạt)
            String finalOrderType;
            Table selectedTable = null;

            if (!isQrMode) {
                finalOrderType = "MangVe";
                selectedTable = null;
            } else {
                finalOrderType = ("MangVe".equalsIgnoreCase(orderType)) ? "MangVe" : "TaiCho";
                if ("TaiCho".equals(finalOrderType)) {
                    String tableIdStr = request.getParameter("tableId");
                    if (tableIdStr == null || tableIdStr.trim().isEmpty()) {
                        Object sessTableIdObj = session.getAttribute("sessionTableId");
                        if (sessTableIdObj != null) {
                            tableIdStr = String.valueOf(sessTableIdObj);
                        }
                    }
                    if (tableIdStr == null || tableIdStr.trim().isEmpty()) {
                        tableIdStr = request.getParameter("table");
                    }
                    if (tableIdStr == null || tableIdStr.trim().isEmpty()) {
                        tableIdStr = request.getParameter("qr");
                    }

                    TableDao tableDao = new TableDao();
                    if (tableIdStr != null && !tableIdStr.trim().isEmpty()) {
                        tableIdStr = tableIdStr.trim();
                        try {
                            int tableId = Integer.parseInt(tableIdStr);
                            selectedTable = tableDao.findById(tableId);
                        } catch (NumberFormatException ex) {
                            selectedTable = tableDao.findByQR(tableIdStr);
                            if (selectedTable == null) {
                                selectedTable = tableDao.findByTenBan(tableIdStr);
                            }
                        }
                    }

                    // Nếu vẫn chưa tìm được bàn khi chọn Phục vụ tại quán, báo lỗi để khách chọn bàn
                    if (selectedTable == null) {
                        session.setAttribute("orderError", "Vui lòng chọn số bàn quý khách đang ngồi để nhân viên phục vụ tận nơi!");
                        response.sendRedirect(redirectMenuUrl);
                        return;
                    }
                }
            }

            // 6. Tạo Hóa đơn (Order)
            Order order = new Order();
            order.setNgayTao(new Date());
            order.setTrangThai("ChoThanhToan");
            order.setLoaiHoaDon(finalOrderType);
            order.setTable(selectedTable);
            order.setCustomer(customer);
            order.setUser(null); // Chưa có nhân viên xử lý

            // 7. Tạo chi tiết hóa đơn (OrderDetail) & Tính tổng tiền
            List<OrderDetail> details = new ArrayList<>();
            double totalAmount = 0;

            for (int i = 0; i < drinkIds.length; i++) {
                Integer drinkId = parseIntSafe(drinkIds[i]);
                Integer qty = parseIntSafe(quantities[i]);

                if (drinkId == null || qty == null || qty <= 0) continue;

                Drink drink = drinkDao.findById(drinkId);
                if (drink != null && "DangBan".equals(drink.getTrangThai())) {
                    String rawSize = (sizes != null && i < sizes.length) ? sizes[i] : null;
                    String normalizedSize = DrinkSizeUtils.normalizeSize(rawSize, drink.isLaCombo());
                    double unitPrice = DrinkSizeUtils.calculateUnitPrice(drink.getGiaCoBan(), normalizedSize, drink.isLaCombo());

                    OrderDetail detail = new OrderDetail();
                    detail.setDrink(drink);
                    detail.setSoLuong(qty);
                    detail.setDonGia(unitPrice);
                    detail.setSizeNuoc(normalizedSize);
                    detail.setGhiChu("");
                    detail.setOrder(order);
                    
                    details.add(detail);
                    totalAmount += unitPrice * qty;
                }
            }

            if (details.isEmpty()) {
                session.setAttribute("orderError", "Giỏ hàng của bạn không có món nào đang bán!");
                response.sendRedirect(redirectMenuUrl);
                return;
            }

            // Tính giảm giá theo điểm tích lũy mới (50 điểm = 7% giảm giá)
            double discountPercent = (usedPoints / 50.0) * 7.0;
            double discountAmount = totalAmount * (discountPercent / 100.0);
            double finalTotal = totalAmount - discountAmount;
            if (finalTotal < 0) finalTotal = 0;

            String orderNote = (note != null) ? note.trim() : "";
            if (selectedTable != null) {
                session.setAttribute("sessionTableId", selectedTable.getMaBan());
                session.setAttribute("sessionTableName", selectedTable.getTenBan());

                String tableNote = "[Vị trí: " + selectedTable.getTenBan() + "]";
                orderNote = orderNote.isEmpty() ? tableNote : tableNote + " " + orderNote;
            }
            if (usedPoints > 0) {
                String discountNote = "[Dùng " + usedPoints + " điểm giảm " + String.format("%.1f", discountPercent) + "% (-" + (int)discountAmount + "đ)]";
                orderNote = orderNote.isEmpty() ? discountNote : orderNote + " " + discountNote;
            }

            // 7b. Khóa tuyệt đối bypass Thanh toán Online trực tiếp (Đơn Online chỉ được tạo tự động khi Webhook ngân hàng xác nhận)
            if ("Online".equalsIgnoreCase(paymentMethod)) {
                session.setAttribute("orderError", "Đơn thanh toán Online chỉ được hệ thống tự động chuyển sang nhân viên sau khi ngân hàng xác nhận đã nhận tiền!");
                response.sendRedirect(redirectMenuUrl);
                return;
            }

            order.setPhuongThucThanhToan("TienMat");
            order.setTrangThaiThanhToan("ChuaThanhToan");
            String payNote = "MangVe".equals(finalOrderType)
                    ? "[TT Tiền mặt - Thanh toán khi nhận]"
                    : "[TT Tiền mặt - Thu khi đem nước]";
            orderNote = orderNote.isEmpty() ? payNote : orderNote + " " + payNote;

            if (orderNote.length() > 255) {
                orderNote = orderNote.substring(0, 252) + "...";
            }

            order.setGhiChu(orderNote);
            order.setOrderDetails(details);
            order.setTongTien(finalTotal);

            // 8. Tự động gộp đơn nếu khách ngồi tại bàn QR đặt thêm hoặc đặt Mang về (chỉ gộp đơn Tiền mặt chưa thanh toán)
            Integer mergeTableId = null;
            if (isQrMode) {
                if (selectedTable != null) {
                    mergeTableId = selectedTable.getMaBan();
                } else {
                    mergeTableId = parseIntSafe(request.getParameter("tableId"));
                    if (mergeTableId == null && session.getAttribute("sessionTableId") != null) {
                        mergeTableId = parseIntSafe(String.valueOf(session.getAttribute("sessionTableId")));
                    }
                }
            }

            int finalOrderId;
            boolean isMerged = false;
            if (mergeTableId != null) {
                Order existingActive = orderDao.findActiveOrderByTable(mergeTableId);
                if (existingActive != null && !"DaThanhToanOnline".equals(existingActive.getTrangThaiThanhToan())) {
                    String extraNote = "";
                    if (note != null && !note.trim().isEmpty()) {
                        extraNote = note.trim();
                    }
                    if (usedPoints > 0) {
                        String dNote = "[Dùng " + usedPoints + "đ giảm " + (int) discountAmount + "đ]";
                        extraNote = extraNote.isEmpty() ? dNote : (extraNote + " " + dNote);
                    }
                    boolean mergedOk = orderDao.mergeIntoActiveOrder(
                            existingActive.getMaHoaDon(),
                            details,
                            finalTotal,
                            "MangVe".equalsIgnoreCase(finalOrderType),
                            customer,
                            extraNote
                    );
                    if (mergedOk) {
                        isMerged = true;
                        finalOrderId = existingActive.getMaHoaDon();
                    } else {
                        orderDao.create(order);
                        finalOrderId = order.getMaHoaDon();
                    }
                } else {
                    orderDao.create(order);
                    finalOrderId = order.getMaHoaDon();
                }
            } else {
                orderDao.create(order);
                finalOrderId = order.getMaHoaDon();
            }

            // Cập nhật điểm tích lũy: Trừ điểm sử dụng + Cộng điểm từ hóa đơn mới (10,000đ = 1 điểm)
            // Cột TongDiemTichLuy chỉ cộng điểm mới kiếm được, KHÔNG trừ khi dùng điểm
            int remainingPoints = Math.max(0, customer.getDiemTichLuy() - usedPoints);
            int newPoints = (int) (finalTotal / 10000);
            customer.setDiemTichLuy(remainingPoints + newPoints);
            customer.setTongDiemTichLuy(customer.getTongDiemTichLuy() + newPoints);
            customerDao.update(customer);

            // Đảm bảo không ghi nhớ thông tin khách hàng cũ nhằm bảo mật điểm tích lũy cho khách sau
            session.removeAttribute("sessionCustomerName");
            session.removeAttribute("sessionCustomerPhone");

            try {
                // Xóa Cookie thông tin khách hàng cũ trên máy khách nếu có
                jakarta.servlet.http.Cookie nameCookie = new jakarta.servlet.http.Cookie("coffee_cust_name", "");
                nameCookie.setMaxAge(0);
                nameCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
                response.addCookie(nameCookie);

                jakarta.servlet.http.Cookie phoneCookie = new jakarta.servlet.http.Cookie("coffee_cust_phone", "");
                phoneCookie.setMaxAge(0);
                phoneCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
                response.addCookie(phoneCookie);
            } catch (Exception cookieEx) {
                LOGGER.log(Level.FINE, "Không thể xóa cookie khách hàng cũ", cookieEx);
            }

            // Xóa thông tin giỏ hàng ở Client (sẽ do JS xử lý sau khi chuyển sang thành công)
            // Chuyển hướng sang trang đặt món thành công (trong thư mục customer)
            response.sendRedirect(request.getContextPath() + "/customer/order-success.jsp?orderId=" + finalOrderId + (isMerged ? "&merged=true" : ""));

        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Lỗi xử lý đặt món /place-order", ex);
            session.setAttribute("orderError", "Có lỗi xảy ra trong quá trình đặt món. Vui lòng thử lại sau.");
            response.sendRedirect(redirectMenuUrl);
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
