package gui;

import app.CurrencyService;
import model.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Центральне сховище ресурсів та утилітних методів для роботи з каменями.
 * Містить статичні мапи імен файлів, кольорів та допоміжні методи,
 * які використовуються кількома GUI-компонентами.
 */
public final class StoneResources {

    private StoneResources() {
        // Utility class — не створювати екземпляри
    }

    // --- Мапи файлів зображень ---

    public static final Map<String, String> MATTE_FILE_MAP = new HashMap<>();
    public static final Map<String, String> SEMI_TRANS_FILE_MAP = new HashMap<>();
    public static final Map<String, String> SHAPE_FILE_MAP = new LinkedHashMap<>();
    public static final Map<String, String> GEM_COLORS = new HashMap<>();

    static {
        MATTE_FILE_MAP.put("Бірюза", "turquoise");
        MATTE_FILE_MAP.put("Опал", "opal");
        MATTE_FILE_MAP.put("Малахіт", "malachite");
        MATTE_FILE_MAP.put("Яшма", "yashma");
        MATTE_FILE_MAP.put("Бурштин", "amber");

        SEMI_TRANS_FILE_MAP.put("Аметист", "amethyst");
        SEMI_TRANS_FILE_MAP.put("Топаз", "topaz");
        SEMI_TRANS_FILE_MAP.put("Гранат", "garnet");
        SEMI_TRANS_FILE_MAP.put("Аквамарин", "aquamarine");
        SEMI_TRANS_FILE_MAP.put("Цитрин", "citrine");

        SHAPE_FILE_MAP.put("Кругла", "round");
        SHAPE_FILE_MAP.put("Принцеса", "princess");
        SHAPE_FILE_MAP.put("Овальна", "oval");
        SHAPE_FILE_MAP.put("Маркіз", "marquise");
        SHAPE_FILE_MAP.put("Грушоподібна", "pear");
        SHAPE_FILE_MAP.put("Кушон", "cushion");
        SHAPE_FILE_MAP.put("Смарагдова", "emerald");
        SHAPE_FILE_MAP.put("Ашер", "asscher");
        SHAPE_FILE_MAP.put("Кабошон", "cabochon");
        SHAPE_FILE_MAP.put("Серце", "heart");

        // Англійські назви (для зворотної сумісності зі старими записами)
        GEM_COLORS.put("ruby", "#C0392B");
        GEM_COLORS.put("sapphire", "#1A5276");
        GEM_COLORS.put("emerald", "#1D6A4A");
        GEM_COLORS.put("amethyst", "#6C3483");
        GEM_COLORS.put("topaz", "#D4AC0D");
        GEM_COLORS.put("pearl", "#F0EAD6");
        GEM_COLORS.put("aquamarine", "#117A8B");
        GEM_COLORS.put("garnet", "#922B21");
        GEM_COLORS.put("diamond", "#A8D8EA");
        GEM_COLORS.put("opal", "#E8D5C4");
        GEM_COLORS.put("turquoise", "#1ABC9C");
        GEM_COLORS.put("citrine", "#F39C12");

        // Українські назви (для нових записів та відображення)
        GEM_COLORS.put("рубін", "#C0392B");
        GEM_COLORS.put("сапфір", "#1A5276");
        GEM_COLORS.put("смарагд", "#1D6A4A");
        GEM_COLORS.put("аметист", "#6C3483");
        GEM_COLORS.put("топаз", "#D4AC0D");
        GEM_COLORS.put("перли", "#F0EAD6");
        GEM_COLORS.put("аквамарин", "#117A8B");
        GEM_COLORS.put("гранат", "#922B21");
        GEM_COLORS.put("діамант", "#A8D8EA");
        GEM_COLORS.put("опал", "#E8D5C4");
        GEM_COLORS.put("бірюза", "#1ABC9C");
        GEM_COLORS.put("цитрин", "#F39C12");
        GEM_COLORS.put("малахіт", "#1D6A4A");
        GEM_COLORS.put("яшма", "#855E42");
        GEM_COLORS.put("бурштин", "#D35400");
    }

    // --- Утилітні методи ---

    /**
     * Витягує назву огранки з каменя будь-якого підтипу.
     * Повертає значення getCut() або дефолт за замовчуванням.
     */
    public static String getCutFromStone(Stone s) {
        if (s instanceof PreciousStone) {
            String cut = ((PreciousStone) s).getCut();
            return (cut != null && !cut.isEmpty()) ? cut : "Кругла";
        } else if (s instanceof SemiPreciousStone) {
            String cut = ((SemiPreciousStone) s).getCut();
            return (cut != null && !cut.isEmpty()) ? cut : "Кабошон";
        }
        return "Кругла";
    }

    /**
     * Повертає HEX-код кольору каменя для відображення в UI.
     */
    public static String getColorHex(Stone s) {
        return s.getColor().startsWith("#") ? s.getColor()
                : GEM_COLORS.getOrDefault(s.getColor().toLowerCase(), "#888888");
    }

    /**
     * Форматує ціну з урахуванням поточної валюти.
     */
    public static String formatPrice(double valueUah, String currency) {
        if ("USD".equals(currency)) {
            return "$ " + Math.round(valueUah / CurrencyService.getRate());
        } else {
            return Math.round(valueUah) + " ₴";
        }
    }

    /**
     * Генерує випадковий ID сертифіката у форматі UA-2026-XXXX.
     */
    public static String generateRandomCertificateId() {
        java.util.Random random = new java.util.Random();
        int randomNumber = 1000 + random.nextInt(9000);
        return "UA-2026-" + randomNumber;
    }

    /**
     * Створює глибоку копію каменя (з новим ID та сертифікатом).
     */
    public static Stone duplicateStone(Stone originalStone) {
        if (originalStone instanceof PreciousStone) {
            PreciousStone precious = (PreciousStone) originalStone;
            PreciousStone clone = new PreciousStone(
                    precious.getName(),
                    precious.getColor(),
                    precious.getWeight(),
                    precious.getPricePerCarat(),
                    precious.getTransparency(),
                    precious.getClarity(),
                    generateRandomCertificateId(),
                    precious.getCut());
            clone.setCustom(precious.isCustom());
            return clone;
        } else {
            SemiPreciousStone semi = (SemiPreciousStone) originalStone;
            SemiPreciousStone clone = new SemiPreciousStone(
                    semi.getName(),
                    semi.getColor(),
                    semi.getWeight(),
                    semi.getPricePerCarat(),
                    semi.getTransparency(),
                    semi.getDecorativeGrade(),
                    semi.getCut());
            clone.setCustom(semi.isCustom());
            return clone;
        }
    }

    /**
     * Перевіряє, чи камінь використовується в намисті (за ID).
     */
    public static boolean isStoneUsedInNecklace(Stone stoneToCheck, List<Stone> necklaceStones) {
        for (Stone s : necklaceStones) {
            if (s.getId() == stoneToCheck.getId()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Визначає ім'я файлу зображення для каменя.
     */
    public static String getStoneImageFileName(Stone s) {
        String cut = getCutFromStone(s);
        String fileBaseName = SHAPE_FILE_MAP.get(cut);
        if (fileBaseName == null) return null;

        boolean isCustom = s.isCustom();
        if (!isCustom && MATTE_FILE_MAP.containsKey(s.getName())) {
            return MATTE_FILE_MAP.get(s.getName()) + ".png";
        } else if (!isCustom && SEMI_TRANS_FILE_MAP.containsKey(s.getName())) {
            return SEMI_TRANS_FILE_MAP.get(s.getName()) + "-" + fileBaseName + ".png";
        } else {
            return isCustom ? fileBaseName + ".png" : fileBaseName + "-color.png";
        }
    }
}
