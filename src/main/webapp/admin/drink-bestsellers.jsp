<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/header.jsp" />

<div class="container-fluid px-0">
    <!-- Header & Bộ lọc khoảng ngày -->
    <div class="row mb-4 align-items-end g-3">
        <div class="col-12 col-xxl-5">
            <h2 class="page-header-title">Nước Bán Chạy Nhất</h2>
            <p class="page-header-subtitle">Thống kê số lượng đồ uống được mua và lựa chọn nhiều nhất từ khách hàng.</p>
        </div>
        <div class="col-12 col-xxl-7 text-xxl-end">
            <c:set var="isAllPeriod" value="${empty startDateStr && empty endDateStr}" />
            <c:set var="isThisMonthPeriod" value="${not empty startDateStr && startDateStr == currentMonthStart && endDateStr == currentMonthEnd}" />
            <form id="bestSellersFilterForm"
                  action="${pageContext.request.contextPath}/admin/drinks"
                  method="get"
                  class="d-inline-flex flex-wrap align-items-center justify-content-xxl-end gap-2">
                <input type="hidden" name="view" value="bestsellers">

                <div class="d-inline-flex align-items-center gap-1">
                    <label for="bestSellerStartDate" class="small fw-semibold text-muted mb-0 text-nowrap">Từ ngày</label>
                    <input type="date"
                           id="bestSellerStartDate"
                           name="startDate"
                           value="${startDateStr}"
                           class="form-control form-control-sm bg-white"
                           style="width: auto;"
                           aria-label="Từ ngày">
                </div>

                <div class="d-inline-flex align-items-center gap-1">
                    <label for="bestSellerEndDate" class="small fw-semibold text-muted mb-0 text-nowrap">Đến ngày</label>
                    <input type="date"
                           id="bestSellerEndDate"
                           name="endDate"
                           value="${endDateStr}"
                           class="form-control form-control-sm bg-white"
                           style="width: auto;"
                           aria-label="Đến ngày">
                </div>

                <select name="scope"
                        id="scopeSelect"
                        class="form-select form-select-sm bg-white"
                        style="width: auto; min-width: 170px;"
                        aria-label="Chọn phạm vi đơn hàng">
                    <option value="non_cancelled" ${empty selectedScope || selectedScope == 'non_cancelled' ? 'selected' : ''}>Đơn không hủy</option>
                    <option value="paid" ${selectedScope == 'paid' ? 'selected' : ''}>Chỉ đơn đã thanh toán</option>
                </select>

                <button type="submit" id="filterSubmitBtn" class="btn btn-sm btn-brand-primary px-3" style="min-height: 38px;">
                    <i class="bi bi-funnel me-1"></i>
                    <span id="filterSubmitText">Lọc</span>
                </button>

                <a href="${pageContext.request.contextPath}/admin/drinks?view=bestsellers&scope=${selectedScope}"
                   class="btn btn-sm ${isAllPeriod ? 'btn-brand-primary' : 'btn-brand-outline'}"
                   style="min-height: 38px; display: inline-flex; align-items: center;">
                    Tất cả
                </a>
                <a href="${pageContext.request.contextPath}/admin/drinks?view=bestsellers&startDate=${currentMonthStart}&endDate=${currentMonthEnd}&scope=${selectedScope}"
                   class="btn btn-sm ${isThisMonthPeriod ? 'btn-brand-primary' : 'btn-brand-outline'}"
                   style="min-height: 38px; display: inline-flex; align-items: center;">
                    Tháng này
                </a>
            </form>
        </div>
    </div>

    <!-- Thông báo lỗi nếu có -->
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show border-0 shadow-sm mb-4" role="alert" style="border-radius: 12px;">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>${errorMessage}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
    </c:if>

    <!-- Hàng 4 Thẻ KPI -->
    <div class="row g-4 mb-4">
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card h-100 d-flex align-items-center justify-content-between gap-3">
                <div class="min-w-0">
                    <div class="stat-title pe-0">Tổng Ly Đã Bán</div>
                    <div class="stat-number">${not empty totalCupsSold ? totalCupsSold : 0} ly</div>
                </div>
                <div class="stat-icon-badge is-emerald" aria-hidden="true">
                    <i class="bi bi-cup-hot"></i>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card h-100 d-flex align-items-center justify-content-between gap-3">
                <div class="min-w-0">
                    <div class="stat-title pe-0">Món Bán Chạy #1</div>
                    <div class="stat-number"
                         style="font-size: 1.12rem; line-height: 1.3; white-space: normal; overflow-wrap: anywhere; word-break: break-word;">
                        ${not empty topDrinkName ? topDrinkName : 'Chưa có'}
                    </div>
                    <small class="text-muted fw-semibold d-block mt-1">
                        ${not empty topDrinkQty ? topDrinkQty : 0} ly
                    </small>
                </div>
                <div class="stat-icon-badge is-bronze" aria-hidden="true">
                    <i class="bi bi-award"></i>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card h-100 d-flex align-items-center justify-content-between gap-3">
                <div class="min-w-0">
                    <div class="stat-title pe-0">Lượt Đơn Khách Chọn</div>
                    <div class="stat-number">${not empty totalOrderSelections ? totalOrderSelections : 0} lượt đơn</div>
                </div>
                <div class="stat-icon-badge is-emerald" aria-hidden="true">
                    <i class="bi bi-bag-check"></i>
                </div>
            </div>
        </div>

        <div class="col-12 col-sm-6 col-xl-3">
            <div class="stat-card h-100 d-flex align-items-center justify-content-between gap-3">
                <div class="min-w-0">
                    <div class="stat-title pe-0">Doanh Thu Đồ Uống</div>
                    <div class="stat-number" style="font-size: 1.55rem;">
                        <fmt:formatNumber value="${not empty totalDrinkRevenue ? totalDrinkRevenue : 0}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                    </div>
                </div>
                <div class="stat-icon-badge is-bronze" aria-hidden="true">
                    <i class="bi bi-wallet2"></i>
                </div>
            </div>
        </div>
    </div>

    <!-- Hàng 2 Biểu Đồ Chart.js Song Song -->
    <div class="row g-4 mb-4">
        <!-- Trái: Top Đồ Uống Được Mua Nhiều Nhất -->
        <div class="col-12 col-lg-7">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container">
                    <h3 class="custom-card-title">Top Đồ Uống Được Mua Nhiều Nhất (Số ly)</h3>
                </div>
                <c:choose>
                    <c:when test="${not empty bestSellers}">
                        <div style="height: 300px; position: relative;">
                            <canvas id="topDrinksBarChart"></canvas>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state-box">
                            <i class="bi bi-bar-chart empty-state-icon" aria-hidden="true"></i>
                            <div>Chưa có dữ liệu đồ uống để vẽ biểu đồ trong khoảng thời gian này.</div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <!-- Phải: Tỷ Trọng Lượt Khách Chọn -->
        <div class="col-12 col-lg-5">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container">
                    <h3 class="custom-card-title">Tỷ Trọng Lượt Khách Chọn</h3>
                </div>
                <c:choose>
                    <c:when test="${not empty bestSellers}">
                        <div style="height: 300px; position: relative;">
                            <canvas id="drinkShareDoughnutChart"></canvas>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state-box">
                            <i class="bi bi-pie-chart empty-state-icon" aria-hidden="true"></i>
                            <div>Chưa có dữ liệu tỷ trọng lượt chọn.</div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Bảng Xếp Hạng Chi Tiết -->
    <div class="row">
        <div class="col-12">
            <div class="custom-card mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title">Bảng Xếp Hạng Đồ Uống Theo Lượt Mua &amp; Chọn</h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${bestSellers != null ? bestSellers.size() : 0} món
                    </span>
                </div>

                <div class="table-responsive">
                    <table class="table custom-table align-middle">
                        <thead>
                            <tr>
                                <th style="width: 85px;">Hạng</th>
                                <th>Tên Món &amp; Danh Mục</th>
                                <th class="text-end">Số Ly Đã Mua</th>
                                <th class="text-end">Lượt Đơn Khách Chọn</th>
                                <th class="text-end" style="width: 170px;">Tỷ Trọng</th>
                                <th class="text-end">Doanh Thu</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty bestSellers}">
                                    <c:forEach var="item" items="${bestSellers}">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${item.rank == 1}">
                                                        <span class="badge rounded-pill px-3 py-1 fw-bold" style="background-color: #fef3c7; color: #92400e; border: 1px solid #fde68a;">#1</span>
                                                    </c:when>
                                                    <c:when test="${item.rank == 2}">
                                                        <span class="badge rounded-pill px-3 py-1 fw-bold" style="background-color: #e5e7eb; color: #374151; border: 1px solid #d1d5db;">#2</span>
                                                    </c:when>
                                                    <c:when test="${item.rank == 3}">
                                                        <span class="badge rounded-pill px-3 py-1 fw-bold" style="background-color: rgba(181, 131, 90, 0.20); color: #7c4a21; border: 1px solid rgba(181, 131, 90, 0.40);">#3</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">#${item.rank}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex align-items-center gap-3">
                                                    <c:choose>
                                                        <c:when test="${not empty item.image}">
                                                            <c:set var="drinkImgUrl" value="${item.image}" />
                                                            <c:if test="${!item.image.startsWith('http') && !item.image.startsWith('data:') && !item.image.startsWith('/')}">
                                                                <c:set var="drinkImgUrl" value="${pageContext.request.contextPath}/admin/images/${item.image}" />
                                                            </c:if>
                                                            <img src="${drinkImgUrl}"
                                                                 alt="${item.name}"
                                                                 class="rounded-3 border flex-shrink-0"
                                                                 style="width: 44px; height: 44px; object-fit: cover;"
                                                                 onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${item.image}'; if(this.naturalWidth===0){this.src='https://images.unsplash.com/photo-1541167760496-1628856ab772?w=300';}">
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="rounded-3 border bg-light text-muted d-flex align-items-center justify-content-center flex-shrink-0" style="width: 44px; height: 44px;">
                                                                <i class="bi bi-cup-hot"></i>
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                    <div class="min-w-0">
                                                        <div class="fw-bold" style="color: var(--text-dark); white-space: normal; overflow-wrap: break-word;">${item.name}</div>
                                                        <small class="text-muted">${not empty item.category ? item.category : 'Đồ uống'}</small>
                                                    </div>
                                                </div>
                                            </td>
                                            <td class="text-end fw-bold" style="color: var(--text-dark);">
                                                ${item.soldQty} ly
                                            </td>
                                            <td class="text-end fw-semibold text-muted">
                                                ${item.orderCount} đơn
                                            </td>
                                            <td class="text-end">
                                                <div class="d-flex align-items-center justify-content-end gap-2">
                                                    <div class="progress flex-grow-1 d-none d-sm-flex" style="height: 6px; max-width: 76px; background-color: rgba(45, 26, 18, 0.08);">
                                                        <div class="progress-bar" role="progressbar" data-progress-width="${item.sharePercent}" style="width: 0%; background-color: var(--primary-color);" aria-valuenow="${item.sharePercent}" aria-valuemin="0" aria-valuemax="100"></div>
                                                    </div>
                                                    <span class="fw-semibold" style="color: var(--text-dark);">
                                                        <fmt:formatNumber value="${item.sharePercent}" maxFractionDigits="1" minFractionDigits="1" />%
                                                    </span>
                                                </div>
                                            </td>
                                            <td class="text-end fw-bold" style="color: var(--primary-color);">
                                                <fmt:formatNumber value="${item.revenue}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="6" class="p-0">
                                            <div class="empty-state-box">
                                                <i class="bi bi-inbox empty-state-icon" aria-hidden="true"></i>
                                                <p class="mb-3">Chưa có dữ liệu bán hàng phù hợp với bộ lọc hiện tại.</p>
                                                <a href="${pageContext.request.contextPath}/admin/drinks?view=bestsellers" class="btn btn-sm btn-brand-primary">
                                                    Xem tất cả thời gian
                                                </a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Dữ liệu JSON biểu đồ truyền an toàn qua thuộc tính data-* (tránh EL trong JS) -->
<div id="bestSellerChartPayload"
     class="d-none"
     data-labels='<c:out value="${not empty chartLabelsJson ? chartLabelsJson : \'[]\'}" />'
     data-qty='<c:out value="${not empty chartQtyJson ? chartQtyJson : \'[]\'}" />'
     data-orders='<c:out value="${not empty chartOrderCountJson ? chartOrderCountJson : \'[]\'}" />'
     data-share='<c:out value="${not empty chartShareJson ? chartShareJson : \'[]\'}" />'></div>

<!-- Chart.js CDN -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        // Gán độ rộng thanh tỷ trọng từ data-progress-width (tránh EL trong inline CSS)
        document.querySelectorAll('.progress-bar[data-progress-width]').forEach(function (bar) {
            const pct = parseFloat(bar.getAttribute('data-progress-width'));
            if (!isNaN(pct)) {
                bar.style.width = Math.min(100, Math.max(0, pct)) + '%';
            }
        });

        // Chống double-submit ở bộ lọc
        const filterForm = document.getElementById('bestSellersFilterForm');
        const filterBtn = document.getElementById('filterSubmitBtn');
        const filterText = document.getElementById('filterSubmitText');
        if (filterForm && filterBtn && filterText) {
            filterForm.addEventListener('submit', function () {
                filterBtn.disabled = true;
                filterText.textContent = 'Đang lọc...';
            });
        }

        function parseChartJson(raw) {
            if (!raw) return [];
            try {
                const parsed = JSON.parse(raw);
                return Array.isArray(parsed) ? parsed : [];
            } catch (e) {
                return [];
            }
        }

        const payloadEl = document.getElementById('bestSellerChartPayload');
        const chartLabels = parseChartJson(payloadEl ? payloadEl.getAttribute('data-labels') : '[]');
        const chartQty = parseChartJson(payloadEl ? payloadEl.getAttribute('data-qty') : '[]');
        const chartOrderCount = parseChartJson(payloadEl ? payloadEl.getAttribute('data-orders') : '[]');
        const chartShare = parseChartJson(payloadEl ? payloadEl.getAttribute('data-share') : '[]');

        if (typeof Chart === 'undefined' || !Array.isArray(chartLabels) || chartLabels.length === 0) {
            return;
        }

        const palette = [
            '#00704a',
            '#1e3932',
            '#b5835a',
            '#d4a373',
            '#6e625e',
            '#8c7a6b',
            '#2e7d67',
            '#a47148'
        ];
        const barColors = chartLabels.map(function (_, idx) {
            return palette[idx % palette.length];
        });

        // Tách tên đồ uống dài thành nhiều dòng gọn cho trục X biểu đồ cột
        function wrapChartLabel(label, maxLen = 14) {
            if (!label || typeof label !== 'string') return [''];
            const words = label.trim().split(/\s+/);
            const lines = [];
            let currentLine = '';

            words.forEach(function (word) {
                if (!currentLine) {
                    currentLine = word;
                } else if ((currentLine + ' ' + word).length <= maxLen) {
                    currentLine += ' ' + word;
                } else {
                    lines.push(currentLine);
                    currentLine = word;
                }
            });
            if (currentLine) {
                lines.push(currentLine);
            }
            return lines;
        }

        const wrappedBarLabels = chartLabels.map(function (lbl) {
            return wrapChartLabel(lbl, 14);
        });

        // 1. Bar Chart: Top đồ uống được mua nhiều nhất (Số ly)
        const barCanvas = document.getElementById('topDrinksBarChart');
        if (barCanvas) {
            new Chart(barCanvas.getContext('2d'), {
                type: 'bar',
                data: {
                    labels: wrappedBarLabels,
                    datasets: [{
                        label: 'Số ly đã bán',
                        data: chartQty,
                        backgroundColor: barColors,
                        borderRadius: 8,
                        maxBarThickness: 44
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            callbacks: {
                                title: function (items) {
                                    if (items && items.length > 0) {
                                        return chartLabels[items[0].dataIndex] || '';
                                    }
                                    return '';
                                },
                                label: function (ctx) {
                                    const orders = chartOrderCount[ctx.dataIndex] || 0;
                                    return ctx.parsed.y + ' ly (' + orders + ' lượt đơn)';
                                }
                            }
                        }
                    },
                    scales: {
                        x: {
                            grid: { display: false },
                            ticks: {
                                autoSkip: false,
                                maxRotation: 0,
                                minRotation: 0,
                                color: '#6e625e',
                                font: { family: "'Plus Jakarta Sans', sans-serif", size: 11, weight: '600' }
                            }
                        },
                        y: {
                            beginAtZero: true,
                            ticks: {
                                precision: 0,
                                color: '#6e625e',
                                font: { family: "'Plus Jakarta Sans', sans-serif", size: 12 }
                            },
                            grid: { color: 'rgba(45, 26, 18, 0.06)' }
                        }
                    }
                }
            });
        }

        // 2. Doughnut Chart: Tỷ trọng lượt khách chọn (Top 5 + Khác)
        const doughnutCanvas = document.getElementById('drinkShareDoughnutChart');
        if (doughnutCanvas && Array.isArray(chartShare) && chartShare.length > 0) {
            const isObj = typeof chartShare[0] === 'object' && chartShare[0] !== null;
            const dLabels = isObj ? chartShare.map(function (s) { return s.label; }) : chartLabels;
            const dData = isObj ? chartShare.map(function (s) { return s.pct; }) : chartShare;
            const dOrders = isObj ? chartShare.map(function (s) { return s.orders; }) : chartOrderCount;
            const dColors = dLabels.map(function (_, idx) { return palette[idx % palette.length]; });

            new Chart(doughnutCanvas.getContext('2d'), {
                type: 'doughnut',
                data: {
                    labels: dLabels,
                    datasets: [{
                        data: dData,
                        backgroundColor: dColors,
                        borderColor: '#ffffff',
                        borderWidth: 2
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '62%',
                    plugins: {
                        legend: {
                            position: 'right',
                            labels: {
                                boxWidth: 12,
                                boxHeight: 12,
                                usePointStyle: true,
                                pointStyle: 'circle',
                                padding: 14,
                                color: '#2d1a12',
                                font: { family: "'Plus Jakarta Sans', sans-serif", size: 12, weight: '600' }
                            }
                        },
                        tooltip: {
                            callbacks: {
                                label: function (ctx) {
                                    const orders = dOrders[ctx.dataIndex] || 0;
                                    return ctx.label + ': ' + ctx.parsed + '% (' + orders + ' đơn)';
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
