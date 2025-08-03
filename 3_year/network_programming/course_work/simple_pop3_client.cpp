#include "simple_pop3_client.h"

#include <errno.h>
#include <string.h>

#include <sstream>

std::string CommandToString(Pop3Command command) {
  switch (command) {
    case Pop3Command::USER:
      return "USER";
    case Pop3Command::PASS:
      return "PASS";
    case Pop3Command::LIST:
      return "LIST";
    case Pop3Command::RETR:
      return "RETR";
    case Pop3Command::QUIT:
      return "QUIT";
    default:
      return {};
  }
}

SimplePop3Client::SimplePop3Client() : sockfd_(-1) {}

SimplePop3Client::~SimplePop3Client() { Quit(); }

bool SimplePop3Client::Connect(const std::string& server, int port) {
  lastError_.clear();
  leftoverBuffer_.clear();
  if (IsConnected()) {
    DisconnectSocket();
  }
  if (!ConnectSocket(server, port)) {
    return false;
  }
  if (!SetSocketTimeouts()) {
    DisconnectSocket();
    return false;
  }

  std::string welcome;
  if (!ReceiveLine(welcome)) {
    DisconnectSocket();
    return false;
  }
  if (welcome.rfind("+OK", 0) != 0) {
    DisconnectSocket();
    return SetError("Bad welcome message from server: " + welcome);
  }
  spdlog::info("Server connected: {}", welcome);
  return true;
}

bool SimplePop3Client::Login(const std::string& username,
                             const std::string& password) {
  lastError_.clear();
  if (!IsConnected()) {
    return SetError("Not connected");
  }
  std::string response;
  if (!SendCommand(Pop3Command::USER, username, response)) {
    return false;
  }
  if (!SendCommand(Pop3Command::PASS, password, response, true)) {
    return false;
  }
  spdlog::info("Authentication successful for user '{}'", username);
  return true;
}

bool SimplePop3Client::ListMessages(std::vector<Pop3MessageInfo>& messages) {
  lastError_.clear();
  messages.clear();
  if (!IsConnected()) {
    return SetError("Not connected");
  }

  std::string header;
  std::vector<std::string> body;
  if (!SendCommand(Pop3Command::LIST, {}, header)) {
    return false;
  }
  if (!ReadMultiline(body)) {
    return false;
  }

  messages.reserve(body.size());
  for (const auto& line : body) {
    std::istringstream iss(line);
    Pop3MessageInfo info;

    if (iss >> info.id >> info.size && iss.peek() == EOF) {
      if (info.id > 0 && info.size >= 0) {
        messages.push_back(info);
      } else {
        spdlog::warn("Invalid data in LIST line: id={}, size={}, line='{}'",
                     info.id, info.size, line);
      }
    } else {
      spdlog::warn("Could not parse LIST line: {}", line);
    }
  }
  spdlog::debug("Parsed {} messages from LIST response", messages.size());
  return true;
}

bool SimplePop3Client::RetrieveMessage(int messageNumber,
                                       std::vector<std::string>& lines) {
  lastError_.clear();
  lines.clear();
  if (!IsConnected()) {
    return SetError("Not connected to server");
  }
  if (messageNumber <= 0) {
    return SetError("Invalid message number: " + std::to_string(messageNumber));
  }

  std::string response;
  if (!SendCommand(Pop3Command::RETR, std::to_string(messageNumber),
                   response)) {
    return false;
  }
  if (!ReadMultiline(lines)) {
    return false;
  }
  spdlog::debug("Retrieved message #{} with {} lines", messageNumber,
                lines.size());
  return true;
}

bool SimplePop3Client::Quit() {
  lastError_.clear();
  if (!IsConnected()) {
    return true;
  }

  spdlog::debug("Sending QUIT command.");
  std::string response;

  bool sentOk = SendCommand(Pop3Command::QUIT, {}, response);
  DisconnectSocket();
  spdlog::info("Session ended. Disconnected.");
  return sentOk || GetLastError().empty();
}

bool SimplePop3Client::IsConnected() const { return sockfd_ != -1; }

const std::string& SimplePop3Client::GetLastError() const { return lastError_; }

bool SimplePop3Client::SetError(const std::string& msg) {
  lastError_ = msg;
  if (msg.find("timeout") == std::string::npos &&
      msg.find("closed by peer") == std::string::npos) {
    spdlog::error("POP3 Client Error: {}", msg);
  } else {
    spdlog::warn("POP3 Client Info: {}", msg);
  }
  return false;
}

bool SimplePop3Client::ConnectSocket(const std::string& server, int port) {
  sockfd_ = socket(AF_INET, SOCK_STREAM, 0);
  if (sockfd_ < 0) {
    return SetError("Socket: " + std::string(strerror(errno)));
  }

  hostent* he = gethostbyname(server.c_str());
  if (!he) {
    DisconnectSocket();
    return SetError("Host lookup: " + server);
  }

  sockaddr_in addr{};
  addr.sin_family = AF_INET;
  addr.sin_port = htons(port);
  memcpy(&addr.sin_addr, he->h_addr_list[0], he->h_length);

  char ip[INET_ADDRSTRLEN];
  inet_ntop(AF_INET, &addr.sin_addr, ip, sizeof(ip));
  spdlog::info("Connecting to {}:{}", ip, port);

  if (connect(sockfd_, reinterpret_cast<sockaddr*>(&addr), sizeof(addr)) < 0) {
    DisconnectSocket();
    return SetError("Connect: " + std::string(strerror(errno)));
  }
  return true;
}

bool SimplePop3Client::SetSocketTimeouts() {
  if (sockfd_ == -1) {
    return SetError("Cannot set timeouts on invalid socket");
  }

  struct timeval tv;
  tv.tv_sec = kSocketTimeoutSec;
  tv.tv_usec = 0;

  // Таймаут на чтение (recv)
  if (setsockopt(sockfd_, SOL_SOCKET, SO_RCVTIMEO, (const char*)&tv,
                 sizeof tv) < 0) {
    return SetError("Failed to set socket receive timeout: " +
                    std::string(strerror(errno)));
  }

  // Таймаут на запись (send)
  if (setsockopt(sockfd_, SOL_SOCKET, SO_SNDTIMEO, (const char*)&tv,
                 sizeof tv) < 0) {
    return SetError("Failed to set socket send timeout: " +
                    std::string(strerror(errno)));
  }
  spdlog::debug("Socket timeouts set to {} seconds", kSocketTimeoutSec);
  return true;
}

void SimplePop3Client::DisconnectSocket() {
  if (sockfd_ != -1) {
    spdlog::debug("Closing socket fd {}", sockfd_);
    close(sockfd_);
    sockfd_ = -1;
  }
}

bool SimplePop3Client::SendRaw(const std::string& data) {
  if (!IsConnected()) {
    return SetError("Cannot send data: Not connected");
  }

  return send(sockfd_, data.c_str(), data.size(), 0) >= 0 ||
         SetError("Send: " + std::string(strerror(errno)));
}

bool SimplePop3Client::SendCommand(Pop3Command cmd, const std::string& args,
                                   std::string& response, bool hideArgs) {
  std::string cmdStr = CommandToString(cmd);
  std::string fullCommand = cmdStr + (args.empty() ? "" : " " + args) + "\r\n";

  spdlog::debug("C: {}{}", cmdStr,
                (args.empty() ? "" : (hideArgs ? " ********" : " " + args)));

  if (!SendRaw(fullCommand)) {
    return false;
  }

  return ReceiveLine(response) && response.rfind("+OK", 0) == 0 ||
         SetError(response);
}

bool SimplePop3Client::ReceiveLine(std::string& line) {
  line.clear();
  if (!IsConnected()) {
    return SetError("Cannot receive data: Not connected");
  }

  while (true) {
    size_t pos = leftoverBuffer_.find("\r\n");
    if (pos != std::string::npos) {
      line = leftoverBuffer_.substr(0, pos);
      leftoverBuffer_.erase(0, pos + 2);
      return true;
    }
    char buf[kPop3BufferSize]{};
    auto n = recv(sockfd_, buf, sizeof(buf) - 1, 0);
    if (n <= 0) {
      return SetError("Recv error");
    }
    leftoverBuffer_.append(buf, n);
  }
}

bool SimplePop3Client::ReadMultiline(std::vector<std::string>& lines) {
  while (true) {
    std::string line;
    if (!ReceiveLine(line)) {
      return false;
    }
    if (line == ".") {
      return true;
    }
    if (line.rfind("..", 0) == 0) {
      line.erase(0, 1);
    }
    lines.push_back(line);
  }
}
