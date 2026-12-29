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

bong::RunDetectorState detector = bong::detectorWithoutRun();
std::deque<bong::MeasuredRun> runsKeptForPhone;
bong::MeasuredRun lastMeasuredRun{0, 0, 0, ""};
std::string playerOfOpenRun;
uint32_t lastSendMs = 0;
bong::ScreenContent drawnContent{false, 0, 0, "", false, 0};
bool screenWasDrawn = false;

void feedDetectorWithCapturedPulses() {
  while (const std::optional<uint32_t> pulseMs = bong::takeOldestCapturedPulseMs()) {
    const bool runWasOpen = detector.runIsOpen;
    detector = bong::afterPulse(detector, *pulseMs);
    const bool pulseOpenedRun = !runWasOpen && detector.runIsOpen;
    if (pulseOpenedRun) {
      playerOfOpenRun = bong::playerSetByPhone();
      bong::soundSignal(bong::Signal::RunStarted, millis());
    }
    Serial.printf("pulse %lu\n", static_cast<unsigned long>(*pulseMs));
  }
}

void keepRunForPhone(const bong::MeasuredRun& run) {
  const bool keptRunsAreFull = runsKeptForPhone.size() >= mostRunsKeptForPhone;
  if (keptRunsAreFull) {
    runsKeptForPhone.pop_front();
  }
  runsKeptForPhone.push_back(run);
}

void closeRunAfterQuietTime(uint32_t nowMs) {
  const bong::TickOutcome outcome = bong::afterTick(detector, nowMs);
  detector = outcome.state;
  if (!outcome.runWasKept) {
    return;
  }
  const uint16_t runNumber = lastMeasuredRun.number + 1;
  lastMeasuredRun = bong::MeasuredRun{runNumber, outcome.keptRun.durationMs,
                                      static_cast<uint16_t>(outcome.keptRun.volumeMl), playerOfOpenRun};
  keepRunForPhone(lastMeasuredRun);
  bong::soundSignal(bong::Signal::RunWasKept, nowMs);
  Serial.printf("run %u %lu ms %u ml\n", static_cast<unsigned>(lastMeasuredRun.number),
                static_cast<unsigned long>(lastMeasuredRun.durationMs), static_cast<unsigned>(lastMeasuredRun.volumeMl));
}

void sendOldestKeptRunToPhone(uint32_t nowMs) {
  const bool sendIsDue = nowMs - lastSendMs >= shortestTimeBetweenSendsMs;
  if (runsKeptForPhone.empty() || !sendIsDue || !bong::phoneListensForResults()) {
    return;
  }
  bong::notifyPhoneOfResult(runsKeptForPhone.front());
  runsKeptForPhone.pop_front();
  lastSendMs = nowMs;
}

bong::ScreenContent contentToShowAt(uint32_t nowMs) {
  const bool deviceIsReady = bong::phaseAt(detector, nowMs) == bong::RunPhase::Ready;
  const uint32_t shownTimeMs = deviceIsReady ? lastMeasuredRun.durationMs : bong::shownRunTimeMs(detector, nowMs);
  const std::string shownPlayer = deviceIsReady ? bong::playerSetByPhone() : playerOfOpenRun;
  return bong::ScreenContent{deviceIsReady, shownTimeMs, lastMeasuredRun.volumeMl, shownPlayer,
                             bong::phoneIsConnected(), static_cast<uint8_t>(runsKeptForPhone.size())};
}

void redrawScreenWhenContentChanged(uint32_t nowMs) {
  const bong::ScreenContent content = contentToShowAt(nowMs);
  const bool contentIsAlreadyDrawn = screenWasDrawn && content == drawnContent;
  if (contentIsAlreadyDrawn) {
    return;
  }
  bong::drawOnTimerScreen(content);
  drawnContent = content;
  screenWasDrawn = true;
}

}

void setup() {
  Serial.begin(serialSpeed);
  Serial.setTxTimeoutMs(0);
  bong::startSignalBuzzer();
  bong::startTimerScreen();
  bong::startResultLink();
  bong::startPulseCapture();
  bong::soundSignal(bong::Signal::DeviceIsReady, millis());
}

void loop() {
  feedDetectorWithCapturedPulses();
  const uint32_t nowMs = millis();
  closeRunAfterQuietTime(nowMs);
  bong::driveSignalBuzzer(nowMs);
  sendOldestKeptRunToPhone(nowMs);
  redrawScreenWhenContentChanged(nowMs);
  delay(1);
}
