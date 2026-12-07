<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!-- Nhúng Header dùng chung -->
<jsp:include page="common/header.jsp" />

<style>
    .preset-img-card {
        transition: all 0.2s ease-in-out;
        cursor: pointer;
    }
    .preset-img-card:hover {
        transform: translateY(-2px);
        border-color: #8c6239 !important;
        box-shadow: 0 4px 10px rgba(140, 98, 57, 0.2);
    }
</style>

<div class="container-fluid px-0">
    <div class="row mb-4 align-items-center g-3">
        <div class="col-12 col-md-7">
            <h2 class="page-header-title">Quản Lý Thực Đơn Nước Uống</h2>
            <p class="page-header-subtitle">Xem danh sách, thêm mới, tải ảnh .jpg từ máy tính hoặc chọn ảnh sản phẩm mới từ thư mục images.</p>
        </div>
        <div class="col-12 col-md-5 text-md-end d-flex flex-wrap justify-content-md-end gap-2">
            <a href="${pageContext.request.contextPath}/admin/drinks?view=categories" class="btn btn-brand-outline btn-sm">
                <i class="bi bi-tags me-1"></i>Danh mục, Combo &amp; Mùa
            </a>
            <a href="${pageContext.request.contextPath}/admin/recipes" class="btn btn-brand-outline btn-sm">
                <i class="bi bi-journal-text me-1"></i>Công thức nước
            </a>
            <a href="${pageContext.request.contextPath}/admin/drinks?action=new" class="btn btn-brand-primary btn-sm">
                <i class="bi bi-plus-circle me-1"></i>+ Thêm món mới
            </a>
        </div>
    </div>

    <div class="row g-4">
        <!-- Cột Danh sách đồ uống (Chiếm 8 phần cột trên màn hình lớn) -->
        <div class="col-12 col-lg-8">
            <div class="custom-card shadow-sm border-0" style="border-radius: 14px;">
                <div class="card-title-container d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3 border-bottom pb-2">
                    <h5 class="custom-card-title fw-bold text-dark mb-0"><i class="bi bi-list-stars me-2 text-warning"></i>Danh Sách Đồ Uống</h5>
                    <span class="badge bg-secondary-subtle text-dark border">
                        <c:choose>
                            <c:when test="${drinkPageResult.totalItems > 0}">
                                Hiển thị ${drinkPageResult.startItem}–${drinkPageResult.endItem} / ${drinkPageResult.totalItems} món
                            </c:when>
                            <c:otherwise>0 món</c:otherwise>
                        </c:choose>
                    </span>
                </div>

                <!-- Thanh tìm kiếm kết hợp (Tên món, Danh mục, Trạng thái) & phân trang đồ uống -->
                <form action="${pageContext.request.contextPath}/admin/drinks" method="get"
                      class="row g-2 align-items-end mb-3 p-3 bg-light rounded-3 border" aria-label="Tìm kiếm đồ uống">
                    <div class="col-12 col-sm-6 col-xl-4">
                        <label for="drinkKeyword" class="form-label small fw-semibold text-secondary mb-1">Tên đồ uống</label>
                        <input type="text" class="form-control form-control-sm" id="drinkKeyword" name="keyword"
                               value="<c:out value='${searchKeyword}' />" placeholder="Nhập tên món nước...">
                    </div>
                    <div class="col-6 col-sm-6 col-xl-2">
                        <label for="drinkCatFilter" class="form-label small fw-semibold text-secondary mb-1">Danh mục</label>
                        <select class="form-select form-select-sm" id="drinkCatFilter" name="categoryId">
                            <option value="" ${empty searchCategoryId ? 'selected' : ''}>Tất cả</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.maDanhMuc}" ${searchCategoryId == cat.maDanhMuc ? 'selected' : ''}>
                                    <c:out value="${cat.tenDanhMuc}" />
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-6 col-sm-4 col-xl-2">
                        <label for="drinkStatusFilter" class="form-label small fw-semibold text-secondary mb-1">Trạng thái</label>
                        <select class="form-select form-select-sm" id="drinkStatusFilter" name="status">
                            <option value="" ${empty searchDrinkStatus ? 'selected' : ''}>Tất cả</option>
                            <option value="DangBan" ${searchDrinkStatus == 'DangBan' ? 'selected' : ''}>Đang bán</option>
                            <option value="NgungBan" ${searchDrinkStatus == 'NgungBan' ? 'selected' : ''}>Ngừng bán</option>
                        </select>
                    </div>
                    <div class="col-6 col-sm-4 col-xl-2">
                        <label for="drinkPageSize" class="form-label small fw-semibold text-secondary mb-1">Hiển thị</label>
                        <select class="form-select form-select-sm" id="drinkPageSize" name="size" onchange="this.form.submit()">
                            <option value="5" ${drinkPageResult.pageSize == 5 ? 'selected' : ''}>5 / trang</option>
                            <option value="10" ${drinkPageResult.pageSize == 10 ? 'selected' : ''}>10 / trang</option>
                            <option value="20" ${drinkPageResult.pageSize == 20 ? 'selected' : ''}>20 / trang</option>
                        </select>
                    </div>
                    <div class="col-6 col-sm-4 col-xl-2 d-flex gap-1">
                        <button type="submit" class="btn btn-sm btn-warning fw-semibold text-dark flex-grow-1" style="min-height: 31px;">
                            <i class="bi bi-search me-1"></i>Tìm
                        </button>
                        <c:if test="${hasDrinkFilter || drinkPageResult.pageSize != 5}">
                            <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-sm btn-outline-secondary"
                               title="Đặt lại bộ lọc" aria-label="Đặt lại bộ lọc">
                                <i class="bi bi-arrow-counterclockwise"></i>
                            </a>
                        </c:if>
                    </div>
                </form>
                
                <div class="table-responsive">
                    <table class="table custom-table align-middle">
                        <thead>
                            <tr>
                                <th style="width: 80px;">Hình Ảnh</th>
                                <th>Tên Món</th>
                                <th>Danh Mục</th>
                                <th class="text-end">Giá Cơ Bản</th>
                                <th class="text-center">Trạng Thái</th>
                                <th class="text-center" style="width: 100px;">Thao Tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="drink" items="${drinks}">
                                <tr>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty drink.hinhAnh}">
                                                <c:set var="imgUrl" value="${drink.hinhAnh}" />
                                                <c:if test="${!drink.hinhAnh.startsWith('http') && !drink.hinhAnh.startsWith('data:') && !drink.hinhAnh.startsWith('/')}">
                                                    <c:set var="imgUrl" value="${pageContext.request.contextPath}/admin/images/${drink.hinhAnh}" />
                                                </c:if>
                                                <img src="${imgUrl}" class="rounded border shadow-sm" 
                                                     style="width: 60px; height: 60px; object-fit: cover;" 
                                                     alt="${drink.tenSanPham}"
                                                     onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${drink.hinhAnh}'; if(this.naturalWidth===0){this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';}">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="rounded border bg-light text-muted d-flex align-items-center justify-content-center shadow-sm" style="width: 60px; height: 60px;">
                                                    <i class="bi bi-cup-hot fs-4"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="fw-bold text-dark d-flex flex-wrap align-items-center gap-1">
                                            <span><c:out value="${drink.tenSanPham}" /></span>
                                            <c:if test="${drink.laCombo}">
                                                <span class="badge bg-warning text-dark rounded-pill" style="font-size: 0.7rem;">Combo</span>
                                            </c:if>
                                            <c:if test="${drink.noiBatTheoMua}">
                                                <span class="badge bg-info text-dark rounded-pill" style="font-size: 0.7rem;">
                                                    <i class="bi bi-stars me-1"></i><c:out value="${not empty drink.nhanSuKien ? drink.nhanSuKien : 'Theo mùa'}" />
                                                </span>
                                            </c:if>
                                        </div>
                                        <div class="text-muted text-truncate" style="max-width: 220px; font-size: 0.85rem;" title="<c:out value='${drink.moTa}' />">
                                            <c:out value="${not empty drink.moTa ? drink.moTa : 'Chưa có mô tả'}" />
                                        </div>
                                    </td>
                                    <td>
                                        <span class="badge bg-light text-dark border rounded-pill"><c:out value="${drink.category.tenDanhMuc}" /></span>
                                    </td>
                                    <td class="text-end fw-semibold text-success">
                                        <fmt:formatNumber value="${drink.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                    </td>
                                    <td class="text-center">
                                        <c:choose>
                                            <c:when test="${drink.trangThai == 'DangBan'}">
                                                <span class="badge-active"><i class="bi bi-check-circle-fill me-1"></i>Đang bán</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-inactive"><i class="bi bi-x-circle-fill me-1"></i>Ngừng bán</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-center">
                                        <!-- Nút sửa món (giữ bộ lọc & trang hiện tại) -->
                                        <c:url var="editDrinkUrl" value="/admin/drinks">
                                            <c:param name="action" value="edit" />
                                            <c:param name="id" value="${drink.maSanPham}" />
                                            <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}" /></c:if>
                                            <c:if test="${not empty searchCategoryId}"><c:param name="categoryId" value="${searchCategoryId}" /></c:if>
                                            <c:if test="${not empty searchDrinkStatus}"><c:param name="status" value="${searchDrinkStatus}" /></c:if>
                                            <c:param name="page" value="${drinkPageResult.page}" />
                                            <c:param name="size" value="${drinkPageResult.pageSize}" />
                                        </c:url>
                                        <a href="${editDrinkUrl}" 
                                           class="btn btn-sm btn-outline-warning action-btn" title="Chỉnh sửa thông tin & ảnh">
                                            <i class="bi bi-pencil-square"></i>
                                        </a>
                                        <!-- Nút xóa món -->
                                        <a href="${pageContext.request.contextPath}/admin/drinks?action=delete&id=${drink.maSanPham}" 
                                           class="btn btn-sm btn-outline-danger action-btn" title="Xóa"
                                           onclick="return confirm('Bạn có chắc chắn muốn xóa món nước này không?');">
                                            <i class="bi bi-trash"></i>
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty drinks}">
                                <tr>
                                    <td colspan="6" class="text-center py-5 text-muted">
                                        <i class="bi bi-search fs-1 d-block mb-3 text-secondary"></i>
                                        <c:choose>
                                            <c:when test="${hasDrinkFilter}">
                                                <div class="fw-semibold text-dark mb-1">Không tìm thấy đồ uống nào phù hợp với tiêu chí lọc.</div>
                                                <div class="small mb-3">Hãy thử đổi tên món, danh mục hoặc trạng thái kinh doanh.</div>
                                                <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                                    <i class="bi bi-arrow-counterclockwise me-1"></i>Xóa bộ lọc
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                Chưa có đồ uống nào trong cơ sở dữ liệu. Hãy thêm món mới bên cạnh!
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>

                <!-- Phân trang Đồ uống -->
                <c:if test="${drinkPageResult.totalPages > 1}">
                    <nav aria-label="Phân trang đồ uống" class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3 pt-2 border-top">
                        <small class="text-muted">Trang <strong>${drinkPageResult.page}</strong> / ${drinkPageResult.totalPages} (${drinkPageResult.totalItems} món)</small>
                        <ul class="pagination pagination-sm mb-0">
                            <c:url var="prevDrinkUrl" value="/admin/drinks">
                                <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}" /></c:if>
                                <c:if test="${not empty searchCategoryId}"><c:param name="categoryId" value="${searchCategoryId}" /></c:if>
                                <c:if test="${not empty searchDrinkStatus}"><c:param name="status" value="${searchDrinkStatus}" /></c:if>
                                <c:param name="size" value="${drinkPageResult.pageSize}" />
                                <c:param name="page" value="${drinkPageResult.page - 1}" />
                            </c:url>
                            <li class="page-item ${!drinkPageResult.hasPrevious ? 'disabled' : ''}">
                                <a class="page-link" href="${drinkPageResult.hasPrevious ? prevDrinkUrl : '#'}" aria-label="Trang trước">&laquo; Trước</a>
                            </li>

                            <c:forEach begin="1" end="${drinkPageResult.totalPages}" var="p">
                                <c:url var="pDrinkUrl" value="/admin/drinks">
                                    <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}" /></c:if>
                                    <c:if test="${not empty searchCategoryId}"><c:param name="categoryId" value="${searchCategoryId}" /></c:if>
                                    <c:if test="${not empty searchDrinkStatus}"><c:param name="status" value="${searchDrinkStatus}" /></c:if>
                                    <c:param name="size" value="${drinkPageResult.pageSize}" />
                                    <c:param name="page" value="${p}" />
                                </c:url>
                                <li class="page-item ${p == drinkPageResult.page ? 'active' : ''}">
                                    <a class="page-link" href="${pDrinkUrl}">${p}</a>
                                </li>
                            </c:forEach>

                            <c:url var="nextDrinkUrl" value="/admin/drinks">
                                <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}" /></c:if>
                                <c:if test="${not empty searchCategoryId}"><c:param name="categoryId" value="${searchCategoryId}" /></c:if>
                                <c:if test="${not empty searchDrinkStatus}"><c:param name="status" value="${searchDrinkStatus}" /></c:if>
                                <c:param name="size" value="${drinkPageResult.pageSize}" />
                                <c:param name="page" value="${drinkPageResult.page + 1}" />
                            </c:url>
                            <li class="page-item ${!drinkPageResult.hasNext ? 'disabled' : ''}">
                                <a class="page-link" href="${drinkPageResult.hasNext ? nextDrinkUrl : '#'}" aria-label="Trang sau">Sau &raquo;</a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>

        <!-- Cột Form thêm / cập nhật đồ uống & Chỉnh sửa ảnh -->
        <div class="col-12 col-lg-4">
            <div class="form-card shadow-sm border-0" style="border-radius: 14px;">
                <h5 class="fw-bold mb-4 border-bottom pb-2 text-dark">
                    <c:choose>
                        <c:when test="${isEdit}">
                            <i class="bi bi-pencil-square text-warning me-2"></i>Cập Nhật Đồ Uống & Ảnh .JPG
                        </c:when>
                        <c:otherwise>
                            <i class="bi bi-plus-circle-fill text-success me-2"></i>Thêm Món Nước Mới
                        </c:otherwise>
                    </c:choose>
                </h5>

                <form id="drinkInlineForm" action="${pageContext.request.contextPath}/admin/drinks" method="post"
                      onsubmit="return CowImageValidator.validateTextInput('hinhAnh', 'drinkImageError');">
                    <!-- Truyền ID và Hành động tương ứng -->
                    <c:choose>
                        <c:when test="${isEdit}">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="id" value="${selectedDrink.maSanPham}">
                        </c:when>
                        <c:otherwise>
                            <input type="hidden" name="action" value="insert">
                        </c:otherwise>
                    </c:choose>

                    <!-- Tên sản phẩm -->
                    <div class="mb-3">
                        <label for="tenSanPham" class="form-label fw-semibold">Tên món nước <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="tenSanPham" name="tenSanPham" 
                               placeholder="Ví dụ: Cà Phê Sữa Đá" value="${selectedDrink.tenSanPham}" required>
                    </div>

                    <!-- Danh mục sản phẩm -->
                    <div class="mb-3">
                        <label for="maDanhMuc" class="form-label fw-semibold">Danh mục thực đơn <span class="text-danger">*</span></label>
                        <select class="form-select" id="maDanhMuc" name="maDanhMuc" required>
                            <option value="" disabled ${empty selectedDrink ? 'selected' : ''}>-- Chọn danh mục --</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.maDanhMuc}" ${selectedDrink.category.maDanhMuc == cat.maDanhMuc ? 'selected' : ''}>
                                    ${cat.tenDanhMuc}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <!-- Giá cơ bản -->
                    <div class="mb-3">
                        <label for="giaCoBan" class="form-label fw-semibold">Giá cơ bản (đ) <span class="text-danger">*</span></label>
                        <input type="number" class="form-control" id="giaCoBan" name="giaCoBan" min="0" step="500"
                               placeholder="Ví dụ: 29000" value="${isEdit ? String.format('%.0f', selectedDrink.giaCoBan) : ''}" required>
                    </div>

                    <!-- CHỈNH SỬA & CHỌN ẢNH LY COFFEE -->
                    <div class="mb-3">
                        <label for="hinhAnh" class="form-label fw-semibold">
                            <i class="bi bi-image text-warning me-1"></i>Hình ảnh ly Coffee / Đồ uống (.JPG, .PNG)
                        </label>

                        <!-- Khung xem trước ảnh trực tiếp -->
                        <div class="text-center p-2 mb-2 bg-light rounded border">
                            <c:set var="previewSrc" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                            <c:if test="${not empty selectedDrink.hinhAnh}">
                                <c:choose>
                                    <c:when test="${selectedDrink.hinhAnh.startsWith('http') || selectedDrink.hinhAnh.startsWith('data:') || selectedDrink.hinhAnh.startsWith('/')}">
                                        <c:set var="previewSrc" value="${selectedDrink.hinhAnh}" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="previewSrc" value="${pageContext.request.contextPath}/admin/images/${selectedDrink.hinhAnh}" />
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                            <img id="drinkImagePreview" src="${previewSrc}" class="rounded border shadow-sm mb-1" 
                                 style="height: 120px; width: 120px; object-fit: cover;" 
                                 alt="Xem trước ảnh món" 
                                 onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${selectedDrink.hinhAnh}'; if(this.naturalWidth===0){this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';}">
                            <small class="d-block text-muted" style="font-size: 0.78rem;">Hình ảnh sẽ hiển thị trên thực đơn khách & trang nhân viên</small>
                        </div>

                        <!-- 1. Tải ảnh từ máy tính (Chỉ nhận .png, .jpg, .jpeg) -->
                        <div class="mb-2">
                            <label for="imageFileInput" class="form-label small text-secondary fw-semibold mb-1">
                                <i class="bi bi-upload me-1 text-primary"></i>1. Tải ảnh từ máy tính (chỉ .PNG, .JPG, tối đa 5MB):
                            </label>
                            <input type="file" id="imageFileInput" accept=".png,.jpg,.jpeg,image/png,image/jpeg"
                                   class="form-control form-control-sm" onchange="handleFileUpload(this)">
                        </div>

                        <!-- 2. Ô nhập tên file trong thư mục images/ hoặc URL ảnh -->
                        <div class="mb-2">
                            <label for="hinhAnh" class="form-label small text-secondary fw-semibold mb-1">
                                <i class="bi bi-link-45deg me-1 text-primary"></i>2. Hoặc nhập tên file / URL đuôi .png, .jpg:
                            </label>
                            <input type="text" class="form-control form-control-sm" id="hinhAnh" name="hinhAnh" 
                                   placeholder="VD: ca-phe-sua.jpg, tra-dao.png, combo-uong-chill.jpg" 
                                   value="<c:out value='${selectedDrink.hinhAnh}' />"
                                   oninput="updateImagePreview(this.value)"
                                   onblur="CowImageValidator.validateTextInput('hinhAnh', 'drinkImageError')">
                            <div id="drinkImageError" class="alert alert-danger py-2 px-3 small mt-2 mb-0 d-none" role="alert"></div>
                        </div>

                        <!-- 3. Bộ sưu tập chọn nhanh 13 mẫu ảnh đồ uống chuẩn định lượng (.jpg) -->
                        <label class="form-label small text-secondary fw-semibold mb-1">
                            <i class="bi bi-grid-fill me-1 text-warning"></i>3. Chọn nhanh ảnh đồ uống chuẩn mới (.jpg):
                        </label>
                        <div class="d-flex flex-wrap gap-2 p-2 bg-light rounded border" style="max-height: 200px; overflow-y: auto;">
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('ca-phe-sua.jpg')" title="Cà phê sữa">
                                <img src="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" alt="Cà phê sữa" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Cà phê sữa</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('ca-phe-den.jpg')" title="Cà phê đen">
                                <img src="${pageContext.request.contextPath}/images/ca-phe-den.jpg" alt="Cà phê đen" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Cà phê đen</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('ca-phe-muoi.jpg')" title="Cà phê muối">
                                <img src="${pageContext.request.contextPath}/images/ca-phe-muoi.jpg" alt="Cà phê muối" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Cà phê muối</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('bac-xiu.jpg')" title="Bạc xỉu">
                                <img src="${pageContext.request.contextPath}/images/bac-xiu.jpg" alt="Bạc xỉu" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Bạc xỉu</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('matcha-latte.jpg')" title="Matcha latte">
                                <img src="${pageContext.request.contextPath}/images/matcha-latte.jpg" alt="Matcha latte" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Matcha latte</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('cacao-sua.jpg')" title="Cacao sữa">
                                <img src="${pageContext.request.contextPath}/images/cacao-sua.jpg" alt="Cacao sữa" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Cacao sữa</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('cacao-sua-muoi.jpg')" title="Cacao sữa muối">
                                <img src="${pageContext.request.contextPath}/images/cacao-sua-muoi.jpg" alt="Cacao sữa muối" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Cacao muối</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('tra-dao.jpg')" title="Trà đào">
                                <img src="${pageContext.request.contextPath}/images/tra-dao.jpg" alt="Trà đào" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Trà đào</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('tra-sua-hoang-kim.jpg')" title="Trà sữa hoàng kim">
                                <img src="${pageContext.request.contextPath}/images/tra-sua-hoang-kim.jpg" alt="Trà sữa hoàng kim" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">TS Hoàng Kim</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('sua-chua-viet-quat.jpg')" title="Sữa chua việt quất">
                                <img src="${pageContext.request.contextPath}/images/sua-chua-viet-quat.jpg" alt="Sữa chua việt quất" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">SC Việt quất</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('sua-chua-dao.jpg')" title="Sữa chua đào">
                                <img src="${pageContext.request.contextPath}/images/sua-chua-dao.jpg" alt="Sữa chua đào" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">SC Đào</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('sua-chua-dau.jpg')" title="Sữa chua dâu">
                                <img src="${pageContext.request.contextPath}/images/sua-chua-dau.jpg" alt="Sữa chua dâu" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">SC Dâu</small>
                            </button>
                            <button type="button" class="preset-img-card btn p-1 border rounded bg-white text-center"
                                    onclick="selectPresetImage('combo-uong-chill.jpg')" title="Combo uống chill">
                                <img src="${pageContext.request.contextPath}/images/combo-uong-chill.jpg" alt="Combo uống chill" class="rounded" style="width: 46px; height: 46px; object-fit: cover;">
                                <small class="d-block text-truncate fw-semibold mt-1" style="max-width: 62px; font-size: 0.68rem;">Combo chill</small>
                            </button>
                        </div>
                    </div>

                    <input type="hidden" name="seasonalFieldsPresent" value="true">
                    <div class="mb-3 p-2 rounded border bg-light">
                        <div class="form-check form-switch mb-2">
                            <input class="form-check-input" type="checkbox" role="switch" id="inlineNoiBatTheoMua" name="noiBatTheoMua" value="true" ${selectedDrink.noiBatTheoMua ? 'checked' : ''}>
                            <label class="form-check-label small fw-semibold" for="inlineNoiBatTheoMua">Đưa lên mục Đồ uống Theo Mùa / Event</label>
                        </div>
                        <div class="row g-2">
                            <div class="col-8">
                                <input type="text" class="form-control form-control-sm" name="nhanSuKien" placeholder="Nhãn sự kiện (VD: Best Seller Mùa Hè)" value="<c:out value='${selectedDrink.nhanSuKien}' />">
                            </div>
                            <div class="col-4">
                                <input type="number" class="form-control form-control-sm" name="thuTuTheoMua" min="0" placeholder="Thứ tự" value="${not empty selectedDrink ? selectedDrink.thuTuTheoMua : 0}">
                            </div>
                        </div>
                    </div>

                    <!-- Trạng thái bán -->
                    <div class="mb-3">
                        <label for="trangThai" class="form-label fw-semibold">Trạng thái bán</label>
                        <select class="form-select" id="trangThai" name="trangThai">
                            <option value="DangBan" ${selectedDrink.trangThai == 'DangBan' ? 'selected' : ''}>Đang bán</option>
                            <option value="NgungBan" ${selectedDrink.trangThai == 'NgungBan' ? 'selected' : ''}>Ngừng bán</option>
                        </select>
                    </div>

                    <!-- Mô tả sản phẩm -->
                    <div class="mb-4">
                        <label for="moTa" class="form-label fw-semibold">Mô tả sản phẩm</label>
                        <textarea class="form-control" id="moTa" name="moTa" rows="3" 
                                  placeholder="Mô tả nguyên liệu, hương vị món...">${selectedDrink.moTa}</textarea>
                    </div>

                    <!-- Nút gửi -->
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-coffee flex-grow-1 py-2 fw-bold">
                            <i class="bi bi-cloud-arrow-up-fill me-2"></i>Lưu thông tin món
                        </button>
                        <c:if test="${isEdit}">
                            <a href="${pageContext.request.contextPath}/admin/drinks" class="btn btn-outline-secondary py-2">
                                Hủy
                            </a>
                        </c:if>
                    </div>
                </form>
            </div>
        </div>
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
</script>

<!-- Nhúng Footer dùng chung -->
<jsp:include page="common/footer.jsp" />
