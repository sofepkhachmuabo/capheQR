package entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity đại diện cho bảng NguyenLieu (Nguyên vật liệu pha chế & định mức refill/cảnh báo).
 */
@Entity
@Table(name = "NguyenLieu")
public class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNguyenLieu")
    private int maNguyenLieu;

    @Column(name = "TenNguyenLieu", nullable = false, unique = true, length = 120)
    private String tenNguyenLieu;

    @Column(name = "DonViTinh", nullable = false, length = 30)
    private String donViTinh;

    @Column(name = "TonKhoHienTai", nullable = false)
    private double tonKhoHienTai = 0.0;

    @Column(name = "TonKhoRefill", nullable = false)
    private double tonKhoRefill = 0.0;

    @Column(name = "MucCanhBao", nullable = false)
    private double mucCanhBao = 0.0;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "ConHang";

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NgayCapNhat", nullable = false)
    private Date ngayCapNhat = new Date();

    public Material() {
    }

    public Material(String tenNguyenLieu, String donViTinh, double tonKhoHienTai,
                    double tonKhoRefill, double mucCanhBao, String trangThai) {
        this.tenNguyenLieu = tenNguyenLieu;
        this.donViTinh = donViTinh;
        this.tonKhoHienTai = tonKhoHienTai;
        this.tonKhoRefill = tonKhoRefill;
        this.mucCanhBao = mucCanhBao;
        this.trangThai = trangThai;
        this.ngayCapNhat = new Date();
    }

    public int getMaNguyenLieu() {
        return maNguyenLieu;
    }

    public void setMaNguyenLieu(int maNguyenLieu) {
        this.maNguyenLieu = maNguyenLieu;
    }

    public String getTenNguyenLieu() {
        return tenNguyenLieu;
    }

    public void setTenNguyenLieu(String tenNguyenLieu) {
        this.tenNguyenLieu = tenNguyenLieu;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public double getTonKhoHienTai() {
        return tonKhoHienTai;
    }

    public void setTonKhoHienTai(double tonKhoHienTai) {
        this.tonKhoHienTai = tonKhoHienTai;
    }

    public double getTonKhoRefill() {
        return tonKhoRefill;
    }

    public void setTonKhoRefill(double tonKhoRefill) {
        this.tonKhoRefill = tonKhoRefill;
    }

    public double getMucCanhBao() {
        return mucCanhBao;
    }

    public void setMucCanhBao(double mucCanhBao) {
        this.mucCanhBao = mucCanhBao;
    }

    public String getTrangThai() {
        return trangThai != null ? trangThai.trim() : "ConHang";
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Date getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(Date ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
