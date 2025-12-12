-- JOIN:

-- 1. Вывести информацию о всех покупателях. Добавить для каждого покупателя
-- каждый его заказ или NULL, если заказы отсутствуют.

SELECT *
FROM my_db.my_schema.cust
         LEFT JOIN my_db.my_schema.ord o on cust.cnum = o.cnum;

-- 2. Напишите запрос, который выведет номер и объем заказа, имя и город
-- продавца только для заказов, в которых продавец имеет комиссионные более 0.12.

SELECT o.onum, o.amt, s.name, s.city
FROM my_db.my_schema.sal s
         JOIN my_db.my_schema.ord o on s.snum = o.snum
WHERE comm > .12;

-- 3. Вывести список названий всех продуктов. Для продуктов с весов меньше или
-- равно 1000, присоединить минимальное количество этого продукта в заказах.

SELECT p.name,
       CASE
           WHEN p.weight <= 1000 THEN MIN(o.amt)
           END AS min_amount
FROM my_db.my_schema.prod p
         LEFT JOIN my_db.my_schema.ord o on p.pnum = o.pnum
group by p.name, p.weight;

SELECT p.name,
       MIN(o.amt) FILTER (WHERE p.weight <= 1000) AS min_amount
FROM my_db.my_schema.prod p
         LEFT JOIN my_db.my_schema.ord o on p.pnum = o.pnum
GROUP BY p.name, p.weight;

SELECT p.name,
       MIN(o.amt) AS min_amount
FROM my_db.my_schema.prod p
         LEFT JOIN my_db.my_schema.ord o on p.pnum = o.pnum AND p.weight <= 1000
GROUP BY p.name, p.weight;

-- CROSS JOIN:

-- 4. Вывести все уникальные пары номеров продавцов и продуктов, находящихся в
-- одном городе.

SELECT DISTINCT snum, pnum
FROM my_db.my_schema.sal s
         CROSS JOIN my_db.my_schema.prod p
WHERE s.city = p.city;

-- NATURAL JOIN:

-- 5. Вывести результат естественного соединение таблиц cust и ord. По каким
-- полям соединились таблицы?

SELECT *
FROM my_db.my_schema.cust
         NATURAL JOIN my_db.my_schema.ord;

-- UNION/EXCEPT/INTERSECT:

-- 6. Выведете полный список уникальных номеров продавцов и покупателей, которые
-- участвовали в заказах.

(SELECT DISTINCT cnum AS unique_num
 FROM my_db.my_schema.ord)
UNION
(SELECT DISTINCT snum AS unique_num
 FROM my_db.my_schema.ord);

-- 7. Вывести список городов, в которых производятся товары, за исключением всех
-- городов, в которых живут продавцы и/или покупатели.

(SELECT city
 FROM my_db.my_schema.prod)
EXCEPT
((SELECT DISTINCT city
  FROM my_db.my_schema.sal)
 UNION
 (SELECT DISTINCT city
  FROM my_db.my_schema.cust));

-- ПОДЗАПРОС:

-- 8. Вывести имена всех продавцов, чьи покупатели имеют минимальный заказ
-- объемом больше 1.

SELECT name
FROM my_db.my_schema.sal s
         JOIN (SELECT snum
               FROM my_db.my_schema.ord
               GROUP BY snum
               HAVING MIN(amt) >= 2) out ON out.snum = s.snum;
