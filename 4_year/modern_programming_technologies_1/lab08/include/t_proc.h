#ifndef UNI_STP_LAB08_T_PROC_H_
#define UNI_STP_LAB08_T_PROC_H_

namespace uni_stp::lab08
{
    enum class Operation
    {
        kNone,
        kAdd,
        kSub,
        kMul,
        kDvd
    };

    enum class Function
    {
        kRev,
        kSqr
    };

    template <class T>
    class TProc
    {
    public:
        TProc() : lop_res_(T()), rop_(T()), operation_(Operation::kNone)
        {
        }

        void Reset()
        {
            lop_res_ = T();
            rop_ = T();
            operation_ = Operation::kNone;
        }

        void ClearOperation() { operation_ = Operation::kNone; }

        void RunOperation()
        {
            if (operation_ == Operation::kNone)
            {
                return;
            }

            switch (operation_)
            {
            case Operation::kAdd:
                lop_res_ = lop_res_ + rop_;
                break;
            case Operation::kSub:
                lop_res_ = lop_res_ - rop_;
                break;
            case Operation::kMul:
                lop_res_ = lop_res_ * rop_;
                break;
            case Operation::kDvd:
                lop_res_ = lop_res_ / rop_;
                break;
            default:
                break;
            }
        }

        void RunFunction(Function func)
        {
            switch (func)
            {
            case Function::kRev:
                // Проверка на ноль
                if (rop_ != T())
                {
                    rop_ = T(1) / rop_;
                }
                break;
            case Function::kSqr:
                rop_ = rop_ * rop_;
                break;
            }
        }

        T ReadLeftOperand() const { return lop_res_; }

        void WriteLeftOperand(const T& operand) { lop_res_ = operand; }

        T ReadRightOperand() const { return rop_; }

        void WriteRightOperand(const T& operand) { rop_ = operand; }

        Operation ReadState() const { return operation_; }

        void WriteState(Operation oprtn) { operation_ = oprtn; }

    private:
        T lop_res_; // Левый операнд и результат
        T rop_; // Правый операнд
        Operation operation_; // Текущая операция
    };
} // namespace uni_stp::lab08

#endif  // UNI_STP_LAB08_T_PROC_H_