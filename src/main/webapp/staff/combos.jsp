<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="common/staff-header.jsp" />

<div class="container-fluid px-0">
    <!-- Header -->
    <div class="row mb-4 align-items-center g-3">
        <div class="col-12 col-lg-7">
            <h1 class="fw-bold mb-1" style="font-size: 1.75rem; color: var(--text-dark);">
                <i class="bi bi-collection me-2" style="color: var(--primary-color);" aria-hidden="true"></i>Tạo &amp; Quản Lý Combo Đồ Uống
            </h1>
            <p class="mb-0" style="color: var(--text-muted);">
                Nhân viên quầy có thể ghép nhiều món thành Combo ưu đãi, bật/tắt bán hoặc đưa lên mục Theo Mùa / Event.
            </p>
        </div>
        <div class="col-12 col-lg-5 d-flex flex-wrap justify-content-lg-end gap-2">
            <a href="${pageContext.request.contextPath}/staff/recipes" class="btn btn-brand-outline d-inline-flex align-items-center" style="min-height: 44px;">
                <i class="bi bi-journal-text me-1" aria-hidden="true"></i>Xem Công Thức Nước
            </a>
            <a href="${pageContext.request.contextPath}/staff/orders" class="btn btn-brand-primary d-inline-flex align-items-center" style="min-height: 44px;">
                <i class="bi bi-card-checklist me-1" aria-hidden="true"></i>Đơn Hàng Quầy
            </a>
        </div>
    </div>

    <!-- Thông báo thao tác -->
    <c:if test="${not empty sessionScope.staffComboSuccess}">
        <div class="alert alert-brand-success alert-dismissible fade show shadow-sm mb-4 d-flex align-items-center" role="alert">
            <i class="bi bi-check-circle-fill me-2 fs-5 flex-shrink-0" aria-hidden="true"></i>
            <div class="flex-grow-1"><c:out value="${sessionScope.staffComboSuccess}" /></div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <c:remove var="staffComboSuccess" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.staffComboError}">
        <div class="alert alert-brand-danger alert-dismissible fade show shadow-sm mb-4 d-flex align-items-center" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2 fs-5 flex-shrink-0" aria-hidden="true"></i>
            <div class="flex-grow-1"><c:out value="${sessionScope.staffComboError}" /></div>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
        </div>
        <c:remove var="staffComboError" scope="session" />
    </c:if>

    <div class="row g-4">
        <!-- Cột Trái: Form Tạo / Chỉnh Sửa Combo -->
        <div class="col-12 col-xl-5">
            <div class="custom-card h-100 mb-0">
                <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                    <h3 class="h5 fw-bold mb-0" style="color: var(--text-dark);">
                        <i class="bi ${not empty editingCombo ? 'bi-pencil-square text-warning' : 'bi-plus-circle-fill text-success'} me-2" aria-hidden="true"></i>
                        ${not empty editingCombo ? 'Cập Nhật Combo' : 'Tạo Combo Mới'}
                    </h3>
                    <c:if test="${not empty editingCombo}">
                        <a href="${pageContext.request.contextPath}/staff/combos" class="btn btn-sm btn-outline-secondary" style="min-height: 36px;">
                            Hủy sửa
                        </a>
                    </c:if>
                </div>

                <form action="${pageContext.request.contextPath}/staff/combos" method="post" onsubmit="return validateAndLockStaffCombo(this)">
                    <input type="hidden" name="action" value="save-combo">
                    <c:if test="${not empty editingCombo}">
                        <input type="hidden" name="comboId" value="${editingCombo.maSanPham}">
                    </c:if>

                    <div class="mb-3">
                        <label for="staffComboName" class="form-label fw-semibold">Tên Combo <span class="text-danger">*</span></label>
                        <input type="text" id="staffComboName" name="tenSanPham" class="form-control" required maxlength="100"
                               value="<c:out value='${editingCombo.tenSanPham}' />"
                               placeholder="VD: Combo Đôi Bạn Thân (Cà Phê Sữa + Trà Đào)">
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-12 col-sm-7">
                            <label for="staffComboCategory" class="form-label fw-semibold">Danh mục <span class="text-danger">*</span></label>
                            <select id="staffComboCategory" name="maDanhMuc" class="form-select" required>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.maDanhMuc}"
                                            <c:choose>
                                                <c:when test="${not empty editingCombo}">
                                                    ${editingCombo.category.maDanhMuc == cat.maDanhMuc ? 'selected' : ''}
                                                </c:when>
                                                <c:when test="${cat.loaiDanhMuc == 'Combo'}">selected</c:when>
                                            </c:choose>>
                                        <c:out value="${cat.tenDanhMuc}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-12 col-sm-5">
                            <label for="staffComboStatus" class="form-label fw-semibold">Trạng thái</label>
                            <select id="staffComboStatus" name="trangThai" class="form-select">
                                <option value="DangBan" ${empty editingCombo || editingCombo.trangThai == 'DangBan' ? 'selected' : ''}>Đang bán</option>
                                <option value="NgungBan" ${editingCombo.trangThai == 'NgungBan' ? 'selected' : ''}>Ngừng bán</option>
                            </select>
                        </div>
                    </div>

                    <!-- Thành phần các món trong Combo -->
                    <div class="mb-3">
                        <label class="form-label fw-semibold d-block">Chọn các món nước trong Combo <span class="text-danger">*</span></label>
                        <div class="border rounded-3 p-2" style="max-height: 250px; overflow-y: auto; background-color: var(--bg-canvas);">
                            <c:forEach var="sd" items="${singleDrinks}">
                                <c:set var="checkedQty" value="${editingComboQtyMap != null ? editingComboQtyMap[sd.maSanPham] : null}" />
                                <c:set var="isChecked" value="${checkedQty != null && checkedQty > 0}" />
                                <div class="d-flex align-items-center justify-content-between gap-2 p-2 mb-1 bg-white rounded-2 border">
                                    <div class="form-check mb-0 flex-grow-1">
                                        <input class="form-check-input staff-combo-check"
                                               type="checkbox"
                                               id="staffChk_${sd.maSanPham}"
                                               data-drink-id="${sd.maSanPham}"
                                               data-price="${sd.giaCoBan}"
                                               ${isChecked ? 'checked' : ''}
                                               onchange="toggleStaffComboQty(this)">
                                        <label class="form-check-label small fw-semibold d-block" for="staffChk_${sd.maSanPham}">
                                            <c:out value="${sd.tenSanPham}" />
                                            <span class="text-muted fw-normal">
                                                (<fmt:formatNumber value="${sd.giaCoBan}" type="number" maxFractionDigits="0" />đ)
                                            </span>
                                        </label>
                                    </div>
                                    <input type="hidden" name="childDrinkId" value="${sd.maSanPham}">
                                    <input type="number"
                                           name="childQty"
                                           id="staffQty_${sd.maSanPham}"
                                           class="form-control form-control-sm text-center tabular-nums"
                                           style="width: 72px; min-height: 36px;"
                                           min="0"
                                           max="20"
                                           aria-label="Số lượng <c:out value='${sd.tenSanPham}' />"
                                           value="${isChecked ? checkedQty : 0}"
                                           ${isChecked ? '' : 'readonly'}
                                           oninput="recalcStaffComboPricing()">
                                </div>
                            </c:forEach>
                        </div>
                    </div>

                    <!-- Bảng giá gốc vs giá combo -->
                    <div class="row g-2 align-items-end p-2 mb-3 rounded-3 border" style="background-color: var(--bg-canvas);">
                        <div class="col-6 col-md-4">
                            <small class="text-muted d-block">Tổng giá gốc:</small>
                            <strong id="staffComboOrigPrice" class="text-secondary tabular-nums">0đ</strong>
                        </div>
                        <div class="col-6 col-md-4">
                            <label for="staffComboPrice" class="form-label small fw-semibold mb-1">Giá Combo (đ) <span class="text-danger">*</span></label>
                            <input type="number" id="staffComboPrice" name="giaCoBan" class="form-control form-control-sm fw-bold text-success"
                                   min="0" step="500" required
                                   value="${not empty editingCombo ? String.format('%.0f', editingCombo.giaCoBan) : ''}"
                                   placeholder="VD: 49000"
                                   oninput="recalcStaffComboPricing()">
                        </div>
                        <div class="col-12 col-md-4">
                            <small class="text-muted d-block">Tiết kiệm:</small>
                            <strong id="staffComboSaving" class="small text-danger">0đ</strong>
                        </div>
                    </div>

                    <!-- Hình ảnh Combo -->
                    <div class="mb-3">
                        <label for="staffComboImg" class="form-label fw-semibold">Ảnh Combo (chỉ .PNG, .JPG, lưu Base64 lên DB chung)</label>
                        <c:set var="comboPrevImg" value="${pageContext.request.contextPath}/images/combo-uong-chill.jpg" />
                        <c:if test="${not empty editingCombo.hinhAnh}">
                            <c:choose>
                                <c:when test="${editingCombo.hinhAnh.startsWith('http') || editingCombo.hinhAnh.startsWith('data:') || editingCombo.hinhAnh.startsWith('/')}">
                                    <c:set var="comboPrevImg" value="${editingCombo.hinhAnh}" />
                                </c:when>
                                <c:otherwise>
                                    <c:set var="comboPrevImg" value="${pageContext.request.contextPath}/images/${editingCombo.hinhAnh}" />
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                        <div class="d-flex align-items-center gap-2 mb-2">
                            <img id="staffComboImgPreview" src="${comboPrevImg}" alt="Xem trước ảnh combo"
                                 class="rounded border flex-shrink-0" style="width: 48px; height: 48px; object-fit: cover;"
                                 onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/combo-uong-chill.jpg';">
                            <input type="file" id="staffComboImgFile" accept=".png,.jpg,.jpeg,image/png,image/jpeg"
                                   class="form-control form-control-sm"
                                   aria-label="Tải ảnh combo PNG hoặc JPG"
                                   onchange="CowImageValidator.handleFileUpload(this, {targetInputId:'staffComboImg', previewImgId:'staffComboImgPreview', errorBoxId:'staffComboImageError', fallbackSrc:'${pageContext.request.contextPath}/images/combo-uong-chill.jpg', contextPath:'${pageContext.request.contextPath}', maxDim:560})">
                        </div>
                        <c:set var="comboImgVal" value="${not empty editingCombo ? editingCombo.hinhAnh : 'combo-uong-chill.jpg'}" />
                        <input type="text" id="staffComboImg" name="hinhAnh" class="form-control form-control-sm mb-1"
                               value="<c:out value='${comboImgVal}' />"
                               placeholder="VD: Base64 data:image/... hoặc URL .png/.jpg"
                               oninput="CowImageValidator.updatePreviewImage(document.getElementById('staffComboImgPreview'), this.value, '${pageContext.request.contextPath}/images/combo-uong-chill.jpg', '${pageContext.request.contextPath}'); CowImageValidator.validateTextInput('staffComboImg', 'staffComboImageError')">
                        <div id="staffComboImageError" class="alert alert-danger py-2 px-3 small mt-1 mb-2 d-none" role="alert"></div>
                        <div class="d-flex flex-wrap gap-2 p-2 rounded border bg-light">
                            <button type="button" class="btn btn-sm p-1 bg-white border rounded" onclick="setStaffComboImg('combo-uong-chill.jpg')" title="Combo uống chill">
                                <img src="${pageContext.request.contextPath}/images/combo-uong-chill.jpg" alt="Combo chill" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">
                            </button>
                            <button type="button" class="btn btn-sm p-1 bg-white border rounded" onclick="setStaffComboImg('ca-phe-sua.jpg')" title="Cà phê sữa">
                                <img src="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" alt="Cà phê sữa" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">
                            </button>
                            <button type="button" class="btn btn-sm p-1 bg-white border rounded" onclick="setStaffComboImg('tra-dao.jpg')" title="Trà đào">
                                <img src="${pageContext.request.contextPath}/images/tra-dao.jpg" alt="Trà đào" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">
                            </button>
                            <button type="button" class="btn btn-sm p-1 bg-white border rounded" onclick="setStaffComboImg('matcha-latte.jpg')" title="Matcha latte">
                                <img src="${pageContext.request.contextPath}/images/matcha-latte.jpg" alt="Matcha latte" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">
                            </button>
                            <button type="button" class="btn btn-sm p-1 bg-white border rounded" onclick="setStaffComboImg('tra-sua-hoang-kim.jpg')" title="Trà sữa hoàng kim">
                                <img src="${pageContext.request.contextPath}/images/tra-sua-hoang-kim.jpg" alt="TS Hoàng Kim" class="rounded" style="width: 40px; height: 40px; object-fit: cover;">
                            </button>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="staffComboDesc" class="form-label fw-semibold">Mô tả Combo</label>
                        <input type="text" id="staffComboDesc" name="moTa" class="form-control form-control-sm"
                               value="<c:out value='${editingCombo.moTa}' />"
                               placeholder="VD: Gồm 1 Cà phê sữa + 1 Trà đào, tiết kiệm 8.000đ...">
                    </div>

                    <!-- Đưa lên Theo Mùa / Sự Kiện -->
                    <div class="p-3 rounded-3 mb-3 border" style="background-color: var(--bg-canvas);">
                        <div class="form-check form-switch mb-2">
                            <input class="form-check-input" type="checkbox" id="staffComboSeasonal" name="noiBatTheoMua" value="true"
                                   ${editingCombo.noiBatTheoMua ? 'checked' : ''}>
                            <label class="form-check-label fw-semibold small" for="staffComboSeasonal">
                                Đưa Combo lên mục Theo Mùa / Event trên Menu khách
                            </label>
                        </div>
                        <div class="row g-2">
                            <div class="col-8">
                                <input type="text" name="nhanSuKien" class="form-control form-control-sm" maxlength="60"
                                       value="<c:out value='${editingCombo.nhanSuKien}' />"
                                       placeholder="Nhãn Event (VD: Combo Cuối Tuần)">
                            </div>
                            <div class="col-4">
                                <input type="number" name="thuTuTheoMua" class="form-control form-control-sm" min="0"
                                       value="${not empty editingCombo ? editingCombo.thuTuTheoMua : 1}" placeholder="Thứ tự">
                            </div>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-brand-primary w-100" style="min-height: 46px;">
                        <i class="bi bi-check2-circle me-1" aria-hidden="true"></i>
                        ${not empty editingCombo ? 'Lưu Cập Nhật Combo' : 'Tạo Combo & Đưa Lên Menu'}
                    </button>
                </form>
            </div>
        </div>

        <!-- Cột Phải: Danh Sách Combo Hiện Có -->
        <div class="col-12 col-xl-7">
            <div class="custom-card h-100 mb-0">
                <div class="d-flex justify-content-between align-items-center mb-3 pb-2 border-bottom">
                    <h3 class="h5 fw-bold mb-0" style="color: var(--text-dark);">
                        <i class="bi bi-bag-heart-fill me-2" style="color: var(--accent-bronze);" aria-hidden="true"></i>Danh Sách Combo Quầy
                    </h3>
                    <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: var(--bg-canvas); color: var(--text-muted); border: 1px solid var(--border-hairline);">
                        ${combos != null ? combos.size() : 0} combo
                    </span>
                </div>

                <c:choose>
                    <c:when test="${empty combos}">
                        <div class="text-center py-5 text-muted">
                            <i class="bi bi-collection fs-1 d-block mb-2" aria-hidden="true"></i>
                            <h5 class="fw-bold mb-1">Chưa có Combo nào được tạo</h5>
                            <p class="mb-0">Chọn các món nước ở cột bên trái để tạo gói Combo ưu đãi đầu tiên.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead style="background-color: var(--bg-canvas);">
                                    <tr>
                                        <th>Combo &amp; Thành Phần</th>
                                        <th class="text-end">Giá Bán</th>
                                        <th class="text-center">Trạng Thái</th>
                                        <th class="text-end">Thao Tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="combo" items="${combos}">
                                        <tr>
                                            <td>
                                                <div class="d-flex align-items-center gap-2">
                                                    <c:set var="cImg" value="${not empty combo.hinhAnh ? combo.hinhAnh : 'combo-uong-chill.jpg'}" />
                                                    <c:if test="${!cImg.startsWith('http') && !cImg.startsWith('data:') && !cImg.startsWith('/')}">
                                                        <c:set var="cImg" value="${pageContext.request.contextPath}/images/${cImg}" />
                                                    </c:if>
                                                    <img src="${cImg}" alt="<c:out value='${combo.tenSanPham}' />"
                                                         class="rounded-3 border flex-shrink-0"
                                                         style="width: 52px; height: 52px; object-fit: cover;"
                                                         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/combo-uong-chill.jpg';">
                                                    <div>
                                                        <div class="fw-bold" style="color: var(--text-dark);">
                                                            <c:out value="${combo.tenSanPham}" />
                                                            <c:if test="${combo.noiBatTheoMua}">
                                                                <span class="badge bg-warning text-dark rounded-pill ms-1" style="font-size: 0.7rem;">
                                                                    <c:out value="${not empty combo.nhanSuKien ? combo.nhanSuKien : 'Theo mùa'}" />
                                                                </span>
                                                            </c:if>
                                                        </div>
                                                        <small class="text-muted d-block">
                                                            <c:forEach var="ci" items="${combo.comboItems}" varStatus="st">
                                                                ${ci.soLuong}x <c:out value="${ci.childDrink.tenSanPham}" />${!st.last ? ' + ' : ''}
                                                            </c:forEach>
                                                        </small>
                                                    </div>
                                                </div>
                                            </td>
                                            <td class="text-end tabular-nums">
                                                <div class="fw-bold" style="color: var(--primary-color);">
                                                    <fmt:formatNumber value="${combo.giaCoBan}" type="number" maxFractionDigits="0" />đ
                                                </div>
                                                <c:if test="${not empty combo.giaGocCombo && combo.giaGocCombo > combo.giaCoBan}">
                                                    <small class="text-muted text-decoration-line-through">
                                                        <fmt:formatNumber value="${combo.giaGocCombo}" type="number" maxFractionDigits="0" />đ
                                                    </small>
                                                </c:if>
                                            </td>
                                            <td class="text-center">
                                                <form action="${pageContext.request.contextPath}/staff/combos" method="post" class="d-inline">
                                                    <input type="hidden" name="action" value="toggle-status">
                                                    <input type="hidden" name="comboId" value="${combo.maSanPham}">
                                                    <button type="submit"
                                                            class="btn btn-sm rounded-pill px-3 ${combo.trangThai == 'DangBan' ? 'btn-success' : 'btn-outline-secondary'}"
                                                            style="min-height: 36px;">
                                                        ${combo.trangThai == 'DangBan' ? 'Đang bán' : 'Ngừng bán'}
                                                    </button>
                                                </form>
                                            </td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/staff/combos?editId=${combo.maSanPham}"
                                                       class="btn btn-sm btn-outline-warning d-inline-flex align-items-center justify-content-center"
                                                       style="min-width: 40px; min-height: 40px;"
                                                       aria-label="Sửa combo <c:out value='${combo.tenSanPham}' />">
                                                        <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                    </a>
                                                    <button type="button"
                                                            class="btn btn-sm btn-outline-danger d-inline-flex align-items-center justify-content-center"
                                                            style="min-width: 40px; min-height: 40px;"
                                                            data-id="${combo.maSanPham}"
                                                            data-name="<c:out value='${combo.tenSanPham}' />"
                                                            onclick="openDeleteStaffComboModal(this)"
                                                            aria-label="Xóa combo <c:out value='${combo.tenSanPham}' />">
                                                        <i class="bi bi-trash" aria-hidden="true"></i>
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<!-- Modal Xác Nhận Xóa Combo (2 bước) -->
<div class="modal fade" id="deleteStaffComboModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content rounded-4 border-0 shadow">
            <form action="${pageContext.request.contextPath}/staff/combos" method="post" onsubmit="lockStaffBtn(this)">
                <input type="hidden" name="action" value="delete-combo">
                <input type="hidden" id="deleteStaffComboId" name="comboId">
                <div class="modal-body text-center p-4">
                    <i class="bi bi-exclamation-triangle-fill text-danger fs-1 d-block mb-2" aria-hidden="true"></i>
                    <p class="mb-1">Xóa combo <strong id="deleteStaffComboName" class="text-danger">--</strong>?</p>
                    <small class="text-muted">Nếu combo đã có khách đặt trước đó, hệ thống sẽ giữ an toàn hóa đơn và gợi ý chuyển sang Ngừng bán.</small>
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
    function toggleStaffComboQty(checkbox) {
        const drinkId = checkbox.getAttribute('data-drink-id');
        const qtyInput = document.getElementById('staffQty_' + drinkId);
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
        recalcStaffComboPricing();
    }

    function recalcStaffComboPricing() {
        let originalSum = 0;
        document.querySelectorAll('.staff-combo-check').forEach(function (chk) {
            if (chk.checked) {
                const drinkId = chk.getAttribute('data-drink-id');
                const price = parseFloat(chk.getAttribute('data-price') || '0');
                const qtyInput = document.getElementById('staffQty_' + drinkId);
                const qty = parseInt(qtyInput ? qtyInput.value : '0', 10) || 0;
                if (qty > 0) {
                    originalSum += price * qty;
                }
            }
        });

        const origEl = document.getElementById('staffComboOrigPrice');
        const savingEl = document.getElementById('staffComboSaving');
        const priceInput = document.getElementById('staffComboPrice');
        if (origEl) {
            origEl.innerText = new Intl.NumberFormat('vi-VN').format(originalSum) + 'đ';
        }
        if (savingEl && priceInput) {
            const comboPrice = parseFloat(priceInput.value || '0');
            if (!isNaN(comboPrice) && comboPrice > 0 && originalSum > comboPrice) {
                const saved = originalSum - comboPrice;
                const pct = Math.round((saved * 100) / originalSum);
                savingEl.innerText = '-' + new Intl.NumberFormat('vi-VN').format(saved) + 'đ (' + pct + '%)';
            } else {
                savingEl.innerText = '0đ';
            }
        }
    }

    function setStaffComboImg(filename) {
        CowImageValidator.applyPresetAsBase64(
            '${pageContext.request.contextPath}/images/' + filename,
            filename,
            {
                targetInputId: 'staffComboImg',
                previewImgId: 'staffComboImgPreview',
                errorBoxId: 'staffComboImageError',
                fallbackSrc: '${pageContext.request.contextPath}/images/combo-uong-chill.jpg',
                contextPath: '${pageContext.request.contextPath}',
                maxDim: 560
            }
        );
    }

    function validateAndLockStaffCombo(form) {
        if (!CowImageValidator.validateTextInput('staffComboImg', 'staffComboImageError')) {
            document.getElementById('staffComboImg')?.focus();
            return false;
        }
        let selectedCount = 0;
        document.querySelectorAll('.staff-combo-check').forEach(function (chk) {
            if (chk.checked) {
                const drinkId = chk.getAttribute('data-drink-id');
                const qtyInput = document.getElementById('staffQty_' + drinkId);
                if (qtyInput && parseInt(qtyInput.value || '0', 10) > 0) {
                    selectedCount++;
                }
            }
        });
        if (selectedCount === 0) {
            alert('Vui lòng chọn ít nhất 1 món nước thành phần cho Combo!');
            return false;
        }
        lockStaffBtn(form);
        return true;
    }

    function openDeleteStaffComboModal(btn) {
        document.getElementById('deleteStaffComboId').value = btn.getAttribute('data-id') || '';
        document.getElementById('deleteStaffComboName').innerText = btn.getAttribute('data-name') || '';
        const modalEl = document.getElementById('deleteStaffComboModal');
        (bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl)).show();
    }

    function lockStaffBtn(form) {
        const btn = form.querySelector('button[type="submit"]');
        if (btn) {
            btn.disabled = true;
            btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>Đang xử lý...';
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        recalcStaffComboPricing();
        const imgEl = document.getElementById('staffComboImg');
        if (imgEl && imgEl.value && !imgEl.value.startsWith('data:') && !imgEl.value.startsWith('http')) {
            setStaffComboImg(imgEl.value);
        }
    });
</script>

<jsp:include page="common/staff-footer.jsp" />
