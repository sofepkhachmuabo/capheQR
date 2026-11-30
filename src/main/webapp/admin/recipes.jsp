<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/header.jsp" />

<div class="container-fluid px-0">
    <!-- Header -->
    <div class="row mb-4 align-items-center g-3">
        <div class="col-12 col-lg-8">
            <h2 class="page-header-title">Giao Diện Công Thức Nước &amp; Định Lượng Nguyên Liệu</h2>
            <p class="page-header-subtitle">Quản lý định lượng chuẩn cho 1 ly của từng món nước và bảng 19 nguyên liệu pha chế (refill &amp; cảnh báo).</p>
        </div>
        <div class="col-12 col-lg-4 text-lg-end d-flex flex-wrap justify-content-lg-end gap-2">
            <a href="#materialsSection" class="btn btn-brand-outline btn-sm" style="min-height: 44px; display: inline-flex; align-items: center;">
                <i class="bi bi-box-seam me-1" aria-hidden="true"></i>Bảng nguyên liệu (${materials != null ? materials.size() : 0})
            </a>
            <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-brand-primary btn-sm" style="min-height: 44px; display: inline-flex; align-items: center;">
                <i class="bi bi-cup-hot me-1" aria-hidden="true"></i>Thực đơn món
            </a>
        </div>
    </div>

    <!-- Thông báo -->
    <c:if test="${not empty sessionScope.recipeSuccess}">
        <div class="alert alert-success alert-dismissible fade show border-0 shadow-sm mb-4" role="alert" style="border-radius: 12px;">
            <i class="bi bi-check-circle-fill me-2" aria-hidden="true"></i>
            <c:out value="${sessionScope.recipeSuccess}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <% session.removeAttribute("recipeSuccess"); %>
    </c:if>
    <c:if test="${not empty sessionScope.recipeError}">
        <div class="alert alert-danger alert-dismissible fade show border-0 shadow-sm mb-4" role="alert" style="border-radius: 12px;">
            <i class="bi bi-exclamation-triangle-fill me-2" aria-hidden="true"></i>
            <c:out value="${sessionScope.recipeError}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <% session.removeAttribute("recipeError"); %>
    </c:if>

    <!-- Khu vực 1: Công thức định lượng cho 1 ly từng món -->
    <div class="row g-4 mb-4">
        <!-- Cột Trái: Danh sách món nước -->
        <div class="col-12 col-lg-5">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-cup-straw me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>Chọn Món Xem Công Thức
                    </h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${drinks != null ? drinks.size() : 0} món
                    </span>
                </div>

                <div class="mb-3">
                    <input type="text" id="recipeDrinkSearch" class="form-control form-control-sm"
                           placeholder="Tìm nhanh tên món nước..." oninput="filterRecipeDrinks()">
                </div>

                <div class="list-group list-group-flush" id="recipeDrinkList" style="max-height: 540px; overflow-y: auto;">
                    <c:forEach var="d" items="${drinks}">
                        <c:set var="dRecipes" value="${recipesByDrink[d.maSanPham]}" />
                        <a href="${pageContext.request.contextPath}/admin/recipes?drinkId=${d.maSanPham}"
                           class="list-group-item list-group-item-action rounded-3 mb-2 border recipe-drink-item ${d.maSanPham == selectedDrinkId ? 'active' : ''}"
                           data-name="<c:out value='${d.tenSanPham}' />"
                           style="${d.maSanPham == selectedDrinkId ? 'background-color: var(--primary-color); border-color: var(--primary-color); color: #fff;' : 'background-color: #fff;'}">
                            <div class="d-flex align-items-center justify-content-between gap-2">
                                <div class="d-flex align-items-center gap-2 min-w-0">
                                    <c:set var="recDrinkImg" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                                    <c:if test="${not empty d.hinhAnh}">
                                        <c:choose>
                                            <c:when test="${d.hinhAnh.startsWith('http') || d.hinhAnh.startsWith('data:') || d.hinhAnh.startsWith('/')}">
                                                <c:set var="recDrinkImg" value="${d.hinhAnh}" />
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="recDrinkImg" value="${pageContext.request.contextPath}/images/${d.hinhAnh}" />
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                    <img src="${recDrinkImg}"
                                         alt="<c:out value='${d.tenSanPham}' />"
                                         style="width: 44px; height: 44px; object-fit: cover; border-radius: 8px; flex-shrink: 0;"
                                         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                                    <div class="min-w-0">
                                        <div class="fw-bold text-truncate"><c:out value="${d.tenSanPham}" /></div>
                                        <small class="${d.maSanPham == selectedDrinkId ? 'text-white-50' : 'text-muted'}">
                                            <c:out value="${d.category.tenDanhMuc}" />
                                        </small>
                                    </div>
                                </div>
                                <span class="badge rounded-pill ${d.maSanPham == selectedDrinkId ? 'bg-white text-success' : 'bg-light text-dark border'}">
                                    ${dRecipes != null ? dRecipes.size() : 0} NL
                                </span>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- Cột Phải: Chi tiết định lượng cho 1 ly của món đang chọn -->
        <div class="col-12 col-lg-7">
            <c:set var="currentDrink" value="${null}" />
            <c:forEach var="d" items="${drinks}">
                <c:if test="${d.maSanPham == selectedDrinkId}">
                    <c:set var="currentDrink" value="${d}" />
                </c:if>
            </c:forEach>

            <div class="custom-card h-100 mb-0">
                <c:choose>
                    <c:when test="${not empty currentDrink}">
                        <div class="d-flex align-items-center gap-3 pb-3 mb-3 border-bottom">
                            <c:set var="curDrinkImg" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                            <c:if test="${not empty currentDrink.hinhAnh}">
                                <c:choose>
                                    <c:when test="${currentDrink.hinhAnh.startsWith('http') || currentDrink.hinhAnh.startsWith('data:') || currentDrink.hinhAnh.startsWith('/')}">
                                        <c:set var="curDrinkImg" value="${currentDrink.hinhAnh}" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="curDrinkImg" value="${pageContext.request.contextPath}/images/${currentDrink.hinhAnh}" />
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                            <img src="${curDrinkImg}"
                                 alt="<c:out value='${currentDrink.tenSanPham}' />"
                                 style="width: 72px; height: 72px; object-fit: cover; border-radius: 12px;"
                                 onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                            <div>
                                <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill mb-1">
                                    Định lượng chuẩn cho 1 ly
                                </span>
                                <h3 class="fw-bold mb-0" style="color: var(--text-dark);"><c:out value="${currentDrink.tenSanPham}" /></h3>
                                <small class="text-muted"><c:out value="${currentDrink.moTa}" /></small>
                            </div>
                        </div>

                        <!-- Form thêm / cập nhật nguyên liệu vào công thức món -->
                        <form action="${pageContext.request.contextPath}/admin/recipes" method="post"
                              class="row g-2 align-items-end p-3 rounded-3 mb-4"
                              style="background-color: var(--bg-canvas); border: 1px solid var(--border-hairline);"
                              onsubmit="lockSubmitBtn(this)">
                            <input type="hidden" name="action" value="save-recipe">
                            <input type="hidden" name="drinkId" value="${currentDrink.maSanPham}">
                            <div class="col-12 col-md-5">
                                <label for="recMatSelect" class="form-label small mb-1">Nguyên liệu <span class="text-danger">*</span></label>
                                <select id="recMatSelect" name="materialId" class="form-select form-select-sm" required>
                                    <option value="">-- Chọn nguyên liệu --</option>
                                    <c:forEach var="m" items="${materials}">
                                        <option value="${m.maNguyenLieu}"><c:out value="${m.tenNguyenLieu}" /> (<c:out value="${m.donViTinh}" />)</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-6 col-md-2">
                                <label for="recQtyInput" class="form-label small mb-1">Định lượng <span class="text-danger">*</span></label>
                                <input type="number" id="recQtyInput" name="dinhLuong" class="form-control form-control-sm"
                                       min="0.1" step="any" required placeholder="VD: 25">
                            </div>
                            <div class="col-6 col-md-3">
                                <label for="recNoteInput" class="form-label small mb-1">Ghi chú pha chế</label>
                                <input type="text" id="recNoteInput" name="ghiChu" class="form-control form-control-sm" maxlength="255" placeholder="Khuấy đều...">
                            </div>
                            <div class="col-12 col-md-2">
                                <button type="submit" class="btn btn-sm btn-brand-primary w-100" style="min-height: 40px;">
                                    <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Lưu
                                </button>
                            </div>
                        </form>

                        <c:set var="currentRecipes" value="${recipesByDrink[currentDrink.maSanPham]}" />
                        <div class="table-responsive">
                            <table class="table custom-table align-middle mb-0">
                                <thead>
                                    <tr>
                                        <th>Nguyên Liệu Thành Phần</th>
                                        <th class="text-end">Định Lượng / 1 Ly</th>
                                        <th>Ghi Chú</th>
                                        <th class="text-center" style="width: 70px;">Xóa</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${not empty currentRecipes}">
                                            <c:forEach var="r" items="${currentRecipes}">
                                                <tr>
                                                    <td class="fw-bold"><c:out value="${r.material.tenNguyenLieu}" /></td>
                                                    <td class="text-end fw-bold tabular-nums" style="color: var(--primary-color);">
                                                        <fmt:formatNumber value="${r.dinhLuong}" maxFractionDigits="2" /> <c:out value="${r.material.donViTinh}" />
                                                    </td>
                                                    <td class="text-muted small"><c:out value="${not empty r.ghiChu ? r.ghiChu : '—'}" /></td>
                                                    <td class="text-center">
                                                        <form action="${pageContext.request.contextPath}/admin/recipes" method="post" class="d-inline"
                                                              onsubmit="return confirm('Xóa nguyên liệu này khỏi công thức?');">
                                                            <input type="hidden" name="action" value="delete-recipe">
                                                            <input type="hidden" name="drinkId" value="${currentDrink.maSanPham}">
                                                            <input type="hidden" name="recipeId" value="${r.maCongThuc}">
                                                            <button type="submit" class="btn btn-sm btn-outline-danger" title="Xóa khỏi công thức">
                                                                <i class="bi bi-trash" aria-hidden="true"></i>
                                                            </button>
                                                        </form>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <tr>
                                                <td colspan="4" class="text-center py-4 text-muted">
                                                    Món này chưa có công thức định lượng. Hãy thêm nguyên liệu ở biểu mẫu phía trên!
                                                </td>
                                            </tr>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="empty-state-box">
                            <i class="bi bi-cup-hot empty-state-icon" aria-hidden="true"></i>
                            <p class="mb-0">Chưa có món nước nào để cấu hình công thức.</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Khu vực 2: Bảng Nguyên Liệu Pha Chế (Refill & Mức cảnh báo) -->
    <div id="materialsSection" class="row g-4">
        <div class="col-12 col-xl-8">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-clipboard2-data me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>Bảng Nguyên Liệu Chuẩn &amp; Định Mức Refill
                    </h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${materials != null ? materials.size() : 0} nguyên liệu
                    </span>
                </div>
                <div class="table-responsive">
                    <table class="table custom-table align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Tên Nguyên Liệu</th>
                                <th class="text-center">ĐVT</th>
                                <th class="text-end">Tồn Hiện Tại</th>
                                <th class="text-end">Tồn Khi Refill</th>
                                <th class="text-end">Mức Cảnh Báo</th>
                                <th class="text-center">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${materials}">
                                <tr>
                                    <td class="fw-bold"><c:out value="${m.tenNguyenLieu}" /></td>
                                    <td class="text-center"><span class="badge bg-light text-dark border"><c:out value="${m.donViTinh}" /></span></td>
                                    <td class="text-end fw-semibold tabular-nums" style="color: ${m.tonKhoHienTai <= m.mucCanhBao ? '#dc3545' : 'var(--primary-color)'};">
                                        <fmt:formatNumber value="${m.tonKhoHienTai}" maxFractionDigits="1" />
                                    </td>
                                    <td class="text-end tabular-nums"><fmt:formatNumber value="${m.tonKhoRefill}" maxFractionDigits="1" /></td>
                                    <td class="text-end text-muted tabular-nums"><fmt:formatNumber value="${m.mucCanhBao}" maxFractionDigits="1" /></td>
                                    <td class="text-center">
                                        <div class="d-inline-flex align-items-center gap-1">
                                            <form action="${pageContext.request.contextPath}/admin/recipes" method="post" class="d-inline" onsubmit="lockSubmitBtn(this)">
                                                <input type="hidden" name="action" value="refill-material">
                                                <input type="hidden" name="materialId" value="${m.maNguyenLieu}">
                                                <input type="hidden" name="drinkId" value="${selectedDrinkId}">
                                                <button type="submit" class="btn btn-sm btn-brand-primary" title="Refill về mức chuẩn">
                                                    <i class="bi bi-arrow-repeat" aria-hidden="true"></i> Refill
                                                </button>
                                            </form>
                                            <a href="${pageContext.request.contextPath}/admin/recipes?drinkId=${selectedDrinkId}&editMatId=${m.maNguyenLieu}#materialsSection"
                                               class="btn btn-sm btn-outline-warning" title="Sửa">
                                                <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-12 col-xl-4">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-plus-square me-2" style="color: var(--primary-color);" aria-hidden="true"></i>
                        ${not empty editingMaterial ? 'Cập Nhật Nguyên Liệu' : 'Thêm Nguyên Liệu'}
                    </h3>
                    <c:if test="${not empty editingMaterial}">
                        <a href="${pageContext.request.contextPath}/admin/recipes?drinkId=${selectedDrinkId}#materialsSection" class="btn btn-sm btn-brand-outline">Hủy</a>
                    </c:if>
                </div>

                <form action="${pageContext.request.contextPath}/admin/recipes" method="post" onsubmit="lockSubmitBtn(this)">
                    <input type="hidden" name="action" value="save-material">
                    <input type="hidden" name="drinkId" value="${selectedDrinkId}">
                    <c:if test="${not empty editingMaterial}">
                        <input type="hidden" name="materialId" value="${editingMaterial.maNguyenLieu}">
                    </c:if>

                    <div class="mb-3">
                        <label for="matNameInput" class="form-label">Tên nguyên liệu <span class="text-danger">*</span></label>
                        <input type="text" id="matNameInput" name="tenNguyenLieu" class="form-control" maxlength="120" required
                               value="<c:out value='${editingMaterial.tenNguyenLieu}' />" placeholder="VD: Bột cà phê rang xay">
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label for="matUnitInput" class="form-label">Đơn vị tính <span class="text-danger">*</span></label>
                            <input type="text" id="matUnitInput" name="donViTinh" class="form-control" maxlength="30" required
                                   value="<c:out value='${editingMaterial.donViTinh}' />" placeholder="Gram, ml, Hộp...">
                        </div>
                        <div class="col-6">
                            <label for="matCurInput" class="form-label">Tồn hiện tại</label>
                            <input type="number" id="matCurInput" name="tonKhoHienTai" class="form-control" min="0" step="any"
                                   value="${not empty editingMaterial ? editingMaterial.tonKhoHienTai : ''}" placeholder="Bằng refill">
                        </div>
                    </div>

                    <div class="row g-2 mb-4">
                        <div class="col-6">
                            <label for="matRefillInput" class="form-label">Tồn kho khi refill <span class="text-danger">*</span></label>
                            <input type="number" id="matRefillInput" name="tonKhoRefill" class="form-control" min="0" step="any" required
                                   value="${not empty editingMaterial ? editingMaterial.tonKhoRefill : 1000}">
                        </div>
                        <div class="col-6">
                            <label for="matWarnInput" class="form-label">Mức cảnh báo <span class="text-danger">*</span></label>
                            <input type="number" id="matWarnInput" name="mucCanhBao" class="form-control" min="0" step="any" required
                                   value="${not empty editingMaterial ? editingMaterial.mucCanhBao : 200}">
                        </div>
                    </div>

                    <button type="submit" class="btn btn-brand-primary w-100" style="min-height: 44px;">
                        <i class="bi bi-save me-1" aria-hidden="true"></i>
                        ${not empty editingMaterial ? 'Lưu Nguyên Liệu' : 'Thêm Nguyên Liệu Mới'}
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    function filterRecipeDrinks() {
        const q = (document.getElementById('recipeDrinkSearch')?.value || '').trim().toLowerCase();
        document.querySelectorAll('.recipe-drink-item').forEach(function (el) {
            const name = (el.getAttribute('data-name') || '').toLowerCase();
            el.style.display = (!q || name.indexOf(q) !== -1) ? '' : 'none';
        });
    }

    function lockSubmitBtn(form) {
        const btn = form.querySelector('button[type="submit"]');
        if (btn) {
            btn.disabled = true;
            btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>Đang lưu...';
        }
    }
</script>

<jsp:include page="common/footer.jsp" />
