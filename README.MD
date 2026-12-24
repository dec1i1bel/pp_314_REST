# CRUD with admin and user roles
## Настройка подключения к БД
1. создать .env по env.example

## Запуск
По умолчанию при каждой сборке - пересоздание таблиц (с удалением всех изменений, произошедших на предыдущей сборке) и внесение тестовых данных

### Docker
```terminaloutput
docker compose down -v
docker compose up -d --wait
```
