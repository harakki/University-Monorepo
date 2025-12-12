#include <stdlib.h>
#include <unistd.h>
#include <vingraph.h>
#include <stdio.h>
#include <time.h>
#include <signal.h>
#include <sys/wait.h>

// parallel moving primitives w/ forks

// ID for access to created elements by animators
static int g_imgId = -1;
static int g_poly_tri = -1;
static int g_e = -1;
static int g_poly_line = -1;
static int g_pulse_pixel = -1;

// Spawn helper: fork and run function in child
static pid_t spawn_fork(void (*fn)(void))
{
    pid_t p = fork();
    if (p < 0)
    {
        perror("fork");
        return -1;
    }
    if (p == 0)
    {
        fn();
        _exit(0);
    }
    return p;
}

static void anim_image(void)
{
    srand((unsigned)time(NULL) ^ (unsigned)getpid());
    while (1)
    {
        if (g_imgId != -1)
            Move(g_imgId, (rand() % 10) - 2, (rand() % 10) - 2);
        delay(250);
    }
}

static void anim_triangle(void)
{
    int dir = 1;
    while (1)
    {
        Move(g_poly_tri, dir, 0);
        delay(150);
        dir = -dir;
    }
}

static void anim_ellipse_color(void)
{
    while (1)
    {
        int c = RGB(rand() % 255, rand() % 255, rand() % 255);
        SetColor(g_e, c);
        delay(400);
    }
}

static void anim_pulse_pixel(void)
{
    int count = 0;
    while (1)
    {
        if (g_pulse_pixel != -1)
            Move(g_pulse_pixel, (rand() % 3) - 1, (rand() % 3) - 1);
        delay(300);
        if (++count % 10 == 0)
            ;
    }
}

static void anim_wiggle_polyline(void)
{
    while (1)
    {
        Move(g_poly_line, (rand() % 3) - 1, (rand() % 3) - 1);
        delay(200);
    }
}

int main(void)
{
    ConnectGraph();
    Text(2, 2, "lab2 - 2");

    g_pulse_pixel = Pixel(250, 250);

    Rect(50, 50, 400, 400);

    g_e = Ellipse(50, 50, 400, 400);

    tPoint tri[] = {{450, 250}, {150, 423}, {150, 77}};
    g_poly_tri = Polygon(tri, 3);

    tPoint polyline[] = {{150, 285}, {195, 350}, {270, 350}};
    g_poly_line = Polyline(polyline, 3);

    int w = 100, h = 100;
    int *buf = (int *)malloc(w * h * sizeof(int));
    int imgId = -1;
    if (buf)
    {
        for (int i = 0; i < h; ++i)
            for (int j = 0; j < w; ++j)
                buf[i * w + j] = RGB(20 + i * 3, 10 + j * 3, 60);
        imgId = Image32(300, 300, w, h, buf);
        free(buf);
    }

    // spawn children for animating primitives
    pid_t children[6];
    int child_count = 0;

    srand((unsigned)time(NULL) ^ (unsigned)getpid());

    g_imgId = imgId;

    // spawn animator children
    pid_t p;
    p = spawn_fork(anim_image);
    if (p > 0)
        children[child_count++] = p;
    p = spawn_fork(anim_triangle);
    if (p > 0)
        children[child_count++] = p;
    p = spawn_fork(anim_ellipse_color);
    if (p > 0)
        children[child_count++] = p;
    p = spawn_fork(anim_pulse_pixel);
    if (p > 0)
        children[child_count++] = p;
    p = spawn_fork(anim_wiggle_polyline);
    if (p > 0)
        children[child_count++] = p;

    // PARENT
    Text(2, 18, "Press any key to exit and stop animations...");

    // block read of key (VinGraph)
    InputChar();

    // SIGTERM -> children
    for (int i = 0; i < child_count; ++i)
    {
        if (children[i] > 0)
            kill(children[i], SIGTERM);
    }

    // wait for children
    for (int i = 0; i < child_count; ++i)
    {
        if (children[i] > 0)
            waitpid(children[i], NULL, 0);
    }

    CloseGraph();
    return 0;
}
