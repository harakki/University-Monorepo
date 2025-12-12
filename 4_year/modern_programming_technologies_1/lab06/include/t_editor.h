#ifndef UNI_STP_LAB06_T_EDITOR_H_
#define UNI_STP_LAB06_T_EDITOR_H_

#include <algorithm>
#include <string>

namespace uni_stp::lab06
{
    constexpr char kDecimalSeparator[] = ",";
    constexpr char kImaginarySeparator[] = "+i*";
    constexpr char kZeroString[] = "0,+i*0,";

    enum class EditCommand
    {
        kAddDigit0 = 0,
        kAddDigit1 = 1,
        kAddDigit2 = 2,
        kAddDigit3 = 3,
        kAddDigit4 = 4,
        kAddDigit5 = 5,
        kAddDigit6 = 6,
        kAddDigit7 = 7,
        kAddDigit8 = 8,
        kAddDigit9 = 9,
        kAddZero = 10,
        kAddSign = 11,
        kAddDecimalSeparator = 12,
        kAddImaginarySeparator = 13,
        kBackspace = 14,
        kClear = 15
    };

    class TEditor
    {
    public:
        TEditor();

        std::string AddSign();

        std::string AddDigit(int digit);

        std::string AddZero();

        std::string Backspace();

        std::string Clear();

        std::string Edit(int command);

        std::string GetString() const;

        void SetString(const std::string& s);

        std::string AddDecimalSeparator();

        std::string AddImaginarySeparator();

    private:
        std::string str_; // Строковое представление комплексного числа

        bool IsNumberZero() const;
    };

    // Конструктор
    inline TEditor::TEditor() : str_(kZeroString)
    {
    }

    // Проверка на ноль
    inline bool TEditor::IsNumberZero() const { return str_ == kZeroString; }

    // Добавление знака
    inline std::string TEditor::AddSign()
    {
        // Найти позицию разделителя мнимой части
        size_t imag_pos = str_.find(kImaginarySeparator);

        if (imag_pos == std::string::npos)
        {
            // Разделитель еще не добавлен, работа с действительной частью
            if (str_[0] == '-')
            {
                str_ = str_.substr(1);
            }
            else
            {
                str_ = "-" + str_;
            }
        }
        else
        {
            // Разделитель есть, проверка последней измененной части
            std::string after_imag =
                str_.substr(imag_pos + std::string(kImaginarySeparator).length());
            if (after_imag == "0," || after_imag == "0")
            {
                // Работа с действительной частью
                if (str_[0] == '-')
                {
                    str_ = str_.substr(1);
                }
                else
                {
                    str_ = "-" + str_;
                }
            }
            else
            {
                // Работа с мнимой частью
                size_t sign_pos = imag_pos + std::string(kImaginarySeparator).length();
                if (sign_pos < str_.length() && str_[sign_pos] == '-')
                {
                    str_.erase(sign_pos, 1);
                }
                else
                {
                    str_.insert(sign_pos, "-");
                }
            }
        }

        return str_;
    }

    // Добавление цифры
    inline std::string TEditor::AddDigit(int digit)
    {
        if (digit < 0 || digit > 9)
        {
            return str_;
        }

        char digit_char = '0' + digit;

        // Если строка - ноль, заменяем его на цифру
        if (IsNumberZero())
        {
            str_ = std::string(1, digit_char) + "," + kImaginarySeparator + "0,";
            return str_;
        }

        // Найти позицию разделителя мнимой части
        size_t imag_pos = str_.find(kImaginarySeparator);

        // Проверка, находится ли мнимая часть в начальном состоянии "0,"
        bool imag_is_zero = false;
        if (imag_pos != std::string::npos)
        {
            std::string imag_part = str_.substr(
                imag_pos + std::string(kImaginarySeparator).length());
            imag_is_zero = (imag_part == "0," || imag_part == "0");
        }

        if (imag_pos == std::string::npos || imag_is_zero)
        {
            // Добавление к действительной части
            // Нахождение первой запятой, конца действительной части
            size_t first_comma = str_.find(',');
            if (first_comma != std::string::npos && first_comma < imag_pos)
            {
                // Вставляем перед первой запятой
                str_.insert(first_comma, 1, digit_char);
            }
        }
        else
        {
            // Добавить к мнимой части
            if (str_.back() == ',')
            {
                str_.insert(str_.length() - 1, 1, digit_char);
            }
            else
            {
                str_ += digit_char;
            }
        }

        return str_;
    }

    // Добавление нуля
    inline std::string TEditor::AddZero() { return AddDigit(0); }

    // Стирание символа
    inline std::string TEditor::Backspace()
    {
        if (str_.length() > std::string(kZeroString).length())
        {
            // Удаление последнего символа, но не финальной запятой
            if (str_.back() == ',')
            {
                // Проверка, что это не единственная запятая в конце
                if (str_.length() > 1 && str_[str_.length() - 2] != '*')
                {
                    // Удаление символа перед запятой
                    str_.erase(str_.length() - 2, 1);
                }
            }
            else
            {
                str_.pop_back();
            }
        }

        // Если строка стала пустой или некорректной - сброс в ноль
        if (str_.empty() || str_ == "," || str_ == kImaginarySeparator ||
            str_.length() < 2)
        {
            str_ = kZeroString;
        }

        return str_;
    }

    // Очистить
    inline std::string TEditor::Clear()
    {
        str_ = kZeroString;
        return str_;
    }

    // Добавление разделителя десятичной части
    inline std::string TEditor::AddDecimalSeparator()
    {
        // Проверка, не добавлена ли уже запятая в текущей части
        size_t imag_pos = str_.find(kImaginarySeparator);

        if (imag_pos == std::string::npos ||
            imag_pos == str_.length() - std::string(kImaginarySeparator).length())
        {
            // Работа с действительной частью
            size_t comma_pos = str_.find(',');
            if (comma_pos == std::string::npos || comma_pos >= imag_pos)
            {
                str_ += kDecimalSeparator;
            }
        }
        else
        {
            // Работа с мнимой частью
            size_t last_comma_pos = str_.rfind(',');
            if (last_comma_pos <= imag_pos + std::string(kImaginarySeparator).
                length())
            {
                str_ += kDecimalSeparator;
            }
        }

        return str_;
    }

    // Добавление разделителя мнимой части
    inline std::string TEditor::AddImaginarySeparator()
    {
        // Добавление разделителя мнимой части, если его еще нет
        if (str_.find(kImaginarySeparator) == std::string::npos)
        {
            // Есть ли запятая в действительной части?
            if (str_.find(',') == std::string::npos)
            {
                str_ += ",";
            }
            str_ += kImaginarySeparator;
        }

        return str_;
    }

    // Редактировать (выполнить команду)
    inline std::string TEditor::Edit(int command)
    {
        if (command >= static_cast<int>(EditCommand::kAddDigit0) &&
            command <= static_cast<int>(EditCommand::kAddDigit9))
        {
            return AddDigit(command);
        }

        switch (static_cast<EditCommand>(command))
        {
        case EditCommand::kAddZero:
            return AddZero();
        case EditCommand::kAddSign:
            return AddSign();
        case EditCommand::kAddDecimalSeparator:
            return AddDecimalSeparator();
        case EditCommand::kAddImaginarySeparator:
            return AddImaginarySeparator();
        case EditCommand::kBackspace:
            return Backspace();
        case EditCommand::kClear:
            return Clear();
        default:
            return str_;
        }
    }

    // Чтение строки
    inline std::string TEditor::GetString() const { return str_; }

    // Запись строки
    inline void TEditor::SetString(const std::string& s) { str_ = s; }
}

#endif  // UNI_STP_LAB06_T_EDITOR_H_