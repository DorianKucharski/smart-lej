#include <Arduino.h>
#include <deque>
#include <string>

#include "LiveReading.h"
#include "PulseCapture.h"
#include "ResultLink.h"
#include "ResultPayload.h"
#include "RunDetector.h"
#include "SignalBuzzer.h"
#include "StickDetector.h"
#include "SwitchCapture.h"
#include "TimerScreen.h"

namespace {

constexpr size_t mostRunsKeptForPhone = 20;
constexpr uint32_t shortestTimeBetweenSendsMs = 100;
constexpr uint32_t serialSpeed = 115200;

smartlej::RunDetectorState detector = smartlej::detectorWithoutRun();
smartlej::StickState stick = smartlej::stickWithoutRun();
std::deque<smartlej::MeasuredRun> runsKeptForPhone;
smartlej::MeasuredRun lastMeasuredRun{0, 0, 0, ""};
std::string playerOfOpenRun;
uint32_t lastSendMs = 0;
smartlej::LiveReading sentReading{smartlej::RunPhase::Ready, 0, 0, 0};
uint32_t readingSentAtMs = 0;
smartlej::ScreenContent drawnContent{false, false, 0, 0, "", false, 0};
bool screenWasDrawn = false;

void rememberStartOfRun() {
  playerOfOpenRun = smartlej::playerSetByPhone();
  smartlej::soundSignal(smartlej::Signal::RunStarted, millis());
}

void feedDetectorWithCapturedPulses() {
  while (const std::optional<uint32_t> pulseMs = smartlej::takeOldestCapturedPulseMs()) {
    const bool runWasOpen = detector.runIsOpen;
    detector = smartlej::afterPulse(detector, *pulseMs);
    const bool pulseOpenedRun = !runWasOpen && detector.runIsOpen;
    if (pulseOpenedRun) {
      rememberStartOfRun();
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

void keepFinishedRun(const smartlej::FinishedRun& run, uint32_t nowMs) {
  const uint16_t runNumber = lastMeasuredRun.number + 1;
  lastMeasuredRun =
      smartlej::MeasuredRun{runNumber, run.durationMs, static_cast<uint16_t>(run.volumeMl), playerOfOpenRun};
  keepRunForPhone(lastMeasuredRun);
  smartlej::soundSignal(smartlej::Signal::RunWasKept, nowMs);
  Serial.printf("run %u %lu ms %u ml\n", static_cast<unsigned>(lastMeasuredRun.number),
                static_cast<unsigned long>(lastMeasuredRun.durationMs),
                static_cast<unsigned>(lastMeasuredRun.volumeMl));
}

void moveStickToTime(uint32_t timeMs) {
  const bool stickWasUnloaded = stick.stage == smartlej::StickStage::NotLoaded;
  const smartlej::StickOutcome outcome = smartlej::afterStickTime(stick, timeMs);
  stick = outcome.state;
  const bool stickWasJustLoaded = stickWasUnloaded && stick.stage == smartlej::StickStage::Loaded;
  if (stickWasJustLoaded) {
    smartlej::soundSignal(smartlej::Signal::DeviceIsReady, millis());
  }
  if (outcome.keptRun) {
    keepFinishedRun(*outcome.keptRun, millis());
  }
}

void feedStickWithSwitchChanges() {
  while (const std::optional<smartlej::SwitchChange> change = smartlej::takeOldestSwitchChange()) {
    moveStickToTime(change->timeMs);
    const bool runWasOpen = stick.stage == smartlej::StickStage::Running;
    stick = smartlej::afterSwitchChange(stick, *change);
    const bool changeOpenedRun = !runWasOpen && stick.stage == smartlej::StickStage::Running;
    if (changeOpenedRun) {
      rememberStartOfRun();
    }
    const bool startSwitchChanged = change->changedSwitch == smartlej::StickSwitch::PlungerAtStart;
    Serial.printf("switch %s %s %lu\n", startSwitchChanged ? "start" : "end",
                  change->isPressed ? "pressed" : "released", static_cast<unsigned long>(change->timeMs));
  }
}

void closeRunAfterQuietTime(uint32_t nowMs) {
  const smartlej::TickOutcome outcome = smartlej::afterTick(detector, nowMs);
  detector = outcome.state;
  if (outcome.runWasKept) {
    keepFinishedRun(outcome.keptRun, nowMs);
  }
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

smartlej::LiveReading liveReadingAt(uint32_t nowMs) {
  const bool stickRunIsOpen = stick.stage == smartlej::StickStage::Running;
  if (stickRunIsOpen) {
    return smartlej::LiveReading{smartlej::RunPhase::Flowing, nowMs - stick.runStartMs,
                                 static_cast<uint16_t>(smartlej::stickPortionMl), lastMeasuredRun.number};
  }
  const smartlej::RunPhase phase = smartlej::phaseAt(detector, nowMs);
  if (phase == smartlej::RunPhase::Ready) {
    return smartlej::LiveReading{phase, lastMeasuredRun.durationMs, lastMeasuredRun.volumeMl, lastMeasuredRun.number};
  }
  return smartlej::LiveReading{phase, smartlej::shownRunTimeMs(detector, nowMs),
                               static_cast<uint16_t>(smartlej::countedVolumeMl(detector)), lastMeasuredRun.number};
}

void sendLiveReadingWhenDue(const smartlej::LiveReading& reading, uint32_t nowMs) {
  if (!smartlej::nextReadingIsDue(sentReading, readingSentAtMs, reading, nowMs)) {
    return;
  }
  smartlej::notifyListenersOfLiveReading(reading);
  sentReading = reading;
  readingSentAtMs = nowMs;
}

smartlej::ScreenContent contentToShow(const smartlej::LiveReading& reading) {
  const bool deviceIsReady = reading.phase == smartlej::RunPhase::Ready;
  const std::string shownPlayer = deviceIsReady ? smartlej::playerSetByPhone() : playerOfOpenRun;
  const bool stickIsLoaded = stick.stage == smartlej::StickStage::Loaded;
  return smartlej::ScreenContent{deviceIsReady, stickIsLoaded, reading.timeMs, reading.volumeMl, shownPlayer,
                                 smartlej::phoneListensForResults(), static_cast<uint8_t>(runsKeptForPhone.size())};
}

void redrawScreenWhenContentChanged(const smartlej::LiveReading& reading) {
  const smartlej::ScreenContent content = contentToShow(reading);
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
  smartlej::startSwitchCapture();
  smartlej::soundSignal(smartlej::Signal::DeviceIsReady, millis());
}

void loop() {
  feedDetectorWithCapturedPulses();
  feedStickWithSwitchChanges();
  const uint32_t nowMs = millis();
  moveStickToTime(nowMs);
  closeRunAfterQuietTime(nowMs);
  smartlej::driveSignalBuzzer(nowMs);
  sendOldestKeptRunToPhone(nowMs);
  const smartlej::LiveReading reading = liveReadingAt(nowMs);
  sendLiveReadingWhenDue(reading, nowMs);
  redrawScreenWhenContentChanged(reading);
  delay(1);
}
