package app;

import command.*;
import model.Necklace;
import model.NecklaceBase;
import model.Stone;
import java.util.ArrayList;
import java.util.List;


public class Application {

    public static final List<NecklaceBase> AVAILABLE_BASES = List.of(
            new NecklaceBase("Срібний ланцюжок", 15.5, 800.0),
            new NecklaceBase("Золотий ланцюжок (585)", 8.2, 5500.0)
            );
    public static void main(String[] args) {
        System.out.println("Вітаємо у системі NecklaceBuilder!");

        // 1. ІНІЦІАЛІЗАЦІЯ ТА ЗАВАНТАЖЕННЯ БАЗИ ДАНИХ КАМЕНІВ
        ArrayList<Stone> stoneDatabase = DataSerializer.loadStoneDatabase();


        if (!stoneDatabase.isEmpty()) {
            int maxStoneId = stoneDatabase.stream()
                    .mapToInt(Stone::getId)
                    .max()
                    .orElse(0);
            Stone.setNextId(maxStoneId);
        }

        // 2. ІНІЦІАЛІЗАЦІЯ ТА ЗАВАНТАЖЕННЯ КОЛЕКЦІЇ ВСІХ НАМИСТ (ІСТОРІЇ)
        List<Necklace> allNecklaces = DataSerializer.loadNecklaceHistory();

        if (!allNecklaces.isEmpty()) {
            int maxNecklaceId = allNecklaces.stream()
                    .mapToInt(Necklace::getId)
                    .max()
                    .orElse(0);
            Necklace.setNextNecklaceId(maxNecklaceId);
        }

        // Визначаємо поточне намисто (currentNecklace), з яким працює користувач
        Necklace currentNecklace;
        if (allNecklaces.isEmpty()) {
            // Якщо історія пуста, створюємо нове намисто
            currentNecklace = new Necklace(new ArrayList<>(), new NecklaceBase("Срібний ланцюжок", 15.5, 800.0));
            allNecklaces.add(currentNecklace);
        } else {
            // Якщо дані завантажено, беремо останнє намисто з історії як поточне
            currentNecklace = allNecklaces.get(allNecklaces.size() - 1);
        }

        app.NecklaceWrapper currentNecklaceWrapper = new app.NecklaceWrapper(currentNecklace);

        // 3. Ініціалізація меню (Invoker)
        MenuInvoker invoker = new MenuInvoker();

        // 4. Ініціалізація та прив'язка команд (використовуємо currentNecklace)
        // Команди керування базою каменів
        invoker.addCommand(1, new LoadDataCommand(currentNecklace, stoneDatabase));
        invoker.addCommand(2, new AddStoneCommand(stoneDatabase));

        invoker.addCommand(7, new EditStoneCommand(stoneDatabase));
        invoker.addCommand(8, new DeleteStoneCommand(stoneDatabase));

        // Команди роботи з поточним намистом
        invoker.addCommand(3, new BuildNecklaceCommand(currentNecklaceWrapper, stoneDatabase, allNecklaces));
        invoker.addCommand(4, new CalculateCharacteristicsCommand(currentNecklaceWrapper));
        invoker.addCommand(5, new SortStonesCommand(currentNecklaceWrapper));
        // Команди пошуку
        invoker.addCommand(6, new FindByTransparencyCommand(currentNecklace));
        invoker.addCommand(9, new FindByNameOrTypeCommand(currentNecklace));
        invoker.addCommand(10, new FindNecklaceCommand(allNecklaces));

        // КОМАНДА ЗБЕРЕЖЕННЯ ДАНИХ
        invoker.addCommand(11, new SaveDataCommand(stoneDatabase, allNecklaces));
        invoker.addCommand(12, new ViewStoneDatabaseCommand(stoneDatabase));
        invoker.addCommand(13, new ViewNecklaceHistoryCommand(allNecklaces));
        invoker.addCommand(14, new SelectNecklaceCommand(allNecklaces, currentNecklaceWrapper));
       
        invoker.addCommand(0, new ExitCommand(stoneDatabase, allNecklaces)); // Наприклад, ID 0
        // 5. Запуск меню
        invoker.runMenu();
    }
}