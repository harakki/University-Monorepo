#include <stdlib.h>
#include <unistd.h>
#include <vingraph.h>
#include <stdio.h>
#include <sys/mman.h>
#include <math.h>
#include <time.h>

// fork + shared memory: control parameters and draw closed curve
int main(void)
{
    ConnectGraph();
    Text(2, 2, "lab2 - 3");

    float *a = (float *)mmap(NULL, sizeof(float), PROT_READ | PROT_WRITE, MAP_SHARED | MAP_ANON, -1, 0);
    float *b = (float *)mmap(NULL, sizeof(float), PROT_READ | PROT_WRITE, MAP_SHARED | MAP_ANON, -1, 0);
    if (a == MAP_FAILED || b == MAP_FAILED)
        return 1;

    *a = 60.0f;
    *b = 60.0f;

    // background abstract picture
    int pic = Picture(10, 10);
    int col = RGB(220, 220, 240);
    Rect(30, 30, 250, 250, 0, col, pic);
    Ellipse(55, 55, 200, 200, col, pic);

    Show(pic);

    pid_t pid = fork();
    if (pid < 0)
    {
        perror("fork");
        CloseGraph();
        return 1;
    }

    if (pid == 0)
    {
        // child reads keys and updates parameters
        int ch = 0;
        while (ch != 13)
        {
            ch = InputChar();
            if (ch == 'w')
                *a += 10;
            if (ch == 'a')
                *b += 10;
            if (ch == 's')
                *a -= 10;
            if (ch == 'd')
                *b -= 10;
        }
        CloseGraph();
    }
    else
    {
        // parent draws curve using polar formula
        float phi = 0.0f;
        while (1)
        {
            float rho = (*a) * cosf(phi) + (*b);
            int x = (int)(rho * cosf(phi)) + 120;
            int y = (int)(rho * sinf(phi)) + 120;
            phi += 0.02f;
            MoveTo(x, y, pic);
            delay(15);
        }
    }

    return 0;
}
