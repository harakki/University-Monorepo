// 4-storage.cpp
#include <arpa/inet.h>
#include <netinet/in.h>
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/socket.h>
#include <time.h>
#include <unistd.h>
#include <vingraph.h>
#include <string>

#include <cstring>
#include <vector>

class BoilerRemote {
 public:
  BoilerRemote(int id, const char* host, int port)
      : id(id), host(host), port(port) {}

  // Запрос статуса у сервера: создание сокета, отправка "STATUS <id>" и возврат строки ответа
  std::string getStatus() {
    int sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock < 0) return "ERROR";

    sockaddr_in addr;
    addr.sin_family = AF_INET;
    addr.sin_port = htons(port);
    inet_pton(AF_INET, host, &addr.sin_addr);

    if (connect(sock, (sockaddr*)&addr, sizeof(addr)) < 0) {
      close(sock);
      return "ERROR";
    }

    char buf[1024];
    sprintf(buf, "STATUS %d", id);
    send(sock, buf, std::strlen(buf), 0);

    int len = recv(sock, buf, 1024, 0);
    buf[len] = '\0';
    close(sock);

    return std::string(buf);
  }

  // Отправка команды REFUEL к серверу: "REFUEL <id> <fuelType>".
  void refuel(int fuelType) {
    int sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock < 0) return;

    sockaddr_in addr;
    addr.sin_family = AF_INET;
    addr.sin_port = htons(port);
    inet_pton(AF_INET, host, &addr.sin_addr);

    if (connect(sock, (sockaddr*)&addr, sizeof(addr)) < 0) {
      close(sock);
      return;
    }

    char buf[1024];
    sprintf(buf, "REFUEL %d %d", id, fuelType);
    send(sock, buf, std::strlen(buf), 0);
    close(sock);
  }

  // Проверки состояния по строковому ответу сервера
  bool isLowFuelOrEmpty() {
    std::string status = getStatus();
    return (status.compare("LOW") == 0) || (status.compare("EMPTY") == 0);
  }

  bool isEmpty() { return getStatus().compare("EMPTY") == 0; }

  int getX() const { return 200 + id * 100; }
  int getY() const { return 150; }

 private:
  int id;
  const char* host;
  int port;
};

// Локальное хранилище топлива
class Storage {
 public:
  Storage(int x, int y) : x(x), y(y) {
    pthread_mutex_init(&mtx, NULL);
    rect = Rect(x, y, 120, 60, 0, RGB(255, 255, 255));
    text = Text(x + 10, y + 20, "FUEL STORAGE", RGB(255, 255, 255));
    Show(rect);
    Show(text);
  }

  // Выдача случайного типа топлива (1..10)
  int getFuelType() {
    pthread_mutex_lock(&mtx);
    int f = rand() % 10 + 1;
    printf("[Storage] issued fuel type %d\n", f);
    pthread_mutex_unlock(&mtx);
    return f;
  }

  // Обновить отображение хранилища
  void refreshDisplay() {
    pthread_mutex_lock(&mtx);
    Show(rect);
    Show(text);
    pthread_mutex_unlock(&mtx);
  }

  int getX() const { return x; }
  int getY() const { return y; }

 private:
  int x, y;
  int rect, text;
  pthread_mutex_t mtx;
};

class Vehicle {
 public:
  Vehicle(Storage* s, std::vector<BoilerRemote*>& bs, int startX, int startY,
          int id)
      : storage(s), boilers(bs), vehicleId(id) {
    pthread_mutex_init(&moveMtx, NULL);
    vehicleRect = Rect(startX, startY, 30, 30, 0, RGB(255, 255, 255));
    Show(vehicleRect);
  }
  ~Vehicle() { pthread_mutex_destroy(&moveMtx); }

  static void* runHelper(void* arg) { return ((Vehicle*)arg)->runThread(); }

  void* runThread() {
    int i = vehicleId;
    while (1) {
      int fuel = storage->getFuelType();
      printf("[Vehicle %d] carrying fuel %d to boiler %d\n", vehicleId + 1,
             fuel, i + 1);

      if (boilers[i]->isLowFuelOrEmpty()) {
        moveTo(storage->getX(), storage->getY() - 50, boilers[i]->getX(),
               boilers[i]->getY() - 50);
        // Не ждать опустошения — выполнять дозаправку сразу при приезде (top-up),
        // чтобы не простаивать и не спамить STATUS-запросами.
        boilers[i]->refuel(fuel);
        moveTo(boilers[i]->getX(), boilers[i]->getY() - 50, storage->getX(),
               storage->getY() - 50);
      }
      i = (i + 1) % boilers.size();
      usleep(2000000);
    }
  }

  void refreshDisplay() { Show(vehicleRect); }

 private:
  void moveTo(int sx, int sy, int ex, int ey) {
    pthread_mutex_lock(&moveMtx);
    int steps = 30;
    int dx = (ex - sx) / steps;
    int dy = (ey - sy) / steps;
    MoveTo(sx, sy, vehicleRect);
    for (int s = 0; s < steps; s++) {
      Move(vehicleRect, dx, dy);
      Fill(vehicleRect, RGB(255, 255, 255));
      usleep(40000);
    }
    pthread_mutex_unlock(&moveMtx);
  }

  Storage* storage;
  std::vector<BoilerRemote*>& boilers;
  int vehicleId;
  int vehicleRect;
  pthread_mutex_t moveMtx;
};

int main() {
  srand(time(0));
  ConnectGraph();

  Text(280, 40, "Electric Plant", RGB(255, 255, 255));

  Storage storage(50, 150);

  // IP-адрес сервера
  const char* SERVER_IP = "127.0.0.1";

  BoilerRemote br1(0, SERVER_IP, 8080);
  BoilerRemote br2(1, SERVER_IP, 8080);
  BoilerRemote br3(2, SERVER_IP, 8080);
  BoilerRemote br4(3, SERVER_IP, 8080);

  std::vector<BoilerRemote*> boilers;
  boilers.push_back(&br1);
  boilers.push_back(&br2);
  boilers.push_back(&br3);
  boilers.push_back(&br4);

  Vehicle v1(&storage, boilers, 100, 100, 0);
  Vehicle v2(&storage, boilers, 150, 100, 1);

  pthread_t t1, t2;
  pthread_create(&t1, NULL, Vehicle::runHelper, &v1);
  pthread_create(&t2, NULL, Vehicle::runHelper, &v2);

  int key;
  while (1) {
    key = InputChar();
    if (key == 27) break;
    storage.refreshDisplay();
    v1.refreshDisplay();
    v2.refreshDisplay();
    usleep(10000);
  }

  pthread_join(t1, NULL);
  pthread_join(t2, NULL);
  CloseGraph();
  return 0;
}
