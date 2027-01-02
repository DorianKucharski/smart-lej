#pragma once

#include <stdint.h>
#include <optional>

#include "RunDetector.h"

namespace smartlej {

constexpr uint32_t shortestStayThatLoadsStickMs = 500;
constexpr uint32_t shortestPressThatIsNoBounceMs = 30;
constexpr uint32_t shortestKeptStickRunMs = 300;
constexpr uint32_t longestStickRunMs = 60000;
constexpr uint32_t stickPortionMl = 500;

enum class StickSwitch : uint8_t { PlungerAtStart, PlungerAtEnd };

struct SwitchChange {
  StickSwitch changedSwitch;
  bool isPressed;
  uint32_t timeMs;
};

struct SwitchLevel {
  bool isPressed;
  uint32_t pressedSinceMs;
};

enum class StickStage : uint8_t { NotLoaded, Loaded, Running };

struct StickState {
  StickStage stage;
  uint32_t runStartMs;
  SwitchLevel startSwitch;
  SwitchLevel endSwitch;
};

struct StickOutcome {
  StickState state;
  std::optional<FinishedRun> keptRun;
};

StickState stickWithoutRun();
StickState afterSwitchChange(const StickState& state, const SwitchChange& change);
StickOutcome afterStickTime(const StickState& state, uint32_t nowMs);

}
