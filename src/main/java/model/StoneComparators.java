package model;

import java.util.Comparator;

public class StoneComparators {

    // Сортування за вартістю (цінністю)
    public static final Comparator<Stone> BY_VALUE = (s1, s2) -> Double.compare(s2.getValue(), s1.getValue());

    // Сортування за прозорістю
    public static final Comparator<Stone> BY_TRANSPARENCY = Comparator.comparingDouble(Stone::getTransparency);

    // Сортування за масою (вагою)
    public static final Comparator<Stone> BY_WEIGHT = Comparator.comparingDouble(Stone::getWeight);
}