package com.github.aleksandrborodavkin.class_work_spring_api.weather;

import com.github.aleksandrborodavkin.class_work_spring_api.weather.dto.WeatherApiResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.weather.dto.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Locale;
import java.util.Optional;

@Service
public class WeatherService {

    private final RestTemplate restTemplate;

    // API key is read from environment; do not commit to repo
    private final String apiKeyEnv;

    public WeatherService(RestTemplate restTemplate, @Value("${OPENWEATHER_API_KEY:}") String apiKeyFromProps) {
        this.restTemplate = restTemplate;
        // Prefer environment variable; fallback to property if explicitly set externally
        String env = System.getenv("OPENWEATHER_API_KEY");
        this.apiKeyEnv = (env != null && !env.isBlank()) ? env : (apiKeyFromProps == null ? "" : apiKeyFromProps);
    }

    @Cacheable(value = "weather", key = "#city.toLowerCase() + '_' + #units")
    public Optional<WeatherResponse> getWeather(String city, String units) {
        if (city == null || city.isBlank()) {
            return Optional.empty();
        }
        if (apiKeyEnv == null || apiKeyEnv.isBlank()) {
            System.out.println("[WeatherService] OPENWEATHER_API_KEY не задан. Установите переменную окружения.");
            return Optional.empty();
        }

        try {
            String url = buildUrl(city, units);
            System.out.println("[WeatherService] Запрос из API: " + url);
            ResponseEntity<WeatherApiResponse> response = restTemplate.getForEntity(url, WeatherApiResponse.class);
            WeatherApiResponse body = response.getBody();
            if (body == null) return Optional.empty();
            return Optional.of(map(body));
        } catch (HttpClientErrorException e) {
            System.out.println("[WeatherService] Ошибка клиента: " + e.getStatusCode() + " - " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[WeatherService] Ошибка при запросе: " + e.getMessage());
        }
        return Optional.empty();
    }

    private String buildUrl(String city, String units) {
        String u = (units == null || units.isBlank()) ? "metric" : units;
        return "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKeyEnv + "&units=" + u;
    }

    private WeatherResponse map(WeatherApiResponse api) {
        String description = (api.weather() != null && !api.weather().isEmpty()) ? api.weather().get(0).description() : null;
        String icon = (api.weather() != null && !api.weather().isEmpty()) ? api.weather().getFirst().icon() : null;
        double temp = api.main() != null ? api.main().temp() : 0.0;
        int humidity = api.main() != null ? api.main().humidity() : 0;
        double wind = api.wind() != null ? api.wind().speed() : 0.0;
        return new WeatherResponse(api.name(), temp, description, humidity, wind, icon);
    }
}
