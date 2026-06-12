package net.javaguides.ems_backend.iot.repository;

import net.javaguides.ems_backend.iot.entity.IotSensorReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IotSensorReadingRepository extends JpaRepository<IotSensorReading, String> {
    List<IotSensorReading> findTop50ByDevice_DeviceIdOrderByRecordedAtDesc(String deviceId);
}
