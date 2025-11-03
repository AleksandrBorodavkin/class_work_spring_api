package com.github.aleksandrborodavkin.class_work_spring_api.country;

import com.github.aleksandrborodavkin.class_work_spring_api.country.dto.CountryListResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.country.dto.CountryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService countryService;

    @Autowired
    public CountryController(CountryService countryService) {
        this.countryService = countryService;
    }

    @GetMapping("/search")
    public ResponseEntity<CountryListResponse> searchCountriesByName(@RequestParam String name) {
        List<CountryResponse> countries = countryService.searchCountriesByName(name);
        return ResponseEntity.ok(new CountryListResponse(countries, countries.size(), "name=" + name));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<CountryListResponse> getCountriesByRegion(@PathVariable String region) {
        List<CountryResponse> countries = countryService.getCountriesByRegion(region);
        return ResponseEntity.ok(new CountryListResponse(countries, countries.size(), "region=" + region));
    }

    @GetMapping("/population")
    public ResponseEntity<CountryListResponse> getCountriesByPopulation(
            @RequestParam long min, @RequestParam long max) {
        List<CountryResponse> countries = countryService.getCountriesByPopulation(min, max);
        return ResponseEntity.ok(new CountryListResponse(countries, countries.size(), "population_min=" + min + ", population_max=" + max));
    }
}
