#ifndef EMAIL_SAVER_H
#define EMAIL_SAVER_H

#include <spdlog/spdlog.h>

#include <fstream>
#include <string>
#include <vector>

class EmailSaver {
 public:
  bool saveAsHtml(const std::vector<std::string>& lines,
                  const std::string& filename) const {
    std::ofstream outFile(filename);
    if (!outFile.is_open()) {
      spdlog::error("Could not open file {} for writing.", filename);
      return false;
    }

    outFile << "<!DOCTYPE html>\n";
    outFile << "<html>\n<head>\n";
    outFile << "<meta charset=\"UTF-8\">\n";
    outFile << "</head>\n<body>\n";

    for (const std::string& line : lines) {
      std::string escaped_line;
      for (char c : line) {
        switch (c) {
          case '&':
            escaped_line += "&";
            break;
          case '<':
            escaped_line += "<";
            break;
          case '>':
            escaped_line += ">";
            break;
          default:
            escaped_line += c;
        }
      }
      outFile << escaped_line << "\n";
    }

    outFile << "</body>\n</html>\n";
    outFile.close();

    spdlog::info("Email content saved to {}", filename);
    return true;
  }
};

#endif  // EMAIL_SAVER_H
