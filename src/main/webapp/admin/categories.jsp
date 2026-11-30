<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/header.jsp" />

<div class="container-fluid px-0">
    <!-- Header -->
    <div class="row mb-4 align-items-center g-3">
        <div class="col-12 col-xl-7">
            <h2 class="page-header-title">Danh Mục, Combo &amp; Nước Theo Mùa</h2>
            <p class="page-header-subtitle">Quản lý danh mục sản phẩm, tự tạo gói Combo ưu đãi và chọn món/combo đưa lên mục Theo Mùa / Event trên thực đơn.</p>
        </div>
        <div class="col-12 col-xl-5 text-xl-end d-flex flex-wrap justify-content-xl-end gap-2">
            <a href="#categorySection" class="btn btn-brand-outline btn-sm" style="min-height: 44px; display: inline-flex; align-items: center;">
                <i class="bi bi-tags me-1" aria-hidden="true"></i>Danh mục
            </a>
            <a href="#comboSection" class="btn btn-brand-outline btn-sm" style="min-height: 44px; display: inline-flex; align-items: center;">
                <i class="bi bi-collection me-1" aria-hidden="true"></i>Tạo Combo
            </a>
            <a href="#seasonalSection" class="btn btn-brand-primary btn-sm" style="min-height: 44px; display: inline-flex; align-items: center;">
                <i class="bi bi-stars me-1" aria-hidden="true"></i>Chọn Theo Mùa
            </a>
        </div>
    </div>

    <!-- Thông báo thao tác -->
    <c:if test="${not empty sessionScope.categorySuccess}">
        <div class="alert alert-success alert-dismissible fade show border-0 shadow-sm mb-4" role="alert" style="border-radius: 12px;">
            <i class="bi bi-check-circle-fill me-2" aria-hidden="true"></i>
            <c:out value="${sessionScope.categorySuccess}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <% session.removeAttribute("categorySuccess"); %>
    </c:if>
    <c:if test="${not empty sessionScope.categoryError}">
        <div class="alert alert-danger alert-dismissible fade show border-0 shadow-sm mb-4" role="alert" style="border-radius: 12px;">
            <i class="bi bi-exclamation-triangle-fill me-2" aria-hidden="true"></i>
            <c:out value="${sessionScope.categoryError}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <% session.removeAttribute("categoryError"); %>
    </c:if>

    <!-- ====================================================================== -->
    <!-- PHẦN 1: QUẢN LÝ DANH MỤC SẢN PHẨM (THÊM / SỬA / XÓA)                   -->
    <!-- ====================================================================== -->
    <div id="categorySection" class="row g-4 mb-4">
        <div class="col-12 col-lg-7">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-tags-fill me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>Danh Sách Danh Mục Sản Phẩm
                    </h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${categories != null ? categories.size() : 0} danh mục
                    </span>
                </div>

                <div class="table-responsive">
                    <table class="table custom-table align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Tên Danh Mục</th>
                                <th class="text-center">Phân Loại</th>
                                <th class="text-center">Thứ Tự</th>
                                <th class="text-center">Số Món</th>
                                <th class="text-end" style="min-width: 115px;">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty categories}">
                                    <c:forEach var="cat" items="${categories}">
                                        <c:set var="itemCount" value="${drinkCountByCategory[cat.maDanhMuc] != null ? drinkCountByCategory[cat.maDanhMuc] : 0}" />
                                        <tr>
                                            <td>
                                                <div class="fw-bold" style="color: var(--text-dark);"><c:out value="${cat.tenDanhMuc}" /></div>
                                                <small class="text-muted"><c:out value="${not empty cat.moTa ? cat.moTa : '—'}" /></small>
                                            </td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${cat.loaiDanhMuc == 'Combo'}">
                                                        <span class="badge-status status-dangchebien">Combo</span>
                                                    </c:when>
                                                    <c:when test="${cat.loaiDanhMuc == 'TheoMua'}">
                                                        <span class="badge-status status-chothanhtoan">Theo mùa</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-light text-dark border rounded-pill px-2 py-1">Thường</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center tabular-nums fw-semibold">${cat.thuTu}</td>
                                            <td class="text-center">
                                                <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: rgba(0, 112, 74, 0.12); color: var(--primary-color);">
                                                    ${itemCount} món
                                                </span>
                                            </td>
                                            <td class="text-end">
                                                <a href="${pageContext.request.contextPath}/admin/drinks?view=categories&editCatId=${cat.maDanhMuc}"
                                                   class="btn btn-sm btn-outline-warning action-btn" title="Sửa danh mục">
                                                    <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                </a>
                                                <button type="button"
                                                        class="btn btn-sm btn-outline-danger action-btn"
                                                        title="Xóa danh mục"
                                                        data-id="${cat.maDanhMuc}"
                                                        data-name="<c:out value='${cat.tenDanhMuc}' />"
                                                        onclick="openDeleteCategoryModal(this)">
                                                    <i class="bi bi-trash" aria-hidden="true"></i>
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="5" class="text-center py-4 text-muted">Chưa có danh mục nào. Hãy tạo danh mục ở khung bên cạnh!</td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-12 col-lg-5">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-plus-circle-fill me-2" style="color: var(--primary-color);" aria-hidden="true"></i>
                        ${not empty editingCategory ? 'Cập Nhật Danh Mục' : 'Thêm Danh Mục Mới'}
                    </h3>
                    <c:if test="${not empty editingCategory}">
                        <a href="${pageContext.request.contextPath}/admin/drinks?view=categories" class="btn btn-sm btn-brand-outline">Hủy sửa</a>
                    </c:if>
                </div>

                <form action="${pageContext.request.contextPath}/admin/drinks" method="post" onsubmit="lockSubmitBtn(this)">
                    <input type="hidden" name="action" value="save-category">
                    <c:if test="${not empty editingCategory}">
                        <input type="hidden" name="categoryId" value="${editingCategory.maDanhMuc}">
                    </c:if>

                    <div class="mb-3">
                        <label for="catNameInput" class="form-label">Tên danh mục <span class="text-danger">*</span></label>
                        <input type="text" id="catNameInput" name="tenDanhMuc" class="form-control" maxlength="100" required
                               value="<c:out value='${editingCategory.tenDanhMuc}' />"
                               placeholder="VD: Cà Phê, Trà Sữa, Combo Event...">
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-7">
                            <label for="catTypeSelect" class="form-label">Loại danh mục</label>
                            <select id="catTypeSelect" name="loaiDanhMuc" class="form-select">
                                <option value="Thuong" ${empty editingCategory || editingCategory.loaiDanhMuc == 'Thuong' ? 'selected' : ''}>Nhóm món thường</option>
                                <option value="Combo" ${editingCategory.loaiDanhMuc == 'Combo' ? 'selected' : ''}>Nhóm Combo ưu đãi</option>
                                <option value="TheoMua" ${editingCategory.loaiDanhMuc == 'TheoMua' ? 'selected' : ''}>Nhóm Theo Mùa / Event</option>
                            </select>
                        </div>
                        <div class="col-5">
                            <label for="catOrderInput" class="form-label">Thứ tự</label>
                            <input type="number" id="catOrderInput" name="thuTu" class="form-control" min="0"
                                   value="${not empty editingCategory ? editingCategory.thuTu : 0}">
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="catDescInput" class="form-label">Mô tả danh mục</label>
                        <input type="text" id="catDescInput" name="moTa" class="form-control" maxlength="255"
                               value="<c:out value='${editingCategory.moTa}' />"
                               placeholder="Mô tả ngắn hiển thị cho quản trị...">
                    </div>

                    <button type="submit" class="btn btn-brand-primary w-100" style="min-height: 44px;">
                        <i class="bi bi-save me-1" aria-hidden="true"></i>
                        ${not empty editingCategory ? 'Lưu Cập Nhật Danh Mục' : 'Thêm Danh Mục Sản Phẩm'}
                    </button>
                </form>
            </div>
        </div>
    </div>

    <!-- ====================================================================== -->
    <!-- PHẦN 2: TẠO & QUẢN LÝ COMBO NGAY TRONG MỤC DANH MỤC (KHÔNG TÁCH RIÊNG) -->
    <!-- ====================================================================== -->
    <div id="comboSection" class="row g-4 mb-4">
        <div class="col-12 col-xl-6">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-collection-fill me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>
                        ${not empty editingCombo ? 'Chỉnh Sửa Combo Đồ Uống' : 'Tạo Gói Combo Mới'}
                    </h3>
                    <c:if test="${not empty editingCombo}">
                        <a href="${pageContext.request.contextPath}/admin/drinks?view=categories#comboSection" class="btn btn-sm btn-brand-outline">Tạo combo khác</a>
                    </c:if>
                </div>

                <form action="${pageContext.request.contextPath}/admin/drinks" method="post" onsubmit="return validateAndLockComboForm(this)">
                    <input type="hidden" name="action" value="save-combo">
                    <c:if test="${not empty editingCombo}">
                        <input type="hidden" name="comboId" value="${editingCombo.maSanPham}">
                    </c:if>

                    <div class="row g-3 mb-3">
                        <div class="col-12 col-md-7">
                            <label for="comboNameInput" class="form-label">Tên Combo <span class="text-danger">*</span></label>
                            <input type="text" id="comboNameInput" name="tenSanPham" class="form-control" maxlength="100" required
                                   value="<c:out value='${editingCombo.tenSanPham}' />"
                                   placeholder="VD: Combo Đôi Chill, Combo Nhóm 4 Ly...">
                        </div>
                        <div class="col-12 col-md-5">
                            <label for="comboCatSelect" class="form-label">Thuộc Danh Mục <span class="text-danger">*</span></label>
                            <select id="comboCatSelect" name="maDanhMuc" class="form-select" required>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.maDanhMuc}"
                                            ${(not empty editingCombo && editingCombo.category.maDanhMuc == cat.maDanhMuc) || (empty editingCombo && cat.loaiDanhMuc == 'Combo') ? 'selected' : ''}>
                                        <c:out value="${cat.tenDanhMuc}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <!-- Chọn các món thành phần trong combo -->
                    <div class="mb-3">
                        <span class="form-label d-block">Chọn các món nước trong Combo &amp; Số lượng <span class="text-danger">*</span></span>
                        <div class="p-2 rounded-3 border bg-light" style="max-height: 230px; overflow-y: auto;">
                            <c:forEach var="sd" items="${singleDrinks}">
                                <c:set var="checkedQty" value="${editingComboQtyMap[sd.maSanPham]}" />
                                <c:set var="isChecked" value="${not empty checkedQty && checkedQty > 0}" />
                                <div class="d-flex align-items-center justify-content-between gap-2 p-2 mb-1 bg-white rounded border combo-child-row">
                                    <div class="form-check m-0 flex-grow-1">
                                        <input class="form-check-input combo-child-check"
                                               type="checkbox"
                                               id="comboChild_${sd.maSanPham}"
                                               data-price="${sd.giaCoBan}"
                                               data-drink-id="${sd.maSanPham}"
                                               ${isChecked ? 'checked' : ''}
                                               onchange="toggleComboChildQty(this)">
                                        <label class="form-check-label fw-semibold small" for="comboChild_${sd.maSanPham}">
                                            <c:out value="${sd.tenSanPham}" />
                                            <span class="text-muted fw-normal">
                                                (<fmt:formatNumber value="${sd.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0" />)
                                            </span>
                                        </label>
                                    </div>
                                    <input type="hidden" name="childDrinkId" value="${sd.maSanPham}">
                                    <input type="number"
                                           name="childQty"
                                           id="comboQty_${sd.maSanPham}"
                                           class="form-control form-control-sm text-center combo-child-qty"
                                           style="width: 72px;"
                                           min="0"
                                           max="20"
                                           value="${isChecked ? checkedQty : 0}"
                                           ${isChecked ? '' : 'readonly'}
                                           oninput="recalcComboPricing()">
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="row g-3 mb-3 align-items-end">
                        <div class="col-6 col-md-4">
                            <span class="small text-muted d-block">Tổng giá gốc:</span>
                            <strong id="comboOriginalSumText" class="fs-5 text-secondary tabular-nums">0đ</strong>
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="comboPriceInput" class="form-label mb-1">Giá bán Combo (đ) <span class="text-danger">*</span></label>
                            <input type="number" id="comboPriceInput" name="giaCoBan" class="form-control fw-bold text-success"
                                   min="0" step="1000" required
                                   value="${not empty editingCombo ? String.format('%.0f', editingCombo.giaCoBan) : ''}"
                                   placeholder="VD: 55000"
                                   oninput="recalcComboPricing()">
                        </div>
                        <div class="col-12 col-md-4">
                            <span class="small text-muted d-block">Mức tiết kiệm:</span>
                            <strong id="comboSavingText" class="small text-danger">0đ</strong>
                        </div>
                    </div>

                    <div class="row g-3 mb-3 align-items-start">
                        <div class="col-12 col-md-7">
                            <label for="comboImageInput" class="form-label">Ảnh Combo (chỉ .PNG, .JPG, lưu Base64 lên DB chung)</label>
                            <div class="d-flex align-items-center gap-2 mb-2">
                                <c:set var="comboPrev" value="${pageContext.request.contextPath}/images/combo-uong-chill.jpg" />
                                <c:if test="${not empty editingCombo.hinhAnh}">
                                    <c:choose>
                                        <c:when test="${editingCombo.hinhAnh.startsWith('http') || editingCombo.hinhAnh.startsWith('data:') || editingCombo.hinhAnh.startsWith('/')}">
                                            <c:set var="comboPrev" value="${editingCombo.hinhAnh}" />
                                        </c:when>
                                        <c:otherwise>
                                            <c:set var="comboPrev" value="${pageContext.request.contextPath}/images/${editingCombo.hinhAnh}" />
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                                <img id="comboImagePreview" src="${comboPrev}" alt="Xem trước ảnh combo"
                                     class="rounded border flex-shrink-0" style="width: 44px; height: 44px; object-fit: cover;"
                                     onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/combo-uong-chill.jpg';">
                                <input type="file" id="comboImageFileInput" accept=".png,.jpg,.jpeg,image/png,image/jpeg"
                                       class="form-control form-control-sm" aria-label="Tải ảnh combo PNG hoặc JPG"
                                       onchange="CowImageValidator.handleFileUpload(this, {targetInputId:'comboImageInput', previewImgId:'comboImagePreview', errorBoxId:'comboImageError', fallbackSrc:'${pageContext.request.contextPath}/images/combo-uong-chill.jpg', contextPath:'${pageContext.request.contextPath}', maxDim:560})">
                            </div>
                            <input type="text" id="comboImageInput" name="hinhAnh" class="form-control form-control-sm"
                                   value="<c:out value='${not empty editingCombo ? editingCombo.hinhAnh : "combo-uong-chill.jpg"}' />"
                                   placeholder="VD: Base64 data:image/... hoặc URL .png/.jpg"
                                   oninput="CowImageValidator.updatePreviewImage(document.getElementById('comboImagePreview'), this.value, '${pageContext.request.contextPath}/images/combo-uong-chill.jpg', '${pageContext.request.contextPath}'); CowImageValidator.validateTextInput('comboImageInput', 'comboImageError')">
                            <div id="comboImageError" class="alert alert-danger py-2 px-3 small mt-2 mb-0 d-none" role="alert"></div>
                        </div>
                        <div class="col-12 col-md-5">
                            <label for="comboStatusSelect" class="form-label">Trạng thái</label>
                            <select id="comboStatusSelect" name="trangThai" class="form-select form-select-sm">
                                <option value="DangBan" ${empty editingCombo || editingCombo.trangThai == 'DangBan' ? 'selected' : ''}>Đang bán</option>
                                <option value="NgungBan" ${editingCombo.trangThai == 'NgungBan' ? 'selected' : ''}>Ngừng bán</option>
                            </select>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="comboDescInput" class="form-label">Mô tả ưu đãi Combo</label>
                        <input type="text" id="comboDescInput" name="moTa" class="form-control form-control-sm"
                               value="<c:out value='${editingCombo.moTa}' />"
                               placeholder="VD: Tiết kiệm 9.000đ cho 2 ly nước...">
                    </div>

                    <div class="p-3 rounded-3 mb-3" style="background-color: var(--bg-canvas); border: 1px solid var(--border-hairline);">
                        <div class="form-check form-switch mb-2">
                            <input class="form-check-input" type="checkbox" id="comboSeasonalCheck" name="noiBatTheoMua" value="true"
                                   ${editingCombo.noiBatTheoMua ? 'checked' : ''}>
                            <label class="form-check-label fw-semibold" for="comboSeasonalCheck">
                                Đưa ngay Combo này lên mục Nước Theo Mùa / Sự Kiện
                            </label>
                        </div>
                        <div class="row g-2">
                            <div class="col-8">
                                <input type="text" name="nhanSuKien" class="form-control form-control-sm" maxlength="60"
                                       value="<c:out value='${editingCombo.nhanSuKien}' />"
                                       placeholder="Nhãn sự kiện (VD: Combo Noel, Hot Event)">
                            </div>
                            <div class="col-4">
                                <input type="number" name="thuTuTheoMua" class="form-control form-control-sm" min="0"
                                       value="${not empty editingCombo ? editingCombo.thuTuTheoMua : 1}" placeholder="Thứ tự">
                            </div>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-brand-primary w-100" style="min-height: 44px;">
                        <i class="bi bi-check2-circle me-1" aria-hidden="true"></i>
                        ${not empty editingCombo ? 'Lưu Cập Nhật Combo' : 'Tạo Combo & Đưa Lên Thực Đơn'}
                    </button>
                </form>
            </div>
        </div>

        <div class="col-12 col-xl-6">
            <div class="custom-card h-100 mb-0">
                <div class="card-title-container flex-wrap gap-2">
                    <h3 class="custom-card-title mb-0">
                        <i class="bi bi-bag-heart-fill me-2" style="color: var(--primary-color);" aria-hidden="true"></i>Danh Sách Combo Hiện Có
                    </h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${combos != null ? combos.size() : 0} combo
                    </span>
                </div>

                <div class="table-responsive">
                    <table class="table custom-table align-middle mb-0">
                        <thead>
                            <tr>
                                <th>Combo</th>
                                <th>Thành Phần Món</th>
                                <th class="text-end">Giá Bán</th>
                                <th class="text-center">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty combos}">
                                    <c:forEach var="cb" items="${combos}">
                                        <tr>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <c:set var="cbImgSrc" value="${pageContext.request.contextPath}/images/combo-uong-chill.jpg" />
                                                    <c:if test="${not empty cb.hinhAnh}">
                                                        <c:choose>
                                                            <c:when test="${cb.hinhAnh.startsWith('http') || cb.hinhAnh.startsWith('data:') || cb.hinhAnh.startsWith('/')}">
                                                                <c:set var="cbImgSrc" value="${cb.hinhAnh}" />
                                                            </c:when>
                                                            <c:otherwise>
                                                                <c:set var="cbImgSrc" value="${pageContext.request.contextPath}/images/${cb.hinhAnh}" />
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </c:if>
                                                    <img src="${cbImgSrc}"
                                                         alt="<c:out value='${cb.tenSanPham}' />"
                                                         style="width: 48px; height: 48px; object-fit: cover; border-radius: 10px;"
                                                         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/combo-uong-chill.jpg';">
                                                    <div>
                                                        <div class="fw-bold"><c:out value="${cb.tenSanPham}" /></div>
                                                        <small class="text-muted">
                                                            <c:out value="${cb.category.tenDanhMuc}" />
                                                            <c:if test="${cb.noiBatTheoMua}">
                                                                &bull; <span class="text-danger fw-semibold">Theo mùa</span>
                                                            </c:if>
                                                        </small>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>
                                                <c:forEach var="ci" items="${cb.comboItems}" varStatus="st">
                                                    <span class="badge bg-light text-dark border me-1 mb-1">
                                                        ${ci.soLuong}x <c:out value="${ci.childDrink.tenSanPham}" />
                                                    </span>
                                                </c:forEach>
                                            </td>
                                            <td class="text-end tabular-nums">
                                                <div class="fw-bold" style="color: var(--primary-color);">
                                                    <fmt:formatNumber value="${cb.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                                </div>
                                                <c:if test="${not empty cb.giaGocCombo && cb.giaGocCombo > cb.giaCoBan}">
                                                    <small class="text-muted text-decoration-line-through">
                                                        <fmt:formatNumber value="${cb.giaGocCombo}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                                    </small>
                                                </c:if>
                                            </td>
                                            <td class="text-center">
                                                <a href="${pageContext.request.contextPath}/admin/drinks?view=categories&editComboId=${cb.maSanPham}#comboSection"
                                                   class="btn btn-sm btn-outline-warning action-btn" title="Sửa combo">
                                                    <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                </a>
                                                <button type="button"
                                                        class="btn btn-sm btn-outline-danger action-btn"
                                                        title="Xóa combo"
                                                        data-id="${cb.maSanPham}"
                                                        data-name="<c:out value='${cb.tenSanPham}' />"
                                                        onclick="openDeleteComboModal(this)">
                                                    <i class="bi bi-trash" aria-hidden="true"></i>
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="4" class="text-center py-5 text-muted">
                                            Chưa có gói Combo nào. Hãy chọn món bên trái để tạo Combo đầu tiên!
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

    <!-- ====================================================================== -->
    <!-- PHẦN 3: CHỌN MÓN & COMBO ĐƯA LÊN MỤC THEO MÙA / SỰ KIỆN (EVENT)        -->
    <!-- ====================================================================== -->
    <div id="seasonalSection" class="custom-card mb-0">
        <div class="card-title-container flex-wrap gap-2">
            <div>
                <h3 class="custom-card-title mb-0">
                    <i class="bi bi-stars me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>
                    Chọn Nước Theo Mùa &amp; Sự Kiện (Tự Đưa Lên Menu Khách)
                </h3>
                <small class="text-muted">Tùy chỉnh tên mùa/event và chọn các món nước hoặc Combo đưa lên vị trí nổi bật đầu trang thực đơn.</small>
            </div>
        </div>

        <!-- Form Cấu hình Banner Mùa / Event -->
        <form action="${pageContext.request.contextPath}/admin/drinks" method="post"
              class="row g-3 align-items-end p-3 rounded-3 mb-4"
              style="background-color: var(--bg-canvas); border: 1px solid var(--border-hairline);"
              onsubmit="lockSubmitBtn(this)">
            <input type="hidden" name="action" value="save-seasonal-config">
            <div class="col-12 col-md-4">
                <label for="seasonTitleInput" class="form-label small mb-1">Tiêu đề mục Theo Mùa / Event <span class="text-danger">*</span></label>
                <input type="text" id="seasonTitleInput" name="tieuDeSuKien" class="form-control form-control-sm" maxlength="120" required
                       value="<c:out value='${seasonalConfig.tieuDeSuKien}' />">
            </div>
            <div class="col-12 col-md-4">
                <label for="seasonDescInput" class="form-label small mb-1">Mô tả ngắn sự kiện</label>
                <input type="text" id="seasonDescInput" name="moTaSuKien" class="form-control form-control-sm" maxlength="255"
                       value="<c:out value='${seasonalConfig.moTaSuKien}' />">
            </div>
            <div class="col-6 col-md-2">
                <div class="form-check form-switch mb-1">
                    <input class="form-check-input" type="checkbox" id="seasonEnabledSwitch" name="dangBat" value="true"
                           ${seasonalConfig.dangBat ? 'checked' : ''}>
                    <label class="form-check-label small fw-semibold" for="seasonEnabledSwitch">Hiển thị trên Menu</label>
                </div>
            </div>
            <div class="col-6 col-md-2">
                <button type="submit" class="btn btn-sm btn-brand-primary w-100" style="min-height: 44px;">
                    <i class="bi bi-save me-1" aria-hidden="true"></i>Lưu Event
                </button>
            </div>
        </form>

        <!-- Bảng chọn món đưa lên Theo mùa -->
        <div class="table-responsive">
            <table class="table custom-table align-middle mb-0">
                <thead>
                    <tr>
                        <th>Sản Phẩm / Combo</th>
                        <th>Danh Mục</th>
                        <th class="text-center">Trạng Thái Theo Mùa</th>
                        <th>Nhãn Sự Kiện (Event Tag)</th>
                        <th style="width: 100px;">Thứ Tự</th>
                        <th class="text-end" style="width: 150px;">Cập Nhật</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="d" items="${allDrinks}">
                        <tr>
                            <td>
                                <div class="d-flex align-items-center gap-2">
                                    <c:set var="sDrinkImg" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                                    <c:if test="${not empty d.hinhAnh}">
                                        <c:choose>
                                            <c:when test="${d.hinhAnh.startsWith('http') || d.hinhAnh.startsWith('data:') || d.hinhAnh.startsWith('/')}">
                                                <c:set var="sDrinkImg" value="${d.hinhAnh}" />
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="sDrinkImg" value="${pageContext.request.contextPath}/images/${d.hinhAnh}" />
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                    <img src="${sDrinkImg}"
                                         alt="<c:out value='${d.tenSanPham}' />"
                                         style="width: 42px; height: 42px; object-fit: cover; border-radius: 8px;"
                                         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                                    <div>
                                        <div class="fw-bold"><c:out value="${d.tenSanPham}" /></div>
                                        <small class="text-muted">
                                            <fmt:formatNumber value="${d.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                            <c:if test="${d.laCombo}">&bull; <span class="badge bg-info-subtle text-info">Combo</span></c:if>
                                        </small>
                                    </div>
                                </div>
                            </td>
                            <td><span class="badge bg-light text-dark border rounded-pill"><c:out value="${d.category.tenDanhMuc}" /></span></td>
                            <td class="text-center">
                                <form action="${pageContext.request.contextPath}/admin/drinks" method="post" class="d-inline" id="seasonForm_${d.maSanPham}">
                                    <input type="hidden" name="action" value="toggle-seasonal">
                                    <input type="hidden" name="drinkId" value="${d.maSanPham}">
                                    <div class="form-check form-switch d-inline-flex align-items-center gap-2 m-0">
                                        <input class="form-check-input" type="checkbox" name="noiBatTheoMua" value="true"
                                               aria-label="Đưa ${d.tenSanPham} lên mục theo mùa"
                                               ${d.noiBatTheoMua ? 'checked' : ''}>
                                        <span class="small fw-semibold ${d.noiBatTheoMua ? 'text-success' : 'text-muted'}">
                                            ${d.noiBatTheoMua ? 'Đang đưa lên' : 'Chưa chọn'}
                                        </span>
                                    </div>
                                </form>
                            </td>
                            <td>
                                <input type="text" form="seasonForm_${d.maSanPham}" name="nhanSuKien"
                                       class="form-control form-control-sm" maxlength="60"
                                       value="<c:out value='${d.nhanSuKien}' />"
                                       placeholder="VD: Món Hot Mùa Lễ">
                            </td>
                            <td>
                                <input type="number" form="seasonForm_${d.maSanPham}" name="thuTuTheoMua"
                                       class="form-control form-control-sm text-center" min="0"
                                       value="${d.thuTuTheoMua}">
                            </td>
                            <td class="text-end">
                                <button type="submit" form="seasonForm_${d.maSanPham}"
                                        class="btn btn-sm ${d.noiBatTheoMua ? 'btn-brand-primary' : 'btn-brand-outline'}"
                                        style="min-height: 38px;">
                                    <i class="bi bi-check2 me-1" aria-hidden="true"></i>Áp dụng
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Modal Xác Nhận Xóa Danh Mục -->
<div class="modal fade" id="deleteCategoryModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header bg-danger text-white py-3">
                <h5 class="modal-title fw-bold">Xóa Danh Mục</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/drinks" method="post" onsubmit="lockSubmitBtn(this)">
                <input type="hidden" name="action" value="delete-category">
                <input type="hidden" id="deleteCategoryIdInput" name="categoryId">
                <div class="modal-body text-center p-4">
                    <i class="bi bi-exclamation-triangle-fill text-danger fs-1 d-block mb-2" aria-hidden="true"></i>
                    <p class="mb-1">Xóa danh mục <strong id="deleteCategoryNameText" class="text-danger">--</strong>?</p>
                    <small class="text-muted">Danh mục đang có sản phẩm sẽ được bảo vệ không xóa nhầm.</small>
                </div>
                <div class="modal-footer border-0 p-3 pt-0 d-flex gap-2">
                    <button type="button" class="btn btn-light border flex-grow-1" data-bs-dismiss="modal" style="min-height: 44px;">Hủy</button>
                    <button type="submit" class="btn btn-danger flex-grow-1 fw-bold" style="min-height: 44px;">Xóa</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal Xác Nhận Xóa Combo -->
<div class="modal fade" id="deleteComboModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content border-0 shadow-lg" style="border-radius: 16px;">
            <div class="modal-header bg-danger text-white py-3">
                <h5 class="modal-title fw-bold">Xóa Combo</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <form action="${pageContext.request.contextPath}/admin/drinks" method="post" onsubmit="lockSubmitBtn(this)">
                <input type="hidden" name="action" value="delete-combo">
                <input type="hidden" id="deleteComboIdInput" name="comboId">
                <div class="modal-body text-center p-4">
                    <i class="bi bi-exclamation-triangle-fill text-danger fs-1 d-block mb-2" aria-hidden="true"></i>
                    <p class="mb-1">Xóa combo <strong id="deleteComboNameText" class="text-danger">--</strong>?</p>
                    <small class="text-muted">Hành động không thể hoàn tác.</small>
                </div>
                <div class="modal-footer border-0 p-3 pt-0 d-flex gap-2">
                    <button type="button" class="btn btn-light border flex-grow-1" data-bs-dismiss="modal" style="min-height: 44px;">Hủy</button>
                    <button type="submit" class="btn btn-danger flex-grow-1 fw-bold" style="min-height: 44px;">Xóa</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/image-upload-validator.js?v=20261129b"></script>
<script>
    function toggleComboChildQty(checkbox) {
        const drinkId = checkbox.getAttribute('data-drink-id');
        const qtyInput = document.getElementById('comboQty_' + drinkId);
        if (!qtyInput) return;
        if (checkbox.checked) {
            qtyInput.readOnly = false;
            if (parseInt(qtyInput.value || '0', 10) <= 0) {
                qtyInput.value = 1;
            }
        } else {
            qtyInput.readOnly = true;
            qtyInput.value = 0;
        }
        recalcComboPricing();
    }

    function recalcComboPricing() {
        let originalSum = 0;
        const checks = document.querySelectorAll('.combo-child-check');
        checks.forEach(function (chk) {
            if (chk.checked) {
                const drinkId = chk.getAttribute('data-drink-id');
                const price = parseFloat(chk.getAttribute('data-price') || '0');
                const qtyInput = document.getElementById('comboQty_' + drinkId);
                const qty = parseInt(qtyInput ? qtyInput.value : '0', 10) || 0;
                if (qty > 0) {
                    originalSum += price * qty;
                }
            }
        });

        const origEl = document.getElementById('comboOriginalSumText');
        const savingEl = document.getElementById('comboSavingText');
        const comboPriceInput = document.getElementById('comboPriceInput');
        if (origEl) {
            origEl.innerText = new Intl.NumberFormat('vi-VN').format(originalSum) + 'đ';
        }
        if (savingEl && comboPriceInput) {
            const comboPrice = parseFloat(comboPriceInput.value || '0');
            if (!isNaN(comboPrice) && comboPrice > 0 && originalSum > comboPrice) {
                const saved = originalSum - comboPrice;
                const pct = Math.round((saved * 100) / originalSum);
                savingEl.innerText = 'Tiết kiệm ' + new Intl.NumberFormat('vi-VN').format(saved) + 'đ (-' + pct + '%)';
            } else {
                savingEl.innerText = '0đ';
            }
        }
    }

    function validateAndLockComboForm(form) {
        if (!CowImageValidator.validateTextInput('comboImageInput', 'comboImageError')) {
            document.getElementById('comboImageInput')?.focus();
            return false;
        }
        let selectedCount = 0;
        document.querySelectorAll('.combo-child-check').forEach(function (chk) {
            if (chk.checked) {
                const drinkId = chk.getAttribute('data-drink-id');
                const qtyInput = document.getElementById('comboQty_' + drinkId);
                if (qtyInput && parseInt(qtyInput.value || '0', 10) > 0) {
                    selectedCount++;
                }
            }
        });
        if (selectedCount === 0) {
            alert('Vui lòng chọn ít nhất 1 món nước thành phần cho Combo!');
            return false;
        }
        lockSubmitBtn(form);
        return true;
    }

    function openDeleteCategoryModal(btn) {
        document.getElementById('deleteCategoryIdInput').value = btn.getAttribute('data-id') || '';
        document.getElementById('deleteCategoryNameText').innerText = btn.getAttribute('data-name') || '';
        const modalEl = document.getElementById('deleteCategoryModal');
        (bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl)).show();
    }

    function openDeleteComboModal(btn) {
        document.getElementById('deleteComboIdInput').value = btn.getAttribute('data-id') || '';
        document.getElementById('deleteComboNameText').innerText = btn.getAttribute('data-name') || '';
        const modalEl = document.getElementById('deleteComboModal');
        (bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl)).show();
    }

    function lockSubmitBtn(form) {
        const btn = form.querySelector('button[type="submit"]');
        if (btn) {
            btn.disabled = true;
            btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>Đang lưu...';
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        recalcComboPricing();
        const imgEl = document.getElementById('comboImageInput');
        if (imgEl && imgEl.value && !imgEl.value.startsWith('data:') && !imgEl.value.startsWith('http')) {
            CowImageValidator.applyPresetAsBase64(
                '${pageContext.request.contextPath}/images/' + imgEl.value,
                imgEl.value,
                {
                    targetInputId: 'comboImageInput',
                    previewImgId: 'comboImagePreview',
                    errorBoxId: 'comboImageError',
                    fallbackSrc: '${pageContext.request.contextPath}/images/combo-uong-chill.jpg',
                    contextPath: '${pageContext.request.contextPath}',
                    maxDim: 560
                }
            );
        }
    });
</script>

<jsp:include page="common/footer.jsp" />
