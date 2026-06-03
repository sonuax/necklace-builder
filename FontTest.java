import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class FontTest extends Application {
    @Override
    public void start(Stage primaryStage) {
        Font f1 = Font.loadFont(getClass().getResourceAsStream("/fonts/Cormorant-Regular.ttf"), 14);
        Font f2 = Font.loadFont(getClass().getResourceAsStream("/fonts/Cormorant-Bold.ttf"), 14);
        System.out.println("Regular font name: " + (f1 != null ? f1.getName() : "null"));
        System.out.println("Bold font name: " + (f2 != null ? f2.getName() : "null"));
        System.exit(0);
    }
    public static void main(String[] args) { launch(args); }
}
