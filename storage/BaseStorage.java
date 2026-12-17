package storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class BaseStorage<T> {
    protected final List<T> items = new ArrayList<>();

    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Элемент не может быть null");
        }
        items.add(item);
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    public void clear() {
        items.clear();
    }
}

