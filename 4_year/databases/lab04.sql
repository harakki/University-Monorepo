-- 1. Вывести покупателей, рейтинг которых больше среднего рейтинга всех
-- покупателей.

SELECT cnum,
       rating
FROM my_db.my_schema.cust
WHERE rating > (SELECT AVG(rating)
                FROM my_db.my_schema.cust);

-- 2. Вывести общее число выполненных заказов для каждого продавца, у которого
-- это число больше, чем у продавца с номером 3002.

SELECT snum,
       SUM(amt)
FROM my_db.my_schema.ord
GROUP BY snum
HAVING SUM(amt) > (SELECT SUM(amt)
                   FROM my_db.my_schema.ord
                   WHERE snum = 3002);

-- 3. Выбрать продукты, которые поставлялись продавцом с номером 3002 для
-- покупателей, которые когда-либо делали заказы у продавца 3005.

SELECT DISTINCT pnum
FROM my_db.my_schema.ord
WHERE snum = 3002
  AND cnum IN
      (SELECT DISTINCT cnum
       FROM my_db.my_schema.ord
       WHERE snum = 3005);

-- 4. Вывести названия всех продавцов, которые никогда не заказывали товары из
-- Санкт-Петербурга.

SELECT DISTINCT snum
FROM my_db.my_schema.ord
WHERE snum NOT IN (SELECT DISTINCT snum
                   FROM my_db.my_schema.ord
                   WHERE pnum = 1004);

-- 5. Вывести заказы, в которых количество товара больше, чем количество товара
-- в каждом из заказов за 1 сентября 2025.

SELECT onum
FROM my_db.my_schema.ord
WHERE amt > (SELECT MAX(amt)
             FROM my_db.my_schema.ord
             WHERE ord_date = '2025-09-01');

-- 6. Вывести товары, которые никогда не заказывались покупателями из города, в
-- котором произведен этот товар.

SELECT pnum, name
FROM my_db.my_schema.prod p
WHERE NOT EXISTS (SELECT 1
                  FROM my_db.my_schema.ord o
                  WHERE o.pnum = p.pnum
                    AND o.cnum IN (SELECT cnum
                                   FROM my_db.my_schema.cust
                                   WHERE city = p.city));
explain
SELECT prod.*
FROM my_db.my_schema.prod
WHERE pnum not in (select pnum
                   from ord
                   where cnum in (select cnum
                                  from cust
                                  where cust.city = prod.city));

explain
select *
from my_db.my_schema.prod p
         join my_schema.ord o on p.pnum = o.pnum
         join my_schema.cust c on o.cnum = c.cnum
where p.city = c.city;

SELECT p.pnum, p.name
FROM my_db.my_schema.prod p
WHERE p.pnum NOT IN (SELECT o.pnum
                     FROM my_db.my_schema.ord o
    my_db.my_schema.cust c
    , my_db.my_schema.prod pr
WHERE o.cnum = c.cnum
  AND o.pnum = pr.pnum
  AND c.city = pr.city);

-- 7. Вывести всю информацию о покупателях с дополнительным столбцом «категория
-- покупателя» со следующими вариантами значений: «новый», если рейтинг меньше
-- 200, «постоянный», если рейтинг от 200 до 300, «ВИП-клиент», если рейтинг
-- больше 300.

SELECT *,
       CASE
           WHEN rating < 200 THEN 'New'
           WHEN rating <= 300 THEN 'Regular'
           ELSE 'VIP'
           END AS customer_category
FROM my_db.my_schema.cust;

-- 8. Вывести из таблицы заказов уникальные номера покупателей и показатель
-- активности каждого из них по датам заказов: «постоянный» — заказы в более 5
-- разных дат, «частый» — заказы в 3-5 различных дат, «редкий» — заказы в 1-2
-- даты.

SELECT cnum,
       COUNT(ord_date) AS activity_num,
       CASE
           WHEN COUNT(ord_date) < 3 THEN 'Rare'
           WHEN COUNT(ord_date) < 5 THEN 'Regular'
           ELSE 'Common'
           END         AS activity
FROM my_db.my_schema.ord
GROUP BY cnum;

-- Защита

SELECT onum
FROM my_db.my_schema.ord
WHERE EXISTS(SELECT 1
             FROM my_db.my_schema.cust
             WHERE cust.cnum = ord.cnum
               AND rating >= 300);

SELECT onum
FROM my_db.my_schema.ord
WHERE cnum IN (SELECT cnum
               FROM my_db.my_schema.cust
               WHERE rating >= 300);

