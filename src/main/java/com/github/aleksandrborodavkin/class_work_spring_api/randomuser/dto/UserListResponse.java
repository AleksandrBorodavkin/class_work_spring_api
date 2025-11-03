package com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto;

import java.util.List;
import java.util.Map;

public record UserListResponse(
        List<UserResponse> users,
        int totalResults,
        Map<String, String> filters
) {}
