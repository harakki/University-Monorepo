#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

int main(void) {
  printf("\033[2J");  // clear screen

  int rows = 24, cols = 80;
  char *env_rows = getenv("LINES");
  char *env_cols = getenv("COLUMNS");
  if (env_rows) rows = atoi(env_rows);
  if (env_cols) cols = atoi(env_cols);

  int msg_len = 5;
  int row = rows / 2;
  int col = (cols - msg_len) / 2 + 1;

  printf("\033[%d;%dH", row, col);  // move cursor
  printf("HELLO");

  printf("\033[%d;1H", rows, 1);  // move cursor at the end
  return 0;
}
