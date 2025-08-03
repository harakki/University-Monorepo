cmake_minimum_required(VERSION 3.20)
project(university-operating-systems)

set(CMAKE_C_STANDARD 11)

# lab 1
add_library(statlist STATIC lab01/list.c)
set_target_properties(statlist PROPERTIES PUBLIC_HEADER lab01/list.h)
add_executable(lab01 lab01/main.c)
target_link_libraries(lab01 statlist)

# lab 2
add_executable(lab02 lab02/main.c)

# lab 3
add_executable(lab03 lab03/main.c)

# lab 4
add_executable(lab04 lab04/main.c)

# lab 5
add_library(dynlist SHARED lab01/list.c)
set_target_properties(dynlist PROPERTIES PUBLIC_HEADER lab01/list.h)
add_executable(lab05 lab01/main.c)
target_link_libraries(lab05 dynlist)

# lab 6
add_executable(lab06 lab06/main.c)

# lab 7
add_executable(lab07 lab07/main.c)
target_link_libraries(lab07 dynlist)

# lab 8
add_executable(lab08-psx lab08/threads-posix.c)
add_executable(lab08-std lab08/threads-std.cpp)

# lab 9
add_executable(lab09 lab09/main.c)

# lab 10
add_executable(lab10 lab10/main.c)
add_executable(lab10-atomic lab10/atomic.cpp)
add_executable(lab10-better-psx lab10/threads-posix.c)
add_executable(lab10-better-std lab10/threads-std.cpp)

# lab 11
add_executable(lab11 lab11/main.c)

# lab 12
add_executable(lab12 lab12/main.c)

# Course work
add_library(procinfo SHARED course_work/processes.cpp)
set_target_properties(procinfo PROPERTIES PUBLIC_HEADER course_work/processes.h)
add_executable(procstat course_work/main.cpp)
target_link_libraries(procstat procinfo ncurses)
