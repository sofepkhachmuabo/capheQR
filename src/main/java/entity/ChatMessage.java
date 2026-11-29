package entity;

import java.io.Serializable;
import java.util.Date;

/**
 * Đối tượng đại diện cho bảng TinNhanChat (Tin nhắn trong phiên trò chuyện).
 */
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private int maTinNhan;
    private int maPhien;
    private String nguoiGui; // "KHACH" hoặc "NHANVIEN"
    private Integer maNguoiDung;
    private String tenNguoiGui;
    private String tenMonLienQuan;
    private String noiDung;
    private boolean daDoc;
    private Date thoiGianGui;

    // Thông tin bổ sung dùng cho polling thông báo phía Nhân viên/Admin
    private String tenBan;
    private String tenKhachHang;

    public int getMaTinNhan() {
        return maTinNhan;
    }

    public void setMaTinNhan(int maTinNhan) {
        this.maTinNhan = maTinNhan;
    }

    public int getMaPhien() {
        return maPhien;
    }

    public void setMaPhien(int maPhien) {
        this.maPhien = maPhien;
    }

    public String getNguoiGui() {
        return nguoiGui;
    }

    public void setNguoiGui(String nguoiGui) {
        this.nguoiGui = nguoiGui;
    }

    public Integer getMaNguoiDung() {
        return maNguoiDung;
    }

    public void setMaNguoiDung(Integer maNguoiDung) {
        this.maNguoiDung = maNguoiDung;
    }

    public String getTenNguoiGui() {
        return tenNguoiGui;
    }

    public void setTenNguoiGui(String tenNguoiGui) {
        this.tenNguoiGui = tenNguoiGui;
    }

    public String getTenMonLienQuan() {
        return tenMonLienQuan;
    }

    public void setTenMonLienQuan(String tenMonLienQuan) {
        this.tenMonLienQuan = tenMonLienQuan;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public boolean isDaDoc() {
        return daDoc;
    }

    public void setDaDoc(boolean daDoc) {
        this.daDoc = daDoc;
    }

    public Date getThoiGianGui() {
        return thoiGianGui;
    }

    public void setThoiGianGui(Date thoiGianGui) {
        this.thoiGianGui = thoiGianGui;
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
}
