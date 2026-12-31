#include "ResultLink.h"

#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <mutex>

namespace smartlej {

namespace {

constexpr char advertisedDeviceName[] = "SmartLej";
constexpr char timerServiceUuid[] = "7b1d0001-5c3a-4e2b-9f6a-2d8c41e0b7a5";
constexpr char resultCharacteristicUuid[] = "7b1d0002-5c3a-4e2b-9f6a-2d8c41e0b7a5";
constexpr char playerCharacteristicUuid[] = "7b1d0003-5c3a-4e2b-9f6a-2d8c41e0b7a5";

constexpr uint16_t notificationsBit = 0x0001;

BLECharacteristic* resultCharacteristic = nullptr;
volatile bool phoneHoldsConnection = false;
volatile bool phoneAskedForNotifications = false;
std::mutex playerGuard;
std::string playerFromPhone;

class ConnectionWatcher : public BLEServerCallbacks {
  void onConnect(BLEServer*) override {
    phoneHoldsConnection = true;
  }

  void onDisconnect(BLEServer*) override {
    phoneHoldsConnection = false;
    phoneAskedForNotifications = false;
    BLEDevice::startAdvertising();
  }
};

class PlayerReceiver : public BLECharacteristicCallbacks {
  void onWrite(BLECharacteristic* characteristic) override {
    const String written = characteristic->getValue();
    const std::string writtenName(written.c_str(), written.length());
    const std::lock_guard<std::mutex> lock(playerGuard);
    playerFromPhone = playerNameThatFitsPayload(writtenName);
  }
};

class SubscriptionWatcher : public BLECharacteristicCallbacks {
  void onSubscribe(BLECharacteristic*, ble_gap_conn_desc*, uint16_t subscriptionBits) override {
    phoneAskedForNotifications = (subscriptionBits & notificationsBit) != 0;
  }
};

ConnectionWatcher connectionWatcher;
SubscriptionWatcher subscriptionWatcher;
PlayerReceiver playerReceiver;

}

void startResultLink() {
  BLEDevice::init(advertisedDeviceName);
  BLEServer* server = BLEDevice::createServer();
  server->setCallbacks(&connectionWatcher);
  BLEService* timerService = server->createService(timerServiceUuid);

  resultCharacteristic = timerService->createCharacteristic(
      resultCharacteristicUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
  resultCharacteristic->setCallbacks(&subscriptionWatcher);

  BLECharacteristic* playerCharacteristic = timerService->createCharacteristic(
      playerCharacteristicUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_WRITE);
  playerCharacteristic->setCallbacks(&playerReceiver);

  timerService->start();
  BLEAdvertising* advertising = BLEDevice::getAdvertising();
  advertising->addServiceUUID(timerServiceUuid);
  advertising->setScanResponse(true);
  BLEDevice::startAdvertising();
}

bool phoneIsConnected() {
  return phoneHoldsConnection;
}

bool phoneListensForResults() {
  return phoneHoldsConnection && phoneAskedForNotifications;
}

std::string playerSetByPhone() {
  const std::lock_guard<std::mutex> lock(playerGuard);
  return playerFromPhone;
}

void notifyPhoneOfResult(const MeasuredRun& run) {
  const std::string payload = resultPayloadOf(run);
  resultCharacteristic->setValue(reinterpret_cast<const uint8_t*>(payload.data()), payload.size());
  resultCharacteristic->notify();
}

}
