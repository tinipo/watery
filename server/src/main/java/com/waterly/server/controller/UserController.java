package com.waterly.server.controller;

import com.waterly.server.dto.UserStatusResponse;
import com.waterly.server.dto.WaterRequest;
import com.waterly.server.dto.WaterResponse;
import com.waterly.server.service.WaterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class UserController {

    private final WaterService waterService;

    public UserController(WaterService waterService) {
        this.waterService = waterService;
    }

    @GetMapping("/user/{id}/status")
    public ResponseEntity<UserStatusResponse> getUserStatus(@PathVariable("id") int userId) {
        UserStatusResponse status = waterService.getUserStatus(userId);
        return ResponseEntity.ok(status);
    }

    @PostMapping("/water")
    public ResponseEntity<WaterResponse> addWater(@RequestBody WaterRequest request) {
        WaterResponse response = waterService.addWater(request);
        return ResponseEntity.ok(response);
    }
}
