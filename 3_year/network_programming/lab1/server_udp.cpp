/**
 * Протоколы TCP и UDP
 *
 * TCP (Transmission Control Protocol) - протокол с установлением
 * соединения трехсторонним рукопожатием (connection-oriented), который
 * обеспечивает надежную доставку данных (осуществляет контроль переданных
 * данных и, в случае повреждения, отправляет их повторно, при этом отправитель
 * может регулировать скорость передачи данных и определяет порядок получения
 * пакетов).
 *
 * UDP (User Datagram Protocol) - протокол без установления соединения
 * (connectionless), который обеспечивает быструю, но ненадежную передачу
 * данных (не производит проверки успешного получения получателем, как
 * следствие, уменьшая задержку).
 */

#include <arpa/inet.h>
#include <sys/socket.h>
#include <unistd.h>

#include <iostream>

using namespace std;

int main() {
  // Создание UDP сокета
  int serverSocket = socket(AF_INET /* IPv4 */, SOCK_DGRAM /* UDP */, 0);
  if (serverSocket < 0) {
    cerr << "Error: create socket" << endl;
    return 1;
  }

  // Настройка адреса сервера
  sockaddr_in serverAddr = {};

  serverAddr.sin_family = AF_INET;  // IPv4
  serverAddr.sin_addr.s_addr =
      htonl(INADDR_ANY);  // Сервер принимает запросы на всех интерфейсах
  serverAddr.sin_port = htons(0);  // ОС сама выберет свободный порт

  // Привязка сокета к адресу и порту
  if (bind(serverSocket, (sockaddr*)&serverAddr, sizeof(serverAddr)) < 0) {
    cerr << "Error: binding socket" << endl;
    close(serverSocket);
    return 1;
  }

  // Получение назначенного ОС порта
  socklen_t addrLen = sizeof(serverAddr);
  if (getsockname(serverSocket, (sockaddr*)&serverAddr, &addrLen) == -1) {
    cerr << "Error: getsockname" << endl;
    close(serverSocket);
    return 1;
  }
  cout << "Server started on port: "
       /* Преобразование порта из сетевого порядка в хостовый */
       << ntohs(serverAddr.sin_port) << endl;

  // Обработка запросов
  while (true) {
    char buffer[1024];
    sockaddr_in clientAddr = {};
    socklen_t clientLen = sizeof(clientAddr);

    // Получение данных и запись в буфер, сохранение информации о клиенте
    auto bytesReceived = recvfrom(serverSocket, buffer, sizeof(buffer), 0,
                                  (sockaddr*)&clientAddr, &clientLen);
    if (bytesReceived != sizeof(int)) {
      cerr << "Error: incorrect data size" << endl;
      continue;
    }

    // Преобразование со стороны сервера
    unsigned int number = ntohl(*(int*)buffer);
    unsigned int transformed = number * 2;

    // Вывод информации о клиенте
    char clientIP[INET_ADDRSTRLEN];
    inet_ntop(AF_INET, &clientAddr.sin_addr, clientIP, INET_ADDRSTRLEN);
    cout << "Got " << number << " from " << clientIP << ":"
         << ntohs(clientAddr.sin_port) << endl;

    // Отправка преобразованных данных обратно
    transformed = htonl(transformed);
    sendto(serverSocket, &transformed, sizeof(transformed), 0,
           (sockaddr*)&clientAddr, clientLen);
  }
  close(serverSocket);
  return 0;
}
