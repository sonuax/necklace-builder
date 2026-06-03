package command;

import model.Necklace;
import model.NecklaceBase;
import model.Stone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import service.NecklaceService;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.verify;

class SaveCurrentNecklaceCommandTest {

    private NecklaceService necklaceService;
    private SaveCurrentNecklaceCommand command;

    // Дані для тесту
    private List<Stone> currentStones;
    private NecklaceBase currentBase;
    private List<Necklace> allNecklaces;
    private List<Stone> stoneDatabase;
    private double distancePercent = 30.0;

    @BeforeEach
    void setUp() {
        // Створюємо мок сервісу
        necklaceService = Mockito.mock(NecklaceService.class);

        // Ініціалізуємо тестові дані
        currentStones = new ArrayList<>();
        currentBase = new NecklaceBase("Срібло", 10.0, 100.0);
        allNecklaces = new ArrayList<>();
        stoneDatabase = new ArrayList<>();

        // Створюємо команду
        command = new SaveCurrentNecklaceCommand(
                necklaceService,
                currentStones,
                currentBase,
                allNecklaces,
                stoneDatabase,
                distancePercent
        );
    }

    @Test
    void testExecuteCallsServiceMethod() {
        // Виконуємо команду
        command.execute();

        // Перевіряємо, чи був викликаний метод сервісу з правильними аргументами
        verify(necklaceService).saveCurrentNecklace(
                currentStones,
                currentBase,
                allNecklaces,
                stoneDatabase,
                distancePercent
        );
    }
}