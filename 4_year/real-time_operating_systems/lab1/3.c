#include <stdio.h>
#include <unistd.h>

#define ROWS 24
#define COLS 80

int main(void) {
  printf("\033[?25l");  // turn off cursor

  int x = 1, y = 1, dx = 1, dy = 0;
  int prev_x = x, prev_y = y;

  while (1) {
    // clear previous position
    printf("\033[%d;%dH ", prev_y, prev_x);

    // draw at new position
    printf("\033[%d;%dH#", y, x);
    fflush(stdout);
    usleep(100000);

    prev_x = x;
    prev_y = y;

    // update position
    if (dx == 1 && x < COLS)
      x++;
    else if (dx == 1 && x == COLS) {
      dx = 0;
      dy = 1;
    } else if (dy == 1 && y < ROWS)
      y++;
    else if (dy == 1 && y == ROWS) {
      dx = -1;
      dy = 0;
    } else if (dx == -1 && x > 1)
      x--;
    else if (dx == -1 && x == 1) {
      dx = 0;
      dy = -1;
    } else if (dy == -1 && y > 1)
      y--;
    else if (dy == -1 && y == 1) {
      dx = 1;
      dy = 0;
    }
  }

  printf("\033[?25h");  // turn on cursor
  printf("\033[24;1H");
  return 0;
}
