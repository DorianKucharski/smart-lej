#include "ResultLink.h"

#include <Arduino.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <mutex>
#include <set>

namespace smartlej {

namespace {

constexpr char advertisedDeviceName[] = "SmartLej";
constexpr char timerServiceUuid[] = "7b1d0001-5c3a-4e2b-9f6a-2d8c41e0b7a5";
constexpr char resultCharacteristicUuid[] = "7b1d0002-5c3a-4e2b-9f6a-2d8c41e0b7a5";
constexpr char playerCharacteristicUuid[] = "7b1d0003-5c3a-4e2b-9f6a-2d8c41e0b7a5";
constexpr char liveCharacteristicUuid[] = "7b1d0004-5c3a-4e2b-9f6a-2d8c41e0b7a5";

constexpr uint16_t notificationsBit = 0x0001;
constexpr uint32_t mostConnectionsAtOnce = CONFIG_BT_NIMBLE_MAX_CONNECTIONS;

BLECharacteristic* resultCharacteristic = nullptr;
BLECharacteristic* liveCharacteristic = nullptr;
std::mutex resultListenersGuard;
std::set<uint16_t> connectionsListeningForResults;
std::mutex playerGuard;
std::string playerFromPhone;

void forgetResultListener(uint16_t connectionHandle) {
  const std::lock_guard<std::mutex> lock(resultListenersGuard);
  connectionsListeningForResults.erase(connectionHandle);
}

void rememberResultListener(uint16_t connectionHandle) {
  const std::lock_guard<std::mutex> lock(resultListenersGuard);
  connectionsListeningForResults.insert(connectionHandle);
}

class ConnectionWatcher : public BLEServerCallbacks {
  void onConnect(BLEServer* server) override {
    const uint32_t connectionsWithNewOne = server->getConnectedCount() + 1;
    if (connectionsWithNewOne < mostConnectionsAtOnce) {
      BLEDevice::startAdvertising();
    }
  }

  void onDisconnect(BLEServer*, ble_gap_conn_desc* connection) override {
    forgetResultListener(connection->conn_handle);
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

class ResultSubscriptionWatcher : public BLECharacteristicCallbacks {
  void onSubscribe(BLECharacteristic*, ble_gap_conn_desc* connection, uint16_t subscriptionBits) override {
    const bool notificationsAreWanted = (subscriptionBits & notificationsBit) != 0;
    if (notificationsAreWanted) {
      rememberResultListener(connection->conn_handle);
    } else {
      forgetResultListener(connection->conn_handle);
    }
  }
};

ConnectionWatcher connectionWatcher;
ResultSubscriptionWatcher resultSubscriptionWatcher;
PlayerReceiver playerReceiver;

}

void startResultLink() {
  BLEDevice::init(advertisedDeviceName);
  BLEServer* server = BLEDevice::createServer();
  server->setCallbacks(&connectionWatcher);
  BLEService* timerService = server->createService(timerServiceUuid);

  resultCharacteristic = timerService->createCharacteristic(
      resultCharacteristicUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);
  resultCharacteristic->setCallbacks(&resultSubscriptionWatcher);

  liveCharacteristic = timerService->createCharacteristic(
      liveCharacteristicUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY);

  BLECharacteristic* playerCharacteristic = timerService->createCharacteristic(
      playerCharacteristicUuid, BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_WRITE);
  playerCharacteristic->setCallbacks(&playerReceiver);

  timerService->start();
  BLEAdvertising* advertising = BLEDevice::getAdvertising();
  advertising->addServiceUUID(timerServiceUuid);
  advertising->setScanResponse(true);
  BLEDevice::startAdvertising();
}

bool phoneListensForResults() {
  const std::lock_guard<std::mutex> lock(resultListenersGuard);
  return !connectionsListeningForResults.empty();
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

void notifyListenersOfLiveReading(const LiveReading& reading) {
  const std::string payload = livePayloadOf(reading);
  liveCharacteristic->setValue(reinterpret_cast<const uint8_t*>(payload.data()), payload.size());
  liveCharacteristic->notify();
}

}
