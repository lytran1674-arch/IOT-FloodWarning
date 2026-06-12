package net.javaguides.ems_backend.iot.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.javaguides.ems_backend.common.ApiResponse;
import net.javaguides.ems_backend.iot.dto.*;
import net.javaguides.ems_backend.iot.service.IotDeviceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/iot-device")
@RequiredArgsConstructor
public class IotDeviceController {

    private final IotDeviceService iotDeviceService;

    @GetMapping
    public ApiResponse<List<IotDeviceResponse>>getAllDevice() {
        return ApiResponse.ok(iotDeviceService.getAllDevices());
    }
    
    @PostMapping("/register-device")
    public ApiResponse<IotDeviceResponse> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        return ApiResponse.ok("Đăng ký thiết bị thành công, đang chờ Admin duyệt", iotDeviceService.registerDevice(request));
    }

    @GetMapping("/pending")
    public ApiResponse<List<IotDeviceResponse>> getPendingDevices() {
        return ApiResponse.ok(iotDeviceService.getPendingDevices());
    }

    @PatchMapping("/{deviceId}/approve")
    public ApiResponse<IotDeviceResponse> approveDevice(
            @PathVariable String deviceId,
            @RequestParam String adminId
    ) {
        return ApiResponse.ok("Duyệt thiết bị thành công", iotDeviceService.approveDevice(deviceId, adminId));
    }

    @PatchMapping("/{deviceId}/reject")
    public ApiResponse<IotDeviceResponse> rejectDevice(
            @PathVariable String deviceId,
            @RequestParam String adminId
    ) {
        return ApiResponse.ok("Từ chối thiết bị thành công", iotDeviceService.rejectDevice(deviceId, adminId));
    }

    // ESP32 gọi API này trước khi gửi dữ liệu.
    @GetMapping("/check-active")
    public ApiResponse<DeviceActiveResponse> checkActive(@RequestParam String deviceCode) {
        return ApiResponse.ok(iotDeviceService.checkActive(deviceCode));
    }

    // ESP32 chỉ được gửi dữ liệu khi thiết bị ACTIVE.
    @PostMapping("/sensor-data")
    public ApiResponse<SensorReadingResponse> saveSensorData(@Valid @RequestBody SensorReadingRequest request) {
        return ApiResponse.ok("Lưu dữ liệu cảm biến thành công", iotDeviceService.saveSensorData(request));
    }

    @GetMapping("/{deviceId}/readings/latest")
    public ApiResponse<List<SensorReadingResponse>> getLatestReadings(@PathVariable String deviceId) {
        return ApiResponse.ok(iotDeviceService.getLatestReadings(deviceId));
    }
}
