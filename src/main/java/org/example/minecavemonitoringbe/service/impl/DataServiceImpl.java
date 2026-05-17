package org.example.minecavemonitoringbe.service.impl;

import org.example.minecavemonitoringbe.dto.StatisticsDTO;
import org.example.minecavemonitoringbe.entity.SensorData;
import org.example.minecavemonitoringbe.repository.SensorDataRepository;
import org.example.minecavemonitoringbe.service.DataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataServiceImpl implements DataService {

    private final SensorDataRepository repository;

    @Override
    @Transactional
    public SensorData saveData(String deviceType, Double temp, Double humi, Integer smoke, Integer light) {
        log.info("【准备保存】deviceType={}, temp={}, humi={}, smoke={}, light={}",
                deviceType, temp, humi, smoke, light);

        SensorData data = new SensorData();
        data.setDeviceType(deviceType);
        data.setTemperature(temp);
        data.setHumidity(humi);
        data.setSmoke(smoke);
        data.setLight(light);
        data.setCreateTime(LocalDateTime.now());

        try {
            SensorData saved = repository.save(data);
            log.info("【保存成功】id={}, deviceType={}, time={}",
                    saved.getId(), saved.getDeviceType(), saved.getCreateTime());
            return saved;
        } catch (Exception e) {
            log.error("【保存失败】错误信息: {}", e.getMessage(), e);
            throw e;
        }
    }

// ... existing code ...

    @Override
    public Map<String, Object> getLatestData() {
        Map<String, Object> result = new HashMap<>();

        // 获取每个设备类型的最新一条数据
        SensorData sht30 = repository.findTopByDeviceTypeOrderByCreateTimeDesc("SHT30");
        SensorData mq2 = repository.findTopByDeviceTypeOrderByCreateTimeDesc("MQ-2");
        SensorData light = repository.findTopByDeviceTypeOrderByCreateTimeDesc("LIGHT");

        Map<String, Object> sht30Map = new HashMap<>();
        if (sht30 != null) {
            sht30Map.put("temp", sht30.getTemperature());
            sht30Map.put("humi", sht30.getHumidity());
            sht30Map.put("time", sht30.getCreateTime());
        }
        result.put("sht30", sht30Map);

        Map<String, Object> mq2Map = new HashMap<>();
        if (mq2 != null) {
            mq2Map.put("smoke", mq2.getSmoke());
            mq2Map.put("time", mq2.getCreateTime());
        }
        result.put("mq2", mq2Map);

        Map<String, Object> lightMap = new HashMap<>();
        if (light != null) {
            lightMap.put("light", light.getLight());
            lightMap.put("time", light.getCreateTime());
        }
        result.put("light", lightMap);

        return result;
    }
    @Override
    public List<SensorData> getHistoryData(LocalDateTime start, LocalDateTime end, String deviceType) {
        if (deviceType != null && !"all".equals(deviceType)) {
            return repository.findByDeviceTypeAndCreateTimeBetweenOrderByCreateTimeAsc(
                    deviceType, start, end);
        } else {
            return repository.findByCreateTimeBetweenOrderByCreateTimeAsc(start, end);
        }
    }

    @Override
    public StatisticsDTO getStatistics(String deviceType) {
        List<SensorData> list = repository.findByDeviceType(deviceType);
        StatisticsDTO stats = new StatisticsDTO();

        if (list.isEmpty()) {
            return stats;
        }

        switch (deviceType) {
            case "SHT30":
                double sumTemp = 0, sumHumi = 0;
                double maxTemp = -100, minTemp = 100;
                double maxHumi = -1, minHumi = 100;
                for (SensorData d : list) {
                    sumTemp += d.getTemperature();
                    sumHumi += d.getHumidity();
                    maxTemp = Math.max(maxTemp, d.getTemperature());
                    minTemp = Math.min(minTemp, d.getTemperature());
                    maxHumi = Math.max(maxHumi, d.getHumidity());
                    minHumi = Math.min(minHumi, d.getHumidity());
                }
                stats.setTempAvg(sumTemp / list.size());
                stats.setTempMax(maxTemp);
                stats.setTempMin(minTemp);
                stats.setHumiAvg(sumHumi / list.size());
                stats.setHumiMax(maxHumi);
                stats.setHumiMin(minHumi);
                break;

            case "MQ-2":
                double sumSmoke = 0;
                int maxSmoke = 0, minSmoke = 4095;
                for (SensorData d : list) {
                    sumSmoke += d.getSmoke();
                    maxSmoke = Math.max(maxSmoke, d.getSmoke());
                    minSmoke = Math.min(minSmoke, d.getSmoke());
                }
                stats.setSmokeAvg(sumSmoke / list.size());
                stats.setSmokeMax(maxSmoke);
                stats.setSmokeMin(minSmoke);
                break;

            case "LIGHT":
                double sumLight = 0;
                int maxLight = 0, minLight = 4095;
                for (SensorData d : list) {
                    sumLight += d.getLight();
                    maxLight = Math.max(maxLight, d.getLight());
                    minLight = Math.min(minLight, d.getLight());
                }
                stats.setLightAvg(sumLight / list.size());
                stats.setLightMax(maxLight);
                stats.setLightMin(minLight);
                break;
        }

        return stats;
    }
}