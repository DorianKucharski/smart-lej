#include "SignalPattern.h"

namespace smartlej {

namespace {

struct BeepPattern {
  uint32_t beepCount;
  uint32_t beepMs;
  uint32_t gapMs;
};

constexpr BeepPattern oneShortBeep{1, 60, 0};
constexpr BeepPattern oneLongBeep{1, 200, 0};
constexpr BeepPattern twoBeeps{2, 120, 120};

BeepPattern patternOf(Signal signal) {
  switch (signal) {
    case Signal::RunStarted:
      return oneLongBeep;
    case Signal::RunWasKept:
      return twoBeeps;
    default:
      return oneShortBeep;
  }
}

uint32_t lengthMsOf(const BeepPattern& pattern) {
  const uint32_t gapCount = pattern.beepCount - 1;
  return pattern.beepCount * pattern.beepMs + gapCount * pattern.gapMs;
}

}

bool signalIsOverAt(const StartedSignal& started, uint32_t nowMs) {
  return nowMs - started.startMs >= lengthMsOf(patternOf(started.signal));
}

bool buzzerSoundsAt(const StartedSignal& started, uint32_t nowMs) {
  if (signalIsOverAt(started, nowMs)) {
    return false;
  }
  const BeepPattern pattern = patternOf(started.signal);
  const uint32_t timeInsideBeepAndGapMs = (nowMs - started.startMs) % (pattern.beepMs + pattern.gapMs);
  return timeInsideBeepAndGapMs < pattern.beepMs;
}

}
