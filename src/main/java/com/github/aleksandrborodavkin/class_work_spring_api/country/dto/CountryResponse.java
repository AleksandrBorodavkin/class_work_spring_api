package com.github.aleksandrborodavkin.class_work_spring_api.country.dto;

import java.util.List;

public class CountryResponse {

    private String name;
    private String capital;
    private long population;
    private double area;
    private String region;
    private List<String> languages;
    private String flagUrl;
    private List<String> currencies;

    // Constructors
    public CountryResponse() {
    }

    public CountryResponse(String name, String capital, long population, double area, String region, List<String> languages, String flagUrl, List<String> currencies) {
        this.name = name;
        this.capital = capital;
        this.population = population;
        this.area = area;
        this.region = region;
        this.languages = languages;
        this.flagUrl = flagUrl;
        this.currencies = currencies;
    }


    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCapital() {
        return capital;
    }

    public void setCapital(String capital) {
        this.capital = capital;
    }

    public long getPopulation() {
        return population;
    }

    public void setPopulation(long population) {
        this.population = population;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public String getFlagUrl() {
        return flagUrl;
    }

    public void setFlagUrl(String flagUrl) {
        this.flagUrl = flagUrl;
    }

    public List<String> getCurrencies() {
        return currencies;
    }

    public void setCurrencies(List<String> currencies) {
        this.currencies = currencies;
    }
}
