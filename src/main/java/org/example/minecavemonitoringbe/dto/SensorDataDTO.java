package org.example.minecavemonitoringbe.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SensorDataDTO {
    private String dev;        // 设备类型
    private Double temp;       // 温度
    private Double humi;       // 湿度
    private Integer smoke;     // 烟雾
    private Integer light;     // 光照

    // 返回字段
    private Long id;
    private String deviceType;
    private Double temperature;
    private Double humidity;
    private Integer smokeValue;
    private Integer lightValue;
    private LocalDateTime createTime;
}