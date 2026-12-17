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
    public abstract ClothingItemBuilder registerOrder(String id, String name);
    public abstract ClothingItemBuilder cutAndSelectMaterial(String material, int size);
    public abstract ClothingItemBuilder setPriceAndManufactureDate(double price, Date manufactureDate);
    public abstract ClothingItemBuilder applyFinishingTouch(boolean extra);
    public abstract ClothingItem buildProduct();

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
