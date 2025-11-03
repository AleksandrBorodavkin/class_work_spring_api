package com.github.aleksandrborodavkin.class_work_spring_api.weather.dto;

public record WeatherResponse(
        String city,
        double temperature,
        String description,
        int humidity,
        double windSpeed,
        String icon
) {}
