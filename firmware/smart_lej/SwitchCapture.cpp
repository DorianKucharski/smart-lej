#include "SwitchCapture.h"

#include <Arduino.h>

namespace smartlej {

namespace {

constexpr uint8_t startSwitchPin = D3;
constexpr uint8_t endSwitchPin = D7;
constexpr uint8_t capturedChangeSlots = 64;

volatile StickSwitch changedSwitches[capturedChangeSlots];
volatile bool pressedAfterChange[capturedChangeSlots];
volatile uint32_t changeTimesMs[capturedChangeSlots];
volatile uint8_t nextWriteSlot = 0;
volatile uint8_t nextReadSlot = 0;

void IRAM_ATTR storeLevelOf(StickSwitch changedSwitch, uint8_t pin) {
  const uint8_t writeSlot = nextWriteSlot;
  const uint8_t slotAfterWrite = (writeSlot + 1) % capturedChangeSlots;
  const bool everySlotIsTaken = slotAfterWrite == nextReadSlot;
  if (everySlotIsTaken) {
    return;
  }
  changedSwitches[writeSlot] = changedSwitch;
  pressedAfterChange[writeSlot] = digitalRead(pin) == LOW;
  changeTimesMs[writeSlot] = millis();
  nextWriteSlot = slotAfterWrite;
}

void IRAM_ATTR storeLevelOfStartSwitch() {
  storeLevelOf(StickSwitch::PlungerAtStart, startSwitchPin);
}

void IRAM_ATTR storeLevelOfEndSwitch() {
  storeLevelOf(StickSwitch::PlungerAtEnd, endSwitchPin);
}

}

void startSwitchCapture() {
  pinMode(startSwitchPin, INPUT_PULLUP);
  pinMode(endSwitchPin, INPUT_PULLUP);
  storeLevelOfStartSwitch();
  storeLevelOfEndSwitch();
  attachInterrupt(digitalPinToInterrupt(startSwitchPin), storeLevelOfStartSwitch, CHANGE);
  attachInterrupt(digitalPinToInterrupt(endSwitchPin), storeLevelOfEndSwitch, CHANGE);
}

std::optional<SwitchChange> takeOldestSwitchChange() {
  const uint8_t readSlot = nextReadSlot;
  const bool nothingWasCaptured = readSlot == nextWriteSlot;
  if (nothingWasCaptured) {
    return std::nullopt;
  }
  const SwitchChange change{changedSwitches[readSlot], pressedAfterChange[readSlot], changeTimesMs[readSlot]};
  nextReadSlot = (readSlot + 1) % capturedChangeSlots;
  return change;
}

}
