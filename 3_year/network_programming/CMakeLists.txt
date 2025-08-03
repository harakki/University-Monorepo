cmake_minimum_required(VERSION 3.20)
project(network_programming)

set(CMAKE_CXX_STANDARD 20)

add_executable(client_udp lab1/client_udp.cpp)
add_executable(server_udp lab1/server_udp.cpp)

add_executable(client_tcp lab2/client_tcp.cpp)
add_executable(server_tcp lab2/server_tcp.cpp)

add_executable(server_tcp_pthread lab3/server_tcp_pthread.cpp)

find_package(spdlog REQUIRED)

find_package(spdlog REQUIRED)
add_executable(course_work course_work/main.cpp course_work/simple_pop3_client.cpp)
target_link_libraries(course_work PRIVATE spdlog::spdlog)
