#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

#define ROWS 24
#define COLS 80

volatile int running = 1;

void restore() {
  printf("\033[?25h");  // turn on cursor
  printf("\033[0m");    // reset color
  fflush(stdout);
}

void sig_handler(int sig) {
  running = 0;
  restore();
  exit(0);
}

int main(int argc, char *argv[]) {
  signal(SIGINT, sig_handler);
  signal(SIGTERM, sig_handler);
  signal(SIGQUIT, sig_handler);

  int speed = 100000;
  int dir = 1;     // -1 = L; 1 = R
  int color = 32;  // green
  char symbol = '#';

  if (argc > 1) speed = atoi(argv[1]);
  if (argc > 2) dir = atoi(argv[2]);
  if (argc > 3) color = atoi(argv[3]);
  if (argc > 4) symbol = argv[4][0];

  printf("\033[?25l");        // turn off cursor
  printf("\033[%dm", color);  // set color

  int x, y, dx, dy;
  int prev_x, prev_y;

  if (dir == 1) {
    x = 1;
    y = 1;
    dx = 1;
    dy = 0;
  } else {
    x = 1;
    y = ROWS;
    dx = 1;
    dy = 0;
  }
  prev_x = x;
  prev_y = y;

  while (running) {
    // clear previous position
    printf("\033[%d;%dH ", prev_y, prev_x);

    // draw at new position
    printf("\033[%d;%dH%c", y, x, symbol);
    fflush(stdout);
    usleep(speed);

    prev_x = x;
    prev_y = y;

    // update position
    if (dir == 1) {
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
    } else {
      if (dy == 1 && y < ROWS)
        y++;
      else if (dy == 1 && y == ROWS) {
        dx = 1;
        dy = 0;
      } else if (dx == 1 && x < COLS)
        x++;
      else if (dx == 1 && x == COLS) {
        dy = -1;
        dx = 0;
      } else if (dy == -1 && y > 1)
        y--;
      else if (dy == -1 && y == 1) {
        dx = -1;
        dy = 0;
      } else if (dx == -1 && x > 1)
        x--;
      else if (dx == -1 && x == 1) {
        dy = 1;
        dx = 0;
      }
    }
  }
  restore();
  return 0;
}
