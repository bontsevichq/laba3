package io;

import builder.ClothingDirector;
import builder.ClothingItemBuilder;
import builder.OuterwearBuilder;
import builder.UnderwearBuilder;
import model.ClothingItem;
import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import storage.DataFileAccess;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class DataIO {

    public static Date parseManufactureDate(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Дата пустая");
        }
        String value = raw.trim();
        if (!value.matches("\\d{2}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Некорректная дата (нужен формат дд-мм-гг): " + raw);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yy", Locale.ROOT);
        sdf.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date parsed = sdf.parse(value, pos);
        if (parsed == null || pos.getIndex() != value.length()) {
            throw new IllegalArgumentException("Некорректная дата: " + raw);
        }
        return parsed;
    }

    public static String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yy", Locale.ROOT);
        return sdf.format(date);
    }

    public static String formatItemLine(ClothingItem item) {
        return item.getItemType() + ";"
                + item.getId() + ";"
                + item.getName() + ";"
                + item.getSize() + ";"
                + item.getMaterial() + ";"
                + item.getPrice() + ";"
                + formatDate(item.getManufactureDate()) + ";"
                + item.isExtra();
    }

    public static ClothingItemBuilder builderForType(String type) {
        if ("UNDERWEAR".equalsIgnoreCase(type)) {
            return new UnderwearBuilder();
        }
        return new OuterwearBuilder();
    }

    public static ClothingItem buildItem(
            String type,
            String id,
            String name,
            int size,
            String material,
            double price,
            Date manufactureDate,
            boolean extra
    ) {
        ClothingItemBuilder builder = builderForType(type);
        ClothingDirector director = new ClothingDirector(builder);
        return director.makeItem(
                id,
                name,
                size,
                material,
                price,
                manufactureDate,
                extra
        );
    }

    public static void saveToJson(List<ClothingItem> items, String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);

        JSONArray array = new JSONArray();
        for (ClothingItem item : items) {
            JSONObject obj = new JSONObject();
            obj.put("type", item.getItemType());
            obj.put("id", item.getId());
            obj.put("name", item.getName());
            obj.put("size", item.getSize());
            obj.put("material", item.getMaterial());
            obj.put("price", item.getPrice());
            obj.put("manufactureDate", formatDate(item.getManufactureDate()));
            obj.put("extra", item.isExtra());
            array.put(obj);
        }
        access.writeContent(array.toString(2));
    }

    public static List<ClothingItem> loadFromJson(String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);

        String raw = access.readContent().trim();
        List<ClothingItem> result = new ArrayList<>();
        if (raw.isEmpty()) {
            return result;
        }

        JSONArray array = new JSONArray(raw);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            Date date = new Date();
            if (obj.has("manufactureDate") && !obj.isNull("manufactureDate")) {
                date = parseManufactureDate(String.valueOf(obj.get("manufactureDate")));
            }
            result.add(buildItem(
                    obj.optString("type", "OUTERWEAR"),
                    obj.getString("id"),
                    obj.optString("name", "Item"),
                    obj.optInt("size", 42),
                    obj.optString("material", "Cotton"),
                    obj.optDouble("price", 0.0),
                    date,
                    obj.optBoolean("extra", false)
            ));
        }
        return result;
    }

    public static void saveToXml(List<ClothingItem> items, String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);
        access.ensureFileExists();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element root = doc.createElement("clothingItems");
        doc.appendChild(root);

        for (ClothingItem item : items) {
            Element el = doc.createElement("item");
            el.setAttribute("type", item.getItemType());
            appendChildText(doc, el, "id", item.getId());
            appendChildText(doc, el, "name", item.getName());
            appendChildText(doc, el, "size", String.valueOf(item.getSize()));
            appendChildText(doc, el, "material", item.getMaterial());
            appendChildText(doc, el, "price", String.valueOf(item.getPrice()));
            appendChildText(doc, el, "manufactureDate", formatDate(item.getManufactureDate()));
            appendChildText(doc, el, "extra", String.valueOf(item.isExtra()));
            root.appendChild(el);
        }

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.transform(new DOMSource(doc), new StreamResult(access.getDataFilePath().toFile()));
    }

    public static List<ClothingItem> loadFromXml(String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);

        List<ClothingItem> result = new ArrayList<>();
        String content = access.readContent().trim();
        if (content.isEmpty()) {
            return result;
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(access.getDataFilePath().toFile());

        NodeList nodes = doc.getElementsByTagName("item");
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element el = (Element) node;
                String type = el.getAttribute("type");
                String id = getTagText(el, "id");
                String name = getTagText(el, "name");
                int size = Integer.parseInt(getTagText(el, "size"));
                String material = getTagText(el, "material");
                double price = Double.parseDouble(getTagText(el, "price"));
                Date date = parseManufactureDate(getTagText(el, "manufactureDate"));
                boolean extra = Boolean.parseBoolean(getTagText(el, "extra"));

                result.add(buildItem(type, id, name, size, material, price, date, extra));
            }
        }
        return result;
    }

    public static void saveToTxt(List<ClothingItem> items, String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);

        StringBuilder sb = new StringBuilder();
        for (ClothingItem item : items) {
            sb.append(formatItemLine(item)).append(System.lineSeparator());
        }
        access.writeContent(sb.toString());
    }

    public static List<ClothingItem> loadFromTxt(String filePath) throws Exception {
        DataFileAccess access = DataFileAccess.getInstance(filePath);
        access.setDataFilePath(filePath);

        List<ClothingItem> result = new ArrayList<>();
        List<String> lines = Files.readAllLines(access.getDataFilePath(), StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line == null || line.isBlank()) {
                continue;
            }
            String[] parts = line.split(";");
            if (parts.length < 8) {
                continue;
            }

            result.add(buildItem(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    Integer.parseInt(parts[3].trim()),
                    parts[4].trim(),
                    Double.parseDouble(parts[5].trim()),
                    parseManufactureDate(parts[6]),
                    Boolean.parseBoolean(parts[7].trim())
            ));
        }
        return result;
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
        byte[] keyBytes = Arrays.copyOf(sha.digest(key.getBytes(StandardCharsets.UTF_8)), 16);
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
        Files.writeString(Path.of(outputFile), encryptData(content, key), StandardCharsets.UTF_8);
    }

    public static void decryptFile(String inputFile, String outputFile, String key) throws Exception {
        String cipherText = Files.readString(Path.of(inputFile), StandardCharsets.UTF_8);
        Files.writeString(Path.of(outputFile), decryptData(cipherText, key), StandardCharsets.UTF_8);
    }

    public static void zipFile(String sourceFile, String zipFile) throws Exception {
        Path srcPath = Path.of(sourceFile);
        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(zipFile));
             FileInputStream fis = new FileInputStream(srcPath.toFile())) {
            zout.putNextEntry(new ZipEntry(srcPath.getFileName().toString()));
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
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");

        try (JarOutputStream jout = new JarOutputStream(new FileOutputStream(jarFilePath), manifest);
             FileInputStream fis = new FileInputStream(srcPath.toFile())) {
            jout.putNextEntry(new JarEntry(srcPath.getFileName().toString()));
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

    private static void appendChildText(Document doc, Element parent, String tag, String value) {
        Element child = doc.createElement(tag);
        child.setTextContent(value);
        parent.appendChild(child);
    }

    private static String getTagText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) {
            return "";
        }
        return list.item(0).getTextContent();
    }
}
