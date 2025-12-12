add_executable(t_editor_test tests/t_editor_test.cc)
target_include_directories(t_editor_test PRIVATE include)
target_link_libraries(t_editor_test GTest::gtest_main)

gtest_discover_tests(t_editor_test)
