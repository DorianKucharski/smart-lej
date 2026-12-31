#pragma once

#include <stdint.h>

namespace smartlej {

constexpr uint32_t longestGapInsideSeriesMs = 150;
constexpr uint32_t pulsesThatStartRun = 18;
constexpr uint32_t pulsesThatResumeRun = 9;
constexpr uint32_t quietTimeThatEndsRunMs = 3000;
constexpr uint32_t fewestPulsesOfKeptRun = 32;
constexpr uint32_t pulsesPerLitre = 318;

enum class RunPhase : uint8_t { Ready, Flowing, Paused };

struct PulseSeries {
  uint32_t firstPulseMs;
  uint32_t lastPulseMs;
  uint32_t pulseCount;
};

struct RunDetectorState {
  bool runIsOpen;
  uint32_t runStartMs;
  uint32_t lastCountedPulseMs;
  uint32_t countedPulses;
  PulseSeries series;
  bool seriesIsCounted;
};

struct FinishedRun {
  uint32_t durationMs;
  uint32_t volumeMl;
};

struct TickOutcome {
  RunDetectorState state;
  bool runWasKept;
  FinishedRun keptRun;
};

RunDetectorState detectorWithoutRun();
RunDetectorState afterPulse(const RunDetectorState& state, uint32_t pulseMs);
TickOutcome afterTick(const RunDetectorState& state, uint32_t nowMs);
RunPhase phaseAt(const RunDetectorState& state, uint32_t nowMs);
uint32_t shownRunTimeMs(const RunDetectorState& state, uint32_t nowMs);
uint32_t countedVolumeMl(const RunDetectorState& state);

}
