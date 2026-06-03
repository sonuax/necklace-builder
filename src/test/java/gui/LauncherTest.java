package gui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LauncherTest {

    @Test
    public void testLauncherConstructor() {
        Launcher launcher = new Launcher();
        assertNotNull(launcher);
    }

    @Test
    public void testLauncherMainMethod() {
        // Запобігаємо запуску реального GUI в тестах
        Launcher.preventLaunchForTesting = true;
        
        // Виклик main методу тепер безпечний і не перериває роботу JavaFX
        assertDoesNotThrow(() -> Launcher.main(new String[]{}));
    }
}
