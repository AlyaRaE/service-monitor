BEGIN;


-- 5.1. Модификация существующей таблицы health_checks
-- Добавление поля для хранения причины ошибки.
-- Если поле уже существует, повторно оно не добавляется.

ALTER TABLE health_checks
ADD COLUMN IF NOT EXISTS error_reason TEXT;


-- Добавление ограничения на время ответа.
-- Время ответа не должно быть отрицательным.
-- NOT VALID позволяет применить ограничение к новым изменениям,
-- не проверяя сразу все старые записи.

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_health_checks_response_time'
    ) THEN
        ALTER TABLE health_checks
        ADD CONSTRAINT chk_health_checks_response_time
        CHECK (response_time_ms >= 0) NOT VALID;
    END IF;
END $$;


-- 5.2. Создание новой таблицы backup_log
-- Таблица предназначена для хранения информации
-- о выполненных операциях и изменениях данных.

CREATE TABLE IF NOT EXISTS backup_log (
    id SERIAL PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    record_id INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details TEXT
);


-- Ограничение на тип операции.
-- Разрешены INSERT, UPDATE, DELETE.

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_backup_log_operation'
    ) THEN
        ALTER TABLE backup_log
        ADD CONSTRAINT chk_backup_log_operation
        CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE'));
    END IF;
END $$;


-- Индекс для быстрого поиска записей журнала по таблице.

CREATE INDEX IF NOT EXISTS idx_backup_log_table_name
ON backup_log (table_name);


-- 5.3. Проверка структуры после миграции

SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'health_checks'
ORDER BY ordinal_position;


SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'backup_log'
ORDER BY ordinal_position;


-- Сохранение изменений

COMMIT;