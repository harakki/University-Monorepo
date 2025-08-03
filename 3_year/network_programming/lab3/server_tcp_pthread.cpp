#include <arpa/inet.h>
#include <netinet/in.h>
#include <pthread.h>
#include <sys/socket.h>
#include <sys/types.h>
#include <unistd.h>

#include <cstdio>
#include <cstdlib>
#include <iostream>

using namespace std;

// Мьютекс защиты доступа к общему файлу
pthread_mutex_t file_mutex = PTHREAD_MUTEX_INITIALIZER;

// Общий файл для записи данных
FILE *dataFile = nullptr;

struct ClientInfo {
  int socket{};
  sockaddr_in addr = {};
};

/* RUNS THREAD */
void *clientHandler(void *arg) {
  auto *client = static_cast<ClientInfo *>(arg);

  char clientIP[INET_ADDRSTRLEN];
  inet_ntop(AF_INET, &client->addr.sin_addr, clientIP, sizeof(clientIP));
  cout << "Connected with " << clientIP << ":" << ntohs(client->addr.sin_port)
       << endl;

  // Чтение данных до закрытия соединения
  while (true) {
    int number;
    ssize_t bytesRead = read(client->socket, &number, sizeof(number));
    // Соединение закрыто или произошла ошибка
    if (bytesRead <= 0) {
      break;
    }
    number = ntohl(number);
    cout << "Got " << number << " from " << clientIP << ":"
         << ntohs(client->addr.sin_port) << endl;

    // Запись в общий файл с защитой мьютексом
    pthread_mutex_lock(&file_mutex);
    fprintf(dataFile, "%s:%d: %d\n", clientIP, ntohs(client->addr.sin_port),
            number);
    fflush(dataFile);
    pthread_mutex_unlock(&file_mutex);
  }
  close(client->socket);
  delete client;
  pthread_exit(NULL);
}

int main() {
  // Открываем файл для записи полученных данных
  dataFile = fopen("server_tcp_pthread.log", "a" /* append */);
  if (!dataFile) {
    cerr << "Error: could not open data file" << endl;
    exit(1);
  }

  int serverSocket = socket(AF_INET /* IPv4 */, SOCK_STREAM /* TCP */, 0);
  if (serverSocket < 0) {
    cerr << "Error: cannot create socket" << endl;
    exit(1);
  }

  // Настройка адреса сервера
  sockaddr_in serverAddr = {};

  serverAddr.sin_family = AF_INET;  // IPv4
  serverAddr.sin_addr.s_addr =
      htonl(INADDR_ANY);  // Принятие запросов на всех интерфейсах
  serverAddr.sin_port = htons(0);  // ОС выберет свободный порт

  // Привязка сокета к адресу и порту
  if (bind(serverSocket, (sockaddr *)&serverAddr, sizeof(serverAddr)) < 0) {
    cerr << "Error: binding socket" << endl;
    close(serverSocket);
    exit(1);
  }

  // Получение назначенного ОС порта
  socklen_t addrLen = sizeof(serverAddr);
  if (getsockname(serverSocket, (sockaddr *)&serverAddr, &addrLen) == -1) {
    cerr << "Error: getsockname" << endl;
    close(serverSocket);
    exit(1);
  }
  cout << "Server started on port: "
       /* Преобразование порта из сетевого порядка в хостовый */
       << ntohs(serverAddr.sin_port) << endl;

  // Переход в режим прослушивания
  if (listen(serverSocket, 5) < 0) {
    cerr << "Error: listen" << endl;
    close(serverSocket);
    exit(1);
  }

  // Цикл приема новых подключений
  while (true) {
    sockaddr_in clientAddr = {};
    socklen_t clientLen = sizeof(clientAddr);
    int clientSocket =
        accept(serverSocket, (sockaddr *)&clientAddr, &clientLen);
    if (clientSocket < 0) {
      cerr << "Error: accept" << endl;
      continue;
    }
    // Сохранение информации о клиенте
    ClientInfo *client = new ClientInfo;
    client->socket = clientSocket;
    client->addr = clientAddr;

    // Новый поток для обработки клиента
    pthread_t tid;
    if (pthread_create(&tid, NULL, clientHandler, client) != 0) {
      cerr << "Error: pthread_create" << endl;
      close(clientSocket);
      delete client;
    }
    // Отсоединение потока, чтобы не нужно было его явно ждать (join)
    pthread_detach(tid);
  }
  fclose(dataFile);
  close(serverSocket);
  return 0;
}
