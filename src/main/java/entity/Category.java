package entity;

import jakarta.persistence.*;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.List;

/**
 * Entity đại diện cho bảng DanhMuc (Danh mục đồ uống).
 */
@Entity
@Table(name = "DanhMuc") 
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDanhMuc")
    private int maDanhMuc;

    @Column(name = "TenDanhMuc", nullable = false, length = 100)
    private String tenDanhMuc;

    @Column(name = "MoTa", length = 255)
    private String moTa;

    @Column(name = "LoaiDanhMuc", nullable = false, length = 30)
    private String loaiDanhMuc = "Thuong"; // Thuong, Combo, TheoMua

    @Column(name = "ThuTu", nullable = false)
    private int thuTu = 0;

    // Quan hệ 1-N: Một danh mục có nhiều sản phẩm
    @OneToMany(mappedBy = "category", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private List<Drink> drinks;

    public Category() {
    }

    public Category(int maDanhMuc) {
        this.maDanhMuc = maDanhMuc;
    }

    public Category(String tenDanhMuc, String moTa) {
        this.tenDanhMuc = tenDanhMuc;
        this.moTa = moTa;
    }

    public Category(String tenDanhMuc, String moTa, String loaiDanhMuc, int thuTu) {
        this.tenDanhMuc = tenDanhMuc;
        this.moTa = moTa;
        this.loaiDanhMuc = loaiDanhMuc != null ? loaiDanhMuc : "Thuong";
        this.thuTu = thuTu;
    }

    // Getters and Setters
    public int getMaDanhMuc() {
        return maDanhMuc;
    }

    public void setMaDanhMuc(int maDanhMuc) {
        this.maDanhMuc = maDanhMuc;
    }

    public String getTenDanhMuc() {
        return tenDanhMuc;
    }

    public void setTenDanhMuc(String tenDanhMuc) {
        this.tenDanhMuc = tenDanhMuc;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getLoaiDanhMuc() {
        return loaiDanhMuc != null ? loaiDanhMuc.trim() : "Thuong";
    }

    public void setLoaiDanhMuc(String loaiDanhMuc) {
        this.loaiDanhMuc = loaiDanhMuc;
    }

    public int getThuTu() {
        return thuTu;
    }

    public void setThuTu(int thuTu) {
        this.thuTu = thuTu;
    }

    public List<Drink> getDrinks() {
        return drinks;
    }

    public void setDrinks(List<Drink> drinks) {
        this.drinks = drinks;
    }
}
