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
        name = "iot_sensor_readings",
        indexes = {
                @Index(name = "idx_reading_device_id", columnList = "device_id"),
                @Index(name = "idx_reading_recorded_at", columnList = "recorded_at")
        }
)
public class IotSensorReading {

    @Id
    @Column(name = "id", length = 50)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private IotDevice device;

    @Column(name = "water_level", nullable = false)
    private Double waterLevel;

    @Column(name = "battery_level")
    private Double batteryLevel;

    @Column(name = "signal_strength")
    private Integer signalStrength;

    @Column(name = "solar_voltage")
    private Double solarVoltage;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (id == null || id.isBlank()) {
            id = "READ-" + UUID.randomUUID();
        }

        LocalDateTime now = LocalDateTime.now();

        if (recordedAt == null) {
            recordedAt = now;
        }

        if (createdAt == null) {
            createdAt = now;
        }
    }
}
