#include <stdlib.h>
#include <unistd.h>
#include <vingraph.h>

// static composition with abstract shapes
int main(void)
{
    ConnectGraph();
    Text(2, 2, "lab2 - 1");

    Pixel(250, 250);

    Rect(50, 50, 400, 400);

    Ellipse(50, 50, 400, 400);

    tPoint tri[] = {{450, 250}, {150, 423}, {150, 77}};
    Polygon(tri, 3);

    tPoint poly[] = {{150, 285}, {195, 350}, {270, 350}};
    Polyline(poly, 3);

    // pixel-gradient image
    int w = 100, h = 100;
    int *buf = (int *)malloc(w * h * sizeof(int));
    if (buf)
    {
        for (int i = 0; i < h; ++i)
            for (int j = 0; j < w; ++j)
                buf[i * w + j] = RGB(20 + i * 3, 10 + j * 3, 60);
        Image32(300, 300, w, h, buf);
        free(buf);
    }

    sleep(120);
    CloseGraph();
    return 0;
}
