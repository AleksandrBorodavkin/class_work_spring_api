package com.github.aleksandrborodavkin.class_work_spring_api.country.dto;

import java.util.List;

public class CountryListResponse {

    private List<CountryResponse> countries;
    private int totalResults;
    private String filterApplied;

    public CountryListResponse(List<CountryResponse> countries, int totalResults, String filterApplied) {
        this.countries = countries;
        this.totalResults = totalResults;
        this.filterApplied = filterApplied;
    }

    public List<CountryResponse> getCountries() {
        return countries;
    }

    public void setCountries(List<CountryResponse> countries) {
        this.countries = countries;
    }

    public int getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }

    public String getFilterApplied() {
        return filterApplied;
    }

    public void setFilterApplied(String filterApplied) {
        this.filterApplied = filterApplied;
    }
}
