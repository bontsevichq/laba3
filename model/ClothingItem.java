package model;

import java.util.Date;
import java.util.Objects;

public abstract class ClothingItem {
    private String id;
    private String name;
    private int size;
    private String material;
    private double price;
    private Date manufactureDate;
    private boolean extra;

    protected ClothingItem(
            String id,
            String name,
            int size,
            String material,
            double price,
            Date manufactureDate,
            boolean extra
    ) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.material = material;
        this.price = price;
        this.manufactureDate = manufactureDate != null ? new Date(manufactureDate.getTime()) : new Date();
        this.extra = extra;
    }

    public abstract String getItemType();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Date getManufactureDate() {
        return new Date(manufactureDate.getTime());
    }

    public void setManufactureDate(Date manufactureDate) {
        this.manufactureDate = manufactureDate != null ? new Date(manufactureDate.getTime()) : new Date();
    }

    public boolean isExtra() {
        return extra;
    }

    public boolean getExtra() {
        return extra;
    }

    public void setExtra(boolean extra) {
        this.extra = extra;
    }

  
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClothingItem that)) return false;
        return Objects.equals(id, that.id);
    }

    public int hashCode() {
        return Objects.hash(id);
    }


    public String toString() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yy", java.util.Locale.ROOT);
        return getItemType() + ";"
                + id + ";"
                + name + ";"
                + size + ";"
                + material + ";"
                + price + ";"
                + sdf.format(getManufactureDate()) + ";"
                + extra;
    }

}
