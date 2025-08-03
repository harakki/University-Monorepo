#include <arpa/inet.h>
#include <sys/socket.h>
#include <unistd.h>

#include <iostream>

using namespace std;

int main(int argc, char* argv[]) {
  if (argc != 3) {
    cerr << "Usage: " << argv[0] << " <server IP> <port>" << endl;
    return 1;
  }

  // Настройка адреса сервера и создание сокета
  const char* serverIP = argv[1];
  int serverPort = atoi(argv[2]);
  int clientSocket = socket(AF_INET /* IPv4 */, SOCK_DGRAM /* UDP */, 0);
  if (clientSocket < 0) {
    cerr << "Error: cannot create socket" << endl;
    return 1;
  }

  // Настройка адреса сервера
  sockaddr_in serverAddr = {};
  serverAddr.sin_family = AF_INET;  // IPv4
  serverAddr.sin_port = htons(serverPort);
  // Преобразование строкового IP в бинарный
  if (inet_pton(AF_INET, serverIP, &serverAddr.sin_addr) <= 0) {
    cerr << "Error: invalid address" << endl;
    close(clientSocket);
    return 1;
  }

  // Цикл отправки данных
  constexpr int numIterations = 5;
  for (int i = 1; i <= numIterations; ++i) {
    unsigned int number = htonl(i);  // Преобразование в сетевой порядок

    sendto(clientSocket, &number, sizeof(number), 0, (sockaddr*)&serverAddr,
           sizeof(serverAddr));

    // Получение ответа
    char buffer[1024];
    socklen_t serverLen = sizeof(serverAddr);
    auto bytesReceived = recvfrom(clientSocket, buffer, sizeof(buffer), 0,
                                  (sockaddr*)&serverAddr, &serverLen);

    if (bytesReceived == sizeof(int)) {
      unsigned int transformed = ntohl(*(int*)buffer);
      cout << "Got from server: " << transformed << endl;
    } else {
      cerr << "Error: get data" << endl;
    }
    sleep(i);
  }
  close(clientSocket);
  return 0;
}
