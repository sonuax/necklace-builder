package gui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import command.DataSerializer;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import app.CurrencyService;
import model.*;
import repository.StoneRepository;
import repository.NecklaceRepository;
import service.NecklaceService;

import java.util.ArrayList;
import java.util.List;

/**
 * Головний клас додатку Necklace Builder Studio
 * Координує стан додатку та взаємодію між компонентами
 */
public class MainApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    private static final String DB_URL = repository.DatabaseConnector.getDbUrl();
    private StoneRepository stoneRepository;
    private NecklaceRepository necklaceRepository;
    private NecklaceService necklaceService;
    private controller.StoneController stoneController;
    private controller.NecklaceController necklaceController;

    // --- Application State ---
    private ArrayList<Stone> stoneDatabase;
    private List<Necklace> allNecklaces;
    private ObservableList<Stone> currentNecklaceStones = FXCollections.observableArrayList();
    private NecklaceBase currentBase;
    private String currentCurrency = "UAH";
    private int selectedNecklaceStoneIndex = -1;

    // --- UI Components ---
    private LeftPanel leftPanel;
    private DatabaseTab databaseTab;
    private FindTab findTab;
    private HistoryTab historyTab;

    @Override
    public void start(Stage primaryStage) {
        logger.info("Запуск додатку Necklace Builder Studio.");
        loadFonts();
        loadData();
        fetchCurrencyAsync();

        currentBase = new NecklaceBase("Срібний ланцюжок", 15.5, 800.0);

        // --- Build UI ---
        HBox root = new HBox(0);
        root.getStyleClass().add("root");

        // LEFT PANEL
        leftPanel = new LeftPanel();
        ScrollPane leftScrollPane = leftPanel.createPanel(createLeftPanelCallbacks());
        leftScrollPane.setPrefWidth(550);
        leftScrollPane.getStyleClass().add("left-panel");

        // RIGHT PANEL
        VBox rightPanel = createRightPanel();
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        rightPanel.getStyleClass().add("right-panel");

        root.getChildren().addAll(leftScrollPane, rightPanel);

        Scene scene = new Scene(root, 1100, 750);
        loadCSS(scene);

        primaryStage.setTitle("Necklace Builder — Studio");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> saveData());
        primaryStage.show();

        refreshAll();
    }

    // --- Right Panel (Tabs) ---

    private VBox createRightPanel() {
        VBox vbox = new VBox(15);
        Label title = new Label("Керування каменями");
        title.getStyleClass().add("right-title");

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("tab-pane");

        databaseTab = new DatabaseTab();
        findTab = new FindTab();
        historyTab = new HistoryTab();

        Tab dbTab = new Tab("База даних", databaseTab.createTab(createDatabaseTabCallbacks()));
        Tab findTabView = new Tab("Пошук за прозорістю", findTab.createTab(createFindTabCallbacks()));
        Tab historyTabView = new Tab("Історія намист", historyTab.createTab(createHistoryTabCallbacks()));
        dbTab.setClosable(false);
        findTabView.setClosable(false);
        historyTabView.setClosable(false);

        tabs.getTabs().addAll(dbTab, findTabView, historyTabView);
        vbox.getChildren().addAll(title, tabs);
        return vbox;
    }

    // --- Refresh All UI ---

    private void refreshAll() {
        leftPanel.updateStats();
        leftPanel.drawNecklace();
        leftPanel.updateCurrentStonesList();
        leftPanel.updateBaseButtons();
        databaseTab.updateStoneGrid("");
        historyTab.refreshHistoryList();
    }

    // --- Save / Load ---

    private void saveCurrentNecklace() {
        logger.info("Користувач натиснув кнопку збереження намиста.");
        try {
            necklaceController.saveCurrentNecklace(
                    currentNecklaceStones, currentBase, allNecklaces, stoneDatabase,
                    leftPanel.getDistancePercent());
            selectedNecklaceStoneIndex = -1;
            refreshAll();
            saveData();
            showAlert("Успіх", "Намисто збережено в історію!");
        } catch (IllegalStateException e) {
            logger.warn("Спроба зберегти порожнє намисто відхилена.");
            showAlert("Помилка", e.getMessage());
        } catch (Exception e) {
            logger.error("! Помилка при збереженні намиста в архіватор!", e);
            showAlert("Помилка", "Не вдалося зберегти намисто: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            logger.info("Завантаження бази каменів та історії намист.");
            stoneRepository = new StoneRepository(DB_URL);
            necklaceRepository = new NecklaceRepository(DB_URL);
            necklaceService = new NecklaceService(necklaceRepository, stoneRepository);
            stoneController = new controller.StoneController(necklaceService);
            necklaceController = new controller.NecklaceController(necklaceService);

            stoneDatabase = stoneRepository.loadAll();
            allNecklaces = necklaceRepository.loadAll();
            logger.info("Успішно завантажено {} каменів та {} намист.", stoneDatabase.size(), allNecklaces.size());
        } catch (Exception e) {
            logger.error("! Критична помилка при завантаженні даних!", e);
        }
    }

    private void saveData() {
        try {
            logger.info("Збереження бази каменів та історії намист на диск.");
            stoneRepository.saveAll(stoneDatabase);
            necklaceRepository.saveAll(allNecklaces);
            logger.info("Дані успішно збережено.");
        } catch (Exception e) {
            logger.error("! Критична помилка при збереженні даних!", e);
        }
    }

    // --- Helpers ---

    private void loadFonts() {
        try {
            javafx.scene.text.Font.loadFont(getClass().getResourceAsStream("/fonts/Cormorant-Regular.ttf"), 14);
            javafx.scene.text.Font.loadFont(getClass().getResourceAsStream("/fonts/Cormorant-Bold.ttf"), 14);
            logger.info("Шрифти Cormorant успішно завантажено.");
        } catch (Exception e) {
            logger.error("! Помилка при завантаженні шрифтів!", e);
        }
    }

    private void loadCSS(Scene scene) {
        try {
            String css = getClass().getResource("/gui/necklace-builder.css").toExternalForm();
            scene.getStylesheets().add(css);
            logger.info("CSS файли стилів успішно підключено.");
        } catch (Exception e) {
            logger.error("! Помилка при підключенні CSS стилів !", e);
            System.err.println("Could not load CSS: " + e.getMessage());
        }
    }

    private void fetchCurrencyAsync() {
        Thread currencyThread = new Thread(() -> {
            logger.info("Запуск асинхронного завантаження актуального курсу НБУ.");
            CurrencyService.fetchCurrentRate();
            javafx.application.Platform.runLater(this::refreshAll);
        });
        currencyThread.setDaemon(true);
        currencyThread.start();
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    // --- Callback Factories ---

    private LeftPanel.Callbacks createLeftPanelCallbacks() {
        return new LeftPanel.Callbacks() {
            @Override public ObservableList<Stone> getCurrentNecklaceStones() { return currentNecklaceStones; }
            @Override public ArrayList<Stone> getStoneDatabase() { return stoneDatabase; }
            @Override public NecklaceBase getCurrentBase() { return currentBase; }
            @Override public String getCurrentCurrency() { return currentCurrency; }
            @Override public void setCurrentCurrency(String currency) { currentCurrency = currency; }
            @Override public void setCurrentBase(NecklaceBase base) { currentBase = base; }
            @Override public int getSelectedNecklaceStoneIndex() { return selectedNecklaceStoneIndex; }
            @Override public void setSelectedNecklaceStoneIndex(int index) { selectedNecklaceStoneIndex = index; }
            @Override public void onDataChanged() { refreshAll(); }
            @Override public void saveCurrentNecklace() { MainApp.this.saveCurrentNecklace(); }
            @Override public void onCurrencyChanged() { refreshAll(); }
            @Override public controller.NecklaceController getNecklaceController() { return necklaceController; }
        };
    }

    private DatabaseTab.Callbacks createDatabaseTabCallbacks() {
        return new DatabaseTab.Callbacks() {
            @Override public ArrayList<Stone> getStoneDatabase() { return stoneDatabase; }
            @Override public ObservableList<Stone> getCurrentNecklaceStones() { return currentNecklaceStones; }
            @Override public String getCurrentCurrency() { return currentCurrency; }
            @Override public int getSelectedNecklaceStoneIndex() { return selectedNecklaceStoneIndex; }
            @Override public void setSelectedNecklaceStoneIndex(int index) { selectedNecklaceStoneIndex = index; }
            @Override public void onDataChanged() { refreshAll(); }
            @Override public controller.StoneController getStoneController() { return stoneController; }
            @Override public controller.NecklaceController getNecklaceController() { return necklaceController; }
        };
    }

    private FindTab.Callbacks createFindTabCallbacks() {
        return new FindTab.Callbacks() {
            @Override public ArrayList<Stone> getStoneDatabase() { return stoneDatabase; }
            @Override public ObservableList<Stone> getCurrentNecklaceStones() { return currentNecklaceStones; }
            @Override public controller.StoneController getStoneController() { return stoneController; }
        };
    }

    private HistoryTab.Callbacks createHistoryTabCallbacks() {
        return new HistoryTab.Callbacks() {
            @Override public List<Necklace> getAllNecklaces() { return allNecklaces; }
            @Override public ObservableList<Stone> getCurrentNecklaceStones() { return currentNecklaceStones; }
            @Override public String getCurrentCurrency() { return currentCurrency; }
            @Override public void setCurrentBase(NecklaceBase base) { currentBase = base; }
            @Override public void setStoneDistanceSlider(double value) { leftPanel.setDistanceSlider(value); }
            @Override public void onNecklaceLoaded() { refreshAll(); }
            @Override public void onDataChanged() { refreshAll(); }
            @Override public void saveData() { MainApp.this.saveData(); }
            @Override public controller.NecklaceController getNecklaceController() { return necklaceController; }
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
