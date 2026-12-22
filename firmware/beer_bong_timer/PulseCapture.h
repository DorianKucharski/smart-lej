#pragma once

#include <stdint.h>
#include <optional>

namespace bong {

void startPulseCapture();
std::optional<uint32_t> takeOldestCapturedPulseMs();

}
