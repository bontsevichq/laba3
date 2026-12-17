import java.util.*;

public class ClothingStorage extends BaseStorage {
    private List<ClothingItem> list = new ArrayList<>();
    private Map<String, ClothingItem> map = new TreeMap<>();

    public void add(ClothingItem item) {
        list.add(item);
        map.put(item.getId(), item);
    }

    public boolean update(String id, String name, int size, String material, double price) {
        ClothingItem item = map.get(id);
        if (item == null) return false;
        item.setName(name);
        item.setSize(size);
        item.setMaterial(material);
        item.setPrice(price);
        return true;
    }

    public boolean remove(String id) {
        boolean ok = list.removeIf(x -> x.getId().equals(id));
        map.remove(id);
        return ok;
    }

    public List<ClothingItem> getList() { return list; }
    public Map<String, ClothingItem> getMap() { return map; }

    public void printList() {
        Iterator<ClothingItem> it = list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    public void sortByPrice() {
        Collections.sort(list, (a, b) -> Double.compare(a.getPrice(), b.getPrice()));
    }

    public void sortByName() {
        Collections.sort(list, (a, b) -> a.getName().compareTo(b.getName()));
    }
}