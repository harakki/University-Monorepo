#include <iostream>

#include "gomoku/Gameplay.h"

int main() {
  auto game = std::make_unique<Gameplay>();
  game->run();
  return 0;
}
