<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
    </div> <!-- Đóng thẻ div #content -->
</div> <!-- Đóng thẻ div #wrapper -->

<!-- Bootstrap 5 JS Bundle (bao gồm Popper) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<!-- Script Tự động kiểm tra & Thông báo đơn hàng mới (Real-time Order Auto Notifier) -->
<script src="${pageContext.request.contextPath}/common/js/order-auto-notifier.js?v=20261208"></script>

<!-- Script Tự động kiểm tra & Thông báo cập nhật chấm công (Real-time Attendance Auto Notifier) -->
<script src="${pageContext.request.contextPath}/common/js/attendance-auto-notifier.js?v=20261208"></script>

<!-- Script Điều khiển Sidebar Accordion & Mobile Drawer (a11y) -->
<script>
    document.addEventListener("DOMContentLoaded", function () {
        const sidebar = document.getElementById('sidebar');
        const backdrop = document.getElementById('sidebarBackdrop');
        const collapseBtn = document.getElementById('sidebarCollapse');

        function setDrawerOpen(isOpen) {
            if (!sidebar) return;
            sidebar.classList.toggle('active', isOpen);
            if (backdrop) {
                backdrop.classList.toggle('show', isOpen);
                backdrop.setAttribute('aria-hidden', isOpen ? 'false' : 'true');
            }
            if (collapseBtn) {
                collapseBtn.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
            }
        }

        if (collapseBtn && sidebar) {
            collapseBtn.addEventListener('click', function () {
                const isOpen = !sidebar.classList.contains('active');
                setDrawerOpen(isOpen);
            });
        }

        if (backdrop) {
            backdrop.addEventListener('click', function () {
                setDrawerOpen(false);
            });
        }

        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape' && sidebar && sidebar.classList.contains('active')) {
                setDrawerOpen(false);
                if (collapseBtn) {
                    collapseBtn.focus();
                }
            }
        });

        // Accordion Sidebar Menu Groups
        const groupToggles = document.querySelectorAll('#sidebar .nav-group-toggle');
        groupToggles.forEach(function (toggleBtn) {
            toggleBtn.addEventListener('click', function () {
                const targetId = toggleBtn.getAttribute('aria-controls');
                const submenu = targetId ? document.getElementById(targetId) : null;
                if (!submenu) return;

                const isExpanded = toggleBtn.getAttribute('aria-expanded') === 'true';
                const nextState = !isExpanded;
                toggleBtn.setAttribute('aria-expanded', nextState ? 'true' : 'false');
                if (nextState) {
                    submenu.removeAttribute('hidden');
                } else {
                    submenu.setAttribute('hidden', '');
                }
            });
        });
    });
</script>
<script src="${pageContext.request.contextPath}/common/js/chat-auto-notifier.js?v=20261208"></script>
</body>
</html>
