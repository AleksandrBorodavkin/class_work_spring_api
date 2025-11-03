package com.github.aleksandrborodavkin.class_work_spring_api.randomuser;

import com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto.UserListResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class RandomUserController {

    private final RandomUserService service;

    public RandomUserController(RandomUserService service) {
        this.service = service;
    }

    @GetMapping("/random")
    public ResponseEntity<?> random(@RequestParam(value = "count", required = false) Integer count) {
        try {
            return service.getRandomUsers(count)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.internalServerError().body(Map.of("error", "Не удалось получить данные")));
        } catch (Exception e) {
            System.out.println("[RandomUserController] Ошибка: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }

    @GetMapping("/random/by-gender")
    public ResponseEntity<?> byGender(@RequestParam("gender") String gender,
                                      @RequestParam(value = "count", required = false) Integer count) {
        try {
            return service.getByGender(gender, count)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.badRequest().body(Map.of("error", "Неверные параметры")));
        } catch (Exception e) {
            System.out.println("[RandomUserController] Ошибка: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }

    @GetMapping("/random/by-nationality")
    public ResponseEntity<?> byNationality(@RequestParam("nat") String nat,
                                           @RequestParam(value = "count", required = false) Integer count) {
        try {
            return service.getByNationality(nat, count)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.badRequest().body(Map.of("error", "Неверные параметры")));
        } catch (Exception e) {
            System.out.println("[RandomUserController] Ошибка: " + e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }
}
