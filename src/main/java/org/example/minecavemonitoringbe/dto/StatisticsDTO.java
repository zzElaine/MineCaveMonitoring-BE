package org.example.minecavemonitoringbe.dto;

import lombok.Data;

@Data
public class StatisticsDTO {
    // 温湿度统计
    private Double tempAvg;
    private Double tempMax;
    private Double tempMin;
    private Double humiAvg;
    private Double humiMax;
    private Double humiMin;

    // 烟雾统计
    private Double smokeAvg;
    private Integer smokeMax;
    private Integer smokeMin;

    // 光照统计
    private Double lightAvg;
    private Integer lightMax;
    private Integer lightMin;
}