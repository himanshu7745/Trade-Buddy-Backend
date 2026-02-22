package com.trading.service.implementation;

import com.trading.model.Coin;
import com.trading.repository.CoinRepository;
import com.trading.service.CoinService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

@Service
public class CoinServiceImplementation implements CoinService {
    private final CoinRepository coinRepository;
    private final ObjectMapper objectMapper;

    public CoinServiceImplementation(CoinRepository coinRepository, ObjectMapper objectMapper) {
        this.coinRepository = coinRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Coin> getCoinList(int page) throws Exception {
        String url = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&per_page=10&page=" + page;

        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return objectMapper.readValue(response.getBody(), new TypeReference<List<Coin>>() {});
        } catch (HttpClientErrorException | HttpServerErrorException e){
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getMarketChart(String coinId, int days) throws Exception {
        String url = "https://api.coingecko.com/api/v3/coins/" + coinId + "/market_chart?vs_currency=usd&days=" + days;

        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e){
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getCoinDetails(String coinId) throws Exception {

        String url = "https://api.coingecko.com/api/v3/coins/" + coinId;
        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<String> response =
                    restTemplate.exchange(url, HttpMethod.GET, null, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode market = root.path("market_data");

            Coin coin = new Coin();

            coin.setId(root.path("id").asText());
            coin.setName(root.path("name").asText());
            coin.setSymbol(root.path("symbol").asText());
            coin.setImage(root.path("image").path("large").asText(null));

            coin.setCurrentPrice(getUsdDouble(market, "current_price"));
            coin.setMarketCap(getUsdLong(market, "market_cap"));
            coin.setMarketCapRank(
                    market.path("market_cap_rank").isNull()
                            ? null
                            : market.path("market_cap_rank").asInt()
            );
            coin.setTotalVolume(getUsdLong(market, "total_volume"));

            coin.setHigh24h(getUsdDouble(market, "high_24h"));
            coin.setLow24h(getUsdDouble(market, "low_24h"));

            coin.setPriceChange24h(
                    market.path("price_change_24h").isNull()
                            ? null
                            : market.path("price_change_24h").asDouble()
            );

            coin.setPriceChangePercentage24h(
                    market.path("price_change_percentage_24h").isNull()
                            ? null
                            : market.path("price_change_percentage_24h").asDouble()
            );

            coin.setMarketCapChange24h(
                    market.path("market_cap_change_24h").isNull()
                            ? null
                            : market.path("market_cap_change_24h").asLong()
            );

            coin.setMarketCapChangePercentage24h(
                    market.path("market_cap_change_percentage_24h").isNull()
                            ? null
                            : market.path("market_cap_change_percentage_24h").asDouble()
            );

            coin.setCirculatingSupply(
                    market.path("circulating_supply").isNull()
                            ? null
                            : market.path("circulating_supply").asLong()
            );

            coin.setTotalSupply(
                    market.path("total_supply").isNull()
                            ? null
                            : market.path("total_supply").asLong()
            );

            coin.setMaxSupply(
                    market.path("max_supply").isNull()
                            ? null
                            : market.path("max_supply").asLong()
            );

            coin.setAth(getUsdDouble(market, "ath"));
            coin.setAtl(getUsdDouble(market, "atl"));

            coin.setAthChangePercentage(
                    market.path("ath_change_percentage").path("usd").isNull()
                            ? null
                            : market.path("ath_change_percentage").path("usd").asDouble()
            );

            coin.setAtlChangePercentage(
                    market.path("atl_change_percentage").path("usd").isNull()
                            ? null
                            : market.path("atl_change_percentage").path("usd").asDouble()
            );

            coinRepository.save(coin);
            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new Exception("CoinGecko API error: " + e.getMessage());
        }
    }


    @Override
    public Coin findById(String coinId) throws Exception {
        Optional<Coin> optionalCoin = coinRepository.findById(coinId);

        if (optionalCoin.isEmpty()) {
            throw new Exception("Coin not found");
        }
        return optionalCoin.get();
    }

    @Override
    public String searchCoin(String keyword) throws Exception {
        String url = "https://api.coingecko.com/api/v3/search?query=" + keyword;

        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e){
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getTop50CoinsByMarketCapRank() throws Exception {
        String url = "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&per_page=50&page=" + 1;

        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e){
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public String getTrendingCoins() throws Exception {
        String url = "https://api.coingecko.com/api/v3/search/trending";

        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<String> entity = new HttpEntity<>("parameters",headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e){
            throw new Exception(e.getMessage());
        }
    }
    private Double getUsdDouble(JsonNode node, String field) {
        JsonNode usd = node.path(field).path("usd");
        return usd.isMissingNode() || usd.isNull() ? null : usd.asDouble();
    }

    private Long getUsdLong(JsonNode node, String field) {
        JsonNode usd = node.path(field).path("usd");
        return usd.isMissingNode() || usd.isNull() ? null : usd.asLong();
    }

}
