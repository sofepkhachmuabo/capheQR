(function (window) {
    'use strict';

    var SIZE_L_SURCHARGE = 5000;

    function formatMoney(num) {
        var val = Math.round(Number(num) || 0);
        return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val).replace('₫', 'đ');
    }

    function computeUnitPrice(basePrice, size, isCombo) {
        var base = Math.max(0, parseFloat(basePrice) || 0);
        if (isCombo) {
            return base;
        }
        return String(size || '').toUpperCase() === 'L' ? (base + SIZE_L_SURCHARGE) : base;
    }

    function buildCartKey(id, size, isCombo) {
        if (isCombo) {
            return id + '_COMBO';
        }
        var normSize = String(size || '').toUpperCase() === 'L' ? 'L' : 'M';
        return id + '_' + normSize;
    }

    function normalizeCartItem(raw, defaultImgUrl) {
        if (!raw) return null;
        var id = parseInt(raw.id, 10);
        if (isNaN(id) || id <= 0) return null;
        var isCombo = raw.isCombo === true || raw.isCombo === 'true';
        var rawSize = String(raw.size || '').toUpperCase();
        var size = isCombo ? '' : (rawSize === 'L' ? 'L' : 'M');

        var parsedPrice = parseFloat(raw.price);
        var basePrice = (raw.basePrice !== undefined && !isNaN(parseFloat(raw.basePrice)))
            ? Math.max(0, parseFloat(raw.basePrice))
            : Math.max(0, (isNaN(parsedPrice) ? 0 : parsedPrice) - (!isCombo && size === 'L' ? SIZE_L_SURCHARGE : 0));

        var effectivePrice = computeUnitPrice(basePrice, size, isCombo);
        var qty = parseInt(raw.quantity, 10);
        if (isNaN(qty) || qty <= 0) qty = 1;

        return {
            cartKey: buildCartKey(id, size, isCombo),
            id: id,
            name: raw.name || 'Món nước',
            isCombo: isCombo,
            size: size,
            basePrice: basePrice,
            price: effectivePrice,
            img: raw.img || defaultImgUrl || '',
            quantity: qty
        };
    }

    function normalizeCartList(rawList, defaultImgUrl) {
        if (!Array.isArray(rawList)) return [];
        var merged = [];
        var map = Object.create(null);
        rawList.forEach(function (entry) {
            var item = normalizeCartItem(entry, defaultImgUrl);
            if (!item) return;
            if (map[item.cartKey]) {
                map[item.cartKey].quantity += item.quantity;
            } else {
                map[item.cartKey] = item;
                merged.push(item);
            }
        });
        return merged;
    }

    var SizePicker = {
        state: {
            id: 0,
            name: '',
            basePrice: 0,
            img: '',
            size: 'M',
            qty: 1,
            onConfirm: null
        },
        open: function (options) {
            this.state = {
                id: parseInt(options.id, 10) || 0,
                name: options.name || 'Món nước',
                basePrice: parseFloat(options.basePrice) || 0,
                img: options.img || '',
                size: 'M',
                qty: 1,
                onConfirm: typeof options.onConfirm === 'function' ? options.onConfirm : null
            };

            var imgEl = document.getElementById('sizeModalDrinkImg');
            var nameEl = document.getElementById('sizeModalDrinkName');
            var priceMEl = document.getElementById('sizeModalPriceM');
            var priceLEl = document.getElementById('sizeModalPriceL');
            var qtyEl = document.getElementById('sizeModalQtyValue');

            if (imgEl) imgEl.src = this.state.img;
            if (nameEl) nameEl.textContent = this.state.name;
            if (priceMEl) priceMEl.textContent = formatMoney(this.state.basePrice);
            if (priceLEl) priceLEl.textContent = formatMoney(this.state.basePrice + SIZE_L_SURCHARGE);
            if (qtyEl) qtyEl.textContent = '1';

            this.selectSize('M');

            var modalEl = document.getElementById('drinkSizeModal');
            if (modalEl && window.bootstrap && window.bootstrap.Modal) {
                var instance = window.bootstrap.Modal.getOrCreateInstance(modalEl);
                instance.show();
            }
        },
        selectSize: function (size) {
            this.state.size = (size === 'L') ? 'L' : 'M';
            var btnM = document.getElementById('sizeOptionBtnM');
            var btnL = document.getElementById('sizeOptionBtnL');
            if (btnM) {
                btnM.classList.toggle('active', this.state.size === 'M');
                btnM.setAttribute('aria-pressed', this.state.size === 'M' ? 'true' : 'false');
            }
            if (btnL) {
                btnL.classList.toggle('active', this.state.size === 'L');
                btnL.setAttribute('aria-pressed', this.state.size === 'L' ? 'true' : 'false');
            }
            this.refreshSummary();
        },
        stepQty: function (delta) {
            var next = (parseInt(this.state.qty, 10) || 1) + delta;
            if (next < 1) next = 1;
            if (next > 99) next = 99;
            this.state.qty = next;
            var qtyEl = document.getElementById('sizeModalQtyValue');
            if (qtyEl) qtyEl.textContent = String(next);
            this.refreshSummary();
        },
        refreshSummary: function () {
            var unitPrice = computeUnitPrice(this.state.basePrice, this.state.size, false);
            var total = unitPrice * this.state.qty;
            var unitEl = document.getElementById('sizeModalUnitPriceText');
            var btnTotalEl = document.getElementById('sizeModalConfirmTotal');
            if (unitEl) {
                unitEl.textContent = formatMoney(unitPrice) + ' • Size ' + this.state.size;
            }
            if (btnTotalEl) {
                btnTotalEl.textContent = formatMoney(total);
            }
        },
        confirm: function () {
            if (!this.state.id) return;
            var payload = {
                id: this.state.id,
                name: this.state.name,
                basePrice: this.state.basePrice,
                size: this.state.size,
                isCombo: false,
                price: computeUnitPrice(this.state.basePrice, this.state.size, false),
                img: this.state.img,
                quantity: this.state.qty
            };
            if (this.state.onConfirm) {
                this.state.onConfirm(payload);
            }
            var modalEl = document.getElementById('drinkSizeModal');
            if (modalEl && document.activeElement && modalEl.contains(document.activeElement) && typeof document.activeElement.blur === 'function') {
                document.activeElement.blur();
            }
            if (modalEl && window.bootstrap && window.bootstrap.Modal) {
                var instance = window.bootstrap.Modal.getInstance(modalEl);
                if (instance) instance.hide();
            }
        }
    };

    window.CowCartHelper = {
        SIZE_L_SURCHARGE: SIZE_L_SURCHARGE,
        formatMoney: formatMoney,
        computeUnitPrice: computeUnitPrice,
        buildCartKey: buildCartKey,
        normalizeCartItem: normalizeCartItem,
        normalizeCartList: normalizeCartList,
        SizePicker: SizePicker
    };
})(window);
