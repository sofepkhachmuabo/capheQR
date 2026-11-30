package entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity đại diện cho bảng CauHinhMua (Cấu hình mục Nước Theo Mùa / Sự Kiện hiển thị trên Menu).
 */
@Entity
@Table(name = "CauHinhMua")
public class SeasonalConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ACTIVE_KEY = "ACTIVE_SEASON";

    @Id
    @Column(name = "MaCauHinh", length = 30)
    private String maCauHinh = ACTIVE_KEY;

    @Column(name = "TieuDeSuKien", nullable = false, length = 120)
    private String tieuDeSuKien = "Nước Ngon Theo Mùa & Sự Kiện";

    @Column(name = "MoTaSuKien", length = 255)
    private String moTaSuKien;

    @Column(name = "DangBat", nullable = false)
    private boolean dangBat = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NgayCapNhat", nullable = false)
    private Date ngayCapNhat = new Date();

    public SeasonalConfig() {
    }

    public SeasonalConfig(String maCauHinh, String tieuDeSuKien, String moTaSuKien, boolean dangBat) {
        this.maCauHinh = maCauHinh;
        this.tieuDeSuKien = tieuDeSuKien;
        this.moTaSuKien = moTaSuKien;
        this.dangBat = dangBat;
        this.ngayCapNhat = new Date();
    }

    public String getMaCauHinh() {
        return maCauHinh;
    }

    public void setMaCauHinh(String maCauHinh) {
        this.maCauHinh = maCauHinh;
    }

    public String getTieuDeSuKien() {
        return tieuDeSuKien;
    }

    public void setTieuDeSuKien(String tieuDeSuKien) {
        this.tieuDeSuKien = tieuDeSuKien;
    }

    public String getMoTaSuKien() {
        return moTaSuKien;
    }

    public void setMoTaSuKien(String moTaSuKien) {
        this.moTaSuKien = moTaSuKien;
    }

    public boolean isDangBat() {
        return dangBat;
    }

    public void setDangBat(boolean dangBat) {
        this.dangBat = dangBat;
    }

    public Date getNgayCapNhat() {
        return ngayCapNhat;
    }

    public void setNgayCapNhat(Date ngayCapNhat) {
        this.ngayCapNhat = ngayCapNhat;
    }
}
