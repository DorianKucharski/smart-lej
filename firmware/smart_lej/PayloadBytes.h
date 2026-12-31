#pragma once

#include <stddef.h>
#include <stdint.h>
#include <string>

namespace smartlej {

std::string littleEndianBytes(uint32_t value, size_t byteCount);

}
