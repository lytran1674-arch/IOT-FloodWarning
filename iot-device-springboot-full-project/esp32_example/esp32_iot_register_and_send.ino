#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>

const char* WIFI_SSID = "YOUR_WIFI";
const char* WIFI_PASS = "YOUR_PASSWORD";

// Khi test local, đổi thành IP máy chạy Spring Boot, ví dụ:
// const char* BASE_URL = "http://192.168.1.10:8080/iot-device";
const char* BASE_URL = "http://api-lulut.io.vn/iot-device";

const char* TEN_THIET_BI = "Cam bien muc nuoc ESP32";
const double LAT = 10.871230;
const double LON = 106.803450;

#define TRIG_PIN 5
#define ECHO_PIN 18

String deviceCode;

void setup() {
  Serial.begin(115200);

  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);

  WiFi.begin(WIFI_SSID, WIFI_PASS);
  Serial.print("Dang ket noi WiFi");

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  Serial.println("\nDa ket noi WiFi");

  deviceCode = WiFi.macAddress();
  deviceCode.replace(":", "_");

  Serial.print("Device code: ");
  Serial.println(deviceCode);

  registerDevice();
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    delay(2000);
    return;
  }

  if (isDeviceActive()) {
    double waterLevel = readWaterLevel();
    sendSensorData(waterLevel);
  } else {
    Serial.println("Thiet bi chua ACTIVE, chua gui du lieu cam bien");
  }

  delay(10000);
}

void registerDevice() {
  HTTPClient http;
  String url = String(BASE_URL) + "/register-device";

  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<256> doc;
  doc["deviceCode"] = deviceCode;
  doc["tenThietBi"] = TEN_THIET_BI;
  doc["lat"] = LAT;
  doc["lon"] = LON;

  String body;
  serializeJson(doc, body);

  int httpCode = http.POST(body);

  Serial.print("Register HTTP code: ");
  Serial.println(httpCode);

  Serial.println(http.getString());

  http.end();
}

bool isDeviceActive() {
  HTTPClient http;
  String url = String(BASE_URL) + "/check-active?deviceCode=" + deviceCode;

  http.begin(url);

  int httpCode = http.GET();
  String payload = http.getString();

  Serial.print("Check active HTTP code: ");
  Serial.println(httpCode);
  Serial.println(payload);

  http.end();

  if (httpCode != 200) {
    return false;
  }

  StaticJsonDocument<512> doc;
  DeserializationError error = deserializeJson(doc, payload);

  if (error) {
    return false;
  }

  return doc["result"]["active"] == true;
}

void sendSensorData(double waterLevel) {
  HTTPClient http;
  String url = String(BASE_URL) + "/sensor-data";

  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<256> doc;
  doc["deviceCode"] = deviceCode;
  doc["waterLevel"] = waterLevel;
  doc["batteryLevel"] = 90.0;
  doc["signalStrength"] = WiFi.RSSI();
  doc["solarVoltage"] = 5.0;

  String body;
  serializeJson(doc, body);

  int httpCode = http.POST(body);

  Serial.print("Send sensor HTTP code: ");
  Serial.println(httpCode);
  Serial.println(http.getString());

  http.end();
}

double readWaterLevel() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);

  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);

  digitalWrite(TRIG_PIN, LOW);

  long duration = pulseIn(ECHO_PIN, HIGH, 30000);

  double distanceCm = duration * 0.034 / 2.0;

  // Ví dụ demo: chiều cao ống đo 10cm.
  double tankHeight = 10.0;
  double waterLevel = tankHeight - distanceCm;

  if (waterLevel < 0) {
    waterLevel = 0;
  }

  Serial.print("Water level: ");
  Serial.println(waterLevel);

  return waterLevel;
}
