#include "ResultPayload.h"

namespace smartlej {

namespace {

bool byteContinuesUtf8Character(char byte) {
  return (static_cast<uint8_t>(byte) & 0xC0) == 0x80;
}

std::string littleEndianBytes(uint32_t value, size_t byteCount) {
  std::string bytes;
  for (size_t index = 0; index < byteCount; index++) {
    bytes.push_back(static_cast<char>((value >> (8 * index)) & 0xFF));
  }
  return bytes;
}

}

std::string playerNameThatFitsPayload(const std::string& name) {
  if (name.size() <= longestPlayerNameBytes) {
    return name;
  }
  size_t cutAt = longestPlayerNameBytes;
  while (cutAt > 0 && byteContinuesUtf8Character(name[cutAt])) {
    cutAt--;
  }
  return name.substr(0, cutAt);
}

std::string resultPayloadOf(const MeasuredRun& run) {
  return littleEndianBytes(run.number, 2) + littleEndianBytes(run.durationMs, 4) + littleEndianBytes(run.volumeMl, 2) +
         playerNameThatFitsPayload(run.player);
}

}
