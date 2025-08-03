#include <spdlog/spdlog.h>

#include "email_saver.h"
#include "simple_pop3_client.h"

constexpr char kServer[] = "localhost";
constexpr int kPort = 110;
constexpr char kUser[] = "testuser@example.com";
constexpr char kPass[] = "pass";

int main() {
  SimplePop3Client client;
  EmailSaver saver;

  // 1. Подключение и вход
  if (!client.Connect(kServer, kPort) || !client.Login(kUser, kPass)) {
    client.Quit();
    return 1;
  }

  // 2. Получение списка писем
  std::vector<Pop3MessageInfo> msgs;
  if (!client.ListMessages(msgs)) {
    spdlog::error("List failed: {}", client.GetLastError());
    client.Quit();
    return 1;
  }
  spdlog::info("Found {} messages", msgs.size());

  // 3. Загрузка и сохранение каждого письма
  for (auto const& m : msgs) {
    spdlog::info("Retrieving #{} ({} bytes)", m.id, m.size);
    std::vector<std::string> lines;

    if (client.RetrieveMessage(m.id, lines)) {
      auto fn = "email_" + std::to_string(m.id) + ".html";
      if (!saver.saveAsHtml(lines, fn)) {
        spdlog::error("Save failed for {}", fn);
      }
    } else {
      spdlog::error("Retrieve #{} failed: {}", m.id, client.GetLastError());
    }
  }
  client.Quit();
}
