-- INSERT
-- Добавление тестовой записи приложения

INSERT INTO apps (name, url, enabled, created_at)
VALUES (
    'Test Service',
    'https://example.com',
    TRUE,
    CURRENT_TIMESTAMP
)
ON CONFLICT DO NOTHING;


-- SELECT + WHERE
-- Вывод активных приложений

SELECT *
FROM apps
WHERE enabled = TRUE;


-- Вывод тестового приложения

SELECT *
FROM apps
WHERE name = 'Test Service';


-- SELECT + JOIN
-- Получение списка приложений и результатов их проверок

SELECT
    apps.name,
    health_checks.status,
    health_checks.reason,
    health_checks.response_time_ms,
    health_checks.checked_at
FROM apps
JOIN health_checks
    ON apps.id = health_checks.app_id
ORDER BY health_checks.checked_at DESC;


-- UPDATE
-- Изменение состояния тестового приложения

UPDATE apps
SET enabled = FALSE
WHERE name = 'Test Service';


-- Проверка изменения

SELECT *
FROM apps
WHERE name = 'Test Service';


-- Возвращение тестового приложения в активное состояние

UPDATE apps
SET enabled = TRUE
WHERE name = 'Test Service';


-- DELETE
-- Удаление только тестовой записи, если она не связана
-- с историей проверок

DELETE FROM apps
WHERE name = 'Test Service'
AND id NOT IN (
    SELECT app_id
    FROM health_checks
);


-- Подзапрос
-- Поиск приложений, у которых есть проверки со статусом DOWN

SELECT *
FROM apps
WHERE id IN (
    SELECT app_id
    FROM health_checks
    WHERE status = 'DOWN'
);


-- ТРАНЗАКЦИИ
-- Пример BEGIN и ROLLBACK
-- Изменение будет отменено

BEGIN;

UPDATE apps
SET enabled = FALSE
WHERE name = 'Test Service';

SELECT *
FROM apps
WHERE name = 'Test Service';

ROLLBACK;


-- 4.2. ТРАНЗАКЦИИ
-- Пример BEGIN и COMMIT
-- Изменение будет сохранено

BEGIN;

UPDATE apps
SET enabled = FALSE
WHERE name = 'Test Service';

COMMIT;


-- Возвращение тестовой записи в исходное состояние

UPDATE apps
SET enabled = TRUE
WHERE name = 'Test Service';


-- 4.2. УРОВЕНЬ ИЗОЛЯЦИИ
-- Пример использования READ COMMITTED

BEGIN TRANSACTION ISOLATION LEVEL READ COMMITTED;

SELECT *
FROM apps;

COMMIT;


-- 4.3. EXPLAIN ANALYZE
-- Анализ плана выполнения запроса истории проверок

EXPLAIN ANALYZE
SELECT *
FROM health_checks
WHERE app_id = 1
AND checked_at >= CURRENT_TIMESTAMP - INTERVAL '1 day';


-- 4.3. ИНДЕКСЫ
-- Создание индекса для поиска проверок по приложению и времени

CREATE INDEX IF NOT EXISTS idx_health_checks_app_checked_at
ON health_checks (app_id, checked_at);


-- Проверка использования индекса

EXPLAIN ANALYZE
SELECT *
FROM health_checks
WHERE app_id = 1
AND checked_at >= CURRENT_TIMESTAMP - INTERVAL '1 day';

