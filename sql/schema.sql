-- ============================================================
--  Library Management System — Database Schema
--  Group: Simpsons Rule | ECCI/ECSI 3205
-- ============================================================

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- ── authors ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS authors (
    author_id   INT          AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    nationality VARCHAR(100) DEFAULT NULL,
    bio         TEXT         DEFAULT NULL
) ENGINE=InnoDB;

-- ── genres ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS genres (
    genre_id    INT          AUTO_INCREMENT PRIMARY KEY,
    genre_name  VARCHAR(100) NOT NULL UNIQUE,
    description TEXT         DEFAULT NULL
) ENGINE=InnoDB;

-- ── books ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS books (
    book_id       INT           AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255)  NOT NULL,
    author_id     INT           NOT NULL,
    genre_id      INT           NOT NULL,
    isbn          VARCHAR(20)   UNIQUE NOT NULL,
    total_copies  INT           NOT NULL DEFAULT 1,
    avail_copies  INT           NOT NULL DEFAULT 1,
    status        ENUM('Available','Borrowed','Reserved') NOT NULL DEFAULT 'Available',
    added_date    DATE          DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_book_author FOREIGN KEY (author_id) REFERENCES authors(author_id) ON DELETE RESTRICT,
    CONSTRAINT fk_book_genre  FOREIGN KEY (genre_id)  REFERENCES genres(genre_id)   ON DELETE SET NULL,
    CONSTRAINT chk_copies     CHECK (avail_copies >= 0 AND avail_copies <= total_copies)
) ENGINE=InnoDB;

-- ── members ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS members (
    member_id     INT          AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(200) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone         VARCHAR(20)  DEFAULT NULL,
    national_id   VARCHAR(50)  NOT NULL UNIQUE,
    member_type   ENUM('Student','Staff','Public') NOT NULL DEFAULT 'Student',
    join_date     DATE         DEFAULT (CURRENT_DATE),
    password_hash VARCHAR(255) NOT NULL,
    salt          VARCHAR(64)  NOT NULL,
    is_active     TINYINT(1)   NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- ── roles & admin users ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS admin_users (
    admin_id      INT          AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(80)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salt          VARCHAR(64)  NOT NULL,
    full_name     VARCHAR(200) NOT NULL,
    role          ENUM('ADMIN','LIBRARIAN') NOT NULL DEFAULT 'LIBRARIAN',
    is_active     TINYINT(1)   NOT NULL DEFAULT 1,
    last_login    DATETIME     DEFAULT NULL
) ENGINE=InnoDB;

-- ── transactions ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS transactions (
    txn_id        INT  AUTO_INCREMENT PRIMARY KEY,
    book_id       INT  NOT NULL,
    member_id     INT  NOT NULL,
    borrow_date   DATE NOT NULL DEFAULT (CURRENT_DATE),
    due_date      DATE NOT NULL,
    return_date   DATE DEFAULT NULL,
    processed_by  INT  DEFAULT NULL,          -- admin_id who processed it
    status        ENUM('Active','Returned','Overdue') NOT NULL DEFAULT 'Active',
    CONSTRAINT fk_txn_book    FOREIGN KEY (book_id)      REFERENCES books(book_id)           ON DELETE RESTRICT,
    CONSTRAINT fk_txn_member  FOREIGN KEY (member_id)    REFERENCES members(member_id)        ON DELETE RESTRICT,
    CONSTRAINT fk_txn_admin   FOREIGN KEY (processed_by) REFERENCES admin_users(admin_id)     ON DELETE SET NULL
) ENGINE=InnoDB;

-- ── audit_log ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_log (
    log_id      INT           AUTO_INCREMENT PRIMARY KEY,
    action      VARCHAR(100)  NOT NULL,
    performed_by VARCHAR(100) NOT NULL,
    details     TEXT          DEFAULT NULL,
    log_time    DATETIME      DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ── INDEXES ──────────────────────────────────────────────────
CREATE INDEX idx_books_title   ON books(title);
CREATE INDEX idx_books_status  ON books(status);
CREATE INDEX idx_txn_status    ON transactions(status);
CREATE INDEX idx_txn_member    ON transactions(member_id);
CREATE INDEX idx_txn_book      ON transactions(book_id);
CREATE INDEX idx_member_email  ON members(email);

-- ============================================================
--  SEED DATA
-- ============================================================
INSERT INTO genres (genre_name, description) VALUES
('Programming',       'Books on software development and coding'),
('Database',          'Books on database design and SQL'),
('Software Engineering','Books on software architecture and design'),
('Networking',        'Books on computer networks and protocols'),
('Mathematics',       'Books on algorithms and discrete mathematics'),
('Systems',           'Books on operating systems and computer architecture'),
('Fiction',           'Literary fiction and novels');

INSERT INTO authors (first_name, last_name, nationality) VALUES
('James',   'Gosling',       'Canadian'),
('Robert',  'Martin',        'American'),
('Ramez',   'Elmasri',       'American'),
('Andrew',  'Hunt',          'American'),
('Thomas',  'Cormen',        'American'),
('Andrew',  'Tanenbaum',     'Dutch'),
('Abraham', 'Silberschatz',  'American');

INSERT INTO books (title, author_id, genre_id, isbn, total_copies, avail_copies, status) VALUES
('Introduction to Java Programming', 1, 1, '978-0-07-222420-4', 3, 3, 'Available'),
('Clean Code',                        2, 3, '978-0-13-235088-4', 2, 2, 'Available'),
('Database System Concepts',          3, 2, '978-0-07-352332-3', 4, 4, 'Available'),
('The Pragmatic Programmer',          4, 1, '978-0-13-595705-9', 2, 2, 'Available'),
('Introduction to Algorithms',        5, 5, '978-0-26-204630-5', 3, 3, 'Available'),
('Computer Networks',                 6, 4, '978-0-13-212695-3', 2, 2, 'Available'),
('Operating System Concepts',         7, 6, '978-1-11-806333-0', 2, 2, 'Available'),
('Design Patterns',                   2, 3, '978-0-20-163361-5', 1, 1, 'Available');

-- Default admin (password: Admin@1234 — will be replaced by app on first run)
-- SHA-256 hash stored; real app uses PasswordUtil to generate proper hash+salt
INSERT INTO admin_users (username, password_hash, salt, full_name, role) VALUES
('admin',
 '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918',
 'defaultsalt',
 'Librarian Admin',
 'ADMIN');
