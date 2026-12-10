/**
 * Order Auto Notifier & Live Refresh Script (3.0s Polling)
 * Tự động kiểm tra đơn hàng mới, đơn gộp món tại bàn & biến động trạng thái/hóa đơn,
 * phát âm thanh thông báo và làm mới dữ liệu tức thì cho cả Admin và Nhân viên (không cần F5).
 */
(function() {
    const TOAST_STORAGE_KEY = 'coffee_staff_recent_toasts';
    let lastOrderId = 0;
    let lastDetailId = 0;
    let lastActiveCount = -1;
    let lastPendingCount = -1;
    let lastStatusHash = "";
    let isInitialFetch = true;
    let isPollingInFlight = false;
    let pendingRefreshAfterModal = false;
    let isReloadScheduled = false;
    let pollInterval = 3000;
    let contextPath = window.location.pathname.substring(0, window.location.pathname.indexOf('/', 1)) || '';

    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function initToastContainer() {
        if (!document.getElementById('orderToastContainer')) {
            const container = document.createElement('div');
            container.id = 'orderToastContainer';
            container.className = 'toast-container position-fixed top-0 end-0 p-3';
            container.style.zIndex = '9999';
            document.body.appendChild(container);
        }
    }

    function playChimeSound() {
        try {
            const AudioContext = window.AudioContext || window.webkitAudioContext;
            if (!AudioContext) return;
            const audioCtx = new AudioContext();

            const osc1 = audioCtx.createOscillator();
            const gain1 = audioCtx.createGain();
            osc1.type = 'sine';
            osc1.frequency.setValueAtTime(587.33, audioCtx.currentTime);
            gain1.gain.setValueAtTime(0.35, audioCtx.currentTime);
            gain1.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.25);
            osc1.connect(gain1);
            gain1.connect(audioCtx.destination);
            osc1.start();
            osc1.stop(audioCtx.currentTime + 0.25);

            setTimeout(() => {
                const osc2 = audioCtx.createOscillator();
                const gain2 = audioCtx.createGain();
                osc2.type = 'sine';
                osc2.frequency.setValueAtTime(880, audioCtx.currentTime);
                gain2.gain.setValueAtTime(0.45, audioCtx.currentTime);
                gain2.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.4);
                osc2.connect(gain2);
                gain2.connect(audioCtx.destination);
                osc2.start();
                osc2.stop(audioCtx.currentTime + 0.4);
            }, 120);
        } catch (e) {
            console.log('Audio autoplay prevented:', e);
        }
    }

    function renderOrderToast(order, kind) {
        initToastContainer();
        const container = document.getElementById('orderToastContainer');

        const isMerged = kind === 'merged';
        const toastId = 'toast-' + kind + '-' + order.id + '-' + Date.now() + '-' + Math.floor(Math.random() * 1000);
        const formattedTotal = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(order.total || 0);
        const locationLabel = order.table ? (escapeHtml(order.type) + ' • ' + escapeHtml(order.table)) : escapeHtml(order.type || '');
        const paidBadge = order.paidOnline
            ? ' <span class="badge bg-success text-white ms-1">✓ Đã TT Online</span>'
            : '';

        const headerLabel = isMerged
            ? ('🔄 ĐƠN #' + escapeHtml(order.id) + ' VỪA GỘP THÊM MÓN')
            : ('🔔 CÓ ĐƠN HÀNG MỚI #' + escapeHtml(order.id));
        const toastColorClass = isMerged ? 'text-bg-info' : 'text-bg-warning';
        const iconClass = isMerged ? 'bi-layers-fill' : 'bi-bell-fill';
        const subPrefix = isMerged ? 'Tổng mới: ' : '';

        const toastHTML = `
            <div id="${toastId}" class="toast align-items-center ${toastColorClass} border-0 shadow-lg mb-2" role="alert" aria-live="assertive" aria-atomic="true" style="border-radius: 12px; font-family: system-ui, sans-serif;">
                <div class="d-flex p-3">
                    <div class="fs-2 me-3 d-flex align-items-center">
                        <i class="bi ${iconClass} text-dark"></i>
                    </div>
                    <div class="toast-body p-0 flex-grow-1 text-dark">
                        <div class="fw-bold fs-6 mb-1">${headerLabel}${paidBadge}</div>
                        <div class="small fw-semibold mb-1">Khách hàng: <strong>${escapeHtml(order.customer)}</strong> (${locationLabel})</div>
                        <div class="badge bg-dark text-warning fs-7">${subPrefix}${formattedTotal} • ${escapeHtml(order.time)}</div>
                    </div>
                    <button type="button" class="btn-close me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
                </div>
            </div>
        `;

        container.insertAdjacentHTML('beforeend', toastHTML);
        const toastEl = document.getElementById(toastId);
        if (window.bootstrap && bootstrap.Toast) {
            const bsToast = new bootstrap.Toast(toastEl, { delay: 6500 });
            bsToast.show();
        } else {
            toastEl.style.display = 'block';
            setTimeout(() => { toastEl.remove(); }, 6500);
        }
    }

    function persistToastForReload(order, kind) {
        try {
            const raw = sessionStorage.getItem(TOAST_STORAGE_KEY);
            const list = raw ? JSON.parse(raw) : [];
            list.push({ order: order, kind: kind, savedAt: Date.now() });
            sessionStorage.setItem(TOAST_STORAGE_KEY, JSON.stringify(list.slice(-5)));
        } catch (e) {}
    }

    function restoreRecentToastsAfterReload() {
        try {
            const raw = sessionStorage.getItem(TOAST_STORAGE_KEY);
            if (!raw) return;
            sessionStorage.removeItem(TOAST_STORAGE_KEY);
            const list = JSON.parse(raw);
            if (!Array.isArray(list)) return;
            const now = Date.now();
            list.forEach(item => {
                if (item && item.order && (now - (item.savedAt || 0)) <= 15000) {
                    renderOrderToast(item.order, item.kind || 'new');
                }
            });
        } catch (e) {}
    }

    function updateBadges(pendingCount, activeCount) {
        const count = activeCount !== undefined ? activeCount : pendingCount;
        if (count === undefined) return;
        const badges = document.querySelectorAll('.order-pending-badge, #pendingOrderBadge');
        badges.forEach(b => {
            b.textContent = count;
            b.style.display = count > 0 ? 'inline-block' : 'none';
        });
    }

    function isAutoRefreshPage() {
        const path = window.location.pathname;
        return path.includes('/staff/orders')
            || path.includes('/admin/invoices')
            || path.includes('/admin/dashboard');
    }

    function triggerAutoRefresh() {
        if (!isAutoRefreshPage() || isReloadScheduled) return;

        const activeModal = document.querySelector('.modal.show');
        if (activeModal) {
            pendingRefreshAfterModal = true;
            return;
        }

        isReloadScheduled = true;
        setTimeout(() => {
            window.location.reload();
        }, 700);
    }

    document.addEventListener('hidden.bs.modal', function() {
        if (pendingRefreshAfterModal && !document.querySelector('.modal.show')) {
            pendingRefreshAfterModal = false;
            triggerAutoRefresh();
        }
    });

    function pollNewOrders() {
        if (isPollingInFlight || document.hidden) return;
        isPollingInFlight = true;

        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 8000);
        const url = contextPath + '/notify/orders/poll?lastOrderId=' + lastOrderId + '&lastDetailId=' + lastDetailId;

        fetch(url, { cache: 'no-store', signal: controller.signal })
            .then(res => {
                if (!res.ok) return null;
                return res.json();
            })
            .then(data => {
                if (!data) return;

                if (isInitialFetch) {
                    lastOrderId = data.maxOrderId || 0;
                    lastDetailId = data.maxDetailId || 0;
                    lastActiveCount = data.activeCount !== undefined ? data.activeCount : -1;
                    lastPendingCount = data.pendingCount !== undefined ? data.pendingCount : -1;
                    lastStatusHash = data.statusHash !== undefined ? String(data.statusHash) : "";
                    isInitialFetch = false;
                    updateBadges(data.pendingCount, data.activeCount);
                    return;
                }

                let shouldRefresh = false;
                let playedSound = false;

                // 1. Kiểm tra nếu có đơn hàng mới được tạo (Mã đơn tăng)
                if (data.maxOrderId > lastOrderId) {
                    lastOrderId = data.maxOrderId;
                    shouldRefresh = true;

                    if (data.hasNew && data.newOrders && data.newOrders.length > 0) {
                        playChimeSound();
                        playedSound = true;
                        data.newOrders.forEach(order => {
                            renderOrderToast(order, 'new');
                            persistToastForReload(order, 'new');
                        });
                    }
                }

                // 2. Kiểm tra nếu có món mới được gộp vào đơn cũ (MaChiTiet tăng nhưng MaHoaDon không tăng)
                if (data.maxDetailId > lastDetailId) {
                    lastDetailId = data.maxDetailId;
                    shouldRefresh = true;

                    if (data.hasMerged && data.mergedOrders && data.mergedOrders.length > 0) {
                        if (!playedSound) {
                            playChimeSound();
                            playedSound = true;
                        }
                        data.mergedOrders.forEach(order => {
                            renderOrderToast(order, 'merged');
                            persistToastForReload(order, 'merged');
                        });
                    }
                }

                // 3. Kiểm tra biến động số lượng đơn đang xử lý hoặc chờ thanh toán
                if (data.activeCount !== undefined && lastActiveCount !== -1 && data.activeCount !== lastActiveCount) {
                    lastActiveCount = data.activeCount;
                    shouldRefresh = true;
                }

                if (data.pendingCount !== undefined && lastPendingCount !== -1 && data.pendingCount !== lastPendingCount) {
                    lastPendingCount = data.pendingCount;
                    shouldRefresh = true;
                }

                // 4. Kiểm tra statusHash toàn diện (bắt cả chuyển tiền giữa 2 bill, hủy món, cập nhật trạng thái)
                if (data.statusHash !== undefined && lastStatusHash !== "" && String(data.statusHash) !== lastStatusHash) {
                    lastStatusHash = String(data.statusHash);
                    shouldRefresh = true;
                }

                updateBadges(data.pendingCount, data.activeCount);

                if (shouldRefresh) {
                    triggerAutoRefresh();
                }
            })
            .catch(() => {
                // Ignore transient polling error
            })
            .finally(() => {
                clearTimeout(timeoutId);
                isPollingInFlight = false;
            });
    }

    function startPolling() {
        restoreRecentToastsAfterReload();
        pollNewOrders();
        setInterval(pollNewOrders, pollInterval);
        document.addEventListener('visibilitychange', function() {
            if (!document.hidden && !isPollingInFlight) {
                pollNewOrders();
            }
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', startPolling);
    } else {
        startPolling();
    }
})();
