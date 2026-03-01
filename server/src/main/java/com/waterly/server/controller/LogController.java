package com.waterly.server.controller;

import com.waterly.server.dto.WaterLogResponse;
import com.waterly.server.model.WaterLog;
import com.waterly.server.repository.WaterLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping
public class LogController {

    private final WaterLogRepository waterLogRepository;

    public LogController(WaterLogRepository waterLogRepository) {
        this.waterLogRepository = waterLogRepository;
    }

    @GetMapping("/logs")
    public ResponseEntity<List<WaterLogResponse>> getLogs(
            @RequestParam("user_id") int userId) {

        List<WaterLog> logs = waterLogRepository.findByUserIdOrderByRecordedAtDesc(userId);

        List<WaterLogResponse> response = logs.stream()
                .map(log -> new WaterLogResponse(
                        log.getId(),
                        log.getVolumeMl(),
                        log.getRecordedAt() != null
                                ? log.getRecordedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                                : null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}
