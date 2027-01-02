#include "TimerScreen.h"

#include <Arduino.h>
#include <U8g2lib.h>
#include <Wire.h>

namespace smartlej {

namespace {

constexpr uint32_t displayBusHz = 400000;
constexpr int topLineBaselineY = 11;
constexpr int timeBaselineY = 44;
constexpr int bottomLineBaselineY = 63;
constexpr int screenWidth = 128;

U8G2_SSD1306_128X64_NONAME_F_HW_I2C display(U8G2_R0, U8X8_PIN_NONE);

void drawTextEndingAtRightEdge(int baselineY, const char* text) {
  display.drawUTF8(screenWidth - display.getUTF8Width(text), baselineY, text);
}

void drawTopLine(const ScreenContent& content) {
  display.setFont(u8g2_font_6x13_te);
  display.drawUTF8(0, topLineBaselineY, content.player.c_str());
  char linkText[12];
  if (content.phoneListensForResults) {
    snprintf(linkText, sizeof(linkText), "BT");
  } else if (content.unsentRunCount > 0) {
    snprintf(linkText, sizeof(linkText), "kept %u", static_cast<unsigned>(content.unsentRunCount));
  } else {
    snprintf(linkText, sizeof(linkText), "no BT");
  }
  drawTextEndingAtRightEdge(topLineBaselineY, linkText);
}

void drawTime(uint32_t timeMs) {
  char timeText[12];
  snprintf(timeText, sizeof(timeText), "%lu.%02lu", static_cast<unsigned long>(timeMs / 1000),
           static_cast<unsigned long>(timeMs % 1000 / 10));
  display.setFont(u8g2_font_logisoso24_tn);
  const int timeWidth = display.getStrWidth(timeText);
  display.drawStr(0, timeBaselineY, timeText);
  display.setFont(u8g2_font_6x13_te);
  display.drawStr(timeWidth + 4, timeBaselineY, "s");
}

void drawBottomLine(const ScreenContent& content) {
  display.setFont(u8g2_font_6x13_te);
  if (content.deviceIsReady) {
    display.drawStr(0, bottomLineBaselineY, content.stickIsLoaded ? "GO" : "READY");
  }
  char volumeText[12];
  snprintf(volumeText, sizeof(volumeText), "%lu ml", static_cast<unsigned long>(content.shownVolumeMl));
  drawTextEndingAtRightEdge(bottomLineBaselineY, volumeText);
}

}

void startTimerScreen() {
  display.setBusClock(displayBusHz);
  display.begin();
}

void drawOnTimerScreen(const ScreenContent& content) {
  display.clearBuffer();
  drawTopLine(content);
  drawTime(content.shownTimeMs);
  drawBottomLine(content);
  display.sendBuffer();
}

}
