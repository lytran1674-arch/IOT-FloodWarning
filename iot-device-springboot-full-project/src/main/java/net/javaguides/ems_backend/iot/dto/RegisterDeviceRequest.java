package net.javaguides.ems_backend.iot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterDeviceRequest {

    @NotBlank(message = "deviceCode không được để trống")
    private String deviceCode;

    @NotBlank(message = "tenThietBi không được để trống")
    private String tenThietBi;

    @NotNull(message = "lat không được để trống")
    private Double lat;

    @NotNull(message = "lon không được để trống")
    private Double lon;
}
