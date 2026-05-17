package org.example.minecavemonitoringbe.controller;

import org.example.minecavemonitoringbe.dto.StatisticsDTO;
import org.example.minecavemonitoringbe.entity.SensorData;
import org.example.minecavemonitoringbe.service.DataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class DataController {

    private final DataService dataService;

    /**
     * 接收ESP8266上传的数据
     * POST /api/upload
     */
    // ... existing code ...
// ... existing code ...
    @PostMapping("/upload")
    public Map<String, Object> uploadData(@RequestBody Map<String, Object> request) {
        log.info("========================================");
        log.info("收到原始数据: {}", request);
        log.info("数据类型: dev={}, temp={}, humi={}, smoke={}, light={}",
                request.get("dev") != null ? request.get("dev").getClass().getSimpleName() : "null",
                request.get("temp") != null ? request.get("temp").getClass().getSimpleName() : "null",
                request.get("humi") != null ? request.get("humi").getClass().getSimpleName() : "null",
                request.get("smoke") != null ? request.get("smoke").getClass().getSimpleName() : "null",
                request.get("light") != null ? request.get("light").getClass().getSimpleName() : "null");

        String deviceType = (String) request.get("dev");
        log.info("设备类型: [{}]", deviceType);

        Double temp = null;
        Double humi = null;
        Integer smoke = null;
        Integer light = null;

        if (deviceType != null) {
            if ("SHT30".equalsIgnoreCase(deviceType)) {
                Object tempObj = request.get("temp");
                Object humiObj = request.get("humi");
                if (tempObj != null) {
                    temp = ((Number) tempObj).doubleValue();
                }
                if (humiObj != null) {
                    humi = ((Number) humiObj).doubleValue();
                }
                log.info("解析SHT30数据: temp={}, humi={}", temp, humi);
            } else if ("MQ-2".equalsIgnoreCase(deviceType) || "MQ2".equalsIgnoreCase(deviceType)) {
                Object smokeObj = request.get("smoke");
                if (smokeObj != null) {
                    smoke = ((Number) smokeObj).intValue();
                }
                log.info("解析MQ-2数据: smoke={}", smoke);
            } else if ("LIGHT".equalsIgnoreCase(deviceType)) {
                Object lightObj = request.get("light");
                if (lightObj != null) {
                    light = ((Number) lightObj).intValue();
                }
                log.info("解析LIGHT数据: light={}", light);
            } else {
                log.warn("未知设备类型: [{}]", deviceType);
            }
        }

        log.info("最终解析结果 - deviceType: {}, temp: {}, humi: {}, smoke: {}, light: {}",
                deviceType, temp, humi, smoke, light);

        try {
            SensorData saved = dataService.saveData(deviceType, temp, humi, smoke, light);
            log.info("数据库保存完成，返回ID: {}", saved.getId());
            log.info("========================================");
            return Map.of("status", "success", "id", saved.getId());
        } catch (Exception e) {
            log.error("保存数据失败: {}", e.getMessage(), e);
            log.info("========================================");
            return Map.of("status", "error", "message", e.getMessage());
        }
    }
// ... existing code ...

    /**
     * 获取最新数据
     * GET /api/latest
     */
    @GetMapping("/latest")
    public Map<String, Object> getLatest() {
        return dataService.getLatestData();
    }

    /**
     * 获取历史数据
     * GET /api/history?start=2024-01-01 00:00:00&end=2024-01-31 23:59:59&device=SHT30
     */
    @GetMapping("/history")
    public List<SensorData> getHistory(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime end,
            @RequestParam(required = false, defaultValue = "all") String device) {

        if (start == null) {
            start = LocalDateTime.now().minusDays(7);
        }
        if (end == null) {
            end = LocalDateTime.now();
        }

        return dataService.getHistoryData(start, end, device);
    }

    /**
     * 获取统计数据
     * GET /api/statistics?device=SHT30
     */
    @GetMapping("/statistics")
    public StatisticsDTO getStatistics(@RequestParam String device) {
        return dataService.getStatistics(device);
    }
}