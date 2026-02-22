package com.trading.controller;

import com.trading.model.Coin;
import com.trading.service.CoinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/coins")
public class CoinController {
    private final CoinService coinService;
    private final ObjectMapper objectMapper;

    public CoinController(CoinService coinService, ObjectMapper objectMapper) {
        this.coinService = coinService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    ResponseEntity<List<Coin>> getAllCoins(
            @RequestParam(name = "page", defaultValue = "1") int page
    ) throws Exception{

        List<Coin> coinList = coinService.getCoinList(page);
        return ResponseEntity.ok(coinList);
    }

    @GetMapping("/{coinId}/chart")
    ResponseEntity<?> getMarketChart(
            @PathVariable String coinId,
            @RequestParam("days")  int days
    ) throws Exception{

        String marketChart = coinService.getMarketChart(coinId,days);
        JsonNode jsonNode = objectMapper.readTree(marketChart);
        return ResponseEntity.ok(jsonNode);
    }

    @GetMapping("/search")
    ResponseEntity<?> searchCoins(
            @RequestParam("q") String keyword
    ) throws Exception {
        String coin = coinService.searchCoin(keyword);
        JsonNode jsonNode = objectMapper.readTree(coin);
        return ResponseEntity.ok(jsonNode);
    }

    @GetMapping("/top50")
    ResponseEntity<?> getTop50CoinByMarketCapRank() throws Exception {
        String coin = coinService.getTop50CoinsByMarketCapRank();
        JsonNode jsonNode = objectMapper.readTree(coin);
        return ResponseEntity.ok(jsonNode);
    }

    @GetMapping("/trending")
    ResponseEntity<?> getTrendingCoins() throws Exception {
        String coin = coinService.getTrendingCoins();
        JsonNode jsonNode = objectMapper.readTree(coin);
        return ResponseEntity.ok(jsonNode);
    }

    @GetMapping("/details/{coinId}")
    ResponseEntity<?> getCoinDetails(@PathVariable String coinId) throws Exception{
        String coin = coinService.getCoinDetails(coinId);
        JsonNode jsonNode = objectMapper.readTree(coin);
        return ResponseEntity.ok(jsonNode);
    }

}
