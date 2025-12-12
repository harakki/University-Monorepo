/*
 * РГЗ - Задание 2: Определение максимального количества нитей в одном процессе
 *
 * Методика:
 * 1. Создаём нити в цикле с помощью pthread_create()
 * 2. Каждая нить выполняет бесконечный цикл с pause() для экономии CPU
 * 3. Считаем количество успешно созданных нитей до появления ошибки
 * 4. Для точности используем разные размеры стека
 *
 * QNX 6.5
 */

#include <errno.h>
#include <pthread.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/neutrino.h>
#include <sys/resource.h>
#include <unistd.h>

static volatile int g_running = 1;
static pthread_mutex_t g_count_mutex = PTHREAD_MUTEX_INITIALIZER;
static unsigned long g_thread_count = 0;

/* Функция нити - просто ожидание сигнала завершения */
void *thread_func(void *arg) {
  (void)arg;

  pthread_mutex_lock(&g_count_mutex);
  g_thread_count++;
  pthread_mutex_unlock(&g_count_mutex);

  /* Ожидание завершения */
  while (g_running) {
    pause();
  }
  return NULL;
}

/* Обработчик сигнала для завершения */
void signal_handler(int sig) {
  (void)sig;
  g_running = 0;
}

/* Тест с определенным размером стека */
unsigned long test_max_threads(size_t stack_size) {
  pthread_t thread;
  pthread_attr_t attr;
  unsigned long count = 0;

  printf("\n--- Test with stack size: %zu bytes ---\n", stack_size);

  /* Инициализация атрибутов треда */
  if (pthread_attr_init(&attr) != 0) {
    perror("pthread_attr_init");
    return 0;
  }

  /* Установка размера стека */
  if (pthread_attr_setstacksize(&attr, stack_size) != 0) {
    perror("pthread_attr_setstacksize");
    pthread_attr_destroy(&attr);
    return 0;
  }

  /* Установка треда как отсоединенного */
  if (pthread_attr_setdetachstate(&attr, PTHREAD_CREATE_DETACHED) != 0) {
    perror("pthread_attr_setdetachstate");
    pthread_attr_destroy(&attr);
    return 0;
  }

  /* Создание тредов пока не будет ошибки */
  while (1) {
    int result = pthread_create(&thread, &attr, thread_func, NULL);
    if (result != 0) {
      printf("Failed to create thread %lu: %s (error %d)\n", count + 1,
             strerror(result), result);
      break;
    }
    count++;

    /* Вывод прогрессв каждые 1000 тредов */
    if (count % 1000 == 0) {
      printf("Threads created: %lu\n", count);
    }
  }
  pthread_attr_destroy(&attr);

  printf("Max threads for stack size %zu: %lu\n", stack_size, count);
  return count;
}

/* Получить информацию об ограничениях системы */
void print_system_limits(void) {
  struct rlimit rlim;
  long max_threads;

  printf("=== System limits ===\n");

  /* Попытка получить максимальное число нитей на процесс */
#ifdef _SC_THREAD_THREADS_MAX
  max_threads = sysconf(_SC_THREAD_THREADS_MAX);
  if (max_threads > 0) {
    printf("_SC_THREAD_THREADS_MAX: %ld\n", max_threads);
  } else {
    printf("_SC_THREAD_THREADS_MAX: -\n");
  }
#endif  // _SC_THREAD_THREADS_MAX

  /* Лимит виртуальной памяти */
  if (getrlimit(RLIMIT_AS, &rlim) == 0) {
    if (rlim.rlim_cur == RLIM_INFINITY) {
      printf("RLIMIT_AS (virtual memory): -\n");
    } else {
      printf("RLIMIT_AS (virtual memory): %llu bytes\n",
             (unsigned long long)rlim.rlim_cur);
    }
  }

  /* Лимит стека */
  if (getrlimit(RLIMIT_STACK, &rlim) == 0) {
    if (rlim.rlim_cur == RLIM_INFINITY) {
      printf("RLIMIT_STACK (stack size): -\n");
    } else {
      printf("RLIMIT_STACK (stack size): %llu bytes\n",
             (unsigned long long)rlim.rlim_cur);
    }
  }

  /* Лимит числа процессов */
  if (getrlimit(RLIMIT_NPROC, &rlim) == 0) {
    if (rlim.rlim_cur == RLIM_INFINITY) {
      printf("RLIMIT_NPROC (process limit): -\n");
    } else {
      printf("RLIMIT_NPROC (process limit): %llu\n",
             (unsigned long long)rlim.rlim_cur);
    }
  }

  printf("\n");
}

int main(int argc, char *argv[]) {
  size_t stack_size = PTHREAD_STACK_MIN;
  unsigned long max_count = 0;

  signal(SIGINT, signal_handler);
  signal(SIGTERM, signal_handler);

  printf("=== Determining the maximum number of threads in a process ===\n");
  printf("Minimum stack size (PTHREAD_STACK_MIN): %d bytes\n",
         PTHREAD_STACK_MIN);
  printf("PID: %d\n\n", getpid());

  /* Вывод системных ограничений */
  print_system_limits();

  /* Аргументы командной строки */
  if (argc > 1) {
    stack_size = (size_t)atol(argv[1]);
    if (stack_size < PTHREAD_STACK_MIN) {
      printf("Stack size is less than minimum (%d). Using minimum!\n",
          PTHREAD_STACK_MIN);
      stack_size = PTHREAD_STACK_MIN;
    }
    max_count = test_max_threads(stack_size);
  } else {
    /* Тест с разными размерами стека */
    printf("Testing with different stack sizes\n");

    /* Минимальный размер стека */
    max_count = test_max_threads(PTHREAD_STACK_MIN);
  }

  printf("\n=== Results ===\n");
  printf("Maximum number of threads: %lu\n", max_count);

  while (g_running) {
    unsigned long local_count;
    pthread_mutex_lock(&g_count_mutex);
    local_count = g_thread_count;
    pthread_mutex_unlock(&g_count_mutex);
    printf("Active threads: %lu\r", local_count);
    fflush(stdout);
    sleep(1);
  }
  return 0;
}
