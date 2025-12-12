INSERT INTO authors (full_name, notes)
VALUES ('Иноагент Иноагентов', 'ЗАПРЕТ НА ВЫДАЧУ!'),
       ('Мария Шарапова', NULL),
       ('Jane Doe', NULL),
       ('Елена Смирнова', 'Исследователь'),
       ('John Doe', 'Криминальное чтиво; популярен среди неуравновешенных посетителей');

INSERT INTO books (book_id, title, author_id, published_year, isbn, language)
VALUES (1, 'Как затеряться в толпе', 1, 2021, '9780000000001', 'ru'),
       (2, 'Теннисистка', 2, 2020, '9780000000002', 'ru'),
       (3, 'SQL для начинающих. Том 1', 3, 2019, '9780000000003', 'ru'),
       (4, 'Звездные войны. Сценарий.', 4, 2015, '9780000000004', 'ru'),
       (5, 'Future City', 5, 2022, '9780000000005', 'en'),
       (6, 'Страшные истории для рассказов в темноте', 1, 2017, '9780000000006', 'ru'),
       (7, 'Как как вот так да ага', 2, 2019, '9780000000007', 'ru'),
       (8, 'Почему рекурсия — это судьба', 3, 2021, '9780000000008', 'ru'),
       (9, 'Какой-то роман о времени', 4, 2008, '9780000000009', 'ru'),
       (10, 'Short trips across bad timelines', 5, 2018, '9780000000010', 'en');

INSERT INTO copies (copy_id, book_id, inventory_code, status)
VALUES (1, 1, 1001, 'available'), -- "Как затеряться в толпе" - второй экземпляр
       (2, 1, 1002, 'on_loan'),   -- первый экземпляр
       (3, 2, 2001, 'available'),
       (4, 3, 3001, 'available'),
       (5, 3, 3002, 'damaged'),
       (6, 4, 4001, 'available'),
       (7, 5, 5001, 'on_loan'),
       (8, 6, 6001, 'available'),
       (9, 9, 9001, 'available'),
       (10, 10, 10001, 'available'),
       (11, 8, 8001, 'available'),
       (12, 7, 7001, 'available');

INSERT INTO members (member_id, full_name, birth_date, email, phone_number, membership_status, notes)
VALUES (1, 'Иван Иванов', '1995-03-12', 'ivanikvanik95@example.com', '+79210001122', 'active', NULL),
       (2, 'Ольга Кузнецова', '1988-11-02', 'olga.k@example.com', '+79210002233', 'active', NULL),
       (3, 'Тест Тест', '2008-06-20', 'test.test@example.com', '+79991112233', 'active', NULL),
       (4, 'Анна Белова', '1975-01-15', NULL, '+79210003344', 'paused', 'ВОРУЕТ книги с полок, СЛЕДИТЕ за ней!'),
       (5, 'Престо Пес', '2015-07-07', 'presto@example.com', '+11233455432', 'active', NULL);

INSERT INTO loans (loan_id, copy_id, member_id, loan_date, loan_duration_in_days, return_date)
VALUES (1, 2, 1, '2025-10-19', 21, NULL),         -- Иван: тайные заметки иноагента — экспонат ещё у читателя
       (2, 7, 2, '2025-10-24', 14, NULL),         -- Ольга: Future City — проснулась не во время, держит в руках
       (3, 8, 1, '2024-03-12', 30, '2024-04-01'), -- Иван в прошлом интересовался ужасами
       (4, 4, 3, '2025-10-26', 7, NULL),          -- Тест Тест: берет "SQL для начинающих. Том 1" — ещё не вернул
       (5, 11, 5, '2025-06-20', 14, '2025-06-30'),                            -- Престо Пес: прочитал "Почему рекурсия — это судьба" — вернул вовремя и влюбился в 1С
       (6, 1, 4, '2024-08-01', 21, '2024-09-01'), -- Анна: брала "Как затеряться в толпе" — вернула с опозданием
       (7, 3, 2, '2025-07-01', 14, '2025-07-15'), -- Ольга: закрыла займ по "Теннисистке"
       (8, 9, 1, '2025-10-09', 7, NULL); -- Иван: держит "Какой-то роман о времени" с 9 октября

INSERT INTO loans (loan_id, copy_id, member_id, loan_date, loan_duration_in_days, return_date)
VALUES (9, 1, 2, '2024-01-15', 14, '2024-01-29'),
       (10, 2, 3, '2024-03-10', 10, '2024-03-20'),
       (11, 4, 1, '2023-11-05', 30, '2023-12-05');

---------------------------------------------------------------------------------------------
---------------------------------------------------------------------------------------------
---------------------------------------------------------------------------------------------
---------------------------------------------------------------------------------------------

/*
-- Представление сводной информации по просроченным книгам для каждого члена библиотеки.
CREATE OR REPLACE VIEW vw_member_overdue_summary AS
SELECT m.member_id,
       m.full_name,
       -- количество просроченных выдач книг
       (SELECT COUNT(*)
        FROM loans l1
        WHERE l1.member_id = m.member_id
          AND (COALESCE(l1.return_date, CURRENT_DATE) >
               (l1.loan_date + (l1.loan_duration_in_days * INTERVAL '1 day'))::date)) AS overdue_count,
       -- суммарные дни просрочки по всем выдачам до сегодня
       (SELECT COALESCE(SUM(((COALESCE(l2.return_date, CURRENT_DATE))::date
           - (l2.loan_date + (l2.loan_duration_in_days * INTERVAL '1 day'))::date)), 0)
        FROM loans l2
        WHERE l2.member_id = m.member_id
          AND (COALESCE(l2.return_date, CURRENT_DATE) >
               (l2.loan_date + (l2.loan_duration_in_days * INTERVAL '1 day'))::date)) AS total_overdue_days
FROM members m
WHERE EXISTS (SELECT 1
              FROM loans le
              WHERE le.member_id = m.member_id
                AND (COALESCE(le.return_date, CURRENT_DATE) >
                     (le.loan_date + (le.loan_duration_in_days * INTERVAL '1 day'))::date));
*/