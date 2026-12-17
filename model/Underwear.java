import java.util.Date;

public class Underwear extends ClothingItem {
    private boolean isHypoallergenic;

    public Underwear(String id, String name, int size, String material, double price, Date manufactureDate, boolean isHypoallergenic) {
        super(id, name, size, material, price, manufactureDate);
        this.isHypoallergenic = isHypoallergenic;
    }

    public boolean isHypoallergenic() { return isHypoallergenic; }
    public void setHypoallergenic(boolean hypoallergenic) { this.isHypoallergenic = hypoallergenic; }

    public String getType() { return "UNDER"; }
    public boolean getExtra() { return isHypoallergenic; }

    public String toString() {
        return super.toString() + ", гипоаллергенно: " + (isHypoallergenic ? "да" : "нет");
    }
}