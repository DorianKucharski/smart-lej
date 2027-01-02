#pragma once

#include <stdint.h>
#include <string>

namespace smartlej {

struct ScreenContent {
  bool deviceIsReady;
  bool stickIsLoaded;
  uint32_t shownTimeMs;
  uint32_t shownVolumeMl;
  std::string player;
  bool phoneListensForResults;
  uint8_t unsentRunCount;

  bool operator==(const ScreenContent& other) const {
    return deviceIsReady == other.deviceIsReady && stickIsLoaded == other.stickIsLoaded &&
           shownTimeMs / 10 == other.shownTimeMs / 10 && shownVolumeMl == other.shownVolumeMl &&
           player == other.player && phoneListensForResults == other.phoneListensForResults &&
           unsentRunCount == other.unsentRunCount;
  }
};

void startTimerScreen();
void drawOnTimerScreen(const ScreenContent& content);

}
