package test;
import builder.ClothingItemBuilder;
import builder.OuterwearBuilder;
import builder.UnderwearBuilder;
import io.DataIO;
import model.ClothingItem;
import model.Outerwear;
import model.Underwear;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;
import storage.DataFileAccess;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class unittest {

    @AfterEach
    void printSuccess(TestInfo testInfo) {
        System.out.println("PASS " + testInfo.getDisplayName());
    }

    @Test
    void builderCreatesOuterwearAndUnderwear() {
        ClothingItemBuilder outerBuilder = new OuterwearBuilder();
        ClothingItem coat = outerBuilder
                .registerOrder("ID-1", "Пальто")
                .cutAndSelectMaterial("Шерсть", 44)
                .setPriceAndManufactureDate(250.0, new Date())
                .applyFinishingTouch(true)
                .buildProduct();

        assertInstanceOf(Outerwear.class, coat);
        assertEquals("ID-1", coat.getId());
        assertTrue(coat.isExtra());

        ClothingItemBuilder underBuilder = new UnderwearBuilder();
        ClothingItem shirt = underBuilder
                .registerOrder("ID-2", "Футболка")
                .cutAndSelectMaterial("Хлопок", 42)
                .setPriceAndManufactureDate(30.0, new Date())
                .applyFinishingTouch(false)
                .buildProduct();

        assertInstanceOf(Underwear.class, shirt);
        assertFalse(shirt.isExtra());
    }

    @Test
    void singletonReturnsSameInstance() {
        DataFileAccess a = DataFileAccess.getInstance("data/clothing.json");
        DataFileAccess b = DataFileAccess.getInstance();
        assertSame(a, b);
    }

    @Test
    void saveAndLoadJsonRoundTrip(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("items.json");
        ClothingItem coat = DataIO.buildItem(
                "OUTERWEAR", "C-10", "Куртка", 46, "Мембрана", 199.5, DataIO.parseManufactureDate("12-12-12"), true
        );

        DataIO.saveToJson(List.of(coat), file.toString());
        List<ClothingItem> loaded = DataIO.loadFromJson(file.toString());

        assertEquals(1, loaded.size());
        assertEquals("C-10", loaded.get(0).getId());
        assertEquals("OUTERWEAR", loaded.get(0).getItemType());
    }

    @Test
    void md5AndAesWorkCorrectly() throws Exception {
        String hash1 = DataIO.hashPasswordMd5("secret123");
        String hash2 = DataIO.hashPasswordMd5("secret123");
        assertEquals(32, hash1.length());
        assertEquals(hash1, hash2);

        String encrypted = DataIO.encryptData("Привет, мир!", "my-key");
        String decrypted = DataIO.decryptData(encrypted, "my-key");
        assertEquals("Привет, мир!", decrypted);
    }
}
