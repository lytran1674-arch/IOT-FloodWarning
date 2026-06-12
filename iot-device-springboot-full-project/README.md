# IoT Device Spring Boot Module

Module này dùng cho luồng:

1. ESP32 chạy lần đầu lấy MAC Address làm `deviceCode`.
2. ESP32 gọi `POST /iot-device/register-device`.
3. Backend lưu thiết bị với trạng thái `PENDING`.
4. Admin xem danh sách `GET /iot-device/pending`.
5. Admin duyệt hoặc từ chối:
   - `PATCH /iot-device/{deviceId}/approve?adminId=...`
   - `PATCH /iot-device/{deviceId}/reject?adminId=...`
6. ESP32 gọi `GET /iot-device/check-active?deviceCode=...`.
7. Chỉ khi thiết bị `ACTIVE`, ESP32 mới được gọi `POST /iot-device/sensor-data`.
8. Backend lưu dữ liệu vào bảng `iot_sensor_readings`.

## Cách gắn vào project hiện tại trong VS Code

Copy thư mục:

```txt
src/main/java/net/javaguides/ems_backend/iot
src/main/java/net/javaguides/ems_backend/common
src/main/java/net/javaguides/ems_backend/config
src/main/java/net/javaguides/ems_backend/area
```

vào project Spring Boot của bạn.

Nếu project của bạn dùng package khác `net.javaguides.ems_backend`, hãy đổi dòng `package ...` ở đầu các file.

## Dependency cần có trong `pom.xml`

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

## Test nhanh bằng Postman

### 1. Đăng ký thiết bị lần đầu

POST `http://localhost:8080/iot-device/register-device`

```json
{
  "deviceCode": "ESP32_AA_BB_CC_DD",
  "tenThietBi": "Cam bien muc nuoc 01",
  "lat": 10.871230,
  "lon": 106.803450
}
```

Kết quả: `trangThai = PENDING`.

### 2. Lấy danh sách chờ duyệt

GET `http://localhost:8080/iot-device/pending`

### 3. Duyệt thiết bị

PATCH `http://localhost:8080/iot-device/{deviceId}/approve?adminId=ADMIN001`

### 4. ESP32 kiểm tra thiết bị đã ACTIVE chưa

GET `http://localhost:8080/iot-device/check-active?deviceCode=ESP32_AA_BB_CC_DD`

### 5. Gửi dữ liệu cảm biến

POST `http://localhost:8080/iot-device/sensor-data`

```json
{
  "deviceCode": "ESP32_AA_BB_CC_DD",
  "waterLevel": 8.5,
  "batteryLevel": 92.0,
  "signalStrength": -55,
  "solarVoltage": 5.1
}
```

Nếu thiết bị chưa ACTIVE, backend sẽ trả lỗi `403`.


## Lỗi `mvn : The term 'mvn' is not recognized`

Lỗi này nghĩa là Windows chưa nhận lệnh Maven.

Cách 1: Cài Maven rồi mở PowerShell mới:

```powershell
mvn -v
```

Nếu hiện phiên bản Maven là được.

Cách 2: Trong VS Code, mở đúng thư mục có file `pom.xml`, sau đó chạy file:

```txt
src/main/java/net/javaguides/ems_backend/EmsBackendIotApplication.java
```

bằng nút `Run`.

Lưu ý: phải mở đúng thư mục project, ví dụ:

```txt
iot-device-springboot-full-project
```

Không mở nhầm thư mục con `src`.
