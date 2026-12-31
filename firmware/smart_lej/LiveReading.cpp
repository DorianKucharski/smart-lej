#include "LiveReading.h"

#include "PayloadBytes.h"

namespace smartlej {

bool nextReadingIsDue(const LiveReading& sent, uint32_t sentAtMs, const LiveReading& current, uint32_t nowMs) {
  const bool runChangedItsPhase = sent.phase != current.phase || sent.lastKeptRunNumber != current.lastKeptRunNumber;
  const bool deviceIsReady = current.phase == RunPhase::Ready;
  const uint32_t timeBetweenReadingsMs = deviceIsReady ? timeBetweenReadingsWhenReadyMs : timeBetweenReadingsInRunMs;
  return runChangedItsPhase || nowMs - sentAtMs >= timeBetweenReadingsMs;
}

std::string livePayloadOf(const LiveReading& reading) {
  return littleEndianBytes(static_cast<uint8_t>(reading.phase), 1) + littleEndianBytes(reading.timeMs, 4) +
         littleEndianBytes(reading.volumeMl, 2) + littleEndianBytes(reading.lastKeptRunNumber, 2);
}

}
