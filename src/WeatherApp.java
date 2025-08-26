import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

/**
 * A complete weather application that fetches data from the OpenWeatherMap API.
 * This file combines the WeatherService logic and the WeatherData model.
 *
 * NOTE: This code requires the external libraries OkHttp and Gson.
 * If you are seeing "package does not exist" errors, you need to add these
 * libraries to your project's build path (e.g., using Maven or Gradle).
 *
 * For OkHttp, you might need to include the 'okhttp-bom' dependency to
 * ensure all necessary sub-packages are found correctly.
 */
public class WeatherApp {

    // --- WeatherService Logic ---
    private static final String API_KEY = "5f5947aae2dbcc57a13ca26c6ba9f47d";
     // ⚠️ IMPORTANT: Replace with your OpenWeatherMap API key
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather?";

    private final OkHttpClient client;
    private final Gson gson;

    public WeatherApp() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    /**
     * Fetches weather data for a given city by making an HTTP GET request.
     *
     * @param city The name of the city.
     * @return A WeatherData object containing the parsed weather forecast.
     * @throws IOException If the network request fails or the response is not successful.
     */
    public WeatherData getWeatherByCity(String city) throws IOException {
        if (API_KEY.equals("YOUR_API_KEY")) {
            throw new IllegalArgumentException("API Key not set. Please replace 'YOUR_API_KEY' with your actual key.");
        }

        // Construct the full URL for the API request
        String url = String.format("%sq=%s&appid=%s&units=metric", BASE_URL, city, API_KEY);
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // Improved error handling for common HTTP error codes
                if (response.code() == 401) {
                    throw new IOException("Authentication failed. Check if your API key is correct.");
                } else if (response.code() == 404) {
                    throw new IOException("City not found. Please check the city name.");
                } else {
                    throw new IOException("Unexpected HTTP response code: " + response.code() + " - " + response.message());
                }
            }
            // Parse the JSON response into the WeatherData object using Gson
            assert response.body() != null;
            String json = response.body().string();
            return gson.fromJson(json, WeatherData.class);
        }
    }

    // --- WeatherData Model Classes ---

    /**
     * The main data model class that represents the entire JSON response from the API.
     * The @SerializedName annotation maps the JSON key to the Java field name.
     */
    public static class WeatherData {
        @SerializedName("name")
        private String cityName;

        @SerializedName("main")
        private MainData main;

        @SerializedName("weather")
        private WeatherInfo[] weather;

        public String getCityName() {
            return cityName;
        }

        public MainData getMain() {
            return main;
        }

        public WeatherInfo[] getWeather() {
            return weather;
        }

        public static class MainData {
            private double temp;
            private double feels_like;
            private int humidity;

            public double getTemp() {
                return temp;
            }

            public double getFeelsLike() {
                return feels_like;
            }

            public int getHumidity() {
                return humidity;
            }
        }

        public static class WeatherInfo {
            private String description;
            private String icon;

            public String getDescription() {
                return description;
            }

            public String getIcon() {
                return icon;
            }
        }
    }

    // --- Main Method for Execution ---

    public static void main(String[] args) {
        WeatherApp app = new WeatherApp();
        try {
            // Test the application by fetching weather for a city.
            // Replace "London" with any city you want.
            WeatherData data = app.getWeatherByCity("Hydrabad");

            if (data != null) {
                System.out.println("Weather for: " + data.getCityName());

                // Get the main weather info
                if (data.getMain() != null) {
                    System.out.println("Temperature: " + data.getMain().getTemp() + "°C");
                    System.out.println("Feels Like: " + data.getMain().getFeelsLike() + "°C");
                    System.out.println("Humidity: " + data.getMain().getHumidity() + "%");
                }

                // Get the weather description
                if (data.getWeather() != null && data.getWeather().length > 0) {
                    System.out.println("Description: " + data.getWeather()[0].getDescription());
                }

            } else {
                System.out.println("Failed to retrieve weather data.");
            }
        } catch (IOException e) {
            System.err.println("An error occurred while fetching weather data: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        }
    }
}
