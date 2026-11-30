<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/staff-header.jsp" />

<!-- Khối hiển thị khi xem bình thường trên Web (Ẩn khi In) -->
<div class="d-print-none">
    <div class="row mb-3">
        <div class="col-12">
            <a href="${pageContext.request.contextPath}/staff/orders" class="btn btn-sm btn-brand-outline px-3 d-inline-flex align-items-center">
                <i class="bi bi-arrow-left me-1"></i> Quay lại danh sách
            </a>
        </div>
    </div>

    <div class="row mb-4">
        <div class="col-12 d-flex flex-wrap justify-content-between align-items-center gap-2">
            <h1 class="fw-bold mb-0 tabular-nums" style="font-size: 1.75rem; color: var(--text-dark);">Đơn Hàng #${order.maHoaDon}</h1>
            <div>
                <c:choose>
                    <c:when test="${order.trangThai == 'ChoThanhToan'}">
                        <span class="badge-status status-chothanhtoan">Chờ thanh toán</span>
                    </c:when>
                    <c:when test="${order.trangThai == 'DangCheBien'}">
                        <span class="badge-status status-dangchebien">Đang chế biến</span>
                    </c:when>
                    <c:when test="${order.trangThai == 'DaGiao'}">
                        <span class="badge-status status-dagiao">Đã giao món</span>
                    </c:when>
                    <c:when test="${order.trangThai == 'DaThanhToan'}">
                        <span class="badge-status status-dathanhtoan">Đã thanh toán</span>
                    </c:when>
                    <c:when test="${order.trangThai == 'DaHuy'}">
                        <span class="badge-status status-dahuy">Đã hủy</span>
                    </c:when>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Hiển thị thông báo kết quả hành động -->
    <c:if test="${not empty sessionScope.orderSuccess}">
        <div class="alert alert-brand-success alert-dismissible fade show shadow-sm mb-4 d-flex align-items-center" role="alert">
            <i class="bi bi-check-circle me-2 fs-5 flex-shrink-0"></i>
            <div class="flex-grow-1">${sessionScope.orderSuccess}</div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>
    <c:if test="${not empty sessionScope.orderError}">
        <div class="alert alert-brand-danger alert-dismissible fade show shadow-sm mb-4 d-flex align-items-center" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2 fs-5 flex-shrink-0"></i>
            <div class="flex-grow-1">${sessionScope.orderError}</div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <div class="row g-4">
        <!-- Cột trái: Chi tiết món nước đã gọi -->
        <div class="col-12 col-lg-8">
            <div class="custom-card">
                <h5 class="fw-bold mb-4 border-bottom pb-2" style="color: var(--text-dark); border-color: var(--border-hairline) !important;">
                    <i class="bi bi-cup-straw me-2" style="color: var(--accent-bronze);"></i>Danh Sách Món Đã Đặt
                </h5>
                
                <div class="table-responsive">
                    <table class="table table-hover align-middle staff-table mb-0">
                        <thead>
                            <tr>
                                <th style="width: 70px;">Món</th>
                                <th>Tên Đồ Uống</th>
                                <th class="text-end">Đơn Giá</th>
                                <th class="text-center" style="width: 80px;">SL</th>
                                <th class="text-end">Thành Tiền</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="detail" items="${order.orderDetails}">
                                <tr>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty detail.drink.hinhAnh}">
                                                <c:set var="detailImg" value="${detail.drink.hinhAnh}" />
                                                <c:if test="${!detail.drink.hinhAnh.startsWith('http') && !detail.drink.hinhAnh.startsWith('data:') && !detail.drink.hinhAnh.startsWith('/')}">
                                                    <c:set var="detailImg" value="${pageContext.request.contextPath}/admin/images/${detail.drink.hinhAnh}" />
                                                </c:if>
                                                <img src="${detailImg}" class="rounded" 
                                                     style="width: 50px; height: 50px; object-fit: cover; border: 1px solid var(--border-hairline);" 
                                                     alt="${detail.drink.tenSanPham}"
                                                     onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${detail.drink.hinhAnh}';">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="rounded d-flex align-items-center justify-content-center" style="width: 50px; height: 50px; background-color: var(--bg-canvas); border: 1px solid var(--border-hairline); color: var(--text-muted);">
                                                    <i class="bi bi-image fs-5"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="fw-bold" style="color: var(--text-dark);">
                                            ${detail.drink.tenSanPham}
                                            <c:if test="${detail.sizeNuoc == 'M' || detail.sizeNuoc == 'L'}">
                                                <span class="badge ${detail.sizeNuoc == 'L' ? 'bg-warning text-dark' : 'bg-light text-dark border'} rounded-pill ms-1" style="font-size: 0.72rem;">Size ${detail.sizeNuoc}</span>
                                            </c:if>
                                        </div>
                                        <c:if test="${not empty detail.ghiChu}">
                                            <small class="text-danger fw-semibold bg-danger-subtle px-2 py-0.5 rounded border border-danger-subtle" style="font-size: 0.8rem;">
                                                <i class="bi bi-chat-left-dots me-1"></i>Yêu cầu: ${detail.ghiChu}
                                            </small>
                                        </c:if>
                                    </td>
                                    <td class="text-end tabular-nums" style="color: var(--text-muted);">
                                        <fmt:formatNumber value="${detail.donGia}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                    </td>
                                    <td class="text-center fw-semibold tabular-nums" style="color: var(--text-dark);">
                                        x${detail.soLuong}
                                    </td>
                                    <td class="text-end fw-bold tabular-nums" style="color: var(--primary-color);">
                                        <fmt:formatNumber value="${detail.donGia * detail.soLuong}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <div class="row mt-4 pt-3 border-top" style="border-color: var(--border-hairline) !important;">
                    <!-- Ghi chú của đơn hàng -->
                    <div class="col-12">
                        <label class="form-label" style="font-size: 0.9rem; color: var(--text-muted);">
                            <i class="bi bi-pencil-square me-1"></i> Ghi chú đơn hàng (Khách hàng yêu cầu):
                        </label>
                        <div class="p-3 rounded-3" style="min-height: 50px; background-color: var(--bg-canvas); color: var(--text-dark); border: 1px solid var(--border-hairline); border-left: 4px solid var(--accent-bronze);">
                            ${not empty order.ghiChu ? order.ghiChu : 'Không có ghi chú nào từ khách hàng.'}
                        </div>
                    </div>
                </div>
            </div>
            
            <!-- Nhập ghi chú của nhân viên -->
            <div class="custom-card">
                <h5 class="fw-bold mb-3" style="color: var(--text-dark);">
                    <i class="bi bi-chat-text me-2" style="color: var(--accent-bronze);"></i>Cập Nhật Ghi Chú &amp; Lưu Ý Của Nhân Viên
                </h5>
                <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post">
                    <input type="hidden" name="id" value="${order.maHoaDon}">
                    <input type="hidden" name="status" value="${order.trangThai}">
                    <div class="mb-3">
                        <textarea class="form-control" name="note" rows="3" placeholder="Nhập thêm ghi chú phục vụ hoặc lưu ý thanh toán tại đây..." style="border-color: var(--border-hairline);">${order.ghiChu}</textarea>
                    </div>
                    <button type="submit" class="btn btn-brand-outline px-4">
                        <i class="bi bi-save me-1"></i> Lưu ghi chú
                    </button>
                </form>
            </div>
        </div>

        <!-- Cột phải: Thông tin đơn hàng & Thao tác nghiệp vụ -->
        <div class="col-12 col-lg-4">
            <div class="custom-card">
                <h5 class="fw-bold mb-4 border-bottom pb-2" style="color: var(--text-dark); border-color: var(--border-hairline) !important;">
                    <i class="bi bi-info-circle me-2" style="color: var(--accent-bronze);"></i>Thông Tin Thanh Toán
                </h5>
                
                <ul class="list-unstyled mb-4">
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Phương thức:</span>
                        <c:choose>
                            <c:when test="${order.loaiHoaDon == 'TaiCho'}">
                                <strong style="color: var(--primary-color);"><i class="bi bi-shop me-1"></i>${not empty order.table ? order.table.tenBan : 'Tại quán'}</strong>
                            </c:when>
                            <c:otherwise>
                                <strong class="text-primary"><i class="bi bi-bag-dash me-1"></i>Mang về</strong>
                            </c:otherwise>
                        </c:choose>
                    </li>
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Khách hàng:</span>
                        <strong style="color: var(--text-dark);">${order.customer.hoTen}</strong>
                    </li>
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Số điện thoại:</span>
                        <strong class="tabular-nums" style="color: var(--text-dark);">${order.customer.soDienThoai}</strong>
                    </li>
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Điểm hiện tại:</span>
                        <span class="badge rounded-pill fw-bold tabular-nums" style="background-color: var(--bg-canvas); color: var(--text-dark); border: 1px solid var(--border-hairline);">${order.customer.diemTichLuy} điểm</span>
                    </li>
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Ngày đặt:</span>
                        <span class="tabular-nums" style="color: var(--text-dark);"><fmt:formatDate value="${order.ngayTao}" pattern="dd/MM/yyyy HH:mm" /></span>
                    </li>
                    <li class="d-flex justify-content-between mb-3">
                        <span style="color: var(--text-muted);">Nhân viên phụ trách:</span>
                        <strong style="color: var(--text-dark);">${not empty order.user ? order.user.hoTen : 'Chưa nhận'}</strong>
                    </li>
                    <hr style="border-color: var(--border-hairline);">
                    <li class="d-flex justify-content-between align-items-baseline mb-1">
                        <span style="font-size: 1.05rem; color: var(--text-muted);">Tổng tiền cần thu:</span>
                        <span class="fs-4 fw-bold tabular-nums" style="color: var(--primary-color);">
                            <fmt:formatNumber value="${order.tongTien}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                        </span>
                    </li>
                    <c:if test="${order.trangThai != 'DaThanhToan' && order.trangThai != 'DaHuy'}">
                        <li class="text-end">
                            <small class="fw-semibold px-2 py-0.5 rounded tabular-nums" style="background-color: rgba(181, 131, 90, 0.16); color: #7c4d24; border: 1px solid rgba(181, 131, 90, 0.35);">
                                <i class="bi bi-star-fill me-1" style="color: var(--accent-bronze);"></i> +<fmt:formatNumber value="${Math.floor(order.tongTien / 10000)}" maxFractionDigits="0" /> điểm tích lũy khi thanh toán
                            </small>
                        </li>
                    </c:if>
                </ul>
                
                <!-- Nút thao tác của nhân viên -->
                <div class="d-grid gap-2 btn-action-container">
                    <c:if test="${order.trangThai != 'DaThanhToan' && order.trangThai != 'DaHuy'}">
                        <c:set var="itemsStr" value="" />
                        <c:forEach var="detail" items="${order.orderDetails}" varStatus="vs">
                            <c:set var="itemsStr" value="${itemsStr}${detail.soLuong}x ${detail.drink.tenSanPham}${!vs.last ? ', ' : ''}" />
                        </c:forEach>
                        <button type="button" class="btn btn-brand-primary fw-bold"
                                data-bs-toggle="modal" 
                                data-bs-target="#paymentConfirmModal"
                                data-id="${order.maHoaDon}"
                                data-customer-name="${order.customer.hoTen}"
                                data-customer-phone="${order.customer.soDienThoai}"
                                data-staff-name="${not empty order.user ? order.user.hoTen : 'Chưa nhận'}"
                                data-total-amount="${order.tongTien}"
                                data-items="${itemsStr}">
                            <i class="bi bi-currency-dollar me-1"></i> Xác Nhận Đã Thanh Toán
                        </button>
                        <c:if test="${order.tongTien > 0}">
                            <button type="button" class="btn btn-outline-primary fw-bold"
                                    style="min-height: 44px; border-radius: 10px;"
                                    data-bs-toggle="modal"
                                    data-bs-target="#transferBillPaymentModal">
                                <i class="bi bi-arrow-left-right me-1"></i> Chuyển Tiền Qua Bill Khác Để Thanh Toán
                            </button>
                        </c:if>
                        <hr class="my-2 d-print-none" style="border-color: var(--border-hairline);">
                    </c:if>

                    <c:choose>
                        <c:when test="${order.trangThai == 'ChoThanhToan'}">
                            <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post" class="d-grid">
                                <input type="hidden" name="id" value="${order.maHoaDon}">
                                <input type="hidden" name="status" value="DangCheBien">
                                <button type="submit" class="btn fw-bold text-white" style="background-color: var(--accent-bronze); border-color: var(--accent-bronze); min-height: 44px; border-radius: 10px;">
                                    <i class="bi bi-fire me-1"></i> Xác Nhận Chế Biến
                                </button>
                            </form>
                        </c:when>
                        
                        <c:when test="${order.trangThai == 'DangCheBien'}">
                            <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post" class="d-grid">
                                <input type="hidden" name="id" value="${order.maHoaDon}">
                                <input type="hidden" name="status" value="DaGiao">
                                <button type="submit" class="btn btn-primary fw-bold" style="min-height: 44px; border-radius: 10px;">
                                    <i class="bi bi-check2-circle me-1"></i> Giao Đồ Uống Cho Khách
                                </button>
                            </form>
                        </c:when>
                    </c:choose>
                    
                    <!-- Nút Hủy Đơn Hàng (Chỉ hiển thị khi chưa hoàn thành hoặc chưa hủy) -->
                    <c:if test="${order.trangThai != 'DaThanhToan' && order.trangThai != 'DaHuy'}">
                        <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post" class="d-grid">
                            <input type="hidden" name="id" value="${order.maHoaDon}">
                            <input type="hidden" name="status" value="DaHuy">
                            <button type="submit" class="btn btn-outline-danger" style="min-height: 44px; border-radius: 10px;"
                                    onclick="return confirm('Bạn có chắc chắn muốn hủy đơn hàng này không? (Điểm tích lũy nếu có sẽ bị trừ lại)');">
                                <i class="bi bi-x-circle me-1"></i> Hủy Đơn Hàng
                            </button>
                        </form>
                    </c:if>

                    <!-- Nút In hóa đơn tạm tính -->
                    <button type="button" class="btn btn-brand-outline" onclick="window.print();">
                        <i class="bi bi-printer me-1"></i> In Hóa Đơn (Bill K80)
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- ==========================================================================
   Khối HTML dành riêng cho In hóa đơn (Mặc định ẩn trên màn hình, chỉ hiện khi in)
   ========================================================================== -->
<div class="d-none d-print-block print-invoice-card" style="width: 75mm; font-family: 'Courier New', Courier, monospace; font-size: 12px; margin: 0 auto; color: #000; padding: 5px 0;">
    <div style="text-align: center; margin-bottom: 15px;">
        <h4 style="margin: 0; font-size: 16px; font-weight: bold; letter-spacing: 1px;">THE COW COFFEE</h4>
        <div style="font-size: 10px; margin-top: 3px;">
            Đ/c: 123 Đường Tô Ký, Quận 12, TP.HCM<br>
            SĐT: 0912 345 678
        </div>
        <div style="border-top: 1px dashed #000; margin: 10px 0;"></div>
        <strong style="font-size: 13px;">HÓA ĐƠN TẠM TÍNH</strong>
        <div style="border-top: 1px dashed #000; margin: 10px 0;"></div>
    </div>
    
    <div style="margin-bottom: 12px; font-size: 11px; line-height: 1.4;">
        Mã hóa đơn: #${order.maHoaDon}<br>
        Ngày đặt: <fmt:formatDate value="${order.ngayTao}" pattern="dd/MM/yyyy HH:mm:ss" /><br>
        Vị trí: <strong>${order.loaiHoaDon == 'TaiCho' ? (not empty order.table ? order.table.tenBan : 'Tại quán') : 'Mang về'}</strong><br>
        Khách hàng: ${order.customer.hoTen} (${order.customer.soDienThoai})<br>
        Nhân viên: ${not empty order.user ? order.user.hoTen : 'Chưa nhận'}
    </div>
    
    <div style="border-top: 1px dashed #000; margin: 8px 0;"></div>
    
    <table style="width: 100%; border-collapse: collapse; font-size: 11px; line-height: 1.4;">
        <thead>
            <tr style="border-bottom: 1px dashed #000;">
                <th style="text-align: left; padding-bottom: 5px;">Tên món</th>
                <th style="text-align: center; width: 30px; padding-bottom: 5px;">SL</th>
                <th style="text-align: right; width: 70px; padding-bottom: 5px;">T.Tiền</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="detail" items="${order.orderDetails}">
                <tr>
                    <td style="padding: 4px 0;">
                        ${detail.drink.tenSanPham}
                        <c:if test="${not empty detail.ghiChu}">
                            <br><small style="font-size: 9px; font-style: italic;">*Y/c: ${detail.ghiChu}</small>
                        </c:if>
                    </td>
                    <td style="text-align: center; padding: 4px 0;">${detail.soLuong}</td>
                    <td style="text-align: right; padding: 4px 0;"><fmt:formatNumber value="${detail.donGia * detail.soLuong}" type="currency" currencySymbol="" maxFractionDigits="0" /></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    
    <div style="border-top: 1px dashed #000; margin: 10px 0;"></div>
    
    <div style="display: flex; justify-content: space-between; font-weight: bold; font-size: 13px; padding: 4px 0;">
        <span>TỔNG CẦN THU:</span>
        <span><fmt:formatNumber value="${order.tongTien}" type="currency" currencySymbol="đ" maxFractionDigits="0" /></span>
    </div>
    
    <div style="border-top: 1px dashed #000; margin: 10px 0;"></div>
    
    <div style="text-align: center; font-size: 10px; margin-top: 15px; line-height: 1.4;">
        Xin cảm ơn quý khách hàng!<br>
        Chúc quý khách một ngày vui vẻ!
    </div>
</div>

<%
    session.removeAttribute("orderSuccess");
    session.removeAttribute("orderError");
%>

<!-- Modal Xác Nhận Thanh Toán -->
<div class="modal fade" id="paymentConfirmModal" tabindex="-1" aria-labelledby="paymentConfirmModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg overflow-hidden" style="border-radius: 16px;">
            <div class="modal-header text-white py-3 border-0" style="background-color: var(--primary-color);">
                <h5 class="modal-title fw-bold mb-0" id="paymentConfirmModalLabel">
                    <i class="bi bi-check2-circle me-2"></i>Xác Nhận Thanh Toán Đơn Hàng
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post" class="m-0">
                <input type="hidden" name="id" id="modalOrderId" value="">
                <input type="hidden" name="status" value="DaThanhToan">
                
                <div class="modal-body p-4">
                    <div class="text-center mb-4">
                        <span class="small text-uppercase d-block mb-1" style="color: var(--text-muted); letter-spacing: 0.05em;">MÃ HÓA ĐƠN</span>
                        <h3 class="fw-bold mb-0 fs-2 tabular-nums" id="displayOrderId" style="color: var(--primary-color);">#00</h3>
                    </div>
                    
                    <div class="row g-3 mb-3">
                        <div class="col-6">
                            <span class="small d-block mb-1" style="color: var(--text-muted);"><i class="bi bi-person me-1"></i>Khách Hàng</span>
                            <strong class="fs-6 d-block" id="displayCustomerName" style="color: var(--text-dark);">Tên Khách</strong>
                        </div>
                        <div class="col-6">
                            <span class="small d-block mb-1" style="color: var(--text-muted);"><i class="bi bi-telephone me-1"></i>Số Điện Thoại</span>
                            <strong class="fs-6 d-block tabular-nums" id="displayCustomerPhone" style="color: var(--text-dark);">090****000</strong>
                        </div>
                    </div>
                    
                    <div class="mb-4">
                        <span class="small d-block mb-1" style="color: var(--text-muted);"><i class="bi bi-person-badge me-1"></i>Nhân Viên Phụ Trách</span>
                        <strong class="d-block" id="displayStaffName" style="color: var(--text-dark);">Tên Nhân Viên</strong>
                    </div>
                    
                    <div class="mb-4">
                        <span class="small d-block mb-2" style="color: var(--text-muted);"><i class="bi bi-receipt me-1"></i>Danh Sách Món Đã Đặt</span>
                        <div class="p-3 rounded-3" id="displayDrinkItems" style="max-height: 160px; overflow-y: auto; background-color: var(--bg-canvas); border: 1px solid var(--border-hairline);">
                            <!-- JS will inject list items here -->
                        </div>
                    </div>
                    
                    <div class="d-flex justify-content-between align-items-center p-3 rounded-3" style="background-color: var(--mint-bg); border: 1px solid rgba(0, 112, 74, 0.25);">
                        <span class="fs-6 fw-bold" style="color: var(--mint-text);">Tổng tiền cần thu:</span>
                        <span class="fs-3 fw-bold tabular-nums" id="displayTotalAmount" style="color: var(--primary-color);">0 đ</span>
                    </div>
                </div>
                
                <div class="modal-footer border-0 p-3 pt-0 d-flex gap-2">
                    <button type="button" class="btn btn-brand-outline flex-grow-1" data-bs-dismiss="modal">
                        Hủy
                    </button>
                    <button type="submit" class="btn btn-brand-primary flex-grow-1 fw-bold">
                        <i class="bi bi-credit-card-2-back me-1"></i> Xác Nhận Thanh Toán
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal: Chuyển tiền qua bill khác để thanh toán (Không gộp món) -->
<div class="modal fade" id="transferBillPaymentModal" tabindex="-1" aria-labelledby="transferBillPaymentModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 shadow border-0 overflow-hidden">
            <div class="modal-header text-white py-3 border-0" style="background-color: var(--primary-color, #183529);">
                <h5 class="modal-title fw-bold mb-0" id="transferBillPaymentModalLabel">
                    <i class="bi bi-arrow-left-right text-warning me-2"></i>Chuyển Tiền Sang Bill Khác
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <form action="${pageContext.request.contextPath}/staff/orders/detail" method="post" onsubmit="var b=this.querySelector('button[type=submit]'); if(b){b.disabled=true; b.innerHTML='<span class=\'spinner-border spinner-border-sm me-1\'></span> Đang chuyển...';}">
                <input type="hidden" name="action" value="transfer-payment">
                <input type="hidden" name="sourceOrderId" value="${order.maHoaDon}">

                <div class="modal-body p-4">
                    <div class="alert alert-info border-0 rounded-3 small mb-3">
                        <i class="bi bi-info-circle-fill me-1"></i>
                        <strong>Nghiệp vụ:</strong> Hóa đơn <strong>#HD${order.maHoaDon}</strong> vẫn giữ nguyên danh sách món riêng, nhưng số tiền cần thu sẽ được chuyển sang Hóa đơn đích để thanh toán chung 1 lần.
                    </div>

                    <div class="mb-3 p-3 rounded-3 border" style="background-color: var(--bg-canvas, #f8f6f2);">
                        <div class="d-flex justify-content-between small text-muted mb-1">
                            <span>Hóa đơn chuyển (Bill này):</span>
                            <strong class="text-dark">#HD${order.maHoaDon} (${order.table != null ? order.table.tenBan : 'Mang về'})</strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="small text-muted">Số tiền hiện có trên bill:</span>
                            <span class="fs-5 fw-bold" style="color: var(--primary-color, #183529);">
                                <fmt:formatNumber value="${order.tongTien}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                            </span>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="transferTargetOrderId" class="form-label fw-bold text-dark small">
                            Chọn Hóa đơn đích (Bill nhận thanh toán chung) <span class="text-danger">*</span>:
                        </label>
                        <c:choose>
                            <c:when test="${not empty otherActiveOrders}">
                                <select class="form-select" id="transferTargetOrderId" name="targetOrderId" required>
                                    <option value="" disabled selected>-- Chọn hóa đơn muốn chuyển tiền sang --</option>
                                    <c:forEach var="ao" items="${otherActiveOrders}">
                                        <option value="${ao.maHoaDon}">
                                            #HD${ao.maHoaDon} - ${ao.table != null ? ao.table.tenBan : 'Mang về'} (Đang có: <fmt:formatNumber value="${ao.tongTien}" type="currency" currencySymbol="đ" maxFractionDigits="0" />) - ${ao.customer != null ? ao.customer.hoTen : 'Khách vãng lai'}
                                        </option>
                                    </c:forEach>
                                </select>
                            </c:when>
                            <c:otherwise>
                                <div class="text-danger small p-2 bg-danger-subtle rounded-3 border border-danger-subtle">
                                    <i class="bi bi-exclamation-circle me-1"></i>Hiện không có hóa đơn nào khác đang mở để chuyển tiền sang!
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <fmt:formatNumber value="${order.tongTien}" pattern="0" maxFractionDigits="0" groupingUsed="false" var="rawTransferMax" />
                    <div class="mb-1">
                        <div class="d-flex justify-content-between align-items-center mb-1">
                            <label for="transferAmountInput" class="form-label fw-bold text-dark small mb-0">Số tiền muốn chuyển (VNĐ):</label>
                            <button type="button" class="btn btn-link btn-sm p-0 fw-semibold text-decoration-none"
                                    onclick="document.getElementById('transferAmountInput').value='${rawTransferMax}';">
                                Chuyển toàn bộ (${rawTransferMax}đ)
                            </button>
                        </div>
                        <input type="number" class="form-control" id="transferAmountInput" name="amount" value="${rawTransferMax}" min="1" max="${rawTransferMax}" required>
                        <small class="text-muted" style="font-size: 11px;">Nếu chuyển toàn bộ, bill này sẽ tự động chuyển sang trạng thái Đã thanh toán.</small>
                    </div>
                </div>

                <div class="modal-footer bg-light border-0 py-3">
                    <button type="button" class="btn btn-sm btn-outline-secondary px-3 rounded-pill" data-bs-dismiss="modal">Hủy bỏ</button>
                    <c:if test="${not empty otherActiveOrders}">
                        <button type="submit" class="btn btn-sm btn-warning px-4 rounded-pill fw-bold shadow-sm">
                            <i class="bi bi-check2-circle me-1"></i> Xác Nhận Chuyển Tiền
                        </button>
                    </c:if>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="common/staff-footer.jsp" />
