CC=cc
CFLAGS=-g -O0 -Wall

all:
	mkdir -p bin
	$(CC) $(CFLAGS) 1.c -o bin/1
	$(CC) $(CFLAGS) 2.c -o bin/2

clean:
	rm -rf bin

run1:
	on -C 0 ./bin/1

run2:
	on -C 0 ./bin/2

.PHONY: all clean run1 run2
