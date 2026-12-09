# CRUD with admin and user roles
## Настройка подключения к БД
1. src/main/resources/application.properties.example скопировать в той же папке, копию переименовать в application.properties . Файл .example не меняем и не удаляем.
2. в файле application.properties значения переменных db.name, db.username, db.password заменить на свои

## Сборка
По умолчанию при каждой сборке - пересоздание таблиц (с удалением всех изменений, произошедших на предыдущей сборке) и внесение тестовых данных