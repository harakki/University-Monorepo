#include <stddef.h>

#include "../include/mySimpleComputer.h"

int sc_memoryInit(void) {
  for (int i = 0; i < RAM_SIZE; ++i) {
    random_access_memory[i] = 0;
  }

  return 0;
}
