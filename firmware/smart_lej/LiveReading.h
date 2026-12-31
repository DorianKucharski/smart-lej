#pragma once

#include <stdint.h>
#include <string>

#include "RunDetector.h"

namespace smartlej {

constexpr uint32_t timeBetweenReadingsInRunMs = 100;
constexpr uint32_t timeBetweenReadingsWhenReadyMs = 1000;

struct LiveReading {
  RunPhase phase;
  uint32_t timeMs;
  uint16_t volumeMl;
  uint16_t lastKeptRunNumber;
};

bool nextReadingIsDue(const LiveReading& sent, uint32_t sentAtMs, const LiveReading& current, uint32_t nowMs);
std::string livePayloadOf(const LiveReading& reading);

}
