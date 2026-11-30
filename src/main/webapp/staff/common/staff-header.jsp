<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Cow Coffee — Nhân Viên</title>
    <!-- Bootstrap 5 CSS CDN -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons CDN -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <!-- Google Fonts: Plus Jakarta Sans & Outfit -->
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@400;500;600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">

    <style>
        :root {
            /* The Cow Coffee Canonical Design Tokens */
            --sidebar-bg: #1e3932;
            --primary-color: #00704a;
            --primary-hover: #155c43;
            --accent-bronze: #b5835a;
            --bg-canvas: #f8f6f2;
            --card-bg: #ffffff;
            --text-dark: #2d1a12;
            --text-muted: #6e625e;
            --border-hairline: rgba(45, 26, 18, 0.10);
            --mint-bg: #e6f4ee;
            --mint-text: #134e38;

            /* Legacy Aliases (tương thích các trang staff) */
            --primary-coffee: #00704a;
            --primary-coffee-hover: #155c43;
            --secondary-gold: #b5835a;
            --bg-dark: #1e3932;
            --bg-light-coffee: #f8f6f2;

            --card-shadow: 0 4px 18px rgba(45, 26, 18, 0.05);
            --card-shadow-hover: 0 10px 26px rgba(45, 26, 18, 0.09);
            --border-radius: 14px;
        }

        body {
            font-family: 'Plus Jakarta Sans', 'Outfit', -apple-system, BlinkMacSystemFont, sans-serif;
            background-color: var(--bg-canvas);
            color: var(--text-dark);
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            line-height: 1.5;
            -webkit-font-smoothing: antialiased;
        }

        .tabular-nums {
            font-variant-numeric: tabular-nums;
        }

        /* Top Navbar (#1e3932) */
        .staff-navbar {
            background-color: var(--sidebar-bg);
            padding: 12px 24px;
            border-bottom: 1px solid rgba(255, 255, 255, 0.08);
            box-shadow: 0 2px 14px rgba(15, 36, 30, 0.14);
        }

        .staff-navbar .navbar-brand {
            font-family: 'Outfit', 'Plus Jakarta Sans', sans-serif;
            color: #ffffff !important;
            display: inline-flex;
            align-items: center;
            gap: 12px;
            text-decoration: none;
            min-height: 44px;
        }

        .staff-brand-logo {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            object-fit: cover;
            border: 1.5px solid rgba(181, 131, 90, 0.65);
            background-color: var(--accent-bronze);
            flex-shrink: 0;
        }

        .staff-brand-title {
            font-weight: 700;
            font-size: 1.08rem;
            line-height: 1.15;
            color: #ffffff;
            letter-spacing: -0.01em;
        }

        .staff-brand-badge {
            display: inline-block;
            font-size: 0.68rem;
            font-weight: 600;
            color: rgba(248, 246, 242, 0.9);
            border: 1px solid rgba(248, 246, 242, 0.34);
            border-radius: 999px;
            padding: 1px 9px;
            margin-top: 2px;
            line-height: 1.3;
        }

        .staff-navbar .nav-link {
            color: rgba(248, 246, 242, 0.82) !important;
            font-weight: 600;
            font-size: 0.92rem;
            padding: 10px 18px !important;
            min-height: 44px;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            border-radius: 999px;
            transition: background-color 0.2s ease, color 0.2s ease, transform 0.15s ease;
        }

        .staff-navbar .nav-link:hover {
            color: #ffffff !important;
            background-color: rgba(255, 255, 255, 0.10);
        }

        .staff-navbar .nav-link.active {
            color: #ffffff !important;
            background-color: var(--primary-color) !important;
            box-shadow: 0 4px 12px rgba(0, 112, 74, 0.30);
        }

        .staff-navbar .nav-link:focus-visible,
        .staff-user-btn:focus-visible,
        .btn:focus-visible,
        .form-control:focus-visible,
        .form-select:focus-visible {
            outline: 2px solid var(--accent-bronze);
            outline-offset: 2px;
        }

        .staff-user-btn {
            min-height: 44px;
            background: rgba(255, 255, 255, 0.08);
            border: 1px solid rgba(248, 246, 242, 0.28);
            border-radius: 999px;
            padding: 4px 14px 4px 6px;
            display: inline-flex;
            align-items: center;
            gap: 10px;
            color: #ffffff;
            cursor: pointer;
            transition: background-color 0.2s ease, border-color 0.2s ease;
        }

        .staff-user-btn:hover {
            background: rgba(255, 255, 255, 0.14);
            border-color: rgba(248, 246, 242, 0.48);
        }

        .staff-user-btn img {
            width: 34px;
            height: 34px;
            border-radius: 50%;
            object-fit: cover;
            border: 1.5px solid rgba(248, 246, 242, 0.45);
        }

        /* Custom UI Components */
        .custom-card {
            background-color: var(--card-bg);
            border-radius: var(--border-radius);
            padding: 24px;
            box-shadow: var(--card-shadow);
            border: 1px solid var(--border-hairline);
            margin-bottom: 24px;
        }

        .btn-brand-primary {
            background-color: var(--primary-color);
            border-color: var(--primary-color);
            color: #ffffff;
            font-weight: 600;
            min-height: 44px;
            border-radius: 10px;
            transition: background-color 0.2s ease, border-color 0.2s ease, transform 0.15s ease;
        }

        .btn-brand-primary:hover {
            background-color: var(--primary-hover);
            border-color: var(--primary-hover);
            color: #ffffff;
            transform: translateY(-1px);
        }

        .btn-brand-primary:active {
            transform: translateY(0);
        }

        .btn-brand-primary:disabled {
            background-color: #6e8f83;
            border-color: #6e8f83;
            color: #ffffff;
            transform: none;
            cursor: not-allowed;
        }

        .btn-brand-outline {
            background-color: #ffffff;
            border: 1px solid var(--border-hairline);
            color: var(--text-dark);
            font-weight: 600;
            min-height: 44px;
            border-radius: 10px;
            transition: background-color 0.2s ease, border-color 0.2s ease;
        }

        .btn-brand-outline:hover {
            background-color: var(--bg-canvas);
            border-color: rgba(45, 26, 18, 0.28);
            color: var(--text-dark);
        }

        .alert-brand-success {
            background-color: var(--mint-bg);
            border: 1px solid rgba(0, 112, 74, 0.45);
            color: var(--mint-text);
            border-radius: 12px;
        }

        .alert-brand-danger {
            background-color: #fef2f2;
            border: 1px solid rgba(220, 38, 38, 0.35);
            color: #991b1b;
            border-radius: 12px;
        }

        .badge-status {
            font-weight: 600;
            padding: 6px 12px;
            border-radius: 999px;
            font-size: 0.82rem;
            display: inline-block;
            white-space: nowrap;
        }

        .status-chothanhtoan {
            background-color: rgba(181, 131, 90, 0.16);
            color: #7c4d24;
            border: 1px solid rgba(181, 131, 90, 0.35);
        }

        .status-dangchebien {
            background-color: rgba(13, 110, 253, 0.10);
            color: #0b5ed7;
            border: 1px solid rgba(13, 110, 253, 0.26);
        }

        .status-dagiao {
            background-color: rgba(12, 84, 96, 0.10);
            color: #0c5460;
            border: 1px solid rgba(12, 84, 96, 0.26);
        }

        .status-dathanhtoan {
            background-color: var(--mint-bg);
            color: var(--primary-color);
            border: 1px solid rgba(0, 112, 74, 0.28);
        }

        .status-dahuy {
            background-color: rgba(220, 53, 69, 0.10);
            color: #b02a37;
            border: 1px solid rgba(220, 53, 69, 0.28);
        }

        .staff-table thead th {
            font-size: 0.74rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.04em;
            color: var(--text-muted);
            background-color: #ffffff;
            border-bottom: 1px solid var(--border-hairline);
            padding: 14px 12px;
            white-space: nowrap;
        }

        .staff-table tbody td {
            padding: 14px 12px;
            border-bottom: 1px solid var(--border-hairline);
            color: var(--text-dark);
        }

        .staff-table tbody tr:last-child td {
            border-bottom: none;
        }

        /* Print Invoice Style Optimization */
        @media print {
            body {
                background-color: white;
                color: black;
            }
            .staff-navbar, .no-print, footer, .btn-action-container {
                display: none !important;
            }
            .print-invoice-card {
                box-shadow: none !important;
                border: none !important;
                padding: 0 !important;
                margin: 0 !important;
                width: 100% !important;
            }
        }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg staff-navbar navbar-dark" aria-label="Điều hướng nhân viên">
    <div class="container-fluid px-lg-3">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/staff/orders">
            <img src="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png"
                 alt="The Cow Coffee"
                 width="40"
                 height="40"
                 class="staff-brand-logo"
                 onerror="this.style.display='none';">
            <div>
                <div class="staff-brand-title">The Cow Coffee</div>
                <span class="staff-brand-badge">Nhân Viên</span>
            </div>
        </a>

        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#staffNav" aria-controls="staffNav" aria-expanded="false" aria-label="Mở menu điều hướng">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="staffNav">
            <ul class="navbar-nav mx-auto mb-2 mb-lg-0 gap-2 pt-2 pt-lg-0">
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'active' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/orders">
                        <i class="bi bi-card-checklist"></i>
                        <span>Đơn Hàng Đang Xử Lý</span>
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'all' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/orders?status=All">
                        <i class="bi bi-clock-history"></i>
                        <span>Lịch Sử Đơn Hàng</span>
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'attendance' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/attendance">
                        <i class="bi bi-calendar-check"></i>
                        <span>Điểm Danh / Chấm Công</span>
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'recipes' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/recipes">
                        <i class="bi bi-journal-text"></i>
                        <span>Công Thức Nước</span>
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'combos' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/combos">
                        <i class="bi bi-collection"></i>
                        <span>Quản Lý Combo</span>
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link ${currentTab == 'chat' ? 'active' : ''}" href="${pageContext.request.contextPath}/staff/chat">
                        <i class="bi bi-chat-dots"></i>
                        <span>Chat Khách Hàng</span>
                        <span id="staffChatUnreadBadge" class="badge rounded-pill bg-danger chat-unread-badge" style="display: none; font-size: 0.72rem;">0</span>
                    </a>
                </li>
            </ul>

            <div class="d-flex align-items-center justify-content-end pt-2 pt-lg-0">
                <div class="dropdown">
                    <button type="button"
                            class="staff-user-btn dropdown-toggle"
                            data-bs-toggle="dropdown"
                            aria-expanded="false"
                            aria-label="Tài khoản nhân viên">
                        <c:set var="headerAvatar" value="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100" />
                        <c:if test="${not empty sessionScope.staffAvatar}">
                            <c:set var="headerAvatar" value="${sessionScope.staffAvatar}" />
                        </c:if>
                        <c:if test="${!headerAvatar.startsWith('http') && !headerAvatar.startsWith('data:') && !headerAvatar.startsWith('/')}">
                            <c:set var="headerAvatar" value="${pageContext.request.contextPath}/admin/images/${headerAvatar}" />
                        </c:if>
                        <img src="${headerAvatar}"
                             alt="Avatar"
                             onerror="this.onerror=null; this.src='https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100';">

                        <div class="d-none d-md-block text-start">
                            <small class="d-block" style="font-size: 0.7rem; color: rgba(248, 246, 242, 0.72); line-height: 1.1;">Xin chào,</small>
                            <span class="fw-semibold text-white text-truncate d-block" style="font-size: 0.85rem; max-width: 150px;" title="${not empty sessionScope.staffName ? sessionScope.staffName : 'Nhân viên'}">
                                <c:choose>
                                    <c:when test="${not empty sessionScope.staffName}">${sessionScope.staffName}</c:when>
                                    <c:otherwise>Nhân viên</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </button>
                    <ul class="dropdown-menu dropdown-menu-end shadow border" style="border-radius: 14px; margin-top: 10px; min-width: 220px; border-color: var(--border-hairline) !important;">
                        <li class="px-3 py-2 border-bottom rounded-top-4" style="background-color: var(--bg-canvas);">
                            <small class="d-block" style="font-size: 0.72rem; color: var(--text-muted);">Tài khoản Nhân viên</small>
                            <span class="fw-bold d-block text-truncate" style="font-size: 0.88rem; color: var(--text-dark);">
                                <c:choose>
                                    <c:when test="${not empty sessionScope.staffName}">${sessionScope.staffName}</c:when>
                                    <c:otherwise>Nhân viên</c:otherwise>
                                </c:choose>
                            </span>
                        </li>
                        <li class="p-1">
                            <button type="button" class="dropdown-item py-2 rounded-3 text-danger fw-semibold d-flex align-items-center" data-bs-toggle="modal" data-bs-target="#logoutHandoverModal" style="min-height: 44px;">
                                <i class="bi bi-box-arrow-right me-2"></i> Đăng xuất (Giao ca)
                            </button>
                        </li>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</nav>

<!-- Modal Giao Ca & Đăng Xuất Thông Minh -->
<div class="modal fade" id="logoutHandoverModal" tabindex="-1" aria-labelledby="logoutHandoverModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 shadow border-0 overflow-hidden">
            <div class="modal-header text-white border-0 py-3" style="background-color: var(--sidebar-bg);">
                <h5 class="modal-title fw-bold d-flex align-items-center" id="logoutHandoverModalLabel" style="color: #f8f6f2;">
                    <i class="bi bi-shield-lock-fill me-2" style="color: var(--accent-bronze);"></i>Xác Nhận Đăng Xuất & Giao Ca
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
            </div>
            <div class="modal-body p-4 text-center">
                <div class="rounded-circle d-inline-flex align-items-center justify-content-center mb-3" style="width: 64px; height: 64px; background-color: rgba(181, 131, 90, 0.14); color: var(--accent-bronze);">
                    <i class="bi bi-question-circle fs-2"></i>
                </div>
                <h5 class="fw-bold mb-2" style="color: var(--text-dark);">Bạn muốn xử lý Ca Làm Việc như thế nào?</h5>
                <p class="small mb-4" style="color: var(--text-muted);">
                    Nếu bạn đã hoàn thành ca trực, hãy chọn <strong>"Kết thúc ca &amp; Đăng xuất"</strong> để hệ thống tự động tính tổng số giờ làm.
                    Nếu lỡ đóng trình duyệt hay bị văng khỏi trang, ca làm vẫn được <strong>bảo toàn an toàn</strong> trong CSDL.
                </p>

                <div class="d-grid gap-2">
                    <a href="${pageContext.request.contextPath}/admin/logout?scope=staff&checkout=true" class="btn btn-danger btn-lg py-2 rounded-3 fw-bold shadow-sm d-inline-flex align-items-center justify-content-center" style="min-height: 46px;">
                        <i class="bi bi-box-arrow-right me-2"></i> Kết thúc ca &amp; Đăng xuất (Check-out)
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/logout?scope=staff" class="btn btn-brand-outline py-2 rounded-3 fw-semibold d-inline-flex align-items-center justify-content-center">
                        <i class="bi bi-arrow-right-circle me-2"></i> Chỉ đăng xuất (Giữ nguyên ca làm việc)
                    </a>
                </div>
            </div>
            <div class="modal-footer border-0 py-2 justify-content-center" style="background-color: var(--bg-canvas);">
                <button type="button" class="btn btn-sm btn-link text-decoration-none" style="color: var(--text-muted); min-height: 44px;" data-bs-dismiss="modal">Hủy bỏ</button>
            </div>
        </div>
    </div>
</div>

<main class="container my-4 flex-grow-1">
