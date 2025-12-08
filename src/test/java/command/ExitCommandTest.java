package command;

import model.Necklace;
import model.Stone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.security.Permission;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ExitCommandTest extends CommandTestBase {

    @BeforeEach
    void setupSecurity() {
        // Встановлюємо "блокувальник" виходу
        System.setSecurityManager(new NoExitSecurityManager());
    }

    @AfterEach
    void tearDownSecurity() {
        // Знімаємо блокування
        try {
            System.setSecurityManager(null);
        } catch (Exception e) {
            // Ігноруємо помилки при знятті
        }
        // Чистимо файли
        new File("stone_database.ser").delete();
        new File("necklace_history.ser").delete();
    }

    @Test
    void testExitCommand() {
        ArrayList<Stone> db = new ArrayList<>();
        ArrayList<Necklace> history = new ArrayList<>();

        ExitCommand cmd = new ExitCommand(db, history);

        // Ми очікуємо SecurityException - це означає, що програма дійшла до System.exit(0)
        assertThrows(SecurityException.class, () -> {
            cmd.execute();
        });

        // Перевіряємо, що збереження відбулося перед спробою виходу
        String output = getOutput();
        assertTrue(output.contains("Завершення роботи"));
        assertTrue(output.contains("ЗБЕРЕЖЕННЯ ДАНИХ"));
    }

    // Спеціальний клас, який забороняє System.exit
    // Ігноруємо попередження про "deprecated" для цього класу
    @SuppressWarnings("removal")
    private static class NoExitSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // Дозволяємо все інше
        }
        @Override
        public void checkPermission(Permission perm, Object context) {
            // Дозволяємо все інше
        }
        @Override
        public void checkExit(int status) {
            // БЛОКУЄМО вихід і кидаємо помилку, яку ловимо в тесті
            throw new SecurityException("System.exit trapped!");
        }
    }
}