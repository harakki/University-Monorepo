#include <arpa/inet.h>
#include <netinet/in.h>
#include <sys/socket.h>
#include <unistd.h>

#include <cstdlib>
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
  int clientSocket = socket(AF_INET /* IPv4 */, SOCK_STREAM /* UDP */, 0);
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

  // Установка TCP соединения с сервером
  if (connect(clientSocket, (sockaddr*)&serverAddr, sizeof(serverAddr)) < 0) {
    cerr << "Error: connect" << endl;
    close(clientSocket);
    return 1;
  }

  // Цикл отправки данных
  constexpr int numIterations = 5;
  for (int i = 1; i <= numIterations; ++i) {
    unsigned int number = htonl(i);  // преобразование в сетевой порядок

    if (write(clientSocket, &number, sizeof(number)) != sizeof(number)) {
      cerr << "Error: write to socket" << endl;
      break;
    }
    cout << "Sent to server: " << i << endl;
    sleep(i);
  }
  close(clientSocket);
  return 0;
}
