// 3.cpp
#include <pthread.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <unistd.h>
#include <vingraph.h>

#include <cmath>
#include <vector>
#include <queue>
#include <algorithm>

class Boiler;

struct BurnData {
  Boiler* boiler;
  std::vector<int> fuelBlocks;
  BurnData(Boiler* b, const std::vector<int>& fb) : boiler(b), fuelBlocks(fb) {}
};

// =================================================================================
// Общая очередь запросов на дозаправку
static std::queue<int> serviceQueue;
static pthread_mutex_t serviceQueueMtx = PTHREAD_MUTEX_INITIALIZER;
static pthread_cond_t serviceQueueCond = PTHREAD_COND_INITIALIZER;

// Поместить id котла в очередь (без дубликатов — флаг queued в Boiler)
static void enqueueService(int id) {
  pthread_mutex_lock(&serviceQueueMtx);
  serviceQueue.push(id);
  pthread_cond_signal(&serviceQueueCond);
  pthread_mutex_unlock(&serviceQueueMtx);
}

// Попытка извлечь id из очереди
static bool dequeueWithTimeout(int &outId, int timeoutMs) {
  struct timespec ts;
  clock_gettime(CLOCK_REALTIME, &ts);
  long nsec = ts.tv_nsec + (timeoutMs % 1000) * 1000000L;
  ts.tv_sec += timeoutMs / 1000 + nsec / 1000000000L;
  ts.tv_nsec = nsec % 1000000000L;

  pthread_mutex_lock(&serviceQueueMtx);
  int rc = 0;
  while (serviceQueue.empty() && rc == 0) {
    rc = pthread_cond_timedwait(&serviceQueueCond, &serviceQueueMtx, &ts);
  }
  if (!serviceQueue.empty()) {
    outId = serviceQueue.front();
    serviceQueue.pop();
    pthread_mutex_unlock(&serviceQueueMtx);
    return true;
  }
  pthread_mutex_unlock(&serviceQueueMtx);
  return false;
}
// =================================================================================

class Storage {
 public:
  Storage(int x, int y) : x(x), y(y) {
    pthread_mutex_init(&mtx, NULL);
    rect = Rect(x, y, 120, 60, 0, RGB(255, 255, 255));
    text = Text(x + 10, y + 20, "FUEL STORAGE", RGB(255, 255, 255));
    Show(rect);
    Show(text);
  }
  int getFuelType() {
    pthread_mutex_lock(&mtx);
    int fuelType = rand() % 10 + 1;
    printf("[Storage] issued fuel type %d\n", fuelType);
    pthread_mutex_unlock(&mtx);
    return fuelType;
  }
  int getX() const { return x; }
  int getY() const { return y; }

 private:
  int x, y;
  int rect;
  int text;
  pthread_mutex_t mtx;
};

class Boiler {
 public:
  Boiler(int id, int x, int y, int capacity)
      : id(id), x(x), y(y), capacity(capacity), currentFuel(0), burnThread(0), lowFuel(false), queued(false), stopBurn(false) { // <===
    pthread_mutex_init(&burnMtx, NULL);
    rect = Rect(x, y, 80, 60, 0, RGB(255, 255, 255));
    char title[20];
    sprintf(title, "BOILER %d", id);
    text1 = Text(x + 10, y + 10, title, RGB(255, 255, 255));
    text2 = Text(x + 10, y + 40, "WAITING", RGB(255, 255, 255));
    Show(rect);
    Show(text1);
    Show(text2);
  }

  ~Boiler() {
    if (burnThread) {
      pthread_join(burnThread, NULL);
    }
    pthread_mutex_destroy(&burnMtx);
  }

  void fillAndBurn(int fuelType) {
    pthread_mutex_lock(&burnMtx);
    // ===========================================================
    // Приедет машина — прерываем текущее горение и начинаем новое
    if (burnThread) {
      // Остановить burnThread
      stopBurn = true;
      pthread_mutex_unlock(&burnMtx);
      pthread_join(burnThread, NULL);
      pthread_mutex_lock(&burnMtx);
      burnThread = 0;
      stopBurn = false;
    }

    if (true) {
    // ===========================================================
      currentFuel = capacity;
      currentFuelType = fuelType;

      // Сброс признака "в очереди" — котел сейчас обслуживается
      queued = false; // <===

      Delete(text2);
      text2 = Text(x + 10, y + 40, "BURNING", RGB(255, 255, 255));
      Show(text2);

    std::vector<int> fuelBlocks;
    for (int i = 0; i < capacity; i++) {
      int block = Rect(x, y + 70 + (i * 30), 80, 30, 0, RGB(255, 255, 255));
      Show(block);
      fuelBlocks.push_back(block);
      usleep(200000);
    }

    usleep(500000);

    BurnData* data = new BurnData(this, fuelBlocks);
    pthread_create(&burnThread, NULL, burnHelper, data);
    Delete(text2);
    text2 = Text(x + 10, y + 40, "WORKING", RGB(255, 255, 255));
    Show(text2);
    // Удалил условия прерывания <===
    }
    pthread_mutex_unlock(&burnMtx);
  }

  static void* burnHelper(void* arg) {
    BurnData* data = static_cast<BurnData*>(arg);
    data->boiler->burnInternally(data->fuelBlocks);
    delete data;
    return NULL;
  }

  void burnInternally(const std::vector<int>& fuelBlocks) {
    pthread_mutex_lock(&burnMtx);
    for (int i = fuelBlocks.size() - 1; i >= 0; i--) {
      // ====================================================================
      if (i == 4) {
        lowFuel = true;
        printf("[Boiler %d] Low fuel signal set (remaining %d blocks)\n", id,
               i + 1);
        if (!queued) {
          queued = true;
          enqueueService(id - 1);
          printf("[Boiler %d] enqueued for refuel\n", id);
        }
      }
      // Если поступил запрос заправку — прерываем текущий цикл
      if (stopBurn) {
        // Удалить оставшиеся блоки визуально
        for (int j = i; j >= 0; j--) {
          Delete(fuelBlocks[j]);
        }
        pthread_mutex_unlock(&burnMtx);
        return;
      }
      // ====================================================================
      Delete(fuelBlocks[i]);
      usleep(currentFuelType * 100000);
    }
    Delete(text2);
    text2 = Text(x + 10, y + 40, "WAITING", RGB(255, 255, 255));
    Show(text2);
    currentFuel = 0;
    burnThread = 0;
    lowFuel = false; // <===
    queued = false; // <===
    pthread_mutex_unlock(&burnMtx);
  }

  bool isEmpty() const { return currentFuel == 0; }

  // ============================================================
  bool isLowFuel() const {
    pthread_mutex_lock(const_cast<pthread_mutex_t*>(&burnMtx));
    bool result = lowFuel;
    pthread_mutex_unlock(const_cast<pthread_mutex_t*>(&burnMtx));
    return result;
  }
  // ============================================================

  int getX() const { return x; }
  int getY() const { return y; }

 private:
  int id;
  int x, y;
  int rect;
  int text1;
  int text2;
  int capacity;
  int currentFuel;
  int currentFuelType;
  pthread_t burnThread;
  pthread_mutex_t burnMtx;
  volatile bool lowFuel; // <===
  volatile bool queued; // <===
  volatile bool stopBurn; // <===
};

class Vehicle {
 public:
  Vehicle(Storage* storage, std::vector<Boiler*>& boilers, int x, int y,
          int plantRect, int vehicleId)
      : storage(storage),
        boilers(boilers),
        x(x),
        y(y),
        plantRect(plantRect),
        vehicleId(vehicleId) {
    pthread_mutex_init(&moveMtx, NULL);
  }
  ~Vehicle() { pthread_mutex_destroy(&moveMtx); }

  static void* runHelper(void* arg) { return ((Vehicle*)arg)->runThread(); }

  void* runThread() {
    int i = vehicleId;
    while (1) {
      // =======================================================================
      int targetId = -1;
      // Машина берет задание из общей очереди
      int gotId;
      if (dequeueWithTimeout(gotId, 200)) {
        targetId = gotId;
      } else {
        // Если очереди нет — базовый опрос по кругу
        for (int k = 0; k < (int)boilers.size(); k++) {
          int idx = (i + k) % boilers.size();
          if (boilers[idx]->isEmpty() || boilers[idx]->isLowFuel()) {
            targetId = idx;
            break;
          }
        }
      }

      if (targetId >= 0) {
        int fuelType = storage->getFuelType();
        printf("[Vehicle %d] carrying fuel type %d to the boiler %d\n",
               vehicleId + 1, fuelType, targetId + 1);
        moveToBoiler(storage->getX(), storage->getY() - 50,
                     boilers[targetId]->getX() + 20,
                     boilers[targetId]->getY() - 50);
        boilers[targetId]->fillAndBurn(fuelType);
        moveToStorage(boilers[targetId]->getX(), boilers[targetId]->getY() - 50,
                      storage->getX() + 20, storage->getY() - 50);
        usleep(10000);
        // Следующим начать опрос с позиции после обслуженного котла
        i = (targetId + 1) % boilers.size();
      } else {
        usleep(10000);
      }
      // =======================================================================
    }
    return NULL;
  }

 private:
  void moveToBoiler(int startX, int startY, int endX, int endY) {
    pthread_mutex_lock(&moveMtx);
    int steps = 20;
    int dx = (endX - startX) / steps;
    int dy = (endY - startY) / steps;
    MoveTo(startX, startY, plantRect);
    for (int step = 1; step <= steps; step++) {
      int newX = startX + dx * step;
      int newY = startY + dy * step;
      Move(plantRect, dx, dy);
      Fill(plantRect, RGB(255, 255, 255));
      usleep(20000);
    }
    pthread_mutex_unlock(&moveMtx);
  }

  void moveToStorage(int startX, int startY, int endX, int endY) {
    pthread_mutex_lock(&moveMtx);
    int steps = 20;
    int dx = (endX - startX) / steps;
    int dy = (endY - startY) / steps;
    MoveTo(startX, startY, plantRect);
    for (int step = 1; step <= steps; step++) {
      int newX = startX + dx * step;
      int newY = startY + dy * step;
      Move(plantRect, dx, dy);
      Fill(plantRect, RGB(255, 255, 255));
      usleep(20000);
    }
    pthread_mutex_unlock(&moveMtx);
  }

  Storage* storage;
  std::vector<Boiler*>& boilers;
  int x, y;
  int plantRect;
  int vehicleId;
  pthread_mutex_t moveMtx;
};

int main() {
  ConnectGraph();
  srand(time(0));

  int plantX1 = 100, plantY1 = 100;
  int electricPlantRect1 = Rect(plantX1, plantY1, 30, 30, 0, RGB(255, 255, 255));
  int plantX2 = 150, plantY2 = 100;
  int electricPlantRect2 = Rect(plantX2, plantY2, 30, 30, 0, RGB(255, 255, 255));

  int electricPlantText = Text(280, 40, "Electric Plant", RGB(255, 255, 255));
  Show(electricPlantRect1);
  Show(electricPlantRect2);
  Show(electricPlantText);

  Storage storage(50, 150);
  Boiler b1(1, 200, 150, 8);
  Boiler b2(2, 300, 150, 8);
  Boiler b3(3, 400, 150, 8);
  Boiler b4(4, 500, 150, 8);

  std::vector<Boiler*> boilers;
  boilers.push_back(&b1);
  boilers.push_back(&b2);
  boilers.push_back(&b3);
  boilers.push_back(&b4);

  Vehicle vehicle1(&storage, boilers, 20, 20, electricPlantRect1, 0);
  Vehicle vehicle2(&storage, boilers, 20, 20, electricPlantRect2, 1);
  pthread_t vehicleThread1, vehicleThread2;
  pthread_create(&vehicleThread1, NULL, Vehicle::runHelper, &vehicle1);
  pthread_create(&vehicleThread2, NULL, Vehicle::runHelper, &vehicle2);

  int key = 0;
  bool running = true;
  while (running) {
    key = InputChar();
    if (key == 27) {
      CloseGraph();
      return 0;
    }
  }

  pthread_join(vehicleThread1, NULL);
  pthread_join(vehicleThread2, NULL);

  CloseGraph();
  return 0;
}