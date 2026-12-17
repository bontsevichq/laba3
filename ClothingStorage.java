import model.ClothingItem;
import storage.BaseStorage;

public class ClothingStorage extends BaseStorage<ClothingItem> {
    public boolean removeById(String id) {
        return items.removeIf(item -> item.getId().equals(id));
    }
}
