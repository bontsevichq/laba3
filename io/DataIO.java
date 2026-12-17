import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.zip.ZipInputStream;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Paths;
import java.util.jar.Attributes;

public class DataIO {
    public static Date parseStrictDate(String rawDate) throws ParseException {
        if (rawDate == null) {
            throw new ParseException("Дата не задана", 0);
        }
        String trimmed = rawDate.trim();
        if (!trimmed.matches("\\d{2}-\\d{2}-\\d{4}")) {
            throw new ParseException("Неверный формат даты (ожидается dd-MM-yyyy): " + trimmed, 0);
        }

        SimpleDateFormat sdf = new SimpleDateFormat(ClothingItem.SDF.toPattern());
        sdf.setLenient(false);
        Date parsed = sdf.parse(trimmed);
        return parsed;
    }

    public static void loadTxt(String file, String logFile, BaseStorage storage) {
        storage.getList().clear();
        storage.getMap().clear();
        int lineNum = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file));
             PrintWriter log = new PrintWriter(new FileWriter(logFile, true))) {

            String line;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] p = line.split(",");
                    if (p.length < 8) throw new IllegalArgumentException("Мало полей");

                    String type = p[0].trim();
                    String id = p[1].trim();
                    if (!id.matches("\\d+")) {
                        throw new IllegalArgumentException("ID должен содержать только цифры: " + id);
                    }
                    String name = p[2].trim();
                    int size = Integer.parseInt(p[3].trim());
                    String material = p[4].trim();
                    double price = Double.parseDouble(p[5].trim());
                    Date date = parseStrictDate(p[6].trim());
                    boolean extra = parseStrictBoolean(p[7].trim());

                    if (id.isEmpty() || name.isEmpty() || material.isEmpty() || size <= 0 || price <= 0) {
                        throw new IllegalArgumentException("Некорректные значения");
                    }

                    ClothingItem item = createItem(type, id, name, size, material, price, date, extra);
                    storage.add(item);
                } catch (Exception e) {
                    String err = "Строка " + lineNum + " [" + line + "] " + e.getMessage();
                    System.out.println("Ошибка: " + err);
                    log.println(err);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка файла: " + e.getMessage());
        }
    }

    public static void saveTxt(String file, BaseStorage storage) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (ClothingItem item : storage.getList()) {
                pw.println(item.getType() + "," + item.getId() + "," + item.getName() + "," +
                        item.getSize() + "," + item.getMaterial() + "," + item.getPrice() + "," +
                        ClothingItem.SDF.format(item.getManufactureDate()) + "," + item.getExtra());
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи TXT: " + e.getMessage());
        }
    }

    private static void addTag(Document doc, Element parent, String tag, String text) {
        Element child = doc.createElement(tag);
        child.appendChild(doc.createTextNode(text));
        parent.appendChild(child);
    }

    private static String tagText(Element parent, String tag) {
        return parent.getElementsByTagName(tag).item(0).getTextContent().trim();
    }

    public static void saveXml(String file, BaseStorage storage) throws Exception {
    Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
    Element root = doc.createElement("items");
    doc.appendChild(root);

    for (ClothingItem item : storage.getList()) {
        Element el = doc.createElement("item");
        el.setAttribute("id", item.getId());
        root.appendChild(el);

        addTag(doc, el, "type", item.getType());
        addTag(doc, el, "name", item.getName());
        addTag(doc, el, "size", String.valueOf(item.getSize()));
        addTag(doc, el, "material", item.getMaterial());
        addTag(doc, el, "price", String.valueOf(item.getPrice()));
        addTag(doc, el, "date", ClothingItem.SDF.format(item.getManufactureDate()));
        addTag(doc, el, "extra", String.valueOf(item.getExtra()));
    }

    Transformer tr = TransformerFactory.newInstance().newTransformer();
    tr.setOutputProperty(OutputKeys.INDENT, "yes");
    tr.transform(new DOMSource(doc), new StreamResult(new File(file)));
    }

    public static void loadXml(String file, BaseStorage storage) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(file));
        NodeList list = doc.getElementsByTagName("item");

        storage.getList().clear();
        storage.getMap().clear();

        for (int i = 0; i < list.getLength(); i++) {
            Element el = (Element) list.item(i);
            String id = el.getAttribute("id");
            String type = tagText(el, "type");
            String name = tagText(el, "name");
            int size = Integer.parseInt(tagText(el, "size"));
            String material = tagText(el, "material");
            double price = Double.parseDouble(tagText(el, "price"));
            Date date = parseStrictDate(tagText(el, "date"));
            boolean extra = parseStrictBoolean(tagText(el, "extra"));

            storage.add(createItem(type, id, name, size, material, price, date, extra));
        }
    }

    public static void saveJson(String file, BaseStorage storage) {
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            JSONArray array = new JSONArray();
    
            for (ClothingItem item : storage.getList()) {
                JSONObject obj = new JSONObject();
                obj.put("type", item.getType());
                obj.put("id", item.getId());
                obj.put("name", item.getName());
                obj.put("size", item.getSize());
                obj.put("material", item.getMaterial());
                obj.put("price", item.getPrice());
                obj.put("date", ClothingItem.SDF.format(item.getManufactureDate()));
                obj.put("extra", item.getExtra());
                array.put(obj);
            }
    
            out.write(array.toString(2));
        } catch (Exception e) {
            System.out.println("Ошибка записи JSON: " + e.getMessage());
        }
    }
    
    public static void loadJson(String file, BaseStorage storage) {
        try {
            String content = Files.readString(Paths.get(file));
            JSONArray array = new JSONArray(content);
    
            storage.getList().clear();
            storage.getMap().clear();
    
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String type = obj.getString("type");
                String id = obj.getString("id");
                String name = obj.getString("name");
                int size = obj.getInt("size");
                String material = obj.getString("material");
                double price = obj.getDouble("price");
                Date date = parseStrictDate(obj.getString("date"));
                boolean extra = obj.getBoolean("extra");
    
                storage.add(createItem(type, id, name, size, material, price, date, extra));
            }
        } catch (Exception e) {
            System.out.println("Ошибка чтения JSON: " + e.getMessage());
        }
    }

    public static String hashPasswordMd5(String password) throws Exception {
        if (password == null) {
            throw new IllegalArgumentException("Пароль не может быть null");
        }
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static SecretKeySpec buildAesKey(String key) throws Exception {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Ключ не может быть пустым");
        }
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = Arrays.copyOf(
                sha.digest(key.getBytes(StandardCharsets.UTF_8)), 16
        );
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String encryptData(String plainText, String key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, buildAesKey(key));
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encrypted);
    }
    
    public static String decryptData(String cipherBase64, String key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, buildAesKey(key));
        byte[] decoded = Base64.getDecoder().decode(cipherBase64.trim());
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }
    
    public static void encryptFile(String inputFile, String outputFile, String key) throws Exception {
        String content = Files.readString(Path.of(inputFile), StandardCharsets.UTF_8);
        String encrypted = encryptData(content, key);
        Files.writeString(Path.of(outputFile), encrypted, StandardCharsets.UTF_8);
    }
    
    public static void decryptFile(String inputFile, String outputFile, String key) throws Exception {
        String cipherText = Files.readString(Path.of(inputFile), StandardCharsets.UTF_8);
        String decrypted = decryptData(cipherText, key);
        Files.writeString(Path.of(outputFile), decrypted, StandardCharsets.UTF_8);
    }

    public static void zipFile(String sourceFile, String zipFile) throws Exception {
        Path srcPath = Path.of(sourceFile);
        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(zipFile));
            FileInputStream fis = new FileInputStream(srcPath.toFile())) {

            ZipEntry entry = new ZipEntry(srcPath.getFileName().toString());
            zout.putNextEntry(entry);

            for (int c = fis.read(); c != -1; c = fis.read()) {
                zout.write(c);
            }

            zout.closeEntry();
        }
    }

    public static void unzipFile(String zipFile, String outputFile) throws Exception {
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry = zin.getNextEntry();
            if (entry != null) {
                try (FileOutputStream fout = new FileOutputStream(outputFile)) {
                    for (int c = zin.read(); c != -1; c = zin.read()) {
                        fout.write(c);
                    }
                    fout.flush();
                }
                zin.closeEntry();
            }
        }
    }
    
        public static void jarFile(String sourceFile, String jarFilePath) throws Exception {
            Path srcPath = Path.of(sourceFile);
            Manifest manifest = new Manifest();
            Attributes mainAttrs = manifest.getMainAttributes();
            mainAttrs.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        
            try (JarOutputStream jout = new JarOutputStream(new FileOutputStream(jarFilePath), manifest);
                 FileInputStream fis = new FileInputStream(srcPath.toFile())) {
        
                JarEntry entry = new JarEntry(srcPath.getFileName().toString());
                jout.putNextEntry(entry);
        
                for (int c = fis.read(); c != -1; c = fis.read()) {
                    jout.write(c);
                }
        
                jout.closeEntry();
            }
        }
        
        public static void unjarFile(String jarFilePath, String outputFile) throws Exception {
            try (JarInputStream jin = new JarInputStream(new FileInputStream(jarFilePath))) {
                JarEntry entry = (JarEntry) jin.getNextEntry();
                if (entry != null) {
                    try (FileOutputStream fout = new FileOutputStream(outputFile)) {
                        for (int c = jin.read(); c != -1; c = jin.read()) {
                            fout.write(c);
                        }
                        fout.flush();
                    }
                    jin.closeEntry();
                }
            }
        }


    private static ClothingItem createItem(String type, String id, String name, int size,
                                           String material, double price, Date date, boolean extra) {
        if ("OUTER".equalsIgnoreCase(type)) {
            return new Outerwear(id, name, size, material, price, date, extra);
        }
        if ("UNDER".equalsIgnoreCase(type)) {
            return new Underwear(id, name, size, material, price, date, extra);
        }
        throw new IllegalArgumentException("Неизвестный тип: " + type);
    }

    private static boolean parseStrictBoolean(String val) {
        if ("true".equalsIgnoreCase(val)) return true;
        if ("false".equalsIgnoreCase(val)) return false;
        throw new IllegalArgumentException("Ожидалось true или false, получено: " + val);
    }
}