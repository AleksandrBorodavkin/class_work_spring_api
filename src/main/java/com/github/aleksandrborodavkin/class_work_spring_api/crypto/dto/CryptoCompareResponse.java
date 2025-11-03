package com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto;

import java.util.List;

public class CryptoCompareResponse {

    private List<CryptoResponse> cryptos;
    private String comparison;
    private long totalMarketCap;

    public CryptoCompareResponse(List<CryptoResponse> cryptos, String comparison, long totalMarketCap) {
        this.cryptos = cryptos;
        this.comparison = comparison;
        this.totalMarketCap = totalMarketCap;
    }

    // Getters and Setters

    public List<CryptoResponse> getCryptos() {
        return cryptos;
    }

    public void setCryptos(List<CryptoResponse> cryptos) {
        this.cryptos = cryptos;
    }

    public String getComparison() {
        return comparison;
    }

    public void setComparison(String comparison) {
        this.comparison = comparison;
    }

    public long getTotalMarketCap() {
        return totalMarketCap;
    }

    public void setTotalMarketCap(long totalMarketCap) {
        this.totalMarketCap = totalMarketCap;
    }
}
