package gui;

import app.CurrencyService;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import model.*;

import java.util.Collections;
import java.util.List;

/**
 * Ліва панель додатку: заголовок, статистика, превʼю намиста,
 * вибір основи, повзунок відстані, кнопки збереження/очищення, список каменів
 */
public class LeftPanel {

    /**
     * Callback-інтерфейс для взаємодії з головним додатком
     */
    public interface Callbacks {
        ObservableList<Stone> getCurrentNecklaceStones();
        java.util.ArrayList<Stone> getStoneDatabase();
        NecklaceBase getCurrentBase();
        String getCurrentCurrency();
        void setCurrentCurrency(String currency);
        void setCurrentBase(NecklaceBase base);
        int getSelectedNecklaceStoneIndex();
        void setSelectedNecklaceStoneIndex(int index);
        void onDataChanged();
        void saveCurrentNecklace();
        void onCurrencyChanged();
        controller.NecklaceController getNecklaceController();
    }

    // UI Components
    private Label totalStonesLbl, totalWeightLbl, totalValueLbl;
    private Canvas necklaceCanvas;
    private Pane necklacePane;
    private VBox currentStonesBox;
    private Button btnSave;
    private Button silverBtn, goldBtn;
    private Slider stoneDistanceSlider;
    private Label distanceValueLabel;
    private NecklaceRenderer renderer;
    private Callbacks callbacks;

    /**
     * Створює ліву панель із усіма елементами
     */
    public ScrollPane createPanel(Callbacks callbacks) {
        this.callbacks = callbacks;

        VBox vbox = new VBox(20);
        vbox.getStyleClass().add("form-area");

        // Header
        BorderPane header = createHeader();

        // Stats
        HBox statsRow = createStatsRow();

        // Visual Preview
        VBox stage = createPreviewStage();

        // Base Selector
        VBox baseBox = createBaseSelector();

        // Distance Selector
        VBox distanceBox = createDistanceSelector();

        // Actions
        btnSave = new Button("Зберегти намисто в історію");
        btnSave.getStyleClass().add("gold-btn");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setDisable(true);
        btnSave.setOnAction(e -> callbacks.saveCurrentNecklace());

        Button btnClear = new Button("Очистити поточне намисто");
        btnClear.getStyleClass().add("remove-btn");
        btnClear.setMaxWidth(Double.MAX_VALUE);
        btnClear.setOnAction(e -> {
            callbacks.getCurrentNecklaceStones().clear();
            callbacks.setSelectedNecklaceStoneIndex(-1);
            callbacks.onDataChanged();
        });

        // Current Stones List
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(200);
        scroll.getStyleClass().add("scroll-pane");
        currentStonesBox = new VBox(5);
        scroll.setContent(currentStonesBox);

        Label currentStonesTitle = new Label("ПОТОЧНІ КАМЕНІ В НАМИСТІ");
        currentStonesTitle.getStyleClass().add("section-title");

        vbox.getChildren().addAll(header, statsRow, stage, baseBox, distanceBox, btnSave, btnClear,
                currentStonesTitle, scroll);

        ScrollPane scrollPane = new ScrollPane(vbox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().addAll("edge-to-edge", "scroll-pane");

        return scrollPane;
    }

    // --- Public API for MainApp ---

    public NecklaceRenderer getRenderer() {
        return renderer;
    }

    public Canvas getNecklaceCanvas() {
        return necklaceCanvas;
    }

    public Pane getNecklacePane() {
        return necklacePane;
    }

    public double getDistancePercent() {
        return stoneDistanceSlider != null ? stoneDistanceSlider.getValue() : 30.0;
    }

    public void setDistanceSlider(double value) {
        if (stoneDistanceSlider != null) {
            stoneDistanceSlider.setValue(value);
        }
        if (distanceValueLabel != null) {
            distanceValueLabel.setText((int) value + "%");
        }
    }

    /**
     * Оновлює статистику
     */
    public void updateStats() {
        ObservableList<Stone> stones = callbacks.getCurrentNecklaceStones();
        int count = stones.size();

        dto.NecklaceSummary summary = callbacks.getNecklaceController().getNecklaceSummary(
                new java.util.ArrayList<>(stones), callbacks.getCurrentBase(), "Temp", getDistancePercent()
        );

        double totalWeight = summary.getTotalWeight() + summary.getBaseWeight();
        double totalValue = summary.getTotalPrice();

        totalStonesLbl.setText(String.valueOf(count));
        totalWeightLbl.setText(String.format("%.2f", totalWeight));
        totalValueLbl.setText(StoneResources.formatPrice(totalValue, callbacks.getCurrentCurrency()));
        btnSave.setDisable(count == 0);
    }

    /**
     * Оновлює кнопки вибору основи
     */
    public void updateBaseButtons() {
        String currency = callbacks.getCurrentCurrency();
        if ("USD".equals(currency)) {
            silverBtn.setText("Срібний ланцюжок\n$ " + Math.round(800.0 / CurrencyService.getRate()) + " · 15.5г");
            goldBtn.setText("Золотий ланцюжок (585)\n$ " + Math.round(5500.0 / CurrencyService.getRate()) + " · 8.2г");
        } else {
            silverBtn.setText("Срібний ланцюжок\n800 ₴ · 15.5г");
            goldBtn.setText("Золотий ланцюжок (585)\n5500 ₴ · 8.2г");
        }
    }

    /**
     * Оновлює список поточних каменів у намисті
     */
    public void updateCurrentStonesList() {
        currentStonesBox.getChildren().clear();
        ObservableList<Stone> stones = callbacks.getCurrentNecklaceStones();
        int totalStones = stones.size();
        int selectedIdx = callbacks.getSelectedNecklaceStoneIndex();

        for (int idx = 0; idx < totalStones; idx++) {
            final int currentIndex = idx;
            Stone s = stones.get(idx);
            HBox item = new HBox(6);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("db-item");

            if (currentIndex == selectedIdx) {
                item.setStyle("-fx-background-color: rgba(212, 175, 55, 0.15);" +
                        " -fx-border-color: #d4af37;" +
                        " -fx-border-width: 1;" +
                        " -fx-border-radius: 6;" +
                        " -fx-background-radius: 6;");
            }

            item.setOnMouseClicked(e -> {
                if (e.getTarget() instanceof Button) return;
                int sel = callbacks.getSelectedNecklaceStoneIndex();
                callbacks.setSelectedNecklaceStoneIndex(sel == currentIndex ? -1 : currentIndex);
                callbacks.onDataChanged();
            });

            Region dot = new Region();
            dot.setPrefSize(10, 10);
            String colorHex = StoneResources.getColorHex(s);
            dot.setStyle("-fx-background-color: " + colorHex + "; -fx-background-radius: 50%;");
            Label name = new Label(s.getName());
            name.getStyleClass().add("item-name");

            String priceStr = StoneResources.formatPrice(s.getValue(), callbacks.getCurrentCurrency());
            Label meta = new Label(String.format("%.2f карат · %s", s.getWeight(), priceStr));
            meta.getStyleClass().add("item-meta");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            // Move buttons
            Button moveLeft = new Button("◀");
            Button moveRight = new Button("▶");
            moveLeft.getStyleClass().add("sort-btn");
            moveRight.getStyleClass().add("sort-btn");
            moveLeft.setPadding(new Insets(1, 4, 1, 4));
            moveRight.setPadding(new Insets(1, 4, 1, 4));

            if (currentIndex == 0) moveLeft.setDisable(true);
            if (currentIndex == totalStones - 1) moveRight.setDisable(true);

            moveLeft.setOnAction(e -> {
                Collections.swap(stones, currentIndex, currentIndex - 1);
                int sel = callbacks.getSelectedNecklaceStoneIndex();
                if (sel == currentIndex) {
                    callbacks.setSelectedNecklaceStoneIndex(currentIndex - 1);
                } else if (sel == currentIndex - 1) {
                    callbacks.setSelectedNecklaceStoneIndex(currentIndex);
                }
                callbacks.onDataChanged();
                e.consume();
            });
            moveRight.setOnAction(e -> {
                Collections.swap(stones, currentIndex, currentIndex + 1);
                int sel = callbacks.getSelectedNecklaceStoneIndex();
                if (sel == currentIndex) {
                    callbacks.setSelectedNecklaceStoneIndex(currentIndex + 1);
                } else if (sel == currentIndex + 1) {
                    callbacks.setSelectedNecklaceStoneIndex(currentIndex);
                }
                callbacks.onDataChanged();
                e.consume();
            });

            Button rem = new Button("×");
            rem.getStyleClass().add("item-remove-btn");
            rem.setOnAction(e -> {
                callbacks.getNecklaceController().removeStoneFromNecklace(s, stones, callbacks.getStoneDatabase());
                callbacks.setSelectedNecklaceStoneIndex(-1);
                callbacks.onDataChanged();
                e.consume();
            });

            item.getChildren().addAll(dot, name, meta, spacer, moveLeft, moveRight, rem);
            currentStonesBox.getChildren().add(item);
        }
    }

    /**
     * Малює намисто (делегує NecklaceRenderer)
     */
    public void drawNecklace() {
        if (callbacks.getSelectedNecklaceStoneIndex() >= callbacks.getCurrentNecklaceStones().size()) {
            callbacks.setSelectedNecklaceStoneIndex(-1);
        }
        renderer.draw(callbacks.getCurrentBase(), getDistancePercent(), new NecklaceRenderer.Callbacks() {
            @Override
            public void onStoneSelected(int index) {
                callbacks.setSelectedNecklaceStoneIndex(index);
                callbacks.onDataChanged();
            }

            @Override
            public void onStoneDeleted(int index) {
                callbacks.getCurrentNecklaceStones().remove(index);
                callbacks.setSelectedNecklaceStoneIndex(-1);
                callbacks.onDataChanged();
            }

            @Override
            public void onStonesSwapped(int from, int to, int newSelectedIndex) {
                Collections.swap(callbacks.getCurrentNecklaceStones(), from, to);
                callbacks.setSelectedNecklaceStoneIndex(newSelectedIndex);
                callbacks.onDataChanged();
            }

            @Override
            public void onStoneDuplicated(Stone original) {
                Stone clone = StoneResources.duplicateStone(original);
                callbacks.getCurrentNecklaceStones().add(clone);
                callbacks.onDataChanged();
            }

            @Override
            public void onStoneRemovedFromNecklace(Stone stone) {
                callbacks.getCurrentNecklaceStones().remove(stone);
                callbacks.setSelectedNecklaceStoneIndex(
                    Math.min(callbacks.getSelectedNecklaceStoneIndex(),
                             callbacks.getCurrentNecklaceStones().size() - 1));
                callbacks.onDataChanged();
            }

            @Override
            public int getSelectedIndex() {
                return callbacks.getSelectedNecklaceStoneIndex();
            }

            @Override
            public List<Stone> getNecklaceStones() {
                return callbacks.getCurrentNecklaceStones();
            }
        });
    }

    // --- Private builder methods ---

    private BorderPane createHeader() {
        BorderPane header = new BorderPane();
        header.getStyleClass().add("header-box");

        VBox titleBox = new VBox(5);
        Label title = new Label("Necklace Builder");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Інтерактивний ювелірний конфігуратор");
        subtitle.getStyleClass().add("header-subtitle");
        titleBox.getChildren().addAll(title, subtitle);
        header.setLeft(titleBox);

        HBox toggleContainer = new HBox(-1);
        toggleContainer.setAlignment(Pos.CENTER_RIGHT);

        ToggleButton uahToggle = new ToggleButton("₴ UAH");
        ToggleButton usdToggle = new ToggleButton("$ USD");
        ToggleGroup currencyGroup = new ToggleGroup();
        uahToggle.setToggleGroup(currencyGroup);
        usdToggle.setToggleGroup(currencyGroup);
        uahToggle.getStyleClass().addAll("currency-toggle", "left");
        usdToggle.getStyleClass().addAll("currency-toggle", "right");
        uahToggle.setSelected(true);

        uahToggle.setOnAction(e -> {
            callbacks.setCurrentCurrency("UAH");
            callbacks.onCurrencyChanged();
        });

        usdToggle.setOnAction(e -> {
            callbacks.setCurrentCurrency("USD");
            callbacks.onCurrencyChanged();
        });

        toggleContainer.getChildren().addAll(uahToggle, usdToggle);
        header.setRight(toggleContainer);

        return header;
    }

    private HBox createStatsRow() {
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER);
        totalStonesLbl = new Label("0");
        totalStonesLbl.setId("stonesCountLabel");
        totalStonesLbl.getStyleClass().add("stat-value");
        totalWeightLbl = new Label("0.00");
        totalWeightLbl.getStyleClass().add("stat-value");
        totalValueLbl = new Label("0 ₴");
        totalValueLbl.getStyleClass().add("stat-value");

        statsRow.getChildren().addAll(
                createStatCard(totalStonesLbl, "Камені"),
                createStatCard(totalWeightLbl, "Вага (кар.)"),
                createStatCard(totalValueLbl, "Вартість"));
        return statsRow;
    }

    private VBox createStatCard(Label val, String lbl) {
        VBox card = new VBox(2);
        card.getStyleClass().add("stat-card");
        Label l = new Label(lbl);
        l.getStyleClass().add("stat-label");
        card.getChildren().addAll(val, l);
        return card;
    }

    private VBox createPreviewStage() {
        VBox stage = new VBox(10);
        stage.getStyleClass().add("necklace-stage");
        Label stageTitle = new Label("ВІЗУАЛЬНИЙ ПЕРЕГЛЯД");
        stageTitle.getStyleClass().add("section-title");
        necklaceCanvas = new Canvas(420, 250);
        necklacePane = new Pane(necklaceCanvas);
        necklacePane.setId("necklacePane");
        necklacePane.setPrefSize(420, 250);
        necklacePane.setMaxSize(420, 250);
        necklacePane.setMinSize(420, 250);
        necklacePane.setOnMouseClicked(e -> {
            callbacks.setSelectedNecklaceStoneIndex(-1);
            callbacks.onDataChanged();
        });

        renderer = new NecklaceRenderer(necklaceCanvas, necklacePane);

        stage.getChildren().addAll(stageTitle, necklacePane);
        return stage;
    }

    private VBox createBaseSelector() {
        VBox baseBox = new VBox(8);
        Label baseTitle = new Label("ОСНОВА НАМИСТА");
        baseTitle.getStyleClass().add("section-title");
        HBox baseBtns = new HBox(10);
        silverBtn = new Button();
        silverBtn.setId("silverBtn");
        goldBtn = new Button();
        goldBtn.setId("goldBtn");
        silverBtn.getStyleClass().addAll("base-btn", "base-btn-active");
        goldBtn.getStyleClass().add("base-btn");
        silverBtn.setMaxWidth(Double.MAX_VALUE);
        goldBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(silverBtn, Priority.ALWAYS);
        HBox.setHgrow(goldBtn, Priority.ALWAYS);

        silverBtn.setOnAction(e -> {
            callbacks.setCurrentBase(new NecklaceBase("Срібний ланцюжок", 15.5, 800.0));
            silverBtn.getStyleClass().add("base-btn-active");
            goldBtn.getStyleClass().remove("base-btn-active");
            callbacks.onDataChanged();
        });
        goldBtn.setOnAction(e -> {
            callbacks.setCurrentBase(new NecklaceBase("Золотий ланцюжок (585)", 8.2, 5500.0));
            goldBtn.getStyleClass().add("base-btn-active");
            silverBtn.getStyleClass().remove("base-btn-active");
            callbacks.onDataChanged();
        });
        baseBtns.getChildren().addAll(silverBtn, goldBtn);
        baseBox.getChildren().addAll(baseTitle, baseBtns);
        updateBaseButtons();

        return baseBox;
    }

    private VBox createDistanceSelector() {
        VBox distanceBox = new VBox(6);
        Label distanceTitle = new Label("ВІДСТАНЬ МІЖ КАМЕНЯМИ");
        distanceTitle.getStyleClass().add("section-title");

        stoneDistanceSlider = new Slider(10, 100, 30);
        stoneDistanceSlider.getStyleClass().add("decorative-slider");

        distanceValueLabel = new Label("30%");
        distanceValueLabel.getStyleClass().add("decorative-value");

        HBox distanceLabelBox = new HBox(distanceValueLabel);
        distanceLabelBox.setAlignment(Pos.CENTER);

        distanceBox.getChildren().addAll(distanceTitle, stoneDistanceSlider, distanceLabelBox);

        stoneDistanceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int val = newVal.intValue();
            distanceValueLabel.setText(val + "%");
            drawNecklace();
        });

        return distanceBox;
    }
}
