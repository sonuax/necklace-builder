package gui;

import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import javafx.stage.Stage;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.util.NodeQueryUtils.hasText;

public class NecklaceGuiTest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        System.setProperty("isTesting", "true");
        repository.DatabaseConfig.initDatabase(repository.DatabaseConnector.getDbUrl());
        MainApp app = new MainApp();
        app.start(stage);
        stage.setHeight(1000);
        stage.setWidth(1200);
    }
    
    @org.junit.jupiter.api.AfterEach
    void cleanup() {
    }

    @Test
    void testAddStoneButtonUiInteraction() {
        // Спочатку потрібно обрати тип каменю, щоб розблокувати наступні поля
        clickOn("Дорогоцінний");
        sleep(500);

        // Симулюємо рух мишки, потім безпечно вставляємо текст
        clickOn("#stoneNameComboBox");
        interact(() -> lookup("#stoneNameComboBox").queryComboBox().getEditor().setText("Test Ruby"));
        sleep(500);

        // Програмно прокручуємо ScrollPane вкладки до самого низу, щоб форма додавання була повністю видимою
        interact(() -> {
            for (javafx.scene.Node node : lookup(".scroll-pane").queryAll()) {
                if (node instanceof javafx.scene.control.ScrollPane) {
                    ((javafx.scene.control.ScrollPane) node).setVvalue(1.0);
                }
            }
        });
        sleep(500);

        clickOn("#newStoneWeightField");
        interact(() -> lookup("#newStoneWeightField").queryTextInputControl().setText("0.5"));
        sleep(200);
        
        clickOn("#newStonePriceField");
        interact(() -> lookup("#newStonePriceField").queryTextInputControl().setText("1500"));
        sleep(200);
        
        sleep(500);
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.Button btn = lookup("#addStoneToDbBtn").queryButton();
            btn.fire();
        });
        sleep(1000);
        
        // Закриваємо Alert (тут clickOn працює добре, бо Alert завжди видимий)
        clickOn("OK");
        
        // Чекаємо поки JavaFX потік обробить очищення форми після закриття Alert
        sleep(1000);

        // Перевіряємо, що форма очистилась
        org.testfx.api.FxAssert.verifyThat("#newStoneWeightField", org.testfx.util.NodeQueryUtils.hasText(""));
    }
}
