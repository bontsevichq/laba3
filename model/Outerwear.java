package model;

import java.util.Date;

public class Outerwear extends ClothingItem {
    public Outerwear(
            String id,
            String name,
            int size,
            String material,
            double price,
            Date manufactureDate,
            boolean extra
    ) {
        super(id, name, size, material, price, manufactureDate, extra);
    }

    @Override
    public String getItemType() {
        return "OUTERWEAR";
    }
}
