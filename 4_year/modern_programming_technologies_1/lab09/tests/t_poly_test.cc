#include "t_poly.h"

#include <cmath>

#include <gtest/gtest.h>

namespace uni_stp::lab09
{
    namespace
    {
        constexpr double kEpsilon = 0.0001;

        // TMember Tests
        TEST(TMemberTest, Constructor)
        {
            TMember m(5, 3);
            EXPECT_EQ(m.GetCoeff(), 5);
            EXPECT_EQ(m.GetDegree(), 3);
        }

        TEST(TMemberTest, SettersAndGetters)
        {
            TMember m;
            m.SetCoeff(7);
            m.SetDegree(2);
            EXPECT_EQ(m.GetCoeff(), 7);
            EXPECT_EQ(m.GetDegree(), 2);
        }

        TEST(TMemberTest, Equals)
        {
            TMember m1(5, 3);
            TMember m2(5, 3);
            TMember m3(5, 2);
            EXPECT_TRUE(m1.Equals(m2));
            EXPECT_FALSE(m1.Equals(m3));
        }

        TEST(TMemberTest, Differentiate)
        {
            TMember m(6, 3); // 6x^3
            TMember result = m.Differentiate(); // Should be 18x^2
            EXPECT_EQ(result.GetCoeff(), 18);
            EXPECT_EQ(result.GetDegree(), 2);
        }

        TEST(TMemberTest, DifferentiateConstant)
        {
            TMember m(5, 0); // Constant
            TMember result = m.Differentiate();
            EXPECT_EQ(result.GetCoeff(), 0);
            EXPECT_EQ(result.GetDegree(), 0);
        }

        TEST(TMemberTest, Evaluate)
        {
            TMember m(3, 2); // 3x^2
            double result = m.Evaluate(4.0); // 3 * 16 = 48
            EXPECT_NEAR(result, 48.0, kEpsilon);
        }

        TEST(TMemberTest, ToString)
        {
            TMember m1(5, 3);
            EXPECT_EQ(m1.ToString(), "5x^3");

            TMember m2(1, 2);
            EXPECT_EQ(m2.ToString(), "x^2");

            TMember m3(-1, 1);
            EXPECT_EQ(m3.ToString(), "-x");

            TMember m4(7, 0);
            EXPECT_EQ(m4.ToString(), "7");

            TMember m5(0, 5);
            EXPECT_EQ(m5.ToString(), "0");
        }

        // TPoly Tests
        TEST(TPolyTest, ConstructorDefault)
        {
            TPoly p;
            EXPECT_EQ(p.Degree(), 0);
            EXPECT_EQ(p.Size(), 0);
        }

        TEST(TPolyTest, ConstructorWithCoeffAndDegree)
        {
            TPoly p(5, 3); // 5x^3
            EXPECT_EQ(p.Degree(), 3);
            EXPECT_EQ(p.Coeff(3), 5);
            EXPECT_EQ(p.Size(), 1);
        }

        TEST(TPolyTest, Clear)
        {
            TPoly p(5, 3);
            p.Clear();
            EXPECT_EQ(p.Size(), 0);
        }

        TEST(TPolyTest, Add)
        {
            TPoly p1(3, 2); // 3x^2
            TPoly p2(5, 2); // 5x^2
            TPoly result = p1.Add(p2); // Should be 8x^2
            EXPECT_EQ(result.Coeff(2), 8);
        }

        TEST(TPolyTest, AddDifferentDegrees)
        {
            TPoly p1(3, 2); // 3x^2
            TPoly p2(5, 1); // 5x
            TPoly result = p1.Add(p2); // 3x^2 + 5x
            EXPECT_EQ(result.Coeff(2), 3);
            EXPECT_EQ(result.Coeff(1), 5);
            EXPECT_EQ(result.Size(), 2);
        }

        TEST(TPolyTest, Subtract)
        {
            TPoly p1(5, 2); // 5x^2
            TPoly p2(3, 2); // 3x^2
            TPoly result = p1.Subtract(p2); // Should be 2x^2
            EXPECT_EQ(result.Coeff(2), 2);
        }

        TEST(TPolyTest, Multiply)
        {
            TPoly p1(3, 1); // 3x
            TPoly p2(2, 1); // 2x
            TPoly result = p1.Multiply(p2); // Should be 6x^2
            EXPECT_EQ(result.Coeff(2), 6);
            EXPECT_EQ(result.Degree(), 2);
        }

        TEST(TPolyTest, MultiplyComplex)
        {
            TPoly p1(1, 1); // x
            p1 = p1.Add(TPoly(1, 0)); // x + 1

            TPoly p2(1, 1); // x
            p2 = p2.Add(TPoly(2, 0)); // x + 2

            TPoly result = p1.Multiply(p2); // (x+1)(x+2) = x^2 + 3x + 2
            EXPECT_EQ(result.Coeff(2), 1);
            EXPECT_EQ(result.Coeff(1), 3);
            EXPECT_EQ(result.Coeff(0), 2);
        }

        TEST(TPolyTest, Negate)
        {
            TPoly p(5, 3); // 5x^3
            TPoly result = p.Negate(); // -5x^3
            EXPECT_EQ(result.Coeff(3), -5);
        }

        TEST(TPolyTest, Equals)
        {
            TPoly p1(5, 3);
            TPoly p2(5, 3);
            TPoly p3(3, 3);
            EXPECT_TRUE(p1.Equals(p2));
            EXPECT_FALSE(p1.Equals(p3));
        }

        TEST(TPolyTest, Differentiate)
        {
            TPoly p(6, 3); // 6x^3
            TPoly result = p.Differentiate(); // Should be 18x^2
            EXPECT_EQ(result.Coeff(2), 18);
            EXPECT_EQ(result.Degree(), 2);
        }

        TEST(TPolyTest, DifferentiateComplex)
        {
            TPoly p(3, 2); // 3x^2
            p = p.Add(TPoly(2, 1)); // 3x^2 + 2x
            p = p.Add(TPoly(1, 0)); // 3x^2 + 2x + 1

            TPoly result = p.Differentiate(); // Should be 6x + 2
            EXPECT_EQ(result.Coeff(1), 6);
            EXPECT_EQ(result.Coeff(0), 2);
        }

        TEST(TPolyTest, Evaluate)
        {
            TPoly p(1, 2); // x^2
            p = p.Add(TPoly(2, 1)); // x^2 + 2x
            p = p.Add(TPoly(1, 0)); // x^2 + 2x + 1

            double result = p.Evaluate(3.0); // 9 + 6 + 1 = 16
            EXPECT_NEAR(result, 16.0, kEpsilon);
        }

        TEST(TPolyTest, GetMember)
        {
            TPoly p(3, 2);
            p = p.Add(TPoly(5, 1));

            TMember m0 = p.GetMember(0);
            EXPECT_EQ(m0.GetDegree(), 1);
            EXPECT_EQ(m0.GetCoeff(), 5);

            TMember m1 = p.GetMember(1);
            EXPECT_EQ(m1.GetDegree(), 2);
            EXPECT_EQ(m1.GetCoeff(), 3);
        }

        TEST(TPolyTest, Operators)
        {
            TPoly p1(3, 2);
            TPoly p2(5, 2);

            TPoly sum = p1 + p2;
            EXPECT_EQ(sum.Coeff(2), 8);

            TPoly diff = p2 - p1;
            EXPECT_EQ(diff.Coeff(2), 2);

            TPoly prod = p1 * TPoly(2, 1);
            EXPECT_EQ(prod.Coeff(3), 6);

            EXPECT_TRUE(p1 == TPoly(3, 2));
            EXPECT_FALSE(p1 == p2);
        }

        TEST(TPolyTest, ZeroCoefficientRemoval)
        {
            TPoly p1(5, 2);
            TPoly p2(5, 2);
            TPoly result = p1.Subtract(p2); // Should result in zero polynomial
            EXPECT_EQ(result.Size(), 0);
        }
    } // namespace
} // namespace uni_stp::lab09