/*
 * РГЗ - Задание 1: Измерение времени контекстного переключения между процессами
 *
 * Измерение:
 * 1. Создать два процесса (родитель и ребенок на одном ядре)
 * 2. Создать два пайпа для двунаправленного обмена данными
 * 3. Процессы поочерёдно пишут/читают через пайп, вызывая контекстное
 * переключение
 * 4. Подсчет времени с помощью ClockCycles() до и после переключения
 */

#include <errno.h>
#include <inttypes.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/neutrino.h>
#include <sys/syspage.h>
#include <sys/wait.h>
#include <unistd.h>

#define NUM_ITERATIONS 1000000
#define SYNC_BYTE 'x' /* Байт синхронизации между процессами */

int main(void) {
  int pipe_parent_to_child[2]; /* Канал от родителя к ребенку */
  int pipe_child_to_parent[2]; /* Канал от ребенка к родителю */
  char buf;
  int i;

  /* Частота процессора для перевода циклов в микросекунды */
  uint64_t cycles_per_sec = SYSPAGE_ENTRY(qtime)->cycles_per_sec;

  printf(
      "=== Measuring process context switch time ===\n");
  printf("CPU cycles per second: %llu\n", (unsigned long long)cycles_per_sec);
  printf("Number of iterations: %d\n\n", NUM_ITERATIONS);

  /* Создать каналы */
  if (pipe(pipe_parent_to_child) == -1) {
    perror("pipe (parent_to_child)");
    return EXIT_FAILURE;
  }
  if (pipe(pipe_child_to_parent) == -1) {
    perror("pipe (child_to_parent)");
    return EXIT_FAILURE;
  }

  /* Форкнуть */
  pid_t pid = fork();
  if (pid == -1) {
    perror("fork");
    return EXIT_FAILURE;
  }
  if (pid == 0) {
    /* ===== Дочерний процесс ===== */
    close(pipe_parent_to_child[1]); /* Закрыть запись в parent_to_child */
    close(pipe_child_to_parent[0]); /* Закрыть чтение из child_to_parent */

    /* Прогрев кеша (синхронизация с родителем) */
    for (i = 0; i < 100; i++) {
      read(pipe_parent_to_child[0], &buf, 1);
      write(pipe_child_to_parent[1], &buf, 1);
    }

    for (i = 0; i < NUM_ITERATIONS; i++) {
      /* Ожидание сигнала от родителя */
      if (read(pipe_parent_to_child[0], &buf, 1) != 1) {
        /* Проверка на ошибку и EOF */
        if (errno)
          perror("child read");
        else
          fprintf(stderr, "child: unexpected EOF while reading at iteration %d\n", i+1);
        _exit(EXIT_FAILURE);
      }

      /* Отправка сигнала обратно родителю */
      if (write(pipe_child_to_parent[1], &buf, 1) != 1) {
        if (errno)
          perror("child write");
        else
          fprintf(stderr, "child: short write at iteration %d\n", i+1);
        _exit(EXIT_FAILURE);
      }
    }

    close(pipe_parent_to_child[0]);
    close(pipe_child_to_parent[1]);
    _exit(EXIT_SUCCESS);
  }

  uint64_t total_cycles = 0;
  /* ===== Родительский процесс ===== */
  close(pipe_parent_to_child[0]); /* Закрыть чтение из parent_to_child */
  close(pipe_child_to_parent[1]); /* Закрыть запись в child_to_parent */

  buf = SYNC_BYTE;

  /* Прогрев кеша */
  for (i = 0; i < 100; i++) {
    write(pipe_parent_to_child[1], &buf, 1);
    read(pipe_child_to_parent[0], &buf, 1);
  }

  /* Основные измерения */
  for (i = 0; i < NUM_ITERATIONS; i++) {
    uint64_t start = ClockCycles();

    /* Отправить сигнал дочернему процессу */
    if (write(pipe_parent_to_child[1], &buf, 1) != 1) {
      if (errno)
        perror("parent write");
      else
        fprintf(stderr, "parent: short write at iteration %d\n", i+1);
      return EXIT_FAILURE;
    }

    /* Ожидание ответа от дочернего процесса */
    if (read(pipe_child_to_parent[0], &buf, 1) != 1) {
      if (errno)
        perror("parent read");
      else
        fprintf(stderr, "parent: unexpected EOF while reading at iteration %d\n", i+1);
      return EXIT_FAILURE;
    }

    uint64_t end = ClockCycles();

    /* В каждый цикл входит 2 контекстных переключения:
     * 1. родитель -> ребенок (после write)
     * 2. ребенок -> Родитель (после read)
     */
    total_cycles += (end - start);
  }

  close(pipe_parent_to_child[1]);
  close(pipe_child_to_parent[0]);
  wait(NULL);

  /* Подсчет результатов */
  /* Всего было NUM_ITERATIONS * 2 переключения контекста */
  uint64_t total_switches = NUM_ITERATIONS * 2;
  uint64_t avg_cycles = total_cycles / total_switches;
  double avg_time_us = ((double)total_cycles / (double)total_switches) * 1000000.0 / (double)cycles_per_sec;
  double total_time_us = ((double)total_cycles) * 1000000.0 / (double)cycles_per_sec;

  printf("=== Results ===\n");
  printf("Context switches: %llu\n", (unsigned long long)total_switches);
  printf("Total time for switches: %.2f us\n", total_time_us);
  printf("Average switch time: %llu cycles\n",
         (unsigned long long)avg_cycles);
  printf("Average switch time: %.3f us (%.3f ns)\n", avg_time_us,
         avg_time_us * 1000.0);

  return EXIT_SUCCESS;
}
