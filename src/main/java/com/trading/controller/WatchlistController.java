package com.trading.controller;

import com.trading.model.Coin;
import com.trading.model.User;
import com.trading.model.Watchlist;
import com.trading.service.CoinService;
import com.trading.service.UserService;
import com.trading.service.WatchlistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {
    private final WatchlistService watchlistService;
    private final UserService userService;
    private final CoinService coinService;

    public WatchlistController(WatchlistService watchlistService, UserService userService, CoinService coinService) {
        this.watchlistService = watchlistService;
        this.userService = userService;
        this.coinService = coinService;
    }

    @GetMapping("/user")
    public ResponseEntity<Watchlist> getUserWatchList(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Watchlist watchlist = watchlistService.findUserWatchlist(user.getId());
        return new ResponseEntity<>(watchlist, HttpStatus.OK);
    }

    @PostMapping("/create")
    public ResponseEntity<Watchlist> createWatchlist(
            @RequestHeader("Authorization") String jwt
    )  throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Watchlist watchlist = watchlistService.createWatchlist(user);
        return new ResponseEntity<>(watchlist, HttpStatus.CREATED);
    }

    @GetMapping("/{watchlistId}")
    public ResponseEntity<Watchlist> getWatchlistById(@PathVariable Long watchlistId){
        Watchlist watchlist = watchlistService.findById(watchlistId);
        return new ResponseEntity<>(watchlist, HttpStatus.OK);
    }

    @PatchMapping("/add/coin/{coinId}")
    public ResponseEntity<Coin> addCoinToWatchlist(
            @RequestHeader("Authorization") String jwt,
            @PathVariable String coinId
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Coin coin = coinService.findById(coinId);
        Coin coin1 = watchlistService.addItemToWatchlist(coin, user);
        return new ResponseEntity<>(coin1,HttpStatus.OK);
    }

    @DeleteMapping("/remove/coin/{coinId}")
    public ResponseEntity<Coin> removeCoinFromWatchlist(
            @RequestHeader("Authorization") String jwt,
            @PathVariable String coinId
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Coin coin = coinService.findById(coinId);
        Coin removedCoin = watchlistService.removeItemFromWatchlist(coin, user);
        return new ResponseEntity<>(removedCoin, HttpStatus.OK);
    }


}
