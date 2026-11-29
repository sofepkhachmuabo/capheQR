<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/header.jsp" />

<div class="container-fluid px-0">
    <!-- Tiêu đề trang & Bộ lọc -->
    <div class="row mb-4 align-items-center">
        <div class="col-12 col-lg-5 mb-3 mb-lg-0">
            <h2 class="fw-bold text-dark mb-1">
                <i class="bi bi-person-lines-fill text-warning me-2"></i>Doanh Thu Theo Nhân Viên
            </h2>
            <p class="text-muted mb-0">Theo dõi doanh số bán hàng, xếp hạng hiệu suất phục vụ và chi tiết đơn hàng của từng nhân viên.</p>
        </div>

        <!-- Bộ lọc ngày & nhân viên -->
        <div class="col-12 col-lg-7">
            <form action="${pageContext.request.contextPath}/admin/employee-revenue" method="get" class="row g-2 justify-content-lg-end align-items-center">
                <div class="col-auto">
                    <select class="form-select form-select-sm" name="employeeId" style="min-width: 170px;">
                        <option value="all">-- Tất cả nhân viên --</option>
                        <c:forEach var="emp" items="${employeeList}">
                            <option value="${emp.maNguoiDung}" ${selectedEmpId == emp.maNguoiDung ? 'selected' : ''}>
                                <c:out value="${emp.hoTen}" /> (<c:out value="${emp.role != null ? emp.role.tenVaiTro : 'Nhân viên'}" />)
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-auto">
                    <input type="date" class="form-control form-control-sm" name="startDate" value="${startDateStr}" required>
                </div>
                <div class="col-auto text-muted small">đến</div>
                <div class="col-auto">
                    <input type="date" class="form-control form-control-sm" name="endDate" value="${endDateStr}" required>
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-sm btn-coffee px-3">
                        <i class="bi bi-filter me-1"></i>Lọc
                    </button>
                    <a href="${pageContext.request.contextPath}/admin/employee-revenue" class="btn btn-sm btn-outline-secondary px-2" title="Đặt lại bộ lọc">
                        <i class="bi bi-arrow-clockwise"></i>
                    </a>
                    <button type="button" class="btn btn-sm btn-outline-dark px-2" onclick="window.print();" title="In báo cáo">
                        <i class="bi bi-printer"></i>
                    </button>
                </div>
            </form>
        </div>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show shadow-sm mb-4" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${errorMessage}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <!-- Khối thẻ KPI nổi bật -->
    <div class="row g-3 mb-4">
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card p-3 rounded-4 shadow-sm bg-white border d-flex align-items-center">
                <div class="stat-icon bg-success-subtle text-success rounded-3 p-3 me-3 fs-3">
                    <i class="bi bi-cash-stack"></i>
                </div>
                <div>
                    <div class="text-muted small fw-semibold">Tổng Doanh Thu NV</div>
                    <div class="fs-4 fw-bold text-success">
                        <fmt:formatNumber value="${totalStaffRevenue}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card p-3 rounded-4 shadow-sm bg-white border d-flex align-items-center">
                <div class="stat-icon bg-primary-subtle text-primary rounded-3 p-3 me-3 fs-3">
                    <i class="bi bi-bag-check-fill"></i>
                </div>
                <div>
                    <div class="text-muted small fw-semibold">Đơn Nhân Viên Chốt</div>
                    <div class="fs-4 fw-bold text-primary">${totalStaffOrders} đơn</div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card p-3 rounded-4 shadow-sm bg-white border d-flex align-items-center">
                <div class="stat-icon bg-warning-subtle text-warning rounded-3 p-3 me-3 fs-3">
                    <i class="bi bi-trophy-fill"></i>
                </div>
                <div>
                    <div class="text-muted small fw-semibold">Nhân Viên Xuất Sắc</div>
                    <div class="fs-5 fw-bold text-dark text-truncate" style="max-width: 170px;" title="${topSellerName}">
                        <c:out value="${topSellerName}" />
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card p-3 rounded-4 shadow-sm bg-white border d-flex align-items-center">
                <div class="stat-icon bg-info-subtle text-info rounded-3 p-3 me-3 fs-3">
                    <i class="bi bi-calculator-fill"></i>
                </div>
                <div>
                    <div class="text-muted small fw-semibold">TB / Đơn Hàng (AOV)</div>
                    <div class="fs-4 fw-bold text-info">
                        <fmt:formatNumber value="${avgAov}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Khối Biểu Đồ Trực Quan -->
    <div class="row g-4 mb-4">
        <div class="col-12 col-lg-8">
            <div class="card border-0 shadow-sm rounded-4 h-100">
                <div class="card-header bg-white border-0 pt-4 pb-2 px-4 d-flex justify-content-between align-items-center">
                    <h5 class="fw-bold mb-0 text-dark">
                        <i class="bi bi-bar-chart-fill text-warning me-2"></i>So Sánh Doanh Thu Giữa Các Nhân Viên
                    </h5>
                    <span class="badge bg-light text-muted border px-2 py-1">Kỳ báo cáo</span>
                </div>
                <div class="card-body px-4 pb-4">
                    <div style="position: relative; height: 300px; width: 100%;">
                        <canvas id="staffRevenueBarChart"></canvas>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-12 col-lg-4">
            <div class="card border-0 shadow-sm rounded-4 h-100">
                <div class="card-header bg-white border-0 pt-4 pb-2 px-4">
                    <h5 class="fw-bold mb-0 text-dark">
                        <i class="bi bi-pie-chart-fill text-primary me-2"></i>Tỷ Trọng Đóng Góp
                    </h5>
                </div>
                <div class="card-body px-4 pb-4 d-flex flex-column align-items-center justify-content-center">
                    <div style="position: relative; height: 250px; width: 100%;">
                        <canvas id="staffSharePieChart"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Bảng Báo Cáo Xếp Hạng Doanh Thu Theo Nhân Viên -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-0 pt-4 pb-3 px-4 d-flex flex-wrap justify-content-between align-items-center gap-2">
            <div>
                <h5 class="fw-bold mb-1 text-dark">
                    <i class="bi bi-award-fill text-warning me-2"></i>Bảng Tổng Hợp Doanh Thu Từng Nhân Viên
                </h5>
                <small class="text-muted">Dữ liệu tính trên các đơn hàng đã thanh toán thành công trong khoảng thời gian đã chọn.</small>
            </div>
            <c:if test="${qrOrders > 0}">
                <div class="badge bg-secondary-subtle text-secondary border px-3 py-2 rounded-pill">
                    <i class="bi bi-qr-code-scan me-1"></i>Đơn chưa gán NV: <strong>${qrOrders} đơn</strong> (<fmt:formatNumber value="${qrRevenue}" type="currency" currencySymbol="đ" maxFractionDigits="0" />)
                </div>
            </c:if>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr class="text-muted small">
                            <th class="ps-4 text-center" style="width: 70px;">Hạng</th>
                            <th>Nhân Viên</th>
                            <th>Vai Trò</th>
                            <th>Số Điện Thoại</th>
                            <th class="text-center">Đơn Đã Xong</th>
                            <th class="text-center">Đơn Hủy</th>
                            <th class="text-end">Doanh Thu Thu Về</th>
                            <th class="text-end">TB / Đơn</th>
                            <th class="text-center" style="width: 140px;">% Đóng Góp</th>
                            <th class="pe-4 text-center" style="width: 110px;">Thao Tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty staffReportList}">
                                <tr>
                                    <td colspan="10" class="text-center py-5 text-muted">
                                        <i class="bi bi-inbox fs-2 d-block mb-2 text-secondary"></i>
                                        Không có dữ liệu nhân viên trong khoảng thời gian này.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="item" items="${staffReportList}" varStatus="status">
                                    <tr>
                                        <td class="ps-4 text-center">
                                            <c:choose>
                                                <c:when test="${status.index == 0}">
                                                    <span class="badge bg-warning text-dark rounded-pill px-2 py-1 shadow-sm">
                                                        <i class="bi bi-trophy-fill"></i> #1
                                                    </span>
                                                </c:when>
                                                <c:when test="${status.index == 1}">
                                                    <span class="badge bg-secondary-subtle text-dark rounded-pill px-2 py-1 border">#2</span>
                                                </c:when>
                                                <c:when test="${status.index == 2}">
                                                    <span class="badge bg-danger-subtle text-danger rounded-pill px-2 py-1 border">#3</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted fw-semibold">#${status.index + 1}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            <div class="d-flex align-items-center">
                                                <c:set var="avatarUrl" value="https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100" />
                                                <c:if test="${not empty item.avatar}">
                                                    <c:choose>
                                                        <c:when test="${item.avatar.startsWith('http') || item.avatar.startsWith('data:') || item.avatar.startsWith('/')}">
                                                            <c:set var="avatarUrl" value="${item.avatar}" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:set var="avatarUrl" value="${pageContext.request.contextPath}/admin/images/${item.avatar}" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:if>
                                                <img src="${avatarUrl}" alt="<c:out value='${item.name}'/>" class="rounded-circle me-3 border" style="width: 42px; height: 42px; object-fit: cover;" onerror="this.onerror=null; this.src='https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100';">
                                                <div>
                                                    <div class="fw-bold text-dark"><c:out value="${item.name}" /></div>
                                                    <small class="text-muted"><c:out value="${item.email}" /></small>
                                                </div>
                                            </div>
                                        </td>

                                        <td>
                                            <span class="badge bg-light text-dark border px-2 py-1">
                                                <c:out value="${item.role}" />
                                            </span>
                                        </td>

                                        <td>
                                            <span class="text-muted small"><c:out value="${not empty item.phone ? item.phone : 'Chưa cập nhật'}" /></span>
                                        </td>

                                        <td class="text-center">
                                            <span class="badge bg-success-subtle text-success fw-bold px-2 py-1">${item.completedOrders}</span>
                                        </td>

                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${item.cancelledOrders > 0}">
                                                    <span class="badge bg-danger-subtle text-danger fw-bold px-2 py-1">${item.cancelledOrders}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted small">0</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td class="text-end">
                                            <span class="fw-bold text-success fs-6">
                                                <fmt:formatNumber value="${item.revenue}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                            </span>
                                        </td>

                                        <td class="text-end text-muted small">
                                            <fmt:formatNumber value="${item.aov}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                        </td>

                                        <td class="text-center">
                                            <div class="d-flex align-items-center justify-content-center gap-2">
                                                <div class="progress flex-grow-1" style="height: 6px;">
                                                    <div class="progress-bar bg-success" role="progressbar" style="width: ${item.percentage}%;" aria-valuenow="${item.percentage}" aria-valuemin="0" aria-valuemax="100"></div>
                                                </div>
                                                <small class="fw-bold text-muted" style="min-width: 38px;">${item.percentage}%</small>
                                            </div>
                                        </td>

                                        <td class="pe-4 text-center">
                                            <a href="${pageContext.request.contextPath}/admin/employee-revenue?employeeId=${item.id}&startDate=${startDateStr}&endDate=${endDateStr}" class="btn btn-sm btn-outline-primary" title="Lọc xem riêng đơn của nhân viên này">
                                                <i class="bi bi-funnel"></i> Đơn
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Bảng Chi Tiết Các Hóa Đơn Phát Sinh Trong Kỳ -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-0 pt-4 pb-3 px-4 d-flex justify-content-between align-items-center">
            <div>
                <h5 class="fw-bold mb-1 text-dark">
                    <i class="bi bi-receipt-cutoff text-primary me-2"></i>Chi Tiết Các Đơn Hàng Gắn Với Nhân Viên
                </h5>
                <small class="text-muted">
                    <c:choose>
                        <c:when test="${not empty selectedEmpId}">
                            Đang lọc các đơn hàng của riêng nhân viên đã chọn (${detailedOrders.size()} đơn).
                        </c:when>
                        <c:otherwise>
                            Hiển thị tối đa 200 đơn hàng phát sinh trong khoảng thời gian (${detailedOrders.size()} đơn).
                        </c:otherwise>
                    </c:choose>
                </small>
            </div>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr class="text-muted small">
                            <th class="ps-4">Mã Đơn</th>
                            <th>Thời Gian Tạo</th>
                            <th>Nhân Viên Phụ Trách</th>
                            <th>Bàn / Loại Đơn</th>
                            <th>Khách Hàng</th>
                            <th class="text-end">Tổng Tiền</th>
                            <th class="text-center">Trạng Thái</th>
                            <th class="pe-4 text-center">Chi Tiết</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty detailedOrders}">
                                <tr>
                                    <td colspan="8" class="text-center py-4 text-muted">
                                        Không tìm thấy hóa đơn nào phù hợp với bộ lọc.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="order" items="${detailedOrders}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-dark">#HD${order.maHoaDon}</td>
                                        <td class="text-muted small">
                                            <fmt:formatDate value="${order.ngayTao}" pattern="dd/MM/yyyy HH:mm" />
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty order.user}">
                                                    <span class="badge bg-light text-dark border px-2 py-1">
                                                        <i class="bi bi-person me-1"></i><c:out value="${order.user.hoTen}" />
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary-subtle text-secondary px-2 py-1">
                                                        <i class="bi bi-qr-code me-1"></i>Khách quét QR
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty order.table}">
                                                    <span class="badge bg-info-subtle text-info-emphasis border">
                                                        <c:out value="${order.table.tenBan}" />
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-warning-subtle text-warning-emphasis border">Mang về</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty order.customer}">
                                                    <span class="fw-semibold text-dark"><c:out value="${order.customer.hoTen}" /></span>
                                                    <small class="text-muted d-block"><c:out value="${order.customer.soDienThoai}" /></small>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted small">Khách vãng lai</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end fw-bold text-success">
                                            <fmt:formatNumber value="${order.tongTien}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                        </td>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${order.trangThai == 'DaThanhToan'}">
                                                    <span class="badge bg-success-subtle text-success border px-2 py-1">Đã thanh toán</span>
                                                </c:when>
                                                <c:when test="${order.trangThai == 'DaHuy'}">
                                                    <span class="badge bg-danger-subtle text-danger border px-2 py-1">Đã hủy</span>
                                                </c:when>
                                                <c:when test="${order.trangThai == 'DangCheBien'}">
                                                    <span class="badge bg-primary-subtle text-primary border px-2 py-1">Đang chế biến</span>
                                                </c:when>
                                                <c:when test="${order.trangThai == 'DaGiao'}">
                                                    <span class="badge bg-info-subtle text-info border px-2 py-1">Đã giao món</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-warning-subtle text-warning border px-2 py-1"><c:out value="${order.trangThai}" /></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="pe-4 text-center">
                                            <a href="${pageContext.request.contextPath}/admin/invoices?search=${order.maHoaDon}" class="btn btn-sm btn-outline-secondary py-0 px-2" title="Xem hóa đơn">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
    document.addEventListener("DOMContentLoaded", function () {
        const chartLabels = ${not empty chartLabelsJson ? chartLabelsJson : '[]'};
        const chartRevenue = ${not empty chartRevenueJson ? chartRevenueJson : '[]'};
        const chartOrders = ${not empty chartOrdersJson ? chartOrdersJson : '[]'};

        const ctxBar = document.getElementById('staffRevenueBarChart');
        if (ctxBar && chartLabels.length > 0) {
            new Chart(ctxBar, {
                type: 'bar',
                data: {
                    labels: chartLabels,
                    datasets: [
                        {
                            label: 'Doanh Thu (VNĐ)',
                            data: chartRevenue,
                            backgroundColor: 'rgba(0, 112, 74, 0.75)',
                            borderColor: '#00704a',
                            borderWidth: 1.5,
                            borderRadius: 8,
                            yAxisID: 'y'
                        },
                        {
                            label: 'Số Đơn Hoàn Thành',
                            data: chartOrders,
                            backgroundColor: 'rgba(181, 131, 90, 0.75)',
                            borderColor: '#b5835a',
                            borderWidth: 1.5,
                            borderRadius: 8,
                            yAxisID: 'y1'
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'top' },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    if (context.datasetIndex === 0) {
                                        return ' Doanh thu: ' + new Intl.NumberFormat('vi-VN').format(context.raw) + ' đ';
                                    } else {
                                        return ' Đơn hoàn thành: ' + context.raw + ' đơn';
                                    }
                                }
                            }
                        }
                    },
                    scales: {
                        y: {
                            type: 'linear',
                            display: true,
                            position: 'left',
                            ticks: {
                                callback: function(val) {
                                    return (val >= 1000000 ? (val / 1000000) + 'Tr' : (val >= 1000 ? (val / 1000) + 'K' : val));
                                }
                            }
                        },
                        y1: {
                            type: 'linear',
                            display: true,
                            position: 'right',
                            grid: { drawOnChartArea: false },
                            ticks: { precision: 0 }
                        }
                    }
                }
            });
        }

        const ctxPie = document.getElementById('staffSharePieChart');
        if (ctxPie && chartLabels.length > 0) {
            new Chart(ctxPie, {
                type: 'doughnut',
                data: {
                    labels: chartLabels,
                    datasets: [{
                        data: chartRevenue,
                        backgroundColor: [
                            '#00704a', '#b5835a', '#1e3932', '#2a9d8f', '#e76f51', '#f4a261', '#457b9d'
                        ],
                        borderWidth: 2,
                        hoverOffset: 6
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'bottom', labels: { boxWidth: 12 } },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    return ' ' + context.label + ': ' + new Intl.NumberFormat('vi-VN').format(context.raw) + ' đ';
                                }
                            }
                        }
                    }
                }
            });
        }
    });
</script>

<jsp:include page="common/footer.jsp" />
