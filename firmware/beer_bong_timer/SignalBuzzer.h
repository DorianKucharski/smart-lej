#pragma once

#include <stdint.h>

#include "SignalPattern.h"

namespace bong {

void startSignalBuzzer();
void soundSignal(Signal signal, uint32_t nowMs);
void driveSignalBuzzer(uint32_t nowMs);

}
