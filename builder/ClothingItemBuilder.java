package builder;

import model.ClothingItem;
import java.util.Date;

public abstract class ClothingItemBuilder {
    protected String id;
    protected String name;
    protected int size;
    protected String material;
    protected double price;
    protected Date manufactureDate;
    protected boolean extra;

    public abstract void reset();
    public abstract ClothingItemBuilder setId(String id);
    public abstract ClothingItemBuilder setName(String name);
    public abstract ClothingItemBuilder setSize(int size);
    public abstract ClothingItemBuilder setMaterial(String material);
    public abstract ClothingItemBuilder setPrice(double price);
    public abstract ClothingItemBuilder setManufactureDate(Date manufactureDate);
    public abstract ClothingItemBuilder setExtra(boolean extra);
    public abstract ClothingItem build();

    protected void validateBeforeBuild() {
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("ID изделия не может быть пустым");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("Название изделия не может быть пустым");
        }
        if (price < 0) {
            throw new IllegalStateException("Цена изделия не может быть отрицательной");
        }
    }
}
