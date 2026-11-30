package entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.io.Serializable;

/**
 * Entity đại diện cho bảng CongThucMon (Định lượng công thức nước cho 1 ly).
 */
@Entity
@Table(name = "CongThucMon", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"MaSanPham", "MaNguyenLieu"})
})
public class ProductRecipe implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCongThuc")
    private int maCongThuc;

    @ManyToOne
    @JoinColumn(name = "MaSanPham", nullable = false)
    private Drink drink;

    @ManyToOne
    @JoinColumn(name = "MaNguyenLieu", nullable = false)
    private Material material;

    @Column(name = "DinhLuong", nullable = false)
    private double dinhLuong;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    public ProductRecipe() {
    }

    public ProductRecipe(Drink drink, Material material, double dinhLuong, String ghiChu) {
        this.drink = drink;
        this.material = material;
        this.dinhLuong = dinhLuong;
        this.ghiChu = ghiChu;
    }

    public int getMaCongThuc() {
        return maCongThuc;
    }

    public void setMaCongThuc(int maCongThuc) {
        this.maCongThuc = maCongThuc;
    }

    public Drink getDrink() {
        return drink;
    }

    public void setDrink(Drink drink) {
        this.drink = drink;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public double getDinhLuong() {
        return dinhLuong;
    }

    public void setDinhLuong(double dinhLuong) {
        this.dinhLuong = dinhLuong;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
