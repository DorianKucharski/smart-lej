#include "RunDetector.h"

namespace smartlej {

namespace {

bool seriesIsAliveAt(const PulseSeries& series, uint32_t timeMs) {
  const bool seriesHasPulses = series.pulseCount > 0;
  return seriesHasPulses && timeMs - series.lastPulseMs < longestGapInsideSeriesMs;
}

PulseSeries seriesExtendedBy(const PulseSeries& series, uint32_t pulseMs) {
  return PulseSeries{series.firstPulseMs, pulseMs, series.pulseCount + 1};
}

PulseSeries seriesStartedBy(uint32_t pulseMs) {
  return PulseSeries{pulseMs, pulseMs, 1};
}

RunDetectorState runOpenedBy(const PulseSeries& series) {
  return RunDetectorState{true, series.firstPulseMs, series.lastPulseMs, series.pulseCount, series, true};
}

RunDetectorState runWithCountedPulses(const RunDetectorState& state, const PulseSeries& series, uint32_t addedPulses) {
  return RunDetectorState{true, state.runStartMs, series.lastPulseMs, state.countedPulses + addedPulses, series, true};
}

RunDetectorState stateWithUncountedSeries(const RunDetectorState& state, const PulseSeries& series) {
  return RunDetectorState{state.runIsOpen, state.runStartMs, state.lastCountedPulseMs, state.countedPulses, series, false};
}

FinishedRun finishedRunOf(const RunDetectorState& state) {
  const uint32_t durationMs = state.lastCountedPulseMs - state.runStartMs;
  return FinishedRun{durationMs, countedVolumeMl(state)};
}

}

uint32_t countedVolumeMl(const RunDetectorState& state) {
  return state.countedPulses * 1000 / pulsesPerLitre;
}

RunDetectorState detectorWithoutRun() {
  return RunDetectorState{false, 0, 0, 0, PulseSeries{0, 0, 0}, false};
}

RunDetectorState afterPulse(const RunDetectorState& state, uint32_t pulseMs) {
  const bool pulseContinuesSeries = seriesIsAliveAt(state.series, pulseMs);
  const PulseSeries series = pulseContinuesSeries ? seriesExtendedBy(state.series, pulseMs) : seriesStartedBy(pulseMs);
  const bool seriesWasAlreadyCounted = pulseContinuesSeries && state.seriesIsCounted;

  if (!state.runIsOpen) {
    const bool seriesStartsRun = series.pulseCount >= pulsesThatStartRun;
    return seriesStartsRun ? runOpenedBy(series) : stateWithUncountedSeries(state, series);
  }
  if (seriesWasAlreadyCounted) {
    return runWithCountedPulses(state, series, 1);
  }
  const bool seriesResumesRun = series.pulseCount >= pulsesThatResumeRun;
  return seriesResumesRun ? runWithCountedPulses(state, series, series.pulseCount) : stateWithUncountedSeries(state, series);
}

TickOutcome afterTick(const RunDetectorState& state, uint32_t nowMs) {
  const TickOutcome nothingHappened{state, false, FinishedRun{0, 0}};
  if (!state.runIsOpen) {
    return nothingHappened;
  }
  const bool quietTimeHasPassed = nowMs - state.lastCountedPulseMs >= quietTimeThatEndsRunMs;
  const bool newSeriesIsStillComing = seriesIsAliveAt(state.series, nowMs);
  if (!quietTimeHasPassed || newSeriesIsStillComing) {
    return nothingHappened;
  }
  const bool runIsMoreThanDripping = state.countedPulses >= fewestPulsesOfKeptRun;
  return TickOutcome{detectorWithoutRun(), runIsMoreThanDripping, finishedRunOf(state)};
}

RunPhase phaseAt(const RunDetectorState& state, uint32_t nowMs) {
  if (!state.runIsOpen) {
    return RunPhase::Ready;
  }
  const bool liquidIsFlowing = nowMs - state.lastCountedPulseMs < longestGapInsideSeriesMs;
  return liquidIsFlowing ? RunPhase::Flowing : RunPhase::Paused;
}

uint32_t shownRunTimeMs(const RunDetectorState& state, uint32_t nowMs) {
  switch (phaseAt(state, nowMs)) {
    case RunPhase::Flowing:
      return nowMs - state.runStartMs;
    case RunPhase::Paused:
      return state.lastCountedPulseMs - state.runStartMs;
    default:
      return 0;
  }
}

}
