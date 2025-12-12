#include <stdlib.h>
#include <unistd.h>
#include <vingraph.h>
#include <stdio.h>
#include <pthread.h>
#include <sys/mman.h>
#include <math.h>

// threaded: shared parameters and two threads (input + draw)
static float *g_a;
static float *g_b;
static int g_pic;

void *input_thread(void *arg)
{
    int ch = 0;
    while (ch != 13)
    {
        ch = InputChar();
        if (ch == 'w')
            *g_a += 5;
        if (ch == 's')
            *g_a -= 5;
        if (ch == 'a')
            *g_b += 5;
        if (ch == 'd')
            *g_b -= 5;
    }
    return NULL;
}

void *draw_thread(void *arg)
{
    float phi = 0.0f;
    while (1)
    {
        float rho = (*g_a) * cosf(phi) + (*g_b);
        int x = (int)(rho * cosf(phi)) + 120;
        int y = (int)(rho * sinf(phi)) + 120;
        phi += 0.02f;
        MoveTo(x, y, g_pic);
        delay(15);
    }
    return NULL;
}

int main(void)
{
    ConnectGraph();
    Text(2, 2, "lab2 - 4");

    g_a = (float *)mmap(NULL, sizeof(float), PROT_READ | PROT_WRITE, MAP_SHARED | MAP_ANON, -1, 0);
    g_b = (float *)mmap(NULL, sizeof(float), PROT_READ | PROT_WRITE, MAP_SHARED | MAP_ANON, -1, 0);
    if (g_a == MAP_FAILED || g_b == MAP_FAILED)
        return 1;

    *g_a = 60.0f;
    *g_b = 60.0f;

    g_pic = Picture(10, 10);
    int col = RGB(200, 210, 230);
    Rect(30, 30, 250, 250, 0, col, g_pic);
    Ellipse(55, 55, 200, 200, col, g_pic);
    Show(g_pic);

    pthread_t t_in;
    pthread_t t_draw;
    pthread_create(&t_in, NULL, input_thread, NULL);
    pthread_create(&t_draw, NULL, draw_thread, NULL);

    pthread_join(t_in, NULL);
    pthread_cancel(t_draw);

    CloseGraph();
    return 0;
}
