-- 1. Вывести список существующих индексов в БД. Являются ли индексы
-- кластеризованными? Какую структуру в памяти они имеют? Ответ: Нет, но можно
-- кластеризовать; B-tree индексы по умолчанию.

SELECT *
FROM pg_indexes
ORDER BY schemaname, tablename, indexname;

SELECT nsp.nspname        AS schema,
       tab.relname        AS table_name,
       ind.relname        AS index_name,
       acm.amname         AS index_method,
       pgi.indisunique    AS index_is_unique,
       pgi.indisprimary   AS index_is_primary,
       pgi.indisclustered AS index_is_clustered -- для одноразовой кластеризации
        -- `CLUSTER table_name USING index_name;`
FROM pg_index pgi
         JOIN pg_class ind ON ind.oid = pgi.indexrelid -- объекты индексов
         JOIN pg_class tab ON tab.oid = pgi.indrelid -- объекты таблиц
         JOIN pg_namespace nsp ON nsp.oid = tab.relnamespace -- схемы
         JOIN pg_am acm ON ind.relam = acm.oid -- методы доступа (btree, hash, gin, ...)
WHERE nsp.nspname NOT IN ('pg_catalog', 'information_schema')
ORDER BY nsp.nspname, tab.relname, ind.relname;

-- 2. Создать индекс для ускорения сортировки таблицы покупателей по городу.
-- Проверьте, используется ли созданный индекс при сортировке.

CREATE INDEX IF NOT EXISTS idx_cust_city ON cust (city);

EXPLAIN ANALYZE
SELECT *
FROM cust
ORDER BY city;

-- 3. Добавьте в таблицу покупателей 1000 новых записей, например, используя
-- команду, формирующую последовательности. Проверьте, используется ли теперь
-- созданный индекс при сортировке?

INSERT INTO cust
VALUES (generate_series(1000, 2000), 'test_city');

REINDEX INDEX idx_cust_city;

EXPLAIN ANALYZE
SELECT *
FROM cust
ORDER BY city;

-- В заданиях 4-7 необходимо выполнить одинаковый запрос, сохраняя его
-- содержимое в различных структурах. Полученную (сохраненную) выборку вывести
-- на экран. В чем отличие этих структур? Вывести полную информацию о заказе,
-- его продавце, его продукте и его покупателе, только если:
--        количество товара (amt) в этом заказе больше, чем среднее по таблице,
--        товар не из Санкт-Петербурга,
--        продавец совершил не более 10 заказов за все время,
--        рейтинг покупателя не ниже, чем хотя бы у одного покупателя из Москвы.

-- 4. Сохранить результат как представление и вывести его содержимое.

CREATE OR REPLACE VIEW my_db.my_schema.lab06_view AS
(
SELECT ord.onum,
       ord.snum,
       ord.pnum,
       ord.cnum,
       ord.amt,
       ord.ord_date,
       s.name AS sal_name,
       s.comm,
       s.city AS sal_city,
       p.name AS prod_name,
       p.weight,
       p.city AS prod_city,
       c.name AS cust_name,
       c.rating,
       c.city AS cust_city
FROM my_db.my_schema.ord
         JOIN my_schema.sal s on s.snum = ord.snum
         JOIN my_schema.prod p on p.pnum = ord.pnum
         JOIN my_schema.cust c on c.cnum = ord.cnum
WHERE amt > (SELECT AVG(amt) FROM my_schema.ord)
  AND p.city != 'Saint Petersburg'
  AND ord.pnum IN (SELECT pnum FROM my_schema.ord GROUP BY pnum HAVING COUNT(*) <= 10)
  AND rating >= ANY (SELECT rating FROM my_schema.cust WHERE city = 'Moscow')
ORDER BY onum, snum, pnum, cnum);

SELECT *
FROM my_db.my_schema.lab06_view;

-- 5. Сохранить результат как новую таблицу и вывести ее содержимое.

CREATE TABLE IF NOT EXISTS my_db.my_schema.lab06 AS (SELECT *
                                                     FROM my_db.my_schema.lab06_view);

SELECT *
FROM my_db.my_schema.lab06;

-- 6. Сохранить результат как материализованное представление и вывести его
-- содержимое.

CREATE MATERIALIZED VIEW my_db.my_schema.lab06_matview AS
(
SELECT *
FROM my_db.my_schema.lab06_view);

SELECT *
FROM my_db.my_schema.lab06_matview;

REFRESH MATERIALIZED VIEW my_db.my_schema.lab06_matview;

-- 7. Использовать для запроса блок оператора WITH и вывести результат.

WITH lab06_cte AS (SELECT * FROM my_db.my_schema.lab06_view)
SELECT *
FROM lab06_cte;
