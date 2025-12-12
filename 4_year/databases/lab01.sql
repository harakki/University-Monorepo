-- 5. С помощью команды INSERT добавить в таблицу sal две новых записи о
-- продавцах с номерами 3006 и 3007

INSERT INTO my_db.my_schema.sal (snum, name, comm, city)
VALUES (3006, 'Astra', 0.16, 'Innopolis'),
       (3007, 'RedSoft', 0.13, 'Moscow');

-- 6. С помощью команды DELETE удалить из таблицы sal запись о продавце с
-- номером 3007

DELETE
FROM my_db.my_schema.sal
WHERE snum = 3007;

-- 7. С помощью команды ALTER добавить в таблицу ord новый столбец даты заказа с
-- именем ord_date и типом данных date

ALTER TABLE my_db.my_schema.ord
    ADD COLUMN ord_date DATE;

-- 8. C помощью команды UPDATE установить дату всех заказов равной 1 сентября
-- 2025 года

UPDATE my_db.my_schema.ord
SET ord_date = '2025-09-01'
WHERE TRUE;

-- 9. C помощью команды UPDATE установить дату всех заказов для продукта с
-- номером 1002 равной 31 декабря 2024 года

UPDATE my_db.my_schema.ord
SET ord_date = '2024-12-31'
WHERE pnum = 1002;

-- Задания по выборке данных: вариант 2

-- 1. Вывести все строки из таблицы Заказов, для которых номер продавца равен
-- 3002

SELECT *
FROM my_db.my_schema.ord
WHERE snum = 3002;

-- 2. Вывести записи о продавцах с комиссионными выше 0.11 со столбцами в
-- следующем порядке: snum, city, name, comm

SELECT ord.snum, prod.city, prod.name, sal.comm
FROM my_db.my_schema.ord
         JOIN my_db.my_schema.prod ON prod.pnum = ord.pnum
         JOIN my_db.my_schema.sal ON ord.snum = sal.snum
WHERE comm > 0.11;

-- 3. Вывести без повторений номера всех покупателей, которые покупали товары у
-- продавцов с номерами не менее 3003

SELECT DISTINCT cnum
FROM my_db.my_schema.ord
WHERE snum > 3003;

-- 4. Вывести данные о всех продуктах с весов меньше или равным 1000, если они
-- не производились в Москве

SELECT *
FROM my_db.my_schema.prod
WHERE weight <= 1000
  AND city != 'Moscow';

-- 5. Вывести тремя различными способами все заказы от продавцов с номерами
-- 3003, 3004, 3005

SELECT *
FROM my_db.my_schema.ord
WHERE snum IN (3003, 3004, 3005);

-- Защита

SELECT *
FROM my_db.my_schema.ord
WHERE snum = 3003
   OR snum = 3004
   OR snum = 3005;

SELECT *
FROM my_db.my_schema.ord
WHERE snum BETWEEN 3003 AND 3005;
