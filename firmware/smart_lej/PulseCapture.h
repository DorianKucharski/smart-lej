#pragma once

#include <stdint.h>
#include <optional>

namespace smartlej {

void startPulseCapture();
std::optional<uint32_t> takeOldestCapturedPulseMs();

}
