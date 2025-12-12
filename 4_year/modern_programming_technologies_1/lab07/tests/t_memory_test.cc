#include "t_memory.h"

#include <string>

#include <gtest/gtest.h>

namespace uni_stp::lab07
{
    namespace
    {
        // Тесты с int
        TEST(TMemoryTest, ConstructorInt)
        {
            TMemory<int> mem;
            EXPECT_EQ(mem.GetNumber(), 0);
            EXPECT_EQ(mem.GetState(), "Off");
        }

        TEST(TMemoryTest, StoreInt)
        {
            TMemory<int> mem;
            mem.Store(42);
            EXPECT_EQ(mem.GetNumber(), 42);
            EXPECT_EQ(mem.GetState(), "On");
        }

        TEST(TMemoryTest, TakeInt)
        {
            TMemory<int> mem;
            mem.Store(99);
            int value = mem.Take();
            EXPECT_EQ(value, 99);
            EXPECT_EQ(mem.GetState(), "On");
        }

        TEST(TMemoryTest, AddInt)
        {
            TMemory<int> mem;
            mem.Store(10);
            mem.Add(5);
            EXPECT_EQ(mem.GetNumber(), 15);
            EXPECT_EQ(mem.GetState(), "On");
        }

        TEST(TMemoryTest, ClearInt)
        {
            TMemory<int> mem;
            mem.Store(42);
            mem.Clear();
            EXPECT_EQ(mem.GetNumber(), 0);
            EXPECT_EQ(mem.GetState(), "Off");
        }

        // Тесты с double
        TEST(TMemoryTest, ConstructorDouble)
        {
            TMemory<double> mem;
            EXPECT_EQ(mem.GetNumber(), 0.0);
            EXPECT_EQ(mem.GetState(), "Off");
        }

        TEST(TMemoryTest, StoreDouble)
        {
            TMemory<double> mem;
            mem.Store(3.14);
            EXPECT_EQ(mem.GetNumber(), 3.14);
            EXPECT_EQ(mem.GetState(), "On");
        }

        TEST(TMemoryTest, AddDouble)
        {
            TMemory<double> mem;
            mem.Store(1.5);
            mem.Add(2.5);
            EXPECT_EQ(mem.GetNumber(), 4.0);
            EXPECT_EQ(mem.GetState(), "On");
        }

        // Тесты со string
        TEST(TMemoryTest, ConstructorString)
        {
            TMemory<std::string> mem;
            EXPECT_EQ(mem.GetNumber(), "");
            EXPECT_EQ(mem.GetState(), "Off");
        }

        TEST(TMemoryTest, StoreString)
        {
            TMemory<std::string> mem;
            mem.Store("Hello");
            EXPECT_EQ(mem.GetNumber(), "Hello");
            EXPECT_EQ(mem.GetState(), "On");
        }

        TEST(TMemoryTest, AddString)
        {
            TMemory<std::string> mem;
            mem.Store("Hello");
            mem.Add(" World");
            EXPECT_EQ(mem.GetNumber(), "Hello World");
            EXPECT_EQ(mem.GetState(), "On");
        }
    } // namespace
} // namespace uni_stp::lab07