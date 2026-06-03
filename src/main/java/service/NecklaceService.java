package service;

import dto.NecklaceSummary;
import dto.StoneRequest;
import model.*;
import repository.NecklaceRepository;
import repository.StoneRepository;
import gui.StoneResources;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class NecklaceService {
    private static final Logger logger = LogManager.getLogger(NecklaceService.class);

    private final NecklaceRepository necklaceRepository;
    private final StoneRepository stoneRepository;

    public NecklaceService(NecklaceRepository necklaceRepository, StoneRepository stoneRepository) {
        this.necklaceRepository = necklaceRepository;
        this.stoneRepository = stoneRepository;
    }

    public List<Stone> loadAllStones() throws SQLException {
        return stoneRepository.loadAll();
    }

    public void saveAllStones(List<Stone> stones) throws SQLException {
        stoneRepository.saveAll(stones);
    }

    public List<Necklace> loadAllNecklaces() throws SQLException {
        return necklaceRepository.loadAll();
    }

    public void saveAllNecklaces(List<Necklace> necklaces) throws SQLException {
        necklaceRepository.saveAll(necklaces);
    }

    public Stone addStone(Stone stone, List<Stone> database) {
        if (stone == null || database == null) {
            throw new IllegalArgumentException("Параметри не можуть бути null");
        }
        database.add(stone);
        logger.info("Додано камінь: {} (ID: {})", stone.getName(), stone.getId());
        return stone;
    }

    /**
     * Додавання каменя до бази на основі DTO StoneRequest
     */
    public Stone addStone(StoneRequest request, List<Stone> database) {
        if (request == null || database == null) {
            throw new IllegalArgumentException("Параметри не можуть бути null");
        }
        Stone stone;
        if (request.isPrecious()) {
            stone = new PreciousStone(
                    request.getName(),
                    request.getColor(),
                    request.getWeight(),
                    request.getPricePerCarat(),
                    request.getTransparency(),
                    request.getClarity(),
                    request.getCertificateId(),
                    request.getCut()
            );
        } else {
            stone = new SemiPreciousStone(
                    request.getName(),
                    request.getColor(),
                    request.getWeight(),
                    request.getPricePerCarat(),
                    request.getTransparency(),
                    request.getDecorativeGrade(),
                    request.getCut()
            );
        }
        database.add(stone);
        logger.info("Створено новий камінь: {} (ID: {})", stone.getName(), stone.getId());
        return stone;
    }

    /**
     * Видалення каменя з бази
     */
    public boolean deleteStone(Stone stone, List<Stone> database) {
        if (stone == null || database == null) return false;
        boolean removed = database.remove(stone);
        if (removed) {
            logger.info("Видалено камінь ID: {} ({})", stone.getId(), stone.getName());
        }
        return removed;
    }

    /**
     * Пошук каменів за діапазоном прозорості
     */
    public List<Stone> filterStones(List<Stone> database, double minTrans, double maxTrans) {
        if (database == null) return new ArrayList<>();
        return database.stream()
                .filter(s -> s.getTransparency() >= minTrans && s.getTransparency() <= maxTrans)
                .collect(Collectors.toList());
    }

    /**
     * Сортування каменів у списку
     */
    public void sortStones(List<Stone> stones, java.util.Comparator<Stone> comparator) {
        if (stones == null || comparator == null) return;
        stones.sort(comparator);
        logger.info("Список каменів відсортовано.");
    }

    /**
     * Додавання каменя до поточного намиста
     */
    public void addStoneToNecklace(Stone stone, List<Stone> currentStones, List<Stone> database) {
        if (stone == null || currentStones == null) return;
        currentStones.add(stone);
        logger.info("Камінь '{}' (ID: {}) додано до намиста.", stone.getName(), stone.getId());
    }

    /**
     * Видалення каменя з поточного намиста (повернення в базу)
     */
    public void removeStoneFromNecklace(Stone stone, List<Stone> currentStones, List<Stone> database) {
        if (stone == null || currentStones == null) return;
        currentStones.remove(stone);
        logger.info("Камінь '{}' (ID: {}) видалено з намиста.", stone.getName(), stone.getId());
    }

    /**
     * Генерація резюме намиста DTO NecklaceSummary
     */
    public NecklaceSummary getNecklaceSummary(List<Stone> currentStones, NecklaceBase currentBase, String name, double distancePercent) {
        double stonesWeight = 0;
        double stonesValue = 0;
        if (currentStones != null) {
            for (Stone s : currentStones) {
                stonesWeight += s.getWeight();
                stonesValue += s.getValue();
            }
        }
        double baseWeight = currentBase != null ? currentBase.getWeight() : 0.0;
        double basePrice = currentBase != null ? currentBase.getPrice() : 0.0;
        double totalPrice = basePrice + stonesValue;
        int count = currentStones != null ? currentStones.size() : 0;
        String material = currentBase != null ? currentBase.getMaterial() : "Невідомо";
        
        int dummyId = 0;
        return new NecklaceSummary(dummyId, name, material, baseWeight, stonesWeight, totalPrice, count);
    }

    /**
     * Бізнес-логіка збереження намиста в історію
     */
    public void saveCurrentNecklace(List<Stone> currentStones, NecklaceBase currentBase, List<Necklace> allNecklaces, List<Stone> stoneDatabase, double distancePercent) {
        if (currentStones == null || currentStones.isEmpty()) {
            logger.warn("Спроба зберегти порожнє намисто відхилена.");
            throw new IllegalStateException("Неможливо зберегти порожнє намисто!");
        }

        // 1. Глибоке копіювання основи
        NecklaceBase baseCopy = null;
        if (currentBase != null) {
            baseCopy = new NecklaceBase(currentBase.getMaterial(), currentBase.getWeight(), currentBase.getPrice());
        }

        // 2. Глибоке копіювання каменів
        ArrayList<Stone> stonesCopy = new ArrayList<>();
        for (Stone s : currentStones) {
            stonesCopy.add(StoneResources.duplicateStone(s));
        }

        // 3. Створення нового намиста
        Necklace copy = new Necklace(stonesCopy, baseCopy);
        copy.setDistancePercent(distancePercent);

// --- ГЕНЕРАЦІЯ НАЗВИ ---
        String material = baseCopy.getMaterial().toLowerCase(); // отримуємо матеріал ("gold", "silver", "золото", "срібло")
        String formattedName = "Ювелірний виріб";

        if (material.contains("gold") || material.contains("золот")) {
            formattedName = "Золоте намисто";
        } else if (material.contains("silver") || material.contains("сріб")) {
            formattedName = "Срібне намисто";
        }

// Додаємо кількість каменів у дужках для унікальності назви в списку
        formattedName += " (" + stonesCopy.size() + " кам.)";

        copy.setName(formattedName);

        // 4. Оновлення стану в пам'яті
        allNecklaces.add(copy);
        stoneDatabase.removeAll(currentStones);

        // 5. Очищення поточного стану намиста
        currentStones.clear();

        logger.info("Намисто успішно збережено в історію під назвою: '{}'.", copy.getName());
    }
}
