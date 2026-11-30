/**
 * Shared client-side validator & optimizer cho upload/chọn ảnh:
 * - Kiểm tra chỉ nhận PNG, JPG, JPEG (<= 5MB, kiểm tra binary magic bytes).
 * - Nén gọn thành Base64 Data URL (data:image/jpeg;base64,..., tối đa 560px)
 *   để lưu trực tiếp vào DB chung cho cả nhóm cùng thấy.
 */
(function (global) {
    'use strict';

    const MAX_FILE_BYTES = 5 * 1024 * 1024; // 5MB
    const MAX_BASE64_LENGTH = 7200000;
    const DEFAULT_MAX_DIM = 560;
    const DEFAULT_JPEG_QUALITY = 0.82;
    const BASE64_PATTERN = /^data:image\/(png|jpeg);base64,[A-Za-z0-9+/=]+$/i;
    const ALLOWED_EXT_PATTERN = /\.(png|jpe?g)$/i;

    function showInlineError(errorEl, message) {
        if (!errorEl) return;
        errorEl.textContent = message;
        errorEl.classList.remove('d-none');
    }

    function clearInlineError(errorEl) {
        if (!errorEl) return;
        errorEl.textContent = '';
        errorEl.classList.add('d-none');
    }

    function isPngMagic(bytes) {
        return bytes.length >= 8
            && bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4E && bytes[3] === 0x47
            && bytes[4] === 0x0D && bytes[5] === 0x0A && bytes[6] === 0x1A && bytes[7] === 0x0A;
    }

    function isJpegMagic(bytes) {
        return bytes.length >= 3
            && bytes[0] === 0xFF && bytes[1] === 0xD8 && bytes[2] === 0xFF;
    }

    function encodeImageToBase64DataUrl(img, maxDim) {
        const limitDim = maxDim || DEFAULT_MAX_DIM;
        let width = img.naturalWidth || img.width;
        let height = img.naturalHeight || img.height;

        if (width > limitDim || height > limitDim) {
            if (width > height) {
                height = Math.round((height * limitDim) / width);
                width = limitDim;
            } else {
                width = Math.round((width * limitDim) / height);
                height = limitDim;
            }
        }

        const canvas = document.createElement('canvas');
        canvas.width = Math.max(1, width);
        canvas.height = Math.max(1, height);
        const ctx = canvas.getContext('2d');
        // Lấp nền trắng trước khi vẽ để ảnh PNG có kênh trong suốt không bị nền đen khi nén JPEG
        ctx.fillStyle = '#FFFFFF';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height);

        return canvas.toDataURL('image/jpeg', DEFAULT_JPEG_QUALITY);
    }

    function updatePreviewImage(previewEl, val, fallbackSrc, contextPath) {
        if (!previewEl) return;
        const trimmed = (val || '').trim();
        if (!trimmed) {
            previewEl.src = fallbackSrc;
        } else if (trimmed.startsWith('http') || trimmed.startsWith('data:') || trimmed.startsWith('/')) {
            previewEl.src = trimmed;
        } else {
            previewEl.src = (contextPath || '') + '/admin/images/' + trimmed;
        }
    }

    function validateTextValue(rawVal) {
        const val = (rawVal || '').trim();
        if (!val) {
            return { valid: true, message: '' };
        }

        if (val.includes('..') || val.includes('\\') || val.includes('<') || val.includes('>')
            || val.includes('"') || val.includes('\'')) {
            return {
                valid: false,
                message: 'Đường dẫn ảnh chứa ký tự không hợp lệ. Chỉ chấp nhận tên file hoặc URL đuôi .png, .jpg, .jpeg.'
            };
        }

        const lower = val.toLowerCase();
        if (lower.startsWith('data:')) {
            if (val.length > MAX_BASE64_LENGTH) {
                return { valid: false, message: 'Dữ liệu ảnh vượt quá giới hạn tối đa 5MB.' };
            }
            if (!BASE64_PATTERN.test(val)) {
                return {
                    valid: false,
                    message: 'Dữ liệu ảnh Base64 không hợp lệ! Chỉ chấp nhận định dạng PNG hoặc JPG/JPEG.'
                };
            }
            return { valid: true, message: '' };
        }

        if (lower.includes('javascript:') || lower.includes('vbscript:') || /\s/.test(val)) {
            return {
                valid: false,
                message: 'Đường dẫn ảnh không hợp lệ. Chỉ chấp nhận file .png, .jpg hoặc .jpeg.'
            };
        }

        let pathPart = val;
        if (lower.startsWith('http://') || lower.startsWith('https://')) {
            const afterScheme = val.slice(val.indexOf('://') + 3);
            const slashIdx = afterScheme.indexOf('/');
            if (slashIdx < 0) {
                return {
                    valid: false,
                    message: 'URL ảnh phải trỏ tới file có đuôi .png, .jpg hoặc .jpeg.'
                };
            }
            pathPart = afterScheme.slice(slashIdx);
        }

        const cleanPath = pathPart.split('?')[0].split('#')[0];
        const fileName = cleanPath.slice(cleanPath.lastIndexOf('/') + 1);
        if (fileName.length <= 4 || !ALLOWED_EXT_PATTERN.test(fileName)) {
            return {
                valid: false,
                message: 'Chỉ hỗ trợ hình ảnh định dạng .png, .jpg hoặc .jpeg!'
            };
        }
        return { valid: true, message: '' };
    }

    function handleFileUpload(fileInput, opts) {
        const config = opts || {};
        const targetEl = document.getElementById(config.targetInputId);
        const previewEl = config.previewImgId ? document.getElementById(config.previewImgId) : null;
        const errorEl = config.errorBoxId ? document.getElementById(config.errorBoxId) : null;
        const maxDim = config.maxDim || DEFAULT_MAX_DIM;

        if (!fileInput || !fileInput.files || !fileInput.files[0]) {
            return;
        }

        const file = fileInput.files[0];
        clearInlineError(errorEl);

        if (file.size > MAX_FILE_BYTES) {
            fileInput.value = '';
            showInlineError(errorEl, 'Dung lượng file vượt quá 5MB! Vui lòng chọn ảnh PNG hoặc JPG nhẹ hơn.');
            return;
        }

        const fileName = (file.name || '').toLowerCase();
        const fileType = (file.type || '').toLowerCase();
        const validExt = ALLOWED_EXT_PATTERN.test(fileName);
        const validMime = !fileType || fileType === 'image/png' || fileType === 'image/jpeg' || fileType === 'image/jpg';

        if (!validExt || !validMime) {
            fileInput.value = '';
            showInlineError(errorEl, 'Định dạng không được hỗ trợ! Chỉ chấp nhận file .PNG, .JPG hoặc .JPEG.');
            return;
        }

        const headerReader = new FileReader();
        headerReader.onload = function (headerEvent) {
            const bytes = new Uint8Array(headerEvent.target.result);
            if (!isPngMagic(bytes) && !isJpegMagic(bytes)) {
                fileInput.value = '';
                showInlineError(errorEl, 'Nội dung file không đúng định dạng ảnh PNG hoặc JPG hợp lệ!');
                return;
            }

            const dataReader = new FileReader();
            dataReader.onload = function (e) {
                const img = new Image();
                img.onload = function () {
                    const compressedDataUrl = encodeImageToBase64DataUrl(img, maxDim);
                    if (compressedDataUrl.length > MAX_BASE64_LENGTH) {
                        fileInput.value = '';
                        showInlineError(errorEl, 'Ảnh sau khi nén vượt quá giới hạn tối đa. Vui lòng chọn ảnh khác.');
                        return;
                    }
                    if (targetEl) {
                        targetEl.value = compressedDataUrl;
                    }
                    updatePreviewImage(previewEl, compressedDataUrl, config.fallbackSrc, config.contextPath);
                    clearInlineError(errorEl);
                };
                img.onerror = function () {
                    fileInput.value = '';
                    showInlineError(errorEl, 'Không thể đọc nội dung ảnh PNG/JPG. Vui lòng chọn file khác.');
                };
                img.src = e.target.result;
            };
            dataReader.readAsDataURL(file);
        };
        headerReader.readAsArrayBuffer(file.slice(0, 8));
    }

    function applyPresetAsBase64(presetUrl, fallbackFilename, opts) {
        const config = opts || {};
        const targetEl = document.getElementById(config.targetInputId);
        const previewEl = config.previewImgId ? document.getElementById(config.previewImgId) : null;
        const errorEl = config.errorBoxId ? document.getElementById(config.errorBoxId) : null;
        const maxDim = config.maxDim || DEFAULT_MAX_DIM;

        if (!presetUrl) return;
        const img = new Image();
        img.onload = function () {
            try {
                const dataUrl = encodeImageToBase64DataUrl(img, maxDim);
                if (targetEl) targetEl.value = dataUrl;
                updatePreviewImage(previewEl, dataUrl, config.fallbackSrc, config.contextPath);
                clearInlineError(errorEl);
            } catch (e) {
                if (targetEl && fallbackFilename) targetEl.value = fallbackFilename;
                updatePreviewImage(previewEl, fallbackFilename, config.fallbackSrc, config.contextPath);
            }
        };
        img.onerror = function () {
            if (targetEl && fallbackFilename) targetEl.value = fallbackFilename;
            updatePreviewImage(previewEl, fallbackFilename, config.fallbackSrc, config.contextPath);
        };
        img.src = presetUrl;
    }

    function validateTextInput(targetInputId, errorBoxId) {
        const targetEl = document.getElementById(targetInputId);
        const errorEl = document.getElementById(errorBoxId);
        if (!targetEl) return true;
        const result = validateTextValue(targetEl.value);
        if (!result.valid) {
            showInlineError(errorEl, result.message);
            return false;
        }
        clearInlineError(errorEl);
        return true;
    }

    global.CowImageValidator = {
        handleFileUpload: handleFileUpload,
        applyPresetAsBase64: applyPresetAsBase64,
        validateTextValue: validateTextValue,
        validateTextInput: validateTextInput,
        updatePreviewImage: updatePreviewImage,
        clearInlineError: clearInlineError
    };
})(window);
