#include "SignalBuzzer.h"

#include <Arduino.h>
#include <driver/gpio.h>
#include <optional>

namespace smartlej {

namespace {

constexpr uint8_t buzzerPin = D10;

std::optional<StartedSignal> soundingSignal;

void letPinFeedBuzzerWithoutTransistor() {
  gpio_set_drive_capability(static_cast<gpio_num_t>(buzzerPin), GPIO_DRIVE_CAP_3);
}

}

void startSignalBuzzer() {
  pinMode(buzzerPin, OUTPUT);
  digitalWrite(buzzerPin, LOW);
  letPinFeedBuzzerWithoutTransistor();
}

void soundSignal(Signal signal, uint32_t nowMs) {
  soundingSignal = StartedSignal{signal, nowMs};
}

void driveSignalBuzzer(uint32_t nowMs) {
  const bool signalHasEnded = soundingSignal && signalIsOverAt(*soundingSignal, nowMs);
  if (signalHasEnded) {
    soundingSignal.reset();
  }
  const bool buzzerShouldSound = soundingSignal && buzzerSoundsAt(*soundingSignal, nowMs);
  digitalWrite(buzzerPin, buzzerShouldSound ? HIGH : LOW);
}

}
