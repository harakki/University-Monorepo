-- Часть 1. PL/pqSQL. Обработка ошибок

-- 1. Если при добавлении новой книги указать одного и того же автора
-- несколько раз, произойдет ошибка. Измените функцию add_book:
-- перехватите ошибку нарушения уникальности и вместо неё вызовите ошибку
-- с понятным текстовым сообщением. Проверьте изменения в приложении.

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
            BEGIN
                -- Добавить связь автора и книги
                INSERT INTO authorship (book_id, author_id, seq_num) VALUES (v_book_id, v_author_id, v_seq_num);
            EXCEPTION
                -- Перехват ошибки (код 23505)
                WHEN unique_violation THEN RAISE EXCEPTION 'Невозможно добавить книгу: автор % указан дважды.', v_author_id USING HINT = 'Проверьте список авторов на наличие дубликатов.';
            END;
            v_seq_num := v_seq_num + 1;
        END LOOP;

    RETURN v_book_id;
END;
$$;

SELECT add_book('Тест', ARRAY [1, 1]);

-- Часть 2. PL/pqSQL. Триггеры

-- 1. Создайте триггер, обрабатывающий обновление поля onhand_qty
-- представления catalog_v. Проверьте, что в «Каталоге» появилась возможность
-- заказывать книги.

CREATE OR REPLACE FUNCTION catalog_v_update()
    RETURNS TRIGGER
    LANGUAGE plpgsql
AS
$$
DECLARE
    v_qty_diff INTEGER;
BEGIN
    -- Разница между новым и старым значением
    v_qty_diff := NEW.onhand_qty - OLD.onhand_qty;
    -- Если есть изменение, пишем в operations
    IF v_qty_diff != 0 THEN
        INSERT INTO operations (book_id, qty_change) VALUES (OLD.book_id, v_qty_diff);
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER catalog_v_upd_trg
    INSTEAD OF UPDATE
    ON catalog_v
    FOR EACH ROW
EXECUTE FUNCTION catalog_v_update();

-- 2. Обеспечьте выполнение требования согласованности: количество книг на
-- складе не может быть отрицательным (нельзя купить книгу, которой нет в
-- наличии). Внимательно проверьте правильность реализации, учитывая, что с
-- приложением могут одновременно работать несколько пользователей.

ALTER TABLE books
    ADD COLUMN onhand_qty INTEGER DEFAULT 0;

UPDATE books b
SET onhand_qty = (SELECT COALESCE(SUM(qty_change), 0) FROM operations o WHERE o.book_id = b.book_id);

CREATE OR REPLACE FUNCTION sync_books_qty()
    RETURNS TRIGGER
    LANGUAGE plpgsql
AS
$$
BEGIN
    -- Обработка INSERT
    IF (TG_OP = 'INSERT') THEN
        UPDATE books SET onhand_qty = onhand_qty + NEW.qty_change WHERE book_id = NEW.book_id;
        RETURN NEW;

        -- Обработка DELETE (отменить изменение количества)
    ELSIF (TG_OP = 'DELETE') THEN
        UPDATE books SET onhand_qty = onhand_qty - OLD.qty_change WHERE book_id = OLD.book_id;
        RETURN OLD;

        -- Обработка UPDATE (учесть разницу)
    ELSIF (TG_OP = 'UPDATE') THEN
        UPDATE books SET onhand_qty = onhand_qty - OLD.qty_change + NEW.qty_change WHERE book_id = NEW.book_id;
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER operations_sync_qty_trg
    AFTER INSERT OR UPDATE OR DELETE
    ON operations
    FOR EACH ROW
EXECUTE FUNCTION sync_books_qty();

ALTER TABLE books
    ADD CONSTRAINT books_qty_non_negative CHECK (onhand_qty >= 0);

DROP VIEW IF EXISTS catalog_v;

CREATE VIEW catalog_v AS
SELECT b.book_id,
       book_name(b.book_id, b.title)  AS display_name,
       b.onhand_qty                   AS onhand_qty,
       b.title,
       (SELECT STRING_AGG(CONCAT_WS(' ', a.last_name, a.first_name, a.middle_name), ', ')
        FROM authorship AS au
                 JOIN authors AS a ON au.author_id = a.author_id
        WHERE au.book_id = b.book_id) AS authors_full
FROM books b;

CREATE TRIGGER catalog_v_upd_trg
    INSTEAD OF UPDATE
    ON catalog_v
    FOR EACH ROW
EXECUTE FUNCTION catalog_v_update();

-- Практика+

-- 1. Напишите триггер, увеличивающий счётчик (поле version) на единицу при
-- каждом изменении строки. При вставке новой строки счётчик должен
-- устанавливаться в единицу. Проверьте правильность работы.

ALTER TABLE books
    ADD COLUMN version INTEGER DEFAULT 1 NOT NULL;

CREATE OR REPLACE FUNCTION update_version_counter()
    RETURNS TRIGGER
    LANGUAGE plpgsql
AS
$$
BEGIN
    -- При вставке поставить 1
    IF TG_OP = 'INSERT' THEN
        NEW.version := 1;
        -- При обновлении ++1
    ELSIF TG_OP = 'UPDATE' THEN
        NEW.version := OLD.version + 1;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER books_version_trg
    BEFORE INSERT OR UPDATE
    ON books
    FOR EACH ROW
EXECUTE FUNCTION update_version_counter();

UPDATE books
SET title = title || ' (изм.)'
WHERE book_id = 2;
SELECT book_id, title, version
FROM books
WHERE book_id = 2;

-- 2. Даны таблицы заказов (orders) и строк заказов (lines). Требуется выполнить
-- денормализацию: автоматически обновлять сумму заказа в таблице orders при
-- изменении строк в заказе. Создайте необходимые триггеры с использованием
-- переходных таблиц для минимизации операций обновления.

CREATE TABLE orders
(
    id           int PRIMARY KEY,
    total_amount numeric(20, 2) NOT NULL DEFAULT 0
);

CREATE TABLE lines
(
    id       int PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    order_id int            NOT NULL REFERENCES orders (id),
    amount   numeric(20, 2) NOT NULL DEFAULT 0
);

CREATE OR REPLACE FUNCTION update_order_total()
    RETURNS TRIGGER
    LANGUAGE plpgsql
AS
$$
BEGIN
    -- Если добавили строку или обновили сумму
    IF (TG_OP = 'INSERT' OR TG_OP = 'UPDATE') THEN
        UPDATE orders
        SET total_amount = (SELECT COALESCE(SUM(amount), 0) FROM lines WHERE order_id = NEW.order_id)
        WHERE id = NEW.order_id;
    END IF;

    -- Если удалили строку или перенесли в другой заказ (UPDATE order_id)
    -- Нужно пересчитать 'старый' заказ
    IF (TG_OP = 'DELETE' OR (TG_OP = 'UPDATE' AND NEW.order_id != OLD.order_id)) THEN
        UPDATE orders
        SET total_amount = (SELECT COALESCE(SUM(amount), 0) FROM lines WHERE order_id = OLD.order_id)
        WHERE id = OLD.order_id;
    END IF;

    RETURN NULL;
END;
$$;

CREATE TRIGGER lines_total_amount_trg
    AFTER INSERT OR UPDATE OR DELETE
    ON lines
    FOR EACH ROW
EXECUTE FUNCTION update_order_total();

-- Создать заказ
INSERT INTO orders VALUES (1); -- ID = 1, total = 0

-- Добавить строки
INSERT INTO lines (order_id, amount) VALUES (1, 100.50);
INSERT INTO lines (order_id, amount) VALUES (1, 200.00);
SELECT * FROM orders WHERE id = 1; -- 300.50

UPDATE lines SET amount=333;

-- Удалить строку
DELETE FROM lines WHERE amount = 100.50;
SELECT * FROM orders WHERE id = 1; -- 200.00

DELETE FROM lines WHERE amount = 200.00;
SELECT * FROM orders WHERE id = 1; -- 0.00

-- Тест Update
SELECT * FROM orders; -- 0.00
INSERT INTO lines (order_id, amount) VALUES (1, 100.50);
INSERT INTO lines (order_id, amount) VALUES (1, 100.50);
UPDATE lines SET amount=333;
SELECT * FROM orders; -- 333.00
DELETE FROM lines WHERE id = 1;
