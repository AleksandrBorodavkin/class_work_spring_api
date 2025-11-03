package com.github.aleksandrborodavkin.class_work_spring_api.country;

import com.github.aleksandrborodavkin.class_work_spring_api.country.dto.CountryApiResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.country.dto.CountryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CountryService {

    private static final String API_BASE_URL = "https://restcountries.com/v3.1/";
    private final RestTemplate restTemplate;

    @Autowired
    public CountryService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "countries", key = "'name_' + #name.toLowerCase()")
    public List<CountryResponse> searchCountriesByName(String name) {
        System.out.println("Request for country by name '" + name + "' from API");
        try {
            ResponseEntity<List<CountryApiResponse>> response = restTemplate.exchange(
                    API_BASE_URL + "name/" + name,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<CountryApiResponse>>() {}
            );
            List<CountryApiResponse> apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse.stream().map(this::mapToResponse).collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error fetching country data by name: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    @Cacheable(value = "countries", key = "'region_' + #region.toLowerCase()")
    public List<CountryResponse> getCountriesByRegion(String region) {
        System.out.println("Request for countries in region '" + region + "' from API");
        try {
            ResponseEntity<List<CountryApiResponse>> response = restTemplate.exchange(
                    API_BASE_URL + "region/" + region,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<CountryApiResponse>>() {}
            );
            List<CountryApiResponse> apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse.stream().map(this::mapToResponse).collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error fetching country data by region: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    public List<CountryResponse> getCountriesByPopulation(long min, long max) {
        List<CountryApiResponse> allCountries = getAllCountries();
        return allCountries.stream()
                .filter(country -> country.getPopulation() >= min && country.getPopulation() <= max)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "countries", key = "'all'")
    public List<CountryApiResponse> getAllCountries() {
        System.out.println("Request for all countries from API");
        try {
            ResponseEntity<List<CountryApiResponse>> response = restTemplate.exchange(
                    API_BASE_URL + "all",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<CountryApiResponse>>() {}
            );
            List<CountryApiResponse> apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse;
            }
        } catch (Exception e) {
            System.err.println("Error fetching all countries data: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    private CountryResponse mapToResponse(CountryApiResponse apiResponse) {
        CountryResponse response = new CountryResponse();
        if (apiResponse.getName() != null) {
            response.setName(apiResponse.getName().getCommon());
        }
        if (apiResponse.getCapital() != null && !apiResponse.getCapital().isEmpty()) {
            response.setCapital(apiResponse.getCapital().get(0));
        }
        response.setPopulation(apiResponse.getPopulation());
        response.setArea(apiResponse.getArea());
        response.setRegion(apiResponse.getRegion());
        if (apiResponse.getLanguages() != null) {
            response.setLanguages(new ArrayList<>(apiResponse.getLanguages().values()));
        }
        if (apiResponse.getFlags() != null) {
            response.setFlagUrl(apiResponse.getFlags().getPng());
        }
        if (apiResponse.getCurrencies() != null) {
            response.setCurrencies(apiResponse.getCurrencies().values().stream()
                    .map(c -> c.getName() + " (" + c.getSymbol() + ")")
                    .collect(Collectors.toList()));
        }
        return response;
    }
}
