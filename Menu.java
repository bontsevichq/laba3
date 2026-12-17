import io.DataIO;
import model.ClothingItem;
import storage.DataFileAccess;

import java.util.List;
import java.util.Scanner;

public class Menu {
    private final ClothingStorage storage = new ClothingStorage();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        DataFileAccess.getInstance("data/clothing.json");
        while (true) {
            System.out.println("\nМеню");
            System.out.println("1. Добавить изделие (через Builder)");
            System.out.println("2. Показать все изделия");
            System.out.println("3. Сохранить в JSON");
            System.out.println("4. Загрузить из JSON");
            System.out.println("5. Показать путь файла данных (Singleton)");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addItemInteractive();
                    case "2" -> storage.getAll().forEach(System.out::println);
                    case "3" -> {
                        DataIO.saveToJson(storage.getAll(), "data/clothing.json");
                        System.out.println("Сохранено в data/clothing.json");
                    }
                    case "4" -> {
                        List<ClothingItem> loaded = DataIO.loadFromJson("data/clothing.json");
                        storage.clear();
                        loaded.forEach(storage::add);
                        System.out.println("Загружено позиций: " + loaded.size());
                    }
                    case "5" -> System.out.println("Файл: " + DataFileAccess.getInstance().getDataFilePath());
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Неизвестный пункт меню");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void addItemInteractive() {
        System.out.print("Тип (OUTERWEAR / UNDERWEAR): ");
        String type = scanner.nextLine().trim();
        System.out.print("ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Название: ");
        String name = scanner.nextLine().trim();
        System.out.print("Размер: ");
        int size = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Материал: ");
        String material = scanner.nextLine().trim();
        System.out.print("Цена: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Доп. признак (true/false): ");
        boolean extra = Boolean.parseBoolean(scanner.nextLine().trim());

        ClothingItem item = DataIO.buildItem(
                type, id, name, size, material, price, System.currentTimeMillis(), extra
        );
        storage.add(item);
        System.out.println("Добавлено: " + item);
    }
}
