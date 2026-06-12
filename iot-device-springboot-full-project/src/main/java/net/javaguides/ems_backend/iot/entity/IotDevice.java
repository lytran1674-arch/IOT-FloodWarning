package net.javaguides.ems_backend.iot.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(
        name = "iot_devices",
        indexes = {
                @Index(name = "idx_iot_device_code", columnList = "device_code", unique = true),
                @Index(name = "idx_iot_device_status", columnList = "trang_thai")
        }
)
public class IotDevice {

    @Id
    @Column(name = "device_id", length = 50)
    private String deviceId;

    @Column(name = "device_code", nullable = false, unique = true, length = 100)
    private String deviceCode;

    @Column(name = "area_id", length = 50)
    private String areaId;

    @Column(name = "ten_thiet_bi", nullable = false)
    private String tenThietBi;

    @Column(name = "lat", nullable = false)
    private Double lat;

    @Column(name = "lon", nullable = false)
    private Double lon;

    @Column(name = "nguong_canh_bao")
    private Double nguongCanhBao;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 30)
    private DeviceStatus trangThai;

    @Enumerated(EnumType.STRING)
    @Column(name = "power_source", length = 30)
    private PowerSource powerSource;

    @Column(name = "battery_capacity")
    private Double batteryCapacity;

    @Column(name = "signal_strength")
    private Integer signalStrength;

    @Column(name = "solar_voltage")
    private Double solarVoltage;

    @Column(name = "approved_by", length = 50)
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_by", length = 50)
    private String rejectedBy;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (deviceId == null || deviceId.isBlank()) {
            deviceId = "DEV-" + UUID.randomUUID();
        }

        if (trangThai == null) {
            trangThai = DeviceStatus.PENDING;
        }

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
