package net.javaguides.ems_backend.iot.service;

import lombok.RequiredArgsConstructor;
import net.javaguides.ems_backend.area.Area;
import net.javaguides.ems_backend.area.AreaRepository;
import net.javaguides.ems_backend.common.BadRequestException;
import net.javaguides.ems_backend.common.ForbiddenException;
import net.javaguides.ems_backend.common.NotFoundException;
import net.javaguides.ems_backend.iot.dto.*;
import net.javaguides.ems_backend.iot.entity.DeviceStatus;
import net.javaguides.ems_backend.iot.entity.IotDevice;
import net.javaguides.ems_backend.iot.entity.IotSensorReading;
import net.javaguides.ems_backend.iot.repository.IotDeviceRepository;
import net.javaguides.ems_backend.iot.repository.IotSensorReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IotDeviceService {

    private final IotDeviceRepository iotDeviceRepository;
    private final IotSensorReadingRepository sensorReadingRepository;
    private final AreaRepository areaRepository;

    @Transactional
    public IotDeviceResponse registerDevice(RegisterDeviceRequest request) {
        String normalizedDeviceCode = normalizeDeviceCode(request.getDeviceCode());

        IotDevice device = iotDeviceRepository.findByDeviceCode(normalizedDeviceCode)
                .orElseGet(IotDevice::new);

        boolean isNewDevice = device.getDeviceId() == null;

        if (!isNewDevice && device.getTrangThai() == DeviceStatus.REJECTED) {
            throw new BadRequestException("Thiết bị này đã bị từ chối, không thể tự đăng ký lại");
        }

        device.setDeviceCode(normalizedDeviceCode);
        device.setTenThietBi(request.getTenThietBi());
        device.setLat(request.getLat());
        device.setLon(request.getLon());

        // Demo: tự xác định khu vực gần nhất theo lat/lon của bảng areas.
        // Nếu sau này có polygon, đổi hàm resolveAreaIdByLatLon sang kiểm tra điểm nằm trong polygon.
        device.setAreaId(resolveAreaIdByLatLon(request.getLat(), request.getLon()));

        if (isNewDevice) {
            device.setTrangThai(DeviceStatus.PENDING);
        }

        IotDevice saved = iotDeviceRepository.save(device);
        return toDeviceResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<IotDeviceResponse> getAllDevices() {
        return iotDeviceRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDeviceResponse)
                .collect(Collectors.toList());
}

    @Transactional(readOnly = true)
    public List<IotDeviceResponse> getPendingDevices() {
        return iotDeviceRepository.findByTrangThaiOrderByCreatedAtDesc(DeviceStatus.PENDING)
                .stream()
                .map(this::toDeviceResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public IotDeviceResponse approveDevice(String deviceId, String adminId) {
        IotDevice device = getDeviceOrThrow(deviceId);

        if (device.getTrangThai() != DeviceStatus.PENDING) {
            throw new BadRequestException("Chỉ thiết bị PENDING mới được duyệt");
        }

        device.setTrangThai(DeviceStatus.ACTIVE);
        device.setApprovedBy(adminId);
        device.setApprovedAt(LocalDateTime.now());
        device.setRejectedBy(null);
        device.setRejectedAt(null);

        return toDeviceResponse(iotDeviceRepository.save(device));
    }

    @Transactional
    public IotDeviceResponse rejectDevice(String deviceId, String adminId) {
        IotDevice device = getDeviceOrThrow(deviceId);

        if (device.getTrangThai() != DeviceStatus.PENDING) {
            throw new BadRequestException("Chỉ thiết bị PENDING mới được từ chối");
        }

        device.setTrangThai(DeviceStatus.REJECTED);
        device.setRejectedBy(adminId);
        device.setRejectedAt(LocalDateTime.now());

        return toDeviceResponse(iotDeviceRepository.save(device));
    }

    @Transactional(readOnly = true)
    public DeviceActiveResponse checkActive(String deviceCode) {
        IotDevice device = iotDeviceRepository.findByDeviceCode(normalizeDeviceCode(deviceCode))
                .orElseThrow(() -> new NotFoundException("Thiết bị chưa đăng ký"));

        boolean active = device.getTrangThai() == DeviceStatus.ACTIVE;

        String message = active
                ? "Thiết bị đã ACTIVE, được phép gửi dữ liệu"
                : "Thiết bị chưa ACTIVE, không được gửi dữ liệu";

        return DeviceActiveResponse.builder()
                .deviceId(device.getDeviceId())
                .deviceCode(device.getDeviceCode())
                .trangThai(device.getTrangThai())
                .active(active)
                .message(message)
                .build();
    }

    @Transactional
    public SensorReadingResponse saveSensorData(SensorReadingRequest request) {
        IotDevice device = iotDeviceRepository.findByDeviceCode(normalizeDeviceCode(request.getDeviceCode()))
                .orElseThrow(() -> new NotFoundException("Thiết bị chưa đăng ký"));

        if (device.getTrangThai() != DeviceStatus.ACTIVE) {
            throw new ForbiddenException("Thiết bị chưa ACTIVE nên không được gửi dữ liệu cảm biến");
        }

        IotSensorReading reading = new IotSensorReading();
        reading.setDevice(device);
        reading.setWaterLevel(request.getWaterLevel());
        reading.setBatteryLevel(request.getBatteryLevel());
        reading.setSignalStrength(request.getSignalStrength());
        reading.setSolarVoltage(request.getSolarVoltage());
        reading.setRecordedAt(request.getRecordedAt() != null ? request.getRecordedAt() : LocalDateTime.now());

        IotSensorReading savedReading = sensorReadingRepository.save(reading);

        device.setLastSeenAt(LocalDateTime.now());
        device.setSignalStrength(request.getSignalStrength());
        device.setSolarVoltage(request.getSolarVoltage());
        iotDeviceRepository.save(device);

        return SensorReadingResponse.builder()
                .id(savedReading.getId())
                .deviceId(device.getDeviceId())
                .deviceCode(device.getDeviceCode())
                .waterLevel(savedReading.getWaterLevel())
                .batteryLevel(savedReading.getBatteryLevel())
                .signalStrength(savedReading.getSignalStrength())
                .solarVoltage(savedReading.getSolarVoltage())
                .recordedAt(savedReading.getRecordedAt())
                .createdAt(savedReading.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<SensorReadingResponse> getLatestReadings(String deviceId) {
        IotDevice device = getDeviceOrThrow(deviceId);

        return sensorReadingRepository.findTop50ByDevice_DeviceIdOrderByRecordedAtDesc(device.getDeviceId())
                .stream()
                .map(reading -> SensorReadingResponse.builder()
                        .id(reading.getId())
                        .deviceId(device.getDeviceId())
                        .deviceCode(device.getDeviceCode())
                        .waterLevel(reading.getWaterLevel())
                        .batteryLevel(reading.getBatteryLevel())
                        .signalStrength(reading.getSignalStrength())
                        .solarVoltage(reading.getSolarVoltage())
                        .recordedAt(reading.getRecordedAt())
                        .createdAt(reading.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private IotDevice getDeviceOrThrow(String deviceId) {
        return iotDeviceRepository.findById(deviceId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thiết bị IoT"));
    }

    private String normalizeDeviceCode(String deviceCode) {
        return deviceCode.trim().replace(":", "_").replace("-", "_").toUpperCase();
    }

    private String resolveAreaIdByLatLon(Double lat, Double lon) {
        List<Area> areas = areaRepository.findAllWithLatLon();

        return areas.stream()
                .min(Comparator.comparingDouble(area -> distanceKm(lat, lon, area.getLat(), area.getLon())))
                .map(Area::getAreaId)
                .orElse(null);
    }

    // Công thức Haversine để tính khoảng cách giữa 2 điểm lat/lon.
    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int earthRadiusKm = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadiusKm * c;
    }

    private IotDeviceResponse toDeviceResponse(IotDevice device) {
        Map<String, Area> areaMap = areaRepository.findAllById(
                        device.getAreaId() == null ? List.of() : List.of(device.getAreaId())
                )
                .stream()
                .collect(Collectors.toMap(Area::getAreaId, area -> area));

        Area area = device.getAreaId() == null ? null : areaMap.get(device.getAreaId());

        return IotDeviceResponse.builder()
                .deviceId(device.getDeviceId())
                .deviceCode(device.getDeviceCode())
                .tenThietBi(device.getTenThietBi())
                .areaId(device.getAreaId())
                .tenKhuVuc(area != null ? area.getTenKhuVuc() : null)
                .lat(device.getLat())
                .lon(device.getLon())
                .nguongCanhBao(device.getNguongCanhBao())
                .trangThai(device.getTrangThai())
                .approvedBy(device.getApprovedBy())
                .approvedAt(device.getApprovedAt())
                .rejectedBy(device.getRejectedBy())
                .rejectedAt(device.getRejectedAt())
                .lastSeenAt(device.getLastSeenAt())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }
}
