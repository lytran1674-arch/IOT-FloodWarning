package net.javaguides.ems_backend.iot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SensorReadingResponse {
    private String id;
    private String deviceId;
    private String deviceCode;
    private Double waterLevel;
    private Double batteryLevel;
    private Integer signalStrength;
    private Double solarVoltage;
    private LocalDateTime recordedAt;
    private LocalDateTime createdAt;
}
