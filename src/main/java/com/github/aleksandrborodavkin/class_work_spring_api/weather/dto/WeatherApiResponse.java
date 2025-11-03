package com.github.aleksandrborodavkin.class_work_spring_api.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherApiResponse(
        @JsonProperty("name") String name,
        @JsonProperty("main") Main main,
        @JsonProperty("weather") List<Weather> weather,
        @JsonProperty("wind") Wind wind
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Main(
            @JsonProperty("temp") double temp,
            @JsonProperty("humidity") int humidity,
            @JsonProperty("pressure") int pressure
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Weather(
            @JsonProperty("description") String description,
            @JsonProperty("icon") String icon
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Wind(
            @JsonProperty("speed") double speed
    ) {}
}
