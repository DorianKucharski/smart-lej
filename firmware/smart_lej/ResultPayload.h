#pragma once

#include <stdint.h>
#include <string>

namespace smartlej {

constexpr size_t longestPlayerNameBytes = 12;

struct MeasuredRun {
  uint16_t number;
  uint32_t durationMs;
  uint16_t volumeMl;
  std::string player;
};

std::string playerNameThatFitsPayload(const std::string& name);
std::string resultPayloadOf(const MeasuredRun& run);

}
