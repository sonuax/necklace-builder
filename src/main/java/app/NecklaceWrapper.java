package app; // Або model, якщо ви використовуєте його для подібних утиліт

import model.Necklace;

/**
 * Клас-обгортка, необхідний для того, щоб команди (наприклад, SelectNecklaceCommand)
 * могли змінювати посилання на об'єкт currentNecklace, який використовується в Application.
 */
public class NecklaceWrapper {
    private Necklace currentNecklace;

    public NecklaceWrapper(Necklace initialNecklace) {
        this.currentNecklace = initialNecklace;
    }

    public Necklace getCurrentNecklace() {
        return currentNecklace;
    }

    public void setCurrentNecklace(Necklace newNecklace) {
        this.currentNecklace = newNecklace;
    }
}