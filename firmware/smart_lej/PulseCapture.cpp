#include "PulseCapture.h"

#include <Arduino.h>

namespace smartlej {

namespace {

constexpr uint8_t sensorPulsePin = D1;
constexpr uint8_t capturedPulseSlots = 64;

volatile uint32_t capturedPulseTimesMs[capturedPulseSlots];
volatile uint8_t nextWriteSlot = 0;
volatile uint8_t nextReadSlot = 0;

uint8_t slotAfter(uint8_t slot) {
  return (slot + 1) % capturedPulseSlots;
}

void IRAM_ATTR storeTimeOfSensorPulse() {
  const uint8_t writeSlot = nextWriteSlot;
  const uint8_t slotAfterWrite = (writeSlot + 1) % capturedPulseSlots;
  const bool everySlotIsTaken = slotAfterWrite == nextReadSlot;
  if (everySlotIsTaken) {
    return;
  }
  capturedPulseTimesMs[writeSlot] = millis();
  nextWriteSlot = slotAfterWrite;
}

}

void startPulseCapture() {
  pinMode(sensorPulsePin, INPUT_PULLUP);
  attachInterrupt(digitalPinToInterrupt(sensorPulsePin), storeTimeOfSensorPulse, FALLING);
}

std::optional<uint32_t> takeOldestCapturedPulseMs() {
  const uint8_t readSlot = nextReadSlot;
  const bool nothingWasCaptured = readSlot == nextWriteSlot;
  if (nothingWasCaptured) {
    return std::nullopt;
  }
  const uint32_t pulseMs = capturedPulseTimesMs[readSlot];
  nextReadSlot = slotAfter(readSlot);
  return pulseMs;
}

}
