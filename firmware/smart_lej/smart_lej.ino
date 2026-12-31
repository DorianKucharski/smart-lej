#include <Arduino.h>
#include <deque>
#include <string>

#include "PulseCapture.h"
#include "ResultLink.h"
#include "ResultPayload.h"
#include "RunDetector.h"
#include "SignalBuzzer.h"
#include "TimerScreen.h"

namespace {

constexpr size_t mostRunsKeptForPhone = 20;
constexpr uint32_t shortestTimeBetweenSendsMs = 100;
constexpr uint32_t serialSpeed = 115200;

smartlej::RunDetectorState detector = smartlej::detectorWithoutRun();
std::deque<smartlej::MeasuredRun> runsKeptForPhone;
smartlej::MeasuredRun lastMeasuredRun{0, 0, 0, ""};
std::string playerOfOpenRun;
uint32_t lastSendMs = 0;
smartlej::ScreenContent drawnContent{false, 0, 0, "", false, 0};
bool screenWasDrawn = false;

void feedDetectorWithCapturedPulses() {
  while (const std::optional<uint32_t> pulseMs = smartlej::takeOldestCapturedPulseMs()) {
    const bool runWasOpen = detector.runIsOpen;
    detector = smartlej::afterPulse(detector, *pulseMs);
    const bool pulseOpenedRun = !runWasOpen && detector.runIsOpen;
    if (pulseOpenedRun) {
      playerOfOpenRun = smartlej::playerSetByPhone();
      smartlej::soundSignal(smartlej::Signal::RunStarted, millis());
    }
    Serial.printf("pulse %lu\n", static_cast<unsigned long>(*pulseMs));
  }
}

void keepRunForPhone(const smartlej::MeasuredRun& run) {
  const bool keptRunsAreFull = runsKeptForPhone.size() >= mostRunsKeptForPhone;
  if (keptRunsAreFull) {
    runsKeptForPhone.pop_front();
  }
  runsKeptForPhone.push_back(run);
}

void closeRunAfterQuietTime(uint32_t nowMs) {
  const smartlej::TickOutcome outcome = smartlej::afterTick(detector, nowMs);
  detector = outcome.state;
  if (!outcome.runWasKept) {
    return;
  }
  const uint16_t runNumber = lastMeasuredRun.number + 1;
  lastMeasuredRun = smartlej::MeasuredRun{runNumber, outcome.keptRun.durationMs,
                                      static_cast<uint16_t>(outcome.keptRun.volumeMl), playerOfOpenRun};
  keepRunForPhone(lastMeasuredRun);
  smartlej::soundSignal(smartlej::Signal::RunWasKept, nowMs);
  Serial.printf("run %u %lu ms %u ml\n", static_cast<unsigned>(lastMeasuredRun.number),
                static_cast<unsigned long>(lastMeasuredRun.durationMs), static_cast<unsigned>(lastMeasuredRun.volumeMl));
}

void sendOldestKeptRunToPhone(uint32_t nowMs) {
  const bool sendIsDue = nowMs - lastSendMs >= shortestTimeBetweenSendsMs;
  if (runsKeptForPhone.empty() || !sendIsDue || !smartlej::phoneListensForResults()) {
    return;
  }
  smartlej::notifyPhoneOfResult(runsKeptForPhone.front());
  runsKeptForPhone.pop_front();
  lastSendMs = nowMs;
}

smartlej::ScreenContent contentToShowAt(uint32_t nowMs) {
  const bool deviceIsReady = smartlej::phaseAt(detector, nowMs) == smartlej::RunPhase::Ready;
  const uint32_t shownTimeMs = deviceIsReady ? lastMeasuredRun.durationMs : smartlej::shownRunTimeMs(detector, nowMs);
  const std::string shownPlayer = deviceIsReady ? smartlej::playerSetByPhone() : playerOfOpenRun;
  return smartlej::ScreenContent{deviceIsReady, shownTimeMs, lastMeasuredRun.volumeMl, shownPlayer,
                             smartlej::phoneIsConnected(), static_cast<uint8_t>(runsKeptForPhone.size())};
}

void redrawScreenWhenContentChanged(uint32_t nowMs) {
  const smartlej::ScreenContent content = contentToShowAt(nowMs);
  const bool contentIsAlreadyDrawn = screenWasDrawn && content == drawnContent;
  if (contentIsAlreadyDrawn) {
    return;
  }
  smartlej::drawOnTimerScreen(content);
  drawnContent = content;
  screenWasDrawn = true;
}

}

void setup() {
  Serial.begin(serialSpeed);
  Serial.setTxTimeoutMs(0);
  smartlej::startSignalBuzzer();
  smartlej::startTimerScreen();
  smartlej::startResultLink();
  smartlej::startPulseCapture();
  smartlej::soundSignal(smartlej::Signal::DeviceIsReady, millis());
}

void loop() {
  feedDetectorWithCapturedPulses();
  const uint32_t nowMs = millis();
  closeRunAfterQuietTime(nowMs);
  smartlej::driveSignalBuzzer(nowMs);
  sendOldestKeptRunToPhone(nowMs);
  redrawScreenWhenContentChanged(nowMs);
  delay(1);
}
