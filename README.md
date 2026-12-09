# WishlistOtusAutomation

UI-автотесты для приложения [WishList App](https://wishlist.otus.kartushin.su/wishlists/) (домашнее задание OTUS).

Стек: **Java 17+**, **Maven**, **TestNG**, **Selenium 4**, **WebDriverManager**, **log4j2**, паттерн **Page Object**.

## Требования

- JDK 17 или новее
- Apache Maven 3.8+
- Google Chrome (для локального запуска с `browser=chrome`)
- Firefox (опционально, для `browser=firefox`)

## Быстрый старт

```bash
mvn test
```

По умолчанию: Chrome в headless, базовый URL из `src/test/resources/config.properties`.

Логи пишутся в консоль и в файл `logs/wishlist-tests.log`.

## Конфигурация

Файл `src/test/resources/config.properties`:

| Свойство | Описание | Пример |
|---|---|---|
| `baseUrl` | Базовый URL SPA | `https://wishlist.otus.kartushin.su` |
| `browser` | Браузер: `chrome` или `firefox` | `chrome` |
| `headless` | Без UI | `true` |
| `remoteUrl` | URL Selenium Grid / RemoteWebDriver; пусто = локально | `http://localhost:4444/wd/hub` |
| `explicitWaitSeconds` | Явное ожидание | `20` |

Переопределение через Maven:

```bash
mvn test -Dbrowser=firefox -Dheadless=true
mvn test -DremoteUrl=http://localhost:4444/wd/hub -Dbrowser=chrome
mvn test -DbaseUrl=https://wishlist.otus.kartushin.su
```

## Структура проекта

```
src/test/java/ru/otus/wishlist/
  config/     — чтение config.properties
  driver/     — фабрика WebDriver (local / remote, chrome / firefox)
  pages/      — Page Object (BasePage + страницы приложения)
  tests/      — TestNG-тесты
  utils/      — уникальные тестовые данные
src/test/resources/
  config.properties
  log4j2.xml
  testng.xml
```

## Критические сценарии (5)

1. **Landing** — анонимный заход на `/wishlists/` → редирект на `/login`
2. **Auth** — регистрация уникального пользователя + вход
3. **Create wishlist** — создание списка желаний
4. **Add gift** — добавление подарка (цена &gt; 0) и резервирование
5. **Delete wishlist** — удаление списка

Тесты независимы: каждый регистрирует своего пользователя и по возможности удаляет созданные списки.

## Чеклист требований OTUS

| Требование | Реализация |
|---|---|
| Java + Maven | `pom.xml`, Java 17 |
| TestNG / JUnit | TestNG + `testng.xml` |
| log4j2 (файл + консоль) | `src/test/resources/log4j2.xml` → `logs/wishlist-tests.log` |
| Код в Git | этот репозиторий |
| Page Object | пакет `pages`, все страницы наследуют `BasePage` |
| Java Code Conventions + Javadoc | публичные типы/методы задокументированы |
| WebDriverManager | `DriverFactory` |
| (*) Cross-browser | `browser=chrome\|firefox` |
| (*) Remote WebDriver | `remoteUrl` в конфиге / `-DremoteUrl=...` |
| 4–5 критических функциональностей | 5 сценариев выше |

## Замечания по приложению

- Редактирования списков/подарков в UI нет — вместо edit автоматизировано удаление.
- Поиск/фильтр/шаринг в UI отсутствуют.
- API отклоняет подарок с ценой `0` и без ссылки на магазин (хотя в UI поля помечены как необязательные) — в тестах всегда задаются цена &gt; 0 и валидный URL магазина.
- Логин выполняется по **имени пользователя**, не по email.
- В headless окно задаётся 1920×1080, иначе Bootstrap сворачивает навбар (&lt;992px).
