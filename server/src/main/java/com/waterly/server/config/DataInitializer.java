package com.waterly.server.config;

import com.waterly.server.model.Plant;
import com.waterly.server.repository.PlantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PlantRepository plantRepository;

    public DataInitializer(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    @Override
    public void run(String... args) {
        log.info("[DataInitializer] Проверяем справочник растений...");
        try {
            long count = plantRepository.count();
            log.info("[DataInitializer] В таблице plants сейчас {} записей", count);

            if (count == 0) {
                log.info("[DataInitializer] Таблица пуста — заполняем начальными данными...");

                plantRepository.save(new Plant(
                        "Ромашка",
                        "Нежная и неприхотливая ромашка. Отличный выбор для начинающих!",
                        0, null));

                plantRepository.save(new Plant(
                        "Кактус",
                        "Стойкий кактус, который переживёт даже забывчивого хозяина.",
                        30, null));

                plantRepository.save(new Plant(
                        "Роза",
                        "Королева цветов. Требует регулярного полива, но результат того стоит!",
                        80, null));

                plantRepository.save(new Plant(
                        "Подсолнух",
                        "Яркий и жизнерадостный подсолнух. Всегда тянется к солнцу!",
                        50, null));

                plantRepository.save(new Plant(
                        "Бамбук",
                        "Быстрорастущий бамбук. Символ удачи и стойкости.",
                        100, null));

                plantRepository.save(new Plant(
                        "Орхидея",
                        "Изысканная орхидея. Для настоящих ценителей красоты.",
                        150, null));

                log.info("[DataInitializer] ✅ Справочник растений инициализирован (6 растений)");
            } else {
                log.info("[DataInitializer] Справочник уже заполнен, пропускаем.");
            }
        } catch (Exception e) {
            log.error("[DataInitializer] ❌ ОШИБКА при инициализации растений: {}", e.getMessage(), e);
        }
    }
}
