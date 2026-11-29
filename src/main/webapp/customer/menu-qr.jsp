<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%
    // Bảo vệ: Chỉ cho phép truy cập trang QR tại quán khi đã qua /menu có mã bàn hợp lệ
    if (request.getAttribute("drinks") == null || request.getAttribute("scannedTable") == null) {
        response.sendRedirect(request.getContextPath() + "/menu");
        return;
    }
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Thực Đơn Tại Quán (QR) - The Cow Coffee</title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@400;500;600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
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
            background-color: rgba(255, 255, 255, 0.07);
            color: #f8f6f2;
            font-size: 0.86rem;
            font-weight: 600;
            white-space: nowrap;
        }

        .header-cart-pill {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            padding: 7px 14px;
            border-radius: 999px;
            border: 1.5px solid #c29b62;
            background-color: #c29b62;
            color: #183529;
            font-size: 0.86rem;
            font-weight: 800;
            white-space: nowrap;
            text-decoration: none;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.16);
            transition: transform 0.15s ease, background-color 0.2s ease;
        }

        .header-cart-pill:hover {
            background-color: #d2ad75;
            color: #183529;
            transform: translateY(-1px);
        }

        .header-cart-badge {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 22px;
            height: 22px;
            padding: 0 6px;
            border-radius: 999px;
            background-color: #183529;
            color: #ffffff;
            font-size: 0.75rem;
            font-weight: 800;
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

        .drink-img-wrapper {
            position: relative;
            overflow: hidden;
            height: 200px;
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

        .btn-coffee {
            background-color: var(--primary-color);
            border: 1px solid var(--primary-color);
            color: #ffffff !important;
            font-weight: 600;
            border-radius: 999px;
            padding: 8px 16px;
            transition: background-color 0.2s ease, transform 0.15s ease, box-shadow 0.2s ease;
            white-space: nowrap;
        }

        .btn-coffee:hover {
            background-color: var(--primary-hover);
            border-color: var(--primary-hover);
            transform: translateY(-1px);
            box-shadow: 0 6px 16px rgba(24, 53, 41, 0.22);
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

        .glass-input {
            background: var(--input-bg);
            border: 1px solid var(--border-color);
            color: var(--card-text);
            border-radius: 10px;
            padding: 10px 14px;
        }

        .glass-input:focus {
            background: #ffffff;
            border-color: var(--primary-color);
            color: var(--card-text);
            box-shadow: 0 0 0 0.2rem rgba(24, 53, 41, 0.12);
            outline: none;
        }

        .brand-title {
            color: var(--card-text);
            font-family: 'Outfit', 'Plus Jakarta Sans', sans-serif;
            font-weight: 700;
            letter-spacing: -0.02em;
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
            .header-cart-pill,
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
            .header-cart-badge {
                min-width: 18px;
                height: 18px;
                font-size: 0.7rem;
                padding: 0 5px;
            }
            .drink-img-wrapper {
                height: 138px;
            }
            .btn-ask-drink {
                top: 7px;
                right: 7px;
                padding: 3px 8px;
                font-size: 0.68rem;
            }
            .drink-card-title {
                font-size: 0.92rem !important;
            }
            .drink-card-desc {
                font-size: 0.76rem !important;
                min-height: 32px !important;
                margin-bottom: 10px !important;
            }
            .drink-card-price {
                font-size: 1rem !important;
            }
            .btn-add-drink-mobile {
                width: 100%;
                padding: 7px 10px !important;
                font-size: 0.8rem !important;
            }
        }
    </style>
</head>
<body>

    <!-- Ngữ cảnh ẩn cho Widget Chat (Tại quán QR) -->
    <input type="hidden" id="orderType" value="TaiCho">
    <input type="hidden" id="tableId" value="${scannedTable.maBan}" data-table-name="<c:out value='${scannedTable.tenBan}' escapeXml='true'/>">

    <!-- Thanh tiêu đề The Cow Coffee (Nút Giỏ hàng nằm ngay bên trái pill QR bàn) -->
    <header class="cow-header py-3 mb-4 shadow-sm">
        <div class="container-fluid px-2 px-sm-3 px-md-4 px-xl-5 d-flex justify-content-between align-items-center gap-2" style="max-width: 1480px;">
            <div class="d-flex align-items-center gap-2 gap-sm-3 min-w-0">
                <img src="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png"
                     alt="The Cow Coffee"
                     width="44"
                     height="44"
                     class="brand-logo-img">
                <div class="min-w-0" style="line-height: 1.2;">
                    <h1 class="h4 m-0 fw-bold text-white cow-brand-title text-truncate" style="font-family: 'Outfit', 'Plus Jakarta Sans', sans-serif;">The Cow Coffee</h1>
                    <small class="fw-semibold d-block cow-brand-sub text-truncate" style="color: var(--accent-color); font-size: 0.84rem;">Coffee and Chill</small>
                </div>
            </div>

            <div class="d-flex align-items-center gap-2 flex-shrink-0">
                <a href="${pageContext.request.contextPath}/cart?tableId=${scannedTable.maBan}" class="header-cart-pill" id="headerCartBtn" aria-label="Xem giỏ hàng">
                    <i class="bi bi-cart3"></i>
                    <span>Giỏ hàng</span>
                    <span class="header-cart-badge" id="headerCartBadge">0</span>
                </a>
                <span class="header-open-pill" id="headerTablePill">
                    <i class="bi bi-qr-code-scan" id="headerTablePillIcon" style="color: var(--accent-color);"></i>
                    <span id="headerTablePillText">Tại quán • <c:out value="${scannedTable.tenBan}" /></span>
                </span>
                <span class="header-open-pill d-none d-md-inline-flex">
                    <i class="bi bi-clock-fill" style="color: var(--accent-color);"></i>
                    <span>Open: 7:00 - 22:00</span>
                </span>
            </div>
        </div>
    </header>

    <div class="container-fluid px-3 px-md-4 px-xl-5 pb-5" style="max-width: 1480px;">
        <c:if test="${not empty sessionScope.orderError}">
            <div class="alert alert-danger alert-dismissible fade show border-0 glass-panel shadow mb-4 text-danger" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <strong>Lỗi đặt món!</strong> ${sessionScope.orderError}
                <% session.removeAttribute("orderError"); %>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- Thanh tìm kiếm & lọc danh mục trải dài hết trang -->
        <div class="glass-panel p-3 p-md-4 mb-4">
            <div class="row g-2 g-md-3 align-items-center">
                <div class="col-12 col-md-8 col-lg-9">
                    <div class="input-group rounded-3" style="background-color: var(--input-bg); border: 1px solid var(--border-color);">
                        <span class="input-group-text bg-transparent border-0 text-muted" id="search-addon">
                            <i class="bi bi-search"></i>
                        </span>
                        <input type="text" class="form-control bg-transparent border-0 ps-0 shadow-none"
                               id="searchInput" placeholder="Tìm kiếm đồ uống yêu thích của bạn..." aria-describedby="search-addon"
                               oninput="filterDrinks()">
                    </div>
                </div>
                <div class="col-12 col-md-4 col-lg-3">
                    <select class="form-select glass-input" id="sortSelect" onchange="filterDrinks()" aria-label="Sắp xếp đồ uống">
                        <option value="">Sắp xếp mặc định</option>
                        <option value="asc">Giá: Thấp đến Cao</option>
                        <option value="desc">Giá: Cao đến Thấp</option>
                    </select>
                </div>
            </div>

            <div class="d-flex gap-2 overflow-x-auto mt-3 pt-2 pb-1">
                <button type="button" class="category-pill active" data-category="all" onclick="selectCategory('all', this)">Tất cả</button>
                <c:forEach var="cat" items="${categories}">
                    <button type="button" class="category-pill" data-category="${cat.maDanhMuc}" onclick="selectCategory('${cat.maDanhMuc}', this)">
                        ${cat.tenDanhMuc}
                    </button>
                </c:forEach>
            </div>
        </div>

        <!-- Tiêu đề thực đơn -->
        <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
            <h3 class="fw-bold m-0 brand-title h4">
                <i class="bi bi-cup-straw me-2" style="color: var(--primary-color);"></i>Thực Đơn Đồ Uống
            </h3>
            <span class="text-muted fw-semibold small flex-shrink-0" id="drinksCountText">Đang hiển thị: ${drinks.size()} món</span>
        </div>

        <!-- Lưới món ăn full-width (2 cột điện thoại, 3 cột tablet, 4 cột desktop) -->
        <div class="row g-2 g-sm-3" id="drinksGrid">
            <c:forEach var="drink" items="${drinks}">
                <div class="col-6 col-md-4 col-lg-3 drink-card-item"
                     data-id="${drink.maSanPham}"
                     data-name="<c:out value='${drink.tenSanPham}' escapeXml='true'/>"
                     data-price="${drink.giaCoBan}"
                     data-category="${drink.category.maDanhMuc}">
                    <div class="glass-card d-flex flex-column">
                        <div class="drink-img-wrapper">
                            <button type="button"
                                    class="btn-ask-drink"
                                    data-name="<c:out value='${drink.tenSanPham}' escapeXml='true'/>"
                                    title="Hỏi nhân viên về món này"
                                    onclick="openChatWithDrink(this.getAttribute('data-name'))">
                                <i class="bi bi-chat-dots-fill"></i>
                                <span>Hỏi món</span>
                            </button>
                            <c:choose>
                                <c:when test="${not empty drink.hinhAnh}">
                                    <c:set var="imgUrl" value="${drink.hinhAnh}" />
                                    <c:if test="${!drink.hinhAnh.startsWith('http') && !drink.hinhAnh.startsWith('data:') && !drink.hinhAnh.startsWith('/')}">
                                        <c:set var="imgUrl" value="${pageContext.request.contextPath}/admin/images/${drink.hinhAnh}" />
                                    </c:if>
                                    <img src="${imgUrl}" class="drink-img" alt="${drink.tenSanPham}" onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/${drink.hinhAnh}'; if(this.naturalWidth===0){this.src='https://images.unsplash.com/photo-1541167760496-1628856ab772?w=500';}">
                                </c:when>
                                <c:otherwise>
                                    <c:set var="imgUrl" value="https://images.unsplash.com/photo-1541167760496-1628856ab772?w=500" />
                                    <img src="${imgUrl}" class="drink-img" alt="${drink.tenSanPham}">
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="p-2 p-sm-3 flex-grow-1 d-flex flex-column justify-content-between">
                            <div>
                                <h5 class="fw-bold mb-1 text-truncate-2 drink-card-title" style="color: var(--card-text); font-size: 1.05rem;">${drink.tenSanPham}</h5>
                                <p class="text-muted small text-truncate-2 mb-3 drink-card-desc" style="min-height: 38px;">${drink.moTa}</p>
                            </div>
                            <div class="d-flex flex-column flex-sm-row justify-content-between align-items-stretch align-items-sm-center mt-auto gap-2">
                                <span class="fs-5 fw-bold cow-price drink-card-price">
                                    <fmt:formatNumber value="${drink.giaCoBan}" type="currency" currencySymbol="đ" maxFractionDigits="0"/>
                                </span>
                                <button type="button"
                                        data-id="${drink.maSanPham}"
                                        data-name="<c:out value='${drink.tenSanPham}' escapeXml='true'/>"
                                        data-price="${drink.giaCoBan}"
                                        data-img="<c:out value='${imgUrl}' escapeXml='true'/>"
                                        onclick="addToCartFromBtn(this, event)"
                                        class="btn btn-coffee btn-sm px-3 rounded-pill btn-add-drink-mobile">
                                    <i class="bi bi-plus-lg me-1" style="pointer-events: none;"></i><span style="pointer-events: none;">Thêm món</span>
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>

            <c:if test="${not empty drinks}">
                <div class="col-12" id="emptySearchState" style="display: none;">
                    <div class="glass-panel p-4 text-center">
                        <i class="bi bi-search fs-2 d-block mb-2" style="color: var(--accent-color);"></i>
                        <h6 class="fw-bold mb-1" style="color: var(--card-text);">Không tìm thấy đồ uống phù hợp</h6>
                        <p class="text-muted small mb-3">Thử nhập từ khóa khác (có dấu hoặc không dấu) hoặc chọn lại danh mục.</p>
                        <button type="button" class="btn btn-coffee btn-sm px-4 rounded-pill" onclick="resetDrinkFilters()">
                            Xem tất cả món
                        </button>
                    </div>
                </div>
            </c:if>

            <c:if test="${empty drinks}">
                <div class="col-12 py-5 text-center">
                    <div class="glass-panel p-5 mx-auto" style="max-width: 600px;">
                        <i class="bi bi-cup-hot fs-1 mb-3" style="color: var(--primary-color);"></i>
                        <h4 class="fw-bold mb-3">Chào mừng bạn đến với The Cow Coffee!</h4>
                        <p class="text-muted mb-4">
                            Hiện tại hệ thống thực đơn chưa được nạp dữ liệu đồ uống hoặc đang nâng cấp.
                        </p>
                        <a href="${pageContext.request.contextPath}/admin/login" class="btn btn-coffee px-4 rounded-pill">
                            <i class="bi bi-shield-lock-fill me-2"></i> Truy cập Trang Quản Trị
                        </a>
                    </div>
                </div>
            </c:if>
        </div>
    </div>

    <!-- Toast thông báo thêm món (không che nút Chat góc phải dưới) -->
    <div id="menuCartToastContainer" class="toast-container position-fixed bottom-0 start-0 p-3" style="z-index: 1055;"></div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        const CURRENT_QR_TABLE_ID = "${scannedTable.maBan}";
        let cart = [];
        let activeCategory = 'all';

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

        function updateHeaderCartBadge() {
            const badge = document.getElementById("headerCartBadge");
            if (!badge) return;
            const totalQty = cart.reduce((sum, item) => sum + (parseInt(item.quantity, 10) || 0), 0);
            badge.textContent = String(totalQty);
        }

        function saveCart() {
            try {
                sessionStorage.setItem("coffee_cart", JSON.stringify(cart));
                if (CURRENT_QR_TABLE_ID) {
                    sessionStorage.setItem("coffee_cart_table_id", CURRENT_QR_TABLE_ID);
                }
            } catch (e) {}
            updateHeaderCartBadge();
        }

        function showAddedToast(name) {
            const container = document.getElementById("menuCartToastContainer");
            if (!container) return;
            container.textContent = "";

            const toast = document.createElement("div");
            toast.className = "toast align-items-center text-white border-0 show shadow-lg rounded-4";
            toast.style.backgroundColor = "#183529";
            toast.setAttribute("role", "status");

            const row = document.createElement("div");
            row.className = "d-flex align-items-center justify-content-between px-3 py-2 gap-3";

            const msg = document.createElement("div");
            msg.className = "small fw-semibold";
            msg.textContent = "Đã thêm " + (name || "món") + " vào giỏ";

            const link = document.createElement("a");
            link.href = "${pageContext.request.contextPath}/cart?tableId=" + encodeURIComponent(CURRENT_QR_TABLE_ID);
            link.className = "btn btn-sm rounded-pill fw-bold flex-shrink-0";
            link.style.backgroundColor = "#c29b62";
            link.style.color = "#183529";
            link.textContent = "Xem giỏ";

            row.appendChild(msg);
            row.appendChild(link);
            toast.appendChild(row);
            container.appendChild(toast);

            setTimeout(() => {
                if (toast.parentNode) toast.remove();
            }, 2600);
        }

        function addToCartFromBtn(btn, event) {
            if (event) event.stopPropagation();
            if (!btn) return;
            const button = btn.closest ? (btn.closest("button") || btn) : btn;
            const id = parseInt(button.getAttribute("data-id"), 10);
            const name = button.getAttribute("data-name") || "Món nước";
            const price = parseFloat(button.getAttribute("data-price")) || 0;
            const img = button.getAttribute("data-img") || "https://images.unsplash.com/photo-1541167760496-1628856ab772?w=500";
            if (isNaN(id) || id <= 0) return;

            const existingItem = cart.find(item => item.id === id);
            if (existingItem) {
                existingItem.quantity += 1;
            } else {
                cart.push({ id: id, name: name, price: price, img: img, quantity: 1 });
            }
            saveCart();
            showAddedToast(name);
        }
        window.addToCartFromBtn = addToCartFromBtn;

        function selectCategory(catId, element) {
            activeCategory = catId;
            document.querySelectorAll('.category-pill').forEach(pill => pill.classList.remove('active'));
            if (element) element.classList.add('active');
            filterDrinks();
        }

        function filterDrinks() {
            const searchRaw = document.getElementById("searchInput").value;
            const searchVal = normalizeVi(searchRaw);
            const sortVal = document.getElementById("sortSelect").value;
            const items = document.querySelectorAll(".drink-card-item");

            let visibleCount = 0;
            const drinkArr = [];

            items.forEach(item => {
                const normalizedName = normalizeVi(item.getAttribute("data-name") || "");
                const category = item.getAttribute("data-category");
                const matchesCategory = (activeCategory === 'all' || category === activeCategory);
                const matchesSearch = (searchVal === '' || normalizedName.includes(searchVal));

                if (matchesCategory && matchesSearch) {
                    item.style.display = "";
                    drinkArr.push(item);
                    visibleCount++;
                } else {
                    item.style.display = "none";
                }
            });

            const grid = document.getElementById("drinksGrid");
            if (sortVal === 'asc') {
                drinkArr.sort((a, b) => parseFloat(a.getAttribute("data-price")) - parseFloat(b.getAttribute("data-price")));
                drinkArr.forEach(item => grid.appendChild(item));
            } else if (sortVal === 'desc') {
                drinkArr.sort((a, b) => parseFloat(b.getAttribute("data-price")) - parseFloat(a.getAttribute("data-price")));
                drinkArr.forEach(item => grid.appendChild(item));
            }

            const emptySearchEl = document.getElementById("emptySearchState");
            if (emptySearchEl) {
                emptySearchEl.style.display = (items.length > 0 && visibleCount === 0) ? "block" : "none";
            }

            const txt = document.getElementById("drinksCountText");
            if (txt) {
                txt.innerText = "Đang hiển thị: " + visibleCount + " món";
            }
        }

        function resetDrinkFilters() {
            const searchInput = document.getElementById("searchInput");
            const sortSelect = document.getElementById("sortSelect");
            if (searchInput) searchInput.value = "";
            if (sortSelect) sortSelect.value = "";
            const allPill = document.querySelector('.category-pill[data-category="all"]');
            if (allPill) {
                selectCategory('all', allPill);
            } else {
                activeCategory = 'all';
                filterDrinks();
            }
        }

        document.addEventListener("DOMContentLoaded", function () {
            try {
                localStorage.removeItem("coffee_cart");
                localStorage.removeItem("coffee_cart_table_id");
                localStorage.removeItem("coffee_table_id");
                localStorage.removeItem("coffee_cust_name");
                localStorage.removeItem("coffee_cust_phone");
            } catch (e) {}

            const savedTableId = sessionStorage.getItem("coffee_cart_table_id") || "";
            if (savedTableId && CURRENT_QR_TABLE_ID && savedTableId !== CURRENT_QR_TABLE_ID) {
                cart = [];
                sessionStorage.removeItem("coffee_cart");
            } else {
                try {
                    const raw = sessionStorage.getItem("coffee_cart");
                    cart = raw ? JSON.parse(raw) : [];
                    if (!Array.isArray(cart)) cart = [];
                } catch (e) {
                    cart = [];
                }
            }

            if (CURRENT_QR_TABLE_ID) {
                sessionStorage.setItem("coffee_cart_table_id", CURRENT_QR_TABLE_ID);
            }
            updateHeaderCartBadge();
        });
    </script>

    <jsp:include page="common/customer-chat-widget.jsp" />
</body>
</html>
