package com.waterly.server.service;

import com.waterly.server.dto.BuyRequest;
import com.waterly.server.dto.BuyResponse;
import com.waterly.server.dto.SelectRequest;
import com.waterly.server.dto.ShopPlantResponse;
import com.waterly.server.model.*;
import com.waterly.server.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ShopService {

    private final PlantRepository plantRepository;
    private final UserPlantRepository userPlantRepository;
    private final UserCoinsRepository userCoinsRepository;
    private final UserRepository userRepository;

    public ShopService(PlantRepository plantRepository,
                       UserPlantRepository userPlantRepository,
                       UserCoinsRepository userCoinsRepository,
                       UserRepository userRepository) {
        this.plantRepository = plantRepository;
        this.userPlantRepository = userPlantRepository;
        this.userCoinsRepository = userCoinsRepository;
        this.userRepository = userRepository;
    }

    public List<ShopPlantResponse> getShopPlants(int userId) {
        List<Plant> allPlants = plantRepository.findAll();
        List<UserPlant> userPlants = userPlantRepository.findByUserId(userId);

        List<ShopPlantResponse> result = new ArrayList<>();

        for (Plant plant : allPlants) {
            ShopPlantResponse dto = new ShopPlantResponse();
            dto.setId(plant.getId());
            dto.setName(plant.getName());
            dto.setDescription(plant.getDescription());
            dto.setPrice(plant.getPrice());
            dto.setImageUrl(plant.getImageUrl());

            Optional<UserPlant> ownedPlant = userPlants.stream()
                    .filter(up -> up.getPlant().getId().equals(plant.getId()))
                    .findFirst();

            if (ownedPlant.isPresent()) {
                dto.setOwned(true);
                dto.setUserPlantId(ownedPlant.get().getId());
                dto.setActive(Boolean.TRUE.equals(ownedPlant.get().getIsActive()));
            } else {
                dto.setOwned(false);
            }

            result.add(dto);
        }

        return result;
    }

    @Transactional
    public BuyResponse buyPlant(BuyRequest request) {
        Optional<Plant> plantOpt = plantRepository.findById(request.getPlantId());
        if (plantOpt.isEmpty()) {
            return new BuyResponse(false, 0, "Растение не найдено");
        }

        Plant plant = plantOpt.get();

        if (userPlantRepository.existsByUserIdAndPlantId(request.getUserId(), request.getPlantId())) {
            return new BuyResponse(false, 0, "Растение уже куплено");
        }

        Optional<UserCoins> coinsOpt = userCoinsRepository.findById(request.getUserId());
        if (coinsOpt.isEmpty() || coinsOpt.get().getBalance() < plant.getPrice()) {
            return new BuyResponse(false,
                    coinsOpt.map(UserCoins::getBalance).orElse(0),
                    "Недостаточно монет");
        }

        UserCoins coins = coinsOpt.get();

        coins.setBalance(coins.getBalance() - plant.getPrice());
        userCoinsRepository.save(coins);

        Optional<User> userOpt = userRepository.findById(request.getUserId());
        if (userOpt.isEmpty()) {
            return new BuyResponse(false, coins.getBalance(), "Пользователь не найден");
        }

        UserPlant userPlant = new UserPlant();
        userPlant.setUser(userOpt.get());
        userPlant.setPlant(plant);
        userPlant.setIsActive(false);
        userPlant.setGrowthStage(0);
        userPlant.setCurrentSaturation(50);
        userPlantRepository.save(userPlant);

        return new BuyResponse(true, coins.getBalance(), "Растение куплено!");
    }

    @Transactional
    public boolean selectPlant(SelectRequest request) {
        Optional<UserPlant> plantOpt = userPlantRepository.findById(request.getUserPlantId());
        if (plantOpt.isEmpty()) return false;

        UserPlant target = plantOpt.get();
        if (!target.getUser().getId().equals(request.getUserId())) return false;

        userPlantRepository.deactivateAllForUser(request.getUserId());

        target.setIsActive(true);
        userPlantRepository.save(target);

        return true;
    }
}
