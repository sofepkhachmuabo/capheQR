<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>

        <jsp:include page="common/header.jsp" />

        <div class="container-fluid px-0">
            <!-- Header -->
            <div class="row mb-4 align-items-center g-3">
                <div class="col-12 col-md-7">
                    <h2 class="page-header-title">
                        <c:choose>
                            <c:when test="${isEdit}">Cập Nhật Món Đồ Uống</c:when>
                            <c:otherwise>Thêm Món Nước Mới</c:otherwise>
                        </c:choose>
                    </h2>
                    <p class="page-header-subtitle">
                        Điền đầy đủ thông tin, chọn danh mục, giá bán và hình ảnh hiển thị trên thực đơn QR.
                    </p>
                </div>
                <div class="col-12 col-md-5 text-md-end d-flex flex-wrap justify-content-md-end gap-2">
                    <a href="${pageContext.request.contextPath}/admin/drinks?view=categories"
                        class="btn btn-brand-outline btn-sm">
                        <i class="bi bi-tags me-1"></i>Danh mục đồ uống
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-brand-outline btn-sm">
                        <i class="bi bi-arrow-left me-1"></i>Quay lại danh sách
                    </a>
                </div>
            </div>

            <!-- Thông báo lỗi nếu có -->
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show border-0 shadow-sm mb-4" role="alert"
                    style="border-radius: 12px;">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>${errorMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>
                </div>
            </c:if>

            <div class="custom-card mb-0">
                <form id="drinkStandaloneForm" action="${pageContext.request.contextPath}/admin/drinks" method="post">
                    <input type="hidden" name="view" value="form">
                    <c:choose>
                        <c:when test="${isEdit}">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="${selectedDrink.maSanPham}">
                        </c:when>
                        <c:otherwise>
                            <input type="hidden" name="action" value="insert">
                        </c:otherwise>
                    </c:choose>

                    <div class="row g-4">
                        <!-- Cột Trái: Thông tin cơ bản -->
                        <div class="col-12 col-lg-7">
                            <div class="mb-3">
                                <label for="tenSanPham" class="form-label">Tên món nước <span
                                        class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="tenSanPham" name="tenSanPham"
                                    placeholder="Ví dụ: Cà Phê Sữa Đá" value="${selectedDrink.tenSanPham}" required>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-12 col-md-6">
                                    <label for="maDanhMuc" class="form-label">Danh mục thực đơn <span
                                            class="text-danger">*</span></label>
                                    <select class="form-select" id="maDanhMuc" name="maDanhMuc" required>
                                        <option value="" disabled ${empty selectedDrink ? 'selected' : '' }>-- Chọn danh
                                            mục --</option>
                                        <c:forEach var="cat" items="${categories}">
                                            <option value="${cat.maDanhMuc}"
                                                ${selectedDrink.category.maDanhMuc==cat.maDanhMuc ? 'selected' : '' }>
                                                ${cat.tenDanhMuc}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>

                                <div class="col-12 col-md-6">
                                    <label for="giaCoBan" class="form-label">Giá cơ bản (đ) <span
                                            class="text-danger">*</span></label>
                                    <input type="number" class="form-control" id="giaCoBan" name="giaCoBan" min="0"
                                        step="500" placeholder="Ví dụ: 29000"
                                        value="${isEdit ? String.format('%.0f', selectedDrink.giaCoBan) : ''}" required>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="trangThai" class="form-label">Trạng thái bán</label>
                                <select class="form-select" id="trangThai" name="trangThai">
                                    <option value="DangBan" ${empty selectedDrink || selectedDrink.trangThai=='DangBan'
                                        ? 'selected' : '' }>Đang bán</option>
                                    <option value="NgungBan" ${selectedDrink.trangThai=='NgungBan' ? 'selected' : '' }>
                                        Ngừng bán</option>
                                </select>
                            </div>

                            <div class="mb-3">
                                <label for="moTa" class="form-label">Mô tả sản phẩm</label>
                                <textarea class="form-control" id="moTa" name="moTa" rows="4"
                                    placeholder="Mô tả nguyên liệu, hương vị món..."><c:out value="${selectedDrink.moTa}" /></textarea>
                            </div>

                            <input type="hidden" name="seasonalFieldsPresent" value="true">
                            <div class="p-3 rounded-4 border bg-light mb-3">
                                <div class="form-check form-switch mb-2">
                                    <input class="form-check-input" type="checkbox" role="switch" id="noiBatTheoMua"
                                        name="noiBatTheoMua" value="true" ${selectedDrink.noiBatTheoMua ? 'checked' : ''
                                        }>
                                    <label class="form-check-label fw-semibold" for="noiBatTheoMua">
                                        <i class="bi bi-stars text-warning me-1"></i>Đưa lên mục Đồ uống Theo Mùa /
                                        Event trên Menu khách
                                    </label>
                                </div>
                                <div class="row g-2">
                                    <div class="col-12 col-sm-8">
                                        <label for="nhanSuKien" class="form-label small text-muted mb-1">Nhãn sự kiện /
                                            Mùa</label>
                                        <input type="text" class="form-control form-control-sm" id="nhanSuKien"
                                            name="nhanSuKien"
                                            placeholder="VD: Best Seller Mùa Hè, Món Noel, Ưu Đãi Event..."
                                            value="<c:out value='${selectedDrink.nhanSuKien}' />">
                                    </div>
                                    <div class="col-12 col-sm-4">
                                        <label for="thuTuTheoMua" class="form-label small text-muted mb-1">Thứ tự ưu
                                            tiên</label>
                                        <input type="number" class="form-control form-control-sm" id="thuTuTheoMua"
                                            name="thuTuTheoMua" min="0"
                                            value="${not empty selectedDrink ? selectedDrink.thuTuTheoMua : 0}">
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Cột Phải: Hình ảnh & Ảnh mẫu -->
                        <div class="col-12 col-lg-5">
                            <div class="p-3 rounded-4 border h-100"
                                style="background-color: var(--bg-canvas); border-color: var(--border-hairline) !important;">
                                <label for="hinhAnh" class="form-label d-block mb-2">
                                    <i class="bi bi-image me-1" style="color: var(--primary-color);"></i>Hình ảnh đồ
                                    uống (.JPG, .PNG)
                                </label>

                                <div class="text-center p-3 mb-3 bg-white rounded-3 border">
                                    <c:set var="previewSrc"
                                        value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                                    <c:if test="${not empty selectedDrink.hinhAnh}">
                                        <c:choose>
                                            <c:when
                                                test="${selectedDrink.hinhAnh.startsWith('http') || selectedDrink.hinhAnh.startsWith('data:') || selectedDrink.hinhAnh.startsWith('/')}">
                                                <c:set var="previewSrc" value="${selectedDrink.hinhAnh}" />
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="previewSrc"
                                                    value="${pageContext.request.contextPath}/admin/images/${selectedDrink.hinhAnh}" />
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                    <img id="drinkImagePreview" src="${previewSrc}"
                                        class="rounded-3 border shadow-sm mb-2"
                                        style="height: 150px; width: 150px; object-fit: cover;" alt="Xem trước ảnh món"
                                        onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${selectedDrink.hinhAnh}'; if(this.naturalWidth===0){this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';}">
                                    <small class="d-block text-muted">Hiển thị trên thực đơn QR của khách hàng</small>
                                </div>

                                <div class="mb-3">
                                    <label for="imageFileInput" class="form-label small text-muted mb-1">
                                        1. Tải ảnh từ máy tính (chỉ .PNG, .JPG, tối đa 5MB):
                                    </label>
                                    <input type="file" id="imageFileInput" accept=".png,.jpg,.jpeg,image/png,image/jpeg"
                                        class="form-control form-control-sm" onchange="handleFileUpload(this)">
                                </div>

                                <div class="mb-3">
                                    <label for="hinhAnh" class="form-label small text-muted mb-1">
                                        2. Hoặc nhập tên file / dán URL đuôi .png, .jpg:
                                    </label>
                                    <input type="text" class="form-control form-control-sm" id="hinhAnh" name="hinhAnh"
                                        placeholder="VD: ca-phe-sua.jpg, tra-dao.png, combo-uong-chill.jpg"
                                        value="<c:out value='${selectedDrink.hinhAnh}' />"
                                        oninput="updateImagePreview(this.value)"
                                        onblur="CowImageValidator.validateTextInput('hinhAnh', 'drinkImageError')">
                                    <div id="drinkImageError"
                                        class="alert alert-danger py-2 px-3 small mt-2 mb-0 d-none" role="alert"></div>
                                </div>

                                <div>
                                    <span class="form-label small text-muted d-block mb-2">
                                        3. Chọn nhanh 13 ảnh đồ uống chuẩn mới (.jpg):
                                    </span>
                                    <div class="d-flex flex-wrap gap-2 p-2 bg-white rounded-3 border"
                                        style="max-height: 220px; overflow-y: auto;">
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('ca-phe-sua.jpg')" title="Cà phê sữa">
                                            <img src="${pageContext.request.contextPath}/images/ca-phe-sua.jpg"
                                                alt="Cà phê sữa" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Cà phê sữa</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('ca-phe-den.jpg')" title="Cà phê đen">
                                            <img src="${pageContext.request.contextPath}/images/ca-phe-den.jpg"
                                                alt="Cà phê đen" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Cà phê đen</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('ca-phe-muoi.jpg')" title="Cà phê muối">
                                            <img src="${pageContext.request.contextPath}/images/ca-phe-muoi.jpg"
                                                alt="Cà phê muối" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Cà phê muối</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('bac-xiu.jpg')" title="Bạc xỉu">
                                            <img src="${pageContext.request.contextPath}/images/bac-xiu.jpg"
                                                alt="Bạc xỉu" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Bạc xỉu</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('matcha-latte.jpg')" title="Matcha latte">
                                            <img src="${pageContext.request.contextPath}/images/matcha-latte.jpg"
                                                alt="Matcha latte" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Matcha latte</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('cacao-sua.jpg')" title="Cacao sữa">
                                            <img src="${pageContext.request.contextPath}/images/cacao-sua.jpg"
                                                alt="Cacao sữa" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Cacao sữa</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('cacao-sua-muoi.jpg')" title="Cacao sữa muối">
                                            <img src="${pageContext.request.contextPath}/images/cacao-sua-muoi.jpg"
                                                alt="Cacao sữa muối" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Cacao muối</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('tra-dao.jpg')" title="Trà đào">
                                            <img src="${pageContext.request.contextPath}/images/tra-dao.jpg"
                                                alt="Trà đào" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Trà đào</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('tra-sua-hoang-kim.jpg')"
                                            title="Trà sữa hoàng kim">
                                            <img src="${pageContext.request.contextPath}/images/tra-sua-hoang-kim.jpg"
                                                alt="Trà sữa hoàng kim" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">TS Hoàng Kim</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('sua-chua-viet-quat.jpg')"
                                            title="Sữa chua việt quất">
                                            <img src="${pageContext.request.contextPath}/images/sua-chua-viet-quat.jpg"
                                                alt="Sữa chua việt quất" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">SC Việt quất</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('sua-chua-dao.jpg')" title="Sữa chua đào">
                                            <img src="${pageContext.request.contextPath}/images/sua-chua-dao.jpg"
                                                alt="Sữa chua đào" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">SC Đào</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('sua-chua-dau.jpg')" title="Sữa chua dâu">
                                            <img src="${pageContext.request.contextPath}/images/sua-chua-dau.jpg"
                                                alt="Sữa chua dâu" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">SC Dâu</small>
                                        </button>
                                        <button type="button"
                                            class="preset-img-card btn p-1 border rounded bg-white text-center"
                                            onclick="selectPresetImage('combo-uong-chill.jpg')"
                                            title="Combo uống chill">
                                            <img src="${pageContext.request.contextPath}/images/combo-uong-chill.jpg"
                                                alt="Combo uống chill" class="rounded"
                                                style="width: 48px; height: 48px; object-fit: cover;">
                                            <small class="d-block text-truncate fw-semibold mt-1"
                                                style="max-width: 64px; font-size: 0.68rem;">Combo chill</small>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="d-flex flex-wrap justify-content-end gap-2 mt-4 pt-3 border-top">
                        <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-brand-outline px-4">
                            Hủy bỏ
                        </a>
                        <button type="submit" id="saveDrinkBtn" class="btn btn-brand-primary px-4">
                            <i class="bi bi-check2-circle me-1"></i>
                            <span id="saveDrinkBtnText">${isEdit ? 'Lưu cập nhật món' : 'Thêm món vào thực đơn'}</span>
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <script src="${pageContext.request.contextPath}/js/image-upload-validator.js?v=20261129b"></script>
        <script>
            function handleFileUpload(input) {
                CowImageValidator.handleFileUpload(input, {
                    targetInputId: 'hinhAnh',
                    previewImgId: 'drinkImagePreview',
                    errorBoxId: 'drinkImageError',
                    fallbackSrc: '${pageContext.request.contextPath}/images/ca-phe-sua.jpg',
                    contextPath: '${pageContext.request.contextPath}',
                    maxDim: 560
                });
            }

            function selectPresetImage(url) {
                CowImageValidator.applyPresetAsBase64(
                    '${pageContext.request.contextPath}/images/' + url,
                    url,
                    {
                        targetInputId: 'hinhAnh',
                        previewImgId: 'drinkImagePreview',
                        errorBoxId: 'drinkImageError',
                        fallbackSrc: '${pageContext.request.contextPath}/images/ca-phe-sua.jpg',
                        contextPath: '${pageContext.request.contextPath}',
                        maxDim: 560
                    }
                );
            }

            function updateImagePreview(val) {
                CowImageValidator.updatePreviewImage(
                    document.getElementById('drinkImagePreview'),
                    val,
                    '${pageContext.request.contextPath}/images/ca-phe-sua.jpg',
                    '${pageContext.request.contextPath}'
                );
                CowImageValidator.validateTextInput('hinhAnh', 'drinkImageError');
            }

            document.addEventListener('DOMContentLoaded', function () {
                const form = document.getElementById('drinkStandaloneForm');
                const submitBtn = document.getElementById('saveDrinkBtn');
                const btnText = document.getElementById('saveDrinkBtnText');
                if (form && submitBtn && btnText) {
                    form.addEventListener('submit', function (e) {
                        if (!CowImageValidator.validateTextInput('hinhAnh', 'drinkImageError')) {
                            e.preventDefault();
                            document.getElementById('hinhAnh')?.focus();
                            return;
                        }
                        submitBtn.disabled = true;
                        btnText.innerHTML = '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>Đang lưu...';
                    });
        }
    });
</script>

<jsp:include page="common/footer.jsp" />