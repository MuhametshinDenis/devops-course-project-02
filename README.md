![Баннер MiniMarket](assets/banner.png)

Это учебный интернет-магазин для практики DevOps. Пользователь может войти, просматривать каталог, открывать карточки товаров и пользоваться корзиной. Корзина хранится в браузере отдельно для каждого аккаунта. Администратор также может добавлять, редактировать и удалять товары из интерфейса магазина.

| Компонент | Стек и назначение |
| --- | --- |
| [Web](apps/web) | React, Vite, TypeScript, Axios, TanStack Query и компоненты [shadcn/ui](apps/web/src/components/ui) |
| [API](apps/api) | Java 21, Spring Boot, REST, cookie-сессии, роли `CUSTOMER` и `ADMIN` |
| PostgreSQL | Пользователи, сессии и товары. Схема базы описана в [миграциях Flyway](apps/api/src/main/resources/db/migration) |

## Локальный запуск

Понадобятся JDK 21, Node.js 24, pnpm 12.23.0, Git и Docker с Compose. Все команды ниже выполняй из корня репозитория.

```bash
cp -n .env.example .env
pnpm -C apps/web install --frozen-lockfile
```

В корневом `.env` замени `YOUR_PASSWORD` на локальный пароль и проверь параметры PostgreSQL. Для стандартного запуска база доступна на `localhost:5432`, а `API_URL` указывает на `http://localhost:8000`.

Запусти PostgreSQL и дождись готовности контейнера.

```bash
docker compose up -d --wait postgres
```

Запусти API и Web в двух терминалах. При первом запуске Gradle Wrapper скачает зависимости API. Flyway автоматически применит миграции при старте Spring Boot.

```bash
./apps/api/gradlew -p apps/api bootRun
```

```bash
pnpm -C apps/web dev
```

- [Магазин](http://localhost:5173)
- [Swagger UI](http://localhost:8000/docs) и [OpenAPI JSON](http://localhost:8000/docs-json)
- [HTTP-запросы для WebStorm](apps/api/http) и [порядок их выполнения](apps/api/README.md#http-запросы-в-webstorm)

При первом запуске выбери «Создать администратора» на экране входа или отправь `POST /init` с email и паролем длиной от 12 до 128 символов. Инициализируй магазин до открытия публичной регистрации. Первый аккаунт получает роль `ADMIN`. Если в базе уже есть пользователи, `POST /init` вернёт `409 Conflict`.

После успешного `POST /init` интерфейс автоматически выполняет вход. Если используешь API напрямую, вызови `POST /auth/sign-in` с теми же данными, чтобы получить cookie `__Host-sid`.

## Проверки

Линтеры, проверка форматирования и unit-тесты API, линтер Web и проверка типов запускаются без PostgreSQL.

```bash
./apps/api/gradlew -p apps/api lint unitTest
pnpm -C apps/web lint
pnpm -C apps/web exec tsc -b
```

Для автоматического форматирования Java-кода выполни `./apps/api/gradlew -p apps/api format`. Подробности есть в [README API](apps/api/README.md#качество-кода).

Для полного набора тестов API создай отдельную базу. При использовании Compose эту команду достаточно выполнить один раз.

```bash
docker compose exec postgres sh -c 'createdb -U "$POSTGRES_USER" minimarket_test'
```

Задай `TEST_DATABASE_URL` по образцу `DATABASE_URL` из `.env`, заменив имя базы на `minimarket_test`. При запуске интеграционного теста Flyway применит миграции к тестовой базе.

```bash
DATABASE_URL="${TEST_DATABASE_URL:?Укажи адрес тестовой базы}" ./apps/api/gradlew -p apps/api test
```

## Docker

[Docker Compose](docker-compose.yml) запускает PostgreSQL 17 и сохраняет данные в томе `postgres_data`. API и Web запускаются на хосте. Vite проксирует запросы `/api` на адрес из `API_URL`, убирая префикс `/api`.

```bash
docker compose ps
docker compose logs -f postgres
```

Чтобы остановить базу с сохранением данных, выполни `docker compose stop postgres`. Для повторного запуска используй `docker compose up -d --wait postgres`.

Собрать исполняемый JAR API и статические файлы Web можно из корня репозитория.

```bash
./apps/api/gradlew -p apps/api bootJar
pnpm -C apps/web build
```

Результаты сборки находятся в `apps/api/build/libs/` и `apps/web/dist/`.
