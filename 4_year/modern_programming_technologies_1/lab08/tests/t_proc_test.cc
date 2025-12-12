#include "t_proc.h"

#include <cmath>

#include <gtest/gtest.h>

namespace uni_stp::lab08
{
    namespace
    {
        // Тесты с int
        TEST(TProcTest, ConstructorInt)
        {
            TProc<int> proc;
            EXPECT_EQ(proc.ReadLeftOperand(), 0);
            EXPECT_EQ(proc.ReadRightOperand(), 0);
            EXPECT_EQ(proc.ReadState(), Operation::kNone);
        }

        TEST(TProcTest, ResetInt)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kAdd);
            proc.Reset();
            EXPECT_EQ(proc.ReadLeftOperand(), 0);
            EXPECT_EQ(proc.ReadRightOperand(), 0);
            EXPECT_EQ(proc.ReadState(), Operation::kNone);
        }

        TEST(TProcTest, ClearOperationInt)
        {
            TProc<int> proc;
            proc.WriteState(Operation::kAdd);
            proc.ClearOperation();
            EXPECT_EQ(proc.ReadState(), Operation::kNone);
        }

        TEST(TProcTest, AddOperationInt)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kAdd);
            proc.RunOperation();
            EXPECT_EQ(proc.ReadLeftOperand(), 15);
        }

        TEST(TProcTest, SubOperationInt)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kSub);
            proc.RunOperation();
            EXPECT_EQ(proc.ReadLeftOperand(), 5);
        }

        TEST(TProcTest, MulOperationInt)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kMul);
            proc.RunOperation();
            EXPECT_EQ(proc.ReadLeftOperand(), 50);
        }

        TEST(TProcTest, DvdOperationInt)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kDvd);
            proc.RunOperation();
            EXPECT_EQ(proc.ReadLeftOperand(), 2);
        }

        TEST(TProcTest, SqrFunctionInt)
        {
            TProc<int> proc;
            proc.WriteRightOperand(5);
            proc.RunFunction(Function::kSqr);
            EXPECT_EQ(proc.ReadRightOperand(), 25);
        }

        // Тесты с double
        TEST(TProcTest, ConstructorDouble)
        {
            TProc<double> proc;
            EXPECT_EQ(proc.ReadLeftOperand(), 0.0);
            EXPECT_EQ(proc.ReadRightOperand(), 0.0);
            EXPECT_EQ(proc.ReadState(), Operation::kNone);
        }

        TEST(TProcTest, AddOperationDouble)
        {
            TProc<double> proc;
            proc.WriteLeftOperand(10.5);
            proc.WriteRightOperand(5.5);
            proc.WriteState(Operation::kAdd);
            proc.RunOperation();
            EXPECT_NEAR(proc.ReadLeftOperand(), 16.0, 0.0001);
        }

        TEST(TProcTest, RevFunctionDouble)
        {
            TProc<double> proc;
            proc.WriteRightOperand(4.0);
            proc.RunFunction(Function::kRev);
            EXPECT_NEAR(proc.ReadRightOperand(), 0.25, 0.0001);
        }

        TEST(TProcTest, SqrFunctionDouble)
        {
            TProc<double> proc;
            proc.WriteRightOperand(3.5);
            proc.RunFunction(Function::kSqr);
            EXPECT_NEAR(proc.ReadRightOperand(), 12.25, 0.0001);
        }

        TEST(TProcTest, OperationNone)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(10);
            proc.WriteRightOperand(5);
            proc.WriteState(Operation::kNone);
            proc.RunOperation();
            // Операция None не должна изменить операнды
            EXPECT_EQ(proc.ReadLeftOperand(), 10);
            EXPECT_EQ(proc.ReadRightOperand(), 5);
        }

        TEST(TProcTest, WriteReadOperands)
        {
            TProc<int> proc;
            proc.WriteLeftOperand(42);
            proc.WriteRightOperand(13);
            EXPECT_EQ(proc.ReadLeftOperand(), 42);
            EXPECT_EQ(proc.ReadRightOperand(), 13);
        }

        TEST(TProcTest, WriteReadState)
        {
            TProc<int> proc;
            proc.WriteState(Operation::kMul);
            EXPECT_EQ(proc.ReadState(), Operation::kMul);
            proc.WriteState(Operation::kDvd);
            EXPECT_EQ(proc.ReadState(), Operation::kDvd);
        }
    } // namespace
} // namespace uni_stp::lab08