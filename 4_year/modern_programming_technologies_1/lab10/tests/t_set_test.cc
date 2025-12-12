#include "t_set.h"

#include <string>

#include <gtest/gtest.h>

namespace uni_stp::lab10
{
    namespace
    {
        // Тесты с int
        TEST(TSetTest, ConstructorInt)
        {
            TSet<int> s;
            EXPECT_EQ(s.Size(), 0);
        }

        TEST(TSetTest, AddInt)
        {
            TSet<int> s;
            s.Add(5);
            s.Add(3);
            s.Add(5); // Дублирование - не должно добавиться
            EXPECT_EQ(s.Size(), 2);
            EXPECT_TRUE(s.Contains(5));
            EXPECT_TRUE(s.Contains(3));
        }

        TEST(TSetTest, RemoveInt)
        {
            TSet<int> s;
            s.Add(5);
            s.Add(3);
            s.Remove(5);
            EXPECT_EQ(s.Size(), 1);
            EXPECT_FALSE(s.Contains(5));
            EXPECT_TRUE(s.Contains(3));
        }

        TEST(TSetTest, ClearInt)
        {
            TSet<int> s;
            s.Add(5);
            s.Add(3);
            s.Clear();
            EXPECT_EQ(s.Size(), 0);
        }

        TEST(TSetTest, IsEmptyInt)
        {
            TSet<int> s;
            EXPECT_FALSE(s.IsEmpty()); // Пустое множество
            s.Add(5);
            EXPECT_TRUE(s.IsEmpty()); // Непустое множество
        }

        TEST(TSetTest, ContainsInt)
        {
            TSet<int> s;
            s.Add(5);
            EXPECT_TRUE(s.Contains(5));
            EXPECT_FALSE(s.Contains(3));
        }

        TEST(TSetTest, UniteInt)
        {
            TSet<int> s1;
            s1.Add(1);
            s1.Add(2);

            TSet<int> s2;
            s2.Add(2);
            s2.Add(3);

            TSet<int> result = s1.Unite(s2);
            EXPECT_EQ(result.Size(), 3);
            EXPECT_TRUE(result.Contains(1));
            EXPECT_TRUE(result.Contains(2));
            EXPECT_TRUE(result.Contains(3));
        }

        TEST(TSetTest, SubtractInt)
        {
            TSet<int> s1;
            s1.Add(1);
            s1.Add(2);
            s1.Add(3);

            TSet<int> s2;
            s2.Add(2);

            TSet<int> result = s1.Subtract(s2);
            EXPECT_EQ(result.Size(), 2);
            EXPECT_TRUE(result.Contains(1));
            EXPECT_TRUE(result.Contains(3));
            EXPECT_FALSE(result.Contains(2));
        }

        TEST(TSetTest, IntersectInt)
        {
            TSet<int> s1;
            s1.Add(1);
            s1.Add(2);
            s1.Add(3);

            TSet<int> s2;
            s2.Add(2);
            s2.Add(3);
            s2.Add(4);

            TSet<int> result = s1.Intersect(s2);
            EXPECT_EQ(result.Size(), 2);
            EXPECT_TRUE(result.Contains(2));
            EXPECT_TRUE(result.Contains(3));
            EXPECT_FALSE(result.Contains(1));
            EXPECT_FALSE(result.Contains(4));
        }

        TEST(TSetTest, GetElementInt)
        {
            TSet<int> s;
            s.Add(3);
            s.Add(1);
            s.Add(2);

            // set автоматически сортирует: 1, 2, 3
            EXPECT_EQ(s.GetElement(1), 1);
            EXPECT_EQ(s.GetElement(2), 2);
            EXPECT_EQ(s.GetElement(3), 3);
        }

        TEST(TSetTest, OperatorsInt)
        {
            TSet<int> s1;
            s1.Add(1);
            s1.Add(2);

            TSet<int> s2;
            s2.Add(2);
            s2.Add(3);

            TSet<int> united = s1 + s2;
            EXPECT_EQ(united.Size(), 3);

            TSet<int> subtracted = s1 - s2;
            EXPECT_EQ(subtracted.Size(), 1);
            EXPECT_TRUE(subtracted.Contains(1));

            TSet<int> intersected = s1 * s2;
            EXPECT_EQ(intersected.Size(), 1);
            EXPECT_TRUE(intersected.Contains(2));
        }

        // Тесты со string
        TEST(TSetTest, ConstructorString)
        {
            TSet<std::string> s;
            EXPECT_EQ(s.Size(), 0);
        }

        TEST(TSetTest, AddString)
        {
            TSet<std::string> s;
            s.Add("hello");
            s.Add("world");
            s.Add("hello"); // Дублирование
            EXPECT_EQ(s.Size(), 2);
            EXPECT_TRUE(s.Contains("hello"));
            EXPECT_TRUE(s.Contains("world"));
        }

        TEST(TSetTest, UniteString)
        {
            TSet<std::string> s1;
            s1.Add("a");
            s1.Add("b");

            TSet<std::string> s2;
            s2.Add("b");
            s2.Add("c");

            TSet<std::string> result = s1.Unite(s2);
            EXPECT_EQ(result.Size(), 3);
            EXPECT_TRUE(result.Contains("a"));
            EXPECT_TRUE(result.Contains("b"));
            EXPECT_TRUE(result.Contains("c"));
        }
    } // namespace
} // namespace uni_stp::lab10