-- Часть 1. PL/pqSQL. Обзор и конструкции языка

-- 1. Измените функцию book_name так, чтобы длина возвращаемого значения не
-- превышала 45 символов. Если название книги при этом обрезается, оно должно
-- завершаться на троеточие. Проверьте реализацию в SQL и в приложении; при
-- необходимости добавьте книгу с длинными названиями.

CREATE OR REPLACE FUNCTION shorten_text(p_text TEXT)
    RETURNS TEXT
    IMMUTABLE
    LANGUAGE plpgsql
AS
$$
DECLARE -- Переменные
    v_max_len  CONSTANT INT  := 45;
    v_ellipsis CONSTANT TEXT := '...';
    v_cut_len           INT;
    v_result            TEXT;
BEGIN
    -- Если длина текста < 45 - выход
    IF length(p_text) <= v_max_len THEN
        RETURN p_text;
    END IF;
    -- Нужная длина, чтобы поместилось многоточие
    v_cut_len := v_max_len - length(v_ellipsis);
    -- Подстрока нужной длины
    v_result := left(p_text, v_cut_len);
    -- Укорачивание по словам
    -- Если след. символ не пробел и посл. символ результ. не пробел, значит
    -- разрезали слово.
    -- Необх. найти посл. пробел и обрезать на нем.
    IF substring(p_text, v_cut_len + 1, 1) != ' ' AND position(' ' in v_result) > 0 THEN
        -- Обрезка до последнего пробела
        v_result := substring(v_result from 1 for (length(v_result) - position(' ' in reverse(v_result))));
        -- Удаление висящего пробела
        v_result := rtrim(v_result);
    END IF;
    -- Возврат результата с многоточием
    RETURN v_result || v_ellipsis;
END;
$$;

-- 2. Снова измените функцию book_name так, чтобы избыточно длинное название
-- обрезалось по границе целого слова (укорочение по словам). Проверьте реализацию.

CREATE OR REPLACE FUNCTION book_name(book_id_input INT, title_input TEXT, OUT full_book_name TEXT)
    RETURNS TEXT
    IMMUTABLE
    LANGUAGE plpgsql
AS
$$
DECLARE
    v_full_string TEXT;
BEGIN
    -- Полное название с авторами
    SELECT CONCAT(title_input, '. ',
                  STRING_AGG(author_name(a.last_name, a.first_name, a.middle_name), ', ' ORDER BY asp.seq_num))
    INTO v_full_string
    FROM authorship AS asp
             JOIN authors AS a ON asp.author_id = a.author_id
    WHERE asp.book_id = book_id_input;
    -- Укорачивание
    full_book_name := shorten_text(v_full_string);
END;
$$;

-- Часть 2. PL/pqSQL. Выполнение запросов

-- 1. Напишите функцию add_author для добавления новых авторов. Функция должна
-- принимать три параметра (фамилия, имя, отчество) и возвращать идентификатор
-- нового автора. Проверьте, что приложение позволяет добавлять авторов.

CREATE OR REPLACE FUNCTION add_author(last_name TEXT, first_name TEXT, middle_name TEXT)
    RETURNS INTEGER
    VOLATILE
    LANGUAGE plpgsql
AS
$$
DECLARE
    v_new_id INTEGER;
BEGIN
    INSERT INTO authors (last_name, first_name, middle_name)
    VALUES (last_name, first_name, middle_name)
    RETURNING author_id INTO v_new_id;
    RETURN v_new_id;
END;
$$;

-- 2. Напишите функцию buy_book для покупки книги. Функция принимает
-- идентификатор книги и уменьшает количество таких книг на складе на единицу.
-- Возвращаемое значение отсутствует. Проверьте, что в «Магазине» появилась
-- возможность покупки книг.

CREATE OR REPLACE FUNCTION buy_book(book_id INTEGER)
    RETURNS VOID
    VOLATILE
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO operations (book_id, qty_change)
    VALUES (book_id, -1);
END;
$$;
