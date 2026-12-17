import java.util.List;
import java.util.Map;

public abstract class BaseStorage {
    public abstract void add(ClothingItem item);
    public abstract boolean update(String id, String name, int size, String material, double price);
    public abstract boolean remove(String id);
    public abstract List<ClothingItem> getList();
    public abstract Map<String, ClothingItem> getMap();
}