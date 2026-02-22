package com.trading.service.implementation;

import com.trading.model.Coin;
import com.trading.model.User;
import com.trading.model.Watchlist;
import com.trading.repository.WatchlistRepository;
import com.trading.service.WatchlistService;
import org.springframework.stereotype.Service;

@Service
public class WatchlistServiceImplementation implements WatchlistService {
    private final WatchlistRepository watchlistRepository;

    public WatchlistServiceImplementation(WatchlistRepository watchlistRepository) {
        this.watchlistRepository = watchlistRepository;
    }

    @Override
    public Watchlist findUserWatchlist(Long userId) {
        Watchlist watchlist = watchlistRepository.findByUserId(userId);
        if (watchlist == null) {
            throw new RuntimeException("Watchlist not found");
        }
        return watchlist;
    }

    @Override
    public Watchlist createWatchlist(User user) {
        Watchlist existingWatchlist = watchlistRepository.findByUserId(user.getId());
        if (existingWatchlist != null) {
            return existingWatchlist;
        }
        Watchlist watchlist = new Watchlist();
        watchlist.setUser(user);
        return watchlistRepository.save(watchlist);
    }

    @Override
    public Watchlist findById(Long watchlistId) {
        return watchlistRepository.findById(watchlistId).orElseThrow(() -> new RuntimeException("Watchlist not found"));
    }

    @Override
    public Coin addItemToWatchlist(Coin coin, User user) {
        Watchlist watchlist = findUserWatchlist(user.getId());
        boolean alreadyExists = watchlist.getCoins()
                .stream()
                .anyMatch(existingCoin -> existingCoin.getId().equals(coin.getId()));

        if (!alreadyExists) {
            watchlist.getCoins().add(coin);
        }
        watchlistRepository.save(watchlist);
        return coin;
    }

    @Override
    public Coin removeItemFromWatchlist(Coin coin, User user) {
        Watchlist watchlist = findUserWatchlist(user.getId());
        watchlist.getCoins().removeIf(existingCoin -> existingCoin.getId().equals(coin.getId()));
        watchlistRepository.save(watchlist);
        return coin;
    }
}
