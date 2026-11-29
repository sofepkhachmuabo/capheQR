package entity;

import java.io.Serializable;
import java.util.Date;

/**
 * Đối tượng đại diện cho bảng PhienChat (Phiên trò chuyện giữa Khách hàng và Nhân viên).
 */
public class ChatSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private int maPhien;
    private String maTokenPhien;
    private Integer maBan;
    private String tenBan;
    private String tenKhachHang;
    private String soDienThoai;
    private String trangThai = "DangMo";
    private Integer maNhanVienPhuTrach;
    private String tenNhanVienPhuTrach;
    private String tinNhanCuoi;
    private int chuaDocNhanVien;
    private int chuaDocKhach;
    private boolean daGuiNhacDoi;
    private boolean khachCu;
    private int soDonCu;
    private int diemTichLuy;
    private Date ngayTao;
    private Date capNhatLuc;

    public int getMaPhien() {
        return maPhien;
    }

    public void setMaPhien(int maPhien) {
        this.maPhien = maPhien;
    }

    public String getMaTokenPhien() {
        return maTokenPhien;
    }

    public void setMaTokenPhien(String maTokenPhien) {
        this.maTokenPhien = maTokenPhien;
    }

    public Integer getMaBan() {
        return maBan;
    }

    public void setMaBan(Integer maBan) {
        this.maBan = maBan;
    }

    public String getTenBan() {
        return tenBan;
    }

    public void setTenBan(String tenBan) {
        this.tenBan = tenBan;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Integer getMaNhanVienPhuTrach() {
        return maNhanVienPhuTrach;
    }

    public void setMaNhanVienPhuTrach(Integer maNhanVienPhuTrach) {
        this.maNhanVienPhuTrach = maNhanVienPhuTrach;
    }

    public String getTenNhanVienPhuTrach() {
        return tenNhanVienPhuTrach;
    }

    public void setTenNhanVienPhuTrach(String tenNhanVienPhuTrach) {
        this.tenNhanVienPhuTrach = tenNhanVienPhuTrach;
    }

    public String getTinNhanCuoi() {
        return tinNhanCuoi;
    }

    public void setTinNhanCuoi(String tinNhanCuoi) {
        this.tinNhanCuoi = tinNhanCuoi;
    }

    public int getChuaDocNhanVien() {
        return chuaDocNhanVien;
    }

    public void setChuaDocNhanVien(int chuaDocNhanVien) {
        this.chuaDocNhanVien = chuaDocNhanVien;
    }

    public int getChuaDocKhach() {
        return chuaDocKhach;
    }

    public void setChuaDocKhach(int chuaDocKhach) {
        this.chuaDocKhach = chuaDocKhach;
    }

    public boolean isDaGuiNhacDoi() {
        return daGuiNhacDoi;
    }

    public void setDaGuiNhacDoi(boolean daGuiNhacDoi) {
        this.daGuiNhacDoi = daGuiNhacDoi;
    }

    public boolean isKhachCu() {
        return khachCu;
    }

    public void setKhachCu(boolean khachCu) {
        this.khachCu = khachCu;
    }

    public int getSoDonCu() {
        return soDonCu;
    }

    public void setSoDonCu(int soDonCu) {
        this.soDonCu = soDonCu;
    }

    public int getDiemTichLuy() {
        return diemTichLuy;
    }

    public void setDiemTichLuy(int diemTichLuy) {
        this.diemTichLuy = diemTichLuy;
    }

    public Date getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Date ngayTao) {
        this.ngayTao = ngayTao;
    }

    public Date getCapNhatLuc() {
        return capNhatLuc;
    }

    public void setCapNhatLuc(Date capNhatLuc) {
        this.capNhatLuc = capNhatLuc;
    }

    public String getChannelType() {
        return (maBan != null && maBan > 0) ? "TaiBan" : "Online";
    }

    /**
     * Nhãn hiển thị gọn cho nhân viên (VD: "Nguyễn Thị Mai (Bàn 5)" hoặc "Khách Online").
     */
    public String getDisplayLabel() {
        boolean hasName = tenKhachHang != null && !tenKhachHang.trim().isEmpty();
        boolean hasTable = tenBan != null && !tenBan.trim().isEmpty();
        if (hasName && hasTable) {
            return tenKhachHang.trim() + " (" + tenBan.trim() + ")";
        }
        if (hasName) {
            return tenKhachHang.trim();
        }
        if (hasTable) {
            return "Khách " + tenBan.trim();
        }
        return "Khách Online #" + maPhien;
    }
}
