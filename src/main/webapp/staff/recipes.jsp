<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/staff-header.jsp" />

<div class="container-fluid px-0">
    <!-- Header -->
    <div class="row mb-4 align-items-center g-3">
        <div class="col-12 col-lg-7">
            <h1 class="fw-bold mb-1" style="font-size: 1.75rem; color: var(--text-dark);">
                <i class="bi bi-journal-text me-2" style="color: var(--primary-color);" aria-hidden="true"></i>Công Thức Pha Chế Chuẩn (1 Ly)
            </h1>
            <p class="mb-0" style="color: var(--text-muted);">
                Tra cứu nhanh bảng định lượng nguyên liệu pha chế 1 ly cho nhân viên quầy. Chọn danh mục hoặc gõ tên món để tìm.
            </p>
        </div>
        <div class="col-12 col-lg-5 d-flex flex-wrap justify-content-lg-end gap-2">
            <a href="${pageContext.request.contextPath}/staff/combos" class="btn btn-brand-outline d-inline-flex align-items-center" style="min-height: 44px;">
                <i class="bi bi-collection me-1" aria-hidden="true"></i>Quản Lý Combo
            </a>
            <button type="button" class="btn btn-brand-primary d-inline-flex align-items-center" onclick="window.print()" style="min-height: 44px;">
                <i class="bi bi-printer me-1" aria-hidden="true"></i>In Bảng Công Thức
            </button>
        </div>
    </div>

    <!-- Thanh tìm kiếm & lọc danh mục -->
    <div class="custom-card mb-4">
        <div class="row g-3 align-items-center">
            <div class="col-12 col-md-5">
                <label for="recipeSearchInput" class="visually-hidden">Tìm món đồ uống</label>
                <div class="input-group">
                    <span class="input-group-text bg-white border-end-0">
                        <i class="bi bi-search text-muted" aria-hidden="true"></i>
                    </span>
                    <input type="search" id="recipeSearchInput" class="form-control border-start-0"
                           placeholder="Tìm tên món hoặc nguyên liệu (VD: Matcha, Sữa chua...)"
                           style="min-height: 44px;"
                           oninput="filterStaffRecipes()">
                </div>
            </div>
            <div class="col-12 col-md-7">
                <div class="d-flex flex-wrap gap-2" role="group" aria-label="Lọc công thức theo nhóm đồ uống">
                    <button type="button" class="btn btn-sm rounded-pill px-3 recipe-cat-pill active"
                            data-cat="all" onclick="selectRecipeCat('all', this)"
                            style="min-height: 40px; border: 1px solid var(--primary-color); background-color: var(--primary-color); color: #fff;">
                        Tất cả (${drinks != null ? drinks.size() : 0})
                    </button>
                    <c:set var="seenCats" value="|" />
                    <c:forEach var="d" items="${drinks}">
                        <c:if test="${not empty d.category}">
                            <c:set var="catToken" value="|${d.category.tenDanhMuc}|" />
                            <c:if test="${!seenCats.contains(catToken)}">
                                <c:set var="seenCats" value="${seenCats}${d.category.tenDanhMuc}|" />
                                <button type="button" class="btn btn-sm rounded-pill px-3 recipe-cat-pill bg-white"
                                        data-cat="<c:out value='${d.category.tenDanhMuc}' />"
                                        onclick="selectRecipeCat(this.getAttribute('data-cat'), this)"
                                        style="min-height: 40px; border: 1px solid var(--border-hairline); color: var(--text-dark);">
                                    <c:out value="${d.category.tenDanhMuc}" />
                                </button>
                            </c:if>
                        </c:if>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>

    <!-- Danh sách card công thức nước -->
    <c:choose>
        <c:when test="${empty drinks}">
            <div class="custom-card text-center py-5">
                <i class="bi bi-cup-hot fs-1 text-muted d-block mb-3" aria-hidden="true"></i>
                <h5 class="fw-bold mb-1">Chưa có món nước nào để hiển thị công thức</h5>
                <p class="text-muted mb-3">Vui lòng liên hệ Quản trị viên bổ sung món nước và định lượng.</p>
                <a href="${pageContext.request.contextPath}/staff/orders" class="btn btn-brand-outline" style="min-height: 44px;">
                    Quay về Đơn Hàng
                </a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4" id="staffRecipesGrid">
                <c:forEach var="drink" items="${drinks}">
                    <c:set var="drinkRecipes" value="${recipesByDrink[drink.maSanPham]}" />
                    <c:set var="catName" value="${not empty drink.category ? drink.category.tenDanhMuc : 'Khác'}" />
                    <div class="col-12 col-md-6 col-xl-4 staff-recipe-item"
                         data-name="<c:out value='${drink.tenSanPham}' />"
                         data-cat="<c:out value='${catName}' />"
                         data-materials="<c:forEach var='r' items='${drinkRecipes}'><c:out value='${r.material.tenNguyenLieu}' /> </c:forEach>">
                        <div class="custom-card h-100 mb-0 d-flex flex-column">
                            <!-- Header món -->
                            <div class="d-flex align-items-center gap-3 pb-3 mb-3 border-bottom">
                                <c:set var="imgSrc" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                                <c:if test="${not empty drink.hinhAnh}">
                                    <c:choose>
                                        <c:when test="${drink.hinhAnh.startsWith('http') || drink.hinhAnh.startsWith('data:') || drink.hinhAnh.startsWith('/')}">
                                            <c:set var="imgSrc" value="${drink.hinhAnh}" />
                                        </c:when>
                                        <c:otherwise>
                                            <c:set var="imgSrc" value="${pageContext.request.contextPath}/images/${drink.hinhAnh}" />
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                                <img src="${imgSrc}"
                                     alt="<c:out value='${drink.tenSanPham}' />"
                                     class="rounded-3 border flex-shrink-0"
                                     style="width: 68px; height: 68px; object-fit: cover;"
                                     onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                                <div class="flex-grow-1 overflow-hidden">
                                    <div class="d-flex align-items-center justify-content-between gap-2 mb-1">
                                        <span class="badge rounded-pill px-2 py-1" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline); font-size: 0.72rem;">
                                            <c:out value="${catName}" />
                                        </span>
                                        <span class="fw-bold small tabular-nums" style="color: var(--primary-color);">
                                            <fmt:formatNumber value="${drink.giaCoBan}" type="number" maxFractionDigits="0" />đ
                                        </span>
                                    </div>
                                    <h5 class="fw-bold mb-0 text-truncate" style="color: var(--text-dark);" title="<c:out value='${drink.tenSanPham}' />">
                                        <c:out value="${drink.tenSanPham}" />
                                    </h5>
                                    <small class="text-muted">Định lượng chuẩn cho <strong>1 ly</strong></small>
                                </div>
                            </div>

                            <!-- Bảng định lượng thành phần -->
                            <div class="flex-grow-1">
                                <c:choose>
                                    <c:when test="${not empty drinkRecipes}">
                                        <div class="table-responsive">
                                            <table class="table table-sm align-middle mb-0">
                                                <thead style="background-color: var(--bg-canvas);">
                                                    <tr class="small text-muted">
                                                        <th>Nguyên liệu</th>
                                                        <th class="text-end">Định lượng</th>
                                                        <th class="text-center">Đơn vị</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="r" items="${drinkRecipes}">
                                                        <tr>
                                                            <td>
                                                                <span class="fw-semibold" style="color: var(--text-dark);">
                                                                    <c:out value="${r.material.tenNguyenLieu}" />
                                                                </span>
                                                                <c:if test="${not empty r.ghiChu}">
                                                                    <small class="d-block text-muted" style="font-size: 0.75rem;">
                                                                        <c:out value="${r.ghiChu}" />
                                                                    </small>
                                                                </c:if>
                                                            </td>
                                                            <td class="text-end fw-bold tabular-nums" style="color: var(--primary-color);">
                                                                <fmt:formatNumber value="${r.dinhLuong}" type="number" maxFractionDigits="1" />
                                                            </td>
                                                            <td class="text-center">
                                                                <span class="badge bg-light text-dark border rounded-pill">
                                                                    <c:out value="${r.material.donViTinh}" />
                                                                </span>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-center py-4 text-muted bg-light rounded-3 border">
                                            <i class="bi bi-journal-x fs-4 d-block mb-1" aria-hidden="true"></i>
                                            <small>Món này chưa được thiết lập bảng công thức nguyên liệu.</small>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <!-- Trạng thái rỗng khi tìm kiếm -->
            <div id="recipesEmptyFilterState" class="custom-card text-center py-5 d-none mt-4">
                <i class="bi bi-search fs-1 text-muted d-block mb-2" aria-hidden="true"></i>
                <h5 class="fw-bold mb-1">Không tìm thấy công thức phù hợp</h5>
                <p class="text-muted mb-3">Thử từ khóa khác hoặc đặt lại bộ lọc để xem toàn bộ công thức pha chế.</p>
                <button type="button" class="btn btn-brand-outline" onclick="resetRecipeFilter()" style="min-height: 44px;">
                    Xem tất cả công thức
                </button>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<script>
    let currentRecipeCat = 'all';

    function selectRecipeCat(cat, btnEl) {
        currentRecipeCat = cat || 'all';
        document.querySelectorAll('.recipe-cat-pill').forEach(function (btn) {
            btn.classList.remove('active');
            btn.style.backgroundColor = '#fff';
            btn.style.color = 'var(--text-dark)';
            btn.style.borderColor = 'var(--border-hairline)';
        });
        if (btnEl) {
            btnEl.classList.add('active');
            btnEl.style.backgroundColor = 'var(--primary-color)';
            btnEl.style.color = '#fff';
            btnEl.style.borderColor = 'var(--primary-color)';
        }
        filterStaffRecipes();
    }

    function filterStaffRecipes() {
        const q = (document.getElementById('recipeSearchInput')?.value || '').trim().toLowerCase();
        const items = document.querySelectorAll('.staff-recipe-item');
        let visible = 0;

        items.forEach(function (item) {
            const name = (item.getAttribute('data-name') || '').toLowerCase();
            const cat = item.getAttribute('data-cat') || '';
            const materials = (item.getAttribute('data-materials') || '').toLowerCase();

            const matchCat = currentRecipeCat === 'all' || cat === currentRecipeCat;
            const matchText = !q || name.includes(q) || materials.includes(q);

            if (matchCat && matchText) {
                item.classList.remove('d-none');
                visible++;
            } else {
                item.classList.add('d-none');
            }
        });

        const emptyBox = document.getElementById('recipesEmptyFilterState');
        if (emptyBox) {
            emptyBox.classList.toggle('d-none', visible > 0);
        }
    }

    function resetRecipeFilter() {
        const searchEl = document.getElementById('recipeSearchInput');
        if (searchEl) searchEl.value = '';
        const allBtn = document.querySelector('.recipe-cat-pill[data-cat="all"]');
        selectRecipeCat('all', allBtn);
    }
</script>

<jsp:include page="common/staff-footer.jsp" />
