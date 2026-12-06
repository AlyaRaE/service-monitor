# Service Monitor

Service Monitor - приложение для мониторинга доступности
веб-сервисов на Java и Spring Boot.

## Технологии

- Java 17
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Spring Security
- Maven
- REST API

## Возможности

- Добавление приложений для мониторинга
- Автоматическая проверка доступности
- Определение статусов UP и DOWN
- Сохранение истории проверок
- Обработка ошибок соединения и таймаутов
- Расчёт процента доступности
- Получение периодов недоступности
- Авторизация пользователей
- Разграничение прав ADMIN и USER

## Запуск проекта

1. Установить JDK 17 или новее.
2. Установить PostgreSQL.
3. Создать базу данных service_monitor.
4. Скопировать application-example.properties
   в application.properties.
5. Заполнить настройки подключения к PostgreSQL
   и пароли пользователей.
6. Открыть проект в IntelliJ IDEA.
7. Запустить ServiceMonitorApplication.java.

## API

POST /api/admin/apps

GET /api/apps

GET /api/apps/{id}/status

GET /api/stats/uptime

GET /api/stats/downtimes

## База данных

SQL-скрипт создания таблиц находится в папке sql.

## Авторизация

ADMIN - управление приложениями.

USER - просмотр приложений и статистики.
