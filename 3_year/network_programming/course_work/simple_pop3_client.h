#ifndef SIMPLE_POP3_CLIENT_H_
#define SIMPLE_POP3_CLIENT_H_

#include <arpa/inet.h>
#include <netdb.h>
#include <netinet/in.h>
#include <spdlog/spdlog.h>
#include <sys/socket.h>
#include <sys/time.h>
#include <sys/types.h>
#include <unistd.h>

#include <string>
#include <vector>

constexpr int kPop3BufferSize = 1024;
constexpr int kSocketTimeoutSec = 15;

struct Pop3MessageInfo {
  int id;
  long size;
};

enum class Pop3Command {
  USER,
  PASS,
  LIST,
  RETR,
  QUIT,
};

std::string CommandToString(Pop3Command command);

class SimplePop3Client {
 public:
  SimplePop3Client();
  ~SimplePop3Client();

  SimplePop3Client(const SimplePop3Client&) = delete;
  SimplePop3Client& operator=(const SimplePop3Client&) = delete;
  SimplePop3Client(SimplePop3Client&&) = default;
  SimplePop3Client& operator=(SimplePop3Client&&) = default;

  bool Connect(const std::string& server, int port);
  bool Login(const std::string& username, const std::string& password);
  bool ListMessages(std::vector<Pop3MessageInfo>& messages);
  bool RetrieveMessage(int messageNumber, std::vector<std::string>& lines);
  bool Quit();

  bool IsConnected() const;
  const std::string& GetLastError() const;

 private:
  int sockfd_;
  std::string lastError_;
  std::string leftoverBuffer_;

  bool SetError(const std::string& msg);
  bool SendRaw(const std::string& data);
  bool SendCommand(Pop3Command cmd, const std::string& args,
                   std::string& response, bool hideArgs = false);
  bool ReceiveLine(std::string& line);
  bool ReadMultiline(std::vector<std::string>& lines);
  bool ConnectSocket(const std::string& server, int port);
  bool SetSocketTimeouts();
  void DisconnectSocket();
};

#endif  // SIMPLE_POP3_CLIENT_H_
