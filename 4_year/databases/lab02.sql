-- 1. Вывести имена продавцов, имя которых начинается и заканчивается на букву a

SELECT name
FROM my_db.my_schema.sal
WHERE name LIKE 'A%a';

-- 2. Вывести названия городов из таблицы продуктов, в которых присутствует
-- буква e, отсортированные в алфавитном порядке

SELECT name
FROM my_db.my_schema.prod
WHERE city LIKE '%e%'
ORDER BY name;

-- 3. Вывести в верхнем регистре все города из таблицы покупателей, имеющие
-- длину не менее 7 символов. Каждое название должно выведено в обратном порядке

SELECT REVERSE(UPPER(city))
FROM my_db.my_schema.cust
WHERE LENGTH(city) >= 7;

-- 4. Вывести в одном столбце номера продавцов, соединенные с его именем и
-- городом, в формате: '3001/DNS/NOVOSIBIRSK' только для тех продавцов, чье имя
-- содержит подстроку 'i'

SELECT CONCAT(snum, '/', name, '/', city)
FROM my_db.my_schema.sal
WHERE POSITION('i' IN name) > 0;

-- 5. Вывести число минут в момент выполнения лабораторной работы

SELECT DATE_PART('minutes', NOW());

-- 6. Вывести для каждой уникальной даты заказа запись, состоящую из двух
-- столбцов: день в формате "dd" и отдельно день недели заказа

SELECT DISTINCT TO_CHAR(ord_date, 'dd')  AS day,
                TO_CHAR(ord_date, 'Day') AS day_of_week
FROM my_db.my_schema.ord;

-- 7. Вывести названия городов из таблицы покупателей, начинающиеся с гласной
-- буквы и заканчивающиеся на согласную

SELECT city
FROM my_db.my_schema.cust
WHERE city ~* '^[aeiou].*[bcdfghjklmnpqrstvwxz]$';

-- 8. Вывести имена покупателей, которые содержат комбинацию букв 'iv' или 'ir'
-- в любом регистре

SELECT name
FROM my_db.my_schema.cust
WHERE name ~* '.*(iv|ir).*';

-- Защита

SELECT 1
WHERE '630054, ул. Кирова, 85 - 30' ~* '^630\d{3}, ул\..*, [1-9][0-9]? - [1-9][0-9]?$';
