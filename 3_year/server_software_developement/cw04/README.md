# Задание

Реализовать классы `Car`, `Person` и отобразить их на *реляционную модель*. Создать **скрипты миграции** схемы БД на `Liquibase`.

```mermaid
classDiagram
    Person "1" <--> "*" Car
    class Person {
        - name: String
        - age: age
    }
    class Car {
        - manufacturer: String
        - velocity: int
        - kmRun: int
    }
```
