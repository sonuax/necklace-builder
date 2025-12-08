package command;

import model.Stone;
import model.Necklace;
import java.io.*;
import java.util.ArrayList;
import java.util.List; // Для універсальності

public class DataSerializer {
    private static final String STONE_DB_FILE = "stone_database.ser";
    private static final String NECKLACE_DB_FILE = "necklace_history.ser";

    // --- Логіка Збереження ---

    // Універсальний метод для збереження будь-якого об'єкта
    private static void saveObject(Object object, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(object);
            System.out.println("✅ Дані успішно збережено у файл " + fileName);
        } catch (IOException e) {
            System.out.println("❌ Помилка при збереженні даних у " + fileName + ": " + e.getMessage());
        }
    }

    // Збереження бази каменів
    public static void saveStoneDatabase(ArrayList<Stone> stoneDatabase) {
        saveObject(stoneDatabase, STONE_DB_FILE);
    }

    // Збереження колекції намист (історії)
    public static void saveNecklaceHistory(List<Necklace> allNecklaces) {
        saveObject(allNecklaces, NECKLACE_DB_FILE);
    }

    // --- Логіка Завантаження ---

    // Універсальний метод для завантаження будь-якого об'єкта
    private static Object loadObject(String fileName) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            Object loadedObject = ois.readObject();
            System.out.println("Дані успішно завантажено з файлу " + fileName);
            return loadedObject;
        } catch (FileNotFoundException e) {
            System.out.println("Файл бази даних " + fileName + " не знайдено.");
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Помилка при завантаженні даних з " + fileName + ": " + e.getMessage());
            return null;
        }
    }

    // Завантаження бази каменів
    @SuppressWarnings("unchecked")
    public static ArrayList<Stone> loadStoneDatabase() {
        Object loaded = loadObject(STONE_DB_FILE);
        if (loaded instanceof ArrayList) {
            return (ArrayList<Stone>) loaded;
        }
        System.out.println("Створюється нова пуста база каменів.");
        return new ArrayList<>();
    }

    // Завантаження колекції намист (історії)
    @SuppressWarnings("unchecked")
    public static List<Necklace> loadNecklaceHistory() {
        Object loaded = loadObject(NECKLACE_DB_FILE);
        if (loaded instanceof List) {
            return (List<Necklace>) loaded;
        }
        System.out.println("Створюється нова пуста історія намист.");
        return new ArrayList<>();
    }
}