import java.util.Date;


public class Outerwear extends ClothingItem {
    private boolean hasInsulation;

    public Outerwear(String id, String name, int size, String material, double price, Date manufactureDate, boolean hasInsulation) {
        super(id, name, size, material, price, manufactureDate);
        this.hasInsulation = hasInsulation;
    }

    public boolean isHasInsulation() { return hasInsulation; }
    public void setHasInsulation(boolean hasInsulation) { this.hasInsulation = hasInsulation; }

    public String getType() { return "OUTER"; }
    public boolean getExtra() { return hasInsulation; }

    public String toString() {
        return super.toString() + ", утеплитель: " + (hasInsulation ? "Да" : "Нет");
    }
}