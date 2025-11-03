package com.github.aleksandrborodavkin.class_work_spring_api.crypto;

import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoCompareResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoResponse;
import com.github.aleksandrborodavkin.class_work_spring_api.crypto.dto.CryptoSearchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final CryptoService cryptoService;

    @Autowired
    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @GetMapping("/price")
    public ResponseEntity<List<CryptoResponse>> getCryptoPrices(@RequestParam String ids) {
        List<CryptoResponse> prices = cryptoService.getCryptoPrices(ids);
        return ResponseEntity.ok(prices);
    }

    @GetMapping("/top")
    public ResponseEntity<List<CryptoResponse>> getTopCryptos(@RequestParam(defaultValue = "10") int limit) {
        List<CryptoResponse> topCryptos = cryptoService.getTopCryptos(limit);
        return ResponseEntity.ok(topCryptos);
    }

    @GetMapping("/search")
    public ResponseEntity<CryptoSearchResponse> searchCryptos(@RequestParam String query) {
        CryptoSearchResponse searchResult = cryptoService.searchCryptos(query);
        return ResponseEntity.ok(searchResult);
    }

    @GetMapping("/compare")
    public ResponseEntity<CryptoCompareResponse> compareCryptos(@RequestParam String ids) {
        List<CryptoResponse> cryptos = cryptoService.getCryptoPrices(ids);
        if (cryptos.size() < 2) {
            return ResponseEntity.badRequest().build();
        }

        long totalMarketCap = cryptos.stream().mapToLong(CryptoResponse::getMarketCap).sum();

        CryptoResponse mostExpensive = cryptos.stream().max(Comparator.comparing(CryptoResponse::getCurrentPrice)).get();
        CryptoResponse biggestGainer = cryptos.stream().max(Comparator.comparing(CryptoResponse::getPriceChangePercentage24h)).get();
        CryptoResponse highestMarketCap = cryptos.stream().max(Comparator.comparing(CryptoResponse::getMarketCap)).get();

        String comparison = String.format(
                "Comparison: %s is the most expensive at $%.2f. %s has the highest 24h gain of %.2f%%. %s has the largest market cap of $%d.",
                mostExpensive.getName(), mostExpensive.getCurrentPrice(),
                biggestGainer.getName(), biggestGainer.getPriceChangePercentage24h(),
                highestMarketCap.getName(), highestMarketCap.getMarketCap()
        );

        CryptoCompareResponse response = new CryptoCompareResponse(cryptos, comparison, totalMarketCap);
        return ResponseEntity.ok(response);
    }
}
