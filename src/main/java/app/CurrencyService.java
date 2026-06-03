package app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CurrencyService {
    private static final String API_URL = "https://bank.gov.ua/NBUStatService/v1/statdirectory/exchange?valcode=USD&json";
    private static double usdToUahRate = 41.0; // Дефолтний курс на випадок, якщо немає інтернету

    public static void fetchCurrentRate() {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            if (connection.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String json = response.toString();
                int rateIndex = json.indexOf("\"rate\":");
                if (rateIndex != -1) {
                    int commaIndex = json.indexOf(",", rateIndex);
                    if (commaIndex == -1) {
                        commaIndex = json.indexOf("}", rateIndex);
                    }
                    String rateStr = json.substring(rateIndex + 7, commaIndex).trim();
                    usdToUahRate = Double.parseDouble(rateStr);
                    System.out.println("Актуальний курс НБУ завантажено: " + usdToUahRate);
                }
            }
        } catch (Exception e) {
            System.out.println("Не вдалося завантажити курс через API, використовуємо за замовчуванням: " + usdToUahRate);
        }
    }

    public static double getRate() {
        return usdToUahRate;
    }
}
