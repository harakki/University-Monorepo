-- Часть 1. PL/pqSQL. Отладка

-- 1. Измените функцию get_catalog так, чтобы динамически формируемый текст
-- запроса записывался в журнал сообщений сервера. В приложении выполните
-- несколько раз поиск, заполняя разные поля, и убедитесь, что команды SQL
-- формируются правильно.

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

    -- ЛОГИРОВАНИЕ: итоговый запрос
    RAISE LOG 'DEBUG get_catalog query: %', v_query;

    -- ОТЛАДКА: итоговый запрос
    RAISE NOTICE 'Executing query: %', v_query;

    RETURN QUERY EXECUTE v_query;
END;
$$;

-- 2. Включите трассировку команд SQL на уровне сервера. Поработайте в
-- приложении и проверьте, какие команды попадают в журнал сообщений.
-- Выключите трассировку.

ALTER SYSTEM SET log_min_duration_statement = 0;
SELECT pg_reload_conf();

SELECT *
FROM get_catalog(NULL, 'Муму', NULL);

ALTER SYSTEM RESET log_min_duration_statement;
SELECT pg_reload_conf();

-- Часть 2. Управление доступом. Обзор

-- 1. Создайте две роли (пароль должен совпадать с именем): employee — сотрудник
-- магазина, buyer — покупатель. Убедитесь, что созданные роли могут
-- подключиться к базе данных.

CREATE ROLE employee LOGIN PASSWORD 'employee';
CREATE ROLE buyer LOGIN PASSWORD 'buyer';
\c bookstore employee
\c bookstore buyer

-- 2. Отзовите у роли public права выполнения всех функций и подключения к базе
-- данных.

REVOKE EXECUTE ON ALL FUNCTIONS IN SCHEMA public FROM public;
REVOKE CONNECT ON DATABASE bookstore FROM public;

-- 3. Разграничьте доступ таким образом, чтобы:
-- сотрудник мог только заказывать книги, а также добавлять авторов и книги,
-- покупатель мог только приобретать книги. Проверьте выполненные настройки в
-- приложении.

-- Разграничение доступа ко всем функциям
ALTER FUNCTION get_catalog(text,text,boolean) SECURITY DEFINER;
ALTER FUNCTION author_name(text,text,text) SECURITY DEFINER;
ALTER FUNCTION add_author(text,text,text) SECURITY DEFINER;
ALTER FUNCTION add_book(text,integer[]) SECURITY DEFINER;
ALTER FUNCTION book_name(integer,text) SECURITY DEFINER;
ALTER FUNCTION buy_book(integer) SECURITY DEFINER;

-- Покупатель может только покупать книги
GRANT CONNECT ON DATABASE bookstore TO buyer;
GRANT USAGE ON SCHEMA public TO buyer;
GRANT EXECUTE ON FUNCTION get_catalog(text,text,boolean) TO buyer;
GRANT SELECT ON catalog_v TO buyer;
GRANT EXECUTE ON FUNCTION book_name(integer,text) TO buyer;
GRANT EXECUTE ON FUNCTION buy_book(integer) TO buyer;

-- Сотрудник может только заказывать книги и добавлять авторов/книги
GRANT CONNECT ON DATABASE bookstore TO employee;
GRANT USAGE ON SCHEMA public TO employee;
GRANT EXECUTE ON FUNCTION get_catalog(text,text,boolean) TO employee;
GRANT SELECT, UPDATE (onhand_qty) ON catalog_v TO employee;
GRANT EXECUTE ON FUNCTION book_name(integer,text) TO employee;
GRANT SELECT ON authors_v TO employee;
GRANT EXECUTE ON FUNCTION author_name(text,text,text) TO employee;
GRANT EXECUTE ON FUNCTION add_author(text,text,text) TO employee;
GRANT SELECT, INSERT, UPDATE, DELETE ON authors TO employee;
GRANT EXECUTE ON FUNCTION add_book(text,integer[]) TO employee;
GRANT SELECT, INSERT, UPDATE, DELETE ON books TO employee;
GRANT SELECT, INSERT, UPDATE, DELETE ON authorship TO employee;
GRANT SELECT, INSERT, UPDATE ON operations TO employee;

-- Практика+

-- 1. Зарегистрируйте пользовательские роли alice и bob.

CREATE ROLE alice LOGIN PASSWORD 'alice';
CREATE ROLE bob LOGIN PASSWORD 'bob';

-- 2. Отредактируйте файл pg_hba.conf так, чтобы беспарольный вход был разрешён
-- лишь для пользователей postgres и student. Убедитесь, что доступ для alice и
-- bob запрещён.

SHOW hba_file; -- OUT: /etc/postgresql/16/main/pg_hba.conf
-- pg_hba.conf << local all postgres,student trust
-- pg_hba.conf << local all alice,bob peer
-- pg_ident.conf << stmap student alice
-- pg_ident.conf << stmap student bob

-- 3. Для пользователей alice и bob включите разрешение входа в сеанс, используя
-- метод peer. Проверьте невозможность входа в сеанс без создания отображения на
-- пользователя ОС. Для alice создайте такое отображение.

-- 4. Проверьте возможность использовать одно и то же отображение для разных
-- ролей.

SELECT pg_reload_conf();

-- Часть 3. Резервное копирование. Логическое резервирование

-- 1. Создайте резервную копию базы данных bookstore в формате custom, действуя
-- от лица сотрудника магазина. «Случайно» удалите все записи из таблицы
-- authorship. Проверьте, что приложение перестало отображать названия книг на
-- вкладках «Магазин», «Книги», «Каталог». Используйте резервную копию для
-- восстановления потерянных данных в таблице. Проверьте, что нормальная работа
-- книжного магазина восстановилась.

GRANT pg_read_all_data TO employee;
-- pg_dump --format=custom 'host=localhost user=employee dbname=bookstore password=employee' > ~/bookstore.custom
DELETE
FROM authorship;
-- pg_restore -t authorship --data-only -d bookstore /home/student/bookstore.custom
