-- Nếu bạn đã có bảng areas thì không cần tạo lại bảng areas.
-- Bảng areas cần có tối thiểu: area_id, tenkhuvuc, lat, lon.

CREATE TABLE IF NOT EXISTS areas (
    area_id VARCHAR(50) PRIMARY KEY,
    tenkhuvuc VARCHAR(255) NOT NULL,
    mota TEXT NULL,
    parent_id VARCHAR(50) NULL,
    level INT NULL,
    lat DOUBLE NULL,
    lon DOUBLE NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS iot_devices (
    device_id VARCHAR(50) PRIMARY KEY,
    device_code VARCHAR(100) NOT NULL UNIQUE,
    area_id VARCHAR(50) NULL,
    ten_thiet_bi VARCHAR(255) NOT NULL,
    lat DOUBLE NOT NULL,
    lon DOUBLE NOT NULL,
    nguong_canh_bao DOUBLE NULL,

    -- PENDING: chờ duyệt
    -- ACTIVE: đã duyệt, được gửi dữ liệu
    -- REJECTED: bị từ chối
    -- INACTIVE: tạm ngưng
    -- ERROR: lỗi thiết bị
    trang_thai VARCHAR(30) NOT NULL,

    power_source VARCHAR(30) NULL,
    battery_capacity DOUBLE NULL,
    signal_strength INT NULL,
    solar_voltage DOUBLE NULL,

    approved_by VARCHAR(50) NULL,
    approved_at DATETIME NULL,
    rejected_by VARCHAR(50) NULL,
    rejected_at DATETIME NULL,

    last_seen_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_iot_devices_area
        FOREIGN KEY (area_id) REFERENCES areas(area_id)
);

CREATE TABLE IF NOT EXISTS iot_sensor_readings (
    id VARCHAR(50) PRIMARY KEY,
    device_id VARCHAR(50) NOT NULL,
    water_level DOUBLE NOT NULL,
    battery_level DOUBLE NULL,
    signal_strength INT NULL,
    solar_voltage DOUBLE NULL,
    recorded_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sensor_reading_device
        FOREIGN KEY (device_id) REFERENCES iot_devices(device_id)
);
