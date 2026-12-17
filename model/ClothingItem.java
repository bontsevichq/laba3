import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class ClothingItem {
    private String id;
    private String name;
    private int size;
    private String material;
    private double price;
    private Date manufactureDate;
    
    public static final SimpleDateFormat SDF = new SimpleDateFormat("dd-MM-yyyy");

    public ClothingItem(String id, String name, int size, String material, double price, Date manufactureDate) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.material = material;
        this.price = price;
        this.manufactureDate = manufactureDate;
    }

    public abstract String getType();
    public abstract boolean getExtra();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Date getManufactureDate() { return manufactureDate; }
    public void setManufactureDate(Date manufactureDate) { this.manufactureDate = manufactureDate; }

    public String toString() {
        return String.format("ID: %-3s, Название: %-10s, Размер: %-2d, Материал: %-10s, Цена: %8.2f руб., Дата: %s", id, name, size, material, price, SDF.format(manufactureDate));
    }
}