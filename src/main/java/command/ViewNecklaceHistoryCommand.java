package command;

import model.Necklace;
import java.util.List;

public class ViewNecklaceHistoryCommand implements Command {
    private final List<Necklace> allNecklaces;

    public ViewNecklaceHistoryCommand(List<Necklace> allNecklaces) {
        this.allNecklaces = allNecklaces;
    }

    @Override
    public void execute() {
        System.out.println("\n--- 📜 ІСТОРІЯ СТВОРЕНИХ НАМИСТ ---");

        if (allNecklaces.isEmpty()) {
            System.out.println("⚠️ Історія намист пуста.");
            return;
        }

        for (Necklace necklace : allNecklaces) {
            System.out.printf("  [ID: %-4d] %s | Каменів: %-3d | Загальна вартість: %.2f грн.\n",
                    necklace.getId(), necklace.getBase().getName(), necklace.getStones().size(), necklace.getTotalValue());
        }
        System.out.println("----------------------------------------");
    }
}