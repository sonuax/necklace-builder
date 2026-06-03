package dto;

public class NecklaceSummary {
    private final int id;
    private final String name;
    private final String baseMaterial;
    private final double baseWeight;
    private final double totalWeight;
    private final double totalPrice;
    private final int stoneCount;

    public NecklaceSummary(int id, String name, String baseMaterial, double baseWeight, double totalWeight, double totalPrice, int stoneCount) {
        this.id = id;
        this.name = name;
        this.baseMaterial = baseMaterial;
        this.baseWeight = baseWeight;
        this.totalWeight = totalWeight;
        this.totalPrice = totalPrice;
        this.stoneCount = stoneCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBaseMaterial() { return baseMaterial; }
    public double getBaseWeight() { return baseWeight; }
    public double getTotalWeight() { return totalWeight; }
    public double getTotalPrice() { return totalPrice; }
    public int getStoneCount() { return stoneCount; }
}
