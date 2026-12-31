#include <cassert>
#include <cstdio>
#include <string>

#include "../smart_lej/LiveReading.h"
#include "../smart_lej/ResultPayload.h"
#include "../smart_lej/RunDetector.h"
#include "../smart_lej/SignalPattern.h"

using namespace smartlej;

namespace {

constexpr uint32_t pulseSpacingMs = 10;

RunDetectorState afterSeries(RunDetectorState state, uint32_t firstPulseMs, uint32_t pulseCount) {
  for (uint32_t index = 0; index < pulseCount; index++) {
    state = afterPulse(state, firstPulseMs + index * pulseSpacingMs);
  }
  return state;
}

void seventeenPulsesDoNotStartRun() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 17);
  assert(phaseAt(state, 1170) == RunPhase::Ready);
}

void runStartsAtFirstPulseOfSeriesOfEighteen() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 18);
  assert(phaseAt(state, 1171) == RunPhase::Flowing);
  assert(shownRunTimeMs(state, 1200) == 200);
}

void pulsesSplitByLongGapDoNotStartRun() {
  const RunDetectorState firstHalf = afterSeries(detectorWithoutRun(), 1000, 9);
  const RunDetectorState state = afterSeries(firstHalf, 1300, 9);
  assert(phaseAt(state, 1390) == RunPhase::Ready);
}

void shownTimeFreezesAtLastPulseBeforeGap() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 100);
  assert(phaseAt(state, 2500) == RunPhase::Paused);
  assert(shownRunTimeMs(state, 2500) == 990);
}

void runEndsThreeSecondsAfterLastCountedPulse() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 180);
  const uint32_t lastPulseMs = 1000 + 179 * pulseSpacingMs;
  assert(!afterTick(state, lastPulseMs + 2999).runWasKept);
  assert(afterTick(state, lastPulseMs + 2999).state.runIsOpen);
  const TickOutcome outcome = afterTick(state, lastPulseMs + 3000);
  assert(outcome.runWasKept);
  assert(!outcome.state.runIsOpen);
  assert(outcome.keptRun.durationMs == 1790);
  assert(outcome.keptRun.volumeMl == 566);
}

void lateSeriesOfEightPulsesDoesNotExtendRun() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 4000, 8);
  const TickOutcome outcome = afterTick(state, 6000);
  assert(outcome.runWasKept);
  assert(outcome.keptRun.durationMs == 1790);
  assert(outcome.keptRun.volumeMl == 566);
}

void lateSeriesOfNinePulsesExtendsRunAndPauseCounts() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 4000, 9);
  assert(!afterTick(state, 6000).runWasKept);
  const TickOutcome outcome = afterTick(state, 7080);
  assert(outcome.runWasKept);
  assert(outcome.keptRun.durationMs == 3080);
  assert(outcome.keptRun.volumeMl == 594);
}

void runDoesNotEndWhileNewSeriesIsStillComing() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 5750, 5);
  assert(afterTick(state, 5800).state.runIsOpen);
}

void runBelowHundredMillilitresIsDropped() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 31);
  const TickOutcome outcome = afterTick(state, 5000);
  assert(!outcome.runWasKept);
  assert(!outcome.state.runIsOpen);
}

void nextFlowAfterFinishedRunStartsNewRun() {
  const RunDetectorState firstRun = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState ready = afterTick(firstRun, 9000).state;
  const RunDetectorState state = afterSeries(ready, 10000, 18);
  assert(shownRunTimeMs(state, 10200) == 200);
}

void detectorSurvivesWrapOfMillisecondClock() {
  const uint32_t justBeforeWrapMs = 0xFFFFFFFF - 50;
  const RunDetectorState state = afterSeries(detectorWithoutRun(), justBeforeWrapMs, 180);
  const uint32_t lastPulseMs = justBeforeWrapMs + 179 * pulseSpacingMs;
  const TickOutcome outcome = afterTick(state, lastPulseMs + 3000);
  assert(outcome.runWasKept);
  assert(outcome.keptRun.durationMs == 1790);
}

void payloadIsLittleEndianHeaderThenPlayer() {
  const std::string payload = resultPayloadOf(MeasuredRun{0x0102, 4820, 500, "Ola"});
  const std::string expected("\x02\x01\xD4\x12\x00\x00\xF4\x01Ola", 11);
  assert(payload == expected);
}

void payloadNeverExceedsTwentyBytes() {
  const std::string payload = resultPayloadOf(MeasuredRun{1, 1, 1, "A very long player name"});
  assert(payload.size() == 20);
}

void playerNameIsCutBetweenUtf8Characters() {
  const std::string elevenLettersThenTwoByteLetter = "Abcdefghijk\xC5\x82";
  assert(playerNameThatFitsPayload(elevenLettersThenTwoByteLetter) == "Abcdefghijk");
}

void volumeGrowsDuringRun() {
  const RunDetectorState atStart = afterSeries(detectorWithoutRun(), 1000, 18);
  const RunDetectorState later = afterSeries(detectorWithoutRun(), 1000, 159);
  assert(countedVolumeMl(atStart) == 56);
  assert(countedVolumeMl(later) == 500);
}

void livePayloadIsLittleEndianAndNineBytesLong() {
  const std::string payload = livePayloadOf(LiveReading{RunPhase::Flowing, 4820, 500, 0x0102});
  const std::string expected("\x01\xD4\x12\x00\x00\xF4\x01\x02\x01", 9);
  assert(payload == expected);
}

void readingInRunIsDueTenTimesPerSecond() {
  const LiveReading sent{RunPhase::Flowing, 1000, 100, 3};
  const LiveReading current{RunPhase::Flowing, 1099, 110, 3};
  assert(!nextReadingIsDue(sent, 5000, current, 5099));
  assert(nextReadingIsDue(sent, 5000, current, 5100));
}

void readingWhenReadyIsDueOncePerSecond() {
  const LiveReading reading{RunPhase::Ready, 4820, 500, 3};
  assert(!nextReadingIsDue(reading, 5000, reading, 5999));
  assert(nextReadingIsDue(reading, 5000, reading, 6000));
}

void changeOfPhaseOrKeptRunIsSentAtOnce() {
  const LiveReading ready{RunPhase::Ready, 4820, 500, 3};
  const LiveReading flowing{RunPhase::Flowing, 180, 56, 3};
  const LiveReading nextKeptRun{RunPhase::Ready, 5100, 510, 4};
  assert(nextReadingIsDue(ready, 5000, flowing, 5001));
  assert(nextReadingIsDue(ready, 5000, nextKeptRun, 5001));
}

void readySignalIsOneShortBeep() {
  const StartedSignal started{Signal::DeviceIsReady, 1000};
  assert(buzzerSoundsAt(started, 1000));
  assert(buzzerSoundsAt(started, 1059));
  assert(!buzzerSoundsAt(started, 1060));
  assert(signalIsOverAt(started, 1060));
}

void startSignalIsOneLongBeep() {
  const StartedSignal started{Signal::RunStarted, 1000};
  assert(buzzerSoundsAt(started, 1199));
  assert(!signalIsOverAt(started, 1199));
  assert(!buzzerSoundsAt(started, 1200));
  assert(signalIsOverAt(started, 1200));
}

void keptRunSignalIsTwoBeepsWithGap() {
  const StartedSignal started{Signal::RunWasKept, 1000};
  assert(buzzerSoundsAt(started, 1119));
  assert(!buzzerSoundsAt(started, 1120));
  assert(!buzzerSoundsAt(started, 1239));
  assert(buzzerSoundsAt(started, 1240));
  assert(buzzerSoundsAt(started, 1359));
  assert(!buzzerSoundsAt(started, 1360));
  assert(!signalIsOverAt(started, 1359));
  assert(signalIsOverAt(started, 1360));
}

void signalSurvivesWrapOfMillisecondClock() {
  const uint32_t shortlyBeforeWrap = 0xFFFFFFF0u;
  const StartedSignal started{Signal::RunStarted, shortlyBeforeWrap};
  const uint32_t hundredMsLater = shortlyBeforeWrap + 100;
  const uint32_t threeHundredMsLater = shortlyBeforeWrap + 300;
  assert(buzzerSoundsAt(started, hundredMsLater));
  assert(signalIsOverAt(started, threeHundredMsLater));
}

}

int main() {
  seventeenPulsesDoNotStartRun();
  runStartsAtFirstPulseOfSeriesOfEighteen();
  pulsesSplitByLongGapDoNotStartRun();
  shownTimeFreezesAtLastPulseBeforeGap();
  runEndsThreeSecondsAfterLastCountedPulse();
  lateSeriesOfEightPulsesDoesNotExtendRun();
  lateSeriesOfNinePulsesExtendsRunAndPauseCounts();
  runDoesNotEndWhileNewSeriesIsStillComing();
  runBelowHundredMillilitresIsDropped();
  nextFlowAfterFinishedRunStartsNewRun();
  detectorSurvivesWrapOfMillisecondClock();
  payloadIsLittleEndianHeaderThenPlayer();
  payloadNeverExceedsTwentyBytes();
  playerNameIsCutBetweenUtf8Characters();
  volumeGrowsDuringRun();
  livePayloadIsLittleEndianAndNineBytesLong();
  readingInRunIsDueTenTimesPerSecond();
  readingWhenReadyIsDueOncePerSecond();
  changeOfPhaseOrKeptRunIsSentAtOnce();
  readySignalIsOneShortBeep();
  startSignalIsOneLongBeep();
  keptRunSignalIsTwoBeepsWithGap();
  signalSurvivesWrapOfMillisecondClock();
  std::puts("23 host tests passed");
  return 0;
}
