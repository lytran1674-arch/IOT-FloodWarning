package net.javaguides.ems_backend.iot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SensorReadingRequest {

    @NotBlank(message = "deviceCode không được để trống")
    private String deviceCode;

    @NotNull(message = "waterLevel không được để trống")
    private Double waterLevel;

    private Double batteryLevel;
    private Integer signalStrength;
    private Double solarVoltage;

    // ESP32 có thể không gửi trường này, backend sẽ tự lấy thời gian hiện tại.
    private LocalDateTime recordedAt;
}
