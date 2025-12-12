#include <signal.h>
#include <stdio.h>
#include <termios.h>
#include <unistd.h>

void handle_sigint(int sig) {}

void handle_sigtstp(int sig) {}

int main(void) {
  signal(SIGINT, handle_sigint);
  signal(SIGTSTP, handle_sigtstp);

  struct termios oldt, newt;
  tcgetattr(STDIN_FILENO, &oldt);
  newt = oldt;
  newt.c_lflag &= ~(ICANON | ECHO);
  tcsetattr(STDIN_FILENO, TCSANOW, &newt);

  printf("ESC to exit\n");
  int ch;
  while ((ch = getchar()) != 27) {  // [esc]
    printf("%d ", ch);
  }
  tcsetattr(STDIN_FILENO, TCSANOW, &oldt);
  return 0;
}
