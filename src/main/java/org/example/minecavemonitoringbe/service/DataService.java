package org.example.minecavemonitoringbe.service;

import org.example.minecavemonitoringbe.dto.StatisticsDTO;
import org.example.minecavemonitoringbe.entity.SensorData;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface DataService {

    // 保存数据
    SensorData saveData(String deviceType, Double temp, Double humi, Integer smoke, Integer light);

    // 获取最新数据
    Map<String, Object> getLatestData();

    // 获取历史数据
    List<SensorData> getHistoryData(LocalDateTime start, LocalDateTime end, String deviceType);

    // 获取统计数据
    StatisticsDTO getStatistics(String deviceType);
}