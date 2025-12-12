add_executable(t_memory_test tests/t_memory_test.cc)
target_include_directories(t_memory_test PRIVATE include)
target_link_libraries(t_memory_test GTest::gtest_main)

gtest_discover_tests(t_memory_test)
