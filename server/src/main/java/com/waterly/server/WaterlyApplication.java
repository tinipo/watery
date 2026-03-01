package com.waterly.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class WaterlyApplication {

    private static final Logger log = LoggerFactory.getLogger(WaterlyApplication.class);

    public static void main(String[] args) {
        log.info("========================================");
        log.info("  Запуск Waterly Server...");
        log.info("========================================");
        SpringApplication.run(WaterlyApplication.class, args);
    }

    @Bean
    CommandLineRunner checkDatabase(DataSource dataSource) {
        return args -> {
            log.info("========================================");
            log.info("  ПРОВЕРКА ПОДКЛЮЧЕНИЯ К БД");
            log.info("========================================");
            try (var conn = dataSource.getConnection()) {
                log.info("VVV БД подключена!");
                log.info("   URL:     {}", conn.getMetaData().getURL());
                log.info("   User:    {}", conn.getMetaData().getUserName());
                log.info("   DB:      {}", conn.getCatalog());
                log.info("   Driver:  {}", conn.getMetaData().getDriverName());
                log.info("========================================");
            } catch (Exception e) {
                log.error("XXX НЕ УДАЛОСЬ ПОДКЛЮЧИТЬСЯ К БД!");
                log.error("   Причина: {}", e.getMessage());
                log.error("   Убедитесь что:");
                log.error("   1. PostgreSQL запущен");
                log.error("   2. База 'watery' создана (CREATE DATABASE watery;)");
                log.error("   3. Пароль для postgres верный");
                log.error("========================================", e);
            }
        };
    }
}
