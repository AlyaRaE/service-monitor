# Настройки базы данных
$Database = "service_monitor"
$DbUser = "postgres"
$DbHost = "localhost"
$DbPort = "5432"

# Пароль PostgreSQL
$env:PGPASSWORD = "12345"

# Папка для резервных копий
$BackupFolder = Join-Path $PSScriptRoot "backups"

if (!(Test-Path $BackupFolder)) {
    New-Item -ItemType Directory -Path $BackupFolder | Out-Null
}

# Имя файла резервной копии
$Date = Get-Date -Format "yyyy-MM-dd_HH-mm-ss"
$BackupFile = Join-Path $BackupFolder "service_monitor_$Date.sql"

# Начало резервного копирования
$StartTime = Get-Date

# Выполнение pg_dump
pg_dump `
    -h $DbHost `
    -p $DbPort `
    -U $DbUser `
    -d $Database `
    -F p `
    -f $BackupFile

# Результат
$EndTime = Get-Date
$Duration = [int](($EndTime - $StartTime).TotalSeconds)

if ($LASTEXITCODE -eq 0) {
    $Status = "SUCCESS"
    $Size = (Get-Item $BackupFile).Length
    Write-Host "Резервная копия создана: $BackupFile"
    Write-Host "Размер: $Size байт"
    Write-Host "Время выполнения: $Duration секунд"
} else {
    $Status = "FAILED"
    $Size = 0
    Write-Host "Ошибка резервного копирования"
}

# Запись результата в журнал базы данных
$Details = "Backup status: $Status; Size: $Size bytes; Duration: $Duration seconds; File: $BackupFile"

$Sql = "INSERT INTO backup_log (table_name, operation, details) VALUES ('database_backup', 'INSERT', '$Details');"

psql `
    -h $DbHost `
    -p $DbPort `
    -U $DbUser `
    -d $Database `
    -c $Sql

# Удаление пароля из переменной окружения
Remove-Item Env:PGPASSWORD
