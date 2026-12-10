/**
 * Chat Auto Notifier Script (Real-time Customer Message Notification)
 * Tự động kiểm tra tin nhắn mới từ khách hàng cho cả Staff và Admin, cập nhật badge chưa đọc và hiển thị Toast.
 */
(function () {
    let lastChatMessageId = 0;
    let isInitialPoll = true;
    let isPollingInFlight = false;
    const pollInterval = 3000;
    const pathname = window.location.pathname;
    const staffIdx = pathname.indexOf('/staff/');
    const adminIdx = pathname.indexOf('/admin/');
    const isAdminArea = adminIdx !== -1;
    const contextPath = staffIdx !== -1 ? pathname.substring(0, staffIdx) : (adminIdx !== -1 ? pathname.substring(0, adminIdx) : '');

    function getToastContainer() {
        let container = document.getElementById('chatToastContainer');
        if (!container) {
            container = document.createElement('div');
            container.id = 'chatToastContainer';
            container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
            container.style.zIndex = '9998';
            document.body.appendChild(container);
        }
        return container;
    }

    function playChatChime() {
        try {
            const AudioCtx = window.AudioContext || window.webkitAudioContext;
            if (!AudioCtx) return;
            const ctx = new AudioCtx();
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.type = 'triangle';
            osc.frequency.setValueAtTime(659.25, ctx.currentTime);
            gain.gain.setValueAtTime(0.25, ctx.currentTime);
            gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.3);
            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.start();
            osc.stop(ctx.currentTime + 0.3);
        } catch (e) {}
    }

    function updateUnreadBadges(totalUnread) {
        const count = parseInt(totalUnread, 10) || 0;
        document.querySelectorAll('.chat-unread-badge, #staffChatUnreadBadge').forEach(badge => {
            badge.textContent = count > 99 ? '99+' : String(count);
            badge.style.display = count > 0 ? 'inline-block' : 'none';
        });
    }

    function showChatToast(msg) {
        // Không làm phiền nếu nhân viên đang mở đúng trang chat
        if (window.location.pathname.includes('/staff/chat') || window.location.pathname.includes('/admin/chat')) {
            return;
        }

        const container = getToastContainer();
        const toastId = 'toast-chat-' + msg.id + '-' + Date.now();
        const targetHref = contextPath + (isAdminArea ? '/admin/chat' : '/staff/chat') + '?sessionId=' + encodeURIComponent(msg.sessionId);

        const toastEl = document.createElement('div');
        toastEl.id = toastId;
        toastEl.className = 'toast border-0 shadow-lg mb-2 bg-white';
        toastEl.setAttribute('role', 'alert');
        toastEl.setAttribute('aria-live', 'assertive');
        toastEl.setAttribute('aria-atomic', 'true');
        toastEl.style.borderRadius = '14px';
        toastEl.style.borderLeft = '4px solid #00704a';

        const bodyWrap = document.createElement('div');
        bodyWrap.className = 'p-3';

        const headerRow = document.createElement('div');
        headerRow.className = 'd-flex align-items-center justify-content-between mb-1';

        const title = document.createElement('div');
        title.className = 'fw-bold text-success d-flex align-items-center gap-1';
        title.style.fontSize = '0.9rem';
        const icon = document.createElement('i');
        icon.className = 'bi bi-chat-dots-fill';
        title.appendChild(icon);
        title.appendChild(document.createTextNode('Tin nhắn từ ' + (msg.customer || 'Khách hàng')));

        const closeBtn = document.createElement('button');
        closeBtn.type = 'button';
        closeBtn.className = 'btn-close btn-sm';
        closeBtn.setAttribute('data-bs-dismiss', 'toast');
        closeBtn.setAttribute('aria-label', 'Đóng');

        headerRow.appendChild(title);
        headerRow.appendChild(closeBtn);

        const contentEl = document.createElement('div');
        contentEl.className = 'small text-dark mb-2';
        const prefix = msg.dishName ? ('[' + msg.dishName + '] ') : '';
        const text = prefix + (msg.content || '');
        contentEl.textContent = text.length > 90 ? text.substring(0, 87) + '...' : text;

        const footerRow = document.createElement('div');
        footerRow.className = 'd-flex justify-content-between align-items-center';

        const timeEl = document.createElement('small');
        timeEl.className = 'text-muted';
        timeEl.textContent = (msg.tableName ? msg.tableName + ' • ' : '') + (msg.time || '');

        const replyLink = document.createElement('a');
        replyLink.href = targetHref;
        replyLink.className = 'btn btn-sm btn-success rounded-pill px-3 fw-semibold';
        replyLink.style.backgroundColor = '#00704a';
        replyLink.style.borderColor = '#00704a';
        replyLink.textContent = 'Trả lời ngay';

        footerRow.appendChild(timeEl);
        footerRow.appendChild(replyLink);

        bodyWrap.appendChild(headerRow);
        bodyWrap.appendChild(contentEl);
        bodyWrap.appendChild(footerRow);
        toastEl.appendChild(bodyWrap);
        container.appendChild(toastEl);

        if (window.bootstrap && bootstrap.Toast) {
            const bsToast = new bootstrap.Toast(toastEl, { delay: 7000 });
            bsToast.show();
        } else {
            toastEl.style.display = 'block';
            setTimeout(() => toastEl.remove(), 7000);
        }
    }

    function pollNewChats() {
        if (isPollingInFlight || document.hidden) return;
        isPollingInFlight = true;

        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 8000);
        const url = contextPath + '/notify/chat/poll?lastMessageId=' + lastChatMessageId;

        fetch(url, { cache: 'no-store', signal: controller.signal })
            .then(res => {
                if (!res.ok) return null;
                return res.json();
            })
            .then(data => {
                if (!data) return;
                if (isInitialPoll) {
                    lastChatMessageId = data.maxMessageId || 0;
                    isInitialPoll = false;
                    updateUnreadBadges(data.totalUnread);
                    return;
                }

                if (data.maxMessageId > lastChatMessageId) {
                    lastChatMessageId = data.maxMessageId;
                    if (data.hasNew && Array.isArray(data.newMessages) && data.newMessages.length > 0) {
                        playChatChime();
                        data.newMessages.forEach(showChatToast);
                    }
                }
                updateUnreadBadges(data.totalUnread);
            })
            .catch(() => {})
            .finally(() => {
                clearTimeout(timeoutId);
                isPollingInFlight = false;
            });
    }

    function startPolling() {
        pollNewChats();
        setInterval(pollNewChats, pollInterval);
        document.addEventListener('visibilitychange', function () {
            if (!document.hidden && !isPollingInFlight) {
                pollNewChats();
            }
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', startPolling);
    } else {
        startPolling();
    }
})();
