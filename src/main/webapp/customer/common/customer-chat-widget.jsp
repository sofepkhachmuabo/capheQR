<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<!-- Floating Chat Widget: Trao đổi trực tiếp với Nhân viên The Cow Coffee -->
<style>
    .cow-chat-fab {
        position: fixed;
        right: 22px;
        bottom: 22px;
        z-index: 1045;
        background: linear-gradient(135deg, #183529 0%, #1e4636 100%);
        color: #ffffff;
        border: 1.5px solid rgba(194, 155, 98, 0.7);
        border-radius: 999px;
        padding: 12px 20px;
        display: inline-flex;
        align-items: center;
        gap: 10px;
        font-weight: 700;
        font-size: 0.94rem;
        box-shadow: 0 10px 28px rgba(24, 53, 41, 0.34);
        cursor: pointer;
        transition: transform 0.2s ease, box-shadow 0.2s ease;
    }

    .cow-chat-fab:hover {
        transform: translateY(-2px);
        box-shadow: 0 14px 32px rgba(24, 53, 41, 0.42);
        color: #ffffff;
    }

    .cow-chat-fab .cow-chat-badge {
        position: absolute;
        top: -6px;
        right: -4px;
        min-width: 22px;
        height: 22px;
        padding: 0 6px;
        border-radius: 999px;
        background-color: #dc3545;
        color: #ffffff;
        font-size: 0.75rem;
        font-weight: 800;
        display: none;
        align-items: center;
        justify-content: center;
        border: 2px solid #ffffff;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
    }

    .cow-chat-drawer {
        position: fixed;
        right: 22px;
        bottom: 84px;
        z-index: 1046;
        width: 380px;
        max-width: calc(100vw - 24px);
        height: 530px;
        max-height: calc(100vh - 110px);
        background-color: #ffffff;
        border: 1px solid #e6dfd5;
        border-radius: 20px;
        box-shadow: 0 18px 48px rgba(31, 25, 22, 0.22);
        display: none;
        flex-direction: column;
        overflow: hidden;
        animation: cowChatSlideUp 0.22s cubic-bezier(0.165, 0.84, 0.44, 1);
    }

    .cow-chat-drawer.is-open {
        display: flex;
    }

    @keyframes cowChatSlideUp {
        from {
            opacity: 0;
            transform: translateY(14px) scale(0.98);
        }
        to {
            opacity: 1;
            transform: translateY(0) scale(1);
        }
    }

    .cow-chat-header {
        background: linear-gradient(135deg, #183529 0%, #1e3932 100%);
        color: #ffffff;
        padding: 14px 16px;
        border-bottom: 1px solid rgba(194, 155, 98, 0.3);
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 10px;
        flex-shrink: 0;
    }

    .cow-chat-avatar {
        width: 38px;
        height: 38px;
        border-radius: 50%;
        background-color: rgba(194, 155, 98, 0.2);
        border: 1.5px solid #c29b62;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #f8f6f2;
        font-size: 1.15rem;
        flex-shrink: 0;
    }

    .cow-chat-status-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background-color: #38d399;
        display: inline-block;
        margin-right: 5px;
    }

    .cow-chat-meta-bar {
        background-color: #f6efe2;
        border-bottom: 1px solid #e7d8bf;
        padding: 8px 14px;
        font-size: 0.8rem;
        color: #4f463e;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 8px;
        flex-shrink: 0;
    }

    .cow-chat-dish-bar {
        background-color: #edf5f0;
        border-bottom: 1px solid #c3dccb;
        padding: 7px 14px;
        font-size: 0.82rem;
        color: #183529;
        display: none;
        align-items: center;
        justify-content: space-between;
        gap: 8px;
        flex-shrink: 0;
    }

    .cow-chat-messages {
        flex: 1 1 auto;
        overflow-y: auto;
        padding: 14px;
        background-color: #f9f6f0;
        display: flex;
        flex-direction: column;
        gap: 10px;
    }

    .cow-chat-welcome {
        background-color: #ffffff;
        border: 1px solid #e6dfd5;
        border-radius: 14px;
        padding: 12px 14px;
        font-size: 0.86rem;
        color: #3f3630;
        box-shadow: 0 2px 8px rgba(31, 25, 22, 0.04);
    }

    .cow-msg-row {
        display: flex;
        flex-direction: column;
        max-width: 84%;
    }

    .cow-msg-row.is-customer {
        align-self: flex-end;
        align-items: flex-end;
    }

    .cow-msg-row.is-staff {
        align-self: flex-start;
        align-items: flex-start;
    }

    .cow-msg-row.is-system {
        align-self: flex-start;
        align-items: flex-start;
        max-width: 90%;
    }

    .cow-msg-sender {
        font-size: 0.72rem;
        color: #6c625a;
        margin-bottom: 3px;
        font-weight: 600;
        padding: 0 4px;
    }

    .cow-msg-bubble {
        padding: 9px 13px;
        border-radius: 16px;
        font-size: 0.9rem;
        line-height: 1.42;
        word-break: break-word;
        white-space: pre-wrap;
        box-shadow: 0 2px 6px rgba(31, 25, 22, 0.06);
    }

    .cow-msg-row.is-customer .cow-msg-bubble {
        background-color: #183529;
        color: #ffffff;
        border-bottom-right-radius: 4px;
    }

    .cow-msg-row.is-staff .cow-msg-bubble {
        background-color: #ffffff;
        color: #1f1916;
        border: 1px solid #e6dfd5;
        border-bottom-left-radius: 4px;
    }

    .cow-msg-row.is-system .cow-msg-bubble {
        background-color: #f6efe2;
        color: #4a3f37;
        border: 1px dashed #d6c3a5;
        border-bottom-left-radius: 4px;
        font-size: 0.84rem;
    }

    .cow-msg-dish-tag {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        font-size: 0.74rem;
        font-weight: 700;
        padding: 2px 8px;
        border-radius: 999px;
        margin-bottom: 5px;
    }

    .cow-msg-row.is-customer .cow-msg-dish-tag {
        background-color: rgba(194, 155, 98, 0.25);
        color: #f6efe2;
    }

    .cow-msg-row.is-staff .cow-msg-dish-tag {
        background-color: #edf5f0;
        color: #183529;
    }

    .cow-msg-time {
        font-size: 0.7rem;
        color: #8a7f76;
        margin-top: 3px;
        padding: 0 4px;
    }

    .cow-chat-quick-chips {
        padding: 8px 12px;
        background-color: #ffffff;
        border-top: 1px solid #ece5db;
        display: flex;
        gap: 6px;
        overflow-x: auto;
        flex-shrink: 0;
        scrollbar-width: thin;
    }

    .cow-quick-chip {
        border: 1px solid #dcd5cb;
        background-color: #f8f5ef;
        color: #183529;
        border-radius: 999px;
        padding: 4px 11px;
        font-size: 0.77rem;
        font-weight: 600;
        white-space: nowrap;
        cursor: pointer;
        transition: background-color 0.15s ease, border-color 0.15s ease;
    }

    .cow-quick-chip:hover {
        background-color: #183529;
        color: #ffffff;
        border-color: #183529;
    }

    .cow-chat-input-area {
        padding: 10px 12px;
        background-color: #ffffff;
        border-top: 1px solid #e6dfd5;
        display: flex;
        align-items: flex-end;
        gap: 8px;
        flex-shrink: 0;
    }

    .cow-chat-textarea {
        flex: 1 1 auto;
        resize: none;
        border: 1px solid #dcd5cb;
        background-color: #f5f2ec;
        border-radius: 14px;
        padding: 9px 12px;
        font-size: 0.9rem;
        line-height: 1.35;
        max-height: 92px;
        color: #1f1916;
    }

    .cow-chat-textarea:focus {
        background-color: #ffffff;
        border-color: #183529;
        outline: none;
        box-shadow: 0 0 0 2px rgba(24, 53, 41, 0.12);
    }

    .cow-chat-send-btn {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        border: none;
        background-color: #183529;
        color: #ffffff;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        cursor: pointer;
        transition: background-color 0.15s ease, transform 0.15s ease;
    }

    .cow-chat-send-btn:hover:not(:disabled) {
        background-color: #1e4636;
        transform: scale(1.04);
    }

    .cow-chat-send-btn:disabled {
        opacity: 0.6;
        cursor: not-allowed;
    }

    @media (max-width: 575.98px) {
        .cow-chat-fab {
            right: 14px;
            bottom: 14px;
            padding: 12px 16px;
        }
        .cow-chat-fab .cow-fab-text {
            display: none;
        }
        .cow-chat-drawer {
            right: 12px;
            bottom: 72px;
            width: calc(100vw - 24px);
        }
    }
</style>

<!-- Nút mở hộp thoại Chat -->
<button type="button"
        id="cowChatLauncherBtn"
        class="cow-chat-fab"
        aria-label="Mở ô chat trao đổi với nhân viên"
        aria-expanded="false"
        onclick="toggleCustomerChat()">
    <i class="bi bi-chat-dots-fill fs-5"></i>
    <span class="cow-fab-text">Trao đổi với quán</span>
    <span id="customerChatUnreadBadge" class="cow-chat-badge">0</span>
</button>

<!-- Cửa sổ Chat -->
<section id="cowChatDrawer" class="cow-chat-drawer" aria-label="Chat với nhân viên The Cow Coffee" aria-hidden="true">
    <div class="cow-chat-header">
        <div class="d-flex align-items-center gap-2 min-w-0">
            <div class="cow-chat-avatar">
                <i class="bi bi-headset"></i>
            </div>
            <div class="min-w-0">
                <div class="fw-bold text-truncate" style="font-size: 0.96rem;">Hỗ Trợ Chọn Món</div>
                <div class="small text-truncate" style="font-size: 0.74rem; color: rgba(248, 246, 242, 0.85);">
                    <span class="cow-chat-status-dot"></span>Nhân viên đang trực tuyến
                </div>
            </div>
        </div>
        <div class="d-flex align-items-center gap-1">
            <button type="button"
                    class="btn btn-sm text-white border-0 p-1"
                    title="Đặt lại tên hiển thị"
                    onclick="toggleCustomerChatNameEdit()">
                <i class="bi bi-person-gear fs-6"></i>
            </button>
            <button type="button"
                    class="btn btn-sm text-white border-0 p-1"
                    aria-label="Đóng ô chat"
                    onclick="toggleCustomerChat(false)">
                <i class="bi bi-x-lg fs-6"></i>
            </button>
        </div>
    </div>

    <!-- Thanh hiển thị vị trí bàn / online / tên khách -->
    <div class="cow-chat-meta-bar">
        <span id="cowChatContextBadge" class="fw-semibold text-truncate">
            <i class="bi bi-geo-alt-fill me-1" style="color: #b5835a;"></i>Đang kết nối nhân viên...
        </span>
        <button type="button"
                id="cowChatEditNameToggle"
                class="btn btn-link btn-sm p-0 text-decoration-none fw-bold flex-shrink-0"
                style="font-size: 0.76rem; color: #183529;"
                onclick="toggleCustomerChatNameEdit()">
            Nhập tên
        </button>
    </div>

    <!-- Ô nhập tên nhanh (ẩn mặc định) -->
    <div id="cowChatNameEditRow" class="p-2 bg-white border-bottom" style="display: none; border-color: #e6dfd5 !important;">
        <div class="input-group input-group-sm">
            <input type="text"
                   id="cowChatQuickNameInput"
                   class="form-control"
                   maxlength="60"
                   placeholder="Tên của bạn (VD: Anh Minh)...">
            <button type="button" class="btn btn-success" style="background-color: #183529; border-color: #183529;" onclick="saveCustomerChatQuickName()">
                Lưu
            </button>
        </div>
    </div>

    <!-- Thanh hiển thị món đang hỏi -->
    <div id="cowChatSelectedDishBar" class="cow-chat-dish-bar">
        <span class="text-truncate">
            <i class="bi bi-cup-hot-fill me-1"></i>Đang hỏi: <strong id="cowChatSelectedDishName"></strong>
        </span>
        <button type="button"
                class="btn btn-sm p-0 border-0 text-muted"
                aria-label="Bỏ chọn món"
                onclick="clearSelectedChatDish()">
            <i class="bi bi-x-circle-fill"></i>
        </button>
    </div>

    <!-- Danh sách tin nhắn -->
    <div id="cowChatMessagesContainer" class="cow-chat-messages">
        <div class="cow-chat-welcome">
            <div class="fw-bold mb-1" style="color: #183529;">
                <i class="bi bi-stars me-1" style="color: #c29b62;"></i>Xin chào bạn đến với The Cow Coffee!
            </div>
            <div class="text-muted">
                Bạn cần điều chỉnh <strong>ít đường, ít đá, đổi topping</strong>, hỏi về thành phần món hoặc nhờ tư vấn đồ uống? Hãy nhắn trực tiếp cho nhân viên tại đây nhé!
            </div>
        </div>
    </div>

    <!-- Gợi ý hỏi nhanh về món -->
    <div class="cow-chat-quick-chips" aria-label="Gợi ý câu hỏi nhanh">
        <button type="button" class="cow-quick-chip" onclick="fillChatQuickPrompt('Cho mình hỏi món này làm ít đá, ít ngọt được không ạ?')">
            Ít đá / Ít ngọt
        </button>
        <button type="button" class="cow-quick-chip" onclick="fillChatQuickPrompt('Nhân viên tư vấn giúp mình món bán chạy nhất hôm nay nhé!')">
            Gợi ý Best-seller
        </button>
        <button type="button" class="cow-quick-chip" onclick="fillChatQuickPrompt('Quán có hỗ trợ thêm/đổi topping hoặc sữa hạt không ạ?')">
            Đổi topping / Sữa hạt
        </button>
        <button type="button" class="cow-quick-chip" onclick="fillChatQuickPrompt('Mình muốn lưu ý dị ứng nguyên liệu: ')">
            Lưu ý dị ứng
        </button>
        <button type="button" class="cow-quick-chip" onclick="fillChatQuickPrompt('Khoảng bao lâu thì món làm xong ạ?')">
            Thời gian pha chế
        </button>
    </div>

    <!-- Thanh nhập tin nhắn -->
    <form class="cow-chat-input-area" onsubmit="return submitCustomerChatMessage(event)">
        <textarea id="cowChatMessageInput"
                  class="cow-chat-textarea"
                  rows="1"
                  maxlength="1000"
                  placeholder="Nhắn mong muốn của bạn về món ăn/đồ uống..."></textarea>
        <button type="submit" id="cowChatSendBtn" class="cow-chat-send-btn" aria-label="Gửi tin nhắn">
            <i class="bi bi-send-fill"></i>
        </button>
    </form>
</section>

<script>
    (function () {
        const CHAT_API_URL = '${pageContext.request.contextPath}/chat/customer';
        const SESSION_TABLE_FALLBACK = '${not empty scannedTable ? scannedTable.maBan : (menuMode == "qr" && not empty sessionScope.sessionTableId ? sessionScope.sessionTableId : "")}';
        const SESSION_TABLE_NAME_FALLBACK = '${not empty scannedTable ? scannedTable.tenBan : (menuMode == "qr" && not empty sessionScope.sessionTableName ? sessionScope.sessionTableName : "")}';

        let chatOpen = false;
        let lastChatMsgId = 0;
        let selectedDishName = '';
        let quickCustomerName = '';
        let isSending = false;
        let pollTimer = null;
        let hasExistingThread = false;

        function getChatToken() {
            try {
                return sessionStorage.getItem('coffee_chat_token') || '';
            } catch (e) {
                return '';
            }
        }

        function setChatToken(token) {
            if (!token) return;
            try {
                sessionStorage.setItem('coffee_chat_token', token);
            } catch (e) {}
        }

        function clearChatToken() {
            try {
                sessionStorage.removeItem('coffee_chat_token');
            } catch (e) {}
            hasExistingThread = false;
            lastChatMsgId = 0;
        }

        function readContext() {
            const tableEl = document.getElementById('tableId');
            const nameEl = document.getElementById('customerName');
            const phoneEl = document.getElementById('customerPhone');
            const orderTypeEl = document.getElementById('orderType');

            let tableId = '';
            let tableLabel = '';
            let clearTable = false;

            if (orderTypeEl && orderTypeEl.value === 'MangVe') {
                tableId = '';
                tableLabel = 'Khách Online / Mang về';
                clearTable = true;
            } else {
                if (tableEl && tableEl.value && tableEl.value !== 'null') {
                    tableId = tableEl.value;
                    tableLabel = tableEl.getAttribute('data-table-name') || '';
                    if (!tableLabel && tableEl.tagName === 'SELECT' && tableEl.selectedIndex >= 0) {
                        const opt = tableEl.options[tableEl.selectedIndex];
                        if (opt && opt.value) tableLabel = opt.text.trim();
                    }
                    if (!tableLabel && tableId === SESSION_TABLE_FALLBACK) {
                        tableLabel = SESSION_TABLE_NAME_FALLBACK;
                    }
                } else if (SESSION_TABLE_FALLBACK) {
                    tableId = SESSION_TABLE_FALLBACK;
                    tableLabel = SESSION_TABLE_NAME_FALLBACK;
                }
            }

            const formName = nameEl ? nameEl.value.trim() : '';
            const custName = formName || quickCustomerName || '';
            const custPhone = phoneEl ? phoneEl.value.trim() : '';

            return {
                tableId: tableId,
                tableLabel: tableLabel,
                clearTable: clearTable,
                customerName: custName,
                customerPhone: custPhone
            };
        }

        function updateContextBadge() {
            const badgeEl = document.getElementById('cowChatContextBadge');
            if (!badgeEl) return;
            const ctx = readContext();
            const parts = [];
            if (ctx.clearTable) {
                parts.push('Đặt Online / Mang về');
            } else if (ctx.tableLabel) {
                parts.push('Tại quán • ' + ctx.tableLabel);
            } else {
                parts.push('Chưa chọn bàn (Online)');
            }
            if (ctx.customerName) {
                parts.push(ctx.customerName);
            }
            badgeEl.textContent = '';
            const icon = document.createElement('i');
            icon.className = ctx.tableId ? 'bi bi-shop me-1' : 'bi bi-globe2 me-1';
            icon.style.color = ctx.tableId ? '#183529' : '#b5835a';
            badgeEl.appendChild(icon);
            badgeEl.appendChild(document.createTextNode(parts.join(' • ')));
        }

        function syncContextToServer() {
            updateContextBadge();
            const token = getChatToken();
            if (!token || !hasExistingThread) return;

            const ctx = readContext();
            const params = new URLSearchParams();
            params.set('action', 'sync-context');
            params.set('token', token);
            if (ctx.clearTable) {
                params.set('clearTable', 'true');
            } else if (ctx.tableId) {
                params.set('tableId', ctx.tableId);
            }
            if (ctx.customerName) params.set('customerName', ctx.customerName);
            if (ctx.customerPhone) params.set('customerPhone', ctx.customerPhone);
            fetch(CHAT_API_URL + '?' + params.toString()).catch(() => {});
        }

        function updateUnreadBadge(count) {
            const badge = document.getElementById('customerChatUnreadBadge');
            if (!badge) return;
            const n = parseInt(count, 10) || 0;
            if (n > 0 && !chatOpen) {
                badge.textContent = n > 9 ? '9+' : String(n);
                badge.style.display = 'inline-flex';
            } else {
                badge.style.display = 'none';
            }
        }

        function playReplyPing() {
            try {
                const AudioCtx = window.AudioContext || window.webkitAudioContext;
                if (!AudioCtx) return;
                const ctx = new AudioCtx();
                const osc = ctx.createOscillator();
                const gain = ctx.createGain();
                osc.type = 'sine';
                osc.frequency.setValueAtTime(740, ctx.currentTime);
                gain.gain.setValueAtTime(0.18, ctx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.25);
                osc.connect(gain);
                gain.connect(ctx.destination);
                osc.start();
                osc.stop(ctx.currentTime + 0.25);
            } catch (e) {}
        }

        function appendMessageElement(msg) {
            const container = document.getElementById('cowChatMessagesContainer');
            if (!container || !msg) return;
            if (document.getElementById('cow-msg-' + msg.id)) return;

            const isCustomer = msg.sender === 'KHACH';
            const isSystem = msg.sender === 'HETHONG';

            const row = document.createElement('div');
            row.id = 'cow-msg-' + msg.id;
            row.className = 'cow-msg-row ' + (isCustomer ? 'is-customer' : (isSystem ? 'is-system' : 'is-staff'));

            const senderEl = document.createElement('div');
            senderEl.className = 'cow-msg-sender';
            if (isCustomer) {
                senderEl.textContent = 'Bạn';
            } else if (isSystem) {
                senderEl.textContent = 'Trợ lý Quán • Tin tự động';
            } else {
                senderEl.textContent = (msg.senderName || 'Nhân viên') + ' • Nhân viên';
            }
            row.appendChild(senderEl);

            const bubble = document.createElement('div');
            bubble.className = 'cow-msg-bubble';

            if (msg.dishName) {
                const dishTag = document.createElement('div');
                dishTag.className = 'cow-msg-dish-tag';
                const cupIcon = document.createElement('i');
                cupIcon.className = 'bi bi-cup-hot-fill';
                dishTag.appendChild(cupIcon);
                dishTag.appendChild(document.createTextNode('Món: ' + msg.dishName));
                bubble.appendChild(dishTag);
                bubble.appendChild(document.createElement('br'));
            }

            bubble.appendChild(document.createTextNode(msg.content || ''));
            row.appendChild(bubble);

            if (msg.time) {
                const timeEl = document.createElement('div');
                timeEl.className = 'cow-msg-time';
                timeEl.textContent = msg.time;
                row.appendChild(timeEl);
            }

            container.appendChild(row);
            container.scrollTop = container.scrollHeight;
        }

        function pollCustomerChat() {
            const token = getChatToken();
            if (!token) {
                updateUnreadBadge(0);
                return;
            }
            const params = new URLSearchParams();
            params.set('action', 'poll');
            params.set('afterId', String(lastChatMsgId));
            if (chatOpen) params.set('markRead', 'true');
            params.set('token', token);

            fetch(CHAT_API_URL + '?' + params.toString())
                .then(res => res.json().catch(() => null).then(data => ({ status: res.status, data })))
                .then(({ status, data }) => {
                    if (status === 403 || (data && data.resetRequired === true)) {
                        clearChatToken();
                        updateUnreadBadge(0);
                        return;
                    }
                    if (!data) return;
                    if (data.token) setChatToken(data.token);
                    if (data.exists) hasExistingThread = true;

                    let receivedNewStaffReply = false;
                    if (Array.isArray(data.messages) && data.messages.length > 0) {
                        const hadMessagesBefore = lastChatMsgId > 0;
                        data.messages.forEach(m => {
                            appendMessageElement(m);
                            if (m.id > lastChatMsgId) {
                                lastChatMsgId = m.id;
                            }
                            if (hadMessagesBefore && m.sender === 'NHANVIEN') {
                                receivedNewStaffReply = true;
                            }
                        });
                    }
                    if (receivedNewStaffReply) {
                        playReplyPing();
                    }
                    updateUnreadBadge(data.unreadCount || 0);
                })
                .catch(() => {});
        }

        function schedulePolling() {
            if (pollTimer) clearInterval(pollTimer);
            const intervalMs = chatOpen ? 2500 : 5000;
            pollTimer = setInterval(function () {
                if (chatOpen || hasExistingThread || getChatToken()) {
                    pollCustomerChat();
                }
            }, intervalMs);
        }

        window.toggleCustomerChat = function (forceState) {
            const drawer = document.getElementById('cowChatDrawer');
            const launcher = document.getElementById('cowChatLauncherBtn');
            if (!drawer) return;

            chatOpen = (typeof forceState === 'boolean') ? forceState : !chatOpen;
            drawer.classList.toggle('is-open', chatOpen);
            drawer.setAttribute('aria-hidden', chatOpen ? 'false' : 'true');
            if (launcher) launcher.setAttribute('aria-expanded', chatOpen ? 'true' : 'false');

            if (chatOpen) {
                updateContextBadge();
                updateUnreadBadge(0);
                pollCustomerChat();
                const input = document.getElementById('cowChatMessageInput');
                if (input) setTimeout(() => input.focus(), 120);
            }
            schedulePolling();
        };

        window.openChatWithDrink = function (drinkName) {
            selectedDishName = (drinkName || '').trim();
            const dishBar = document.getElementById('cowChatSelectedDishBar');
            const dishLabel = document.getElementById('cowChatSelectedDishName');
            if (dishBar && dishLabel && selectedDishName) {
                dishLabel.textContent = selectedDishName;
                dishBar.style.display = 'flex';
            }
            window.toggleCustomerChat(true);
            const input = document.getElementById('cowChatMessageInput');
            if (input && !input.value.trim()) {
                input.placeholder = 'Hỏi nhân viên về ' + selectedDishName + '...';
            }
        };

        window.clearSelectedChatDish = function () {
            selectedDishName = '';
            const dishBar = document.getElementById('cowChatSelectedDishBar');
            const input = document.getElementById('cowChatMessageInput');
            if (dishBar) dishBar.style.display = 'none';
            if (input) input.placeholder = 'Nhắn mong muốn của bạn về món ăn/đồ uống...';
        };

        window.fillChatQuickPrompt = function (text) {
            const input = document.getElementById('cowChatMessageInput');
            if (!input) return;
            input.value = text;
            input.focus();
            input.setSelectionRange(input.value.length, input.value.length);
        };

        window.toggleCustomerChatNameEdit = function () {
            const row = document.getElementById('cowChatNameEditRow');
            const inp = document.getElementById('cowChatQuickNameInput');
            if (!row) return;
            const show = row.style.display === 'none';
            row.style.display = show ? 'block' : 'none';
            if (show && inp) {
                inp.value = quickCustomerName || (document.getElementById('customerName') ? document.getElementById('customerName').value.trim() : '');
                inp.focus();
            }
        };

        window.saveCustomerChatQuickName = function () {
            const inp = document.getElementById('cowChatQuickNameInput');
            const row = document.getElementById('cowChatNameEditRow');
            if (inp) {
                quickCustomerName = inp.value.trim();
            }
            if (row) row.style.display = 'none';
            syncContextToServer();
        };

        window.syncCustomerChatContext = syncContextToServer;

        window.submitCustomerChatMessage = function (event) {
            if (event) event.preventDefault();
            if (isSending) return false;

            const input = document.getElementById('cowChatMessageInput');
            const sendBtn = document.getElementById('cowChatSendBtn');
            if (!input) return false;

            const message = input.value.trim();
            if (!message) {
                input.focus();
                return false;
            }

            isSending = true;
            if (sendBtn) sendBtn.disabled = true;

            function sendAttempt(retriedAfterReset) {
                const ctx = readContext();
                const currentToken = getChatToken();
                const body = new URLSearchParams();
                body.set('action', 'send');
                body.set('message', message);
                if (currentToken) body.set('token', currentToken);
                if (ctx.clearTable) {
                    body.set('clearTable', 'true');
                } else if (ctx.tableId) {
                    body.set('tableId', ctx.tableId);
                }
                if (ctx.customerName) body.set('customerName', ctx.customerName);
                if (ctx.customerPhone) body.set('customerPhone', ctx.customerPhone);
                if (selectedDishName) body.set('dishName', selectedDishName);

                return fetch(CHAT_API_URL, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
                    body: body.toString()
                })
                    .then(res => res.json().catch(() => null).then(data => ({ status: res.status, data })))
                    .then(({ status, data }) => {
                        if (status === 403 && data && data.resetRequired === true && !retriedAfterReset && currentToken) {
                            clearChatToken();
                            return sendAttempt(true);
                        }
                        if (data && data.success && data.message) {
                            if (data.token) setChatToken(data.token);
                            hasExistingThread = true;
                            appendMessageElement(data.message);
                            if (data.message.id > lastChatMsgId) {
                                lastChatMsgId = data.message.id;
                            }
                            input.value = '';
                            input.style.height = 'auto';
                            window.clearSelectedChatDish();
                            updateContextBadge();
                            // Nạp ngay tin nhắn tự động tiếp nhận (nếu có)
                            setTimeout(pollCustomerChat, 200);
                        } else {
                            alert((data && data.error) ? data.error : 'Không thể gửi tin nhắn lúc này.');
                        }
                    });
            }

            sendAttempt(false)
                .catch(() => {
                    alert('Kết nối mạng gián đoạn. Vui lòng thử lại.');
                })
                .finally(() => {
                    isSending = false;
                    if (sendBtn) sendBtn.disabled = false;
                    input.focus();
                });

            return false;
        };

        document.addEventListener('DOMContentLoaded', function () {
            // Cô lập phiên chat theo ngữ cảnh (qr:<maBan> hoặc online) trong cùng tab trình duyệt
            let savedChatScope = '';
            try {
                savedChatScope = sessionStorage.getItem('coffee_chat_scope') || '';
            } catch (e) {}
            const currentTableEl = document.getElementById('tableId');
            const currentTableVal = currentTableEl ? currentTableEl.value : SESSION_TABLE_FALLBACK;
            const currentScope = currentTableVal ? ('qr:' + currentTableVal) : 'online';

            let resetPromise = Promise.resolve();
            if (savedChatScope && savedChatScope !== currentScope) {
                const oldToken = getChatToken();
                clearChatToken();
                if (oldToken) {
                    resetPromise = fetch(CHAT_API_URL, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
                        body: 'action=reset&token=' + encodeURIComponent(oldToken)
                    }).catch(() => {});
                }
            }
            try {
                sessionStorage.setItem('coffee_chat_scope', currentScope);
            } catch (e) {}

            updateContextBadge();

            ['tableId', 'orderType', 'customerName', 'customerPhone'].forEach(id => {
                const el = document.getElementById(id);
                if (el) {
                    el.addEventListener('change', syncContextToServer);
                }
            });

            document.addEventListener('coffeeSeatChanged', syncContextToServer);

            const msgInput = document.getElementById('cowChatMessageInput');
            if (msgInput) {
                msgInput.addEventListener('keydown', function (e) {
                    if (e.key === 'Enter' && !e.shiftKey) {
                        e.preventDefault();
                        window.submitCustomerChatMessage(e);
                    }
                });
                msgInput.addEventListener('input', function () {
                    this.style.height = 'auto';
                    this.style.height = Math.min(this.scrollHeight, 92) + 'px';
                });
            }

            resetPromise.finally(() => {
                if (getChatToken()) {
                    pollCustomerChat();
                }
                schedulePolling();
            });
        });
    })();
</script>
