package storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DataFileAccess {
    private static volatile DataFileAccess instance;
    private Path dataFilePath;

    private DataFileAccess(String initialPath) {
        setDataFilePath(initialPath);
    }

    public static DataFileAccess getInstance(String initialPath) {
        if (instance == null) {
            synchronized (DataFileAccess.class) {
                if (instance == null) {
                    instance = new DataFileAccess(initialPath);
                }
            }
        }
        return instance;
    }

    public static DataFileAccess getInstance() {
        if (instance == null) {
            synchronized (DataFileAccess.class) {
                if (instance == null) {
                    instance = new DataFileAccess("data/clothing.json");
                }
            }
        }
        return instance;
    }

    public Path getDataFilePath() {
        return dataFilePath;
    }

    public void setDataFilePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Путь к файлу данных не может быть пустым");
        }
        this.dataFilePath = Path.of(path);
    }

    public void ensureFileExists() throws IOException {
        Path parent = dataFilePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(dataFilePath)) {
            Files.createFile(dataFilePath);
        }
    }

    public String readContent() throws IOException {
        ensureFileExists();
        return Files.readString(dataFilePath, StandardCharsets.UTF_8);
    }

    public void writeContent(String content) throws IOException {
        ensureFileExists();
        Files.writeString(dataFilePath, content, StandardCharsets.UTF_8);
    }
}
