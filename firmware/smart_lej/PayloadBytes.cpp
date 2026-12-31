#include "PayloadBytes.h"

namespace smartlej {

std::string littleEndianBytes(uint32_t value, size_t byteCount) {
  std::string bytes;
  for (size_t index = 0; index < byteCount; index++) {
    bytes.push_back(static_cast<char>((value >> (8 * index)) & 0xFF));
  }
  return bytes;
}

}
