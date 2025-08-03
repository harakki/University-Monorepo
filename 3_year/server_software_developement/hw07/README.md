# Задание

1. Изучить диаграмму классов и выделить классы-сущности и `value type`-классы.
2. Добавить в классы-сущности **поля-идентификаторы**.
3. Реализовать классы.
4. Отобразить объектную модель на **реляционную модель** и создать скрипты **миграции схемы базы данных** (база данных `PostgreSQL`).
5. Создать **сервис**, который позволит делать выборку заказов по **адресу доставки**, **временному интервалу**, **способу оплаты**, **имени пользователя**, **статусу оплаты** и **статусу заказа**.
6. Реализовать **интеграционные тесты** с использованием `Testcontainers`.

```mermaid
classDiagram
    Customer "1" -- "0..*" Order
    Customer ..> Address
Order "1" o-- "1..*" OrderDetail
Order "1" -- "1..*" Payment
Payment <|-- Cash
Payment <|-- Check
Payment <|-- Credit
OrderDetail ..> Quantity
OrderDetail "0..*" --> "1" Item
Item ..> Weight
Weight --|> Measurement
Quantity --|> Measurement

class Customer {
- name: String
- address: Address
 }
class Order {
- date: LocalDateTime
- status: String
 }
class Address {
- city: String
- street: String
- zipcode: String
}
class Measurement {
<<abstract>>
- name: String
- symbol: String
}
class OrderDetail {
- quantity: Quantity
- taxStatus: String
 }
class Payment {
<<abstract>>
- amount: float
}
class Quantity {
- value: Integer
}
class Item {
- shippingWeight: Weight
- description: String
 }
class Cash {
- cashTendered: float
}
class Check {
- name: String
- bankID: String
 }
class Credit {
- number: String
- type: String
- expDate: LocalDateTime
}
class Weight {
- value: BigDecimal
}
```
