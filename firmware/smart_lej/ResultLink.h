#pragma once

#include <string>

#include "LiveReading.h"
#include "ResultPayload.h"

namespace smartlej {

void startResultLink();
bool phoneListensForResults();
std::string playerSetByPhone();
void notifyPhoneOfResult(const MeasuredRun& run);
void notifyListenersOfLiveReading(const LiveReading& reading);

}
