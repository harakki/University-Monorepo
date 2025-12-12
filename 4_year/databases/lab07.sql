-- 1. Для каждого продавца в таблице ord пронумеровать его заказы в порядке
-- уменьшения их объема (amt). Необходимо использовать функции row_number(),
-- rank(), dense_rank(). В чем их отличие?
--
-- Ответ: отличие состоит в поведении при сортировке при одинаковых значениях:
--        row_number() - нумерация подряд без учета совпадений
--        rank() - присваивает одинаковый ранг для одинаковых значений, но
--                 пропускает след. ранг
--        dense_rank() - присваивает одинаковый ранг для одинаковых значений и
--                       не делает пропуски в нумерации
--        ntile(n) - разделение партиции на n равных групп

SELECT snum,
       onum,
       ord_date,
       amt,
       row_number() OVER (PARTITION BY snum ORDER BY amt DESC) AS window_row_number,
       rank() OVER (PARTITION BY snum ORDER BY amt DESC)       AS window_rank,
       dense_rank() OVER (PARTITION BY snum ORDER BY amt DESC) AS window_dense_rank,
       ntile(2) OVER (PARTITION BY snum ORDER BY amt DESC)     AS window_ntile
FROM ord
ORDER BY snum, window_row_number;

-- 2. Выполнить задание 1, только теперь нумерование должно производиться для
-- каждой уникальной пары продавец-покупатель. Необходимо дополнительно
-- использовать оператор window для сокращения записи у одинаковых партиций.

SELECT snum,
       cnum,
       onum,
       amt,
       row_number() OVER wind AS window_row_number,
       rank() OVER wind       AS window_rank,
       dense_rank() OVER wind AS window_dense_rank
FROM ord
WINDOW wind AS (PARTITION BY snum, cnum ORDER BY amt DESC)
ORDER BY snum, cnum, window_row_number;

/*
insert into sal values (3007, 'Eldorado', 0.13, 'Moscow');
insert into sal values (3008, 'Ozon', 0.2, 'Novosibirsk');
insert into sal values (3009, 'Wildberries', 0.19, 'Novosibirsk');
insert into sal values (3010, 'CityCenter', 0.10, 'Novosibirsk');
insert into sal values (3011, 'YandexMarket', 0.09, 'Moscow');
insert into sal values (3012, 'BiblioGlobus', 0.15, 'Saint Petersburg');
insert into sal values (3013, 'Enter', 0.17, 'Yekaterinburg');
insert into sal values (3014, 'Technopark', 0.16, 'Innopolis');
insert into sal values (3015, 'Regard', 0.14, 'Saint Petersburg');
insert into sal values (3016, 'Nix', 0.11, 'Innopolis');
*/

-- 3. Для каждого продавца вывести всю информацию о нем и дополнительный
-- столбец, в котором рассчитывается, во сколько раз его комиссионные выше, чем
-- средние комиссионные по его городу (значение округлить до 1 цифры после
-- запятой). Отсортировать выборку по городу и имени продавца.

SELECT *,
       ROUND(comm / city_avg_comm, 1) AS times_city_avg_comm
FROM (SELECT *,
             AVG(comm) OVER (PARTITION BY city) AS city_avg_comm
      FROM sal) s
ORDER BY city, name;

-- 4. Вывести информацию о каждом заказе. Добавить дополнительный столбец, в
-- котором указан объем максимального заказа из тех, что уже были совершены на
-- момент данного заказа (т.е. предыдущих), включая сам текущий заказ. Заказы
-- должны быть отсортированы по дате, при одинаковой дате - по номеру заказа.

SELECT *,
       MAX(amt) OVER (ORDER BY ord_date, onum ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS commulative_max
FROM ord
ORDER BY ord_date, onum;

-- 5. Выполнить задание 4, только теперь в дополнительном столбце должен
-- указываться объем максимального заказа из тех, что уже были совершены на
-- момент данного заказа (т.е. предыдущих), включая сам текущий заказ, но только
-- среди заказов ЭТОГО ПРОДАВЦА. Заказы должны быть отсортированы сначала по
-- номеру продавца, а затем уже по дате, номеру заказа.

SELECT *,
       MAX(amt) OVER (PARTITION BY snum
           ORDER BY snum, ord_date, onum ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS commulative_max_sal
FROM ord
ORDER BY ord_date, onum;

-- 6. Для каждого продавца рассчитать, на сколько его каждый заказ больше (в
-- единицах amt), чем предыдущий его же заказ, и меньше, чем следующий его же
-- заказ (упорядочивание заказов - по дате, номеру заказа).

SELECT *,
       COALESCE(amt - LAG(amt) OVER (PARTITION BY snum ORDER BY ord_date, onum), amt - 0)  AS diff_prev,
       COALESCE(LEAD(amt) OVER (PARTITION BY snum ORDER BY ord_date, onum) - amt, 0 - amt) AS diff_next
FROM ord
ORDER BY snum, ord_date, onum;

-- 7. Для каждого заказа вывести количество заказов, в которых объем (amt)
-- отличается от объема (amt) текущего заказа не более, чем на 1 в любую
-- сторону. Используйте фрейм вида RANGE.

SELECT *,
       COUNT(*) OVER (ORDER BY amt RANGE BETWEEN 1 PRECEDING AND 1 FOLLOWING) AS cnt_amt_plusminus_1
FROM ord
ORDER BY amt, onum;
