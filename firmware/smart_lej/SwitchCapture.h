#pragma once

#include <optional>

#include "StickDetector.h"

namespace smartlej {

void startSwitchCapture();
std::optional<SwitchChange> takeOldestSwitchChange();

}
