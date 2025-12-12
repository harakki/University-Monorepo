-- 1. Вывести количество покупателей с именами, начинающими на букву A-D.

SELECT COUNT(*)
FROM my_db.my_schema.cust
WHERE name ~* '^[a-d].*';

-- 2. Вывести наименьший и наибольший рейтинг из таблицы покупателей

SELECT MIN(rating),
       MAX(rating)
FROM my_db.my_schema.cust;

-- 3. Вывести для каждого покупателя наибольший номер продавца, у которого он
-- совершал заказы

SELECT cnum,
       MAX(snum)
FROM my_db.my_schema.ord
GROUP BY cnum;

-- 4. Вывести число уникальных покупателей, которые покупали продукты с номерами
-- 1004-1005

SELECT COUNT(DISTINCT cnum)
FROM my_db.my_schema.ord
WHERE pnum BETWEEN 1004 AND 1005;

-- 5. Вывести для каждого покупателя его номер и общее количество проданных
-- продуктов, если это количество меньше, чем 10

SELECT cnum,
       SUM(amt)
FROM my_db.my_schema.ord
GROUP BY cnum
HAVING SUM(amt) < 10;

-- 6. Вывести количество заказов для всех уникальных пар продукт-продавец, между
-- которыми осуществлялись заказы

SELECT pnum,
       snum,
       SUM(amt)
FROM my_db.my_schema.ord
GROUP BY pnum, snum;

-- 7. Вывести все даты, в которые в заказах участвовали ровно 1 продавец и 1
-- покупатель

SELECT ord_date
FROM my_db.my_schema.ord
GROUP BY ord_date
HAVING COUNT(DISTINCT snum) = 1
   AND COUNT(DISTINCT cnum) = 1;

-- Защита

SELECT pnum, AVG(amt)
FROM my_db.my_schema.ord
WHERE pnum != 1005
GROUP BY pnum
HAVING avg(amt) > 5;
