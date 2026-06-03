package gui;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import model.*;

import java.util.List;

/**
 * Вкладка «Історія намист» — перегляд збережених намист, завантаження, видалення
 */
public class HistoryTab {

    /**
     * Callback-інтерфейс для взаємодії з головним додатком
     */
    public interface Callbacks {
        List<Necklace> getAllNecklaces();
        ObservableList<Stone> getCurrentNecklaceStones();
        String getCurrentCurrency();
        void setCurrentBase(NecklaceBase base);
        void setStoneDistanceSlider(double value);
        void onNecklaceLoaded();
        void onDataChanged();
        void saveData();
        controller.NecklaceController getNecklaceController();
    }

    private VBox historyBox;
    private Callbacks callbacks;

    /**
     * Створює вміст вкладки «Історія намист»
     */
    public VBox createTab(Callbacks callbacks) {
        this.callbacks = callbacks;

        VBox vbox = new VBox(10);
        Label st = new Label("> Збережені намиста");
        st.getStyleClass().add("section-title");
        historyBox = new VBox(8);

        ScrollPane scrollPane = new ScrollPane(historyBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Button refresh = new Button("Оновити історію");
        refresh.getStyleClass().add("sort-btn");
        refresh.setOnAction(e -> refreshHistoryList());
        refreshHistoryList();

        vbox.getChildren().addAll(st, refresh, scrollPane);
        return vbox;
    }

    /**
     * Оновлює список збережених намист
     */
    public void refreshHistoryList() {
        if (historyBox == null || callbacks == null) return;
        historyBox.getChildren().clear();

        int index = 1;
        for (Necklace savedNecklace : callbacks.getAllNecklaces()) {
            VBox necklaceCard = new VBox(5);
            necklaceCard.getStyleClass().add("history-item");
            necklaceCard.setStyle("-fx-padding: 12; -fx-cursor: hand;");

            int stonesCount = savedNecklace.getStones().size();
            double totalWeight = savedNecklace.getStones().stream().mapToDouble(Stone::getWeight).sum();
            double totalPrice = savedNecklace.getTotalValue();

            Label nameLabel = new Label(index + ". " + savedNecklace.getName());
            index++;
            nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: -gold-dk; -fx-font-size: 14px;");

            String priceStr = StoneResources.formatPrice(totalPrice, callbacks.getCurrentCurrency());
            Label infoLabel = new Label(String.format(" Вага: %.2f ct  |  Ціна: %s", totalWeight, priceStr));
            infoLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");

            Label countLabel = new Label("Кількість каменів: " + stonesCount);
            countLabel.setStyle("-fx-text-fill: #777777; -fx-font-size: 11px;");

            necklaceCard.getChildren().addAll(nameLabel, infoLabel, countLabel);

            // Клік для завантаження намиста
            necklaceCard.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    callbacks.getCurrentNecklaceStones().clear();

                    for (Stone stone : savedNecklace.getStones()) {
                        callbacks.getCurrentNecklaceStones().add(StoneResources.duplicateStone(stone));
                    }

                    if (savedNecklace.getBase() != null) {
                        NecklaceBase baseCopy = new NecklaceBase(
                                savedNecklace.getBase().getMaterial(),
                                savedNecklace.getBase().getWeight(),
                                savedNecklace.getBase().getPrice());
                        callbacks.setCurrentBase(baseCopy);
                    }

                    double distance = savedNecklace.getDistancePercent();
                    if (distance < 10) distance = 30;
                    callbacks.setStoneDistanceSlider(distance);

                    callbacks.onNecklaceLoaded();

                    System.out.println("Показ намиста: " + savedNecklace.getName());
                }
            });

            // Контекстне меню для видалення
            ContextMenu contextMenu = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Видалити з історії");
            contextMenu.getItems().add(deleteItem);
            deleteItem.setOnAction(ev -> {
                callbacks.getAllNecklaces().remove(savedNecklace);
                refreshHistoryList();
                callbacks.saveData();
            });

            necklaceCard.setOnContextMenuRequested(ev -> {
                contextMenu.show(necklaceCard, ev.getScreenX(), ev.getScreenY());
            });

            historyBox.getChildren().add(necklaceCard);
        }
    }
}
