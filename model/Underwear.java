package model;

import java.util.Date;

public class Underwear extends ClothingItem {
    public Underwear(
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
        return "UNDERWEAR";
    }
}
