-- 1. авторы
CREATE TABLE authors
(
    author_id BIGSERIAL PRIMARY KEY,
    full_name TEXT NOT NULL UNIQUE,
    notes     TEXT CHECK (notes IS NULL OR notes != '')
);

-- 2. инфо по книгам
CREATE TABLE books
(
    book_id        BIGSERIAL PRIMARY KEY,
    title          TEXT               NOT NULL,
    author_id      INT                NOT NULL REFERENCES authors (author_id) ON DELETE RESTRICT,
    published_year INT CHECK (published_year > 0 AND published_year <= EXTRACT(YEAR FROM CURRENT_DATE)::INT),
    isbn           VARCHAR(13) UNIQUE NOT NULL,
    language       VARCHAR(2) CHECK (language IS NULL OR language != ''),
    notes          TEXT CHECK (notes IS NULL OR notes != '')
);

-- 3. физические копии книг
CREATE TABLE copies
(
    copy_id        BIGSERIAL PRIMARY KEY,
    book_id        BIGINT NOT NULL REFERENCES books (book_id) ON DELETE RESTRICT,
    inventory_code BIGINT NOT NULL UNIQUE,
    status         TEXT   NOT NULL DEFAULT 'available' CHECK (status IN ('available', 'on_loan', 'lost', 'damaged'))
);

-- 4. членство в библиотеке
CREATE TABLE members
(
    member_id         BIGSERIAL PRIMARY KEY,
    full_name         TEXT               NOT NULL,
    birth_date        DATE               NOT NULL,
    email             TEXT UNIQUE,
    phone_number      VARCHAR(16) UNIQUE NOT NULL,
    membership_status TEXT               NOT NULL DEFAULT 'active' CHECK (membership_status IN ('active', 'paused', 'terminated')),
    notes             TEXT CHECK (notes IS NULL OR notes != ''),
    CHECK (DATE_PART('year', AGE(birth_date)) >= 7)
);

-- 5. выдача книг членам библиотеки
CREATE TABLE loans
(
    loan_id               BIGSERIAL PRIMARY KEY,
    copy_id               BIGINT NOT NULL REFERENCES copies (copy_id) ON DELETE RESTRICT,
    member_id             BIGINT NOT NULL REFERENCES members (member_id) ON DELETE RESTRICT,
    loan_date             DATE   NOT NULL DEFAULT CURRENT_DATE,
    loan_duration_in_days INT    NOT NULL CHECK (loan_duration_in_days > 0 AND loan_duration_in_days <= 365),
    return_date           DATE,
    CHECK (return_date IS NULL OR (return_date >= loan_date AND return_date <= CURRENT_DATE)),
    CHECK (loan_date <= CURRENT_DATE)
);

-- индексация
CREATE INDEX idx_books_author_id ON books (author_id);
CREATE INDEX idx_members_status ON members (membership_status);
CREATE INDEX idx_copies_book_status ON copies (book_id, status);
CREATE INDEX idx_loans_copy_id ON loans (copy_id);
CREATE INDEX idx_loans_member_id ON loans (member_id);
CREATE INDEX idx_members_email ON members (email);
CREATE INDEX idx_members_phone_number ON members (phone_number);

-- Вывести количество экземпляров каждой книги, которые в данный момент находятся в статусе 'доступна'.
SELECT b.book_id,
       b.title,
       COUNT(c.copy_id) FILTER (WHERE c.status = 'available') AS available_copies
FROM books b
         LEFT JOIN copies c ON c.book_id = b.book_id
GROUP BY b.book_id, b.title
ORDER BY available_copies DESC, b.title;

-- Вывести авторов и количество выпущенных книг (доступных в библиотеке) при условии, что они выпустили от 1 книги.
SELECT a.author_id,
       a.full_name,
       COUNT(b.book_id) AS books_count
FROM authors a
         JOIN books b ON b.author_id = a.author_id
GROUP BY a.author_id, a.full_name
HAVING COUNT(b.book_id) >= 1
ORDER BY books_count DESC, a.full_name;

-- Вывести список членов библиотеки, у которых в данный момент есть книга и вывести ее название.
SELECT m.member_id,
       m.full_name                                                                         AS member_name,
       m.phone_number                                                                      AS member_phone_number,
       b.book_id,
       b.title                                                                             AS book_title,
       (l.loan_date + (l.loan_duration_in_days * INTERVAL '1 day'))::date                  AS due_date,
       ((l.loan_date + (l.loan_duration_in_days * INTERVAL '1 day'))::date - CURRENT_DATE) AS days_left
FROM loans l
         JOIN members m ON m.member_id = l.member_id
         JOIN copies c ON c.copy_id = l.copy_id
         JOIN books b ON b.book_id = c.book_id
WHERE l.return_date IS NULL
ORDER BY m.full_name, l.loan_date;

-- Вывести топ-10 читателей зв год, которые взяли наибольшее количество книг.
SELECT m.member_id,
       m.full_name,
       COUNT(l.loan_id)             AS loans_count,
       AVG(l.loan_duration_in_days) AS avg_loan_duration
FROM members m
         JOIN loans l ON l.member_id = m.member_id
         JOIN copies c ON c.copy_id = l.copy_id
WHERE l.loan_date >= (CURRENT_DATE - INTERVAL '1 year')
GROUP BY m.member_id
ORDER BY loans_count DESC
LIMIT 10;

-- Представление действующих выдач книг с информацией о времени возврата.
CREATE OR REPLACE VIEW vw_active_loans AS
SELECT l.loan_id,
       m.member_id,
       m.full_name                                                        AS member_name,
       m.phone_number                                                     AS member_phone_number,
       b.book_id,
       b.title                                                            AS book_title,
       l.loan_date,
       l.loan_duration_in_days,
       (l.loan_date + (l.loan_duration_in_days * INTERVAL '1 day'))::date AS due_date
FROM loans l
         JOIN members m ON m.member_id = l.member_id
         JOIN copies c ON c.copy_id = l.copy_id
         JOIN books b ON b.book_id = c.book_id
WHERE l.return_date IS NULL;

-- Представление самых популярных книг по количеству выданных экземпляров.
CREATE OR REPLACE VIEW vw_popular_books AS
SELECT t.*,
       RANK() OVER (ORDER BY t.total_loans DESC, t.unique_readers DESC) AS popularity_rank
FROM (SELECT a.author_id,
             a.full_name                                                                        AS author_name,
             b.book_id,
             b.title                                                                            AS book_title,
             COUNT(l.loan_id)                                                                   AS total_loans,
             COUNT(DISTINCT l.member_id)                                                        AS unique_readers,
             AVG(l.loan_duration_in_days)::numeric(10, 2)                                       AS avg_loan_duration,
             MAX(l.loan_date)                                                                   AS last_loan_date,
             COALESCE(SUM(CASE WHEN c.status IN ('available', 'on_loan') THEN 1 ELSE 0 END), 0) AS overall_copies,
             COALESCE(SUM(CASE WHEN c.status = 'available' THEN 1 ELSE 0 END), 0)               AS available_copies,
             COALESCE(SUM(CASE WHEN c.status = 'on_loan' THEN 1 ELSE 0 END), 0)                 AS on_loan_copies
      FROM books b
               JOIN authors a ON a.author_id = b.author_id
               LEFT JOIN copies c ON c.book_id = b.book_id
               LEFT JOIN loans l ON l.copy_id = c.copy_id
      GROUP BY b.book_id, b.title, a.author_id, a.full_name) t;
