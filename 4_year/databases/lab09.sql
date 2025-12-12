CREATE DATABASE lab09_1;
CREATE DATABASE lab09_2;
CREATE DATABASE bookstore;

-- Часть 1. Организация данных: логическая структура

-- psql -d lab09_1

-- 1. В новой базе данных создайте схему, названную так же, как и пользователь. 
-- Создайте схему app. Создайте несколько таблиц в обеих схемах.

CREATE SCHEMA IF NOT EXISTS AUTHORIZATION CURRENT_USER;
CREATE SCHEMA IF NOT EXISTS app;

CREATE TABLE IF NOT EXISTS student.users
(
    id         SERIAL PRIMARY KEY,
    username   VARCHAR(50) UNIQUE  NOT NULL,
    email      VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS app.products
(
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100)   NOT NULL,
    description TEXT,
    price       NUMERIC(10, 2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Получите в psql описание созданных схем и список всех таблиц в них.

\dn -- List all schemas
\dt lab09_1.student.* -- List all tables in the student schema
\dt lab09_1.app.* -- List all tables in the app schema

-- 3. Установите путь поиска так, чтобы при подключении к базе данных таблицы
-- из обеих схем были доступны по неквалифицированному имени; приоритет должна
-- иметь «пользовательская» схема. Проверьте правильность настройки

ALTER DATABASE lab09_1 SET search_path TO "$user", app, public;
\c lab09_1
SHOW search_path;
\dt

-- Часть 2. Организация данных: физическая структура

-- psql -d lab09_2

-- 1. Создайте новую базу данных и подключитесь к ней. Создайте табличное
-- пространство ts. Создайте таблицу t в табличном пространстве ts и добавьте
-- в неё несколько строк.

CREATE TABLESPACE ts LOCATION '/srv/postgres_tablespaces/ts';

CREATE TABLE IF NOT EXISTS t
(
    id   SERIAL PRIMARY KEY,
    data VARCHAR(100)
) TABLESPACE ts;

INSERT INTO t (data)
VALUES ('Sample data 1'),
       ('Sample data 2');

-- 2. Вычислите объём, занимаемый базой данных, таблицей и табличными 
-- пространствами ts и pg_default.

\l+ lab09_2
SELECT PG_SIZE_PRETTY(PG_TABLE_SIZE('t'));
SELECT spcname, PG_SIZE_PRETTY(PG_TABLESPACE_SIZE(spcname))
FROM pg_tablespace;

-- 3. Перенесите таблицу в табличное пространство pg_default. Как изменился
-- объём табличных пространств?

ALTER TABLE t
    SET TABLESPACE pg_default;
SELECT spcname, PG_SIZE_PRETTY(PG_TABLESPACE_SIZE(spcname))
FROM pg_tablespace;

-- 4. Удалите табличное пространство ts.

DROP TABLESPACE ts;

-- Часть 3. Учебное приложение: книжный магазин 

-- psql -d bookstore

-- 1. В базе данных bookstore создайте схему bookstore. Настройте путь поиска
-- к этой схеме на уровне подключения к БД.

ALTER DATABASE bookstore SET search_path TO bookstore, public;

-- 2. В схеме bookstore создайте таблицы books, authors, authorship и operations
-- с необходимыми ограничениями целостности так, чтобы они соответствовали
-- показанным в демонстрации.

CREATE TABLE authors
(
    author_id   INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name  TEXT NOT NULL,
    last_name   TEXT NOT NULL,
    middle_name TEXT
);

CREATE TABLE books
(
    book_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title   TEXT NOT NULL
);

CREATE TABLE authorship
(
    book_id   INT NOT NULL REFERENCES books (book_id),
    author_id INT NOT NULL REFERENCES authors (author_id),
    seq_num   INT NOT NULL DEFAULT 1,
    PRIMARY KEY (book_id, author_id)
);

CREATE TABLE operations
(
    operation_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    book_id      INT  NOT NULL REFERENCES books (book_id),
    qty_change   INT  NOT NULL,
    date_created DATE NOT NULL DEFAULT CURRENT_DATE
);

-- 3. Вставьте в таблицы данные о нескольких книгах. Проверьте себя с помощью
-- запросов.

INSERT INTO authors (first_name, last_name, middle_name)
VALUES ('Александр', 'Пушкин', 'Сергеевич'),
       ('Иван', 'Тургенев', 'Сергеевич'),
       ('Борис', 'Стругацкий', 'Натанович'),
       ('Аркадий', 'Стругацкий', 'Натанович'),
       ('Лев', 'Толстой', 'Николаевич'),
       ('Джонатан', 'Свифт', NULL);

INSERT INTO books (title)
VALUES ('Сказка о царе Султане'),
       ('Муму'),
       ('Трудно быть богом'),
       ('Война и мир'),
       ('Путешествия в некоторые удаленные страны мира в четырех частях: сочинение Лемюэля Гулливера, сначала хирурга, а затем капитана нескольких кораблей'),
       ('Хрестоматия');

INSERT INTO authorship (book_id, author_id, seq_num)
VALUES (1, 1, 1), -- Пушкин -> Сказка о царе Султане
       (2, 2, 1), -- Тургенев -> Муму
       (3, 3, 2), -- Б. Стругацкий -> Трудно быть богом (второй автор)
       (3, 4, 1), -- А. Стругацкий -> Трудно быть богом (первый автор)
       (4, 5, 1), -- Толстой -> Война и мир
       (5, 6, 1), -- Свифт -> Путешествия в некоторые удаленные страны мира
       (6, 1, 1), -- Пушкин -> Хрестоматия
       (6, 5, 2), -- Толстой -> Хрестоматия
       (6, 2, 3); -- Тургенев -> Хрестоматия

INSERT INTO operations (book_id, qty_change)
VALUES (1, 10), -- +10 книг 'Сказка о царе Султане'
       (3, 7),  -- +7 книг 'Трудно быть богом'
       (1, -1); -- -1 книг 'Сказка о царе Султане'

-- 4. В схеме bookstore создайте представления authors_v, catalog_v и
-- operations_v так, чтобы они соответствовали показанным в демонстрации.
-- Проверьте, что приложение стало показывать данные на вкладках «Книги»,
-- «Авторы» и «Каталог».

CREATE VIEW authors_v AS
SELECT author_id, CONCAT_WS(' ', last_name, first_name, middle_name) AS display_name
FROM authors;

CREATE VIEW catalog_v AS
SELECT book_id, title AS display_name
FROM books;

CREATE VIEW operations_v AS
SELECT book_id,
       CASE WHEN qty_change > 0 THEN 'Поступление' ELSE 'Покупка' END AS op_type,
       ABS(qty_change)                                                AS qty_change,
       date_created
FROM operations;

-- Практика +

-- 1. Какие дополнительные атрибуты могут появиться у выделенных сущностей при
-- развитии приложения?
-- Ответ: isbn, publisher, publication_year, pages_count, cover_type: books;
--        birth_date, country: authors;
--        price: operations.

-- 2. Допустим, требуется хранить информацию об издательстве.
-- Дополните ER-диаграмму и отобразите её в таблицы.

CREATE TABLE IF NOT EXISTS bookstore.publishers
(
    publisher_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         TEXT NOT NULL
);
ALTER TABLE bookstore.books
    ADD COLUMN publisher_id INT REFERENCES bookstore.publishers (publisher_id);

-- 3. Некоторые книги могут входить в серии (например, «Библиотека приключений»).
-- Как изменится схема данных?

CREATE TABLE IF NOT EXISTS bookstore.series
(
    series_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      TEXT NOT NULL
);
ALTER TABLE bookstore.books
    ADD COLUMN series_id INT REFERENCES bookstore.series (series_id);

-- 4. Пусть наш магазин стал торговать компьютерными комплектующими (материнскими 
-- платами, процессорами, памятью, жесткими дисками, мониторами и т. п.). Какие
-- сущности и какие атрибуты вы бы выделили? Учтите, что на рынке постоянно
-- появляются новые типы оборудования со своими характеристиками.
-- Ответ: products (все товары), product_types ('процессор', 'принтер' и тп),
--        attributes (документ характеристик), product_attributes (значения 
--        характеристик для конкретного товара).
