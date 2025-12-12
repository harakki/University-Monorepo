add_executable(t_proc_test tests/t_proc_test.cc)
target_include_directories(t_proc_test PRIVATE include)
target_link_libraries(t_proc_test GTest::gtest_main)

gtest_discover_tests(t_proc_test)
