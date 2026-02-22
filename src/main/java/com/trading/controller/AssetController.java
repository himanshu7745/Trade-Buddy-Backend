package com.trading.controller;

import com.trading.model.Asset;
import com.trading.model.User;
import com.trading.service.AssetService;
import com.trading.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asset")
public class AssetController {

    private final AssetService assetService;
    private final UserService userService;

    public AssetController(AssetService assetService, UserService userService) {
        this.assetService = assetService;
        this.userService = userService;
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<Asset> getAssetById(@PathVariable("assetId") Long assetId){
        return ResponseEntity.ok(assetService.getAssetById(assetId));
    }

    @GetMapping("/coin/{coinId}/user")
    public ResponseEntity<Asset> getAssetByUserIdAndCoinId(
            @PathVariable("coinId") String coinId,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);

        return ResponseEntity.ok(assetService.getAssetByUserIdAndCoinId(user.getId(), coinId));
    }

    @GetMapping
    public ResponseEntity<List<Asset>> getAllAssets(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        List<Asset> assetList = assetService.getUsersAsset(user.getId());
        return ResponseEntity.ok(assetList);
    }

}
