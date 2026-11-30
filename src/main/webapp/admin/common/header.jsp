<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="currentPath" value="${not empty requestScope['jakarta.servlet.forward.servlet_path'] ? requestScope['jakarta.servlet.forward.servlet_path'] : (not empty requestScope['javax.servlet.forward.servlet_path'] ? requestScope['javax.servlet.forward.servlet_path'] : pageContext.request.servletPath)}" />
<c:set var="currentView" value="${param.view}" />
<c:set var="currentAction" value="${param.action}" />

<c:set var="isDashboard" value="${currentPath == '/admin/dashboard'}" />
<c:set var="isChat" value="${currentPath == '/admin/chat'}" />
<c:set var="isDrinksList" value="${currentPath == '/admin/drinks' && currentView != 'categories' && currentView != 'bestsellers' && currentAction != 'new'}" />
<c:set var="isCategories" value="${currentPath == '/admin/drinks' && currentView == 'categories'}" />
<c:set var="isRecipes" value="${currentPath == '/admin/recipes'}" />
<c:set var="isDrinkBestSellers" value="${currentPath == '/admin/drinks' && currentView == 'bestsellers'}" />
<c:set var="isDrinkNew" value="${currentPath == '/admin/drinks' && currentAction == 'new'}" />
<c:set var="isDrinksGroup" value="${currentPath == '/admin/drinks' || currentPath == '/admin/recipes'}" />

<c:set var="isTablesList" value="${currentPath == '/admin/tables' && currentView != 'qr'}" />
<c:set var="isTablesQr" value="${currentPath == '/admin/tables' && currentView == 'qr'}" />
<c:set var="isTablesGroup" value="${currentPath == '/admin/tables'}" />

<c:set var="isEmployeesList" value="${currentPath == '/admin/employees' && currentView != 'roles' && currentView != 'top'}" />
<c:set var="isAttendance" value="${currentPath == '/admin/attendance'}" />
<c:set var="isRoles" value="${currentPath == '/admin/employees' && currentView == 'roles'}" />
<c:set var="isTopEmployees" value="${currentPath == '/admin/employees' && currentView == 'top'}" />
<c:set var="isStaffGroup" value="${currentPath == '/admin/employees' || currentPath == '/admin/attendance'}" />

<c:set var="isCustomersList" value="${currentPath == '/admin/customers' && currentView != 'top'}" />
<c:set var="isCustomersTop" value="${currentPath == '/admin/customers' && currentView == 'top'}" />
<c:set var="isCustomersGroup" value="${currentPath == '/admin/customers'}" />

<c:set var="isInvoices" value="${currentPath == '/admin/invoices'}" />
<c:set var="isRevenue" value="${currentPath == '/admin/revenue'}" />
<c:set var="isEmployeeRevenue" value="${currentPath == '/admin/employee-revenue'}" />
<c:set var="isChat" value="${currentPath == '/admin/chat'}" />
<c:set var="isFinanceGroup" value="${isInvoices || isRevenue || isEmployeeRevenue}" />

<c:set var="openDrinks" value="${isDrinksGroup}" />
<c:set var="openTables" value="${isTablesGroup}" />
<c:set var="openStaff" value="${isStaffGroup}" />
<c:set var="openCustomers" value="${isCustomersGroup}" />
<c:set var="openFinance" value="${isFinanceGroup}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Cow Coffee - Trang Quản Trị</title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png">
    <!-- Bootstrap 5 CSS CDN -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons CDN -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <!-- Custom CSS Dành riêng cho Admin -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/admin/css/style.css?v=20261129">
</head>
<body>

<!-- Thanh Topbar cho Mobile / Tablet (< 992px) -->
<header class="mobile-admin-topbar no-print">
    <div class="d-flex align-items-center gap-2">
        <img src="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png"
             alt="Logo The Cow Coffee"
             width="36"
             height="36"
             class="brand-logo-img"
             style="width: 36px; height: 36px;">
        <div style="line-height: 1.15;">
            <span class="fw-bold text-white d-block" style="font-size: 0.98rem;">The Cow Coffee</span>
            <small style="color: var(--accent-bronze); font-size: 0.72rem;">Coffee and Chill</small>
        </div>
    </div>
    <button type="button"
            id="sidebarCollapse"
            class="mobile-menu-btn"
            aria-label="Mở menu điều hướng"
            aria-expanded="false"
            aria-controls="sidebar">
        <i class="bi bi-list"></i>
    </button>
</header>

<div id="sidebarBackdrop" class="sidebar-backdrop no-print" aria-hidden="true"></div>

<div id="wrapper">
    <!-- Thanh điều hướng Sidebar Accordion -->
    <nav id="sidebar" class="no-print" aria-label="Điều hướng quản trị">
        <!-- Brand Header -->
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="sidebar-brand">
            <img src="${pageContext.request.contextPath}/images/the-cow-coffee-logo.png"
                 alt="Logo The Cow Coffee"
                 width="44"
                 height="44"
                 class="brand-logo-img"
                 style="width: 44px; height: 44px; object-fit: cover; border-radius: 50%; flex-shrink: 0;">
            <div class="brand-text-group">
                <h1 class="brand-title">The Cow Coffee</h1>
                <span class="brand-subtitle">Coffee and Chill</span>
            </div>
        </a>

        <!-- Khối Thông Tin Tài Khoản Đang Đăng Nhập -->
        <div class="sidebar-user-wrap">
            <div class="user-sidebar-box">
                <c:set var="sidebarAvatar" value="https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100" />
                <c:if test="${not empty sessionScope.adminAvatar}">
                    <c:choose>
                        <c:when test="${sessionScope.adminAvatar.startsWith('http') || sessionScope.adminAvatar.startsWith('data:') || sessionScope.adminAvatar.startsWith('/')}">
                            <c:set var="sidebarAvatar" value="${sessionScope.adminAvatar}" />
                        </c:when>
                        <c:otherwise>
                            <c:set var="sidebarAvatar" value="${pageContext.request.contextPath}/admin/images/${sessionScope.adminAvatar}" />
                        </c:otherwise>
                    </c:choose>
                </c:if>
                <img src="${sidebarAvatar}"
                     alt="Avatar Admin"
                     width="42"
                     height="42"
                     class="user-sidebar-avatar"
                     style="width: 42px; height: 42px; object-fit: cover; border-radius: 50%; flex-shrink: 0;"
                     onerror="this.onerror=null; this.src='https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100';">
                <div class="user-sidebar-meta">
                    <span class="user-sidebar-greeting">Xin chào,</span>
                    <span class="user-sidebar-name" title="${sessionScope.adminName}">
                        <c:choose>
                            <c:when test="${not empty sessionScope.adminName}">${sessionScope.adminName}</c:when>
                            <c:otherwise>Quản trị viên</c:otherwise>
                        </c:choose>
                    </span>
                </div>
            </div>
        </div>

        <!-- Menu Điều Hướng Accordion -->
        <ul class="sidebar-nav-list">
            <!-- 1. Thống kê tổng -->
            <li>
                <a href="${pageContext.request.contextPath}/admin/dashboard"
                   class="nav-direct-link ${isDashboard ? 'is-active' : ''}">
                    <i class="bi bi-speedometer2"></i>
                    <span class="nav-group-label">Thống kê tổng</span>
                </a>
            </li>

            <!-- 1b. Chat Khách hàng -->
            <li>
                <a href="${pageContext.request.contextPath}/admin/chat"
                   class="nav-direct-link ${isChat ? 'is-active' : ''}">
                    <i class="bi bi-chat-dots"></i>
                    <span class="nav-group-label">Chat Khách Hàng</span>
                    <span class="badge rounded-pill bg-danger chat-unread-badge" style="display: none; font-size: 0.72rem;">0</span>
                </a>
            </li>

            <!-- 2. Quản lý thức uống -->
            <li>
                <button type="button"
                        class="nav-group-toggle ${isDrinksGroup ? 'has-active-child' : ''}"
                        aria-expanded="${openDrinks ? 'true' : 'false'}"
                        aria-controls="menuDrinks">
                    <i class="bi bi-cup-hot"></i>
                    <span class="nav-group-label">Quản lý thức uống</span>
                    <i class="bi bi-chevron-down nav-chevron"></i>
                </button>
                <ul id="menuDrinks" class="nav-submenu" ${openDrinks ? '' : 'hidden'}>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/drinks"
                           class="nav-sublink ${isDrinksList ? 'is-active' : ''}">Danh sách thức uống</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/drinks?view=categories"
                           class="nav-sublink ${isCategories ? 'is-active' : ''}">Danh mục, Combo &amp; Mùa</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/recipes"
                           class="nav-sublink ${isRecipes ? 'is-active' : ''}">Công thức nước &amp; NL</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/drinks?action=new"
                           class="nav-sublink ${isDrinkNew ? 'is-active' : ''}">Thêm món mới</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/drinks?view=bestsellers"
                           class="nav-sublink ${isDrinkBestSellers ? 'is-active' : ''}">Nước bán chạy nhất</a>
                    </li>
                </ul>
            </li>

            <!-- 3. Quản lý số bàn & QR -->
            <li>
                <button type="button"
                        class="nav-group-toggle ${isTablesGroup ? 'has-active-child' : ''}"
                        aria-expanded="${openTables ? 'true' : 'false'}"
                        aria-controls="menuTables">
                    <i class="bi bi-qr-code-scan"></i>
                    <span class="nav-group-label">Quản lý số bàn &amp; QR</span>
                    <i class="bi bi-chevron-down nav-chevron"></i>
                </button>
                <ul id="menuTables" class="nav-submenu" ${openTables ? '' : 'hidden'}>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/tables"
                           class="nav-sublink ${isTablesList ? 'is-active' : ''}">Sơ đồ bàn</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/tables?view=qr"
                           class="nav-sublink ${isTablesQr ? 'is-active' : ''}">Tạo &amp; In mã QR</a>
                    </li>
                </ul>
            </li>

            <!-- 4. Quản lý nhân sự -->
            <li>
                <button type="button"
                        class="nav-group-toggle ${isStaffGroup ? 'has-active-child' : ''}"
                        aria-expanded="${openStaff ? 'true' : 'false'}"
                        aria-controls="menuStaff">
                    <i class="bi bi-people"></i>
                    <span class="nav-group-label">Quản lý nhân sự</span>
                    <i class="bi bi-chevron-down nav-chevron"></i>
                </button>
                <ul id="menuStaff" class="nav-submenu" ${openStaff ? '' : 'hidden'}>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/employees"
                           class="nav-sublink ${isEmployeesList ? 'is-active' : ''}">Danh sách nhân viên</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/attendance"
                           class="nav-sublink ${isAttendance ? 'is-active' : ''}">Chấm công &amp; Ca làm</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/employees?view=roles"
                           class="nav-sublink ${isRoles ? 'is-active' : ''}">Phân quyền vai trò</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/employees?view=top"
                           class="nav-sublink ${isTopEmployees ? 'is-active' : ''}">Nhân viên xuất sắc nhất</a>
                    </li>
                </ul>
            </li>

            <!-- 5. Quản lý khách hàng -->
            <li>
                <button type="button"
                        class="nav-group-toggle ${isCustomersGroup ? 'has-active-child' : ''}"
                        aria-expanded="${openCustomers ? 'true' : 'false'}"
                        aria-controls="menuCustomers">
                    <i class="bi bi-person-badge"></i>
                    <span class="nav-group-label">Quản lý khách hàng</span>
                    <i class="bi bi-chevron-down nav-chevron"></i>
                </button>
                <ul id="menuCustomers" class="nav-submenu" ${openCustomers ? '' : 'hidden'}>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/customers"
                           class="nav-sublink ${isCustomersList ? 'is-active' : ''}">Danh sách khách hàng</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/customers?view=top"
                           class="nav-sublink ${isCustomersTop ? 'is-active' : ''}">Khách hàng thân thiết</a>
                    </li>
                </ul>
            </li>

            <!-- 6. Tài chính & Hóa đơn -->
            <li>
                <button type="button"
                        class="nav-group-toggle ${isFinanceGroup ? 'has-active-child' : ''}"
                        aria-expanded="${openFinance ? 'true' : 'false'}"
                        aria-controls="menuFinance">
                    <i class="bi bi-receipt"></i>
                    <span class="nav-group-label">Tài chính &amp; Hóa đơn</span>
                    <i class="bi bi-chevron-down nav-chevron"></i>
                </button>
                <ul id="menuFinance" class="nav-submenu" ${openFinance ? '' : 'hidden'}>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/invoices"
                           class="nav-sublink ${isInvoices ? 'is-active' : ''}">Quản lý hóa đơn</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/revenue"
                           class="nav-sublink ${isRevenue ? 'is-active' : ''}">Thống kê doanh thu</a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/admin/employee-revenue"
                           class="nav-sublink ${isEmployeeRevenue ? 'is-active' : ''}">Doanh thu theo nhân viên</a>
                    </li>
                </ul>
            </li>
        </ul>

        <!-- Đăng xuất tách riêng ở cuối Sidebar -->
        <div class="sidebar-logout-wrap">
            <a href="${pageContext.request.contextPath}/admin/logout?scope=admin" class="nav-logout-link">
                <i class="bi bi-box-arrow-right"></i>
                <span>Đăng xuất</span>
            </a>
        </div>
    </nav>

    <!-- Khối nội dung chính bên phải -->
    <div id="content" role="main">
