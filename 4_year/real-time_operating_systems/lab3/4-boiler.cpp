// 4-boiler.cpp
#include <arpa/inet.h>
#include <netinet/in.h>
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/socket.h>
#include <unistd.h>
#include <vingraph.h>

#include <cstring>
#include <string>
#include <vector>

class BoilerLocal {
 public:
  BoilerLocal(int id) : id(id), fuel(100) {
    pthread_mutex_init(&mtx, NULL);
    rect = Rect(200 + id * 100, 150, 60, 60, 0, RGB(255, 255, 255));
    text = Text(200 + id * 100, 220, "Boiler", RGB(255, 255, 255));
    char buf[32];
    sprintf(buf, "Fuel: %d", fuel);
    fuelText = Text(200 + id * 100, 240, buf, RGB(255, 255, 255));
    Show(rect);
    Show(text);
    Show(fuelText);
  }

  // Возврат текстового статуса: EMPTY, LOW, OK.
  std::string getStatus() {
    pthread_mutex_lock(&mtx);
    std::string status;
    if (fuel == 0)
      status = "EMPTY";
    else if (fuel < 30)
      status = "LOW";
    else
      status = "OK";
    pthread_mutex_unlock(&mtx);
    return status;
  }

  // Потребление 1 единицы топлива
  void consume() {
    pthread_mutex_lock(&mtx);
    if (fuel > 0) fuel--;
    // Обновление отображения уровня топлива
    char buf[32];
    sprintf(buf, "Fuel: %d", fuel);
    Delete(fuelText);
    fuelText = Text(200 + id * 100, 240, buf, RGB(255, 255, 255));
    Show(fuelText);
    // Меняем цвет рамки для наглядности
    if (fuel == 0) Fill(rect, RGB(128, 0, 0));
    else if (fuel < 30) Fill(rect, RGB(255, 128, 0));
    else Fill(rect, RGB(255, 0, 0));
    pthread_mutex_unlock(&mtx);
  }

  // Пополнение топлива
  void refuel(int fuelType) {
    pthread_mutex_lock(&mtx);
    fuel = 100;
    printf("[Boiler %d] Refueled with type %d\n", id + 1, fuelType);
    // Обновление отображения
    char buf[32];
    sprintf(buf, "Fuel: %d", fuel);
    Delete(fuelText);
    fuelText = Text(200 + id * 100, 240, buf, RGB(255, 255, 255));
    Show(fuelText);
    Fill(rect, RGB(255, 255, 255));
    pthread_mutex_unlock(&mtx);
  }

  int getFuel() const { return fuel; }
  int getId() const { return id; }

  int getX() const { return 200 + id * 100; }
  int getY() const { return 150; }

 private:
  int id;
  int fuel;
  int rect;
  int text;
  int fuelText;
  pthread_mutex_t mtx;
};

void* serverThread(void* arg) {
  std::vector<BoilerLocal*>* boilers =
      static_cast<std::vector<BoilerLocal*>*>(arg);

  int serverSock = socket(AF_INET, SOCK_STREAM, 0);
  if (serverSock < 0) {
    perror("socket");
    return NULL;
  }

  sockaddr_in addr;
  addr.sin_family = AF_INET;
  addr.sin_port = htons(8080);
  addr.sin_addr.s_addr = INADDR_ANY;

  if (bind(serverSock, (sockaddr*)&addr, sizeof(addr)) < 0) {
    perror("bind");
    close(serverSock);
    return NULL;
  }

  listen(serverSock, 5);

  // Обработка входящих соединений последовательно: команды STATUS и REFUEL.
  while (1) {
    int clientSock = accept(serverSock, NULL, NULL);
    if (clientSock < 0) continue;

    char buf[1024];
    int len = recv(clientSock, buf, sizeof(buf) - 1, 0);
    if (len > 0) {
      buf[len] = '\0';
      int id, fuelType;

      // Команда запроса статуса: "STATUS <id>" -> возврат строки статуса
      if (sscanf(buf, "STATUS %d", &id) == 1) {
        if (id >= 0 && id < (int)boilers->size()) {
          std::string status = (*boilers)[id]->getStatus();
          // Логируем запросы STATUS для диагностики клиентских опросов
          printf("[SERVER] STATUS request for %d -> %s\n", id, status.c_str());
          int sent = send(clientSock, status.c_str(), status.size(), 0);
          if (sent < 0) perror("send");
        }
      }
      // Команда дозаправки: "REFUEL <id> <fuelType>" -> вызывает refuel и отправляет OK
      else if (sscanf(buf, "REFUEL %d %d", &id, &fuelType) == 2) {
        if (id >= 0 && id < (int)boilers->size()) {
          printf("[SERVER] REFUEL request for %d with type %d\n", id, fuelType);
          (*boilers)[id]->refuel(fuelType);
          const char* ok = "OK";
          int sent = send(clientSock, ok, std::strlen(ok), 0);
          if (sent < 0) perror("send");
        }
      }
    }
    close(clientSock);
  }

  close(serverSock);
  return NULL;
}

void* consumeThread(void* arg) {
  std::vector<BoilerLocal*>* boilers =
      static_cast<std::vector<BoilerLocal*>*>(arg);

  while (1) {
    size_t i;
    for (i = 0; i < boilers->size(); ++i) {
      // Периодическое уменьшение топлива во всех котлах
      (*boilers)[i]->consume();
    }
    usleep(500000);
  }
  return NULL;
}

int main() {
  srand(time(0));
  ConnectGraph();

  BoilerLocal b1(0);
  BoilerLocal b2(1);
  BoilerLocal b3(2);
  BoilerLocal b4(3);

  std::vector<BoilerLocal*> boilers;
  boilers.push_back(&b1);
  boilers.push_back(&b2);
  boilers.push_back(&b3);
  boilers.push_back(&b4);

  pthread_t srvThread, consThread;
  pthread_create(&srvThread, NULL, serverThread, &boilers);
  pthread_create(&consThread, NULL, consumeThread, &boilers);

  int key = 0;
  while (1) {
    key = InputChar();
    if (key == 27) break;
    usleep(10000);
  }

  pthread_cancel(srvThread);
  pthread_cancel(consThread);

  pthread_join(srvThread, NULL);
  pthread_join(consThread, NULL);

  CloseGraph();
  return 0;
}
