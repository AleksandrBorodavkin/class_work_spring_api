package com.github.aleksandrborodavkin.class_work_spring_api.weather;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<?> getWeather(@RequestParam("city") String city,
                                        @RequestParam(value = "units", required = false) String units) {
        try {
            return weatherService.getWeather(city, units)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.badRequest().body(Map.of(
                            "error", "Не удалось получить погоду. Проверьте город и API ключ.")
                    ));
        } catch (Exception e) {
            System.out.println("[WeatherController] Ошибка: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }
}
