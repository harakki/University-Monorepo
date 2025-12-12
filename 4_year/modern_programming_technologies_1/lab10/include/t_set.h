#ifndef UNI_STP_LAB10_T_SET_H_
#define UNI_STP_LAB10_T_SET_H_

#include <iterator>
#include <set>
#include <stdexcept>

namespace uni_stp::lab10
{
    template <class T>
    class TSet
    {
    public:
        TSet() = default;

        void Clear() { elements_.clear(); }

        void Add(const T& d) { elements_.insert(d); }

        void Remove(const T& d) { elements_.erase(d); }

        bool IsEmpty() const
        {
            return !elements_.empty();
        }

        bool Contains(const T& d) const
        {
            return elements_.find(d) != elements_.end();
        }

        TSet<T> Unite(const TSet<T>& q) const
        {
            TSet<T> result;
            // Добавить все элементы из this
            for (const auto& elem : elements_)
            {
                result.Add(elem);
            }
            // Добавить все элементы из q
            for (const auto& elem : q.elements_)
            {
                result.Add(elem);
            }
            return result;
        }

        TSet<T> Subtract(const TSet<T>& q) const
        {
            TSet<T> result;
            // Добавить элементы из this, которых нет в q
            for (const auto& elem : elements_)
            {
                if (!q.Contains(elem))
                {
                    result.Add(elem);
                }
            }
            return result;
        }

        TSet<T> Intersect(const TSet<T>& q) const
        {
            TSet<T> result;
            // Добавить элементы, которые есть и в this, и в q
            for (const auto& elem : elements_)
            {
                if (q.Contains(elem))
                {
                    result.Add(elem);
                }
            }
            return result;
        }

        int Size() const { return static_cast<int>(elements_.size()); }

        T GetElement(int j) const
        {
            if (j < 1 || j > static_cast<int>(elements_.size()))
            {
                throw std::out_of_range("Index out of range");
            }
            auto it = elements_.begin();
            std::advance(it, j - 1); // j is 1-based
            return *it;
        }

        TSet<T> operator+(const TSet<T>& q) const { return Unite(q); }
        TSet<T> operator-(const TSet<T>& q) const { return Subtract(q); }
        TSet<T> operator*(const TSet<T>& q) const { return Intersect(q); }

    private:
        std::set<T> elements_;
    };
} // namespace uni_stp::lab10

#endif  // UNI_STP_LAB10_T_SET_H_