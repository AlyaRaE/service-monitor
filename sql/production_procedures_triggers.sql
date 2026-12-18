-- Процедура расчета процента доступности приложения.
-- Доступность рассчитывается по истории проверок UP и DOWN.

CREATE OR REPLACE FUNCTION calculate_uptime(
    p_app_id BIGINT
)
RETURNS NUMERIC(5,2)
LANGUAGE plpgsql
AS $$
DECLARE
total_checks INTEGER;
    successful_checks INTEGER;
    result NUMERIC(5,2);
BEGIN
SELECT COUNT(*),
       COUNT(*) FILTER (WHERE status = 'UP')
INTO total_checks, successful_checks
FROM health_checks
WHERE app_id = p_app_id;

IF total_checks = 0 THEN
        RETURN 0;
END IF;

    result := successful_checks * 100.0 / total_checks;

RETURN ROUND(result, 2);
END;
$$;


-- Функция для записи изменений в журнал.

CREATE OR REPLACE FUNCTION log_table_changes()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO backup_log (
            table_name,
            operation,
            record_id,
            details
        )
        VALUES (
            TG_TABLE_NAME,
            'INSERT',
            NEW.id,
            'Добавлена запись'
        );

RETURN NEW;

ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO backup_log (
            table_name,
            operation,
            record_id,
            details
        )
        VALUES (
            TG_TABLE_NAME,
            'UPDATE',
            NEW.id,
            'Изменена запись'
        );

RETURN NEW;

ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO backup_log (
            table_name,
            operation,
            record_id,
            details
        )
        VALUES (
            TG_TABLE_NAME,
            'DELETE',
            OLD.id,
            'Удалена запись'
        );

RETURN OLD;
END IF;

RETURN NULL;
END;
$$;

-- Триггер аудита таблицы apps.

DROP TRIGGER IF EXISTS trg_apps_audit ON apps;

CREATE TRIGGER trg_apps_audit
    AFTER INSERT OR UPDATE OR DELETE
                    ON apps
                        FOR EACH ROW
                        EXECUTE FUNCTION log_table_changes();


-- Триггер аудита таблицы app_users.

DROP TRIGGER IF EXISTS trg_app_users_audit ON app_users;

CREATE TRIGGER trg_app_users_audit
    AFTER INSERT OR UPDATE OR DELETE
                    ON app_users
                        FOR EACH ROW
                        EXECUTE FUNCTION log_table_changes();

-- Проверка процедуры расчета доступности.

SELECT id, name, calculate_uptime(id) AS uptime_percent
FROM apps;

-- Проверка журнала изменений.

SELECT *
FROM backup_log
ORDER BY created_at DESC;
