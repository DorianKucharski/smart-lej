#pragma once

#include <stdint.h>

namespace bong {

enum class Signal : uint8_t { DeviceIsReady, RunStarted, RunWasKept };

struct StartedSignal {
  Signal signal;
  uint32_t startMs;
};

bool signalIsOverAt(const StartedSignal& started, uint32_t nowMs);
bool buzzerSoundsAt(const StartedSignal& started, uint32_t nowMs);

}
