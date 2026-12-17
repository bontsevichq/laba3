package builder;

import model.ClothingItem;
import model.Underwear;
import java.util.Date;

public class UnderwearBuilder extends ClothingItemBuilder {

    public UnderwearBuilder() {
        reset();
    }

    public void reset() {
        this.id = "";
        this.name = "";
        this.size = 0;
        this.material = "";
        this.price = 0.0;
        this.manufactureDate = new Date();
        this.extra = false;
    }

    
    public ClothingItemBuilder registerOrder(String id, String name) {
        this.id = id;
        this.name = name;
        return this;
    }

    
    public ClothingItemBuilder cutAndSelectMaterial(String material, int size) {
        this.material = material;
        this.size = size;
        return this;
    }

    
    public ClothingItemBuilder setPriceAndManufactureDate(double price, Date manufactureDate) {
        this.price = price;
        this.manufactureDate = manufactureDate != null ? new Date(manufactureDate.getTime()) : new Date();
        return this;
    }

    
    public ClothingItemBuilder applyFinishingTouch(boolean extra) {
        this.extra = extra;
        return this;
    }

    
    public ClothingItem buildProduct() {
        validateBeforeBuild();
        ClothingItem product = new Underwear(id, name, size, material, price, manufactureDate, extra);
        reset();
        return product;
    }
}
