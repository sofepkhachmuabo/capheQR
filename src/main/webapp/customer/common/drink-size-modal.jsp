<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<!-- Modal Chọn Size M / Size L (+5.000đ) & Số lượng -->
<style>
    .size-choice-btn {
        border: 2px solid rgba(24, 53, 41, 0.14);
        background-color: #ffffff;
        border-radius: 14px;
        padding: 12px 14px;
        min-height: 68px;
        text-align: left;
        transition: all 0.18s ease;
        cursor: pointer;
    }

    .size-choice-btn:hover {
        border-color: #c29b62;
        background-color: #fffbf4;
    }

    .size-choice-btn.active {
        border-color: #183529;
        background-color: rgba(24, 53, 41, 0.06);
        box-shadow: 0 4px 14px rgba(24, 53, 41, 0.1);
    }

    .size-choice-btn:focus-visible {
        outline: 3px solid #c29b62;
        outline-offset: 2px;
    }

    .size-badge-circle {
        width: 34px;
        height: 34px;
        border-radius: 50%;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-weight: 800;
        font-size: 0.9rem;
        background-color: rgba(24, 53, 41, 0.08);
        color: #183529;
        flex-shrink: 0;
    }

    .size-choice-btn.active .size-badge-circle {
        background-color: #183529;
        color: #ffffff;
    }
</style>

<div class="modal fade" id="drinkSizeModal" tabindex="-1" aria-labelledby="sizeModalDrinkName" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg rounded-4 overflow-hidden">
            <div class="modal-header border-0 pb-2" style="background-color: #fdfbf7;">
                <div class="d-flex align-items-center gap-3 min-w-0">
                    <img id="sizeModalDrinkImg"
                         src="${pageContext.request.contextPath}/images/ca-phe-sua.jpg"
                         alt="Hình món nước"
                         class="rounded-3 border flex-shrink-0"
                         style="width: 64px; height: 64px; object-fit: cover;"
                         onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/images/ca-phe-sua.jpg';">
                    <div class="min-w-0">
                        <span class="badge rounded-pill mb-1" style="background-color: rgba(194, 155, 98, 0.22); color: #6e4e20; font-size: 0.72rem;">
                            <i class="bi bi-cup-straw me-1" aria-hidden="true"></i>Chọn kích cỡ ly
                        </span>
                        <h5 class="modal-title fw-bold mb-0 text-truncate" id="sizeModalDrinkName" style="color: #183529;">Tên món</h5>
                        <div class="small fw-semibold" id="sizeModalUnitPriceText" style="color: #9e6b2d;">0đ • Size M</div>
                    </div>
                </div>
                <button type="button" class="btn-close align-self-start" data-bs-dismiss="modal" aria-label="Đóng hộp chọn size"></button>
            </div>

            <div class="modal-body p-4 bg-white">
                <label class="form-label fw-bold small text-uppercase text-muted mb-2">1. Chọn Size nước</label>
                <div class="row g-2 mb-4">
                    <div class="col-6">
                        <button type="button"
                                id="sizeOptionBtnM"
                                class="size-choice-btn w-100 active d-flex align-items-center gap-2"
                                aria-pressed="true"
                                onclick="CowCartHelper.SizePicker.selectSize('M')">
                            <span class="size-badge-circle">M</span>
                            <div class="min-w-0">
                                <div class="fw-bold text-dark lh-sm">Size M</div>
                                <div class="small text-muted">Tiêu chuẩn</div>
                                <div class="fw-bold small mt-1" style="color: #183529;" id="sizeModalPriceM">0đ</div>
                            </div>
                        </button>
                    </div>
                    <div class="col-6">
                        <button type="button"
                                id="sizeOptionBtnL"
                                class="size-choice-btn w-100 d-flex align-items-center gap-2"
                                aria-pressed="false"
                                onclick="CowCartHelper.SizePicker.selectSize('L')">
                            <span class="size-badge-circle">L</span>
                            <div class="min-w-0">
                                <div class="fw-bold text-dark lh-sm">Size L <span class="badge bg-warning text-dark ms-1" style="font-size: 0.65rem;">+5k</span></div>
                                <div class="small text-muted">Ly lớn</div>
                                <div class="fw-bold small mt-1" style="color: #183529;" id="sizeModalPriceL">0đ</div>
                            </div>
                        </button>
                    </div>
                </div>

                <div class="d-flex align-items-center justify-content-between p-3 rounded-4 border" style="background-color: #faf7f2; border-color: rgba(194, 155, 98, 0.28) !important;">
                    <span class="fw-bold text-dark">2. Số lượng</span>
                    <div class="d-flex align-items-center gap-2">
                        <button type="button"
                                class="btn btn-outline-secondary rounded-circle p-0 bg-white d-inline-flex align-items-center justify-content-center"
                                style="width: 44px; height: 44px;"
                                aria-label="Giảm số lượng"
                                onclick="CowCartHelper.SizePicker.stepQty(-1)">
                            <i class="bi bi-dash-lg"></i>
                        </button>
                        <span id="sizeModalQtyValue" class="fw-bold fs-5 text-center" style="min-width: 34px; color: #183529;">1</span>
                        <button type="button"
                                class="btn btn-outline-secondary rounded-circle p-0 bg-white d-inline-flex align-items-center justify-content-center"
                                style="width: 44px; height: 44px;"
                                aria-label="Tăng số lượng"
                                onclick="CowCartHelper.SizePicker.stepQty(1)">
                            <i class="bi bi-plus-lg"></i>
                        </button>
                    </div>
                </div>
            </div>

            <div class="modal-footer border-0 px-4 pb-4 pt-0 bg-white">
                <button type="button"
                        id="sizeModalConfirmBtn"
                        class="btn btn-coffee w-100 rounded-pill py-3 fw-bold fs-6 d-flex align-items-center justify-content-center gap-2"
                        style="min-height: 48px;"
                        onclick="CowCartHelper.SizePicker.confirm()">
                    <i class="bi bi-cart-plus-fill"></i>
                    <span>Thêm vào giỏ</span>
                    <span>•</span>
                    <span id="sizeModalConfirmTotal">0đ</span>
                </button>
            </div>
        </div>
    </div>
</div>
