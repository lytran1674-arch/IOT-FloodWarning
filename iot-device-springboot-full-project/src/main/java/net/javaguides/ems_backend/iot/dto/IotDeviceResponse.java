package net.javaguides.ems_backend.iot.dto;

import lombok.Builder;
import lombok.Data;
import net.javaguides.ems_backend.iot.entity.DeviceStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class IotDeviceResponse {
    private String deviceId;
    private String deviceCode;
    private String tenThietBi;
    private String areaId;
    private String tenKhuVuc;
    private Double lat;
    private Double lon;
    private Double nguongCanhBao;
    private DeviceStatus trangThai;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String rejectedBy;
    private LocalDateTime rejectedAt;
    private LocalDateTime lastSeenAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
