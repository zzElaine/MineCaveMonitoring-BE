package org.example.minecavemonitoringbe.repository;

import org.example.minecavemonitoringbe.entity.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {

    // 获取最新一条数据（按创建时间倒序）
    SensorData findTopByDeviceTypeOrderByCreateTimeDesc(String deviceType);

    // 获取最新100条数据
    List<SensorData> findTop100ByOrderByCreateTimeDesc();

    // 按设备类型获取最新50条数据
    List<SensorData> findTop50ByDeviceTypeOrderByCreateTimeDesc(String deviceType);

    // 按时间范围查询
    List<SensorData> findByCreateTimeBetweenOrderByCreateTimeAsc(LocalDateTime start, LocalDateTime end);

    // 按设备类型和时间范围查询
    List<SensorData> findByDeviceTypeAndCreateTimeBetweenOrderByCreateTimeAsc(
            String deviceType, LocalDateTime start, LocalDateTime end);

    // 获取某个设备类型的所有数据（用于统计）
    List<SensorData> findByDeviceType(String deviceType);
}