<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not empty bestSellerDrinks}">
    <section id="bestSellerSection" class="glass-panel p-3 p-md-4 mb-4" aria-label="Món Best Seller được yêu thích"
             style="border: 1px solid rgba(255, 193, 7, 0.55); background: linear-gradient(135deg, rgba(255, 251, 235, 0.96) 0%, rgba(255, 255, 255, 0.98) 100%);">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
            <div>
                <span class="badge rounded-pill px-3 py-1 mb-1 fw-bold"
                      style="background-color: rgba(255, 193, 7, 0.25); color: #7c4d00;">
                    <i class="bi bi-fire me-1" aria-hidden="true"></i>Top ${bestSellerDrinks.size()} Bán Chạy Nhất
                </span>
                <h3 class="fw-bold mb-0 h5" style="color: var(--card-text);">
                    Mục Best Seller Được Yêu Thích
                </h3>
                <p class="text-muted small mb-0 mt-1">Tổng hợp tự động theo lượt đặt thực tế tại The Cow Coffee</p>
            </div>
            <button type="button" class="btn btn-sm rounded-pill fw-semibold px-3"
                    style="background-color: rgba(24, 53, 41, 0.08); color: var(--primary-color);"
                    onclick="selectCategory('best-seller', document.querySelector('.category-pill[data-category=&quot;best-seller&quot;]'))">
                Xem lọc Best Seller
            </button>
        </div>

        <div class="row g-2 g-sm-3">
            <c:forEach var="bDrink" items="${bestSellerDrinks}">
                <c:set var="bImgUrl" value="${pageContext.request.contextPath}/images/ca-phe-sua.jpg" />
                <c:if test="${not empty bDrink.hinhAnh}">
                    <c:choose>
                        <c:when test="${bDrink.hinhAnh.startsWith('http') || bDrink.hinhAnh.startsWith('data:') || bDrink.hinhAnh.startsWith('/')}">
                            <c:set var="bImgUrl" value="${bDrink.hinhAnh}" />
                        </c:when>
                        <c:otherwise>
                            <c:set var="bImgUrl" value="${pageContext.request.contextPath}/images/${bDrink.hinhAnh}" />
                        </c:otherwise>
                    </c:choose>
                </c:if>
                <div class="col-6 col-md-4 col-lg-3">
                    <div class="bg-white rounded-4 border p-2 h-100 d-flex flex-column shadow-sm" style="border-color: rgba(255, 193, 7, 0.35) !important;">
                        <div class="position-relative overflow-hidden rounded-3 mb-2" style="height: 155px; background-color: var(--input-bg);">
                            <img src="${bImgUrl}" class="w-100 h-100" style="object-fit: cover;" alt="<c:out value='${bDrink.tenSanPham}' />"
                                 loading="lazy" decoding="async"
                                 onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                            <button type="button"
                                    class="btn-ask-drink"
                                    data-name="<c:out value='${bDrink.tenSanPham}' escapeXml='true'/>"
                                    title="Hỏi nhân viên về món này"
                                    onclick="openChatWithDrink(this.getAttribute('data-name'))">
                                <i class="bi bi-chat-dots-fill"></i>
                                <span>Hỏi món</span>
                            </button>
                            <div class="position-absolute top-0 start-0 p-2 d-flex flex-wrap gap-1" style="z-index: 2; max-width: calc(100% - 96px);">
                                <span class="badge rounded-pill badge-best-seller shadow-sm">
                                    <i class="bi bi-fire me-1" aria-hidden="true"></i>Best Seller
                                </span>
                                <c:if test="${bDrink.laCombo}">
                                    <span class="badge rounded-pill bg-success text-white shadow-sm" style="font-size: 0.68rem;">Combo</span>
                                </c:if>
                            </div>
                        </div>
                        <div class="px-1 flex-grow-1 d-flex flex-column justify-content-between">
                            <div>
                                <h6 class="fw-bold mb-1 text-truncate-2" style="color: var(--card-text);">
                                    <c:out value="${bDrink.tenSanPham}" />
                                </h6>
                                <c:if test="${bDrink.laCombo && not empty bDrink.comboItems}">
                                    <p class="small text-muted mb-2" style="font-size: 0.74rem;">
                                        <i class="bi bi-box-seam me-1 text-success" aria-hidden="true"></i>
                                        <c:forEach var="ci" items="${bDrink.comboItems}" varStatus="st">
                                            ${ci.soLuong}x <c:out value="${ci.childDrink.tenSanPham}" />${!st.last ? ' + ' : ''}
                                        </c:forEach>
                                    </p>
                                </c:if>
                            </div>
                            <div class="d-flex flex-column flex-sm-row justify-content-between align-items-stretch align-items-sm-center gap-2 pt-1">
                                <div>
                                    <c:if test="${bDrink.laCombo && not empty bDrink.giaGocCombo && bDrink.giaGocCombo > bDrink.giaCoBan}">
                                        <small class="text-muted text-decoration-line-through d-block" style="font-size: 0.74rem; line-height: 1;">
                                            <fmt:formatNumber value="${bDrink.giaGocCombo}" type="number" maxFractionDigits="0" />đ
                                        </small>
                                    </c:if>
                                    <span class="fw-bold cow-price">
                                        <fmt:formatNumber value="${bDrink.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0" />
                                    </span>
                                </div>
                                <button type="button"
                                        data-id="${bDrink.maSanPham}"
                                        data-name="<c:out value='${bDrink.tenSanPham}' escapeXml='true'/>"
                                        data-price="${bDrink.giaCoBan}"
                                        data-combo="${bDrink.laCombo}"
                                        data-img="<c:out value='${bImgUrl}' escapeXml='true'/>"
                                        onclick="handleSelectDrinkBtn(this, event)"
                                        class="btn btn-coffee btn-sm px-3 rounded-pill btn-add-drink-mobile"
                                        style="min-height: 36px;">
                                    <i class="bi bi-plus-lg me-1" style="pointer-events: none;"></i><span style="pointer-events: none;">Chọn</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
</c:if>
