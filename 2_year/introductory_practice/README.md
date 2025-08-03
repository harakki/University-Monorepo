# [Котировки криптовалют] Ознакомительная практика (4 семестр)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](../../LICENSE)

Программа для отображения последних данных о котировках криптовалют на основе CoinMarketCap API.

## Подготовка к работе и запуск

Для использования программы рекомендуется инициализировать виртуальную среду `venv` и установить зависимости.

```shell
# Инициализация окружения venv
python3 -m venv .venv

# Для Linux/macOS/любой-другой-POSIX-системы
source .venv/bin/activate
# Для Windows
.\.venv\Scripts\activate.bat

# Установка зависимостей
pip install -r requirements.txt
```

Для запуска программы необходимо выполнить:

```shell
python3 main.py
```

> [!IMPORTANT]  
> Для получения НЕ тестовых данных по криптовалютам необходимо добавить в код **API-ключ**, а также **изменить адрес сервера** в соответствии с [данным руководством](https://coinmarketcap.com/api/documentation/v1/#section/Quick-Start-Guide).

## Лицензия

Смотрите файл [LICENSE](../../LICENSE) для получения информации о лицензионных правах и ограничениях.
