cmake_minimum_required(VERSION 3.20)
project(object_oriented_programming_course_work)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_executable(course_work src/main.cpp)

target_link_libraries(course_work PUBLIC gomoku)

add_library(gomoku STATIC
    src/gomoku/Entity.cpp
    src/gomoku/Player.cpp
    src/gomoku/Board.cpp
    src/gomoku/Gameplay.cpp
    src/gomoku/GameManager.cpp
    src/gomoku/GameSettings.cpp
)
