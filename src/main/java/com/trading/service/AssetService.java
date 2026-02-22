package com.trading.service;

import com.trading.model.Asset;
import com.trading.model.Coin;
import com.trading.model.User;

import java.util.List;

public interface AssetService {

    Asset crateAsset(User user, Coin coin, double quantity);

    Asset getAssetById(Long assetId);

    Asset getAssetByUserIdAndCoinId(Long userId, String coinId);

    List<Asset> getUsersAsset(Long userId);

    Asset updateAsset(Long assetId, double quantity);

    Asset findAssetByUserIdAndCoinId(Long userId, String coinId);

    void deleteAsset(Long assetId);
}
