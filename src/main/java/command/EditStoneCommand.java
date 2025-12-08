package command;

import model.Stone;
import model.PreciousStone;
import model.SemiPreciousStone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Optional;
import java.util.Scanner;
import java.util.NoSuchElementException;

public class EditStoneCommand implements Command {
    private static final Logger logger = LogManager.getLogger(EditStoneCommand.class);
    private final ArrayList<Stone> stoneDatabase;

    public EditStoneCommand(ArrayList<Stone> stoneDatabase) {
        this.stoneDatabase = stoneDatabase;
    }

    @Override
    public void execute() {
        if (stoneDatabase.isEmpty()) {
            System.out.println("⚠️ База каменів пуста. Редагування неможливе.");
            logger.warn("Спроба редагування при пустій базі.");
            return;
        }

        Scanner scanner = ConsoleReader.getScanner();
        System.out.println("\n--- ✏️ РЕДАГУВАННЯ КАМЕНЯ ---");
        System.out.println("Доступні камені в базі:");
        stoneDatabase.forEach(Stone::printListInfo);
        System.out.println("----------------------------------------");

        try {
            System.out.print("Введіть ID каменю для редагування: ");
            if (!scanner.hasNextInt()) {
                System.out.println("❌ Введено не число. Вихід.");
                safeNextLine(scanner);
                return;
            }
            int idToEdit = scanner.nextInt();
            safeNextLine(scanner);

            Optional<Stone> stoneOpt = stoneDatabase.stream()
                    .filter(s -> s.getId() == idToEdit)
                    .findFirst();

            if (stoneOpt.isPresent()) {
                Stone stone = stoneOpt.get();
                System.out.println("Обраний камінь: " + stone.getName());

                printEditMenu();

                System.out.print("Оберіть параметр для зміни: ");
                if (!scanner.hasNextInt()) {
                    System.out.println("❌ Невірний вибір.");
                    safeNextLine(scanner);
                    return;
                }
                int choice = scanner.nextInt();
                safeNextLine(scanner);

                boolean success = processEditChoice(stone, choice, scanner);
                if (success) {
                    System.out.println("✅ Камінь успішно оновлено.");
                    stone.printInfo();
                    logger.info("Камінь ID " + idToEdit + " (" + stone.getName() + ") було відредаговано.");
                } else {
                    System.out.println("⚠️ Зміни скасовано або параметр не підходить.");
                    logger.warn("Редагування каменя ID " + idToEdit + " скасовано або невдале.");
                }
            } else {
                System.out.println("❌ Камінь з ID " + idToEdit + " не знайдено.");
                logger.warn("Спроба редагування неіснуючого ID: " + idToEdit);
            }

        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат введення.");
            logger.error("Помилка формату при редагуванні.", e);
            safeNextLine(scanner);
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ Помилка читання вводу (EOF).");
        }
    }

    private void safeNextLine(Scanner scanner) {
        if (scanner.hasNextLine()) scanner.nextLine();
    }

    private void printEditMenu() {
        System.out.println("1. Назва");
        System.out.println("2. Колір");
        System.out.println("3. Вага");
        System.out.println("4. Ціна за карат");
        System.out.println("5. Прозорість");
        System.out.println("--- Специфічні параметри ---");
        System.out.println("6. Чистота (Дорогоцінне) / Декоративність (Напів)");
        System.out.println("7. Сертифікат (Дорогоцінне)");
        System.out.println("8. Огранка (Дорогоцінне)");
    }

    private boolean processEditChoice(Stone stone, int choice, Scanner scanner) {
        try {
            switch (choice) {
                case 1:
                    System.out.print("Введіть нову назву: ");
                    if (scanner.hasNextLine()) stone.setName(scanner.nextLine());
                    break;
                case 2:
                    System.out.print("Введіть новий колір: ");
                    if (scanner.hasNextLine()) stone.setColor(scanner.nextLine());
                    break;
                case 3:
                    System.out.print("Введіть нову вагу: ");
                    if (scanner.hasNextDouble()) {
                        stone.setWeight(scanner.nextDouble());
                        safeNextLine(scanner);
                    }
                    break;
                case 4:
                    System.out.print("Введіть нову ціну за карат: ");
                    if (scanner.hasNextDouble()) {
                        stone.setPricePerCarat(scanner.nextDouble());
                        safeNextLine(scanner);
                    }
                    break;
                case 5:
                    System.out.print("Введіть нову прозорість (0.0 - 1.0): ");
                    if (scanner.hasNextDouble()) {
                        stone.setTransparency(scanner.nextDouble());
                        safeNextLine(scanner);
                    }
                    break;
                case 6:
                    if (stone instanceof PreciousStone) {
                        System.out.print("Введіть нову чистоту: ");
                        if (scanner.hasNextLine()) ((PreciousStone) stone).setClarity(scanner.nextLine());
                    } else if (stone instanceof SemiPreciousStone) {
                        System.out.print("Введіть нову декоративність (1-10): ");
                        if (scanner.hasNextInt()) {
                            ((SemiPreciousStone) stone).setDecorativeGrade(scanner.nextInt());
                            safeNextLine(scanner);
                        }
                    } else return false;
                    break;
                case 7:
                    if (stone instanceof PreciousStone) {
                        System.out.print("Введіть новий Сертифікат ID: ");
                        if (scanner.hasNextLine()) ((PreciousStone) stone).setCertificateId(scanner.nextLine());
                    } else return false;
                    break;
                case 8:
                    if (stone instanceof PreciousStone) {
                        System.out.print("Введіть нову огранку: ");
                        if (scanner.hasNextLine()) ((PreciousStone) stone).setCut(scanner.nextLine());
                    } else return false;
                    break;
                default:
                    return false;
            }
            return true;
        } catch (InputMismatchException e) {
            System.out.println("❌ Невірний формат даних для цього поля.");
            safeNextLine(scanner);
            return false;
        }
    }
}