#ifndef UNI_STP_LAB05_TP_NUMBER_H_
#define UNI_STP_LAB05_TP_NUMBER_H_

#include <algorithm>
#include <stdexcept>
#include <string>

namespace uni_stp::lab05
{
    class TpNumber
    {
    public:
        explicit TpNumber(double a = 0.0, int base = 10, int precision = 0);
        TpNumber(const std::string& a, const std::string& base,
                 const std::string& precision);

        [[nodiscard]] TpNumber Copy() const;

        [[nodiscard]] TpNumber Add(const TpNumber& d) const;
        [[nodiscard]] TpNumber Multiply(const TpNumber& d) const;
        [[nodiscard]] TpNumber Subtract(const TpNumber& d) const;
        [[nodiscard]] TpNumber Divide(const TpNumber& d) const;

        [[nodiscard]] TpNumber Reverse() const;
        [[nodiscard]] TpNumber Square() const;

        [[nodiscard]] double GetNumber() const;
        [[nodiscard]] std::string GetNumberString() const;

        [[nodiscard]] int GetBase() const;
        [[nodiscard]] std::string GetBaseString() const;

        [[nodiscard]] int GetPrecision() const;
        [[nodiscard]] std::string GetPrecisionString() const;

    private:
        double n_; // Число в десятичной системе
        int b_; // Основание системы счисления (2..16)
        int c_; // Точность представления числа

        [[nodiscard]] static std::string DoubleToBase(double value, int base,
                                                      int precision);
        [[nodiscard]] static double BaseToDouble(const std::string& str, int base);
    };

    // Конструктор из числа
    inline TpNumber::TpNumber(double a, int base, int precision)
        : n_(a), b_(base), c_(precision)
    {
        if (b_ < 2 || b_ > 16)
        {
            throw std::invalid_argument("Base must be in range [2..16]");
        }
        if (c_ < 0)
        {
            throw std::invalid_argument("Precision must be >= 0");
        }
    }

    // Конструктор из строк
    inline TpNumber::TpNumber(const std::string& a, const std::string& base,
                              const std::string& precision)
    {
        b_ = std::stoi(base);
        c_ = std::stoi(precision);

        if (b_ < 2 || b_ > 16)
        {
            throw std::invalid_argument("Base must be in range [2..16]");
        }
        if (c_ < 0)
        {
            throw std::invalid_argument("Precision must be >= 0");
        }

        n_ = BaseToDouble(a, b_);
    }

    // Копировать
    inline TpNumber TpNumber::Copy() const { return TpNumber(n_, b_, c_); }

    // Сложить
    inline TpNumber TpNumber::Add(const TpNumber& d) const
    {
        return TpNumber(n_ + d.n_, b_, c_);
    }

    // Умножить
    inline TpNumber TpNumber::Multiply(const TpNumber& d) const
    {
        return TpNumber(n_ * d.n_, b_, c_);
    }

    // Вычесть
    inline TpNumber TpNumber::Subtract(const TpNumber& d) const
    {
        return TpNumber(n_ - d.n_, b_, c_);
    }

    // Делить
    inline TpNumber TpNumber::Divide(const TpNumber& d) const
    {
        if (d.n_ == 0.0)
        {
            throw std::invalid_argument("Division by zero");
        }
        return TpNumber(n_ / d.n_, b_, c_);
    }

    // Обратить
    inline TpNumber TpNumber::Reverse() const
    {
        if (n_ == 0.0)
        {
            throw std::invalid_argument("Cannot reverse zero");
        }
        return TpNumber(1.0 / n_, b_, c_);
    }

    // Квадрат
    inline TpNumber TpNumber::Square() const { return TpNumber(n_ * n_, b_, c_); }

    // Взять число
    inline double TpNumber::GetNumber() const { return n_; }

    // Взять число в виде строки (в системе счисления b)
    inline std::string TpNumber::GetNumberString() const
    {
        return DoubleToBase(n_, b_, c_);
    }

    // Взять основание
    inline int TpNumber::GetBase() const { return b_; }

    // Взять основание в виде строки
    inline std::string TpNumber::GetBaseString() const
    {
        return std::to_string(b_);
    }

    // Взять точность
    inline int TpNumber::GetPrecision() const { return c_; }

    // Взять точность в виде строки
    inline std::string TpNumber::GetPrecisionString() const
    {
        return std::to_string(c_);
    }

    // Вспомогательная функция: преобразование double в p-ичную систему
    inline std::string TpNumber::DoubleToBase(double value, int base,
                                              int precision)
    {
        constexpr char kDigits[] = "0123456789ABCDEF";
        std::string result;

        // Обработка знака
        bool negative = false;
        if (value < 0)
        {
            negative = true;
            value = -value;
        }

        // Целая часть
        auto int_part = static_cast<long long>(value);
        double frac_part = value - int_part;

        // Преобразование целой части
        if (int_part == 0)
        {
            result = "0";
        }
        else
        {
            std::string temp;
            while (int_part > 0)
            {
                temp += kDigits[int_part % base];
                int_part /= base;
            }
            std::reverse(temp.begin(), temp.end());
            result = temp;
        }

        // Преобразование дробной части
        if (precision > 0 && frac_part > 0)
        {
            result += ".";
            for (int i = 0; i < precision; i++)
            {
                frac_part *= base;
                int digit = static_cast<int>(frac_part);
                result += kDigits[digit];
                frac_part -= digit;
            }
        }

        if (negative)
        {
            result = "-" + result;
        }

        return result;
    }

    // Вспомогательная функция: преобразование из p-ичной системы в double
    inline double TpNumber::BaseToDouble(const std::string& str, int base)
    {
        double result = 0.0;
        bool negative = false;
        size_t start = 0;

        if (!str.empty() && str[0] == '-')
        {
            negative = true;
            start = 1;
        }

        // Найти точку
        size_t dot_pos = str.find('.');
        if (dot_pos == std::string::npos)
        {
            dot_pos = str.length();
        }

        // Преобразование целой части
        for (size_t i = start; i < dot_pos; i++)
        {
            char c = str[i];
            int digit;
            if (c >= '0' && c <= '9')
            {
                digit = c - '0';
            }
            else if (c >= 'A' && c <= 'F')
            {
                digit = c - 'A' + 10;
            }
            else if (c >= 'a' && c <= 'f')
            {
                digit = c - 'a' + 10;
            }
            else
            {
                throw std::invalid_argument("Invalid character in number string");
            }
            result = result * base + digit;
        }

        // Преобразование дробной части
        if (dot_pos < str.length() - 1)
        {
            double fraction = 0.0;
            double divisor = base;
            for (size_t i = dot_pos + 1; i < str.length(); i++)
            {
                char c = str[i];
                int digit;
                if (c >= '0' && c <= '9')
                {
                    digit = c - '0';
                }
                else if (c >= 'A' && c <= 'F')
                {
                    digit = c - 'A' + 10;
                }
                else if (c >= 'a' && c <= 'f')
                {
                    digit = c - 'a' + 10;
                }
                else
                {
                    throw std::invalid_argument("Invalid character in number string");
                }
                fraction += digit / divisor;
                divisor *= base;
            }
            result += fraction;
        }

        if (negative)
        {
            result = -result;
        }

        return result;
    }
} // namespace uni_stp::lab05

#endif  // UNI_STP_LAB05_TP_NUMBER_H_