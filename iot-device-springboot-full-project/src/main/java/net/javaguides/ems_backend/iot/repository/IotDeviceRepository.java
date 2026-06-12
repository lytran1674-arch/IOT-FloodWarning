package net.javaguides.ems_backend.iot.repository;

import net.javaguides.ems_backend.iot.entity.DeviceStatus;
import net.javaguides.ems_backend.iot.entity.IotDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IotDeviceRepository extends JpaRepository<IotDevice, String> {
    Optional<IotDevice> findByDeviceCode(String deviceCode);

    boolean existsByDeviceCode(String deviceCode);

    List<IotDevice> findAllByOrderByCreatedAtDesc();
    List<IotDevice> findByTrangThaiOrderByCreatedAtDesc(DeviceStatus trangThai);
}
