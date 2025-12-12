#ifndef UNI_STP_LAB07_T_MEMORY_H_
#define UNI_STP_LAB07_T_MEMORY_H_

#include <string>

namespace uni_stp::lab07
{
    enum class MemoryState
    {
        kOff,
        kOn
    };

    template <class T>
    class TMemory
    {
    public:
        TMemory() : number_(T()), state_(MemoryState::kOff)
        {
        }

        void Store(const T& e)
        {
            number_ = e;
            state_ = MemoryState::kOn;
        }

        T Take() const { return number_; }

        void Add(const T& e)
        {
            number_ = number_ + e;
            state_ = MemoryState::kOn;
        }

        void Clear()
        {
            number_ = T();
            state_ = MemoryState::kOff;
        }

        std::string GetState() const
        {
            return (state_ == MemoryState::kOn) ? "On" : "Off";
        }

        T GetNumber() const { return number_; }

    private:
        T number_; // Хранимое число
        MemoryState state_; // Состояние памяти
    };
} // namespace uni_stp::lab07

#endif  // UNI_STP_LAB07_T_MEMORY_H_