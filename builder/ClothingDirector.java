package builder;

import model.ClothingItem;
import java.util.Date;

public class ClothingDirector {
    private ClothingItemBuilder builder;

    public ClothingDirector(ClothingItemBuilder builder) {
        this.builder = builder;
    }

    public void changeBuilder(ClothingItemBuilder builder) {
        this.builder = builder;
    }

    public ClothingItem makeItem(
            String id,
            String name,
            int size,
            String material,
            double price,
            Date manufactureDate,
            boolean extra
    ) {
        if (builder == null) {
            throw new IllegalStateException("Строитель не задан");
        }
        builder.reset();
        return builder
                .registerOrder(id, name)
                .cutAndSelectMaterial(material, size)
                .setPriceAndManufactureDate(price, manufactureDate)
                .applyFinishingTouch(extra)
                .buildProduct();
    }

    public ClothingItem makeStandardItem(String id, String name, double price) {
        return makeItem(id, name, 44, null, price, new Date(), false);
    }
}
