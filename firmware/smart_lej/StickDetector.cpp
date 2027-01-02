#include "StickDetector.h"

namespace smartlej {

namespace {

bool isHeldFor(const SwitchLevel& level, uint32_t heldMs, uint32_t nowMs) {
  return level.isPressed && nowMs - level.pressedSinceMs >= heldMs;
}

StickState stateInStage(const StickState& state, StickStage stage) {
  return StickState{stage, state.runStartMs, state.startSwitch, state.endSwitch};
}

StickOutcome withoutKeptRun(const StickState& state) {
  return StickOutcome{state, std::nullopt};
}

StickOutcome runFinishedBy(const StickState& state) {
  const uint32_t durationMs = state.endSwitch.pressedSinceMs - state.runStartMs;
  const StickState emptyStick = stateInStage(state, StickStage::NotLoaded);
  const bool runIsTooShort = durationMs < shortestKeptStickRunMs;
  return runIsTooShort ? withoutKeptRun(emptyStick) : StickOutcome{emptyStick, FinishedRun{durationMs, stickPortionMl}};
}

StickOutcome runningStickAfterTime(const StickState& state, uint32_t nowMs) {
  const bool plungerCameBack = isHeldFor(state.startSwitch, shortestPressThatIsNoBounceMs, nowMs);
  if (plungerCameBack) {
    return withoutKeptRun(stateInStage(state, StickStage::Loaded));
  }
  const bool plungerReachedEnd = isHeldFor(state.endSwitch, shortestPressThatIsNoBounceMs, nowMs);
  if (plungerReachedEnd) {
    return runFinishedBy(state);
  }
  const bool runWasAbandoned = nowMs - state.runStartMs >= longestStickRunMs;
  return withoutKeptRun(runWasAbandoned ? stateInStage(state, StickStage::NotLoaded) : state);
}

StickState loadedStickAfterTime(const StickState& state) {
  const bool switchesContradictEachOther = state.endSwitch.isPressed;
  return switchesContradictEachOther ? stateInStage(state, StickStage::NotLoaded) : state;
}

StickState unloadedStickAfterTime(const StickState& state, uint32_t nowMs) {
  const bool plungerRestsAtStart = isHeldFor(state.startSwitch, shortestStayThatLoadsStickMs, nowMs);
  const bool stickIsLoaded = plungerRestsAtStart && !state.endSwitch.isPressed;
  return stickIsLoaded ? stateInStage(state, StickStage::Loaded) : state;
}

}

StickState stickWithoutRun() {
  return StickState{StickStage::NotLoaded, 0, SwitchLevel{false, 0}, SwitchLevel{false, 0}};
}

StickState afterSwitchChange(const StickState& state, const SwitchChange& change) {
  const bool startSwitchChanged = change.changedSwitch == StickSwitch::PlungerAtStart;
  const SwitchLevel& levelBefore = startSwitchChanged ? state.startSwitch : state.endSwitch;
  if (levelBefore.isPressed == change.isPressed) {
    return state;
  }
  const SwitchLevel level{change.isPressed, change.timeMs};
  if (!startSwitchChanged) {
    return StickState{state.stage, state.runStartMs, state.startSwitch, level};
  }
  const bool plungerLeftStart = state.stage == StickStage::Loaded && !change.isPressed;
  if (plungerLeftStart) {
    return StickState{StickStage::Running, change.timeMs, level, state.endSwitch};
  }
  return StickState{state.stage, state.runStartMs, level, state.endSwitch};
}

StickOutcome afterStickTime(const StickState& state, uint32_t nowMs) {
  switch (state.stage) {
    case StickStage::Running:
      return runningStickAfterTime(state, nowMs);
    case StickStage::NotLoaded:
      return withoutKeptRun(unloadedStickAfterTime(state, nowMs));
    default:
      return withoutKeptRun(loadedStickAfterTime(state));
  }
}

}
