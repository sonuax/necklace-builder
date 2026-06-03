package gui;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import model.*;

import java.util.Collections;
import java.util.List;

/**
 * Відповідає за рендеринг намиста на Canvas/Pane.
 * Містить всю математику розрахунку еліпсу, розміщення ImageView каменів,
 * ефекти Lighting/DropShadow та кнопки керування.
 */
public class NecklaceRenderer {

    /**
     * Callback-інтерфейс для взаємодії рендерера з головним додатком.
     */
    public interface Callbacks {
        void onStoneSelected(int index);
        void onStoneDeleted(int index);
        void onStonesSwapped(int from, int to, int newSelectedIndex);
        void onStoneDuplicated(Stone original);
        void onStoneRemovedFromNecklace(Stone stone);
        int getSelectedIndex();
        List<Stone> getNecklaceStones();
    }

    private final Canvas canvas;
    private final Pane parentPane;

    public NecklaceRenderer(Canvas canvas, Pane parentPane) {
        this.canvas = canvas;
        this.parentPane = parentPane;
    }

    /**
     * Малює намисто: ланцюжок (еліпс), камені по нижній дузі, кнопки керування виділеного каменя.
     */
    public void draw(NecklaceBase base, double distancePercent, Callbacks callbacks) {
        List<Stone> stones = callbacks.getNecklaceStones();
        int selectedIndex = callbacks.getSelectedIndex();

        // Очищуємо всі вузли з Pane, залишаємо тільки Canvas
        parentPane.getChildren().removeIf(node -> node != canvas);

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, 420, 250);

        double cx = 210, cy = 110, rx = 130, ry = 70;
        Color chainCol = Color.web(base.getMaterial().contains("Золотий") ? "#B8860B" : "#8E9BAB");

        gc.setStroke(chainCol);
        gc.setLineWidth(2.5);
        gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);

        int n = stones.size();
        if (n == 0) {
            gc.setFill(Color.GRAY);
            gc.fillText("Додайте камені, щоб почати", cx - 70, cy + 5);
        }

        // Clasp
        gc.setFill(chainCol);
        gc.fillRoundRect(cx - 6, cy - ry - 4, 12, 8, 2, 2);

        // Розміщуємо ImageView для кожного каменя по нижній дузі еліпса
        double spacing = distancePercent;

        // Попередньо розраховуємо розмір кожного каменя
        double[] stoneSizes = new double[n];
        for (int i = 0; i < n; i++) {
            Stone s = stones.get(i);
            double size = 14.0 + (s.getWeight() * 5.0);
            if (size > 32.0) size = 32.0;
            stoneSizes[i] = size;
        }

        // Розраховуємо загальну кутову довжину (span)
        double totalAngleSpan = 0.0;
        for (int i = 0; i < n - 1; i++) {
            double combinedWidth = (stoneSizes[i] + stoneSizes[i + 1]) / 2.0;
            totalAngleSpan += (spacing / 10.0) + (combinedWidth * 0.15);
        }

        // Початковий кут. 90 градусів — нижня точка еліпса.
        double startAngle = 90.0 + totalAngleSpan / 2.0;
        double currentAngleDegrees = startAngle;

        for (int i = 0; i < n; i++) {
            double alpha = Math.toRadians(currentAngleDegrees);
            double x = cx + rx * Math.cos(alpha);
            double y = cy + ry * Math.sin(alpha);
            Stone s = stones.get(i);
            double size = stoneSizes[i];

            // Створюємо ImageView для каменя
            ImageView gemView = createGemView(s, size);

            // Повертаємо камінь за кутом дуги
            double rotationDeg = currentAngleDegrees - 90;
            gemView.setRotate(rotationDeg);

            // Позиціонуємо ImageView центром у точці (x, y)
            gemView.setLayoutX(x - size / 2);
            gemView.setLayoutY(y - size / 2);

            addContextMenuToStone(gemView, s, callbacks);

            // Клік на камінь
            final int currentIndex = i;
            gemView.setOnMouseClicked(e -> {
                int sel = callbacks.getSelectedIndex();
                callbacks.onStoneSelected(sel == currentIndex ? -1 : currentIndex);
                e.consume();
            });

            // HOVER-ЕФЕКТ
            gemView.setCursor(Cursor.HAND);
            gemView.setOnMouseEntered(e -> {
                gemView.setScaleX(1.25);
                gemView.setScaleY(1.25);
            });
            gemView.setOnMouseExited(e -> {
                if (callbacks.getSelectedIndex() == currentIndex) {
                    gemView.setScaleX(1.15);
                    gemView.setScaleY(1.15);
                } else {
                    gemView.setScaleX(1.0);
                    gemView.setScaleY(1.0);
                }
            });

            // Спеціальні ефекти для виділеного каменя
            if (selectedIndex == currentIndex) {
                addSelectedStoneEffects(gemView, s, x, y, size, currentIndex, n, callbacks);
            } else {
                parentPane.getChildren().add(gemView);
            }

            // Крок для наступного каменя
            if (i < n - 1) {
                double combinedWidth = (stoneSizes[i] + stoneSizes[i + 1]) / 2.0;
                currentAngleDegrees -= ((spacing / 10.0) + (combinedWidth * 0.15));
            }
        }
    }

    /**
     * Створює ImageView для каменя з відповідним зображенням та ефектами.
     */
    private ImageView createGemView(Stone s, double size) {
        ImageView gemView = new ImageView();
        gemView.setFitWidth(size);
        gemView.setFitHeight(size);
        gemView.setPreserveRatio(true);

        String fileName = StoneResources.getStoneImageFileName(s);
        if (fileName != null) {
            try {
                Image img = new Image(getClass().getResourceAsStream("/images/" + fileName));
                gemView.setImage(img);
            } catch (Exception e) {
                // Якщо картинка не знайдена, залишаємо порожній ImageView
            }
        }

        // Застосовуємо 3D-ефект Lighting тільки для кастомного каменя
        if (s.isCustom()) {
            gemView.setEffect(createLightingEffect(s));
        } else {
            gemView.setEffect(null);
        }
        gemView.setOpacity(s.getTransparency());

        return gemView;
    }

    /**
     * Створює ефект Lighting для кастомного каменя.
     */
    static Lighting createLightingEffect(Stone s) {
        String colorHex = StoneResources.getColorHex(s);
        Color stoneColor = Color.web(colorHex);

        Light.Distant light = new Light.Distant();
        light.setAzimuth(-135.0);
        light.setElevation(50.0);
        light.setColor(stoneColor);

        Lighting lighting = new Lighting();
        lighting.setLight(light);
        lighting.setSurfaceScale(2.5);
        lighting.setDiffuseConstant(1.6);
        lighting.setSpecularConstant(1.4);
        lighting.setSpecularExponent(35.0);

        return lighting;
    }

    /**
     * Додає ефекти виділення та кнопки керування для вибраного каменя.
     */
    private void addSelectedStoneEffects(ImageView gemView, Stone s,
                                          double x, double y, double size,
                                          int currentIndex, int n,
                                          Callbacks callbacks) {
        Lighting lighting = s.isCustom() ? createLightingEffect(s) : null;

        // Золота підсвітка (Glow)
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#d4af37"));
        glow.setRadius(12);
        glow.setSpread(0.5);
        if (lighting != null) {
            glow.setInput(lighting);
        }
        gemView.setEffect(glow);
        gemView.setScaleX(1.15);
        gemView.setScaleY(1.15);

        // Панель з кнопками керування
        HBox btnGroup = new HBox(4);
        btnGroup.setAlignment(Pos.CENTER);
        btnGroup.setStyle("-fx-background-color: rgba(20, 20, 20, 0.9);" +
                " -fx-background-radius: 12;" +
                " -fx-padding: 3 6;" +
                " -fx-border-color: #d4af37;" +
                " -fx-border-radius: 12;" +
                " -fx-border-width: 1;");
        btnGroup.setPrefWidth(76);
        btnGroup.setPrefHeight(26);

        Button btnLeft = new Button("◀");
        btnLeft.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-padding: 1 4; -fx-font-size: 11px; -fx-cursor: hand;");
        btnLeft.setDisable(currentIndex == 0);
        btnLeft.setOnAction(ev -> {
            callbacks.onStonesSwapped(currentIndex, currentIndex - 1, currentIndex - 1);
            ev.consume();
        });

        Button btnDelete = new Button("×");
        btnDelete.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-padding: 1 4; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand;");
        btnDelete.setOnAction(ev -> {
            callbacks.onStoneDeleted(currentIndex);
            ev.consume();
        });

        Button btnRight = new Button("▶");
        btnRight.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-padding: 1 4; -fx-font-size: 11px; -fx-cursor: hand;");
        btnRight.setDisable(currentIndex == n - 1);
        btnRight.setOnAction(ev -> {
            callbacks.onStonesSwapped(currentIndex, currentIndex + 1, currentIndex + 1);
            ev.consume();
        });

        btnGroup.getChildren().addAll(btnLeft, btnDelete, btnRight);

        // Ховер-ефекти для кнопок
        for (javafx.scene.Node node : btnGroup.getChildren()) {
            if (node instanceof Button) {
                Button b = (Button) node;
                String originalStyle = b.getStyle();
                if (b != btnDelete) {
                    b.setOnMouseEntered(me -> b.setStyle(
                            originalStyle + " -fx-text-fill: #d4af37; -fx-scale-x: 1.15; -fx-scale-y: 1.15;"));
                    b.setOnMouseExited(me -> b.setStyle(originalStyle));
                } else {
                    b.setOnMouseEntered(me -> b.setStyle(
                            originalStyle + " -fx-text-fill: #ff6b6b; -fx-scale-x: 1.15; -fx-scale-y: 1.15;"));
                    b.setOnMouseExited(me -> b.setStyle(originalStyle));
                }
            }
        }

        // Позиціонування кнопок
        double btnGroupWidth = 76;
        double btnGroupHeight = 26;
        btnGroup.setLayoutX(x - btnGroupWidth / 2);
        double offset = (y > 140) ? (-size / 2 - btnGroupHeight - 6) : (size / 2 + 6);
        btnGroup.setLayoutY(y + offset);
        btnGroup.setOnMouseClicked(me -> me.consume());

        parentPane.getChildren().addAll(gemView, btnGroup);
    }

    /**
     * Додає контекстне меню до каменя на намисті.
     */
    private void addContextMenuToStone(ImageView stoneVisual, Stone stone, Callbacks callbacks) {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem duplicateItem = new MenuItem("Дублювати камінь");
        MenuItem editItem = new MenuItem("Редагувати");
        MenuItem deleteItem = new MenuItem("Видалити");

        contextMenu.getItems().addAll(duplicateItem, editItem, deleteItem);

        duplicateItem.setOnAction(event -> callbacks.onStoneDuplicated(stone));

        deleteItem.setOnAction(event -> callbacks.onStoneRemovedFromNecklace(stone));

        editItem.setOnAction(event -> {
            System.out.println("Функція редагування...");
        });

        stoneVisual.setOnContextMenuRequested(event -> {
            contextMenu.show(stoneVisual, event.getScreenX(), event.getScreenY());
        });
    }
}
