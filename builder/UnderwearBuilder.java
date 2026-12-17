package builder;

import model.ClothingItem;
import model.Underwear;
import java.util.Date;

public class UnderwearBuilder extends ClothingItemBuilder {

    public UnderwearBuilder() {
        reset();
    }

    @Override
    public void reset() {
        this.id = "";
        this.name = "";
        this.size = 0;
        this.material = "";
        this.price = 0.0;
        this.manufactureDate = new Date();
        this.extra = false;
    }

    public ClothingItemBuilder setId(String id) {
        this.id = id;
        return this;
    }

    public ClothingItemBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public ClothingItemBuilder setSize(int size) {
        this.size = size;
        return this;
    }

    public ClothingItemBuilder setMaterial(String material) {
        this.material = material;
        return this;
    }

    public ClothingItemBuilder setPrice(double price) {
        this.price = price;
        return this;
    }

    public ClothingItemBuilder setManufactureDate(Date manufactureDate) {
        this.manufactureDate = manufactureDate;
        return this;
    }

    public ClothingItemBuilder setExtra(boolean extra) {
        this.extra = extra;
        return this;
    }

    public ClothingItem build() {
        validateBeforeBuild();
        ClothingItem item = new Underwear(id, name, size, material, price, manufactureDate, extra);
        reset();
        return item;
    }
}

