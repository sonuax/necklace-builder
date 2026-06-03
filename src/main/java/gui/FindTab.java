package gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Stone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Вкладка «Пошук за прозорістю» — пошук каменів у заданому діапазоні прозорості
 */
public class FindTab {
    private static final Logger logger = LoggerFactory.getLogger(FindTab.class);

    /**
     * Callback-інтерфейс для доступу до даних
     */
    public interface Callbacks {
        java.util.ArrayList<Stone> getStoneDatabase();
        ObservableList<Stone> getCurrentNecklaceStones();
        controller.StoneController getStoneController();
    }

    private ComboBox<String> findScopeBox;

    /**
     * Створює вміст вкладки «Пошук за прозорістю»
     */
    public VBox createTab(Callbacks callbacks) {
        VBox vbox = new VBox(15);
        Label st = new Label("> Пошук за прозорістю");
        st.getStyleClass().add("section-title");

        HBox findScopeRow = new HBox(10);
        findScopeRow.setAlignment(Pos.CENTER_LEFT);
        Label scopeLabel = new Label("Шукати в:");
        scopeLabel.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        findScopeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Усій програмі (База + Намисто)", "Тільки в Базі", "Тільки в Намисті"));
        findScopeBox.setValue("Усій програмі (База + Намисто)");
        findScopeBox.setStyle("-fx-font-size: 12px; -fx-pref-width: 250px;");
        findScopeRow.getChildren().addAll(scopeLabel, findScopeBox);

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        TextField min = new TextField("0");
        min.setPrefWidth(60);
        TextField max = new TextField("1");
        max.setPrefWidth(60);
        Button btn = new Button("Пошук");
        btn.getStyleClass().add("find-btn");
        row.getChildren().addAll(new Label("Від"), min, new Label("до"), max, btn);

        VBox results = new VBox(5);
        ScrollPane scrollPane = new ScrollPane(results);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        btn.setOnAction(e -> {
            results.getChildren().clear();
            try {
                double mn = Double.parseDouble(min.getText());
                double mx = Double.parseDouble(max.getText());

                List<Stone> sourceList = new ArrayList<>();
                String scope = findScopeBox.getValue();

                if ("Усій програмі (База + Намисто)".equals(scope)) {
                    Map<Integer, Stone> uniqueStones = new HashMap<>();
                    for (Stone s : callbacks.getStoneDatabase()) {
                        uniqueStones.put(s.getId(), s);
                    }
                    for (Stone s : callbacks.getCurrentNecklaceStones()) {
                        uniqueStones.put(s.getId(), s);
                    }
                    sourceList.addAll(uniqueStones.values());
                } else if ("Тільки в Базі".equals(scope)) {
                    sourceList.addAll(callbacks.getStoneDatabase());
                } else if ("Тільки в Намисті".equals(scope)) {
                    sourceList.addAll(callbacks.getCurrentNecklaceStones());
                }

                List<Stone> found = callbacks.getStoneController().filterDatabase(sourceList, mn, mx);
                for (Stone s : found) {
                    HBox item = new HBox(10);
                    item.getStyleClass().add("result-stone");
                    Region dot = new Region();
                    dot.setPrefSize(12, 12);
                    String colorHex = StoneResources.getColorHex(s);
                    dot.setStyle("-fx-background-color: " + colorHex + "; -fx-background-radius: 50%;");

                    String locationTag = "";
                    boolean inNecklace = callbacks.getCurrentNecklaceStones().contains(s);
                    boolean inDb = callbacks.getStoneDatabase().contains(s);
                    if (inNecklace && inDb) {
                        locationTag = " (База + Намисто)";
                    } else if (inNecklace) {
                        locationTag = " (Намисто)";
                    } else {
                        locationTag = " (База)";
                    }

                    item.getChildren().addAll(dot,
                            new Label(String.format("%s · %.2f%s", s.getName(), s.getTransparency(), locationTag)));
                    results.getChildren().add(item);
                }
            } catch (Exception ex) {
                logger.error("Помилка при пошуку за прозорістю: ", ex);
            }
        });

        vbox.getChildren().addAll(st, findScopeRow, row, scrollPane);
        return vbox;
    }
}
