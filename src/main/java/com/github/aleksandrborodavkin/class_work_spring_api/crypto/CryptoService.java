package com.github.aleksandrborodavkin.class_work_spring_api.crypto;

import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoApiResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoSearchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CryptoService {

    private static final String API_BASE_URL = "https://api.coingecko.com/api/v3/";
    private final RestTemplate restTemplate;

    @Autowired
    public CryptoService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "crypto", key = "'price_' + #ids.toLowerCase()")
    public List<CryptoResponse> getCryptoPrices(String ids) {
        System.out.println("Request for crypto prices '" + ids + "' from API");
        try {
            String url = API_BASE_URL + "coins/markets?vs_currency=usd&ids=" + ids;
            ResponseEntity<List<CryptoApiResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<CryptoApiResponse>>() {}
            );
            List<CryptoApiResponse> apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse.stream().map(this::mapToResponse).collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error fetching crypto prices: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    @Cacheable(value = "crypto", key = "'top_' + #limit")
    public List<CryptoResponse> getTopCryptos(int limit) {
        System.out.println("Request for top " + limit + " cryptos from API");
        try {
            String url = API_BASE_URL + "coins/markets?vs_currency=usd&order=market_cap_desc&per_page=" + limit + "&page=1";
            ResponseEntity<List<CryptoApiResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<CryptoApiResponse>>() {}
            );
            List<CryptoApiResponse> apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse.stream().map(this::mapToResponse).collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Error fetching top cryptos: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    @Cacheable(value = "crypto", key = "'search_' + #query.toLowerCase()")
    public CryptoSearchResponse searchCryptos(String query) {
        System.out.println("Request for crypto search '" + query + "' from API");
        try {
            String url = API_BASE_URL + "search?query=" + query;
            ResponseEntity<CryptoSearchResponse> response = restTemplate.getForEntity(url, CryptoSearchResponse.class);
            CryptoSearchResponse apiResponse = response.getBody();
            if (apiResponse != null) {
                return apiResponse;
            }
        } catch (Exception e) {
            System.err.println("Error searching cryptos: " + e.getMessage());
        }
        return new CryptoSearchResponse();
    }

    private CryptoResponse mapToResponse(CryptoApiResponse apiResponse) {
        CryptoResponse response = new CryptoResponse();
        response.setId(apiResponse.getId());
        response.setSymbol(apiResponse.getSymbol());
        response.setName(apiResponse.getName());
        response.setImageUrl(apiResponse.getImage());
        response.setCurrentPrice(apiResponse.getCurrentPrice());
        response.setPriceChange24h(apiResponse.getPriceChange24h());
        response.setPriceChangePercentage24h(apiResponse.getPriceChangePercentage24h());
        response.setMarketCap(apiResponse.getMarketCap());
        response.setMarketCapRank(apiResponse.getMarketCapRank());
        return response;
    }
}
