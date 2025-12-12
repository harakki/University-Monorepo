#ifndef UNI_STP_LAB09_T_POLY_H_
#define UNI_STP_LAB09_T_POLY_H_

#include "t_member.h"

#include <algorithm>
#include <cmath>
#include <iterator>
#include <map>

namespace uni_stp::lab09
{
    // Полином
    class TPoly
    {
    public:
        explicit TPoly(int coeff = 0, int degree = 0);

        int Degree() const;

        int Coeff(int n) const;

        void Clear();

        TPoly Add(const TPoly& q) const;

        TPoly Multiply(const TPoly& q) const;

        TPoly Subtract(const TPoly& q) const;

        TPoly Negate() const;

        bool Equals(const TPoly& q) const;

        TPoly Differentiate() const;

        double Evaluate(double x) const;

        TMember GetMember(int i) const;

        int Size() const;

        TPoly operator+(const TPoly& q) const;
        TPoly operator-(const TPoly& q) const;
        TPoly operator*(const TPoly& q) const;
        bool operator==(const TPoly& q) const;

    private:
        std::map<int, int> members_; // степень -> коэффициент
    };

    // Конструктор
    inline TPoly::TPoly(int coeff, int degree)
    {
        if (coeff != 0)
        {
            members_[degree] = coeff;
        }
    }

    // Степень полинома
    inline int TPoly::Degree() const
    {
        if (members_.empty())
        {
            return 0;
        }
        return members_.rbegin()->first;
    }

    // Коэффициент при заданной степени
    inline int TPoly::Coeff(int n) const
    {
        auto it = members_.find(n);
        if (it != members_.end())
        {
            return it->second;
        }
        return 0;
    }

    // Очистить
    inline void TPoly::Clear() { members_.clear(); }

    // Сложить
    inline TPoly TPoly::Add(const TPoly& q) const
    {
        TPoly result;

        // Добавить все члены из this
        for (const auto& pair : members_)
        {
            result.members_[pair.first] = pair.second;
        }

        // Добавить все члены из q
        for (const auto& pair : q.members_)
        {
            result.members_[pair.first] += pair.second;
            if (result.members_[pair.first] == 0)
            {
                result.members_.erase(pair.first);
            }
        }

        return result;
    }

    // Умножить
    inline TPoly TPoly::Multiply(const TPoly& q) const
    {
        TPoly result;

        for (const auto& p1 : members_)
        {
            for (const auto& p2 : q.members_)
            {
                int new_degree = p1.first + p2.first;
                int new_coeff = p1.second * p2.second;
                result.members_[new_degree] += new_coeff;
                if (result.members_[new_degree] == 0)
                {
                    result.members_.erase(new_degree);
                }
            }
        }

        return result;
    }

    // Вычесть
    inline TPoly TPoly::Subtract(const TPoly& q) const { return Add(q.Negate()); }

    // Минус (унарный)
    inline TPoly TPoly::Negate() const
    {
        TPoly result;
        for (const auto& pair : members_)
        {
            result.members_[pair.first] = -pair.second;
        }
        return result;
    }

    // Равно
    inline bool TPoly::Equals(const TPoly& q) const
    {
        return members_ == q.members_;
    }

    // Дифференцировать
    inline TPoly TPoly::Differentiate() const
    {
        TPoly result;

        for (const auto& pair : members_)
        {
            if (pair.first > 0)
            {
                result.members_[pair.first - 1] = pair.second * pair.first;
            }
        }

        return result;
    }

    // Вычислить
    inline double TPoly::Evaluate(double x) const
    {
        double result = 0.0;

        for (const auto& pair : members_)
        {
            result += pair.second * std::pow(x, pair.first);
        }

        return result;
    }

    // Элемент (получить i-й одночлен)
    inline TMember TPoly::GetMember(int i) const
    {
        if (i < 0 || i >= static_cast<int>(members_.size()))
        {
            return TMember(0, 0);
        }

        auto it = members_.begin();
        std::advance(it, i);
        return TMember(it->second, it->first);
    }

    // Количество одночленов
    inline int TPoly::Size() const { return static_cast<int>(members_.size()); }

    // Операторы
    inline TPoly TPoly::operator+(const TPoly& q) const { return Add(q); }

    inline TPoly TPoly::operator-(const TPoly& q) const { return Subtract(q); }

    inline TPoly TPoly::operator*(const TPoly& q) const { return Multiply(q); }

    inline bool TPoly::operator==(const TPoly& q) const { return Equals(q); }
} // namespace uni_stp::lab09

#endif  // UNI_STP_LAB09_T_POLY_H_