package app;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyServiceTest {

    @Test
    @DisplayName("CurrencyService: перевірка отримання та оновлення курсу валют")
    void testCurrencyService() {
        // Отримуємо початковий курс
        double initialRate = CurrencyService.getRate();
        assertTrue(initialRate > 0.0, "Початковий курс має бути більше нуля");

        // Викликаємо оновлення курсу з НБУ
        assertDoesNotThrow(() -> {
            CurrencyService.fetchCurrentRate();
        });

        // Перевіряємо, що оновлення курс залишається валідним
        double currentRate = CurrencyService.getRate();
        assertTrue(currentRate > 0.0, "Курс після запиту має бути більше нуля");
        
        // друга спроба, щоб переконатись
        double rateCheck = CurrencyService.getRate();
        assertEquals(currentRate, rateCheck, 0.001);
    }
}
