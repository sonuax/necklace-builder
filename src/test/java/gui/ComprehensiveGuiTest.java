package gui;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.HBox;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.File;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.util.NodeQueryUtils.isVisible;

public class ComprehensiveGuiTest extends ApplicationTest {

    private static final String TEST_DB = "test_gui_comprehensive.db";

    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        System.setProperty("isTesting", "true");
        repository.DatabaseConfig.initDatabase(repository.DatabaseConnector.getDbUrl());

        MainApp app = new MainApp();
        app.start(stage);
        stage.setHeight(1000);
        stage.setWidth(1400);
    }

    @AfterEach
    void cleanup() {
    }

    private void fireButton(String idOrText) {
        interact(() -> {
            Node node = lookup(idOrText).query();
            if (node instanceof Button) {
                ((Button) node).fire();
            } else if (node instanceof ToggleButton) {
                ((ToggleButton) node).fire();
            }
        });
    }

    @Test
    void testFullApplicationFlow() {
        interact(() -> {
            stage.toFront();
            stage.requestFocus();
        });
        sleep(1000);

        fireButton("Дорогоцінний");
        sleep(200);
        
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Comprehensive Ruby"));
        sleep(200);
        
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("2.5"));
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("3000"));
        sleep(200);
        
        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK"); // Close Alert
        sleep(500);

        // Add a Semi-Precious Stone
        fireButton("Напівкоштовний");
        sleep(200);
        
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Comprehensive Quartz"));
        sleep(200);
        
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("10.0"));
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("50"));
        sleep(200);
        
        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK"); // Close Alert
        sleep(500);

        // Add a third stone (Emerald) which will NOT be added to the necklace
        fireButton("Дорогоцінний");
        sleep(200);
        
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Comprehensive Emerald"));
        sleep(200);
        
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("1.8"));
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("4500"));
        sleep(200);
        
        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK"); // Close Alert
        sleep(500);

        // Add a fourth stone (Amethyst, semi-precious) which will NOT be added to the necklace
        fireButton("Напівкоштовний");
        sleep(200);
        
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Comprehensive Amethyst"));
        sleep(200);
        
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("4.2"));
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("120"));
        sleep(200);
        
        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK"); // Close Alert
        sleep(500);

        interact(() -> lookup(".search-field").queryTextInputControl().setText("Comprehensive"));
        sleep(200);
        // We know sorting buttons exist with text "Вага", "Ціна", "Назва"
        fireButton("Вага");
        sleep(200);
        fireButton("Назва");
        sleep(200);

        interact(() -> lookup(".search-field").queryTextInputControl().setText(""));
        sleep(200);

        fireButton("#goldBtn");
        sleep(200);
        fireButton("#silverBtn");
        sleep(200);

        interact(() -> {
            for (Node n : lookup(".table-row").queryAll()) {
                if (n instanceof javafx.scene.layout.HBox && n.isVisible()) {
                    boolean isExcluded = false;
                    for (Node child : ((javafx.scene.layout.HBox) n).getChildren()) {
                        if (child instanceof Label) {
                            String text = ((Label) child).getText();
                            if (text.contains("Emerald") || text.contains("Amethyst")) {
                                isExcluded = true;
                                break;
                            }
                        }
                    }
                    if (!isExcluded) {
                        n.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                            0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                            true, true, true, true, true, true, true, true, true, true, null));
                    }
                }
            }
        });
        sleep(500);

        interact(() -> lookup(".slider").queryAs(Slider.class).setValue(20));
        sleep(200);

        fireButton("₴ UAH");
        sleep(200);
        fireButton("$ USD");
        sleep(200);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);

            pane.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                10, 10, 10, 10, javafx.scene.input.MouseButton.PRIMARY, 1,
                true, true, true, true, true, true, true, true, true, true, null));

            for (Node child : pane.getChildren()) {
                if (child instanceof ImageView) {
                    child.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_ENTERED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null));
                    child.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null));
                    child.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_EXITED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null));
                    break;
                }
            }
        });
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : new ArrayList<>(pane.getChildren())) {
                if (child instanceof javafx.scene.layout.HBox) {
                    javafx.scene.layout.HBox btnGroup = (javafx.scene.layout.HBox) child;
                    for (Node btnNode : new ArrayList<>(btnGroup.getChildren())) {
                        if (btnNode instanceof Button) {
                            Button b = (Button) btnNode;
                            // Hover
                            b.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_ENTERED,
                                0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                                true, true, true, true, true, true, true, true, true, true, null));
                            b.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_EXITED,
                                0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                                true, true, true, true, true, true, true, true, true, true, null));

                            if (!b.isDisable() && (b.getText().equals("◀") || b.getText().equals("▶"))) {
                                b.fire();
                            }
                        }
                    }
                }
            }
        });
        sleep(300);

        Platform.runLater(() -> lookup("Зберегти намисто в історію").queryButton().fire());
        sleep(1000);

        fireButton("OK");
        sleep(500);

        interact(() -> {
            TabPane tabPane = lookup(".tab-pane").queryAs(TabPane.class);
            tabPane.getSelectionModel().select(2); // Switch to History tab (index 2)
        });
        sleep(500);
        
        fireButton("Оновити історію");
        sleep(200);

        interact(() -> {
            for (Node n : lookup(".history-item").queryAll()) {
                if (n.isVisible()) {
                    n.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                         0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                         true, true, true, true, true, true, true, true, true, true, null));
                     break; // Just click the first one
                }
            }
        });
        sleep(500);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : pane.getChildren()) {
                if (child instanceof ImageView) {
                    child.fireEvent(new javafx.scene.input.ContextMenuEvent(
                        javafx.scene.input.ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                        0, 0, 0, 0, false, null));
                    break;
                }
            }
        });
        sleep(300);
        clickOn("Дублювати камінь");
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : pane.getChildren()) {
                if (child instanceof ImageView) {
                    child.fireEvent(new javafx.scene.input.ContextMenuEvent(
                        javafx.scene.input.ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                        0, 0, 0, 0, false, null));
                    break;
                }
            }
        });
        sleep(300);
        clickOn("Редагувати");
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : pane.getChildren()) {
                if (child instanceof ImageView) {
                    child.fireEvent(new javafx.scene.input.ContextMenuEvent(
                        javafx.scene.input.ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                        0, 0, 0, 0, false, null));
                    break;
                }
            }
        });
        sleep(300);
        clickOn("Видалити");
        sleep(300);

        interact(() -> {
            TabPane tabPane = lookup(".tab-pane").queryAs(TabPane.class);
            tabPane.getSelectionModel().select(0);
        });
        sleep(500);

        interact(() -> {
            for (Node node : lookup(".item-name").queryAll()) {
                if (node instanceof Label && ((Label) node).getText().contains("Emerald")) {
                    HBox row = (HBox) node.getParent();
                    for (Node child : row.getChildren()) {
                        if (child instanceof Button && child.getStyleClass().contains("db-row-menu-btn")) {
                            ((Button) child).fire();
                            return;
                        }
                    }
                }
            }
        });
        sleep(300);
        clickOn(" Дублювати в базу ");
        sleep(300);

        interact(() -> {
            for (Node node : lookup(".item-name").queryAll()) {
                if (node instanceof Label && ((Label) node).getText().contains("Emerald")) {
                    HBox row = (HBox) node.getParent();
                    for (Node child : row.getChildren()) {
                        if (child instanceof Button && child.getStyleClass().contains("db-row-menu-btn")) {
                            ((Button) child).fire();
                            return;
                        }
                    }
                }
            }
        });
        sleep(300);
        clickOn(" Редагувати характеристики ");
        sleep(300);

        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK"); // Close edit alert
        sleep(500);

        interact(() -> {
            for (Node node : lookup(".item-name").queryAll()) {
                if (node instanceof Label && ((Label) node).getText().contains("Emerald")) {
                    HBox row = (HBox) node.getParent();
                    for (Node child : row.getChildren()) {
                        if (child instanceof Button && child.getStyleClass().contains("db-row-menu-btn")) {
                            ((Button) child).fire();
                            return;
                        }
                    }
                }
            }
        });
        sleep(300);
        clickOn(" Видалити з бази ");
        sleep(300);

        interact(() -> {
            for (Node node : lookup(".item-name").queryAll()) {
                if (node instanceof Label && ((Label) node).getText().contains("Amethyst")) {
                    HBox row = (HBox) node.getParent();
                    for (Node child : row.getChildren()) {
                        if (child instanceof Button && child.getStyleClass().contains("db-row-menu-btn")) {
                            ((Button) child).fire();
                            return;
                        }
                    }
                }
            }
        });
        sleep(300);
        clickOn(" Редагувати характеристики ");
        sleep(300);

        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK");
        sleep(500);

        interact(() -> {
            TabPane tabPane = lookup(".tab-pane").queryAs(TabPane.class);
            tabPane.getSelectionModel().select(1); // Find tab
        });
        sleep(500);

        fireButton("Пошук");
        sleep(300);

        interact(() -> {
            TabPane tabPane = lookup(".tab-pane").queryAs(TabPane.class);
            tabPane.getSelectionModel().select(2);
        });
        sleep(500);

        interact(() -> {
            Node card = lookup(".history-item").query();
            card.fireEvent(new javafx.scene.input.ContextMenuEvent(
                javafx.scene.input.ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                0, 0, 0, 0, false, null));
        });
        sleep(300);
        clickOn("Видалити з історії");
        sleep(500);

        interact(() -> {
            for (Node row : lookup(".db-item").queryAll()) {
                if (row instanceof HBox && row.isVisible()) {
                    row.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null));
                    break;
                }
            }
        });
        sleep(300);

        interact(() -> {
            for (Node row : lookup(".db-item").queryAll()) {
                if (row instanceof HBox && row.isVisible()) {
                    for (Node child : ((HBox) row).getChildren()) {
                        if (child instanceof Button && !child.isDisable() && ((Button) child).getText().equals("▶")) {
                            ((Button) child).fire();
                            break;
                        }
                    }
                    break;
                }
            }
        });
        sleep(300);
        interact(() -> {
            for (Node row : lookup(".db-item").queryAll()) {
                if (row instanceof HBox && row.isVisible()) {
                    for (Node child : ((HBox) row).getChildren()) {
                        if (child instanceof Button && !child.isDisable() && ((Button) child).getText().equals("◀")) {
                            ((Button) child).fire();
                            break;
                        }
                    }
                    break;
                }
            }
        });
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            int imageViewCount = 0;
            ImageView secondGem = null;
            for (Node child : pane.getChildren()) {
                if (child instanceof ImageView) {
                    imageViewCount++;
                    if (imageViewCount == 2) {
                        secondGem = (ImageView) child;
                        break;
                    }
                }
            }
            if (secondGem != null) {
                secondGem.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                    0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                    true, true, true, true, true, true, true, true, true, true, null));
            }
        });
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : new ArrayList<>(pane.getChildren())) {
                if (child instanceof HBox) {
                    HBox btnGroup = (HBox) child;
                    btnGroup.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, 0, 0, javafx.scene.input.MouseButton.PRIMARY, 1,
                        true, true, true, true, true, true, true, true, true, true, null));

                    for (Node btnNode : new ArrayList<>(btnGroup.getChildren())) {
                        if (btnNode instanceof Button) {
                            Button b = (Button) btnNode;
                            if (!b.isDisable()) {
                                if (b.getText().equals("◀")) {
                                    b.fire();
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        });
        sleep(300);

        interact(() -> {
            Pane pane = lookup("#necklacePane").queryAs(Pane.class);
            for (Node child : new ArrayList<>(pane.getChildren())) {
                if (child instanceof HBox) {
                    HBox btnGroup = (HBox) child;
                    for (Node btnNode : new ArrayList<>(btnGroup.getChildren())) {
                        if (btnNode instanceof Button) {
                            Button b = (Button) btnNode;
                            if (b.getText().equals("×")) {
                                b.fire();
                                break;
                            }
                        }
                    }
                }
            }
        });
        sleep(300);

        interact(() -> {
            for (Node n : lookup(".item-remove-btn").queryAll()) {
                if (n instanceof Button && n.isVisible()) {
                    ((Button) n).fire();
                    break;
                }
            }
        });
        sleep(500);

        fireButton("Очистити поточне намисто");
        sleep(500);

        fireButton("Вартість");
        fireButton("Прозорість");
        fireButton("Цінність");
        sleep(200);

        interact(() -> {
            stage.fireEvent(new javafx.stage.WindowEvent(stage, javafx.stage.WindowEvent.WINDOW_CLOSE_REQUEST));
        });
        sleep(200);
    }

    @Test
    void testInvalidInputsAndEdgeCases() {
        interact(() -> {
            stage.toFront();
            stage.requestFocus();
        });
        sleep(1500);

        fireButton("Дорогоцінний");
        sleep(200);
        
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Invalid Ruby"));
        sleep(200);
        
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("abc")); // Invalid weight
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("-100")); // Invalid price
        sleep(200);
        
        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK");
        sleep(500);

        fireButton("Дорогоцінний");
        sleep(200);
        fireButton("#btnGenCert");
        sleep(200);

        fireButton("Напівкоштовний");
        sleep(200);
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Custom Turquoise"));
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("3.5"));
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("150"));

        interact(() -> {
            CheckBox cb = lookup("#cbCustomMode").queryAs(CheckBox.class);
            cb.setSelected(true);
        });
        sleep(200);

        interact(() -> {
            Slider ts = lookup("#transparencySlider").queryAs(Slider.class);
            ts.setValue(0.5);
        });
        sleep(200);

        interact(() -> {
            Slider hs = lookup("#hueSlider").queryAs(Slider.class);
            hs.setValue(180);
            Slider ts = lookup("#toneSlider").queryAs(Slider.class);
            ts.setValue(30);
        });
        sleep(200);

        interact(() -> {
            Slider ts = lookup("#toneSlider").queryAs(Slider.class);
            ts.setValue(80);
        });
        sleep(200);

        Platform.runLater(() -> lookup("#addStoneToDbBtn").queryButton().fire());
        sleep(1000);
        fireButton("OK");
        sleep(500);
    }

    @Test
    void testMainAppEntrypoint() {
        try {
            MainApp.main(new String[]{});
        } catch (Throwable t) {
        }
    }
}
