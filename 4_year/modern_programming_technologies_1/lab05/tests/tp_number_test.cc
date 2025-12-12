#include "tp_number.h"

#include <cmath>

#include <gtest/gtest.h>

namespace uni_stp::lab05
{
    namespace
    {
        constexpr double kEpsilon = 0.0001;

        TEST(TpNumberTest, ConstructorNumber)
        {
            TpNumber num(10.5, 10, 2);
            EXPECT_EQ(num.GetBase(), 10);
            EXPECT_EQ(num.GetPrecision(), 2);
            EXPECT_NEAR(num.GetNumber(), 10.5, kEpsilon);
        }

        TEST(TpNumberTest, ConstructorString)
        {
            TpNumber num("20", "3", "6");
            EXPECT_EQ(num.GetBase(), 3);
            EXPECT_EQ(num.GetPrecision(), 6);
            // 20 в системе счисления 3 = 2*3 + 0 = 6
            EXPECT_NEAR(num.GetNumber(), 6.0, kEpsilon);
        }

        TEST(TpNumberTest, Copy)
        {
            TpNumber num1(5.5, 10, 2);
            TpNumber num2 = num1.Copy();
            EXPECT_EQ(num2.GetBase(), 10);
            EXPECT_EQ(num2.GetPrecision(), 2);
            EXPECT_NEAR(num2.GetNumber(), 5.5, kEpsilon);
        }

        TEST(TpNumberTest, Add)
        {
            TpNumber num1(5.0, 10, 2);
            TpNumber num2(3.0, 10, 2);
            TpNumber result = num1.Add(num2);
            EXPECT_NEAR(result.GetNumber(), 8.0, kEpsilon);
        }

        TEST(TpNumberTest, Multiply)
        {
            TpNumber num1(4.0, 10, 2);
            TpNumber num2(3.0, 10, 2);
            TpNumber result = num1.Multiply(num2);
            EXPECT_NEAR(result.GetNumber(), 12.0, kEpsilon);
        }

        TEST(TpNumberTest, Subtract)
        {
            TpNumber num1(10.0, 10, 2);
            TpNumber num2(3.0, 10, 2);
            TpNumber result = num1.Subtract(num2);
            EXPECT_NEAR(result.GetNumber(), 7.0, kEpsilon);
        }

        TEST(TpNumberTest, Divide)
        {
            TpNumber num1(12.0, 10, 2);
            TpNumber num2(3.0, 10, 2);
            TpNumber result = num1.Divide(num2);
            EXPECT_NEAR(result.GetNumber(), 4.0, kEpsilon);
        }

        TEST(TpNumberTest, DivideByZero)
        {
            TpNumber num1(12.0, 10, 2);
            TpNumber num2(0.0, 10, 2);
            EXPECT_THROW((void)num1.Divide(num2), std::invalid_argument);
        }

        TEST(TpNumberTest, Reverse)
        {
            TpNumber num(4.0, 10, 2);
            TpNumber result = num.Reverse();
            EXPECT_NEAR(result.GetNumber(), 0.25, kEpsilon);
        }

        TEST(TpNumberTest, ReverseZero)
        {
            TpNumber num(0.0, 10, 2);
            EXPECT_THROW((void)num.Reverse(), std::invalid_argument);
        }

        TEST(TpNumberTest, Square)
        {
            TpNumber num(5.0, 10, 2);
            TpNumber result = num.Square();
            EXPECT_NEAR(result.GetNumber(), 25.0, kEpsilon);
        }

        TEST(TpNumberTest, GetNumberString)
        {
            TpNumber num(10.0, 2, 4);
            std::string result = num.GetNumberString();
            // 10 в двоичной системе = 1010
            EXPECT_EQ(result, "1010");
        }

        TEST(TpNumberTest, InvalidBase)
        {
            EXPECT_THROW(TpNumber(10.0, 17, 2), std::invalid_argument);
            EXPECT_THROW(TpNumber(10.0, 1, 2), std::invalid_argument);
        }

        TEST(TpNumberTest, InvalidPrecision)
        {
            EXPECT_THROW(TpNumber(10.0, 10, -1), std::invalid_argument);
        }
    } // namespace
} // namespace uni_stp::lab05