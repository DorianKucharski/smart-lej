#pragma once

#include <string>

#include "ResultPayload.h"

namespace bong {

void startResultLink();
bool phoneIsConnected();
bool phoneListensForResults();
std::string playerSetByPhone();
void notifyPhoneOfResult(const MeasuredRun& run);

}
