package com.trading.service;

import com.trading.model.Coin;
import com.trading.model.User;
import com.trading.model.Watchlist;

public interface WatchlistService {
    Watchlist findUserWatchlist(Long userId);

    Watchlist createWatchlist(User user);

    Watchlist findById(Long watchlistId);

    Coin addItemToWatchlist(Coin coin, User user);

    Coin removeItemFromWatchlist(Coin coin, User user);
}
