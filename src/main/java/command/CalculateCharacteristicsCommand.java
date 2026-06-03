package command;

import model.Necklace;

public class CalculateCharacteristicsCommand implements Command {
    private final Necklace necklace;
    
    private double totalWeight;
    private double totalValue;
    private double baseWeight;

    public CalculateCharacteristicsCommand(Necklace necklace) {
        this.necklace = necklace;
    }

    @Override
    public void execute() {
        if (necklace != null) {
            this.totalWeight = necklace.getTotalWeight();
            this.totalValue = necklace.getTotalValue();
            this.baseWeight = necklace.getBase().getWeight();
        }
    }

    public double getTotalWeight() {
        return totalWeight;
    }

    public double getTotalValue() {
        return totalValue;
    }

    public double getBaseWeight() {
        return baseWeight;
    }
}