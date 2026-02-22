package com.trading.service.implementation;

import com.trading.dto.response.ChatbotResponse;
import com.trading.model.User;
import com.trading.service.ChatbotService;
import com.trading.service.CoinService;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatbotServiceImplementation implements ChatbotService {
    private static final int MAX_MESSAGE_LENGTH = 280;
    private static final Pattern PRICE_OF_PATTERN =
            Pattern.compile("price(?:\\s+of)?\\s+([a-zA-Z0-9\\-\\s]{2,30})", Pattern.CASE_INSENSITIVE);

    private final CoinService coinService;
    private final ObjectMapper objectMapper;

    public ChatbotServiceImplementation(CoinService coinService, ObjectMapper objectMapper) {
        this.coinService = coinService;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatbotResponse generateResponse(User user, String message) {
        String sanitizedMessage = sanitizeMessage(message);
        if (sanitizedMessage.isBlank()) {
            return buildResponse(
                    "Ask about market prices, trending coins, portfolio, wallet, or placing orders.",
                    defaultSuggestions()
            );
        }

        String lowerCaseMessage = sanitizedMessage.toLowerCase(Locale.ROOT);

        if (isGreeting(lowerCaseMessage)) {
            String firstName = getFirstName(user);
            return buildResponse(
                    "Hi " + firstName + ". I can help with coin prices, top movers, and Trade Buddy actions.",
                    defaultSuggestions()
            );
        }

        if (containsAny(lowerCaseMessage, "help", "what can you do", "commands")) {
            return buildResponse(
                    "You can ask: price of bitcoin, trending coins, top gainers, top losers, portfolio help, wallet help, or how to place an order.",
                    defaultSuggestions()
            );
        }

        if (containsAny(lowerCaseMessage, "trending")) {
            return buildTrendingResponse();
        }

        if (containsAny(lowerCaseMessage, "gainer", "top gain")) {
            return buildMoversResponse(true);
        }

        if (containsAny(lowerCaseMessage, "loser", "decline")) {
            return buildMoversResponse(false);
        }

        if (containsAny(lowerCaseMessage, "portfolio", "assets")) {
            return buildResponse(
                    "Open Portfolio to review your holdings, quantity, and current value. Use Trade on a coin page to buy or sell.",
                    List.of("Open my portfolio", "Price of ethereum", "Top gainers")
            );
        }

        if (containsAny(lowerCaseMessage, "wallet", "balance", "withdraw", "transfer")) {
            return buildResponse(
                    "Wallet supports add money, withdrawal, and transfer. Keep enough balance before placing buy orders.",
                    List.of("Open wallet", "How to withdraw", "How to transfer funds")
            );
        }

        String coinQuery = extractCoinQuery(sanitizedMessage);
        if (coinQuery != null) {
            return buildCoinPriceResponse(coinQuery);
        }

        return buildResponse(
                "I couldn't fully match that request. Try asking for a coin price, trending coins, or top movers.",
                defaultSuggestions()
        );
    }

    private ChatbotResponse buildTrendingResponse() {
        try {
            String trendingData = coinService.getTrendingCoins();
            JsonNode coinsNode = objectMapper.readTree(trendingData).path("coins");

            List<String> coinNames = new ArrayList<>();
            for (JsonNode coinNode : coinsNode) {
                JsonNode itemNode = coinNode.path("item");
                String name = itemNode.path("name").asText("");
                String symbol = itemNode.path("symbol").asText("");
                if (!name.isBlank()) {
                    coinNames.add(symbol.isBlank() ? name : name + " (" + symbol.toUpperCase(Locale.ROOT) + ")");
                }
                if (coinNames.size() == 5) {
                    break;
                }
            }

            if (coinNames.isEmpty()) {
                return buildResponse(
                        "I couldn't fetch trending data right now. Please try again in a moment.",
                        defaultSuggestions()
                );
            }

            return buildResponse(
                    "Trending now: " + String.join(", ", coinNames) + ". This is market data, not financial advice.",
                    List.of("Top gainers", "Top losers", "Price of bitcoin")
            );
        } catch (Exception exception) {
            return buildResponse(
                    "Market service is temporarily unavailable. Please try again shortly.",
                    defaultSuggestions()
            );
        }
    }

    private ChatbotResponse buildMoversResponse(boolean gainers) {
        try {
            String topCoins = coinService.getTop50CoinsByMarketCapRank();
            JsonNode topCoinsNode = objectMapper.readTree(topCoins);

            List<JsonNode> coinNodes = new ArrayList<>();
            for (JsonNode coinNode : topCoinsNode) {
                if (coinNode.path("price_change_percentage_24h").isNumber()) {
                    coinNodes.add(coinNode);
                }
            }

            Comparator<JsonNode> comparator = Comparator.comparingDouble(
                    coinNode -> coinNode.path("price_change_percentage_24h").asDouble()
            );
            coinNodes.sort(gainers ? comparator.reversed() : comparator);

            List<String> items = new ArrayList<>();
            int limit = Math.min(3, coinNodes.size());
            for (int index = 0; index < limit; index++) {
                JsonNode coinNode = coinNodes.get(index);
                String symbol = coinNode.path("symbol").asText("").toUpperCase(Locale.ROOT);
                double change = coinNode.path("price_change_percentage_24h").asDouble();
                items.add(symbol + " " + String.format(Locale.US, "%.2f%%", change));
            }

            if (items.isEmpty()) {
                return buildResponse(
                        "I couldn't calculate market movers right now.",
                        defaultSuggestions()
                );
            }

            String direction = gainers ? "Top gainers" : "Top losers";
            return buildResponse(
                    direction + " (24h): " + String.join(", ", items) + ". This is market data, not financial advice.",
                    List.of("Trending coins", "Price of ethereum", "How to place an order")
            );
        } catch (Exception exception) {
            return buildResponse(
                    "Unable to load market movers right now. Please try again soon.",
                    defaultSuggestions()
            );
        }
    }

    private ChatbotResponse buildCoinPriceResponse(String coinQuery) {
        try {
            String searchResponse = coinService.searchCoin(coinQuery);
            JsonNode coinsNode = objectMapper.readTree(searchResponse).path("coins");
            if (!coinsNode.isArray() || coinsNode.isEmpty()) {
                return buildResponse(
                        "I couldn't find that coin. Try another symbol or full coin name.",
                        List.of("Price of bitcoin", "Price of solana", "Trending coins")
                );
            }

            JsonNode coinNode = coinsNode.get(0);
            String coinId = coinNode.path("id").asText("");
            if (coinId.isBlank()) {
                return buildResponse("I couldn't resolve the coin identifier.", defaultSuggestions());
            }

            String detailsResponse = coinService.getCoinDetails(coinId);
            JsonNode detailsNode = objectMapper.readTree(detailsResponse);

            String name = detailsNode.path("name").asText(coinId);
            String symbol = detailsNode.path("symbol").asText("").toUpperCase(Locale.ROOT);
            double currentPrice = detailsNode.path("market_data").path("current_price").path("usd").asDouble(Double.NaN);
            double change24h = detailsNode.path("market_data").path("price_change_percentage_24h").asDouble(Double.NaN);

            if (Double.isNaN(currentPrice)) {
                return buildResponse(
                        "Price data is unavailable for " + name + " right now.",
                        List.of("Trending coins", "Top gainers", "Top losers")
                );
            }

            String formattedPrice = String.format(Locale.US, "$%,.4f", currentPrice);
            String changeText = Double.isNaN(change24h)
                    ? "24h change unavailable"
                    : String.format(Locale.US, "24h change %.2f%%", change24h);

            return buildResponse(
                    name + " (" + symbol + ") is at " + formattedPrice + " with " + changeText + ". This is market data, not financial advice.",
                    List.of("Trade " + symbol, "Top gainers", "Trending coins")
            );
        } catch (Exception exception) {
            return buildResponse(
                    "I couldn't fetch that coin right now. Please try again.",
                    defaultSuggestions()
            );
        }
    }

    private ChatbotResponse buildResponse(String reply, List<String> suggestions) {
        ChatbotResponse response = new ChatbotResponse();
        response.setReply(reply);
        response.setSuggestions(suggestions);
        return response;
    }

    private String sanitizeMessage(String message) {
        if (message == null) {
            return "";
        }

        String normalized = message
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")
                .replaceAll("\\s+", " ")
                .trim();

        if (normalized.length() > MAX_MESSAGE_LENGTH) {
            return normalized.substring(0, MAX_MESSAGE_LENGTH);
        }

        return normalized;
    }

    private String extractCoinQuery(String message) {
        Matcher matcher = PRICE_OF_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        if (message.length() >= 2 && message.length() <= 20 && message.matches("[a-zA-Z0-9\\-\\s]+")) {
            return message.trim();
        }

        return null;
    }

    private boolean isGreeting(String message) {
        return containsAny(message, "hi", "hello", "hey");
    }

    private boolean containsAny(String source, String... terms) {
        for (String term : terms) {
            if (source.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String getFirstName(User user) {
        if (user == null || user.getFullName() == null || user.getFullName().isBlank()) {
            return "there";
        }
        String[] nameParts = user.getFullName().trim().split("\\s+");
        return nameParts.length == 0 ? "there" : nameParts[0];
    }

    private List<String> defaultSuggestions() {
        return List.of(
                "Price of bitcoin",
                "Trending coins",
                "Top gainers",
                "How to place an order"
        );
    }
}
