add_executable(tp_number_test tests/tp_number_test.cc)
target_include_directories(tp_number_test PRIVATE include)
target_link_libraries(tp_number_test GTest::gtest_main)

gtest_discover_tests(tp_number_test)
