<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
    // Bảo vệ: Nếu truy cập trực tiếp file JSP thay vì qua Servlet /cart
    if (request.getAttribute("menuMode") == null) {
        String qs = request.getQueryString();
        response.sendRedirect(request.getContextPath() + "/cart" + (qs != null && !qs.isEmpty() ? "?" + qs : ""));
        return;
    }
%>
                <!DOCTYPE html>
                <html lang="vi">

                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Giỏ Hàng - The Cow Coffee</title>
                    <link rel="icon" type="image/png"
                        href="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png">
                    <!-- Google Fonts: Outfit & Plus Jakarta Sans -->
                    <link rel="preconnect" href="https://fonts.googleapis.com">
                    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                    <link
                        href="https://fonts.googleapis.com/css2?family=Outfit:wght@400;500;600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap"
                        rel="stylesheet">
                    <!-- Bootstrap 5 CSS -->
                    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
                        rel="stylesheet">
                    <!-- Bootstrap Icons -->
                    <link rel="stylesheet"
                        href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

                    <style>
                        /* Design Tokens: The Cow Coffee (Warm Cream + Forest Green + Bronze) */
                        :root {
                            --primary-color: #183529;
                            --primary-hover: #1e3932;
                            --accent-color: #c29b62;
                            --accent-bronze: #b5835a;
                            --bg-color: #f4efe6;
                            --card-bg: #ffffff;
                            --card-text: #1f1916;
                            --text-muted: #6c625a;
                            --border-color: #e6dfd5;
                            --pill-border: #dcd5cb;
                            --warm-sand: #f6efe2;
                            --warm-sand-border: #e7d8bf;
                            --qr-green-bg: #edf5f0;
                            --qr-green-border: #c3dccb;
                            --shadow-color: rgba(31, 25, 22, 0.06);
                            --input-bg: #f5f2ec;
                            --pill-bg: #ffffff;
                            --pill-text: #1f1916;
                        }

                        body {
                            font-family: 'Plus Jakarta Sans', 'Outfit', -apple-system, BlinkMacSystemFont, sans-serif;
                            background-color: var(--bg-color);
                            color: var(--card-text);
                            min-height: 100vh;
                            overflow-x: hidden;
                        }

                        /* Header The Cow Coffee */
                        .cow-header {
                            background-color: var(--primary-color);
                            border-bottom: 1px solid rgba(194, 155, 98, 0.25);
                            z-index: 1020;
                            position: sticky;
                            top: 0;
                        }

                        .brand-logo-img {
                            width: 44px;
                            height: 44px;
                            border-radius: 50%;
                            object-fit: cover;
                            flex-shrink: 0;
                            border: 2px solid rgba(194, 155, 98, 0.55);
                            background-color: #c29b62;
                        }

                        .header-open-pill {
                            display: inline-flex;
                            align-items: center;
                            gap: 7px;
                            padding: 7px 14px;
                            border-radius: 999px;
                            border: 1px solid rgba(194, 155, 98, 0.55);
                            background-color: rgba(255, 255, 255, 0.08);
                            color: #f8f6f2;
                            font-size: 0.86rem;
                            font-weight: 600;
                            white-space: nowrap;
                            text-decoration: none;
                            transition: background-color 0.2s ease, transform 0.15s ease;
                        }

                        .header-open-pill:hover {
                            background-color: rgba(255, 255, 255, 0.16);
                            color: #ffffff;
                        }

                        @media (max-width: 575.98px) {
                            .cow-header {
                                padding-top: 10px !important;
                                padding-bottom: 10px !important;
                            }

                            .brand-logo-img {
                                width: 32px;
                                height: 32px;
                            }

                            .cow-brand-title {
                                font-size: 0.88rem !important;
                            }

                            .cow-brand-sub {
                                display: none !important;
                            }

                            .header-open-pill {
                                padding: 5px 9px;
                                font-size: 0.72rem;
                                gap: 4px;
                            }

                            #headerTablePill {
                                max-width: 132px;
                                overflow: hidden;
                            }

                            #headerTablePillText {
                                overflow: hidden;
                                text-overflow: ellipsis;
                            }
                        }

                        .glass-card {
                            background: var(--card-bg);
                            border: 1px solid var(--border-color);
                            border-radius: 16px;
                            box-shadow: 0 4px 16px var(--shadow-color);
                            transition: transform 0.25s cubic-bezier(0.165, 0.84, 0.44, 1),
                                border-color 0.25s ease,
                                box-shadow 0.25s ease;
                            overflow: hidden;
                            height: 100%;
                        }

                        .glass-card:hover {
                            transform: translateY(-3px);
                            border-color: rgba(24, 53, 41, 0.35);
                            box-shadow: 0 10px 24px rgba(31, 25, 22, 0.10);
                        }

                        .glass-panel {
                            background: var(--card-bg);
                            border: 1px solid var(--border-color);
                            border-radius: 16px;
                            box-shadow: 0 4px 18px var(--shadow-color);
                        }

                        .sticky-cart-panel {
                            position: sticky;
                            top: 96px;
                            max-height: calc(100vh - 120px);
                            overflow-y: auto;
                        }

                        /* Drink Image Hover zoom */
                        .drink-img-wrapper {
                            position: relative;
                            overflow: hidden;
                            height: 190px;
                            background-color: var(--input-bg);
                        }

                        .drink-img {
                            width: 100%;
                            height: 100%;
                            object-fit: cover;
                            transition: transform 0.45s ease;
                        }

                        .glass-card:hover .drink-img {
                            transform: scale(1.04);
                        }

                        .text-truncate-2 {
                            display: -webkit-box;
                            -webkit-line-clamp: 2;
                            -webkit-box-orient: vertical;
                            overflow: hidden;
                        }

                        /* Buttons & Badges */
                        .btn-coffee {
                            background-color: var(--primary-color);
                            border: 1px solid var(--primary-color);
                            color: #ffffff !important;
                            font-weight: 600;
                            border-radius: 999px;
                            padding: 8px 18px;
                            transition: background-color 0.2s ease, transform 0.15s ease, box-shadow 0.2s ease;
                        }

                        .btn-coffee:hover {
                            background-color: var(--primary-hover);
                            border-color: var(--primary-hover);
                            transform: translateY(-1px);
                            box-shadow: 0 6px 16px rgba(24, 53, 41, 0.22);
                        }

                        .btn-coffee:disabled {
                            opacity: 0.65;
                            transform: none;
                            box-shadow: none;
                        }

                        .btn-bronze {
                            background-color: var(--accent-color);
                            border: 1px solid var(--accent-color);
                            color: #ffffff !important;
                            font-weight: 700;
                            transition: background-color 0.2s ease, border-color 0.2s ease;
                        }

                        .btn-bronze:hover {
                            background-color: var(--accent-bronze);
                            border-color: var(--accent-bronze);
                            color: #ffffff !important;
                        }

                        .category-pill {
                            background: var(--pill-bg);
                            border: 1px solid var(--pill-border);
                            color: var(--pill-text);
                            border-radius: 999px;
                            padding: 7px 18px;
                            font-weight: 600;
                            transition: all 0.2s ease;
                            cursor: pointer;
                            white-space: nowrap;
                            font-size: 0.88rem;
                        }

                        .category-pill:hover {
                            border-color: var(--primary-color);
                            color: var(--primary-color);
                        }

                        .category-pill.active {
                            background: var(--primary-color);
                            color: #ffffff;
                            border-color: var(--primary-color);
                            box-shadow: 0 4px 10px rgba(24, 53, 41, 0.18);
                        }

                        /* Form Inputs style */
                        .glass-input {
                            background: var(--input-bg);
                            border: 1px solid var(--border-color);
                            color: var(--card-text);
                            border-radius: 10px;
                            padding: 10px 14px;
                            transition: background-color 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
                        }

                        .glass-input:focus {
                            background: #ffffff;
                            border-color: var(--primary-color);
                            color: var(--card-text);
                            box-shadow: 0 0 0 0.2rem rgba(24, 53, 41, 0.12);
                            outline: none;
                        }

                        .glass-input[readonly] {
                            background-color: #ece7de !important;
                            color: var(--card-text);
                            border-color: rgba(24, 53, 41, 0.25);
                            cursor: not-allowed;
                        }

                        select.glass-input option {
                            background-color: #ffffff;
                            color: var(--card-text);
                        }

                        .glass-input::placeholder {
                            color: #938981;
                        }

                        .brand-title {
                            color: var(--card-text);
                            font-family: 'Outfit', 'Plus Jakarta Sans', sans-serif;
                            font-weight: 700;
                            letter-spacing: -0.02em;
                        }

                        .sand-summary-box {
                            background-color: var(--warm-sand);
                            border: 1px solid var(--warm-sand-border);
                            border-radius: 12px;
                        }

                        .qr-table-box {
                            background-color: var(--qr-green-bg);
                            border: 1px solid var(--qr-green-border);
                            border-radius: 12px;
                            color: var(--primary-color);
                        }

                        .cow-price {
                            color: var(--primary-color);
                        }

                        .btn-ask-drink {
                            position: absolute;
                            top: 10px;
                            right: 10px;
                            z-index: 3;
                            background: rgba(24, 53, 41, 0.88);
                            color: #ffffff;
                            border: 1px solid rgba(194, 155, 98, 0.7);
                            border-radius: 999px;
                            padding: 4px 10px;
                            font-size: 0.74rem;
                            font-weight: 600;
                            display: inline-flex;
                            align-items: center;
                            gap: 5px;
                            backdrop-filter: blur(4px);
                            cursor: pointer;
                            transition: background-color 0.2s ease, transform 0.15s ease;
                        }

                        .btn-ask-drink:hover {
                            background: var(--primary-color);
                            color: #ffffff;
                            transform: scale(1.04);
                        }

                        .btn-ask-drink:hover {
                            background: var(--primary-color);
                            color: #ffffff;
                            transform: scale(1.04);
                        }

                        /* Sơ đồ chọn chỗ ngồi (chỉ hiển thị tên bàn, không hiển thị trạng thái bàn) */
                        .seat-map-grid {
                            display: grid;
                            grid-template-columns: repeat(2, minmax(0, 1fr));
                            gap: 8px;
                        }

                        .seat-card {
                            border: 1.5px solid var(--border-color);
                            background-color: #ffffff;
                            border-radius: 12px;
                            padding: 10px 12px;
                            text-align: left;
                            cursor: pointer;
                            transition: all 0.16s ease;
                            display: flex;
                            align-items: center;
                            justify-content: space-between;
                            gap: 6px;
                            color: var(--card-text);
                        }

                        .seat-card:hover {
                            border-color: var(--primary-color);
                            background-color: #f4f9f6;
                        }

                        .seat-card.is-selected {
                            border-color: var(--primary-color);
                            background-color: var(--primary-color);
                            color: #ffffff !important;
                            box-shadow: 0 4px 12px rgba(24, 53, 41, 0.22);
                        }

                        /* Thẻ chọn phương thức thanh toán */
                        .payment-option-card {
                            border: 1.5px solid var(--border-color);
                            background-color: #ffffff;
                            border-radius: 12px;
                            padding: 11px 13px;
                            cursor: pointer;
                            transition: all 0.16s ease;
                            display: flex;
                            align-items: flex-start;
                            gap: 10px;
                        }

                        .payment-option-card:hover {
                            border-color: rgba(24, 53, 41, 0.45);
                        }

                        .payment-option-card.is-selected {
                            border-color: var(--primary-color);
                            background-color: #edf5f0;
                            box-shadow: 0 3px 10px rgba(24, 53, 41, 0.10);
                        }
                    </style>
                </head>

                <body>

                    <c:set var="menuBackUrl"
                        value="${pageContext.request.contextPath}/menu${menuMode == 'qr' && not empty scannedTable ? '?tableId=' : ''}${menuMode == 'qr' && not empty scannedTable ? scannedTable.maBan : ''}" />

                    <!-- Thanh tiêu đề The Cow Coffee -->
                    <header class="cow-header py-3 mb-4 shadow-sm">
                        <div class="container-fluid px-2 px-sm-3 px-md-4 px-xl-5 d-flex justify-content-between align-items-center gap-2"
                            style="max-width: 1480px;">
                            <a href="${menuBackUrl}"
                                class="d-flex align-items-center gap-2 gap-sm-3 min-w-0 text-decoration-none">
                                <img src="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png"
                                    alt="The Cow Coffee" width="44" height="44" class="brand-logo-img">
                                <div class="min-w-0" style="line-height: 1.2;">
                                    <h1 class="h4 m-0 fw-bold text-white cow-brand-title text-truncate"
                                        style="font-family: 'Outfit', 'Plus Jakarta Sans', sans-serif;">The Cow Coffee
                                    </h1>
                                    <small class="fw-semibold d-block cow-brand-sub text-truncate"
                                        style="color: var(--accent-color); font-size: 0.84rem;">Coffee and Chill</small>
                                </div>
                            </a>

                            <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                <a href="${menuBackUrl}" class="header-open-pill" id="backToMenuHeaderLink">
                                    <i class="bi bi-arrow-left" style="color: var(--accent-color);"></i>
                                    <span>Thực đơn</span>
                                </a>
                                <span class="header-open-pill" id="headerTablePill">
                                    <c:choose>
                                        <c:when test="${menuMode == 'qr' && not empty scannedTable}">
                                            <i class="bi bi-qr-code-scan" id="headerTablePillIcon"
                                                style="color: var(--accent-color);"></i>
                                            <span id="headerTablePillText">Tại quán •
                                                <c:out value="${scannedTable.tenBan}" />
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <i class="bi bi-bag-check-fill" id="headerTablePillIcon"
                                                style="color: var(--accent-color);"></i>
                                            <span id="headerTablePillText">Đặt Online • Mang về</span>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                                <span class="header-open-pill d-none d-md-inline-flex">
                                    <i class="bi bi-clock-fill" style="color: var(--accent-color);"></i>
                                    <span>Open: 7:00 - 22:00</span>
                                </span>
                            </div>
                        </div>
                    </header>

                    <div class="container-fluid px-3 px-md-4 px-xl-5 pb-5" style="max-width: 1320px;">
                        <!-- Báo lỗi nếu có -->
                        <c:if test="${not empty sessionScope.orderError}">
                            <div class="alert alert-danger alert-dismissible fade show border-0 glass-panel shadow mb-4 text-danger"
                                role="alert">
                                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                                <strong>Lỗi đặt món!</strong> ${sessionScope.orderError}
                                <% session.removeAttribute("orderError"); %>
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"
                                        aria-label="Close"></button>
                            </div>
                        </c:if>

                        <!-- Trạng thái Giỏ hàng trống -->
                        <div id="emptyCartPageState" class="glass-panel p-5 text-center mx-auto my-4"
                            style="max-width: 560px; display: none;">
                            <i class="bi bi-basket fs-1 d-block mb-3" style="color: var(--accent-color);"></i>
                            <h4 class="fw-bold mb-2 brand-title">Giỏ hàng của bạn đang trống</h4>
                            <p class="text-muted mb-4">Hãy quay lại thực đơn để chọn những món đồ uống yêu thích của bạn
                                nhé.</p>
                            <a href="${menuBackUrl}" id="emptyBackToMenuLink"
                                class="btn btn-coffee px-4 py-2 rounded-pill">
                                <i class="bi bi-cup-straw me-2"></i>Xem Thực Đơn &amp; Chọn Món
                            </a>
                        </div>

                        <div class="row g-4" id="cartContentRow">
                            <!-- CỘT TRÁI: Danh sách món đã chọn & Tổng tiền -->
                            <div class="col-12 col-lg-7">
                                <div class="glass-panel p-4 shadow-sm h-100">
                                    <div class="d-flex align-items-center justify-content-between mb-3 pb-2 border-bottom"
                                        style="border-color: var(--border-color) !important;">
                                        <h5 class="fw-bold mb-0 brand-title">
                                            <i class="bi bi-cart-check-fill me-2"
                                                style="color: var(--primary-color);"></i>Món đã chọn
                                        </h5>
                                        <button type="button" class="btn btn-sm btn-outline-danger border-0 p-1"
                                            id="clearCartBtn" title="Xóa tất cả món" style="display:none;"
                                            onclick="confirmClearCart()">
                                            <i class="bi bi-trash3 me-1"></i><small class="fw-semibold">Xóa hết</small>
                                        </button>
                                    </div>

                                    <!-- Danh sách món đặt nước uống -->
                                    <div id="cartItemsList" class="mb-3">
                                        <div class="text-center text-muted py-4" id="emptyCartMessage">
                                            <i class="bi bi-basket fs-2 d-block mb-2"
                                                style="color: var(--accent-color);"></i>
                                            Chưa chọn món nước nào.
                                        </div>
                                    </div>

                                    <!-- Tổng cộng chi phí tính toán -->
                                    <div class="sand-summary-box p-3 mb-0">
                                        <div class="d-flex justify-content-between align-items-center mb-1">
                                            <span class="text-muted small">Tạm tính:</span>
                                            <span class="fw-bold" style="color: var(--card-text);"
                                                id="drawerSubTotal">0đ</span>
                                        </div>
                                        <div class="d-flex justify-content-between align-items-center mb-2"
                                            id="discountRow" style="display: none !important;">
                                            <span class="text-danger small" id="discountLabel"><i
                                                    class="bi bi-percent me-1"></i>Giảm giá (0%):</span>
                                            <span class="fw-bold text-danger" id="drawerDiscount">-0đ</span>
                                        </div>
                                        <hr class="my-2" style="border-color: var(--warm-sand-border); opacity: 1;">
                                        <div class="d-flex justify-content-between align-items-center">
                                            <span class="fw-bold" style="color: var(--card-text);">Tổng thanh
                                                toán:</span>
                                            <span class="fs-4 fw-bold cow-price" id="drawerTotalSum">0đ</span>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- CỘT PHẢI: Thông tin khách hàng, Bàn & Thanh toán -->
                            <div class="col-12 col-lg-5">
                                <div class="glass-panel p-4 shadow-sm">
                                    <form action="${pageContext.request.contextPath}/place-order" method="POST"
                                        id="orderCheckoutForm" onsubmit="return validateCheckoutForm()">
                                        <h6 class="fw-bold mb-3 brand-title"><i class="bi bi-person-badge-fill me-2"
                                                style="color: var(--primary-color);"></i>Thông tin đặt hàng</h6>

                                        <!-- Tên khách hàng (Có tự động gợi ý & đồng bộ khóa theo SĐT DB) -->
                                        <div class="mb-3 position-relative">
                                            <label for="customerName" class="form-label text-muted small fw-bold">
                                                Tên khách hàng <span class="text-danger">*</span>
                                            </label>
                                            <input type="text" class="form-control glass-input w-100" id="customerName"
                                                name="customerName" placeholder="Nhập tên của bạn (Tự nhận diện SĐT)"
                                                required autocomplete="off">
                                            <div id="customerSuggestions"
                                                class="dropdown-menu shadow-lg w-100 p-0 mt-1 bg-white"
                                                style="display:none; position:absolute; top:100%; left:0; z-index:1060; max-height:220px; overflow-y:auto; border-radius: 12px; border: 1px solid var(--border-color);">
                                            </div>
                                            <div id="customerNameLockNote"
                                                class="mt-1 align-items-center justify-content-between gap-2 small"
                                                style="display:none;">
                                                <span class="text-muted"><i class="bi bi-lock-fill me-1"
                                                        style="color: var(--primary-color);"></i>Tên được đồng bộ cố
                                                    định theo SĐT đã lưu trong hệ thống</span>
                                                <button type="button" id="unlockPhoneBtn"
                                                    class="btn btn-link btn-sm p-0 fw-bold text-decoration-none flex-shrink-0"
                                                    style="color: var(--primary-color);"
                                                    onclick="resetLockedCustomerPhone()">
                                                    Đổi SĐT
                                                </button>
                                            </div>
                                            <div class="invalid-feedback text-danger" id="nameError"
                                                style="display:none;">Tên từ 2-50 kí tự tiếng Việt có dấu.</div>
                                        </div>

                                        <!-- Số điện thoại (Có gợi ý từ DB độc lập với autofill trình duyệt) -->
                                        <div class="mb-3 position-relative">
                                            <label for="customerPhone" class="form-label text-muted small fw-bold">
                                                Số điện thoại <span class="text-danger">*</span>
                                            </label>
                                            <div class="input-group">
                                                <input type="tel" class="form-control glass-input" id="customerPhone"
                                                    name="customerPhone" placeholder="Ví dụ: 0912345678" required
                                                    autocomplete="off" oninput="checkCustomerPoints(this.value)"
                                                    onchange="checkCustomerPoints(this.value)">
                                                <button type="button" class="btn fw-semibold px-3"
                                                    style="border: 1px solid var(--border-color); background: #ffffff; color: var(--card-text);"
                                                    onclick="checkCustomerPoints(document.getElementById('customerPhone').value)">
                                                    <i class="bi bi-search me-1"></i> Tra điểm
                                                </button>
                                            </div>
                                            <div id="phoneSuggestions"
                                                class="dropdown-menu shadow-lg w-100 p-0 mt-1 bg-white"
                                                style="display:none; position:absolute; top:100%; left:0; z-index:1060; max-height:220px; overflow-y:auto; border-radius: 12px; border: 1px solid var(--border-color);">
                                            </div>
                                            <div class="invalid-feedback text-danger" id="phoneError"
                                                style="display:none;">Số điện thoại không hợp lệ (10 số).</div>
                                            <small class="fw-bold d-block mt-1" id="customerStatusInfo"
                                                style="display:none; color: var(--primary-color);"></small>
                                        </div>

                                        <!-- Ô nhập điểm tích lũy để giảm giá -->
                                        <div class="mb-3 p-3 sand-summary-box">
                                            <div class="d-flex align-items-center justify-content-between mb-2 gap-2">
                                                <label for="usePointsInput" class="form-label fw-bold m-0 small"
                                                    style="color: var(--card-text);">
                                                    <i class="bi bi-gift-fill me-1"
                                                        style="color: var(--accent-color);"></i>Sử dụng điểm tích lũy
                                                    giảm giá
                                                </label>
                                                <span class="badge px-2 py-1 rounded-pill small fw-semibold"
                                                    id="userPointsBadge"
                                                    style="background-color: #ffffff; color: var(--text-muted); border: 1px solid var(--warm-sand-border);">
                                                    0 điểm khả dụng
                                                </span>
                                            </div>
                                            <small class="text-muted d-block mb-2" style="font-size: 0.82rem;">
                                                <i class="bi bi-info-circle me-1"></i>Tỷ lệ đổi: <strong>50 điểm = 7%
                                                    giảm giá</strong> (Cần tối thiểu 50 điểm, mốc tối đa 200 điểm/lần)
                                            </small>
                                            <div class="input-group input-group-sm">
                                                <input type="number" class="form-control glass-input bg-white"
                                                    id="usePointsInput" name="usePoints"
                                                    placeholder="Nhập điểm đổi (50, 100, 150, 200)" min="0" max="200"
                                                    step="50" value="0" oninput="updateCartUI()"
                                                    onchange="updateCartUI()">
                                                <button type="button" class="btn btn-bronze px-3"
                                                    onclick="setMaxPoints()">
                                                    Đổi tối đa
                                                </button>
                                            </div>
                                            <div class="mt-2" id="discountNoteContainer" style="display:none;">
                                                <span
                                                    class="badge bg-danger bg-opacity-10 text-danger border border-danger-subtle p-2 w-100 text-start font-monospace"
                                                    id="discountNote" style="font-size: 0.85rem;"></span>
                                            </div>
                                        </div>

                                        <c:choose>
                                            <c:when test="${menuMode == 'qr'}">
                                                <!-- Kênh đặt QR tại quán: Khách được tự do chọn Tại quán hoặc Mang về / Mang đi -->
                                                <input type="hidden" name="orderChannel" value="qr">
                                                <div class="mb-3">
                                                    <label for="orderType"
                                                        class="form-label text-muted small fw-bold">Hình thức phục vụ
                                                        <span class="text-danger">*</span></label>
                                                    <select class="form-select glass-input w-100 fw-bold" id="orderType"
                                                        name="orderType" onchange="toggleTableSelection()">
                                                        <option value="TaiCho" selected>Tại quán (Chọn số bàn)</option>
                                                        <option value="MangVe">Mang về / Mang đi</option>
                                                    </select>
                                                </div>

                                                <!-- Khối chọn chỗ ngồi / số bàn trực quan (Không hiển thị trạng thái bàn) -->
                                                <div class="mb-3" id="tableSelectionContainer">
                                                    <div class="d-flex justify-content-between align-items-center mb-2">
                                                        <label class="form-label text-muted small fw-bold mb-0">
                                                            <i class="bi bi-grid-3x3-gap-fill me-1"
                                                                style="color: var(--accent-color);"></i>Chọn chỗ ngồi /
                                                            Số bàn <span class="text-danger">*</span>
                                                        </label>
                                                        <span id="selectedSeatSummary" class="badge rounded-pill"
                                                            style="background-color: var(--qr-green-bg); color: var(--primary-color); border: 1px solid var(--qr-green-border);">
                                                            Chưa chọn bàn
                                                        </span>
                                                    </div>

                                                    <c:set var="targetIdStr" value="${scannedTable.maBan}" />
                                                    <c:set var="targetTenBan" value="${scannedTable.tenBan}" />

                                                    <input type="hidden" id="tableId" name="tableId"
                                                        value="${targetIdStr}"
                                                        data-table-name="<c:out value='${targetTenBan}' escapeXml='true'/>">

                                                    <c:if test="${not empty targetTenBan && not empty targetIdStr}">
                                                        <div id="qrDetectedTableBox"
                                                            class="qr-table-box p-3 mb-2 small d-flex align-items-center justify-content-between gap-2">
                                                            <div class="d-flex align-items-center gap-2 min-w-0">
                                                                <i class="bi bi-qr-code-scan fs-4 flex-shrink-0"
                                                                    style="color: var(--primary-color);"></i>
                                                                <div class="min-w-0">
                                                                    <strong class="d-block text-truncate">Đang ngồi:
                                                                        <span
                                                                            id="qrCurrentTableText">${targetTenBan}</span>
                                                                        <span id="qrTableSourceTag">(Quét
                                                                            QR)</span></strong>
                                                                    <small class="d-block text-muted"
                                                                        style="font-size: 0.74rem;">Bạn có thể đổi sang
                                                                        bàn khác nếu chuyển chỗ</small>
                                                                </div>
                                                            </div>
                                                            <button type="button"
                                                                class="btn btn-sm btn-outline-success rounded-pill px-2 py-1 flex-shrink-0 fw-semibold"
                                                                style="font-size: 0.74rem;"
                                                                onclick="toggleSeatPickerPanel()">
                                                                Đổi chỗ
                                                            </button>
                                                        </div>
                                                    </c:if>

                                                    <div id="seatPickerPanel"
                                                        style="${(not empty targetTenBan && not empty targetIdStr) ? 'display:none;' : ''}">
                                                        <div class="seat-map-grid" id="seatMapGrid">
                                                            <c:forEach var="t" items="${tables}">
                                                                <c:set var="isSelectedSeat"
                                                                    value="${not empty targetIdStr && (('' += targetIdStr) eq ('' += t.maBan))}" />
                                                                <button type="button"
                                                                    class="seat-card ${isSelectedSeat ? 'is-selected' : ''}"
                                                                    data-table-id="${t.maBan}"
                                                                    data-table-name="<c:out value='${t.tenBan}' escapeXml='true'/>"
                                                                    onclick="selectSeatCard(this)">
                                                                    <span
                                                                        class="fw-bold d-flex align-items-center justify-content-between w-100"
                                                                        style="font-size: 0.88rem;">
                                                                        <span><i
                                                                                class="bi bi-cup-hot me-1"></i>${t.tenBan}</span>
                                                                        <i
                                                                            class="bi bi-check-circle-fill seat-check-icon ${isSelectedSeat ? '' : 'd-none'}"></i>
                                                                    </span>
                                                                </button>
                                                            </c:forEach>
                                                        </div>
                                                        <small class="text-muted d-block mt-2"
                                                            style="font-size: 0.76rem;">
                                                            <i class="bi bi-info-circle me-1"></i>Chọn đúng chỗ ngồi để
                                                            nhân viên mang nước ra tận bàn.
                                                        </small>
                                                    </div>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <!-- Kênh đặt Online: Cố định Mang về / Đem về, không cho chọn bàn -->
                                                <input type="hidden" name="orderChannel" value="online">
                                                <input type="hidden" id="orderType" name="orderType" value="MangVe">
                                                <div class="mb-3">
                                                    <label class="form-label text-muted small fw-bold">
                                                        <i class="bi bi-bag-fill me-1"
                                                            style="color: var(--accent-color);"></i>Hình thức phục vụ
                                                    </label>
                                                    <div class="qr-table-box p-3 small d-flex align-items-start gap-2">
                                                        <i class="bi bi-bag-check-fill fs-4 flex-shrink-0"
                                                            style="color: var(--primary-color);"></i>
                                                        <div>
                                                            <strong class="d-block">Đặt Online — Chỉ Mang về / Đem
                                                                về</strong>
                                                            <small class="d-block text-muted"
                                                                style="font-size: 0.78rem;">
                                                                Nhận đồ uống tại quầy khi hoàn tất pha chế — không cần
                                                                chọn bàn.
                                                            </small>
                                                        </div>
                                                    </div>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>

                                        <!-- Ghi chú món nước -->
                                        <div class="mb-3">
                                            <label for="note" class="form-label text-muted small fw-bold">Ghi chú pha
                                                chế</label>
                                            <textarea class="form-control glass-input w-100" id="note" name="note"
                                                rows="2" placeholder="Ví dụ: Ít đá, ít ngọt..."></textarea>
                                        </div>

                                        <!-- Lựa chọn phương thức thanh toán -->
                                        <div class="mb-3" id="paymentMethodSection">
                                            <label class="form-label text-muted small fw-bold mb-2">
                                                <i class="bi bi-wallet2 me-1"
                                                    style="color: var(--accent-color);"></i>Phương thức thanh toán <span
                                                    class="text-danger">*</span>
                                            </label>
                                            <input type="hidden" id="paymentMethodInput" name="paymentMethod"
                                                value="TienMat">
                                            <input type="hidden" id="onlinePaymentTokenInput" name="onlinePaymentToken"
                                                value="">

                                            <div class="d-grid gap-2">
                                                <label class="payment-option-card is-selected" id="payCardCash"
                                                    onclick="selectPaymentMethod('TienMat')">
                                                    <input class="form-check-input mt-1 flex-shrink-0" type="radio"
                                                        name="paymentMethodRadio" value="TienMat" checked>
                                                    <div>
                                                        <div class="fw-bold small" style="color: var(--card-text);">
                                                            <i class="bi bi-cash-coin me-1 text-success"></i>Thanh toán
                                                            tiền mặt
                                                        </div>
                                                        <small class="text-muted d-block" style="font-size: 0.76rem;">
                                                            Gửi đơn ngay — nhân viên sẽ ra thu tiền mặt khi đem nước tới
                                                            cho bạn.
                                                        </small>
                                                    </div>
                                                </label>

                                                <label class="payment-option-card" id="payCardOnline"
                                                    onclick="selectPaymentMethod('Online')">
                                                    <input class="form-check-input mt-1 flex-shrink-0" type="radio"
                                                        name="paymentMethodRadio" value="Online">
                                                    <div>
                                                        <div class="fw-bold small" style="color: var(--card-text);">
                                                            <i class="bi bi-qr-code me-1 text-primary"></i>Thanh toán
                                                            Online (QR / Chuyển khoản)
                                                        </div>
                                                        <small class="text-muted d-block" style="font-size: 0.76rem;">
                                                            Thanh toán trước qua QR ngân hàng rồi đơn hàng mới được gửi
                                                            vào bếp.
                                                        </small>
                                                    </div>
                                                </label>
                                            </div>
                                        </div>

                                        <!-- Nơi chứa các input ẩn chứa giỏ hàng gửi lên server -->
                                        <div id="hiddenCartInputs"></div>

                                        <!-- Nút Đặt món -->
                                        <button type="button" id="submitOrderBtn" onclick="submitOrder()"
                                            class="btn btn-coffee w-100 py-3 fs-6 mt-2">
                                            <i class="bi bi-check2-circle me-2"></i> Đặt món (Thu tiền khi đem nước)
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- CowCartHelper: cartKey + SizePicker module -->
                    <script src="${pageContext.request.contextPath}/customer/js/customer-cart-helpers.js"></script>

                    <!-- Bootstrap 5 Bundle JS -->
                    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

                    <!-- Size M/L Picker Modal -->
                    <jsp:include page="common/drink-size-modal.jsp" />

                    <!-- Javascript xử lý hoạt động Menu, Giỏ hàng & Lọc dữ liệu -->
                    <script>
                        // Trạng thái giỏ hàng & điểm tích lũy
                        let cart = [];
                        let activeCategory = 'all';
                        let currentCustomerPoints = 0;

                        // Chuẩn hóa tiếng Việt không dấu (bao gồm đ/Đ -> d) để tìm kiếm & so khớp linh hoạt
                        function normalizeVi(str) {
                            if (!str) return "";
                            return String(str)
                                .normalize("NFD")
                                .replace(/[\u0300-\u036f]/g, "")
                                .replace(/[đĐ]/g, "d")
                                .toLowerCase()
                                .replace(/\s+/g, " ")
                                .trim();
                        }

                        // Escape HTML chống XSS khi render chuỗi vào markup
                        function escapeHtml(str) {
                            if (str === null || str === undefined) return "";
                            return String(str)
                                .replace(/&/g, "&amp;")
                                .replace(/</g, "&lt;")
                                .replace(/>/g, "&gt;")
                                .replace(/"/g, "&quot;")
                                .replace(/'/g, "&#39;");
                        }

                        // 1. Tải giỏ hàng từ sessionStorage (trang Giỏ hàng riêng)
                        document.addEventListener("DOMContentLoaded", function () {
                            document.addEventListener("hide.bs.modal", function (e) {
                                if (document.activeElement instanceof HTMLElement && e.target && e.target.contains(document.activeElement)) {
                                    document.activeElement.blur();
                                }
                            });
                            const tableSelect = document.getElementById("tableId");
                            let currentTableId = tableSelect ? tableSelect.value : "";

                            try {
                                localStorage.removeItem("coffee_cart");
                                localStorage.removeItem("coffee_cart_table_id");
                                localStorage.removeItem("coffee_table_id");
                                localStorage.removeItem("coffee_cust_name");
                                localStorage.removeItem("coffee_cust_phone");
                            } catch (e) { }

                            if (!IS_QR_MODE) {
                                sessionStorage.removeItem("coffee_cart_table_id");
                            }

                            if (sessionStorage.getItem("coffee_cart")) {
                                try {
                                    cart = JSON.parse(sessionStorage.getItem("coffee_cart"));
                                    // Migrate giỏ hàng cũ (không có cartKey) sang format mới
                                    if (typeof CowCartHelper !== 'undefined') {
                                        const defaultImg = '${pageContext.request.contextPath}/images/ca-phe-sua.jpg';
                                        cart = CowCartHelper.normalizeCartList(cart, defaultImg);
                                        sessionStorage.setItem("coffee_cart", JSON.stringify(cart));
                                    }
                                } catch (e) {
                                    cart = [];
                                }
                            }

                            if (IS_QR_MODE && currentTableId) {
                                sessionStorage.setItem("coffee_cart_table_id", currentTableId);
                            }

                            if (IS_QR_MODE) {
                                toggleTableSelection();
                            }
                            selectPaymentMethod("TienMat");

                            // Đảm bảo ô Tên và SĐT khách hàng luôn trống ban đầu
                            const nameInput = document.getElementById("customerName");
                            const phoneInput = document.getElementById("customerPhone");
                            if (nameInput) {
                                nameInput.value = "";
                                nameInput.readOnly = false;
                            }
                            if (phoneInput) phoneInput.value = "";

                            updateCartUI();

                            // Gợi ý khách hàng 2 chiều từ DB (Tên <-> SĐT) dùng DOM an toàn chống XSS
                            const nameSuggestionsEl = document.getElementById("customerSuggestions");
                            const phoneSuggestionsEl = document.getElementById("phoneSuggestions");
                            let nameSearchTimeout = null;
                            let phoneSearchTimeout = null;

                            function hideAllCustomerSuggestions() {
                                if (nameSuggestionsEl) {
                                    nameSuggestionsEl.style.display = "none";
                                    nameSuggestionsEl.textContent = "";
                                }
                                if (phoneSuggestionsEl) {
                                    phoneSuggestionsEl.style.display = "none";
                                    phoneSuggestionsEl.textContent = "";
                                }
                            }

                            function renderCustomerSuggestionList(container, customers, prioritizePhone) {
                                if (!container) return;
                                container.textContent = "";
                                customers.forEach(function (cust) {
                                    const item = document.createElement("button");
                                    item.type = "button";
                                    item.className = "dropdown-item py-2 px-3 border-bottom text-start d-flex align-items-center justify-content-between gap-2";

                                    const infoWrap = document.createElement("div");
                                    infoWrap.className = "min-w-0";

                                    const primaryLine = document.createElement("strong");
                                    primaryLine.className = "text-dark d-block text-truncate";
                                    const primaryIcon = document.createElement("i");
                                    primaryIcon.className = prioritizePhone ? "bi bi-telephone-fill text-success me-1" : "bi bi-person-circle text-success me-1";
                                    primaryLine.appendChild(primaryIcon);
                                    primaryLine.appendChild(document.createTextNode(prioritizePhone ? (cust.phone || "") : (cust.name || "")));

                                    const secondaryLine = document.createElement("small");
                                    secondaryLine.className = "text-muted d-block text-truncate";
                                    const secondaryIcon = document.createElement("i");
                                    secondaryIcon.className = prioritizePhone ? "bi bi-person me-1" : "bi bi-telephone me-1";
                                    secondaryLine.appendChild(secondaryIcon);
                                    secondaryLine.appendChild(document.createTextNode(prioritizePhone ? (cust.name || "") : (cust.phone || "")));

                                    infoWrap.appendChild(primaryLine);
                                    infoWrap.appendChild(secondaryLine);

                                    const pointsBadge = document.createElement("span");
                                    pointsBadge.className = "badge bg-success-subtle text-success border border-success-subtle px-2 py-1 rounded-pill small flex-shrink-0";
                                    pointsBadge.textContent = (cust.points || 0) + " điểm";

                                    item.appendChild(infoWrap);
                                    item.appendChild(pointsBadge);
                                    item.addEventListener("click", function () {
                                        selectSuggestedCustomer(cust.name || "", cust.phone || "");
                                    });

                                    container.appendChild(item);
                                });
                            }

                            function renderEmptySuggestionStatus(container, message) {
                                if (!container) return;
                                container.textContent = "";
                                const statusRow = document.createElement("div");
                                statusRow.className = "py-2 px-3 text-muted small d-flex align-items-center gap-2";
                                statusRow.style.cursor = "default";
                                statusRow.style.userSelect = "none";
                                const infoIcon = document.createElement("i");
                                infoIcon.className = "bi bi-info-circle flex-shrink-0";
                                infoIcon.style.color = "var(--accent-color)";
                                const msgSpan = document.createElement("span");
                                msgSpan.textContent = message;
                                statusRow.appendChild(infoIcon);
                                statusRow.appendChild(msgSpan);
                                container.appendChild(statusRow);
                            }

                            if (nameInput && nameSuggestionsEl) {
                                nameInput.addEventListener("input", function () {
                                    if (this.readOnly) {
                                        nameSuggestionsEl.style.display = "none";
                                        nameSuggestionsEl.textContent = "";
                                        return;
                                    }
                                    const query = this.value.trim();
                                    if (nameSearchTimeout) clearTimeout(nameSearchTimeout);

                                    if (query.length < 1) {
                                        nameSuggestionsEl.style.display = "none";
                                        nameSuggestionsEl.textContent = "";
                                        return;
                                    }

                                    nameSearchTimeout = setTimeout(function () {
                                        fetch('${pageContext.request.contextPath}/check-points?query=' + encodeURIComponent(query))
                                            .then(function (res) { return res.json(); })
                                            .then(function (data) {
                                                nameSuggestionsEl.textContent = "";
                                                if (data && data.exists && data.customers && data.customers.length > 0) {
                                                    renderCustomerSuggestionList(nameSuggestionsEl, data.customers, false);

                                                    // Chỉ tự điền SĐT khi gõ >= 2 ký tự, khớp chính xác 1 tên VÀ ô SĐT hiện đang trống
                                                    const currentPhoneVal = phoneInput ? phoneInput.value.trim() : "";
                                                    const matchedCust = data.customers[0];
                                                    const matchedName = matchedCust.name ? matchedCust.name.trim() : "";
                                                    const isExactMatch = matchedName.toLowerCase() === query.toLowerCase() ||
                                                        normalizeVi(matchedName) === normalizeVi(query);
                                                    if (data.customers.length === 1 &&
                                                        query.length >= 2 &&
                                                        isExactMatch &&
                                                        currentPhoneVal === "") {
                                                        selectSuggestedCustomer(matchedCust.name, matchedCust.phone);
                                                    } else {
                                                        nameSuggestionsEl.style.display = "block";
                                                    }
                                                } else if (query.length >= 2) {
                                                    renderEmptySuggestionStatus(
                                                        nameSuggestionsEl,
                                                        "Chưa có trong hệ thống — sẽ lưu thành khách hàng mới khi đặt đơn"
                                                    );
                                                    nameSuggestionsEl.style.display = "block";
                                                } else {
                                                    nameSuggestionsEl.style.display = "none";
                                                }
                                            })
                                            .catch(function () {
                                                nameSuggestionsEl.style.display = "none";
                                            });
                                    }, 180);
                                });
                            }

                            if (phoneInput && phoneSuggestionsEl) {
                                phoneInput.addEventListener("input", function () {
                                    const query = this.value.trim();
                                    const digitsOnly = query.replace(/\D/g, "");
                                    if (phoneSearchTimeout) clearTimeout(phoneSearchTimeout);

                                    if (digitsOnly.length < 2) {
                                        phoneSuggestionsEl.style.display = "none";
                                        phoneSuggestionsEl.textContent = "";
                                        return;
                                    }

                                    phoneSearchTimeout = setTimeout(function () {
                                        fetch('${pageContext.request.contextPath}/check-points?query=' + encodeURIComponent(query))
                                            .then(function (res) { return res.json(); })
                                            .then(function (data) {
                                                phoneSuggestionsEl.textContent = "";
                                                if (data && data.exists && data.customers && data.customers.length > 0) {
                                                    // Nếu đã gõ đủ 10 số khớp chính xác duy nhất 1 khách thì không che phần thông báo bên dưới
                                                    if (digitsOnly.length === 10 &&
                                                        data.customers.length === 1 &&
                                                        data.customers[0].phone === query) {
                                                        phoneSuggestionsEl.style.display = "none";
                                                        return;
                                                    }
                                                    renderCustomerSuggestionList(phoneSuggestionsEl, data.customers, true);
                                                    phoneSuggestionsEl.style.display = "block";
                                                } else if (digitsOnly.length >= 3 && digitsOnly.length < 10) {
                                                    renderEmptySuggestionStatus(
                                                        phoneSuggestionsEl,
                                                        "Chưa có SĐT này trong hệ thống"
                                                    );
                                                    phoneSuggestionsEl.style.display = "block";
                                                } else {
                                                    phoneSuggestionsEl.style.display = "none";
                                                }
                                            })
                                            .catch(function () {
                                                phoneSuggestionsEl.style.display = "none";
                                            });
                                    }, 180);
                                });
                            }

                            // Đóng cả 2 danh sách gợi ý khi bấm ra ngoài hoặc nhấn phím Escape
                            document.addEventListener("click", function (e) {
                                if (nameSuggestionsEl && nameInput &&
                                    !nameInput.contains(e.target) && !nameSuggestionsEl.contains(e.target)) {
                                    nameSuggestionsEl.style.display = "none";
                                }
                                if (phoneSuggestionsEl && phoneInput &&
                                    !phoneInput.contains(e.target) && !phoneSuggestionsEl.contains(e.target)) {
                                    phoneSuggestionsEl.style.display = "none";
                                }
                            });

                            document.addEventListener("keydown", function (e) {
                                if (e.key === "Escape") {
                                    hideAllCustomerSuggestions();
                                }
                            });
                        });

                        // Hàm điền tự động Tên, SĐT và Tra điểm tích lũy khi chọn khách hàng từ gợi ý
                        function selectSuggestedCustomer(name, phone) {
                            const nameInput = document.getElementById("customerName");
                            const phoneInput = document.getElementById("customerPhone");
                            const nameSuggestionsEl = document.getElementById("customerSuggestions");
                            const phoneSuggestionsEl = document.getElementById("phoneSuggestions");

                            if (nameInput) nameInput.value = name || "";
                            if (phoneInput) {
                                phoneInput.value = phone || "";
                                checkCustomerPoints(phone || "");
                                document.dispatchEvent(new CustomEvent("coffeeSeatChanged"));
                            }
                            if (nameSuggestionsEl) {
                                nameSuggestionsEl.style.display = "none";
                                nameSuggestionsEl.textContent = "";
                            }
                            if (phoneSuggestionsEl) {
                                phoneSuggestionsEl.style.display = "none";
                                phoneSuggestionsEl.textContent = "";
                            }
                        }

                        const IS_QR_MODE = ${ menuMode == 'qr'};
                        const INITIAL_QR_TABLE_ID = "${menuMode == 'qr' && not empty scannedTable ? scannedTable.maBan : ''}";

                        function updateSelectedSeatUI() {
                            if (!IS_QR_MODE) return;
                            const tableInput = document.getElementById("tableId");
                            const orderTypeSelect = document.getElementById("orderType");
                            const summaryEl = document.getElementById("selectedSeatSummary");
                            const qrTextEl = document.getElementById("qrCurrentTableText");
                            const qrSourceTagEl = document.getElementById("qrTableSourceTag");
                            const headerPillIcon = document.getElementById("headerTablePillIcon");
                            const headerPillText = document.getElementById("headerTablePillText");

                            const val = tableInput ? tableInput.value : "";
                            const name = tableInput ? (tableInput.getAttribute("data-table-name") || "") : "";
                            const isTakeaway = orderTypeSelect && orderTypeSelect.value === "MangVe";

                            if (summaryEl) {
                                if (val && name) {
                                    summaryEl.textContent = "Đã chọn: " + name;
                                } else if (val) {
                                    summaryEl.textContent = "Đã chọn bàn #" + val;
                                } else {
                                    summaryEl.textContent = "Chưa chọn bàn";
                                }
                            }
                            if (qrTextEl && name) {
                                qrTextEl.textContent = name;
                            }
                            if (qrSourceTagEl) {
                                qrSourceTagEl.textContent = (val && String(val) === String(INITIAL_QR_TABLE_ID)) ? "(Quét QR)" : "(Đã đổi chỗ)";
                            }
                            if (headerPillIcon && headerPillText) {
                                if (isTakeaway) {
                                    headerPillIcon.className = "bi bi-bag-check-fill";
                                    headerPillText.textContent = "Tại quán • Mang về";
                                } else {
                                    headerPillIcon.className = "bi bi-qr-code-scan";
                                    headerPillText.textContent = name ? ("Tại quán • " + name) : "Tại quán • Chưa chọn bàn";
                                }
                            }
                            document.querySelectorAll("#seatMapGrid .seat-card").forEach(card => {
                                const isSelected = val && card.getAttribute("data-table-id") === String(val);
                                card.classList.toggle("is-selected", Boolean(isSelected));
                                const checkIcon = card.querySelector(".seat-check-icon");
                                if (checkIcon) checkIcon.classList.toggle("d-none", !isSelected);
                            });
                        }

                        function selectSeatCard(btn) {
                            if (!btn) return;
                            const newTableId = btn.getAttribute("data-table-id") || "";
                            const newTableName = btn.getAttribute("data-table-name") || "";
                            const tableInput = document.getElementById("tableId");
                            if (!tableInput) return;

                            if (newTableId) {
                                sessionStorage.setItem("coffee_cart_table_id", newTableId);
                            }

                            tableInput.value = newTableId;
                            tableInput.setAttribute("data-table-name", newTableName);
                            updateSelectedSeatUI();

                            if (newTableId) {
                                const backMenuUrl = "${pageContext.request.contextPath}/menu?tableId=" + encodeURIComponent(newTableId);
                                const backHeader = document.getElementById("backToMenuHeaderLink");
                                const backEmpty = document.getElementById("emptyBackToMenuLink");
                                if (backHeader) backHeader.href = backMenuUrl;
                                if (backEmpty) backEmpty.href = backMenuUrl;
                                if (window.history && typeof window.history.replaceState === "function") {
                                    try {
                                        window.history.replaceState(null, "", "${pageContext.request.contextPath}/cart?tableId=" + encodeURIComponent(newTableId));
                                    } catch (e) { }
                                }
                            }

                            document.dispatchEvent(new CustomEvent("coffeeSeatChanged", { detail: { tableId: newTableId, tableName: newTableName } }));
                        }

                        function toggleSeatPickerPanel() {
                            const panel = document.getElementById("seatPickerPanel");
                            if (!panel) return;
                            panel.style.display = (panel.style.display === "none") ? "block" : "none";
                        }

                        // Bật/Tắt chọn chỗ ngồi tùy theo Hình thức phục vụ (Tại quán hay Mang về)
                        function toggleTableSelection() {
                            if (!IS_QR_MODE) return;
                            const orderTypeSelect = document.getElementById("orderType");
                            const tableContainer = document.getElementById("tableSelectionContainer");
                            const tableInput = document.getElementById("tableId");
                            const autoDetectedTableId = INITIAL_QR_TABLE_ID;
                            const autoDetectedTableName = "${menuMode == 'qr' && not empty scannedTable ? scannedTable.tenBan : ''}";

                            if (orderTypeSelect && tableContainer) {
                                if (orderTypeSelect.value === "TaiCho") {
                                    tableContainer.style.display = "block";
                                    if (tableInput && !tableInput.value && autoDetectedTableId) {
                                        tableInput.value = autoDetectedTableId;
                                        if (autoDetectedTableName) tableInput.setAttribute("data-table-name", autoDetectedTableName);
                                    }
                                } else {
                                    tableContainer.style.display = "none";
                                }
                            }
                            updateSelectedSeatUI();
                            document.dispatchEvent(new CustomEvent("coffeeSeatChanged"));
                        }

                        function selectPaymentMethod(method) {
                            const normalized = (method === "Online") ? "Online" : "TienMat";
                            const methodInput = document.getElementById("paymentMethodInput");
                            const tokenInput = document.getElementById("onlinePaymentTokenInput");
                            const cashCard = document.getElementById("payCardCash");
                            const onlineCard = document.getElementById("payCardOnline");
                            const submitBtn = document.getElementById("submitOrderBtn");

                            if (methodInput) methodInput.value = normalized;
                            if (normalized === "TienMat" && tokenInput) tokenInput.value = "";
                            if (cashCard) {
                                cashCard.classList.toggle("is-selected", normalized === "TienMat");
                                const r = cashCard.querySelector("input[type='radio']");
                                if (r) r.checked = (normalized === "TienMat");
                            }
                            if (onlineCard) {
                                onlineCard.classList.toggle("is-selected", normalized === "Online");
                                const r = onlineCard.querySelector("input[type='radio']");
                                if (r) r.checked = (normalized === "Online");
                            }
                            if (submitBtn) {
                                if (normalized === "Online") {
                                    submitBtn.innerHTML = '<i class="bi bi-qr-code-scan me-2"></i> Thanh toán Online &amp; Gửi đơn';
                                } else {
                                    submitBtn.innerHTML = IS_QR_MODE
                                        ? '<i class="bi bi-check2-circle me-2"></i> Đặt món (Thu tiền khi đem nước)'
                                        : '<i class="bi bi-check2-circle me-2"></i> Đặt món Mang về (Thanh toán khi nhận)';
                                }
                            }
                        }

                        // Hàm đọc data-attribute từ nút Thêm món để tránh lỗi ký tự đặc biệt / Base64
                        function addToCartFromBtn(btn, event) {
                            if (event) event.stopPropagation();
                            if (!btn) return;
                            const button = btn.closest ? (btn.closest("button") || btn) : btn;
                            const idAttr = button.getAttribute("data-id");
                            if (!idAttr) return;
                            const id = parseInt(idAttr);
                            const name = button.getAttribute("data-name") || "Món nước";
                            const price = parseFloat(button.getAttribute("data-price")) || 0;
                            const img = button.getAttribute("data-img") || "${pageContext.request.contextPath}/images/ca-phe-sua.jpg";
                            const isCombo = button.getAttribute("data-combo") === "true";
                            if (isNaN(id) || id <= 0) return;

                            if (isCombo) {
                                upsertCartItem({ id, name, basePrice: price, img, size: null, isCombo: true, quantity: 1 });
                            } else if (typeof CowCartHelper !== 'undefined' && CowCartHelper.SizePicker) {
                                CowCartHelper.SizePicker.open({ id, name, basePrice: price, img, isCombo: false }, function(payload) {
                                    upsertCartItem(payload);
                                });
                            } else {
                                upsertCartItem({ id, name, basePrice: price, img, size: 'M', isCombo: false, quantity: 1 });
                            }
                        }
                        window.addToCartFromBtn = addToCartFromBtn;

                        function handleSelectDrinkBtn(btn, event) { addToCartFromBtn(btn, event); }
                        window.handleSelectDrinkBtn = handleSelectDrinkBtn;

                        // Upsert (thêm/tăng SL) theo cartKey
                        function upsertCartItem(payload) {
                            if (!payload || !payload.id) return;
                            if (!Array.isArray(cart)) cart = [];
                            const defaultImg = '${pageContext.request.contextPath}/images/ca-phe-sua.jpg';
                            const item = (typeof CowCartHelper !== 'undefined')
                                ? CowCartHelper.normalizeCartItem(payload, defaultImg)
                                : {
                                    id: payload.id,
                                    cartKey: String(payload.id) + '_M',
                                    name: payload.name || 'Món nước',
                                    basePrice: payload.basePrice || 0,
                                    price: payload.basePrice || 0,
                                    size: 'M',
                                    isCombo: false,
                                    img: payload.img || defaultImg,
                                    quantity: payload.quantity || 1
                                };
                            const existing = cart.find(c => c.cartKey === item.cartKey);
                            if (existing) {
                                existing.quantity += item.quantity;
                            } else {
                                cart.push(item);
                            }
                            saveCart();
                            updateCartUI();
                        }
                        window.upsertCartItem = upsertCartItem;

                        // 2. Hàm thêm sản phẩm vào giỏ hàng (backward compat)
                        function addToCart(id, name, price, img) {
                            upsertCartItem({ id, name, basePrice: price, img, size: 'M', isCombo: false, quantity: 1 });
                        }
                        window.addToCart = addToCart;

                        // Tăng giảm số lượng trong Giỏ hàng (theo cartKey)
                        function changeQty(cartKey, delta) {
                            const item = cart.find(item => (item.cartKey || String(item.id)) === String(cartKey));
                            if (item) {
                                if (item.quantity === 1 && delta === -1) {
                                    confirmRemoveCartItem(item.cartKey || item.id);
                                    return;
                                }
                                item.quantity += delta;
                                if (item.quantity <= 0) {
                                    cart = cart.filter(c => (c.cartKey || String(c.id)) !== String(cartKey));
                                }
                                saveCart();
                                updateCartUI();
                            }
                        }

                        let itemToRemoveObj = null;

                        // 1. Hàm mở Modal xóa 1 món với ô tùy chỉnh số lượng muốn xóa
                        function confirmRemoveCartItem(cartKey) {
                            const item = cart.find(i => (i.cartKey || String(i.id)) === String(cartKey));
                            if (!item) return;

                            itemToRemoveObj = item;
                            const modalImg = document.getElementById("removeItemModalImg");
                            const modalName = document.getElementById("removeItemModalName");
                            const modalTotalQty = document.getElementById("removeItemModalTotalQty");
                            const qtyInput = document.getElementById("removeItemModalQtyInput");

                            if (modalImg) modalImg.src = item.img || '${pageContext.request.contextPath}/images/ca-phe-sua.jpg';
                            if (modalName) modalName.innerText = item.name;
                            if (modalTotalQty) modalTotalQty.innerText = item.quantity;
                            if (qtyInput) {
                                qtyInput.max = item.quantity;
                                qtyInput.value = item.quantity;
                            }

                            updateRemoveItemModalCalculation();

                            const removeModalEl = document.getElementById('confirmRemoveItemModal');
                            if (removeModalEl) {
                                const removeModal = bootstrap.Modal.getOrCreateInstance(removeModalEl);
                                const confirmBtn = document.getElementById("btnConfirmRemoveItem");
                                if (confirmBtn) {
                                    confirmBtn.onclick = function () {
                                        if (itemToRemoveObj) {
                                            const qtyInput = document.getElementById("removeItemModalQtyInput");
                                            const qtyToRemove = parseInt(qtyInput ? qtyInput.value : itemToRemoveObj.quantity) || 1;
                                            const key = itemToRemoveObj.cartKey || String(itemToRemoveObj.id);
                                            if (qtyToRemove >= itemToRemoveObj.quantity) {
                                                cart = cart.filter(c => (c.cartKey || String(c.id)) !== key);
                                            } else {
                                                itemToRemoveObj.quantity -= qtyToRemove;
                                            }
                                            saveCart();
                                            updateCartUI();
                                            itemToRemoveObj = null;
                                        }
                                        if (document.activeElement instanceof HTMLElement) {
                                            document.activeElement.blur();
                                        }
                                        removeModal.hide();
                                    };
                                }
                                removeModal.show();
                            }
                        }

                        // Thay đổi số lượng muốn xóa ở modal 1 món
                        function changeModalRemoveQty(delta) {
                            const qtyInput = document.getElementById("removeItemModalQtyInput");
                            if (!qtyInput || !itemToRemoveObj) return;
                            let currentVal = parseInt(qtyInput.value) || 1;
                            currentVal += delta;
                            if (currentVal < 1) currentVal = 1;
                            if (currentVal > itemToRemoveObj.quantity) currentVal = itemToRemoveObj.quantity;
                            qtyInput.value = currentVal;
                            updateRemoveItemModalCalculation();
                        }

                        function setModalRemoveAllQty() {
                            const qtyInput = document.getElementById("removeItemModalQtyInput");
                            if (!qtyInput || !itemToRemoveObj) return;
                            qtyInput.value = itemToRemoveObj.quantity;
                            updateRemoveItemModalCalculation();
                        }

                        function updateRemoveItemModalCalculation() {
                            const qtyInput = document.getElementById("removeItemModalQtyInput");
                            const subtotalEl = document.getElementById("removeItemModalSubtotal");
                            if (!qtyInput || !itemToRemoveObj || !subtotalEl) return;

                            let val = parseInt(qtyInput.value) || 1;
                            if (val < 1) val = 1;
                            if (val > itemToRemoveObj.quantity) {
                                val = itemToRemoveObj.quantity;
                                qtyInput.value = val;
                            }
                            const reduceAmount = itemToRemoveObj.price * val;
                            subtotalEl.innerText = formatMoney(reduceAmount);
                        }

                        // 2. Hàm mở Modal tùy chỉnh số lượng xóa của TẤT CẢ các món trong giỏ hàng
                        function confirmClearCart() {
                            if (cart.length === 0) return;

                            const itemsListContainer = document.getElementById("clearCartModalItemsList");
                            if (!itemsListContainer) return;

                            let html = '';
                            cart.forEach((item) => {
                                const key = item.cartKey || String(item.id);
                                const safeKey = escapeHtml(key);
                                const safeName = escapeHtml(item.name);
                                const safeImg = escapeHtml(item.img || '${pageContext.request.contextPath}/images/ca-phe-sua.jpg');
                                const sizeTag = (!item.isCombo && item.size) ? (' <span class="badge bg-light text-dark border rounded-pill ms-1" style="font-size:0.72rem;">Size ' + escapeHtml(item.size) + '</span>') : '';
                                html += '<div class="d-flex align-items-center justify-content-between p-3 mb-2 bg-white rounded-3 border shadow-sm">';
                                html += '  <div class="d-flex align-items-center gap-3" style="max-width: 55%;">';
                                html += '    <img src="' + safeImg + '" alt="' + safeName + '" class="rounded-3" style="width: 48px; height: 48px; object-fit: cover;" onerror="this.onerror=null; this.src=\'${pageContext.request.contextPath}/images/ca-phe-sua.jpg\';">';
                                html += '    <div class="min-w-0">';
                                html += '      <h6 class="fw-bold mb-0 text-dark text-truncate" style="font-size: 0.95rem;">' + safeName + sizeTag + '</h6>';
                                html += '      <small class="text-muted">Đang chọn: <strong class="text-dark">' + item.quantity + '</strong> món (' + formatMoney(item.price) + '/món)</small>';
                                html += '    </div>';
                                html += '  </div>';
                                html += '  <div class="d-flex align-items-center gap-2">';
                                html += '    <label class="small text-muted mb-0 me-1">Số lượng xóa:</label>';
                                html += '    <button type="button" class="btn btn-sm btn-outline-secondary rounded-circle p-0" style="width:28px; height:28px; line-height:1;" aria-label="Giảm số lượng xóa" onclick="changeClearCartItemRemoveQty(\'' + safeKey + '\', -1)">';
                                html += '      <i class="bi bi-dash"></i>';
                                html += '    </button>';
                                html += '    <input type="number" class="form-control text-center fw-bold px-1 clear-cart-qty-input" id="clearQtyInput_' + safeKey + '" data-cart-key="' + safeKey + '" data-price="' + item.price + '" data-max="' + item.quantity + '" value="' + item.quantity + '" min="0" max="' + item.quantity + '" style="width: 60px; height: 32px;" aria-label="Số lượng cần xóa" oninput="updateClearCartModalTotal()">';
                                html += '    <button type="button" class="btn btn-sm btn-outline-secondary rounded-circle p-0" style="width:28px; height:28px; line-height:1;" aria-label="Tăng số lượng xóa" onclick="changeClearCartItemRemoveQty(\'' + safeKey + '\', 1)">';
                                html += '      <i class="bi bi-plus"></i>';
                                html += '    </button>';
                                html += '  </div>';
                                html += '</div>';
                            });

                            itemsListContainer.innerHTML = html;
                            updateClearCartModalTotal();

                            const clearModalEl = document.getElementById('confirmClearCartModal');
                            if (clearModalEl) {
                                const clearModal = bootstrap.Modal.getOrCreateInstance(clearModalEl);
                                const confirmBtn = document.getElementById("btnConfirmClearCart");
                                if (confirmBtn) {
                                    confirmBtn.onclick = function () {
                                        const inputs = document.querySelectorAll('.clear-cart-qty-input');
                                        inputs.forEach(inp => {
                                            const key = inp.getAttribute('data-cart-key');
                                            const qtyToRemove = parseInt(inp.value) || 0;
                                            const cartItem = cart.find(c => (c.cartKey || String(c.id)) === String(key));
                                            if (cartItem && qtyToRemove > 0) {
                                                cartItem.quantity -= qtyToRemove;
                                            }
                                        });
                                        cart = cart.filter(c => c.quantity > 0);
                                        saveCart();
                                        updateCartUI();
                                        if (document.activeElement instanceof HTMLElement) {
                                            document.activeElement.blur();
                                        }
                                        clearModal.hide();
                                    };
                                }
                                clearModal.show();
                            }
                        }

                        function changeClearCartItemRemoveQty(cartKey, delta) {
                            const inp = document.getElementById('clearQtyInput_' + cartKey);
                            if (!inp) return;
                            let max = parseInt(inp.getAttribute('data-max')) || 0;
                            let val = parseInt(inp.value) || 0;
                            val += delta;
                            if (val < 0) val = 0;
                            if (val > max) val = max;
                            inp.value = val;
                            updateClearCartModalTotal();
                        }

                        function setAllClearCartQtyToMax() {
                            const inputs = document.querySelectorAll('.clear-cart-qty-input');
                            inputs.forEach(inp => {
                                const max = inp.getAttribute('data-max');
                                inp.value = max;
                            });
                            updateClearCartModalTotal();
                        }

                        function updateClearCartModalTotal() {
                            const inputs = document.querySelectorAll('.clear-cart-qty-input');
                            let totalReduce = 0;
                            inputs.forEach(inp => {
                                const price = parseFloat(inp.getAttribute('data-price')) || 0;
                                const max = parseInt(inp.getAttribute('data-max')) || 0;
                                let val = parseInt(inp.value) || 0;
                                if (val < 0) val = 0;
                                if (val > max) { val = max; inp.value = max; }
                                totalReduce += price * val;
                            });
                            const totalEl = document.getElementById('clearCartModalTotalReducePrice');
                            if (totalEl) totalEl.innerText = formatMoney(totalReduce);
                        }

                        // Lưu giỏ hàng tạm thời vào sessionStorage (chỉ trong phiên làm việc tab hiện tại)
                        function saveCart() {
                            const tableSelect = document.getElementById("tableId");
                            const currentTableId = tableSelect ? tableSelect.value : "";
                            if (currentTableId) {
                                sessionStorage.setItem("coffee_cart_table_id", currentTableId);
                            }
                            sessionStorage.setItem("coffee_cart", JSON.stringify(cart));
                        }

                        let latestPointsRequestId = 0;

                        function setCustomerNameLock(locked, lockedName) {
                            const nameInput = document.getElementById("customerName");
                            const lockNote = document.getElementById("customerNameLockNote");
                            const nameSuggestionsEl = document.getElementById("customerSuggestions");
                            const nameErrorEl = document.getElementById("nameError");

                            if (nameInput) {
                                if (locked) {
                                    nameInput.value = lockedName || "";
                                    nameInput.readOnly = true;
                                    if (nameErrorEl) nameErrorEl.style.display = "none";
                                    if (nameSuggestionsEl) {
                                        nameSuggestionsEl.style.display = "none";
                                        nameSuggestionsEl.textContent = "";
                                    }
                                } else {
                                    nameInput.readOnly = false;
                                }
                            }
                            if (lockNote) {
                                lockNote.style.display = locked ? "flex" : "none";
                            }
                        }

                        function resetLockedCustomerPhone() {
                            const phoneInput = document.getElementById("customerPhone");
                            const nameInput = document.getElementById("customerName");
                            const statusInfo = document.getElementById("customerStatusInfo");
                            const badge = document.getElementById("userPointsBadge");
                            const nameSuggestionsEl = document.getElementById("customerSuggestions");
                            const phoneSuggestionsEl = document.getElementById("phoneSuggestions");

                            if (phoneInput) phoneInput.value = "";
                            setCustomerNameLock(false);
                            if (nameSuggestionsEl) {
                                nameSuggestionsEl.style.display = "none";
                                nameSuggestionsEl.textContent = "";
                            }
                            if (phoneSuggestionsEl) {
                                phoneSuggestionsEl.style.display = "none";
                                phoneSuggestionsEl.textContent = "";
                            }
                            if (statusInfo) {
                                statusInfo.style.display = "none";
                                statusInfo.textContent = "";
                            }
                            if (badge) badge.textContent = "0 điểm khả dụng";
                            currentCustomerPoints = 0;
                            updateCartUI();
                            if (phoneInput) {
                                phoneInput.focus();
                            } else if (nameInput) {
                                nameInput.focus();
                            }
                        }

                        // Tra cứu điểm tích lũy của khách hàng theo SĐT qua AJAX & đồng bộ khóa Tên theo SĐT
                        function checkCustomerPoints(phone) {
                            phone = (phone || "").trim();
                            const phonePattern = /^(0[3|5|7|8|9])+([0-9]{8})$/;
                            const statusInfo = document.getElementById("customerStatusInfo");
                            const badge = document.getElementById("userPointsBadge");

                            if (!phonePattern.test(phone)) {
                                latestPointsRequestId++;
                                setCustomerNameLock(false);
                                if (statusInfo) {
                                    statusInfo.style.display = "none";
                                    statusInfo.textContent = "";
                                }
                                if (badge) badge.textContent = "0 điểm khả dụng";
                                currentCustomerPoints = 0;
                                updateCartUI();
                                return;
                            }

                            const requestId = ++latestPointsRequestId;
                            fetch('${pageContext.request.contextPath}/check-points?phone=' + encodeURIComponent(phone))
                                .then(function (res) { return res.json(); })
                                .then(function (data) {
                                    if (requestId !== latestPointsRequestId) return;
                                    const phoneInput = document.getElementById("customerPhone");
                                    if (phoneInput && phoneInput.value.trim() !== phone) return;

                                    if (data && data.exists) {
                                        currentCustomerPoints = data.points || 0;
                                        if (badge) badge.textContent = currentCustomerPoints + " điểm khả dụng";

                                        // Luôn đồng bộ lại Tên theo SĐT đã lưu trong DB và khóa readOnly
                                        setCustomerNameLock(true, data.name || "");

                                        if (statusInfo) {
                                            statusInfo.style.display = "block";
                                            statusInfo.textContent = "";
                                            const checkIcon = document.createElement("i");
                                            checkIcon.className = "bi bi-person-check-fill me-1";
                                            statusInfo.appendChild(checkIcon);
                                            statusInfo.appendChild(document.createTextNode("Thành viên: "));
                                            const strongName = document.createElement("strong");
                                            strongName.textContent = data.name || "";
                                            statusInfo.appendChild(strongName);

                                            if (currentCustomerPoints >= 50) {
                                                const maxUsable = Math.min(200, Math.floor(currentCustomerPoints / 50) * 50);
                                                const maxDisc = ((maxUsable / 50.0) * 7.0).toFixed(0);
                                                statusInfo.appendChild(document.createTextNode(" (" + currentCustomerPoints + " điểm - Giảm tối đa " + maxDisc + "%)"));
                                            } else {
                                                statusInfo.appendChild(document.createTextNode(" (" + currentCustomerPoints + " điểm - Cần từ 50 điểm để đổi giảm giá)"));
                                            }
                                        }
                                    } else {
                                        setCustomerNameLock(false);
                                        currentCustomerPoints = 0;
                                        if (badge) badge.textContent = "0 điểm (Khách mới)";
                                        if (statusInfo) {
                                            statusInfo.style.display = "block";
                                            statusInfo.textContent = "";
                                            const plusIcon = document.createElement("i");
                                            plusIcon.className = "bi bi-person-plus-fill me-1";
                                            statusInfo.appendChild(plusIcon);
                                            statusInfo.appendChild(document.createTextNode("Khách hàng mới (Chưa có điểm tích lũy)"));
                                        }
                                    }
                                    updateCartUI();
                                })
                                .catch(function (err) {
                                    console.error("Lỗi tra cứu điểm:", err);
                                });
                        }

                        function setMaxPoints() {
                            const input = document.getElementById("usePointsInput");
                            if (!input) return;

                            if (currentCustomerPoints < 50) {
                                // Hiển thị Modal Thông báo Rất tiếc không đủ điểm
                                const pointsCountEl = document.getElementById("modalCurrentPointsCount");
                                if (pointsCountEl) pointsCountEl.innerText = currentCustomerPoints;
                                input.value = 0;
                                updateCartUI();

                                const notEnoughModal = new bootstrap.Modal(document.getElementById('notEnoughPointsModal'));
                                notEnoughModal.show();
                            } else {
                                // Tính toán số điểm tối đa quy đổi
                                const maxUsable = Math.min(200, Math.floor(currentCustomerPoints / 50) * 50);
                                const discountPercent = ((maxUsable / 50.0) * 7.0).toFixed(0);
                                const remainingPoints = currentCustomerPoints - maxUsable;

                                // Tính tạm số tiền giảm giá dựa theo giỏ hàng hiện tại
                                let drawerSubTotalVal = 0;
                                cart.forEach(item => { drawerSubTotalVal += item.price * item.quantity; });
                                const discountAmountVal = Math.round(drawerSubTotalVal * (discountPercent / 100.0));

                                // Điền dữ liệu vào Modal Xác Nhận
                                const totalPointsEl = document.getElementById("modalTotalPointsAvailable");
                                const pointsToRedeemEl = document.getElementById("modalPointsToRedeem");
                                const discountPercentEl = document.getElementById("modalDiscountPercent");
                                const discountAmountEl = document.getElementById("modalDiscountAmount");
                                const remainingPointsEl = document.getElementById("modalRemainingPoints");

                                if (totalPointsEl) totalPointsEl.innerText = currentCustomerPoints;
                                if (pointsToRedeemEl) pointsToRedeemEl.innerText = maxUsable;
                                if (discountPercentEl) discountPercentEl.innerText = discountPercent;
                                if (discountAmountEl) discountAmountEl.innerText = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(discountAmountVal).replace('₫', 'đ');
                                if (remainingPointsEl) remainingPointsEl.innerText = remainingPoints;

                                // Mở Modal Xác nhận Đổi Điểm
                                const confirmModalEl = document.getElementById('confirmRedeemPointsModal');
                                const confirmModal = new bootstrap.Modal(confirmModalEl);

                                const confirmBtn = document.getElementById("btnConfirmApplyPoints");
                                if (confirmBtn) {
                                    confirmBtn.onclick = function () {
                                        input.value = maxUsable;
                                        updateCartUI();
                                        confirmModal.hide();
                                    };
                                }

                                confirmModal.show();
                            }
                        }

                        // Cập nhật giao diện giỏ hàng bên phải
                        function updateCartUI() {
                            const drawerTotalSum = document.getElementById("drawerTotalSum");
                            const drawerSubTotal = document.getElementById("drawerSubTotal");
                            const drawerDiscount = document.getElementById("drawerDiscount");
                            const discountRow = document.getElementById("discountRow");
                            const discountLabel = document.getElementById("discountLabel");
                            const discountNote = document.getElementById("discountNote");
                            const usePointsInput = document.getElementById("usePointsInput");
                            const cartItemsList = document.getElementById("cartItemsList");
                            const submitOrderBtn = document.getElementById("submitOrderBtn");

                            let totalQty = 0;
                            let totalPrice = 0;

                            const emptyPageState = document.getElementById("emptyCartPageState");
                            const cartContentRow = document.getElementById("cartContentRow");
                            const clearCartBtn = document.getElementById("clearCartBtn");
                            if (cart.length === 0) {
                                if (emptyPageState) emptyPageState.style.display = "block";
                                if (cartContentRow) cartContentRow.style.display = "none";
                                if (clearCartBtn) clearCartBtn.style.display = "none";
                                if (drawerSubTotal) drawerSubTotal.innerText = '0đ';
                                if (drawerTotalSum) drawerTotalSum.innerText = '0đ';
                                if (discountRow) discountRow.style.setProperty("display", "none", "important");
                                if (discountNote) discountNote.style.display = "none";
                                if (submitOrderBtn) submitOrderBtn.disabled = true;
                                return;
                            }

                            if (emptyPageState) emptyPageState.style.display = "none";
                            if (cartContentRow) cartContentRow.style.display = "";
                            if (clearCartBtn) clearCartBtn.style.display = "inline-block";
                            if (submitOrderBtn) submitOrderBtn.disabled = false;

                            // Render danh sách món an toàn XSS
                            let itemsHtml = '';
                            cart.forEach(item => {
                                totalQty += item.quantity;
                                totalPrice += item.price * item.quantity;
                                const key = item.cartKey || String(item.id);
                                const safeKey = escapeHtml(key);
                                const safeName = escapeHtml(item.name);
                                const safeImg = escapeHtml(item.img || '${pageContext.request.contextPath}/images/ca-phe-sua.jpg');
                                const sizeBadge = (!item.isCombo && item.size)
                                    ? (' <span class="badge ' + (item.size === 'L' ? 'bg-warning text-dark' : 'bg-light text-dark border') + ' rounded-pill ms-1" style="font-size:0.72rem;">Size ' + escapeHtml(item.size) + '</span>')
                                    : '';

                                itemsHtml += '<div class="d-flex align-items-center justify-content-between mb-3 pb-3 border-bottom" style="border-color: var(--border-color) !important;">';
                                itemsHtml += '  <div class="d-flex align-items-center min-w-0" style="max-width: 56%;">';
                                itemsHtml += '    <img src="' + safeImg + '" alt="' + safeName + '" class="rounded flex-shrink-0" style="width: 42px; height: 42px; object-fit: cover;" onerror="this.onerror=null; this.src=\'${pageContext.request.contextPath}/images/ca-phe-sua.jpg\';">';
                                itemsHtml += '    <div class="ms-2 min-w-0">';
                                itemsHtml += '      <h6 class="fw-bold mb-0 text-truncate-2" style="font-size: 0.9rem; color: var(--card-text);">' + safeName + sizeBadge + '</h6>';
                                itemsHtml += '      <small class="cow-price fw-bold">' + formatMoney(item.price) + '</small>';
                                itemsHtml += '    </div>';
                                itemsHtml += '  </div>';
                                itemsHtml += '  <div class="d-flex align-items-center gap-1 flex-shrink-0">';
                                itemsHtml += '    <button type="button" class="btn btn-sm btn-outline-secondary border-opacity-25 rounded-circle p-0" style="width:24px; height:24px; line-height:1;" onclick="changeQty(\'' + safeKey + '\', -1)">';
                                itemsHtml += '      <i class="bi bi-dash"></i>';
                                itemsHtml += '    </button>';
                                itemsHtml += '    <span class="mx-1 fw-bold" style="font-size: 0.9rem; color: var(--card-text);">' + item.quantity + '</span>';
                                itemsHtml += '    <button type="button" class="btn btn-sm btn-outline-secondary border-opacity-25 rounded-circle p-0" style="width:24px; height:24px; line-height:1;" onclick="changeQty(\'' + safeKey + '\', 1)">';
                                itemsHtml += '      <i class="bi bi-plus"></i>';
                                itemsHtml += '    </button>';
                                itemsHtml += '    <button type="button" class="btn btn-sm btn-outline-danger border-0 p-1 ms-1" title="Xóa món này" onclick="confirmRemoveCartItem(\'' + safeKey + '\')">';
                                itemsHtml += '      <i class="bi bi-trash3-fill text-danger fs-6"></i>';
                                itemsHtml += '    </button>';
                                itemsHtml += '  </div>';
                                itemsHtml += '</div>';
                            });

                            cartItemsList.innerHTML = itemsHtml;

                            // Tính toán giảm giá theo mốc điểm tích lũy (Cần tối thiểu 50 điểm, 50 điểm = 7% giảm giá, tối đa 200 điểm, mốc bội số 50)
                            let rawInputPts = 0;
                            let effectivePts = 0;
                            if (usePointsInput) {
                                rawInputPts = parseInt(usePointsInput.value) || 0;
                                if (rawInputPts < 0) rawInputPts = 0;

                                if (currentCustomerPoints < 50 && rawInputPts > 0) {
                                    alert("Quý khách cần tích lũy tối thiểu từ 50 điểm trở lên mới có thể đổi điểm giảm giá!");
                                    rawInputPts = 0;
                                    usePointsInput.value = 0;
                                } else if (rawInputPts > 200) {
                                    rawInputPts = 200;
                                    usePointsInput.value = 200;
                                } else if (rawInputPts > currentCustomerPoints) {
                                    rawInputPts = currentCustomerPoints;
                                    usePointsInput.value = rawInputPts;
                                }

                                if (currentCustomerPoints >= 50 && rawInputPts >= 50) {
                                    effectivePts = Math.floor(rawInputPts / 50) * 50;
                                    if (effectivePts > 200) effectivePts = 200;
                                } else {
                                    effectivePts = 0;
                                }
                            }

                            const discountPercent = (effectivePts / 50.0) * 7.0;
                            const discountAmount = Math.round(totalPrice * (discountPercent / 100.0));
                            const finalTotal = Math.max(0, totalPrice - discountAmount);

                            if (drawerSubTotal) drawerSubTotal.innerText = formatMoney(totalPrice);

                            if (discountAmount > 0) {
                                if (discountRow) discountRow.style.setProperty("display", "flex", "important");
                                if (discountLabel) discountLabel.innerHTML = '<i class="bi bi-percent me-1"></i>Giảm giá (' + discountPercent.toFixed(1) + '%):';
                                if (drawerDiscount) drawerDiscount.innerText = '-' + formatMoney(discountAmount);
                                const discountNoteContainer = document.getElementById("discountNoteContainer");
                                if (discountNoteContainer) discountNoteContainer.style.display = "block";
                                if (discountNote) {
                                    discountNote.innerText = '🎉 Giảm ' + discountPercent.toFixed(1) + '% (-' + formatMoney(discountAmount) + ') từ ' + effectivePts + ' điểm!';
                                }
                            } else {
                                if (discountRow) discountRow.style.setProperty("display", "none", "important");
                                const discountNoteContainer = document.getElementById("discountNoteContainer");
                                if (discountNoteContainer) discountNoteContainer.style.display = "none";
                            }

                            if (drawerTotalSum) drawerTotalSum.innerText = formatMoney(finalTotal);
                        }

                        // Format tiền tệ dạng VNĐ
                        function formatMoney(num) {
                            return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(num).replace('₫', 'đ');
                        }

                        // 4. BẢO MẬT THÔNG TIN & KIỂM TRA DỮ LIỆU ĐẦU VÀO (Validation)
                        function validateCheckoutForm() {
                            const name = document.getElementById("customerName").value.trim();
                            const phone = document.getElementById("customerPhone").value.trim();

                            let isValid = true;

                            document.getElementById("nameError").style.display = "none";
                            document.getElementById("phoneError").style.display = "none";

                            // Kiểm tra tên hợp lệ (không chứa ký tự đặc biệt độc hại, dài 2-50 ký tự)
                            const namePattern = /^[\p{L}\s']{2,50}$/u;
                            if (!namePattern.test(name)) {
                                document.getElementById("nameError").style.display = "block";
                                isValid = false;
                            }

                            // Kiểm tra số điện thoại (đủ 10 chữ số)
                            const phonePattern = /^(0[3|5|7|8|9])+([0-9]{8})$/;
                            if (!phonePattern.test(phone)) {
                                document.getElementById("phoneError").style.display = "block";
                                isValid = false;
                            }

                            // Kiểm tra số bàn nếu chọn phục vụ Tại quán
                            const orderTypeElem = document.getElementById("orderType");
                            const tableElem = document.getElementById("tableId");
                            if (orderTypeElem && orderTypeElem.value === "TaiCho") {
                                if (!tableElem || !tableElem.value || tableElem.value.trim() === "" || tableElem.value === "null") {
                                    alert("Vui lòng chọn số bàn quý khách đang ngồi!");
                                    const tableBox = document.getElementById("tableSelectionContainer");
                                    if (tableBox) tableBox.scrollIntoView({ behavior: "smooth", block: "center" });
                                    return false;
                                }
                            }

                            // Phòng chống XSS: loại bỏ các ký tự tag HTML
                            document.getElementById("customerName").value = name.replace(/<[^>]*>/g, "");

                            return isValid;
                        }

                        function calculateFinalOrderTotal() {
                            let totalPrice = 0;
                            cart.forEach(item => { totalPrice += item.price * item.quantity; });
                            const usePointsInput = document.getElementById("usePointsInput");
                            let effectivePts = 0;
                            if (usePointsInput && currentCustomerPoints >= 50) {
                                let rawPts = parseInt(usePointsInput.value) || 0;
                                if (rawPts >= 50) {
                                    rawPts = Math.min(rawPts, currentCustomerPoints, 200);
                                    effectivePts = Math.floor(rawPts / 50) * 50;
                                }
                            }
                            const discountPercent = (effectivePts / 50.0) * 7.0;
                            const discountAmount = Math.round(totalPrice * (discountPercent / 100.0));
                            return Math.max(0, totalPrice - discountAmount);
                        }

                        function prepareHiddenCartInputs() {
                            const hiddenContainer = document.getElementById("hiddenCartInputs");
                            hiddenContainer.innerHTML = '';
                            cart.forEach(item => {
                                const idInput = document.createElement("input");
                                idInput.type = "hidden";
                                idInput.name = "drinkIds";
                                idInput.value = item.id;

                                const qtyInput = document.createElement("input");
                                qtyInput.type = "hidden";
                                qtyInput.name = "quantities";
                                qtyInput.value = item.quantity;

                                const sizeInput = document.createElement("input");
                                sizeInput.type = "hidden";
                                sizeInput.name = "sizes";
                                sizeInput.value = item.isCombo ? "M" : (item.size || "M");

                                hiddenContainer.appendChild(idInput);
                                hiddenContainer.appendChild(qtyInput);
                                hiddenContainer.appendChild(sizeInput);
                            });
                        }

                        function finalizeAndSubmitOrderForm() {
                            const form = document.getElementById("orderCheckoutForm");
                            prepareHiddenCartInputs();

                            const submitBtn = document.getElementById("submitOrderBtn");
                            if (submitBtn) {
                                submitBtn.disabled = true;
                                submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span> Đang gửi đặt món...';
                            }

                            sessionStorage.removeItem("coffee_cart");
                            sessionStorage.removeItem("coffee_cart_table_id");
                            localStorage.removeItem("coffee_cart");
                            localStorage.removeItem("coffee_cart_table_id");

                            form.submit();
                        }

                        let currentOnlineTxCode = "";
        let currentOnlineStatusToken = "";
        let currentOnlineExpiresAtMs = 0;
        let currentOnlineServerOffsetMs = 0;
        let onlineCountdownInterval = null;
        let onlineStatusPollTimer = null;
        let isCreatingOnlinePayment = false;
        let isModalPollingActive = false;

        function getCartClientSignature() {
            const phone = (document.getElementById("customerPhone") ? document.getElementById("customerPhone").value.trim() : "");
            const orderType = (document.getElementById("orderType") ? document.getElementById("orderType").value : "");
            const tableId = (document.getElementById("tableId") ? document.getElementById("tableId").value : "");
            const points = (document.getElementById("usePointsInput") ? document.getElementById("usePointsInput").value : "0");
            const note = (document.getElementById("note") ? document.getElementById("note").value.trim() : "");
            const itemsSig = (Array.isArray(cart) ? cart : [])
                .map(i => (i.cartKey || (i.id + "_" + (i.isCombo ? "COMBO" : (i.size || "M")))) + ":" + i.quantity)
                .sort()
                .join(",");
            return [phone, orderType, tableId, points, note, itemsSig].join("|");
        }

        function getOrCreateOnlineIdempotencyKey(forceNew) {
            const sig = getCartClientSignature();
            const storedSig = sessionStorage.getItem("coffee_online_cart_sig");
            let storedKey = sessionStorage.getItem("coffee_online_idempotency_key");
            if (forceNew || !storedKey || storedSig !== sig) {
                storedKey = "IDEM-" + Date.now() + "-" + Math.random().toString(36).slice(2, 10).toUpperCase();
                sessionStorage.setItem("coffee_online_idempotency_key", storedKey);
                sessionStorage.setItem("coffee_online_cart_sig", sig);
            }
            return storedKey;
        }

        function stopOnlinePaymentTimers() {
            isModalPollingActive = false;
            if (onlineCountdownInterval) {
                clearInterval(onlineCountdownInterval);
                onlineCountdownInterval = null;
            }
            if (onlineStatusPollTimer) {
                clearTimeout(onlineStatusPollTimer);
                onlineStatusPollTimer = null;
            }
        }

        function setOnlineStatusBanner(kind, messageHtml) {
            const banner = document.getElementById("onlinePaymentStatusBanner");
            if (!banner) return;
            banner.className = "alert py-2 px-3 small mb-3 rounded-3 d-flex align-items-center gap-2";
            if (kind === "waiting") {
                banner.classList.add("alert-info");
            } else if (kind === "warning") {
                banner.classList.add("alert-danger");
            } else if (kind === "success") {
                banner.classList.add("alert-success");
            } else {
                banner.classList.add("alert-secondary");
            }
            banner.innerHTML = messageHtml;
            banner.style.display = "flex";
        }

        function updateCountdownDisplay() {
            const textEl = document.getElementById("onlineCountdownText");
            const barEl = document.getElementById("onlineCountdownBar");
            const expiredOverlay = document.getElementById("onlineQrExpiredOverlay");
            const renewBtn = document.getElementById("btnRenewOnlineQr");

            const estServerNow = Date.now() + currentOnlineServerOffsetMs;
            const remainMs = Math.max(0, currentOnlineExpiresAtMs - estServerNow);
            const totalSec = Math.ceil(remainMs / 1000);
            const mins = Math.floor(totalSec / 60);
            const secs = totalSec % 60;
            const timeLabel = String(mins).padStart(2, "0") + ":" + String(secs).padStart(2, "0");

            if (textEl) textEl.textContent = timeLabel;
            if (barEl) {
                if (totalSec <= 0) {
                    barEl.className = "p-2 px-3 rounded-3 mb-3 d-flex align-items-center justify-content-between small border border-danger bg-danger bg-opacity-10 text-danger fw-bold";
                } else if (totalSec <= 30) {
                    barEl.className = "p-2 px-3 rounded-3 mb-3 d-flex align-items-center justify-content-between small border border-danger bg-danger bg-opacity-10 text-danger fw-bold";
                } else {
                    barEl.className = "p-2 px-3 rounded-3 mb-3 d-flex align-items-center justify-content-between small border bg-light text-dark fw-semibold";
                }
            }

            if (totalSec <= 0) {
                stopOnlinePaymentTimers();
                if (expiredOverlay) expiredOverlay.style.display = "flex";
                if (renewBtn) renewBtn.style.display = "inline-flex";
                setOnlineStatusBanner(
                    "warning",
                    '<i class="bi bi-hourglass-bottom fs-5 flex-shrink-0"></i><span><strong>Đã hết thời gian chờ (00:00)!</strong> Vui lòng KHÔNG chuyển khoản cho mã cũ để tránh lỗi hoặc tính nhầm. Hãy bấm <strong>Tạo mã QR mới</strong> nếu bạn vẫn muốn đặt.</span>'
                );
            } else if (totalSec <= 30) {
                setOnlineStatusBanner(
                    "warning",
                    '<i class="bi bi-exclamation-triangle-fill fs-5 flex-shrink-0"></i><span>Còn dưới <strong>' + totalSec + ' giây</strong>! Nếu chưa kịp chuyển, đừng chuyển lúc sát giờ để tránh tính nhầm — hãy đợi hết giờ để tạo mã mới.</span>'
                );
            }
        }

        function scheduleOnlineStatusPoll(delayMs) {
            if (!isModalPollingActive || !currentOnlineTxCode || !currentOnlineStatusToken) return;
            onlineStatusPollTimer = setTimeout(pollOnlinePaymentStatus, delayMs);
        }

        function pollOnlinePaymentStatus() {
            if (!isModalPollingActive || !currentOnlineTxCode || !currentOnlineStatusToken) return;
            const url = "${pageContext.request.contextPath}/payment/online/status?txCode="
                + encodeURIComponent(currentOnlineTxCode)
                + "&token=" + encodeURIComponent(currentOnlineStatusToken);

            fetch(url)
                .then(res => res.json())
                .then(data => {
                    if (!isModalPollingActive || !data || !data.success) {
                        scheduleOnlineStatusPoll(2500);
                        return;
                    }
                    if (data.expiresAt && data.serverNow) {
                        currentOnlineExpiresAtMs = data.expiresAt;
                        currentOnlineServerOffsetMs = data.serverNow - Date.now();
                    }

                    if (data.status === "PAID" && data.orderId) {
                        handleOnlinePaymentSuccess(data.orderId);
                        return;
                    }
                    if (data.status === "EXPIRED") {
                        currentOnlineExpiresAtMs = Date.now() + currentOnlineServerOffsetMs;
                        updateCountdownDisplay();
                        return;
                    }
                    if (data.status === "UNDERPAID") {
                        stopOnlinePaymentTimers();
                        setOnlineStatusBanner(
                            "warning",
                            '<i class="bi bi-exclamation-octagon-fill fs-5 flex-shrink-0"></i><span>Số tiền ngân hàng nhận được chưa đủ (' + formatMoney(data.receivedAmount || 0) + ' / ' + formatMoney(data.amount || 0) + '). Vui lòng liên hệ nhân viên quầy để được hỗ trợ ngay.</span>'
                        );
                        return;
                    }
                    if (data.status === "LATE_PAID_REFUND") {
                        stopOnlinePaymentTimers();
                        setOnlineStatusBanner(
                            "warning",
                            '<i class="bi bi-clock-history fs-5 flex-shrink-0"></i><span>Khoản chuyển đã về sau khi mã QR hết hạn nên hệ thống chưa tạo đơn tự động (chống tính x2). Vui lòng báo nhân viên quầy đối soát mã <strong>' + escapeHtml(currentOnlineTxCode) + '</strong>.</span>'
                        );
                        return;
                    }
                    if (data.status === "CANCELLED") {
                        stopOnlinePaymentTimers();
                        return;
                    }
                    scheduleOnlineStatusPoll(2500);
                })
                .catch(() => {
                    if (isModalPollingActive) {
                        scheduleOnlineStatusPoll(3000);
                    }
                });
        }

        function handleOnlinePaymentSuccess(orderId) {
            stopOnlinePaymentTimers();
            const expiredOverlay = document.getElementById("onlineQrExpiredOverlay");
            if (expiredOverlay) expiredOverlay.style.display = "none";
            setOnlineStatusBanner(
                "success",
                '<i class="bi bi-patch-check-fill fs-5 flex-shrink-0"></i><span><strong>Ngân hàng đã xác nhận thanh toán!</strong> Đơn hàng #' + orderId + ' đã tự động chuyển sang nhân viên. Đang mở biên lai...</span>'
            );
            try {
                sessionStorage.removeItem("coffee_cart");
                sessionStorage.removeItem("coffee_cart_table_id");
                sessionStorage.removeItem("coffee_online_idempotency_key");
                sessionStorage.removeItem("coffee_online_cart_sig");
                localStorage.removeItem("coffee_cart");
                localStorage.removeItem("coffee_cart_table_id");
            } catch (e) {}

            setTimeout(function () {
                window.location.href = "${pageContext.request.contextPath}/customer/order-success.jsp?orderId=" + encodeURIComponent(orderId) + "&onlineVerified=true";
            }, 900);
        }

        function startOrRenewOnlinePayment(forceNew) {
            if (isCreatingOnlinePayment) return;
            isCreatingOnlinePayment = true;

            const submitBtn = document.getElementById("submitOrderBtn");
            const renewBtn = document.getElementById("btnRenewOnlineQr");
            const errBox = document.getElementById("onlinePaymentErrorBox");
            const expiredOverlay = document.getElementById("onlineQrExpiredOverlay");
            const sandboxBox = document.getElementById("onlineSandboxBox");

            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Đang khởi tạo mã QR...';
            }
            if (renewBtn) renewBtn.disabled = true;
            if (errBox) { errBox.style.display = "none"; errBox.textContent = ""; }

            const idemKey = getOrCreateOnlineIdempotencyKey(Boolean(forceNew));
            const params = new URLSearchParams();
            params.set("idempotencyKey", idemKey);
            params.set("customerName", document.getElementById("customerName") ? document.getElementById("customerName").value.trim() : "");
            params.set("customerPhone", document.getElementById("customerPhone") ? document.getElementById("customerPhone").value.trim() : "");
            params.set("note", document.getElementById("note") ? document.getElementById("note").value.trim() : "");
            params.set("usePoints", document.getElementById("usePointsInput") ? document.getElementById("usePointsInput").value : "0");

            const orderChannelEl = document.querySelector("input[name='orderChannel']");
            params.set("orderChannel", orderChannelEl ? orderChannelEl.value : "online");
            const orderTypeEl = document.getElementById("orderType");
            params.set("orderType", orderTypeEl ? orderTypeEl.value : "MangVe");
            const tableIdEl = document.getElementById("tableId");
            if (tableIdEl && tableIdEl.value) {
                params.set("tableId", tableIdEl.value);
            }
            cart.forEach(item => {
                params.append("drinkIds", String(item.id));
                params.append("quantities", String(item.quantity));
                params.append("sizes", item.isCombo ? "M" : (item.size || "M"));
            });

            fetch("${pageContext.request.contextPath}/payment/online/create", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
                body: params.toString()
            })
                .then(res => res.json())
                .then(data => {
                    if (!data || !data.success) {
                        if (errBox) {
                            errBox.textContent = (data && data.error) ? data.error : "Chưa thể khởi tạo giao dịch thanh toán Online.";
                            errBox.style.display = "block";
                        }
                        if (!document.getElementById("onlinePaymentModal").classList.contains("show")) {
                            alert((data && data.error) ? data.error : "Chưa thể khởi tạo giao dịch thanh toán Online.");
                        }
                        return;
                    }

                    currentOnlineTxCode = data.txCode;
                    currentOnlineStatusToken = data.statusToken;
                    currentOnlineExpiresAtMs = data.expiresAt || (Date.now() + 300000);
                    currentOnlineServerOffsetMs = (data.serverNow || Date.now()) - Date.now();

                    const amountEl = document.getElementById("onlineModalAmount");
                    const txEl = document.getElementById("onlineModalTxCode");
                    const bankAccEl = document.getElementById("onlineModalBankAcc");
                    const bankTitleEl = document.getElementById("onlineModalBankOwner");
                    const qrImg = document.getElementById("onlineModalQrImg");
                    const qrFallback = document.getElementById("onlineModalQrFallback");

                    if (amountEl) amountEl.textContent = formatMoney(data.amount || 0);
                    if (txEl) txEl.textContent = data.txCode || "";
                    if (bankAccEl && data.bankAccount) bankAccEl.textContent = data.bankAccount;
                    if (bankTitleEl && data.bankCode && data.bankOwner) {
                        bankTitleEl.textContent = data.bankCode + " Bank • " + data.bankOwner;
                    }
                    if (qrFallback) qrFallback.style.display = "none";
                    if (qrImg && data.qrUrl) {
                        qrImg.style.display = "block";
                        qrImg.src = data.qrUrl;
                    }
                    if (expiredOverlay) expiredOverlay.style.display = "none";
                    if (renewBtn) renewBtn.style.display = "none";
                    if (sandboxBox) sandboxBox.style.display = data.sandboxEnabled ? "block" : "none";

                    const modalEl = document.getElementById("onlinePaymentModal");
                    if (modalEl) {
                        if (!modalEl.dataset.boundCloseCleanup) {
                            modalEl.addEventListener("hidden.bs.modal", function () {
                                stopOnlinePaymentTimers();
                            });
                            modalEl.dataset.boundCloseCleanup = "1";
                        }
                        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
                        modal.show();
                    }

                    if (data.status === "PAID" && data.orderId) {
                        handleOnlinePaymentSuccess(data.orderId);
                        return;
                    }
                    if (data.status === "EXPIRED") {
                        currentOnlineExpiresAtMs = Date.now() + currentOnlineServerOffsetMs;
                        updateCountdownDisplay();
                        return;
                    }

                    stopOnlinePaymentTimers();
                    isModalPollingActive = true;
                    setOnlineStatusBanner(
                        "waiting",
                        '<span class="spinner-border spinner-border-sm flex-shrink-0" role="status" aria-hidden="true"></span><span><strong>Đang chờ ngân hàng tự động xác nhận...</strong> Sau khi bạn chuyển đúng số tiền &amp; nội dung, đơn sẽ tự chuyển thẳng sang nhân viên.</span>'
                    );
                    updateCountdownDisplay();
                    onlineCountdownInterval = setInterval(updateCountdownDisplay, 500);
                    scheduleOnlineStatusPoll(2000);
                })
                .catch(() => {
                    alert("Lỗi kết nối máy chủ khi khởi tạo mã thanh toán Online.");
                })
                .finally(() => {
                    isCreatingOnlinePayment = false;
                    if (renewBtn) renewBtn.disabled = false;
                    selectPaymentMethod(document.getElementById("paymentMethodInput") ? document.getElementById("paymentMethodInput").value : "Online");
                    if (submitBtn && cart.length > 0) submitBtn.disabled = false;
                });
        }

        function cancelOnlinePaymentAndSwitchToCash() {
            stopOnlinePaymentTimers();
            if (currentOnlineTxCode && currentOnlineStatusToken) {
                const body = new URLSearchParams();
                body.set("txCode", currentOnlineTxCode);
                body.set("token", currentOnlineStatusToken);
                fetch("${pageContext.request.contextPath}/payment/online/cancel", {
                    method: "POST",
                    headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
                    body: body.toString()
                }).catch(() => {});
            }
            try {
                sessionStorage.removeItem("coffee_online_idempotency_key");
                sessionStorage.removeItem("coffee_online_cart_sig");
            } catch (e) {}
            currentOnlineTxCode = "";
            currentOnlineStatusToken = "";
            selectPaymentMethod("TienMat");
        }

        function simulateSandboxBankConfirm() {
            const simBtn = document.getElementById("btnSandboxSimulateBank");
            const errBox = document.getElementById("onlinePaymentErrorBox");
            if (!currentOnlineTxCode || !currentOnlineStatusToken) return;
            if (simBtn) {
                simBtn.disabled = true;
                simBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Đang gửi Webhook ngân hàng...';
            }
            if (errBox) { errBox.style.display = "none"; errBox.textContent = ""; }

            const body = new URLSearchParams();
            body.set("txCode", currentOnlineTxCode);
            body.set("token", currentOnlineStatusToken);

            fetch("${pageContext.request.contextPath}/api/payment/sandbox-confirm", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
                body: body.toString()
            })
                .then(res => res.json())
                .then(data => {
                    if (data && data.success && data.status === "PAID" && data.orderId) {
                        handleOnlinePaymentSuccess(data.orderId);
                    } else if (errBox) {
                        errBox.textContent = (data && (data.error || data.message)) ? (data.error || data.message) : "Không thể mô phỏng xác nhận.";
                        errBox.style.display = "block";
                    }
                })
                .catch(() => {
                    if (errBox) {
                        errBox.textContent = "Lỗi kết nối khi mô phỏng Webhook.";
                        errBox.style.display = "block";
                    }
                })
                .finally(() => {
                    if (simBtn) {
                        simBtn.disabled = false;
                        simBtn.innerHTML = '<i class="bi bi-bank me-1"></i> Giả lập Ngân hàng xác nhận tiền về (Local Test)';
                    }
                });
        }

        function openOnlinePaymentModal() {
            startOrRenewOnlinePayment(false);
        }

                        // Gửi biểu mẫu đặt món lên Server (Kiểm tra phương thức thanh toán — không hiện modal Lớp 1)
                        function submitOrder() {
                            if (cart.length === 0) {
                                alert("Giỏ hàng của bạn đang trống!");
                                return;
                            }

                            if (!validateCheckoutForm()) {
                                alert(IS_QR_MODE ? "Vui lòng nhập đầy đủ thông tin và chọn chỗ ngồi!" : "Vui lòng kiểm tra lại họ tên và số điện thoại hợp lệ!");
                                return;
                            }

                            const paymentMethodInput = document.getElementById("paymentMethodInput");
                            const paymentMethod = paymentMethodInput ? paymentMethodInput.value : "TienMat";
                            if (paymentMethod === "Online") {
                                openOnlinePaymentModal();
                                return;
                            }
                            finalizeAndSubmitOrderForm();
                        }
                    </script>

                    <!-- Modal Thông Báo Rất Tiếc (Không đủ điểm đổi) -->
                    <div class="modal fade" id="notEnoughPointsModal" tabindex="-1" aria-hidden="true">
                        <div class="modal-dialog modal-dialog-centered">
                            <div class="modal-content shadow-lg"
                                style="border-radius: 16px; overflow: hidden; border: 1px solid var(--border-color);">
                                <div class="modal-header border-0 py-3"
                                    style="background-color: var(--warm-sand); border-bottom: 1px solid var(--warm-sand-border) !important;">
                                    <h5 class="modal-title fw-bold d-flex align-items-center"
                                        style="color: var(--card-text);">
                                        <i class="bi bi-info-circle-fill fs-4 me-2"
                                            style="color: var(--accent-color);"></i>
                                        Rất tiếc! Chưa đủ điều kiện đổi điểm
                                    </h5>
                                    <button type="button" class="btn-close" data-bs-dismiss="modal"
                                        aria-label="Đóng"></button>
                                </div>
                                <div class="modal-body p-4 text-center bg-white">
                                    <div class="badge rounded-pill px-3 py-2 fs-6 mb-3 fw-semibold"
                                        style="background-color: var(--warm-sand); color: var(--card-text); border: 1px solid var(--warm-sand-border);">
                                        <i class="bi bi-star-fill me-1" style="color: var(--accent-color);"></i> Số điểm
                                        hiện tại: <span id="modalCurrentPointsCount">0</span> điểm
                                    </div>
                                    <p class="text-muted mb-3 fs-6">
                                        Quý khách chưa đủ điều kiện sử dụng tính năng đổi điểm giảm giá cho đơn hàng
                                        này.
                                    </p>
                                    <div class="p-3 rounded-3 text-start mb-0 sand-summary-box">
                                        <small class="d-block fw-bold mb-1" style="color: var(--card-text);"><i
                                                class="bi bi-info-circle-fill me-1"
                                                style="color: var(--accent-color);"></i> Quy định tích điểm:</small>
                                        <ul class="mb-0 text-muted small ps-3">
                                            <li>Cần tích lũy <strong>tối thiểu 50 điểm</strong> để bắt đầu đổi giảm giá.
                                            </li>
                                            <li>Tỷ lệ đổi: <strong>50 điểm = Giảm 7%</strong> tổng hóa đơn.</li>
                                            <li>Mỗi <strong>10.000đ</strong> thanh toán đơn hàng bạn sẽ nhận ngay
                                                <strong>1 điểm</strong>.
                                            </li>
                                        </ul>
                                    </div>
                                </div>
                                <div class="modal-footer border-0 p-3 justify-content-center"
                                    style="background-color: var(--bg-color);">
                                    <button type="button" class="btn btn-bronze px-4 py-2 rounded-pill shadow-sm"
                                        data-bs-dismiss="modal">
                                        <i class="bi bi-check-lg me-1"></i> Đã hiểu
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Modal Xác Nhận Đổi Điểm Tối Đa -->
                    <div class="modal fade" id="confirmRedeemPointsModal" tabindex="-1" aria-hidden="true">
                        <div class="modal-dialog modal-dialog-centered">
                            <div class="modal-content shadow-lg"
                                style="border-radius: 16px; overflow: hidden; border: 1px solid var(--border-color);">
                                <div class="modal-header border-0 py-3" style="background-color: var(--primary-color);">
                                    <h5 class="modal-title fw-bold text-white d-flex align-items-center">
                                        <i class="bi bi-gift-fill fs-4 me-2" style="color: var(--accent-color);"></i>
                                        Xác nhận đổi điểm giảm giá
                                    </h5>
                                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
                                        aria-label="Đóng"></button>
                                </div>
                                <div class="modal-body p-4 bg-white">
                                    <p class="text-muted mb-3">
                                        Bạn có muốn sử dụng số điểm tích lũy tối đa để nhận ưu đãi giảm giá cho đơn hàng
                                        này?
                                    </p>

                                    <div class="p-3 rounded-3 mb-3 sand-summary-box">
                                        <div class="d-flex justify-content-between align-items-center mb-2">
                                            <span class="text-muted small">Điểm tích lũy hiện có:</span>
                                            <strong style="color: var(--card-text);"><span
                                                    id="modalTotalPointsAvailable">0</span> điểm</strong>
                                        </div>
                                        <div class="d-flex justify-content-between align-items-center mb-2">
                                            <span class="text-muted small">Điểm sử dụng tối đa:</span>
                                            <strong class="fs-5 cow-price"><span id="modalPointsToRedeem">0</span>
                                                điểm</strong>
                                        </div>
                                        <div class="d-flex justify-content-between align-items-center mb-2">
                                            <span class="text-muted small">Ưu đãi giảm giá nhận được:</span>
                                            <strong class="text-danger fs-5">-<span id="modalDiscountPercent">0</span>%
                                                (<span id="modalDiscountAmount">0đ</span>)</strong>
                                        </div>
                                        <hr class="my-2" style="border-color: var(--warm-sand-border); opacity: 1;">
                                        <div class="d-flex justify-content-between align-items-center">
                                            <span class="text-muted small">Điểm còn lại sau khi đổi:</span>
                                            <span class="fw-bold" style="color: var(--card-text);"><span
                                                    id="modalRemainingPoints">0</span> điểm</span>
                                        </div>
                                    </div>

                                    <small class="text-muted d-block text-center">
                                        <i class="bi bi-shield-check me-1" style="color: var(--primary-color);"></i>Số
                                        điểm sử dụng sẽ được tự động trừ sau khi đặt đơn thành công.
                                    </small>
                                </div>
                                <div class="modal-footer border-0 p-3" style="background-color: var(--bg-color);">
                                    <button type="button"
                                        class="btn btn-outline-secondary fw-semibold px-4 py-2 rounded-pill bg-white"
                                        data-bs-dismiss="modal">
                                        Hủy bỏ
                                    </button>
                                    <button type="button" class="btn btn-coffee px-4 py-2 rounded-pill shadow-sm"
                                        id="btnConfirmApplyPoints">
                                        <i class="bi bi-gift-fill me-1"></i> Đồng ý đổi ngay
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Modal Xác Nhận Xóa 1 Món Khỏi Giỏ Hàng -->
                    <div class="modal fade" id="confirmRemoveItemModal" tabindex="-1" aria-hidden="true">
                        <div class="modal-dialog modal-dialog-centered">
                            <div class="modal-content shadow-lg"
                                style="border-radius: 16px; overflow: hidden; border: 1px solid var(--border-color);">
                                <div class="modal-header border-0 py-3"
                                    style="background-color: var(--warm-sand); border-bottom: 1px solid var(--warm-sand-border) !important;">
                                    <h5 class="modal-title fw-bold text-danger d-flex align-items-center">
                                        <i class="bi bi-trash3-fill text-danger fs-4 me-2"></i>
                                        Xác nhận xóa món
                                    </h5>
                                    <button type="button" class="btn-close" data-bs-dismiss="modal"
                                        aria-label="Đóng"></button>
                                </div>
                                <div class="modal-body p-4 text-center bg-white">
                                    <img id="removeItemModalImg" src="" alt="Món nước"
                                        class="rounded-3 mb-3 shadow-sm border"
                                        style="width: 72px; height: 72px; object-fit: cover;">
                                    <h6 class="fw-bold mb-1 fs-5" style="color: var(--card-text);"
                                        id="removeItemModalName">Tên món</h6>
                                    <p class="text-muted small mb-3">Vui lòng chọn số lượng bạn muốn giảm hoặc xóa khỏi
                                        giỏ hàng:</p>

                                    <div class="p-3 rounded-3 mb-0 sand-summary-box">
                                        <div class="d-flex align-items-center justify-content-between mb-3">
                                            <span class="text-muted small fw-bold">Số lượng hiện có trong giỏ:</span>
                                            <span class="badge rounded-pill px-3 py-1 fs-6"
                                                style="background-color: var(--primary-color); color: #ffffff;"
                                                id="removeItemModalTotalQty">0</span>
                                        </div>

                                        <div class="d-flex align-items-center justify-content-between mb-2">
                                            <label for="removeItemModalQtyInput" class="small fw-bold me-2"
                                                style="color: var(--card-text);">Số lượng muốn xóa:</label>
                                            <div class="d-flex align-items-center gap-1">
                                                <button type="button"
                                                    class="btn btn-sm btn-outline-danger rounded-circle p-0 bg-white"
                                                    style="width:30px; height:30px; line-height:1;"
                                                    onclick="changeModalRemoveQty(-1)">
                                                    <i class="bi bi-dash fs-6"></i>
                                                </button>
                                                <input type="number" id="removeItemModalQtyInput"
                                                    class="form-control glass-input bg-white text-center fw-bold px-1"
                                                    style="width: 65px; height: 34px;" value="1" min="1"
                                                    oninput="updateRemoveItemModalCalculation()">
                                                <button type="button"
                                                    class="btn btn-sm btn-outline-danger rounded-circle p-0 bg-white"
                                                    style="width:30px; height:30px; line-height:1;"
                                                    onclick="changeModalRemoveQty(1)">
                                                    <i class="bi bi-plus fs-6"></i>
                                                </button>
                                            </div>
                                        </div>

                                        <div class="text-end mb-2">
                                            <button type="button"
                                                class="btn btn-link btn-sm text-danger p-0 text-decoration-none fw-semibold"
                                                onclick="setModalRemoveAllQty()">
                                                <i class="bi bi-check2-all me-1"></i>Chọn xóa tất cả số lượng món này
                                            </button>
                                        </div>

                                        <hr class="my-2" style="border-color: var(--warm-sand-border); opacity: 1;">

                                        <div class="d-flex justify-content-between align-items-center">
                                            <span class="text-muted small">Số tiền tương ứng giảm:</span>
                                            <span class="fw-bold text-danger fs-5"
                                                id="removeItemModalSubtotal">0đ</span>
                                        </div>
                                    </div>
                                </div>
                                <div class="modal-footer border-0 p-3 justify-content-center"
                                    style="background-color: var(--bg-color);">
                                    <button type="button"
                                        class="btn btn-outline-secondary fw-semibold px-4 py-2 rounded-pill bg-white"
                                        data-bs-dismiss="modal">
                                        Hủy bỏ
                                    </button>
                                    <button type="button"
                                        class="btn btn-danger fw-bold px-4 py-2 rounded-pill shadow-sm"
                                        id="btnConfirmRemoveItem">
                                        <i class="bi bi-trash3-fill me-1"></i> Đồng ý xóa
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

    <!-- Modal Tùy Chỉnh Số Lượng Xóa Cho Tất Cả Món -->
    <div class="modal fade" id="confirmClearCartModal" tabindex="-1" aria-labelledby="confirmClearCartModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered modal-lg">
            <div class="modal-content shadow-lg" style="border-radius: 16px; overflow: hidden; border: 1px solid var(--border-color);">
                <div class="modal-header border-0 py-3" style="background-color: var(--warm-sand); border-bottom: 1px solid var(--warm-sand-border) !important;">
                    <h5 class="modal-title fw-bold text-danger d-flex align-items-center" id="confirmClearCartModalLabel">
                        <i class="bi bi-trash3-fill text-danger fs-4 me-2"></i>
                        Số lượng xóa của tất cả món đã chọn
                    </h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body p-4 bg-white">
                    <p class="text-muted small mb-3">Tùy chỉnh số lượng cần giảm/xóa cho từng món nước bạn đã thêm vào giỏ hàng:</p>

                    <!-- Danh sách các món trong giỏ hàng -->
                    <div id="clearCartModalItemsList" class="mb-3 overflow-y-auto pe-1" style="max-height: 320px;">
                    </div>

                    <div class="d-flex flex-wrap gap-2 justify-content-between align-items-center p-3 rounded-3 sand-summary-box">
                        <button type="button" class="btn btn-sm btn-outline-danger rounded-pill px-3 bg-white" onclick="setAllClearCartQtyToMax()">
                            <i class="bi bi-trash3 me-1"></i>Chọn xóa toàn bộ giỏ hàng
                        </button>
                        <div>
                            <span class="text-muted small me-2">Tổng tiền giảm:</span>
                            <span class="fw-bold text-danger fs-5" id="clearCartModalTotalReducePrice">0đ</span>
                        </div>
                    </div>
                </div>
                <div class="modal-footer border-0 p-3 justify-content-center" style="background-color: var(--bg-color);">
                    <button type="button" class="btn btn-outline-secondary fw-semibold px-4 py-2 rounded-pill bg-white" data-bs-dismiss="modal">
                        Hủy bỏ
                    </button>
                    <button type="button" class="btn btn-danger fw-bold px-4 py-2 rounded-pill shadow-sm" id="btnConfirmClearCart">
                        <i class="bi bi-check2-circle me-1"></i> Xác nhận xóa
                    </button>
                </div>
            </div>
        </div>
    </div>
    <!-- Modal Thanh Toán Online (Đếm ngược 5 phút & Chờ ngân hàng xác nhận tự động, chống x2 tiền) -->
    <div class="modal fade" id="onlinePaymentModal" tabindex="-1" aria-hidden="true" data-bs-backdrop="static">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content shadow-lg" style="border-radius: 18px; overflow: hidden; border: 1px solid var(--border-color);">
                <div class="modal-header border-0 py-3" style="background-color: var(--primary-color);">
                    <h5 class="modal-title fw-bold text-white d-flex align-items-center">
                        <i class="bi bi-qr-code-scan fs-4 me-2" style="color: var(--accent-color);"></i>
                        Quét Mã &amp; Chờ Xác Nhận Ngân Hàng
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
                </div>
                <div class="modal-body p-4 bg-white">
                    <div id="onlineCountdownBar" class="p-2 px-3 rounded-3 mb-3 d-flex align-items-center justify-content-between small border bg-light text-dark fw-semibold">
                        <span><i class="bi bi-stopwatch me-1"></i>Thời gian giữ mã QR (tránh thanh toán trễ):</span>
                        <span class="fs-5 fw-bold tabular-nums" id="onlineCountdownText">05:00</span>
                    </div>

                    <div id="onlinePaymentStatusBanner" class="alert alert-info py-2 px-3 small mb-3 rounded-3 d-flex align-items-center gap-2">
                        <span class="spinner-border spinner-border-sm flex-shrink-0" role="status" aria-hidden="true"></span>
                        <span><strong>Đang chờ ngân hàng tự động xác nhận...</strong> Đơn sẽ tự chuyển sang nhân viên ngay khi tiền về.</span>
                    </div>

                    <div class="text-center mb-3">
                        <div class="position-relative d-inline-block p-2 rounded-4 border bg-white shadow-sm mb-2">
                            <img id="onlineModalQrImg"
                                 src=""
                                 alt="QR Thanh toán"
                                 style="width: 196px; height: 196px; object-fit: contain;"
                                 onerror="this.style.display='none'; document.getElementById('onlineModalQrFallback').style.display='flex';">
                            <div id="onlineModalQrFallback"
                                 class="align-items-center justify-content-center flex-column text-muted"
                                 style="display: none; width: 196px; height: 196px; background: #f8f6f2; border-radius: 12px;">
                                <i class="bi bi-qr-code fs-1 mb-1" style="color: var(--primary-color);"></i>
                                <small class="px-2">Chuyển khoản theo thông tin bên dưới</small>
                            </div>
                            <div id="onlineQrExpiredOverlay"
                                 class="position-absolute top-0 start-0 w-100 h-100 rounded-4 align-items-center justify-content-center flex-column text-center p-2"
                                 style="display: none; background: rgba(255,255,255,0.92); backdrop-filter: blur(3px);">
                                <i class="bi bi-x-octagon-fill text-danger fs-2 mb-1"></i>
                                <span class="fw-bold text-danger small">Mã QR đã hết hạn</span>
                                <small class="text-muted" style="font-size: 0.72rem;">KHÔNG chuyển khoản mã này</small>
                            </div>
                        </div>
                        <div class="small text-muted">Giữ nguyên <strong>Số tiền</strong> &amp; <strong>Nội dung CK</strong> để hệ thống tự duyệt đơn</div>
                    </div>

                    <div class="alert alert-warning border-0 py-2 px-3 small mb-3 rounded-3"
                         style="background-color: var(--warm-sand); color: var(--card-text);">
                        <i class="bi bi-shield-lock-fill me-1" style="color: var(--accent-color);"></i>
                        Với hình thức <strong>Thanh toán Online</strong>, đơn hàng chỉ được chuyển vào bếp sau khi hệ thống xác nhận đã nhận đủ tiền bên dưới.
                    </div>

                    <div class="p-3 rounded-3 sand-summary-box mb-3 small">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="text-muted">Số tiền cần thanh toán:</span>
                            <strong class="fs-5 cow-price tabular-nums" id="onlineModalAmount">0đ</strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="text-muted">Ngân hàng / Chủ TK:</span>
                            <strong id="onlineModalBankOwner" style="color: var(--card-text);">MB Bank • THE COW COFFEE</strong>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="text-muted">Số tài khoản:</span>
                            <span class="d-flex align-items-center gap-2">
                                <strong class="tabular-nums" id="onlineModalBankAcc">0381234567</strong>
                                <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2 rounded-pill" onclick="copyOnlinePayField('onlineModalBankAcc')">Copy</button>
                            </span>
                        </div>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="text-muted">Nội dung CK:</span>
                            <span class="d-flex align-items-center gap-2">
                                <strong class="text-danger tabular-nums" id="onlineModalTxCode">COW000000</strong>
                                <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2 rounded-pill" onclick="copyOnlinePayField('onlineModalTxCode')">Copy</button>
                            </span>
                        </div>
                    </div>

                    <div id="onlineSandboxBox" class="p-2 px-3 rounded-3 border border-warning bg-warning bg-opacity-10 mb-2 small" style="display: none;">
                        <div class="fw-bold text-dark mb-1"><i class="bi bi-wrench-adjustable-circle me-1"></i>Chế độ Test Local (Sandbox)</div>
                        <div class="text-muted mb-2" style="font-size: 0.76rem;">Mô phỏng Webhook ngân hàng báo đã nhận đủ tiền cho mã giao dịch đang chờ:</div>
                        <button type="button" id="btnSandboxSimulateBank" class="btn btn-sm btn-warning fw-bold w-100 rounded-pill" onclick="simulateSandboxBankConfirm()">
                            <i class="bi bi-bank me-1"></i> Giả lập Ngân hàng xác nhận tiền về (Local Test)
                        </button>
                    </div>

                    <div id="onlinePaymentErrorBox" class="alert alert-danger py-2 px-3 small mb-0" style="display: none;"></div>
                </div>
                <div class="modal-footer border-0 p-3 d-flex gap-2 justify-content-between" style="background-color: var(--bg-color);">
                    <button type="button" class="btn btn-outline-secondary fw-semibold px-3 py-2 rounded-pill bg-white" data-bs-dismiss="modal" onclick="cancelOnlinePaymentAndSwitchToCash()">
                        Hủy / Đổi sang tiền mặt
                    </button>
                    <button type="button" id="btnRenewOnlineQr" class="btn btn-coffee px-4 py-2 rounded-pill shadow-sm align-items-center" style="display: none;" onclick="startOrRenewOnlinePayment(true)">
                        <i class="bi bi-arrow-clockwise me-1"></i> Tạo mã QR mới
                    </button>
                </div>
            </div>
        </div>
    </div>
</body>
</html>