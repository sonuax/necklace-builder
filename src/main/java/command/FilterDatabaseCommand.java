package command;

import model.Stone;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FilterDatabaseCommand implements Command {
    private static final Logger logger = LogManager.getLogger(FilterDatabaseCommand.class);
    private final List<Stone> sourceDatabase;
    private final Predicate<Stone> filterPredicate;
    private List<Stone> resultList;

    public FilterDatabaseCommand(List<Stone> sourceDatabase, Predicate<Stone> filterPredicate) {
        this.sourceDatabase = sourceDatabase;
        this.filterPredicate = filterPredicate;
        this.resultList = new ArrayList<>();
    }

    @Override
    public void execute() {
        if (sourceDatabase == null || filterPredicate == null) {
            logger.warn("Неможливо відфільтрувати базу: null параметри.");
            return;
        }

        resultList = sourceDatabase.stream()
                .filter(filterPredicate)
                .collect(Collectors.toList());
        
        logger.info("Базу каменів відфільтровано. Знайдено: " + resultList.size());
    }

    public List<Stone> getResult() {
        return resultList;
    }
}
