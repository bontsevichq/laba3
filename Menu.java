import io.DataIO;
import model.ClothingItem;
import storage.DataFileAccess;

import java.util.List;
import java.util.Scanner;

public class Menu {
    private static final String DEFAULT_JSON = "data/clothing.json";
    private static final String DEFAULT_XML = "data/clothing.xml";
    private static final String DEFAULT_TXT = "data/clothing.txt";
    private static final String DEFAULT_ENCRYPTED = "data/shifr.txt";
    private static final String DEFAULT_DECRYPTED = "data/decrypted.txt";
    private static final String DEFAULT_ZIP = "data/clothing.zip";
    private static final String DEFAULT_UNZIPPED = "data/unzipped_clothing.json";
    private static final String DEFAULT_JAR = "data/clothing.jar";
    private static final String DEFAULT_UNJARRED = "data/unjarred_clothing.json";

    private final ClothingStorage storage = new ClothingStorage();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        DataFileAccess.getInstance(DEFAULT_JSON);

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addItem();
                    case "2" -> showAllItems();
                    case "3" -> removeItemById();
                    case "4" -> saveJson();
                    case "5" -> loadJson();
                    case "6" -> saveXml();
                    case "7" -> loadXml();
                    case "8" -> saveTxt();
                    case "9" -> loadTxt();
                    case "10" -> hashPassword();
                    case "11" -> encryptOrDecryptFile();
                    case "12" -> archiveOrExtractZip();
                    case "13" -> archiveOrExtractJar();
                    case "0" -> {
                        System.out.println("Выход из программы.");
                        return;
                    }
                    default -> System.out.println("Выберите пункт от 0 до 13.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        DataFileAccess access = DataFileAccess.getInstance();
        System.out.println("\n=== Учёт изделий одежды (текущий файл: " + access.getDataFilePath() + ") ===");
        System.out.println("1. Добавить изделие (через Builder)");
        System.out.println("2. Показать все изделия");
        System.out.println("3. Удалить изделие по ID");
        System.out.println("4. Сохранить в JSON");
        System.out.println("5. Загрузить из JSON");
        System.out.println("6. Сохранить в XML");
        System.out.println("7. Загрузить из XML");
        System.out.println("8. Сохранить в TXT");
        System.out.println("9. Загрузить из TXT");
        System.out.println("10. Получить MD5-хеш пароля");
        System.out.println("11. Зашифровать / расшифровать файл");
        System.out.println("12. Упаковать / распаковать ZIP-архив");
        System.out.println("13. Упаковать / распаковать JAR-архив");
        System.out.println("0. Выход");
        System.out.print("Выбор: ");
    }

    private void addItem() {
        System.out.print("Тип (OUTERWEAR / UNDERWEAR): ");
        String type = scanner.nextLine().trim();

        System.out.print("ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Название: ");
        String name = scanner.nextLine().trim();

        System.out.print("Размер (целое число): ");
        int size = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Материал: ");
        String material = scanner.nextLine().trim();

        System.out.print("Цена: ");
        double price = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));

        System.out.print("Доп. признак extra (true / false): ");
        boolean extra = Boolean.parseBoolean(scanner.nextLine().trim());

        ClothingItem item = DataIO.buildItem(
                type, id, name, size, material, price, System.currentTimeMillis(), extra
        );
        storage.add(item);
        System.out.println("Изделие добавлено: " + item);
    }

    private void showAllItems() {
        List<ClothingItem> items = storage.getAll();
        if (items.isEmpty()) {
            System.out.println("Список изделий пуст.");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }
    }

    private void removeItemById() {
        System.out.print("Введите ID для удаления: ");
        String id = scanner.nextLine().trim();
        boolean removed = storage.removeById(id);
        System.out.println(removed ? "Удалено." : "Изделие с таким ID не найдено.");
    }

        private void saveJson() throws Exception {
        String path = askPathOrDefault("Путь к JSON", DEFAULT_JSON);
        DataFileAccess.getInstance().setDataFilePath(path);
        DataIO.saveToJson(storage.getAll(), path);
        System.out.println("Сохранено в " + path);
    }

    private void loadJson() throws Exception {
        String path = askPathOrDefault("Путь к JSON", DEFAULT_JSON);
        DataFileAccess.getInstance().setDataFilePath(path);
        List<ClothingItem> loaded = DataIO.loadFromJson(path);
        replaceStorage(loaded);
        System.out.println("Загружено из JSON: " + loaded.size());
    }

    private void saveXml() throws Exception {
        String path = askPathOrDefault("Путь к XML", DEFAULT_XML);
        DataFileAccess.getInstance().setDataFilePath(path);
        DataIO.saveToXml(storage.getAll(), path);
        System.out.println("Сохранено в " + path);
    }

    private void loadXml() throws Exception {
        String path = askPathOrDefault("Путь к XML", DEFAULT_XML);
        DataFileAccess.getInstance().setDataFilePath(path);
        List<ClothingItem> loaded = DataIO.loadFromXml(path);
        replaceStorage(loaded);
        System.out.println("Загружено из XML: " + loaded.size());
    }

    private void saveTxt() throws Exception {
        String path = askPathOrDefault("Путь к TXT", DEFAULT_TXT);
        DataFileAccess.getInstance().setDataFilePath(path);
        DataIO.saveToTxt(storage.getAll(), path);
        System.out.println("Сохранено в " + path);
    }

    private void loadTxt() throws Exception {
        String path = askPathOrDefault("Путь к TXT", DEFAULT_TXT);
        DataFileAccess.getInstance().setDataFilePath(path);
        List<ClothingItem> loaded = DataIO.loadFromTxt(path);
        replaceStorage(loaded);
        System.out.println("Загружено из TXT: " + loaded.size());
    }

    private void hashPassword() throws Exception {
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();
        System.out.println("MD5: " + DataIO.hashPasswordMd5(password));
    }

    private void encryptOrDecryptFile() throws Exception {
        System.out.print("Действие (1 - зашифровать, 2 - расшифровать): ");
        String mode = scanner.nextLine().trim();
        System.out.print("Ключ: ");
        String key = scanner.nextLine();

        if ("1".equals(mode)) {
            String src = askPathOrDefault("Исходный файл", DEFAULT_TXT);
            String dst = askPathOrDefault("Файл шифра", DEFAULT_ENCRYPTED);
            DataFileAccess.getInstance().setDataFilePath(dst);
            DataIO.encryptFile(src, dst, key);
            System.out.println("Файл зашифрован в " + dst);
        } else if ("2".equals(mode)) {
            String src = askPathOrDefault("Файл шифра", DEFAULT_ENCRYPTED);
            String dst = askPathOrDefault("Файл результата", DEFAULT_DECRYPTED);
            DataFileAccess.getInstance().setDataFilePath(dst);
            DataIO.decryptFile(src, dst, key);
            System.out.println("Файл расшифрован в " + dst);
        } else {
            System.out.println("Неверный режим.");
        }
    }

    private void archiveOrExtractZip() throws Exception {
        System.out.print("Действие (1 - упаковать в ZIP, 2 - распаковать из ZIP): ");
        String mode = scanner.nextLine().trim();

        if ("1".equals(mode)) {
            String src = askPathOrDefault("Файл для упаковки", DEFAULT_JSON);
            String zip = askPathOrDefault("ZIP-архив", DEFAULT_ZIP);
            DataFileAccess.getInstance().setDataFilePath(zip);
            DataIO.zipFile(src, zip);
            System.out.println("Упаковано в " + zip);
        } else if ("2".equals(mode)) {
            String zip = askPathOrDefault("ZIP-архив", DEFAULT_ZIP);
            String out = askPathOrDefault("Куда распаковать", DEFAULT_UNZIPPED);
            DataFileAccess.getInstance().setDataFilePath(out);
            DataIO.unzipFile(zip, out);
            System.out.println("Распаковано в " + out);
        } else {
            System.out.println("Неверный режим.");
        }
    }

    private void archiveOrExtractJar() throws Exception {
        System.out.print("Действие (1 - упаковать в JAR, 2 - распаковать из JAR): ");
        String mode = scanner.nextLine().trim();

        if ("1".equals(mode)) {
            String src = askPathOrDefault("Файл для упаковки", DEFAULT_JSON);
            String jar = askPathOrDefault("JAR-архив", DEFAULT_JAR);
            DataFileAccess.getInstance().setDataFilePath(jar);
            DataIO.jarFile(src, jar);
            System.out.println("Упаковано в " + jar);
        } else if ("2".equals(mode)) {
            String jar = askPathOrDefault("JAR-архив", DEFAULT_JAR);
            String out = askPathOrDefault("Куда распаковать", DEFAULT_UNJARRED);
            DataFileAccess.getInstance().setDataFilePath(out);
            DataIO.unjarFile(jar, out);
            System.out.println("Распаковано в " + out);
        } else {
            System.out.println("Неверный режим.");
        }
    }

    private String askPathOrDefault(String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private void replaceStorage(List<ClothingItem> items) {
        storage.clear();
        items.forEach(storage::add);
    }
}
