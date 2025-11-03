package com.github.aleksandrborodavkin.class_work_spring_api.randomuser.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RandomUserApiResponse(
        @JsonProperty("results") List<User> results,
        @JsonProperty("info") Info info
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Info(
            @JsonProperty("seed") String seed,
            @JsonProperty("results") int results,
            @JsonProperty("page") int page,
            @JsonProperty("version") String version
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record User(
            @JsonProperty("gender") String gender,
            @JsonProperty("name") Name name,
            @JsonProperty("location") Location location,
            @JsonProperty("email") String email,
            @JsonProperty("login") Login login,
            @JsonProperty("dob") Dob dob,
            @JsonProperty("phone") String phone,
            @JsonProperty("cell") String cell,
            @JsonProperty("picture") Picture picture,
            @JsonProperty("nat") String nat
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Name(
            @JsonProperty("title") String title,
            @JsonProperty("first") String first,
            @JsonProperty("last") String last
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Location(
            @JsonProperty("street") Street street,
            @JsonProperty("city") String city,
            @JsonProperty("state") String state,
            @JsonProperty("country") String country,
            @JsonProperty("postcode") String postcode
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Street(
            @JsonProperty("number") int number,
            @JsonProperty("name") String name
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Login(
            @JsonProperty("uuid") String uuid,
            @JsonProperty("username") String username
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Dob(
            @JsonProperty("date") String date,
            @JsonProperty("age") int age
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Picture(
            @JsonProperty("large") String large,
            @JsonProperty("medium") String medium,
            @JsonProperty("thumbnail") String thumbnail
    ) {}
}