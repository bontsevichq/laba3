import java.util.Date;
import java.util.Scanner;

public class Menu {
    private ClothingStorage storage = new ClothingStorage();
    private Scanner scanner = new Scanner(System.in, "Cp866");

    private static final String TXT_FILE = "clothing.txt";
    private static final String LOG_FILE = "error.log";
    private static final String XML_FILE = "clothing.xml";
    private static final String JSON_FILE = "clothing.json";

    public void start() {
        // DataIO.loadTxt(TXT_FILE, LOG_FILE, storage);

        int choice;
        do {
            printMenu();
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1 -> storage.printList();
                case 2 -> {
                    storage.sortByPrice();
                    storage.printList();
                }
                case 3 -> {
                    storage.sortByName();
                    storage.printList();
                }
                case 4 -> addNewItem();
                case 5 -> editItem();
                case 6 -> deleteItem();
                case 7 -> {
                    DataIO.saveTxt(TXT_FILE, storage);
                    System.out.println("Сохранено в " + TXT_FILE);
                }
                case 8 -> {
                    DataIO.loadTxt(TXT_FILE, LOG_FILE, storage);
                    System.out.println("Загружено из " + TXT_FILE);
                }
                case 9 -> {
                    try {
                        DataIO.saveXml(XML_FILE, storage);
                        System.out.println("Сохранено в " + XML_FILE);
                    } catch (Exception e) {
                        System.out.println("Ошибка сохранения XML: " + e.getMessage());
                    }
                }
                case 10 -> {
                    try {
                        DataIO.loadXml(XML_FILE, storage);
                        System.out.println("Загружено из " + XML_FILE);
                    } catch (Exception e) {
                        System.out.println("Ошибка загрузки XML: " + e.getMessage());
                    }
                }
                case 11 -> {
                    DataIO.saveJson(JSON_FILE, storage);
                    System.out.println("Сохранено в " + JSON_FILE);
                }
                case 12 -> {
                    DataIO.loadJson(JSON_FILE, storage);
                    System.out.println("Загружено из " + JSON_FILE);
                }
                case 13 -> {
                    try {
                        System.out.print("Введите пароль: ");
                        String password = scanner.nextLine();
                        String hash = DataIO.hashPasswordMd5(password);
                        System.out.println("MD5-хеш пароля: " + hash);
                    } catch (Exception e) {
                        System.out.println("Ошибка хеширования: " + e.getMessage());
                    }
                }
                case 14 -> {
                    try {
                        System.out.print("Введите текст для шифрования: ");
                        String text = scanner.nextLine();
                        System.out.print("Введите ключ: ");
                        String key = scanner.nextLine();

                        String encrypted = DataIO.encryptData(text, key);
                        System.out.println("Зашифрованные данные: " + encrypted);
                    } catch (Exception e) {
                        System.out.println("Ошибка шифрования: " + e.getMessage());
                    }
                }
                case 15 -> {
                    try {
                        System.out.print("Введите зашифрованный текст: ");
                        String cipherText = scanner.nextLine();
                        System.out.print("Введите ключ: ");
                        String key = scanner.nextLine();

                        String decrypted = DataIO.decryptData(cipherText, key);
                        System.out.println("Расшифрованный текст: " + decrypted);
                    } catch (Exception e) {
                        System.out.println("Ошибка расшифровки: " + e.getMessage());
                    }
                }
                case 16 -> {
                    try {
                        System.out.print("Исходный файл: ");
                        String inFile = scanner.nextLine().trim();
                        System.out.print("Файл для сохранения шифра: ");
                        String outFile = scanner.nextLine().trim();
                        System.out.print("Ключ: ");
                        String key = scanner.nextLine();

                        DataIO.encryptFile(inFile, outFile, key);
                        System.out.println("Зашифровано в " + outFile);
                    } catch (Exception e) {
                        System.out.println("Ошибка шифрования файла: " + e.getMessage());
                    }
                }
                case 17 -> {
                    try {
                        System.out.print("Зашифрованный файл: ");
                        String inFile = scanner.nextLine().trim();
                        System.out.print("Файл для расшифровки: ");
                        String outFile = scanner.nextLine().trim();
                        System.out.print("Ключ: ");
                        String key = scanner.nextLine();

                        DataIO.decryptFile(inFile, outFile, key);
                        System.out.println("Расшифровано в " + outFile);
                    } catch (Exception e) {
                        System.out.println("Ошибка расшифровки файла: " + e.getMessage());
                    }
                }
                case 18 -> {
                    try {
                        System.out.print("Файл для архивации: ");
                        String src = scanner.nextLine().trim();
                        System.out.print("Имя ZIP-архива: ");
                        String zip = scanner.nextLine().trim();

                        DataIO.zipFile(src, zip);
                        System.out.println("Создан архив: " + zip);
                    } catch (Exception e) {
                        System.out.println("Ошибка архивации: " + e.getMessage());
                    }
                }
                case 19 -> {
                    try {
                        System.out.print("ZIP-архив: ");
                        String zip = scanner.nextLine().trim();
                        System.out.print("Файл для распаковки: ");
                        String outFile = scanner.nextLine().trim();

                        DataIO.unzipFile(zip, outFile);
                        System.out.println("Распаковано в файл: " + outFile);
                    } catch (Exception e) {
                        System.out.println("Ошибка распаковки: " + e.getMessage());
                    }
                }
                case 20 -> {
                    try {
                        System.out.print("Файл для упаковки в JAR: ");
                        String src = scanner.nextLine().trim();
                        System.out.print("Имя JAR-файла: ");
                        String jar = scanner.nextLine().trim();

                        DataIO.jarFile(src, jar);
                        System.out.println("Создан JAR-архив: " + jar);
                    } catch (Exception e) {
                        System.out.println("Ошибка создания JAR: " + e.getMessage());
                    }
                }
                case 21 -> {
                    try {
                        System.out.print("JAR-архив: ");
                        String jar = scanner.nextLine().trim();
                        System.out.print("Файл для распаковки: ");
                        String outFile = scanner.nextLine().trim();

                        DataIO.unjarFile(jar, outFile);
                        System.out.println("Распаковано в файл: " + outFile);
                    } catch (Exception e) {
                        System.out.println("Ошибка распаковки JAR: " + e.getMessage());
                    }
                }
                case 0 -> System.out.println("Выход из программы.");
                default -> System.out.println("Неверный выбор. Повторите попытку.");
            }
        } while (choice != 0);
    }

    private void printMenu() {
        System.out.println("\nМеню управления");
        System.out.println("1. Вывести все элементы (итератор)");
        System.out.println("2. Сортировать по цене (лямбда)");
        System.out.println("3. Сортировать по названию (лямбда)");
        System.out.println("4. Добавить объект (CUD)");
        System.out.println("5. Редактировать объект по ID (CUD)");
        System.out.println("6. Удалить объект по ID (CUD)");
        System.out.println("7. Сохранить в TXT");
        System.out.println("8. Загрузить из TXT (с проверкой и логом)");
        System.out.println("9. Сохранить в XML");
        System.out.println("10. Загрузить из XML");
        System.out.println("11. Сохранить в JSON");
        System.out.println("12. Загрузить из JSON");
        System.out.println("13. Хэшировать пароль (MD5)");
        System.out.println("14. Зашифровать текст по ключу");
        System.out.println("15. Расшифровать текст по ключу");
        System.out.println("16. Зашифровать файл по ключу");
        System.out.println("17. Расшифровать файл по ключу");
        System.out.println("18. Создать ZIP-архив");
        System.out.println("19. Распаковать ZIP-архив в файл");
        System.out.println("20. Создать JAR-архив");
        System.out.println("21. Распаковать JAR-архив в файл");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void addNewItem() {
        try {
            System.out.print("Введите тип (OUTER - верхняя / UNDER - белье): ");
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

            if (id.isEmpty() || name.isEmpty() || material.isEmpty() || size <= 0 || price <= 0) {
                System.out.println("Ошибка: ID, название и материал не должны быть пустыми, а размер и цена должны быть больше 0.");
                return;
            }

            if (!"OUTER".equalsIgnoreCase(type) && !"UNDER".equalsIgnoreCase(type)) {
                System.out.println("Ошибка: неизвестный тип одежды: " + type);
                return;
            }

            Date date = new Date();
            ClothingItem item;
            if ("OUTER".equalsIgnoreCase(type)) {
                System.out.print("Есть утеплитель? (true/false): ");
                boolean insulation = Boolean.parseBoolean(scanner.nextLine().trim());
                item = new Outerwear(id, name, size, material, price, date, insulation);
            } else {
                System.out.print("Гипоаллергенно? (true/false): ");
                boolean hypo = Boolean.parseBoolean(scanner.nextLine().trim());
                item = new Underwear(id, name, size, material, price, date, hypo);
            }

            storage.add(item);
            System.out.println("Элемент добавлен");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка при вводе числа: введите корректное значение для размера или цены.");
        } catch (Exception e) {
            System.out.println("Ошибка при вводе данных: " + e.getMessage());
        }
    }

    private void editItem() {
        try {
            System.out.print("Введите ID для редактирования: ");
            String id = scanner.nextLine().trim();
            if (!storage.getMap().containsKey(id)) {
                System.out.println("Элемент с ID " + id + " не найден.");
                return;
            }

            System.out.print("Новое название: ");
            String name = scanner.nextLine().trim();
            System.out.print("Новый размер: ");
            int size = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Новый материал: ");
            String material = scanner.nextLine().trim();
            System.out.print("Новая цена: ");
            double price = Double.parseDouble(scanner.nextLine().trim());

            if (name.isEmpty() || material.isEmpty() || size <= 0 || price <= 0) {
                System.out.println("Ошибка: некорректные поля для обновления.");
                return;
            }

            if (storage.update(id, name, size, material, price)) {
                DataIO.saveTxt(TXT_FILE, storage);
                System.out.println("Элемент обновлен и сохранен в " + TXT_FILE);
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: размер и цена должны быть числами.");
        }
    }

    private void deleteItem() {
        System.out.print("Введите ID для удаления: ");
        String id = scanner.nextLine().trim();
        if (storage.remove(id)) {
            DataIO.saveTxt(TXT_FILE, storage);
            System.out.println("Элемент с ID " + id + " удален и файл обновлен.");
        } else {
            System.out.println("Элемент с ID " + id + " не найден.");
        }
    }

    // private void checkCrypto() {
    //     System.out.print("Введите пароль для MD5: ");
    //     String password = scanner.nextLine();
    //     try {
    //         System.out.println("MD5: " + DataIO.md5(password));
    //     } catch (Exception e) {
    //         System.out.println("Ошибка при вычислении MD5: " + e.getMessage());
    //     }

    //     System.out.print("Введите текст для шифрования: ");
    //     String text = scanner.nextLine();
    //     System.out.print("Введите ключ: ");
    //     String key = scanner.nextLine();

    //     String encrypted = DataIO.xorEncryptDecrypt(text, key);
    //     String decrypted = DataIO.xorDecryptFromBase64(encrypted, key);

    //     System.out.println("Зашифровано (Base64): " + encrypted);
    //     System.out.println("Расшифровано: " + decrypted);
    // }

    // private void makeArchive() {
    //     DataIO.makeZip(ZIP_FILE, TXT_FILE, XML_FILE, JSON_FILE, LOG_FILE);
    //     System.out.println("Архивация выполнена в " + ZIP_FILE);
    // }
}