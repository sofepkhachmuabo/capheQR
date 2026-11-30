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
 * Entity đại diện cho bảng ComboChiTiet (Các món thành phần bên trong một Combo đồ uống).
 */
@Entity
@Table(name = "ComboChiTiet", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"MaCombo", "MaMonThanhPhan"})
})
public class ComboItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaComboChiTiet")
    private int maComboChiTiet;

    @ManyToOne
    @JoinColumn(name = "MaCombo", nullable = false)
    private Drink comboDrink;

    @ManyToOne
    @JoinColumn(name = "MaMonThanhPhan", nullable = false)
    private Drink childDrink;

    @Column(name = "SoLuong", nullable = false)
    private int soLuong = 1;

    public ComboItem() {
    }

    public ComboItem(Drink comboDrink, Drink childDrink, int soLuong) {
        this.comboDrink = comboDrink;
        this.childDrink = childDrink;
        this.soLuong = soLuong;
    }

    public int getMaComboChiTiet() {
        return maComboChiTiet;
    }

    public void setMaComboChiTiet(int maComboChiTiet) {
        this.maComboChiTiet = maComboChiTiet;
    }

    public Drink getComboDrink() {
        return comboDrink;
    }

    public void setComboDrink(Drink comboDrink) {
        this.comboDrink = comboDrink;
    }

    public Drink getChildDrink() {
        return childDrink;
    }

    public void setChildDrink(Drink childDrink) {
        this.childDrink = childDrink;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }
}
