// 1.cpp
#include <pthread.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <unistd.h>
#include <vingraph.h>

#include <cmath>
#include <vector>

class Boiler;

struct BurnData {
  Boiler* boiler;
  std::vector<int> fuelBlocks;
  BurnData(Boiler* b, const std::vector<int>& fb) : boiler(b), fuelBlocks(fb) {}
};

static volatile sig_atomic_t g_running = 1;

class Storage {
 public:
  Storage(int x, int y) : x(x), y(y) {
    pthread_mutex_init(&mtx, NULL);
    rect = Rect(x, y, 120, 60, 0, RGB(255, 255, 255));
    text = Text(x + 10, y + 20, "FUEL STORAGE", RGB(255, 255, 255));
    Show(rect);
    Show(text);
  }

  // Генерация случайного типа топлива (1..10)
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
      : id(id),
        x(x),
        y(y),
        capacity(capacity),
        currentFuel(0),
        burnThread(0),
        isBurning(0) {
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
    if (isBurning) {
      pthread_join(burnThread, NULL);
    }
    pthread_mutex_destroy(&burnMtx);
  }

  // Заполнение котла топливом и запуск фонового потока сжигания
  void fillAndBurn(int fuelType) {
    pthread_mutex_lock(&burnMtx);
    if (currentFuel == 0) {
      currentFuel = capacity;
      currentFuelType = fuelType;

      // Обновление статуса на "BURNING"
      Delete(text2);
      text2 = Text(x + 10, y + 40, "BURNING", RGB(255, 255, 255));
      Show(text2);

      // Визуализация блоков топлива под котлом
      std::vector<int> fuelBlocks;
      for (int i = 0; i < capacity; i++) {
        int block = Rect(x, y + 70 + (i * 30), 80, 30, 0, RGB(255, 255, 255));
        Show(block);
        fuelBlocks.push_back(block);
        usleep(200000);
      }

      usleep(500000);

      // Отдельный поток, который поочерёдно сжигает топливо
      BurnData* data = new BurnData(this, fuelBlocks);
      int rc = pthread_create(&burnThread, NULL, burnHelper, data);
      if (rc == 0) {
        isBurning = 1;
      } else {
        delete data;
        currentFuel = 0; // откат при ошибке создания потока
      }

      Delete(text2);
      text2 = Text(x + 10, y + 40, "WORKING", RGB(255, 255, 255));
      Show(text2);
    } else {
      Delete(text2);
      text2 = Text(x + 10, y + 40, "WORKING", RGB(255, 255, 255));
      Show(text2);
    }
    pthread_mutex_unlock(&burnMtx);
  }

  static void* burnHelper(void* arg) {
    BurnData* data = static_cast<BurnData*>(arg);
    data->boiler->burnInternally(data->fuelBlocks);
    delete data;
    return NULL;
  }

  // Внутренний метод сжигания топлива
  void burnInternally(const std::vector<int>& fuelBlocks) {
    int localFuelType;

    pthread_mutex_lock(&burnMtx);
    localFuelType = currentFuelType;
    pthread_mutex_unlock(&burnMtx);

    for (int i = (int)fuelBlocks.size() - 1; i >= 0; i--) {
      Delete(fuelBlocks[i]);
      // Задержка пропорционально типу топлива
      usleep(localFuelType * 100000);
    }

    // После сгорания сброс состояния и обновление подписи
    pthread_mutex_lock(&burnMtx);
    Delete(text2);
    text2 = Text(x + 10, y + 40, "WAITING", RGB(255, 255, 255));
    Show(text2);
    currentFuel = 0;
    isBurning = 0;
    pthread_mutex_unlock(&burnMtx);
  }

  // Проверка на пустоту котла
  bool isEmpty() const {
    pthread_mutex_lock(const_cast<pthread_mutex_t*>(&burnMtx));
    bool res = (currentFuel == 0);
    pthread_mutex_unlock(const_cast<pthread_mutex_t*>(&burnMtx));

    return res;
  }

  int getX() const { return x; }
  int getY() const { return y; }

 private:
  int id;
  int x, y;
  int rect;
  int text1;
  int text2;
  int capacity;
  int isBurning;
  int currentFuel;
  int currentFuelType;
  pthread_t burnThread;
  pthread_mutex_t burnMtx;
};

class Vehicle {
 public:
  Vehicle(Storage* storage, std::vector<Boiler*>& boilers, int x, int y,
          int plantRect)
      : storage(storage), boilers(boilers), x(x), y(y), plantRect(plantRect) {
    pthread_mutex_init(&moveMtx, NULL);
  }

  ~Vehicle() { pthread_mutex_destroy(&moveMtx); }

  static void* runHelper(void* arg) { return ((Vehicle*)arg)->runThread(); }

  void* runThread() {
    int i = 0;
    while (1) {
      int fuelType = storage->getFuelType();

      // Если котёл пуст — машина -> хранилище -> берёт топливо -> заполняет котёл -> возвращается
      if (boilers[i]->isEmpty()) {
        moveToBoiler(storage->getX(), storage->getY() - 50,
                     boilers[i]->getX() + 20, boilers[i]->getY() - 50);
        boilers[i]->fillAndBurn(fuelType);
        moveToStorage(boilers[i]->getX(), boilers[i]->getY() - 50,
                      storage->getX() + 20, storage->getY() - 50);

        // Пауза после доставки топлива
        usleep(1000000);
      }

      i = (i + 1) % boilers.size();
      usleep(10000);
    }

    return NULL;
  }

 private:
  Storage* storage;
  std::vector<Boiler*>& boilers;
  int x, y;
  int plantRect;
  pthread_mutex_t moveMtx;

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
};

int main() {
  ConnectGraph();
  srand(time(0));

  int plantX = 100, plantY = 100;
  int electricPlantRect = Rect(plantX, plantY, 30, 30, 0, RGB(255, 255, 255));
  int electricPlantText = Text(280, 40, "Electric Plant", RGB(255, 255, 255));
  Show(electricPlantRect);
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

  Vehicle vehicle(&storage, boilers, 20, 20, electricPlantRect);
  pthread_t vehicleThread;
  pthread_create(&vehicleThread, NULL, Vehicle::runHelper, &vehicle);

  int key = 0;
  bool running = true;
  while (running) {
    key = InputChar();
    if (key == 27) {
      CloseGraph();
      return 0;
    }
  }

  pthread_join(vehicleThread, NULL);

  CloseGraph();
  return 0;
}