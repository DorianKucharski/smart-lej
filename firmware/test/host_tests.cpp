#include <cassert>
#include <cstdio>
#include <string>

#include "../beer_bong_timer/ResultPayload.h"
#include "../beer_bong_timer/RunDetector.h"

using namespace bong;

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
  assert(outcome.keptRun.volumeMl == 500);
}

void lateSeriesOfEightPulsesDoesNotExtendRun() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 4000, 8);
  const TickOutcome outcome = afterTick(state, 6000);
  assert(outcome.runWasKept);
  assert(outcome.keptRun.durationMs == 1790);
  assert(outcome.keptRun.volumeMl == 500);
}

void lateSeriesOfNinePulsesExtendsRunAndPauseCounts() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 4000, 9);
  assert(!afterTick(state, 6000).runWasKept);
  const TickOutcome outcome = afterTick(state, 7080);
  assert(outcome.runWasKept);
  assert(outcome.keptRun.durationMs == 3080);
  assert(outcome.keptRun.volumeMl == 525);
}

void runDoesNotEndWhileNewSeriesIsStillComing() {
  const RunDetectorState mainFlow = afterSeries(detectorWithoutRun(), 1000, 180);
  const RunDetectorState state = afterSeries(mainFlow, 5750, 5);
  assert(afterTick(state, 5800).state.runIsOpen);
}

void runBelowHundredMillilitresIsDropped() {
  const RunDetectorState state = afterSeries(detectorWithoutRun(), 1000, 35);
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
  std::puts("14 host tests passed");
  return 0;
}
