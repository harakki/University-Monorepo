add_executable(t_poly_test tests/t_poly_test.cc)
target_include_directories(t_poly_test PRIVATE include)
target_link_libraries(t_poly_test GTest::gtest_main)

gtest_discover_tests(t_poly_test)
