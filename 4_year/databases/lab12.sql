-- Часть 1. PL/pqSQL. Курсоры

-- 1. Измените функцию book_name: если у книги больше двух авторов, то в
-- названии должны указываться первые два с добавлением «и др.» в конце.
-- Проверьте работу функции в SQL и в приложении.

CREATE OR REPLACE FUNCTION book_name(book_id_input INT, title_input TEXT)
    RETURNS TEXT
    STABLE
    LANGUAGE plpgsql
AS
$$
DECLARE
    v_author_name TEXT;
    v_result      TEXT := title_input || '. ';
    v_counter     INT  := 0;
    cur_authors CURSOR FOR (SELECT author_name(a.last_name, a.first_name, a.middle_name)
                            FROM authorship asp
                                     JOIN authors a ON asp.author_id = a.author_id
                            WHERE asp.book_id = book_id_input
                            ORDER BY asp.seq_num);
BEGIN
    -- Открытие курсора
    OPEN cur_authors;

    LOOP
        -- Чтение следующей строки
        FETCH cur_authors INTO v_author_name;
        -- ЕСЛИ строк больше нет, выходим
        EXIT WHEN NOT FOUND;

        v_counter := v_counter + 1;

        -- Формирование строки
        IF v_counter <= 2 THEN
            IF v_counter > 1 THEN
                v_result := v_result || ', ';
            END IF;
            v_result := v_result || v_author_name;
        ELSE
            -- Если это 3+ автор - добавить "и др." и выйти
            v_result := v_result || ' и др.';
            EXIT; -- Прерывание цикла
        END IF;
    END LOOP;

    -- Закрыть курсор
    CLOSE cur_authors;
    RETURN v_result;
END;
$$;

SELECT book_name(6, 'Хрестоматия'); -- OUT: "Хрестоматия. Пушкин А. С., Толстой Л. Н. и др."

-- 2. Попробуйте написать функцию book_name на SQL. Какой вариант
-- нравится больше — PL/pgSQL или SQL?

CREATE OR REPLACE FUNCTION book_name_sql(book_id_input INT, title_input TEXT)
    RETURNS TEXT
    STABLE
    LANGUAGE sql
AS
$$
SELECT title_input || '. ' ||
       CASE
           -- Если авторов > 2
           WHEN count(*) > 2 THEN
               -- Соединить первых двух
               (SELECT STRING_AGG(author_name(a.last_name, a.first_name, a.middle_name), ', ' ORDER BY asp.seq_num)
                FROM authorship asp
                         JOIN authors a ON asp.author_id = a.author_id
                WHERE asp.book_id = book_id_input
                LIMIT 2) || ' и др.'
           ELSE
               -- Иначе вывести всех
               STRING_AGG(author_name(a.last_name, a.first_name, a.middle_name), ', ' ORDER BY asp.seq_num)
           END
FROM authorship asp
         JOIN authors a ON asp.author_id = a.author_id
WHERE asp.book_id = book_id_input;
$$;

-- Часть 2. PL/pgSQL. Динамические команды

-- 1. Измените функцию get_catalog так, чтобы запрос к представлению
-- catalog_v формировался динамически и содержал условия только на те поля,
-- которые заполнены на форме поиска в «Магазине». Убедитесь, что реализация
-- не допускает возможности внедрения SQL-кода. Проверьте работу функции в
-- приложении.

DROP FUNCTION get_catalog(TEXT, TEXT, BOOLEAN);
CREATE OR REPLACE FUNCTION get_catalog(p_author_name TEXT, p_book_title TEXT, p_in_stock BOOLEAN)
    RETURNS TABLE
            (
                book_id      INT,
                display_name TEXT,
                onhand_qty   INT
            )
    STABLE
    LANGUAGE plpgsql
AS
$$
DECLARE
    -- База запроса (1=1 - для добавления условий через AND)
    v_query TEXT := 'SELECT book_id, display_name, onhand_qty FROM catalog_v WHERE 1=1';
BEGIN
    -- Фильтр по автору
    IF p_author_name IS NOT NULL AND p_author_name != '' THEN
        -- %L экранирует значение И ILIKE требует % внутри строки
        v_query := v_query || FORMAT(' AND authors_full ILIKE %L', '%' || p_author_name || '%');
    END IF;
    -- Фильтр по названию
    IF p_book_title IS NOT NULL AND p_book_title != '' THEN
        v_query := v_query || FORMAT(' AND title ILIKE %L', '%' || p_book_title || '%');
    END IF;
    -- Фильтр по наличию
    IF p_in_stock IS TRUE THEN
        v_query := v_query || ' AND onhand_qty > 0';
    END IF;

    -- ОТЛАДКА: итоговый запрос
    RAISE NOTICE 'Executing query: %', v_query;

    RETURN QUERY EXECUTE v_query;
END;
$$;

SELECT *
FROM get_catalog(NULL, 'Война'' и мир', NULL);
-- Ошибки синтаксиса нет

-- Часть 3. PL/pqSQL. Массивы

-- 1. Создайте функцию add_book для добавления новой книги. Функция должна
-- принимать два параметра - название книги и массив идентификаторов авторов
-- - и возвращать идентификатор новой книги. Проверьте, что в приложении
-- появилась возможность добавлять книги.


CREATE OR REPLACE FUNCTION add_book(title TEXT, authors INTEGER[])
    RETURNS INTEGER
    VOLATILE
    LANGUAGE plpgsql
AS
$$
DECLARE
    v_book_id   INTEGER;
    v_author_id INTEGER;
    v_seq_num   INTEGER := 1;
BEGIN
    -- Вставить книгу и получить её ID
    INSERT INTO books (title) VALUES (title) RETURNING book_id INTO v_book_id;

    -- Проход по массиву авторов
    FOREACH v_author_id IN ARRAY authors
        LOOP
            -- Добавить связь автора и книги
            INSERT INTO authorship (book_id, author_id, seq_num) VALUES (v_book_id, v_author_id, v_seq_num);
            v_seq_num := v_seq_num + 1;
        END LOOP;

    RETURN v_book_id;
END;
$$;

-- Практика+

-- 1. Реализуйте функцию map, принимающую два параметра: массив вещественных
-- чисел и название вспомогательной функции, принимающей один параметр
-- вещественного типа. Функция должна возвращать исходный массив, в котором
-- к каждому элементу применена вспомогательная функция.

-- 2. Реализуйте функцию reduce, принимающую два параметра: массив вещественных
-- чисел и название вспомогательной функции, принимающей два параметра
-- вещественного типа. Функция должна возвращать вещественное число, полученное
-- последовательной сверткой массива слева направо.

-- 3. Сделайте функции map и reduce полиморфными.
