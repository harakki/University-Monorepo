#ifndef UNI_STP_LAB09_T_MEMBER_H_
#define UNI_STP_LAB09_T_MEMBER_H_

#include <cmath>
#include <sstream>
#include <string>

namespace uni_stp::lab09
{
    // Одночлен
    class TMember
    {
    public:
        explicit TMember(int coeff = 0, int degree = 0);

        int GetCoeff() const;

        void SetCoeff(int coeff);

        int GetDegree() const;

        void SetDegree(int degree);

        bool Equals(const TMember& other) const;

        TMember Differentiate() const;

        double Evaluate(double x) const;

        std::string ToString() const;

        bool operator<(const TMember& other) const;

    private:
        int coeff_; // Коэффициент
        int degree_; // Степень
    };

    // Конструктор
    inline TMember::TMember(int coeff, int degree)
        : coeff_(coeff), degree_(degree)
    {
    }

    // Читать коэффициент
    inline int TMember::GetCoeff() const { return coeff_; }

    // Писать коэффициент
    inline void TMember::SetCoeff(int coeff) { coeff_ = coeff; }

    // Читать степень
    inline int TMember::GetDegree() const { return degree_; }

    // Писать степень
    inline void TMember::SetDegree(int degree) { degree_ = degree; }

    // Равно
    inline bool TMember::Equals(const TMember& other) const
    {
        return coeff_ == other.coeff_ && degree_ == other.degree_;
    }

    // Дифференцировать
    inline TMember TMember::Differentiate() const
    {
        if (degree_ == 0)
        {
            return TMember(0, 0);
        }
        return TMember(coeff_ * degree_, degree_ - 1);
    }

    // Вычислить
    inline double TMember::Evaluate(double x) const
    {
        return coeff_ * std::pow(x, degree_);
    }

    // Одночлен в строку
    inline std::string TMember::ToString() const
    {
        std::stringstream ss;

        if (coeff_ == 0)
        {
            return "0";
        }

        if (degree_ == 0)
        {
            ss << coeff_;
        }
        else if (degree_ == 1)
        {
            if (coeff_ == 1)
            {
                ss << "x";
            }
            else if (coeff_ == -1)
            {
                ss << "-x";
            }
            else
            {
                ss << coeff_ << "x";
            }
        }
        else
        {
            if (coeff_ == 1)
            {
                ss << "x^" << degree_;
            }
            else if (coeff_ == -1)
            {
                ss << "-x^" << degree_;
            }
            else
            {
                ss << coeff_ << "x^" << degree_;
            }
        }

        return ss.str();
    }

    // Оператор сравнения
    inline bool TMember::operator<(const TMember& other) const
    {
        return degree_ < other.degree_;
    }
} // namespace uni_stp::lab09

#endif  // UNI_STP_LAB09_T_MEMBER_H_