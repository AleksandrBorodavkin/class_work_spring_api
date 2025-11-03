package com.github.aleksandrborodavkin.class_work_spring_api.randomuser;

import com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto.RandomUserApiResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto.UserListResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto.UserResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class RandomUserService {

    private final RestTemplate restTemplate;

    public RandomUserService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "randomUsers", key = "'random_' + #count")
    public Optional<UserListResponse> getRandomUsers(Integer count) {
        int c = safeCount(count);
        return getFromApi(buildUrl(c, null, null), filtersMap("count", String.valueOf(c)));
    }

    @Cacheable(value = "randomUsers", key = "'gender_' + #gender + '_' + #count")
    public Optional<UserListResponse> getByGender(String gender, Integer count) {
        int c = safeCount(count);
        String g = safeStr(gender);
        return getFromApi(buildUrl(c, g, null), filtersMap("gender", g, "count", String.valueOf(c)));
    }

    @Cacheable(value = "randomUsers", key = "'nat_' + #nat + '_' + #count")
    public Optional<UserListResponse> getByNationality(String nat, Integer count) {
        int c = safeCount(count);
        String n = safeStr(nat);
        return getFromApi(buildUrl(c, null, n), filtersMap("nat", n, "count", String.valueOf(c)));
    }

    private Optional<UserListResponse> getFromApi(String url, Map<String, String> filters) {
        try {
            System.out.println("[RandomUserService] Запрос из API: " + url);
            ResponseEntity<RandomUserApiResponse> resp = restTemplate.getForEntity(url, RandomUserApiResponse.class);
            RandomUserApiResponse body = resp.getBody();
            if (body == null || body.results() == null) return Optional.empty();
            List<UserResponse> users = body.results().stream().map(this::map).collect(Collectors.toList());
            UserListResponse list = new UserListResponse(users, users.size(), filters);
            return Optional.of(list);
        } catch (Exception e) {
            System.out.println("[RandomUserService] Ошибка при запросе: " + e.getMessage());
            return Optional.empty();
        }
    }

    private String buildUrl(int count, String gender, String nat) {
        StringBuilder sb = new StringBuilder("https://randomuser.me/api/?results=").append(count);
        if (gender != null && !gender.isBlank()) {
            sb.append("&gender=").append(gender);
        }
        if (nat != null && !nat.isBlank()) {
            sb.append("&nat=").append(nat);
        }
        return sb.toString();
    }

    private int safeCount(Integer count) {
        int c = (count == null) ? 10 : count;
        if (c < 1) c = 1;
        if (c > 5000) c = 5000; // avoid excessive
        return c;
    }

    private String safeStr(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ROOT); }

    private Map<String, String> filtersMap(String... kv) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return map;
    }

    private UserResponse map(RandomUserApiResponse.User u) {
        String id = u.login() != null ? u.login().uuid() : null;
        String gender = u.gender();
        String first = (u.name() != null ? u.name().first() : null);
        String last = (u.name() != null ? u.name().last() : null);
        String fullName = String.join(" ", Stream.of(first, last).filter(Objects::nonNull).toList());
        String email = u.email();
        String username = u.login() != null ? u.login().username() : null;
        int age = u.dob() != null ? u.dob().age() : 0;
        String phone = u.phone();
        String country = u.location() != null ? u.location().country() : null;
        String city = u.location() != null ? u.location().city() : null;
        String pictureUrl = u.picture() != null ? u.picture().medium() : null;
        String nationality = u.nat();
        return new UserResponse(id, gender, fullName, email, username, age, phone, country, city, pictureUrl, nationality);
    }
}
