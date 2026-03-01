package com.waterly.server.controller;

import com.waterly.server.dto.*;
import com.waterly.server.service.ShopService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shop")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/plants")
    public ResponseEntity<List<ShopPlantResponse>> getShopPlants(
            @RequestParam("user_id") int userId) {
        List<ShopPlantResponse> plants = shopService.getShopPlants(userId);
        return ResponseEntity.ok(plants);
    }

    @PostMapping("/buy")
    public ResponseEntity<BuyResponse> buyPlant(@RequestBody BuyRequest request) {
        BuyResponse response = shopService.buyPlant(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/select")
    public ResponseEntity<ApiResponse> selectPlant(@RequestBody SelectRequest request) {
        boolean success = shopService.selectPlant(request);
        return ResponseEntity.ok(new ApiResponse(success,
                success ? "Растение активировано!" : "Ошибка активации"));
    }
}
