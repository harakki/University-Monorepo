-- Часть 1. Функции

-- 1. Создайте функцию author_name для формирования имени автора.
-- Функция принимает три параметра (фамилия, имя, отчество) и возвращает строку
-- с фамилией и инициалами. Используйте эту функцию в представлении authors_v.

CREATE OR REPLACE FUNCTION author_name(p_last_name TEXT, p_first_name TEXT, p_middle_name TEXT,
                                       OUT full_name TEXT)
RETURN CONCAT_WS(' ', p_last_name, p_first_name, p_middle_name);

CREATE OR REPLACE VIEW authors_v AS
SELECT author_id, author_name(last_name, first_name, middle_name) AS display_name
FROM authors;

CREATE OR REPLACE FUNCTION author_name(p_last_name TEXT, p_first_name TEXT, p_middle_name TEXT,
                                       OUT full_name TEXT)
RETURN CONCAT(
        p_last_name,
    -- Имя
        CASE
            WHEN p_first_name IS NOT NULL AND p_first_name <> ''
                THEN CONCAT(' ', LEFT(p_first_name, 1), '.')
            ELSE ''
            END,
    -- Отчество
        CASE
            WHEN p_middle_name IS NOT NULL AND p_middle_name <> ''
                THEN CONCAT(' ', LEFT(p_middle_name, 1), '.')
            ELSE ''
            END
       );

-- 2. Создайте функцию book_name для формирования названия книги.
-- Функция принимает два параметра (идентификатор книги и заголовок) и
-- возвращает строку, составленную из заголовка и списка авторов в порядке
-- seq_num. Имя каждого автора формируется функцией author_name. Используйте эту
-- функцию в представлении catalog_v. Проверьте изменения в приложении.

CREATE OR REPLACE FUNCTION book_name(book_id_input INT, title_input TEXT, OUT full_book_name TEXT)
RETURN CONCAT(title_input, '. ',
              (SELECT STRING_AGG(author_name(a.last_name, a.first_name, a.middle_name), ', ' ORDER BY asp.seq_num)
               FROM authorship AS asp
                        JOIN authors AS a ON asp.author_id = a.author_id
               WHERE asp.book_id = book_id_input)
       );

CREATE OR REPLACE VIEW catalog_v AS
SELECT book_id, book_name(book_id, title) AS display_name
FROM books;

-- Часть 2. Процедуры

-- 1. В таблице authors имена, фамилии и отчества авторов по смыслу должны быть
-- уникальны, но это условие никак не проверяется. Напишите процедуру, удаляющую
-- возможные дубликаты авторов.

CREATE OR REPLACE PROCEDURE remove_duplicate_authors()
BEGIN
    ATOMIC
    DELETE
    FROM authors a1
    WHERE a1.author_id > (SELECT MIN(a2.author_id)
                          FROM authors AS a2
                          WHERE a2.last_name = a1.last_name
                            AND a2.first_name = a1.first_name
                            AND a2.middle_name IS NOT DISTINCT FROM a1.middle_name);
END;

CALL remove_duplicate_authors();

-- 2. Чтобы необходимость в подобной процедуре не возникала, создайте
-- ограничение целостности, которое не позволит появляться дубликатам в будущем.

CREATE UNIQUE INDEX idx_authors_unique_full_name
    ON authors (last_name, first_name, COALESCE(middle_name, ''));

-- Практика+

-- 1. Проверьте, получится ли создать в одной и той же схеме и имеющие одно и то
-- же имя:
--  а) процедуру с одним входным параметром;
--  б) функцию с одним входным параметром того же типа, возвращающую некоторое
--     значение;
--  в) процедуру с одним входным и одним выходным параметром.

CREATE SCHEMA practice_plus;

CREATE OR REPLACE PROCEDURE practice_plus.overload_test(p_param INTEGER)
    LANGUAGE plpgsql AS
$$
BEGIN
    -- Пустое тело
END;
$$;

CREATE OR REPLACE FUNCTION practice_plus.overload_test(p_param INTEGER)
    RETURNS INTEGER
RETURN p_param; -- При создании выдает ошибку "ERROR: cannot change routine kind. "overload_test" is a procedure."

CREATE OR REPLACE PROCEDURE overload_test(IN p_in INTEGER, OUT p_out INTEGER)
    LANGUAGE plpgsql AS
$$
BEGIN
    p_out := p_in;
END;
$$;
-- При создании выдает ошибку "ERROR: cannot change routine kind.
-- "overload_test" is a function."

-- 2. В таблице хранятся вещественные числа (например, результаты каких-либо
-- измерений). Напишите процедуру нормализации данных, которая умножает все
-- числа на определенный коэффициент так, чтобы все значения попали в интервал
-- от -1 до 1. Процедура должна возвращать выбранный коэффициент. В качестве
-- коэффициента возьмите максимальное абсолютное значение из таблицы.

CREATE TABLE practice_plus.measurements
(
    id    SERIAL PRIMARY KEY,
    value REAL NOT NULL
);

INSERT INTO practice_plus.measurements(value)
VALUES (25.0),
       (-100.0),
       (15.5),
       (-5.0),
       (0.0);

CREATE OR REPLACE PROCEDURE practice_plus.normalize_measurements(OUT p_coefficient REAL)
    LANGUAGE plpgsql
AS
$$
BEGIN
    SELECT CASE
               WHEN MAX(ABS(value)) IS NULL OR MAX(ABS(value)) = 0 THEN 1.0
               ELSE 1.0 / MAX(ABS(value))
               END
    INTO p_coefficient
    FROM practice_plus.measurements;
    DROP TABLE IF EXISTS practice_plus.measurements_normalized;
    CREATE TABLE practice_plus.measurements_normalized AS
    SELECT id, value * p_coefficient AS value
    FROM practice_plus.measurements;
END;
$$;

DO
$$
    DECLARE
        calculated_coefficient REAL;
    BEGIN
        CALL practice_plus.normalize_measurements(calculated_coefficient);
        RAISE NOTICE '%', calculated_coefficient;
    END;
$$;

-- Часть 3. Составные типы

-- 1. Создайте функцию onhand_qty для подсчета имеющихся в наличии книг. Функция
-- принимает параметр составного типа books и возвращает целое число.
-- Используйте эту функцию в представлении catalog_v в качестве "вычисляемого
-- поля". Проверьте, что приложение отображает количество книг.

CREATE OR REPLACE FUNCTION onhand_qty(p_book books)
    RETURNS INTEGER
    LANGUAGE sql
    STABLE -- Читает данные из БД, не изменяет их
BEGIN
    ATOMIC
    SELECT COALESCE(SUM(qty_change), 0)::INTEGER
    FROM operations
    WHERE book_id = p_book.book_id;
END;

CREATE OR REPLACE VIEW catalog_v AS
SELECT book_id, book_name(book_id, title) AS display_name, onhand_qty(books)
FROM books;

-- 2. Создайте табличную функцию get_catalog для поиска книг. Функция принимает
-- значения полей формы поиска ("имя автора", "название книги", "есть на 
-- складе") и возвращает подходящие книги в формате catalog_v.
--
-- Уточнения: Расширьте представление catalog_v, добавив в него дополнительные 
-- поля: заголовок книги и полный список авторов. Проверьте, что корректно 
-- обрабатываются пустые поля на форме (когда клиент вызывает функцию
-- get_catalog, передавая пустые строки или неопределенные значения).

CREATE OR REPLACE VIEW catalog_v AS
SELECT b.book_id,
       book_name(b.book_id, b.title)  AS display_name,
       onhand_qty(b)                  AS onhand_qty,
       b.title,
       (SELECT STRING_AGG(CONCAT_WS(' ', a.last_name, a.first_name, a.middle_name), ', ')
        FROM authorship AS au
                 JOIN authors AS a ON au.author_id = a.author_id
        WHERE au.book_id = b.book_id) AS authors_full
FROM books b;


CREATE OR REPLACE FUNCTION get_catalog(p_author_name TEXT, p_book_title TEXT, p_in_stock BOOLEAN)
    RETURNS TABLE
            (
                book_id      INT,
                display_name TEXT,
                onhand_qty   INT
            )
    LANGUAGE plpgsql
    STABLE
AS
$$
BEGIN
    RETURN QUERY
        SELECT cv.book_id,
               cv.display_name,
               cv.onhand_qty
        FROM catalog_v AS cv
        WHERE
          -- Фильтр по автору.
          -- Если p_author_name пустое, условие (TRUE OR ...) всегда истинно.
          -- Если не пустое, то происходит поиск по подстроке в поле authors_full.
            ((p_author_name IS NULL OR p_author_name = '') OR
             cv.authors_full ILIKE '%' || p_author_name || '%')
          AND
          -- Фильтр по названию.
            ((p_book_title IS NULL OR p_book_title = '') OR
             cv.title ILIKE '%' || p_book_title || '%')
          AND
          -- 3. Фильтр по наличию.
          -- Если p_in_stock NOT TRUE (FALSE/NULL), условие истинно.
          -- Если p_in_stock = TRUE - проверяется наличие на складе.
            (p_in_stock IS NOT TRUE OR cv.onhand_qty > 0);
END;
$$;

SELECT *
FROM get_catalog(NULL, NULL, NULL);
SELECT *
FROM get_catalog('Пушкин', NULL, NULL);
SELECT *
FROM get_catalog(NULL, 'быть богом', NULL);
SELECT *
FROM get_catalog(NULL, NULL, TRUE);
