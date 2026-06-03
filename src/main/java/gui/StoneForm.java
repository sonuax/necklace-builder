package gui;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import model.*;

import java.util.List;

/**
 * Форма для створення та редагування каменів.
 * Інкапсулює всю логіку 4-крокової форми: тип, підтип, назва/огранка, характеристики.
 */
public class StoneForm {

    /**
     * Callback-інтерфейс для сповіщення про дії з каменями.
     */
    public interface OnStoneAction {
        void onStoneAdded();
        java.util.ArrayList<Stone> getStoneDatabase();
        controller.StoneController getStoneController();
    }

    // --- UI Components ---
    private ComboBox<String> cbName;
    private TextField tfNewWeight;
    private TextField tfNewPrice;
    private ComboBox<String> cbNewClarity;
    private TextField tfNewCert;
    private ToggleButton preciousTypeBtn;
    private ToggleButton semiPreciousTypeBtn;
    private ToggleButton transparentSubBtn;
    private ToggleButton matteSubBtn;
    private VBox preciousSpecificBox;
    private VBox subTypeContainer;
    private VBox step3Box;
    private VBox step4Box;
    private Button btnSubmitNewStone;
    private CheckBox cbCustomMode;
    private Slider hueSlider;
    private Slider toneSlider;
    private Rectangle colorPreview;
    private ComboBox<String> shapeComboBox;
    private Slider transparencySlider;
    private Label transparencyValueLabel;
    private ImageView stonePreviewImage;
    private boolean isCustomMode = true;

    // --- Edit state ---
    private Stone stoneBeingEdited;

    // --- Name lists ---
    private static final List<String> PRECIOUS_NAMES = List.of("Діамант", "Рубін", "Сапфір", "Смарагд", "Александрит", "Танзаніт");
    private static final List<String> SEMI_PRECIOUS_TRANS_NAMES = List.of("Аметист", "Топаз", "Гранат", "Аквамарин", "Цитрин");
    private static final List<String> SEMI_PRECIOUS_MATTE_NAMES = List.of("Бірюза", "Опал", "Малахіт", "Яшма", "Бурштин");

    /**
     * Створює та повертає форму для створення/редагування каменя.
     */
    public VBox createForm(OnStoneAction onAction) {
        VBox form = new VBox(15);
        form.getStyleClass().add("form-area");
        form.setStyle(
                "-fx-border-color: #d4af37; -fx-border-width: 1; -fx-border-radius: 8; -fx-padding: 20; -fx-background-color: #fdfbf7;");

        Label formTitle = new Label("СТВОРЕННЯ КАМЕНЯ");
        formTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a1a1a; -fx-font-size: 14px;");

        // === Shared state ===
        final boolean[] isPrecious = { true };

        // === КРОК 1: Тип каменю ===
        VBox step1Box = createStep1(isPrecious);

        // === КРОК 2: Підтип (для напівкоштовних) ===
        createStep2();

        // === КРОК 3: Назва та Огранка ===
        createStep3();

        // === КРОК 4: Характеристики ===
        createStep4();

        // === КНОПКА ДОДАТИ ===
        btnSubmitNewStone = new Button("Додати камінь до бази");
        btnSubmitNewStone.getStyleClass().add("gold-btn");
        btnSubmitNewStone.setId("addStoneToDbBtn");
        btnSubmitNewStone.setMaxWidth(Double.MAX_VALUE);
        btnSubmitNewStone.setPrefHeight(40);
        btnSubmitNewStone.setVisible(false);
        btnSubmitNewStone.setManaged(false);

        // === FORM STATE LOGIC ===
        Runnable updateFormState = createUpdateFormState(isPrecious);

        // === TYPE SELECTION LOGIC ===
        Runnable updateTypeSelection = createUpdateTypeSelection(isPrecious, updateFormState);

        transparentSubBtn.setOnAction(e -> updateTypeSelection.run());
        matteSubBtn.setOnAction(e -> updateTypeSelection.run());

        preciousTypeBtn.setOnAction(e -> {
            isPrecious[0] = true;
            updateTypeSelection.run();
        });

        semiPreciousTypeBtn.setOnAction(e -> {
            isPrecious[0] = false;
            cbCustomMode.setSelected(false);
            updateTypeSelection.run();
        });

        // === NAME SELECTION → show step 4 ===
        Runnable evaluateName = createEvaluateName(isPrecious, updateFormState);
        cbName.setOnAction(e -> evaluateName.run());
        cbName.getEditor().textProperty().addListener((obs, old, nw) -> evaluateName.run());

        // === SUBMIT ===
        btnSubmitNewStone.setOnAction(e -> handleSubmit(isPrecious, onAction));

        // Initialize state on start
        updateTypeSelection.run();

        form.getChildren().addAll(formTitle, step1Box, subTypeContainer, step3Box, step4Box, btnSubmitNewStone);
        return form;
    }

    /**
     * Заповнює форму даними каменя для редагування.
     */
    public void editStone(Stone s) {
        stoneBeingEdited = s;

        String cut = StoneResources.getCutFromStone(s);

        // Toggle Type buttons first
        if (s instanceof PreciousStone) {
            preciousTypeBtn.setSelected(true);
            preciousTypeBtn.getOnAction().handle(null);
        } else {
            semiPreciousTypeBtn.setSelected(true);
            semiPreciousTypeBtn.getOnAction().handle(null);

            if (s.getTransparency() >= 1.0) {
                matteSubBtn.setSelected(true);
                matteSubBtn.getOnAction().handle(null);
            } else {
                transparentSubBtn.setSelected(true);
                transparentSubBtn.getOnAction().handle(null);
            }
        }

        // Populate fields
        cbName.setValue(s.getName());
        cbName.getEditor().setText(s.getName());
        tfNewWeight.setText(String.valueOf(s.getWeight()));
        tfNewPrice.setText(String.valueOf(s.getPricePerCarat()));
        shapeComboBox.setValue(cut);

        if (s instanceof PreciousStone) {
            PreciousStone ps = (PreciousStone) s;
            cbNewClarity.setValue(ps.getClarity());
            tfNewCert.setText(ps.getCertificateId());
        }

        // Color mapping
        boolean isCustomColor = s.isCustom();
        cbCustomMode.setSelected(isCustomColor);
        if (isCustomColor) {
            try {
                Color col = Color.web(s.getColor());
                hueSlider.setValue(col.getHue());

                double toneVal;
                if (col.getBrightness() < 1.0) {
                    toneVal = (col.getBrightness() - 0.25) / (1.0 - 0.25) * 50.0;
                } else {
                    toneVal = 50.0 + (1.0 - col.getSaturation()) * 50.0;
                }
                toneSlider.setValue(toneVal);
                colorPreview.setFill(col);
            } catch (Exception ex) {
                // ignore
            }
        }

        // Show step boxes
        step3Box.setVisible(true);
        step3Box.setManaged(true);
        step4Box.setVisible(true);
        step4Box.setManaged(true);
        btnSubmitNewStone.setVisible(true);
        btnSubmitNewStone.setManaged(true);

        // Change submit button to save mode
        btnSubmitNewStone.setText("Зберегти зміни каменя");
        btnSubmitNewStone.setStyle("");
    }

    // === Private builder methods ===

    private VBox createStep1(boolean[] isPrecious) {
        VBox step1Box = new VBox(5);
        Label step1Label = new Label("Оберіть тип каменю");
        step1Label.setStyle("-fx-text-fill: #2c2c2c; -fx-font-weight: bold;");

        HBox typeBtnRow = new HBox(10);
        preciousTypeBtn = new ToggleButton("Дорогоцінний");
        semiPreciousTypeBtn = new ToggleButton("Напівкоштовний");
        preciousTypeBtn.getStyleClass().addAll("type-toggle-btn");
        preciousTypeBtn.setId("preciousTypeBtn");
        semiPreciousTypeBtn.getStyleClass().addAll("type-toggle-btn");
        preciousTypeBtn.setMaxWidth(Double.MAX_VALUE);
        semiPreciousTypeBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(preciousTypeBtn, Priority.ALWAYS);
        HBox.setHgrow(semiPreciousTypeBtn, Priority.ALWAYS);
        typeBtnRow.getChildren().addAll(preciousTypeBtn, semiPreciousTypeBtn);

        ToggleGroup mainTypeGroup = new ToggleGroup();
        preciousTypeBtn.setToggleGroup(mainTypeGroup);
        semiPreciousTypeBtn.setToggleGroup(mainTypeGroup);
        preciousTypeBtn.setSelected(true);

        step1Box.getChildren().addAll(step1Label, typeBtnRow);
        return step1Box;
    }

    private void createStep2() {
        subTypeContainer = new VBox(5);
        subTypeContainer.setVisible(false);
        subTypeContainer.setManaged(false);
        Label step2Label = new Label("Оберіть властивість напівкоштовного каменю");
        step2Label.setStyle("-fx-text-fill: #2c2c2c; -fx-font-weight: bold;");

        HBox subTypeBtnRow = new HBox(10);
        transparentSubBtn = new ToggleButton("Прозорий камінь");
        matteSubBtn = new ToggleButton("Матовий камінь");
        transparentSubBtn.getStyleClass().addAll("type-toggle-btn");
        matteSubBtn.getStyleClass().addAll("type-toggle-btn");
        transparentSubBtn.setMaxWidth(Double.MAX_VALUE);
        matteSubBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(transparentSubBtn, Priority.ALWAYS);
        HBox.setHgrow(matteSubBtn, Priority.ALWAYS);
        subTypeBtnRow.getChildren().addAll(transparentSubBtn, matteSubBtn);

        ToggleGroup subTypeGroup = new ToggleGroup();
        transparentSubBtn.setToggleGroup(subTypeGroup);
        matteSubBtn.setToggleGroup(subTypeGroup);
        transparentSubBtn.setSelected(true);

        subTypeContainer.getChildren().addAll(step2Label, subTypeBtnRow);
    }

    private void createStep3() {
        step3Box = new VBox(10);
        step3Box.setVisible(false);
        step3Box.setManaged(false);
        Label step3Label = new Label("Оберіть назву та огранку");
        step3Label.setStyle("-fx-text-fill: #2c2c2c; -fx-font-weight: bold;");

        cbName = new ComboBox<>();
        cbName.setId("stoneNameComboBox");
        cbName.setEditable(true);
        cbName.setPromptText("Оберіть камінь або введіть свою назву...");
        cbName.setMaxWidth(Double.MAX_VALUE);
        cbName.setItems(FXCollections.observableArrayList(PRECIOUS_NAMES));

        shapeComboBox = new ComboBox<>();
        shapeComboBox.setMaxWidth(Double.MAX_VALUE);
        shapeComboBox.getItems().clear();
        shapeComboBox.getItems().addAll(StoneResources.SHAPE_FILE_MAP.keySet());
        shapeComboBox.setPromptText("Оберіть форму каменя...");
        shapeComboBox.setOnAction(event -> updateStonePreview());

        HBox nameShapeRow = new HBox(15);
        VBox nameColumn = new VBox(5);
        nameColumn.getChildren().addAll(new Label("Назва каменю:"), cbName);
        HBox.setHgrow(nameColumn, Priority.ALWAYS);

        VBox shapeColumn = new VBox(5);
        shapeColumn.getChildren().addAll(new Label("Форма огранки:"), shapeComboBox);
        HBox.setHgrow(shapeColumn, Priority.ALWAYS);

        nameShapeRow.getChildren().addAll(nameColumn, shapeColumn);
        step3Box.getChildren().addAll(step3Label, nameShapeRow);
    }

    private void createStep4() {
        step4Box = new VBox(10);
        step4Box.setVisible(false);
        step4Box.setManaged(false);
        Label step4Label = new Label("Характеристики та параметри");
        step4Label.setStyle("-fx-text-fill: #2c2c2c; -fx-font-weight: bold;");

        GridPane gridParams = new GridPane();
        gridParams.setHgap(10);
        gridParams.setVgap(8);

        // Колір sliders
        hueSlider = new Slider(0, 360, 0);
        hueSlider.setId("hueSlider");
        hueSlider.getStyleClass().add("hue-slider");
        toneSlider = new Slider(0, 100, 50);
        toneSlider.setId("toneSlider");
        toneSlider.getStyleClass().add("tone-slider");
        colorPreview = new Rectangle(30, 30);
        colorPreview.setArcWidth(8);
        colorPreview.setArcHeight(8);
        colorPreview.setFill(Color.RED);

        Runnable updateColorLogic = () -> {
            double hue = hueSlider.getValue();
            double tone = toneSlider.getValue();
            Color finalColor;
            if (tone < 50) {
                double minBrightness = 0.25;
                double brightness = minBrightness + ((tone / 50.0) * (1.0 - minBrightness));
                finalColor = Color.hsb(hue, 1.0, brightness);
            } else {
                double saturation = 1.0 - ((tone - 50) / 50.0);
                finalColor = Color.hsb(hue, saturation, 1.0);
            }
            colorPreview.setFill(finalColor);
            updateToneSliderBackground(hue);

            if (stonePreviewImage != null && stonePreviewImage.getImage() != null && isCustomMode) {
                applyLiveEffects(finalColor, transparencySlider.getValue());
            }
        };

        hueSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateColorLogic.run());
        toneSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateColorLogic.run());
        toneSlider.skinProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateColorLogic.run();
            }
        });

        VBox slidersBox = new VBox(8);
        slidersBox.getChildren().addAll(hueSlider, toneSlider);
        HBox.setHgrow(slidersBox, Priority.ALWAYS);

        HBox colorRow = new HBox(12);
        colorRow.setAlignment(Pos.CENTER_LEFT);
        colorRow.getChildren().addAll(slidersBox, colorPreview);

        // Прозорість
        transparencySlider = new Slider(0.1, 1.0, 0.85);
        transparencySlider.setId("transparencySlider");
        transparencySlider.getStyleClass().add("transparency-slider");
        transparencyValueLabel = new Label("85%");
        transparencyValueLabel.getStyleClass().add("decorative-value");

        HBox transRow = new HBox(12);
        transRow.setAlignment(Pos.CENTER_LEFT);
        transRow.getChildren().addAll(transparencySlider, transparencyValueLabel);
        HBox.setHgrow(transparencySlider, Priority.ALWAYS);

        transparencySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double trans = newVal.doubleValue();
            transparencyValueLabel.setText(Math.round(trans * 100) + "%");
            stonePreviewImage.setOpacity(trans);
            updateColorLogic.run();
        });

        // Вага та ціна
        tfNewWeight = new TextField();
        tfNewWeight.setPromptText("Наприклад: 2.5");
        tfNewWeight.setId("newStoneWeightField");
        tfNewWeight.getStyleClass().add("text-field");

        tfNewPrice = new TextField();
        tfNewPrice.setId("newStonePriceField");
        tfNewPrice.setPromptText("Наприклад: 5000");
        tfNewPrice.getStyleClass().add("text-field");

        Label colorLabel = new Label("Колір:");
        cbCustomMode = new CheckBox();
        cbCustomMode.setId("cbCustomMode");
        cbCustomMode.setSelected(isCustomMode);
        cbCustomMode.selectedProperty().addListener((obs, oldVal, newVal) -> {
            isCustomMode = newVal;
            hueSlider.setDisable(!isCustomMode);
            toneSlider.setDisable(!isCustomMode);
            if (isCustomMode) {
                colorRow.setOpacity(1.0);
                colorLabel.setStyle("-fx-text-fill: #2c2c2c;");
            } else {
                colorRow.setOpacity(0.5);
                colorLabel.setStyle("-fx-text-fill: #2c2c2c;");
            }
            updateStonePreview();
        });

        gridParams.addRow(0, colorLabel, colorRow);
        gridParams.addRow(1, new Label("Прозорість:"), transRow);
        gridParams.addRow(2, new Label("Вага (карат):"), tfNewWeight);
        gridParams.addRow(3, new Label("Ціна за карат (₴):"), tfNewPrice);
        gridParams.addRow(4, new Label("Власний колір:"), cbCustomMode);

        GridPane.setHgrow(colorRow, Priority.ALWAYS);
        GridPane.setHgrow(transRow, Priority.ALWAYS);
        GridPane.setHgrow(tfNewWeight, Priority.ALWAYS);
        GridPane.setHgrow(tfNewPrice, Priority.ALWAYS);

        // Preview box
        VBox previewBox = new VBox(8);
        previewBox.setAlignment(Pos.CENTER);
        previewBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #B8860B;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-min-width: 120;" +
                        "-fx-min-height: 140;" +
                        "-fx-alignment: center;");

        stonePreviewImage = new ImageView();
        stonePreviewImage.setFitWidth(100);
        stonePreviewImage.setFitHeight(100);
        stonePreviewImage.setPreserveRatio(true);

        Label previewLbl = new Label("3D Прев'ю");
        previewLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #6B5B4E; -fx-font-weight: bold;");
        previewBox.getChildren().addAll(stonePreviewImage, previewLbl);

        HBox gridAndPreview = new HBox(15);
        gridAndPreview.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(gridParams, Priority.ALWAYS);
        gridAndPreview.getChildren().addAll(gridParams, previewBox);

        // Спеціальні характеристики дорогоцінних каменів
        preciousSpecificBox = new VBox(8);
        preciousSpecificBox.setStyle("-fx-padding: 10 0 0 0;");
        GridPane gridPrecious = new GridPane();
        gridPrecious.setHgap(10);
        gridPrecious.setVgap(8);

        cbNewClarity = new ComboBox<>(FXCollections.observableArrayList(
                "IF", "VVS1", "VVS2", "VS1", "VS2", "SI1", "SI2", "I1", "I2", "I3"));
        cbNewClarity.setValue("VS1");
        cbNewClarity.setMaxWidth(Double.MAX_VALUE);

        tfNewCert = new TextField();
        tfNewCert.setPromptText("Наприклад: GIA-12345");
        tfNewCert.setMaxWidth(Double.MAX_VALUE);

        Button btnGenCert = new Button("🎲");
        btnGenCert.setId("btnGenCert");
        btnGenCert.getStyleClass().add("sort-btn");
        btnGenCert.setTooltip(new Tooltip("Згенерувати випадковий ID"));
        btnGenCert.setOnAction(event -> {
            tfNewCert.setText(StoneResources.generateRandomCertificateId());
        });

        HBox certRow = new HBox(8);
        certRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(tfNewCert, Priority.ALWAYS);
        certRow.getChildren().addAll(tfNewCert, btnGenCert);

        gridPrecious.addRow(0, new Label("Чистота:"), cbNewClarity);
        gridPrecious.addRow(1, new Label("Сертифікат ID:"), certRow);
        GridPane.setHgrow(cbNewClarity, Priority.ALWAYS);
        GridPane.setHgrow(certRow, Priority.ALWAYS);
        preciousSpecificBox.getChildren().add(gridPrecious);

        step4Box.getChildren().addAll(step4Label, gridAndPreview, preciousSpecificBox);
    }

    private Runnable createUpdateFormState(boolean[] isPrecious) {
        return () -> {
            boolean isMatte = !isPrecious[0] && matteSubBtn.isSelected();
            boolean isTrans = !isPrecious[0] && transparentSubBtn.isSelected();

            if (isMatte) {
                transparencySlider.setValue(1.0);
                transparencySlider.setDisable(true);
            } else {
                transparencySlider.setDisable(false);
            }

            // Update shape options based on category
            java.util.List<String> validShapes = new java.util.ArrayList<>();
            if (isPrecious[0]) {
                validShapes.addAll(StoneResources.SHAPE_FILE_MAP.keySet());
                validShapes.remove("Кабошон");
            } else if (isTrans) {
                validShapes.addAll(java.util.List.of("Овальна", "Кругла", "Серце", "Маркіз", "Грушоподібна", "Ашер"));
            } else if (isMatte) {
                validShapes.add("Кабошон");
            }

            String currentShape = shapeComboBox.getValue();
            shapeComboBox.getItems().clear();
            shapeComboBox.getItems().addAll(validShapes);
            shapeComboBox.setVisibleRowCount(validShapes.size());

            if (currentShape != null && validShapes.contains(currentShape)) {
                shapeComboBox.setValue(currentShape);
            } else if (!validShapes.isEmpty()) {
                shapeComboBox.setValue(validShapes.get(0));
            } else {
                shapeComboBox.setValue(null);
            }

            updateStonePreview();
        };
    }

    private Runnable createUpdateTypeSelection(boolean[] isPrecious, Runnable updateFormState) {
        return () -> {
            step3Box.setVisible(true);
            step3Box.setManaged(true);

            subTypeContainer.setVisible(!isPrecious[0]);
            subTypeContainer.setManaged(!isPrecious[0]);

            if (isPrecious[0]) {
                cbName.setItems(FXCollections.observableArrayList(PRECIOUS_NAMES));
            } else {
                if (matteSubBtn.isSelected()) {
                    cbName.setItems(FXCollections.observableArrayList(SEMI_PRECIOUS_MATTE_NAMES));
                } else {
                    cbName.setItems(FXCollections.observableArrayList(SEMI_PRECIOUS_TRANS_NAMES));
                }
            }
            cbName.setVisibleRowCount(cbName.getItems().size());
            cbName.getEditor().clear();
            cbName.setValue(null);

            step4Box.setVisible(false);
            step4Box.setManaged(false);
            btnSubmitNewStone.setVisible(false);
            btnSubmitNewStone.setManaged(false);

            preciousSpecificBox.setVisible(isPrecious[0]);
            preciousSpecificBox.setManaged(isPrecious[0]);

            updateFormState.run();
        };
    }

    private Runnable createEvaluateName(boolean[] isPrecious, Runnable updateFormState) {
        return () -> {
            String nw = cbName.getEditor().getText();
            if (nw != null && !nw.trim().isEmpty()) {
                step4Box.setVisible(true);
                step4Box.setManaged(true);
                btnSubmitNewStone.setVisible(true);
                btnSubmitNewStone.setManaged(true);

                boolean isStandardPrecious = PRECIOUS_NAMES.contains(nw);
                boolean isStandardSemiTrans = SEMI_PRECIOUS_TRANS_NAMES.contains(nw);
                boolean isStandardSemiMatte = SEMI_PRECIOUS_MATTE_NAMES.contains(nw);

                if (isStandardPrecious || isStandardSemiTrans || isStandardSemiMatte) {
                    cbCustomMode.setSelected(false);
                    if (isStandardPrecious) {
                        cbCustomMode.setDisable(false);
                    } else {
                        cbCustomMode.setDisable(true);
                    }
                    if (isStandardSemiMatte) {
                        matteSubBtn.setSelected(true);
                        isPrecious[0] = false;
                    } else if (isStandardSemiTrans) {
                        transparentSubBtn.setSelected(true);
                        isPrecious[0] = false;
                    } else if (isStandardPrecious) {
                        preciousTypeBtn.setSelected(true);
                        isPrecious[0] = true;
                    }

                    subTypeContainer.setVisible(!isPrecious[0]);
                    subTypeContainer.setManaged(!isPrecious[0]);
                    preciousSpecificBox.setVisible(isPrecious[0]);
                    preciousSpecificBox.setManaged(isPrecious[0]);
                } else {
                    cbCustomMode.setDisable(false);
                    cbCustomMode.setSelected(true);
                }
                updateFormState.run();
            }
        };
    }

    private void handleSubmit(boolean[] isPrecious, OnStoneAction onAction) {
        try {
            String name = cbName.getEditor().getText();
            if (name == null || name.trim().isEmpty())
                return;

            String color;
            if (isCustomMode) {
                Color previewCol = (Color) colorPreview.getFill();
                color = String.format("#%02X%02X%02X",
                        (int) (previewCol.getRed() * 255),
                        (int) (previewCol.getGreen() * 255),
                        (int) (previewCol.getBlue() * 255));
            } else {
                color = "default";
            }
            double weight = Double.parseDouble(tfNewWeight.getText());
            double price = Double.parseDouble(tfNewPrice.getText());
            double trans = transparencySlider.getValue();
            String cut = shapeComboBox.getValue() != null ? shapeComboBox.getValue() : "Кругла";

            if (stoneBeingEdited != null) {
                // EDIT MODE
                stoneBeingEdited.setName(name.trim());
                stoneBeingEdited.setWeight(weight);
                stoneBeingEdited.setPricePerCarat(price);
                stoneBeingEdited.setTransparency(trans);
                stoneBeingEdited.setColor(color);

                if (stoneBeingEdited instanceof PreciousStone) {
                    PreciousStone precious = (PreciousStone) stoneBeingEdited;
                    precious.setClarity(cbNewClarity.getValue());
                    precious.setCertificateId(
                            tfNewCert.getText().trim().isEmpty() ? "N/A" : tfNewCert.getText().trim());
                    precious.setCut(cut);
                } else if (stoneBeingEdited instanceof SemiPreciousStone) {
                    SemiPreciousStone semi = (SemiPreciousStone) stoneBeingEdited;
                    semi.setCut(cut);
                }

                stoneBeingEdited = null;
                showAlert("Успіх", "Характеристики каменю оновлено!");
            } else {
                // CREATE MODE
                dto.StoneRequest req = new dto.StoneRequest(name.trim(), color, weight, price, trans, isPrecious[0]);
                if (isPrecious[0]) {
                    req.setClarity(cbNewClarity.getValue());
                    req.setCertificateId(tfNewCert.getText().trim().isEmpty() ? "N/A" : tfNewCert.getText().trim());
                } else {
                    req.setDecorativeGrade(5);
                }
                req.setCut(cut);

                Stone stone = onAction.getStoneController().addStone(req, onAction.getStoneDatabase());
                showAlert("Успіх",
                        "Камінь \"" + stone.getName() + "\" додано до бази! (ID: " + stone.getId() + ")");
            }

            onAction.onStoneAdded();
            resetForm(isPrecious);

        } catch (NumberFormatException ex) {
            showAlert("Помилка", "Перевірте правильність числових полів (вага, ціна, прозорість).");
        }
    }

    private void resetForm(boolean[] isPrecious) {
        preciousTypeBtn.setSelected(true);
        isPrecious[0] = true;
        subTypeContainer.setVisible(false);
        subTypeContainer.setManaged(false);
        cbName.getEditor().clear();
        cbName.setValue(null);
        tfNewWeight.clear();
        tfNewPrice.clear();
        tfNewCert.clear();
        transparencySlider.setValue(0.85);
        transparencyValueLabel.setText("85%");
        transparencySlider.setDisable(false);
        cbNewClarity.setValue("VS1");
        hueSlider.setValue(0);
        toneSlider.setValue(50);
        colorPreview.setFill(Color.RED);
        shapeComboBox.setValue(null);
        stonePreviewImage.setImage(null);
        cbCustomMode.setSelected(true);

        step3Box.setVisible(false);
        step3Box.setManaged(false);
        step4Box.setVisible(false);
        step4Box.setManaged(false);
        btnSubmitNewStone.setVisible(false);
        btnSubmitNewStone.setManaged(false);

        btnSubmitNewStone.setText("Додати камінь до бази");
        btnSubmitNewStone.getStyleClass().setAll("button", "gold-btn");
        btnSubmitNewStone.setStyle("");
    }

    // --- Preview and effects methods ---

    private void updateStonePreview() {
        String selectedShape = shapeComboBox.getValue();
        if (selectedShape == null) {
            stonePreviewImage.setImage(null);
            return;
        }

        String fileBaseName = StoneResources.SHAPE_FILE_MAP.get(selectedShape);
        if (fileBaseName == null) {
            stonePreviewImage.setImage(null);
            return;
        }

        String basePath = "/images/";
        String fileName;

        String currentName = cbName != null && cbName.getEditor() != null ? cbName.getEditor().getText() : "";
        if (!isCustomMode && StoneResources.MATTE_FILE_MAP.containsKey(currentName)) {
            fileName = StoneResources.MATTE_FILE_MAP.get(currentName) + ".png";
        } else if (!isCustomMode && StoneResources.SEMI_TRANS_FILE_MAP.containsKey(currentName)) {
            fileName = StoneResources.SEMI_TRANS_FILE_MAP.get(currentName) + "-" + fileBaseName + ".png";
        } else {
            fileName = isCustomMode ? fileBaseName + ".png" : fileBaseName + "-color.png";
        }

        try {
            Image img = new Image(getClass().getResourceAsStream(basePath + fileName));
            stonePreviewImage.setImage(img);

            if (isCustomMode) {
                double hue = hueSlider.getValue();
                double tone = toneSlider.getValue();
                Color finalColor;
                if (tone < 50) {
                    double minBrightness = 0.25;
                    double brightness = minBrightness + ((tone / 50.0) * (1.0 - minBrightness));
                    finalColor = Color.hsb(hue, 1.0, brightness);
                } else {
                    double saturation = 1.0 - ((tone - 50) / 50.0);
                    finalColor = Color.hsb(hue, saturation, 1.0);
                }
                applyLiveEffects(finalColor, transparencySlider.getValue());
            } else {
                stonePreviewImage.setEffect(null);
                stonePreviewImage.setOpacity(transparencySlider.getValue());
            }
        } catch (Exception e) {
            System.out.println("Не вдалося завантажити картинку: " + basePath + fileName);
            e.printStackTrace();
        }
    }

    /**
     * Застосовує 3D-ефект Lighting до превʼю каменя
     */
    public void applyLiveEffects(Color crystalColor, double transparency) {
        if (stonePreviewImage.getImage() == null || !isCustomMode)
            return;

        Light.Distant light = new Light.Distant();
        light.setAzimuth(-135.0);
        light.setElevation(50.0);
        light.setColor(crystalColor);

        Lighting lighting = new Lighting();
        lighting.setLight(light);
        lighting.setSurfaceScale(2.5);
        lighting.setDiffuseConstant(1.6);
        lighting.setSpecularConstant(1.4);
        lighting.setSpecularExponent(35.0);

        stonePreviewImage.setEffect(lighting);
        stonePreviewImage.setOpacity(transparency);
    }

    private void updateToneSliderBackground(double hue) {
        Color midColor = Color.hsb(hue, 1.0, 1.0);
        Color darkColor = Color.hsb(hue, 1.0, 0.25);

        String midHex = String.format("#%02X%02X%02X",
                (int) (midColor.getRed() * 255),
                (int) (midColor.getGreen() * 255),
                (int) (midColor.getBlue() * 255));
        String darkHex = String.format("#%02X%02X%02X",
                (int) (darkColor.getRed() * 255),
                (int) (darkColor.getGreen() * 255),
                (int) (darkColor.getBlue() * 255));

        var track = toneSlider.lookup(".track");
        if (track != null) {
            track.setStyle("-fx-background-color: linear-gradient(to right, " + darkHex + " 0%, " + midHex
                    + " 50%, #FFFFFF 100%);");
        }
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
