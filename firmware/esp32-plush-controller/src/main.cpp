/*
 * PlushBrain — ESP32 plush controller
 * -----------------------------------
 * A BLE peripheral that animates WS2812B LED "eyes" and an optional SG90 servo
 * "mouth" in response to JSON commands from the PlushBrain Android app.
 *
 * Protocol (see docs/esp32-protocol.md):
 *   The phone writes UTF-8 JSON to the RX characteristic, e.g.
 *     {"state":"talking","eyes":"happy","mouth":60}
 *   Fields are optional. "state" is a macro that sets a default eyes+mouth look.
 *
 * Transport: Nordic UART Service UUIDs, so you can also test with a generic BLE
 * terminal app (nRF Connect, Serial Bluetooth Terminal).
 *
 * Wiring: docs/hardware-guide.md
 *   - WS2812B data -> GPIO 5 (through a 330-470 ohm resistor)
 *   - SG90 signal  -> GPIO 18
 *   - Power LEDs + servo from an EXTERNAL 5V supply, common ground with the ESP32.
 *     Do NOT power the servo from the phone.
 */

#include <Arduino.h>
#include <NimBLEDevice.h>
#include <ArduinoJson.h>
#include <Adafruit_NeoPixel.h>
#include <ESP32Servo.h>

// ---------------------------------------------------------------- Config -----
static const char* DEVICE_NAME = "PlushBrain-Seal";
static const char* FW_VERSION  = "0.1.0";

#define SERVICE_UUID "6e400001-b5a3-f393-e0a9-e50e24dcca9e"
#define RX_UUID      "6e400002-b5a3-f393-e0a9-e50e24dcca9e"  // phone -> ESP32 (write)
#define TX_UUID      "6e400003-b5a3-f393-e0a9-e50e24dcca9e"  // ESP32 -> phone (notify)

#define LED_PIN   5
#define NUM_LEDS  2     // two eyes
#define SERVO_PIN 18
static const bool USE_SERVO = true;

// --------------------------------------------------------------- Globals -----
Adafruit_NeoPixel eyes(NUM_LEDS, LED_PIN, NEO_GRB + NEO_KHZ800);
Servo mouthServo;

NimBLECharacteristic* txChar = nullptr;
volatile bool deviceConnected = false;

String currentState = "idle";
String currentEyes  = "sleepy";
int    mouthTarget  = 0;   // 0..100 requested openness
int    mouthCurrent = 0;   // smoothed actual openness

// --------------------------------------------------------------- Helpers -----
uint32_t dim(uint32_t color, float f) {
  uint8_t r = (uint8_t)(((color >> 16) & 0xFF) * f);
  uint8_t g = (uint8_t)(((color >> 8) & 0xFF) * f);
  uint8_t b = (uint8_t)((color & 0xFF) * f);
  return eyes.Color(r, g, b);
}

void showEyes(uint32_t color) {
  for (int i = 0; i < NUM_LEDS; i++) eyes.setPixelColor(i, color);
  eyes.show();
}

void notifyStatus(bool ok, const char* err = nullptr) {
  if (!deviceConnected || txChar == nullptr) return;
  JsonDocument doc;
  doc["ok"] = ok;
  doc["state"] = currentState;
  if (err) doc["err"] = err;
  String out;
  serializeJson(doc, out);
  txChar->setValue((uint8_t*)out.c_str(), out.length());
  txChar->notify();
}

void applyState(const String& state) {
  currentState = state;
  if (state == "idle")           { currentEyes = "sleepy"; mouthTarget = 0; }
  else if (state == "listening") { currentEyes = "open";   mouthTarget = 0; }
  else if (state == "thinking")  { currentEyes = "blink";  mouthTarget = 0; }
  else if (state == "talking")   { currentEyes = "happy";  mouthTarget = 60; }
  else if (state == "error")     { currentEyes = "sad";    mouthTarget = 0; }
}

void handleCommand(const String& json) {
  JsonDocument doc;
  DeserializationError err = deserializeJson(doc, json);
  if (err) {
    Serial.printf("[BLE] bad JSON: %s\n", err.c_str());
    notifyStatus(false, "bad_json");
    return;
  }
  if (doc["state"].is<const char*>()) applyState(String((const char*)doc["state"]));
  if (doc["eyes"].is<const char*>())  currentEyes = String((const char*)doc["eyes"]);
  if (doc["mouth"].is<int>())         mouthTarget = constrain((int)doc["mouth"], 0, 100);
  Serial.printf("[BLE] state=%s eyes=%s mouth=%d\n",
                currentState.c_str(), currentEyes.c_str(), mouthTarget);
  notifyStatus(true);
}

// ---------------------------------------------------------- BLE callbacks -----
class ServerCallbacks : public NimBLEServerCallbacks {
  void onConnect(NimBLEServer* server) override {
    deviceConnected = true;
    Serial.println("[BLE] central connected");
  }
  void onDisconnect(NimBLEServer* server) override {
    deviceConnected = false;
    Serial.println("[BLE] central disconnected; advertising again");
    NimBLEDevice::startAdvertising();
  }
};

class RxCallbacks : public NimBLECharacteristicCallbacks {
  void onWrite(NimBLECharacteristic* characteristic) override {
    std::string value = characteristic->getValue();
    if (value.empty()) return;
    handleCommand(String(value.c_str()));
  }
};

// ------------------------------------------------------------ Animation ------
void animateEyes() {
  float phase = (millis() % 2000) / 2000.0f;          // 0..1
  float breathe = 0.5f + 0.5f * sinf(phase * 2 * PI); // 0..1

  uint32_t warm  = eyes.Color(255, 180, 80);
  uint32_t white = eyes.Color(220, 230, 255);
  uint32_t blue  = eyes.Color(80, 150, 255);
  uint32_t green = eyes.Color(80, 230, 150);
  uint32_t red   = eyes.Color(255, 60, 60);

  if (currentEyes == "sleepy")       showEyes(dim(warm, 0.15f + 0.15f * breathe));
  else if (currentEyes == "open")    showEyes(blue);
  else if (currentEyes == "blink")   showEyes(dim(white, 0.30f + 0.70f * breathe));
  else if (currentEyes == "happy")   showEyes(dim(green, 0.60f + 0.40f * breathe));
  else if (currentEyes == "sad")     showEyes(dim(red, 0.25f));
  else if (currentEyes == "rainbow") showEyes(eyes.gamma32(eyes.ColorHSV((uint16_t)(phase * 65535))));
  else                               showEyes(dim(white, 0.30f));
}

void animateMouth() {
  if (mouthCurrent < mouthTarget)      mouthCurrent += min(8, mouthTarget - mouthCurrent);
  else if (mouthCurrent > mouthTarget) mouthCurrent -= min(8, mouthCurrent - mouthTarget);
  if (USE_SERVO) {
    int angle = map(mouthCurrent, 0, 100, 0, 70); // 0..70 degrees of "open"
    mouthServo.write(angle);
  }
}

// ---------------------------------------------------------------- Setup ------
void setup() {
  Serial.begin(115200);
  delay(200);
  Serial.println("\n[PlushBrain] ESP32 controller booting...");

  eyes.begin();
  eyes.setBrightness(120);
  showEyes(eyes.Color(0, 0, 0));

  if (USE_SERVO) {
    mouthServo.setPeriodHertz(50);
    mouthServo.attach(SERVO_PIN, 500, 2400);
    mouthServo.write(0);
  }

  NimBLEDevice::init(DEVICE_NAME);
  NimBLEServer* server = NimBLEDevice::createServer();
  server->setCallbacks(new ServerCallbacks());

  NimBLEService* service = server->createService(SERVICE_UUID);
  NimBLECharacteristic* rx = service->createCharacteristic(
      RX_UUID, NIMBLE_PROPERTY::WRITE | NIMBLE_PROPERTY::WRITE_NR);
  rx->setCallbacks(new RxCallbacks());
  txChar = service->createCharacteristic(TX_UUID, NIMBLE_PROPERTY::NOTIFY);
  service->start();

  NimBLEAdvertising* advertising = NimBLEDevice::getAdvertising();
  advertising->addServiceUUID(SERVICE_UUID);
  advertising->setScanResponse(true);
  NimBLEDevice::startAdvertising();

  applyState("idle");
  Serial.printf("[PlushBrain] advertising as '%s' (fw %s)\n", DEVICE_NAME, FW_VERSION);
}

// ----------------------------------------------------------------- Loop ------
void loop() {
  animateEyes();
  animateMouth();
  delay(20);
}
