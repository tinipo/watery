package com.waterly.server.service;

import com.waterly.server.dto.UserStatusResponse;
import com.waterly.server.dto.WaterRequest;
import com.waterly.server.dto.WaterResponse;
import com.waterly.server.model.*;
import com.waterly.server.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class WaterService {

    private static final int DAILY_NORM_ML = 2000;
    private static final int BASE_COINS = 10;

    private static final int STAGE_1_THRESHOLD = 2000;
    private static final int STAGE_2_THRESHOLD = 6000;
    private static final int STAGE_3_THRESHOLD = 15000;

    private final UserRepository userRepository;
    private final UserPlantRepository userPlantRepository;
    private final WaterLogRepository waterLogRepository;
    private final UserCoinsRepository userCoinsRepository;

    public WaterService(UserRepository userRepository,
                        UserPlantRepository userPlantRepository,
                        WaterLogRepository waterLogRepository,
                        UserCoinsRepository userCoinsRepository) {
        this.userRepository = userRepository;
        this.userPlantRepository = userPlantRepository;
        this.waterLogRepository = waterLogRepository;
        this.userCoinsRepository = userCoinsRepository;
    }

    public UserStatusResponse getUserStatus(int userId) {
        UserStatusResponse response = new UserStatusResponse();

        Optional<UserCoins> coinsOpt = userCoinsRepository.findById(userId);
        response.setCoinBalance(coinsOpt.map(UserCoins::getBalance).orElse(0));

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        int todayVolume = waterLogRepository.sumTodayVolume(userId, startOfDay);
        response.setTodayProgress(new UserStatusResponse.TodayProgress(todayVolume, DAILY_NORM_ML));

        Optional<UserPlant> activePlant = userPlantRepository.findByUserIdAndIsActiveTrue(userId);
        if (activePlant.isPresent()) {
            UserPlant up = activePlant.get();

            int saturation = calculateCurrentSaturation(up);

            UserStatusResponse.PlantInfo plantInfo = new UserStatusResponse.PlantInfo();
            plantInfo.setId(up.getId());
            plantInfo.setPlantId(up.getPlant().getId());
            plantInfo.setName(up.getPlant().getName());
            plantInfo.setStage(up.getGrowthStage());
            plantInfo.setSaturation(saturation);
            plantInfo.setImageUrl(up.getPlant().getImageUrl());
            plantInfo.setTotalWater(up.getTotalWaterForThisPlant());
            if (up.getLastWateredAt() != null) {
                plantInfo.setLastWateredAt(up.getLastWateredAt()
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }
            response.setCurrentPlant(plantInfo);
        }

        return response;
    }

    @Transactional
    public WaterResponse addWater(WaterRequest request) {
        WaterResponse response = new WaterResponse();

        Optional<User> userOpt = userRepository.findById(request.getUserId());
        if (userOpt.isEmpty()) {
            response.setSuccess(false);
            response.setMessage("Пользователь не найден");
            return response;
        }

        User user = userOpt.get();

        Optional<UserPlant> activePlantOpt = userPlantRepository
                .findByUserIdAndIsActiveTrue(request.getUserId());

        UserPlant activePlant = activePlantOpt.orElse(null);

        WaterLog log = new WaterLog();
        log.setUser(user);
        log.setVolumeMl(request.getVolumeMl());
        log.setRecordedAt(LocalDateTime.now());
        log.setUserPlant(activePlant);
        waterLogRepository.save(log);

        int newSaturation = 0;
        int newStage = 0;

        if (activePlant != null) {
            int totalWater = activePlant.getTotalWaterForThisPlant() + request.getVolumeMl();
            activePlant.setTotalWaterForThisPlant(totalWater);
            activePlant.setLastWateredAt(LocalDateTime.now());

            newSaturation = Math.min(100,
                    activePlant.getCurrentSaturation() + (request.getVolumeMl() / 20));
            activePlant.setCurrentSaturation(newSaturation);

            newStage = calculateGrowthStage(totalWater);
            activePlant.setGrowthStage(newStage);

            userPlantRepository.save(activePlant);
        }

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        int todayTotal = waterLogRepository.sumTodayVolume(request.getUserId(), startOfDay);

        int coinsEarned = 0;
        int previousTotal = todayTotal - request.getVolumeMl();
        if (previousTotal < DAILY_NORM_ML && todayTotal >= DAILY_NORM_ML) {
            int stageMultiplier = 1 + newStage;
            coinsEarned = BASE_COINS * stageMultiplier;

            Optional<UserCoins> coinsOpt = userCoinsRepository.findById(request.getUserId());
            if (coinsOpt.isPresent()) {
                UserCoins coins = coinsOpt.get();
                coins.setBalance(coins.getBalance() + coinsEarned);
                userCoinsRepository.save(coins);
            }
        }

        response.setSuccess(true);
        response.setNewSaturation(newSaturation);
        response.setNewStage(newStage);
        response.setCoinsEarned(coinsEarned);
        response.setTodayTotal(todayTotal);
        return response;
    }

    private int calculateCurrentSaturation(UserPlant plant) {
        if (plant.getLastWateredAt() == null) {
            return 0;
        }

        long hoursSinceWatered = java.time.Duration.between(
                plant.getLastWateredAt(), LocalDateTime.now()).toHours();

        int baseSaturation = plant.getCurrentSaturation();
        int currentSaturation = baseSaturation - (int) (hoursSinceWatered * 4);

        return Math.max(0, Math.min(100, currentSaturation));
    }

    private int calculateGrowthStage(int totalWater) {
        if (totalWater >= STAGE_3_THRESHOLD) return 3;
        if (totalWater >= STAGE_2_THRESHOLD) return 2;
        if (totalWater >= STAGE_1_THRESHOLD) return 1;
        return 0;
    }
}
