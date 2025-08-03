
#include <arpa/inet.h>
#include <netinet/in.h>
#include <sys/socket.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

#include <csignal>
#include <cstdlib>
#include <iostream>

using namespace std;

// Обработчик SIGCHLD для завершения дочерних процессов (избежание зомби)
void sigchld_handler(int s) {
  // Перебираем все завершившиеся процессы
  while (waitpid(-1, nullptr, WNOHANG) > 0);
}

int main() {
  // Создание TCP сокета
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
  serverAddr.sin_port = htons(0);  // ОС сама выберет свободный порт

  // Привязка сокета к адресу и порту
  if (bind(serverSocket, (sockaddr*)&serverAddr, sizeof(serverAddr)) < 0) {
    cerr << "Error: binding socket" << endl;
    close(serverSocket);
    exit(1);
  }

  // Получение назначенного ОС порта
  socklen_t addrLen = sizeof(serverAddr);
  if (getsockname(serverSocket, (sockaddr*)&serverAddr, &addrLen) == -1) {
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

  // Обработчик SIGCHLD для завершения дочерних процессов
  struct sigaction sa = {};

  sa.sa_handler = sigchld_handler;
  sigemptyset(&sa.sa_mask);
  sa.sa_flags = SA_RESTART;
  if (sigaction(SIGCHLD, &sa, nullptr) == -1) {
    cerr << "Error: sigaction" << endl;
    close(serverSocket);
    exit(1);
  }

  // Обработка соединений
  while (true) {
    sockaddr_in clientAddr = {};
    socklen_t clientLen = sizeof(clientAddr);
    int clientSocket = accept(serverSocket, (sockaddr*)&clientAddr, &clientLen);
    if (clientSocket < 0) {
      cerr << "Error: accept" << endl;
      continue;
    }

    // При успешном соединении создать новый процесс для обработки
    int pid = fork();
    if (pid < 0) {
      cerr << "Error: fork" << endl;
      close(clientSocket);
      /* ДОЧЕРНИЙ ПРОЦЕСС */
    } else if (pid == 0) {
      close(serverSocket);  // Закрыть слушающий сокет

      char clientIP[INET_ADDRSTRLEN];
      inet_ntop(AF_INET, &clientAddr.sin_addr, clientIP, sizeof(clientIP));
      cout << "Connected with " << clientIP << ":" << ntohs(clientAddr.sin_port)
           << endl;

      // Чтение данных до закрытия соединения
      while (true) {
        unsigned int number;
        ssize_t bytesRead = read(clientSocket, &number, sizeof(number));
        // Соединение закрыто или произошла ошибка
        if (bytesRead <= 0) {
          break;
        }
        number = ntohl(number);
        cout << "Got " << number << " from " << clientIP << ":"
             << ntohs(clientAddr.sin_port) << endl;
      }

      close(clientSocket);
      cout << "Connection closed with " << clientIP << ":"
           << ntohs(clientAddr.sin_port) << endl;
      exit(0);
    } else {
      /* РОДИТЕЛЬСКИЙ ПРОЦЕСС */
      // Закрытие сокета клиента и продолжение прослушивания
      close(clientSocket);
    }
  }
  close(serverSocket);
  return 0;
}
