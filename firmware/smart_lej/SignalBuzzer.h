#pragma once

#include <stdint.h>

#include "SignalPattern.h"

namespace smartlej {

void startSignalBuzzer();
void soundSignal(Signal signal, uint32_t nowMs);
void driveSignalBuzzer(uint32_t nowMs);

}
