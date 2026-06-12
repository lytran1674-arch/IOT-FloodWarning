package net.javaguides.ems_backend.iot.dto;

import lombok.Builder;
import lombok.Data;
import net.javaguides.ems_backend.iot.entity.DeviceStatus;

@Data
@Builder
public class DeviceActiveResponse {
    private String deviceId;
    private String deviceCode;
    private DeviceStatus trangThai;
    private boolean active;
    private String message;
}
