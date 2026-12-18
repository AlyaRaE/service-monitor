-- Создание ролей пользователей базы данных.

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_roles WHERE rolname = 'monitor_admin'
    ) THEN
        CREATE ROLE monitor_admin LOGIN PASSWORD 'MonitorAdmin123';
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles WHERE rolname = 'monitor_reader'
    ) THEN
        CREATE ROLE monitor_reader LOGIN PASSWORD 'MonitorReader123';
    END IF;
END
$$;


-- Доступ к базе данных.

GRANT CONNECT ON DATABASE service_monitor TO monitor_admin;
GRANT CONNECT ON DATABASE service_monitor TO monitor_reader;


-- Доступ к схеме.

GRANT USAGE ON SCHEMA public TO monitor_admin;
GRANT USAGE ON SCHEMA public TO monitor_reader;


-- Администратор может читать и изменять данные.

GRANT SELECT, INSERT, UPDATE, DELETE
ON ALL TABLES IN SCHEMA public
TO monitor_admin;

GRANT USAGE, SELECT
ON ALL SEQUENCES IN SCHEMA public
TO monitor_admin;


-- Пользователь только читает данные.

GRANT SELECT
ON apps, health_checks, app_users, backup_log
TO monitor_reader;


-- Запрет прямого изменения таблиц для роли чтения.

REVOKE INSERT, UPDATE, DELETE
ON apps, health_checks, app_users, backup_log
FROM monitor_reader;


-- Проверка прав.

SELECT
    grantee,
    table_name,
    privilege_type
FROM information_schema.role_table_grants
WHERE grantee IN ('monitor_admin', 'monitor_reader')
ORDER BY grantee, table_name, privilege_type;
