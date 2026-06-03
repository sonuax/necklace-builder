package gui;

import app.CurrencyService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import model.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Вкладка «База даних» — відображення таблиці каменів, пошук, сортування,
 * форма додавання/редагування каменя.
 */
public class DatabaseTab {

    /**
     * Callback-інтерфейс для взаємодії з головним додатком.
     */
    public interface Callbacks {
        java.util.ArrayList<Stone> getStoneDatabase();
        ObservableList<Stone> getCurrentNecklaceStones();
        String getCurrentCurrency();
        int getSelectedNecklaceStoneIndex();
        void setSelectedNecklaceStoneIndex(int index);
        void onDataChanged();
        controller.StoneController getStoneController();
        controller.NecklaceController getNecklaceController();
    }

    private VBox stoneGrid;
    private ComboBox<String> sortScopeBox;
    private final StoneForm stoneForm;
    private Callbacks callbacks;

    public DatabaseTab() {
        this.stoneForm = new StoneForm();
    }

    /**
     * Створює вміст вкладки «База даних».
     */
    public ScrollPane createTab(Callbacks callbacks) {
        this.callbacks = callbacks;

        VBox vbox = new VBox(10);
        TextField search = new TextField();
        search.setPromptText("Пошук каменів...");
        search.getStyleClass().add("search-field");

        HBox sortRow = new HBox(5);
        String[] criteria = { "transparency", "value", "weight", "name", "preciousness" };
        Map<String, String> criteriaLabels = Map.of(
                "transparency", "Прозорість",
                "value", "Вартість",
                "weight", "Вага",
                "name", "Назва",
                "preciousness", "Цінність");
        for (String c : criteria) {
            Button b = new Button(criteriaLabels.getOrDefault(c, c));
            b.getStyleClass().add("sort-btn");
            b.setOnAction(e -> sortDatabase(c, b, sortRow));
            sortRow.getChildren().add(b);
        }

        HBox sortScopeRow = new HBox(10);
        sortScopeRow.setAlignment(Pos.CENTER_LEFT);
        Label scopeLabel = new Label("Сортувати в:");
        scopeLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        sortScopeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Усі разом (База + Намисто)", "Тільки база", "Тільки намисто"));
        sortScopeBox.setValue("Усі разом (База + Намисто)");
        sortScopeBox.setStyle("-fx-font-size: 12px; -fx-pref-width: 200px;");
        sortScopeRow.getChildren().addAll(scopeLabel, sortScopeBox);

        HBox sortLabelRow = new HBox(8);
        sortLabelRow.setAlignment(Pos.CENTER_LEFT);
        Label sortLabel = new Label("Сортувати за:");
        sortLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        sortLabelRow.getChildren().addAll(sortLabel, sortRow);

        // Table Header
        HBox tableHeader = new HBox(10);
        tableHeader.getStyleClass().add("table-header");
        tableHeader.setStyle("-fx-background-color: #f4f0e6; -fx-padding: 8; -fx-background-radius: 4 4 0 0;");
        tableHeader.setAlignment(Pos.CENTER_LEFT);

        Label colId = new Label("ID");       colId.setPrefWidth(40);
        Label colIcon = new Label("Камінь"); colIcon.setPrefWidth(50); colIcon.setAlignment(Pos.CENTER);
        Label colName = new Label("Назва");  colName.setPrefWidth(100);
        Label colWeight = new Label("Вага"); colWeight.setPrefWidth(60);
        Label colPrice = new Label("Ціна");  colPrice.setPrefWidth(80);
        Label colPricePerCarat = new Label("Ціна/ct"); colPricePerCarat.setPrefWidth(80);
        Label colTrans = new Label("Прозорість"); colTrans.setPrefWidth(90);
        Label colCut = new Label("Огранка"); colCut.setPrefWidth(80);
        Label colAction = new Label("Дії");  colAction.setPrefWidth(40); colAction.setAlignment(Pos.CENTER);

        tableHeader.getChildren().addAll(colId, colIcon, colName, colWeight, colPrice, colPricePerCarat, colTrans,
                colCut, colAction);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(300);
        scroll.setMinHeight(200);
        scroll.getStyleClass().add("table-scroll");

        stoneGrid = new VBox(2);
        stoneGrid.setStyle("-fx-background-color: white;");
        scroll.setContent(stoneGrid);

        search.textProperty().addListener((obs, old, nw) -> updateStoneGrid(nw));
        updateStoneGrid("");

        // Add stone form
        VBox addStoneBox = stoneForm.createForm(new StoneForm.OnStoneAction() {
            @Override
            public void onStoneAdded() {
                updateStoneGrid("");
                callbacks.onDataChanged();
            }

            @Override
            public java.util.ArrayList<Stone> getStoneDatabase() {
                return callbacks.getStoneDatabase();
            }

            @Override
            public controller.StoneController getStoneController() {
                return callbacks.getStoneController();
            }
        });
        addStoneBox.setStyle(
                "-fx-border-color: #d4af37; -fx-border-width: 1; -fx-border-radius: 8; -fx-padding: 15; -fx-spacing: 10;");

        vbox.getChildren().addAll(new Label("БАЗА КАМЕНІВ"), search, sortScopeRow, sortLabelRow, tableHeader, scroll,
                addStoneBox);

        ScrollPane tabScrollPane = new ScrollPane();
        tabScrollPane.getStyleClass().add("scroll-pane");
        tabScrollPane.setContent(vbox);
        tabScrollPane.setFitToWidth(true);
        tabScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tabScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        return tabScrollPane;
    }

    /**
     * Оновлює таблицю каменів з фільтрацією.
     */
    public void updateStoneGrid(String filter) {
        if (stoneGrid == null) return;
        stoneGrid.getChildren().clear();

        List<Stone> filtered = callbacks.getStoneDatabase().stream()
                .filter(s -> s.getName().toLowerCase().contains(filter.toLowerCase()) ||
                        s.getClass().getSimpleName().toLowerCase().contains(filter.toLowerCase()))
                .collect(Collectors.toList());

        ObservableList<Stone> necklaceStones = callbacks.getCurrentNecklaceStones();
        String currency = callbacks.getCurrentCurrency();

        for (Stone s : filtered) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);

            if (necklaceStones.contains(s)) {
                row.getStyleClass().setAll("table-row-selected");
            } else {
                row.getStyleClass().setAll("table-row");
            }
            row.setStyle("-fx-padding: 6 8;");

            // Icon
            javafx.scene.Node iconNode = createStoneIcon(s);

            // ID
            Label idLbl = new Label("#" + s.getId());
            idLbl.setPrefWidth(40);
            idLbl.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

            // Name
            String cut = StoneResources.getCutFromStone(s);
            Label nameLbl = new Label(s.getName());
            nameLbl.setPrefWidth(100);
            nameLbl.getStyleClass().add("item-name");

            // Weight
            Label weightLbl = new Label(String.format("%.2f ct", s.getWeight()));
            weightLbl.setPrefWidth(60);

            // Price
            Label priceLbl = new Label(StoneResources.formatPrice(s.getValue(), currency));
            priceLbl.setPrefWidth(80);

            // Price per Carat
            Label pricePerCaratLbl = new Label(StoneResources.formatPrice(s.getPricePerCarat(), currency) + "/ct");
            pricePerCaratLbl.setPrefWidth(80);
            pricePerCaratLbl.setStyle("-fx-text-fill: #7d663b;");

            // Transparency
            Label transparencyLbl = new Label(String.format("%.0f%%", s.getTransparency() * 100));
            transparencyLbl.setPrefWidth(90);

            // Shape/Cut
            Label shapeLbl = new Label(cut);
            shapeLbl.setPrefWidth(80);

            // Action button
            Button menuBtn = new Button("⋮");
            menuBtn.getStyleClass().add("db-row-menu-btn");
            menuBtn.setStyle(
                    "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 14px;");
            menuBtn.setPrefWidth(40);
            menuBtn.setAlignment(Pos.CENTER);

            setupContextMenu(menuBtn, s, filter);

            row.getChildren().addAll(idLbl, iconNode, nameLbl, weightLbl, priceLbl, pricePerCaratLbl, transparencyLbl,
                    shapeLbl, menuBtn);

            // Click on row to toggle stone selection
            row.setOnMouseClicked(e -> {
                if (e.getTarget() == menuBtn) return;

                if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                    callbacks.setSelectedNecklaceStoneIndex(-1);
                    if (necklaceStones.contains(s)) {
                        callbacks.getNecklaceController().removeStoneFromNecklace(s, necklaceStones, callbacks.getStoneDatabase());
                    } else {
                        callbacks.getNecklaceController().addStoneToNecklace(s, necklaceStones, callbacks.getStoneDatabase());
                    }
                    updateStoneGrid(filter);
                    callbacks.onDataChanged();
                }
            });

            row.setCursor(javafx.scene.Cursor.HAND);
            stoneGrid.getChildren().add(row);
        }
    }

    /**
     * Створює іконку для каменя в таблиці.
     */
    private javafx.scene.Node createStoneIcon(Stone s) {
        String fileName = StoneResources.getStoneImageFileName(s);
        boolean isCustom = s.isCustom();

        ImageView gemView = new ImageView();
        gemView.setFitWidth(24);
        gemView.setFitHeight(24);
        gemView.setPreserveRatio(true);

        boolean hasImage = false;
        if (fileName != null) {
            try {
                Image img = new Image(getClass().getResourceAsStream("/images/" + fileName));
                gemView.setImage(img);
                hasImage = true;
            } catch (Exception e) {
                // Fallback
            }
        }

        if (hasImage) {
            if (isCustom) {
                gemView.setEffect(NecklaceRenderer.createLightingEffect(s));
            }
            gemView.setOpacity(s.getTransparency());

            StackPane iconContainer = new StackPane(gemView);
            iconContainer.setPrefWidth(50);
            iconContainer.setAlignment(Pos.CENTER);
            return iconContainer;
        } else {
            Region dot = new Region();
            dot.setPrefSize(14, 14);
            dot.setMaxSize(14, 14);
            String colorHex = StoneResources.getColorHex(s);
            dot.setStyle("-fx-background-color: " + colorHex + "; -fx-background-radius: 50%;");
            StackPane iconContainer = new StackPane(dot);
            iconContainer.setPrefWidth(50);
            iconContainer.setAlignment(Pos.CENTER);
            return iconContainer;
        }
    }

    /**
     * Налаштовує контекстне меню для рядка в таблиці.
     */
    private void setupContextMenu(Button menuBtn, Stone s, String filter) {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem duplicateItem = new MenuItem(" Дублювати в базу ");
        MenuItem editItem = new MenuItem(" Редагувати характеристики ");
        MenuItem deleteItem = new MenuItem(" Видалити з бази ");

        boolean isUsed = StoneResources.isStoneUsedInNecklace(s, callbacks.getCurrentNecklaceStones());
        if (isUsed) {
            editItem.setDisable(true);
            editItem.setText(" Редагувати (Зайнятий в намисті) ");
            deleteItem.setDisable(true);
            deleteItem.setText(" Видалити з бази (Зайнятий в намисті) ");
        }

        contextMenu.getItems().addAll(duplicateItem, editItem, deleteItem);

        duplicateItem.setOnAction(ev -> {
            Stone clone = StoneResources.duplicateStone(s);
            callbacks.getStoneController().addStone(clone, callbacks.getStoneDatabase());
            updateStoneGrid(filter);
            callbacks.onDataChanged();
        });

        deleteItem.setOnAction(ev -> {
            callbacks.getStoneController().deleteStone(s, callbacks.getStoneDatabase());
            updateStoneGrid(filter);
            callbacks.onDataChanged();
        });

        editItem.setOnAction(ev -> stoneForm.editStone(s));

        menuBtn.setOnAction(e -> contextMenu.show(menuBtn, javafx.geometry.Side.BOTTOM, 0, 0));
    }

    /**
     * Сортує базу каменів за обраним критерієм.
     */
    private void sortDatabase(String criteria, Button activeBtn, HBox row) {
        row.getChildren().forEach(b -> b.getStyleClass().remove("sort-btn-active"));
        activeBtn.getStyleClass().add("sort-btn-active");

        java.util.Comparator<Stone> comparator = null;
        switch (criteria) {
            case "transparency":
                comparator = StoneComparators.BY_TRANSPARENCY;
                break;
            case "value":
                comparator = StoneComparators.BY_VALUE;
                break;
            case "weight":
                comparator = StoneComparators.BY_WEIGHT;
                break;
            case "name":
                comparator = (a, b) -> a.getName().compareTo(b.getName());
                break;
            case "preciousness":
                comparator = (stone1, stone2) -> {
                    boolean isFirstPrecious = stone1 instanceof PreciousStone;
                    boolean isSecondPrecious = stone2 instanceof PreciousStone;
                    if (isFirstPrecious != isSecondPrecious) {
                        return isFirstPrecious ? -1 : 1;
                    }
                    return Double.compare(stone2.getPricePerCarat(), stone1.getPricePerCarat());
                };
                break;
        }

        if (comparator != null) {
            String scope = sortScopeBox != null ? sortScopeBox.getValue() : "Усі разом (База + Намисто)";
            if ("Усі разом (База + Намисто)".equals(scope) || "Тільки база".equals(scope)) {
                callbacks.getStoneController().sortDatabase(callbacks.getStoneDatabase(), comparator);
            }
            if ("Усі разом (База + Намисто)".equals(scope) || "Тільки намисто".equals(scope)) {
                callbacks.getNecklaceController().sortNecklace(callbacks.getCurrentNecklaceStones(), comparator);
            }
            callbacks.onDataChanged();
        }
        updateStoneGrid("");
    }
}
