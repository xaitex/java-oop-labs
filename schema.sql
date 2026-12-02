-- Практична робота №12 - збереження книг у базі даних (MySQL 8).
-- Одна таблиця для всіх класів ієрархії Book -> EBook, PaperBook, AudioBook; PaperBook -> Textbook.
-- Поле type - дискримінатор (назва конкретного класу), поля підкласів можуть бути NULL.

CREATE TABLE IF NOT EXISTS books (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    type             VARCHAR(20)   NOT NULL,
    title            VARCHAR(255)  NOT NULL,
    author           VARCHAR(255)  NOT NULL,
    year             INT           NOT NULL,
    price            DECIMAL(10, 2) NOT NULL,
    pages            INT           NOT NULL,
    genre            VARCHAR(20)   NOT NULL,
    quantity         INT           NOT NULL,
    file_format      VARCHAR(10)   NULL,
    file_size_mb     DOUBLE        NULL,
    cover_type       VARCHAR(20)   NULL,
    weight_grams     INT           NULL,
    narrator         VARCHAR(255)  NULL,
    duration_minutes INT           NULL,
    subject          VARCHAR(255)  NULL,
    grade_level      INT           NULL,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_books_type CHECK (type IN ('Book', 'EBook', 'PaperBook', 'AudioBook', 'Textbook')),
    CONSTRAINT chk_books_quantity CHECK (quantity > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
