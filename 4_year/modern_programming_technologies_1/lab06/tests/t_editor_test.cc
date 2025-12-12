#include "t_editor.h"

#include <gtest/gtest.h>

namespace uni_stp::lab06
{
    namespace
    {
        TEST(TEditorTest, Constructor)
        {
            TEditor editor;
            EXPECT_EQ(editor.GetString(), "0,+i*0,");
        }

        TEST(TEditorTest, AddDigit)
        {
            TEditor editor;
            editor.AddDigit(5);
            EXPECT_EQ(editor.GetString(), "5,+i*0,");
            editor.AddDigit(3);
            EXPECT_EQ(editor.GetString(), "53,+i*0,");
        }

        TEST(TEditorTest, AddZero)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddZero();
            EXPECT_EQ(editor.GetString(), "50,+i*0,");
        }

        TEST(TEditorTest, AddSign)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddSign();
            EXPECT_EQ(editor.GetString(), "-5,+i*0,");
            editor.AddSign();
            EXPECT_EQ(editor.GetString(), "5,+i*0,");
        }

        TEST(TEditorTest, AddDecimalSeparator)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddDecimalSeparator();
            EXPECT_EQ(editor.GetString(), "5,+i*0,");
        }

        TEST(TEditorTest, AddImaginarySeparator)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddImaginarySeparator();
            std::string result = editor.GetString();
            EXPECT_TRUE(result.find("+i*") != std::string::npos);
        }

        TEST(TEditorTest, Backspace)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddDigit(3);
            std::string before = editor.GetString();
            editor.Backspace();
            std::string after = editor.GetString();
            // Backspace should remove a character
            EXPECT_LT(after.length(), before.length());
        }

        TEST(TEditorTest, Clear)
        {
            TEditor editor;
            editor.AddDigit(5);
            editor.AddDigit(3);
            editor.Clear();
            EXPECT_EQ(editor.GetString(), "0,+i*0,");
        }

        TEST(TEditorTest, EditWithDigitCommand)
        {
            TEditor editor;
            editor.Edit(static_cast<int>(EditCommand::kAddDigit5));
            EXPECT_EQ(editor.GetString(), "5,+i*0,");
        }

        TEST(TEditorTest, EditWithZeroCommand)
        {
            TEditor editor;
            editor.Edit(static_cast<int>(EditCommand::kAddDigit1));
            editor.Edit(static_cast<int>(EditCommand::kAddZero));
            EXPECT_EQ(editor.GetString(), "10,+i*0,");
        }

        TEST(TEditorTest, EditWithSignCommand)
        {
            TEditor editor;
            editor.Edit(static_cast<int>(EditCommand::kAddDigit5));
            editor.Edit(static_cast<int>(EditCommand::kAddSign));
            EXPECT_EQ(editor.GetString(), "-5,+i*0,");
        }

        TEST(TEditorTest, EditWithBackspaceCommand)
        {
            TEditor editor;
            editor.Edit(static_cast<int>(EditCommand::kAddDigit5));
            editor.Edit(static_cast<int>(EditCommand::kAddDigit3));
            std::string before = editor.GetString();
            editor.Edit(static_cast<int>(EditCommand::kBackspace));
            std::string after = editor.GetString();
            // Backspace should remove a character
            EXPECT_LT(after.length(), before.length());
        }

        TEST(TEditorTest, EditWithClearCommand)
        {
            TEditor editor;
            editor.Edit(static_cast<int>(EditCommand::kAddDigit5));
            editor.Edit(static_cast<int>(EditCommand::kClear));
            EXPECT_EQ(editor.GetString(), "0,+i*0,");
        }

        TEST(TEditorTest, SetAndGetString)
        {
            TEditor editor;
            editor.SetString("123,+i*456,");
            EXPECT_EQ(editor.GetString(), "123,+i*456,");
        }

        TEST(TEditorTest, ComplexNumberEditing)
        {
            TEditor editor;
            // Изменение действительной части
            editor.AddDigit(3);
            editor.AddDigit(1);
            editor.AddDigit(4);
            // Добавление разделителя мнимой части
            editor.AddImaginarySeparator();
            // Изменение мнимой части
            editor.AddDigit(2);
            editor.AddDigit(7);

            std::string result = editor.GetString();
            EXPECT_TRUE(result.find("314") != std::string::npos);
            EXPECT_TRUE(result.find("+i*") != std::string::npos);
            EXPECT_TRUE(result.find("27") != std::string::npos);
        }

        TEST(TEditorTest, InvalidDigit)
        {
            TEditor editor;
            std::string before = editor.GetString();
            editor.AddDigit(15); // Недопустимая цифра
            EXPECT_EQ(editor.GetString(), before);

            editor.AddDigit(-1); // Отрицательная цифра
            EXPECT_EQ(editor.GetString(), before);
        }
    } // namespace
} // namespace uni_stp::lab06