package com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto;

public record UserResponse(
        String id, // uuid
        String gender,
        String fullName,
        String email,
        String username,
        int age,
        String phone,
        String country,
        String city,
        String pictureUrl,
        String nationality
) {}
