add_executable(t_set_test tests/t_set_test.cc)
target_include_directories(t_set_test PRIVATE include)
target_link_libraries(t_set_test GTest::gtest_main)

gtest_discover_tests(t_set_test)
