# MiniMarket API

REST API учебного магазина на Java 21 и Spring Boot. Пользователи, сессии и товары хранятся в PostgreSQL. Spring JDBC выполняет запросы к базе, Flyway применяет миграции при запуске приложения.

## Локальный запуск

Понадобятся JDK 21 и PostgreSQL. Для запуска базы из [compose.yml](../../compose.yml) установи Docker с Compose. Gradle Wrapper входит в проект.

**1. Настрой подключение.** Из корня репозитория создай `.env`, если его ещё нет.

```bash
cp -n .env.example .env
```

В созданном `.env` замени `YOUR_PASSWORD` на локальный пароль. Для запуска API на хосте и PostgreSQL в Compose оставь `DATABASE_HOST=localhost` и `DATABASE_PORT=5432`. В Compose порт хоста задан в `compose.yml`. Если меняешь его, обнови и `DATABASE_PORT`.

| Переменная | Назначение |
| --- | --- |
| `DATABASE_USER`, `DATABASE_PASSWORD`, `DATABASE_NAME` | Пользователь, пароль и имя базы, которые Compose задаёт при первом запуске PostgreSQL. |
| `DATABASE_URL` | Адрес подключения API. В шаблоне собирается из переменных `DATABASE_*`. Поддерживаются схемы URL `postgres://` и `postgresql://`. |
| `APPLICATION_API_PORT` | Порт HTTP-сервера. По умолчанию `8000`. |
| `API_URL` | Внешний адрес API для проверки источника запросов на запись. При смене порта обнови и этот адрес. |

Spring загружает корневой `.env` при запуске из корня проекта или из `apps/api`. Переменные окружения процесса имеют приоритет над файлом.

**2. Запусти PostgreSQL** из корня репозитория.

```bash
docker compose up -d postgres
docker compose exec postgres pg_isready -h 127.0.0.1 -p 5432
```

Дождись сообщения `accepting connections`. Если используешь существующий сервер, укажи его адрес и учётные данные в `.env`. База должна существовать до запуска API.

**3. Запусти API** из корня репозитория.

```bash
cd apps/api
./gradlew bootRun
```

На Windows используй `gradlew.bat` вместо `./gradlew`. При первом запуске Gradle скачает зависимости. После сообщения `Started ApiApplication` открой [Swagger UI](http://localhost:8000/docs) или [OpenAPI JSON](http://localhost:8000/docs-json).

Остановить API можно через `Ctrl+C`. Чтобы остановить PostgreSQL с сохранением данных, выполни `docker compose stop postgres` из корня репозитория.

## Миграции PostgreSQL

Flyway запускается автоматически при старте API, включая запуск через `bootRun` и исполняемый JAR. Отдельной задачи Gradle для миграций в проекте нет.

1. При первом запуске [V1__minimarket.sql](src/main/resources/db/migration/V1__minimarket.sql) создаёт таблицы `users`, `sessions` и `products`.
2. При следующих запусках Flyway проверяет историю и применяет новые миграции по порядку. У пользователя базы должны быть права на создание и изменение объектов в целевой схеме.
3. Для изменения структуры добавь новый SQL-файл в [каталог миграций](src/main/resources/db/migration/), например `V2__add_product_category.sql`. Уже применённые файлы оставляй без изменений. Перезапусти API и проверь журнал Flyway.

Проверить историю в базе Compose можно из корня репозитория.

```bash
docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank"'
```

## Первый вход и проверка API

На пустой базе сначала создай администратора. Если в таблице `users` уже есть хотя бы одна запись, `POST /init` вернёт `409 Conflict`. Пароль при создании аккаунта должен содержать от 12 до 128 символов.

Выполни команды в отдельном терминале. Пример использует локальные тестовые данные и порт `8000`.

```bash
api=http://localhost:8000
credentials='{"email":"admin@example.test","password":"local-test-password"}'

curl -i -H 'Content-Type: application/json' -d "$credentials" "$api/init"
curl -i -c cookies.txt -H 'Content-Type: application/json' -d "$credentials" "$api/auth/sign-in"
curl -i -b cookies.txt "$api/me"
curl -i -b cookies.txt "$api/products"
curl -i -b cookies.txt -c cookies.txt -X POST "$api/auth/sign-out"
```

`POST /init` возвращает профиль администратора с кодом `201`. Вход через `POST /auth/sign-in` устанавливает cookie `__Host-sid` на 7 дней. Выход отзывает сессию и очищает cookie. Для HTTP-клиента, который требует HTTPS для cookie с флагом `Secure`, используй [примеры WebStorm](http/) с явным заголовком `Cookie`.

| Маршрут | Доступ |
| --- | --- |
| `POST /init` | Первый администратор в пустой базе |
| `POST /auth/sign-up` | Регистрация покупателя с ролью `CUSTOMER` и создание сессии |
| `POST /auth/sign-in` | Вход по email и паролю |
| `GET /me`, `POST /auth/sign-out` | Действующая сессия |
| `GET /products`, `GET /products/{id}` | `CUSTOMER` или `ADMIN` |
| `POST /products`, `PATCH /products/{id}`, `DELETE /products/{id}` | Только `ADMIN` |

Цена `priceMinor` задаётся целым числом в минимальных единицах валюты. При обновлении товара пропущенный `imageUrl` сохраняет прежнее значение, а `null` удаляет ссылку. Актуальный контракт с форматами полей и кодами ответов доступен в [OpenAPI JSON](http://localhost:8000/docs-json).

## Swagger UI и OpenAPI

После запуска API открой [Swagger UI](http://localhost:8000/docs). Если изменил `APPLICATION_API_PORT`, подставь свой порт. Интерфейс загружает [OpenAPI JSON](http://localhost:8000/docs-json) с того же сервера. Оба адреса доступны без входа.

В Swagger UI можно посмотреть параметры маршрута, обязательные поля, примеры JSON, коды ответов и требования к сессии. В разделе **Schemas** собраны модели запросов и ответов.

### Как выполнить запрос

1. На пустой базе сначала выполни `POST /init` с email и паролем администратора. Если аккаунт уже есть, переходи к входу.
2. Открой **Authentication → POST /auth/sign-in**, нажми **Try it out** и укажи свои данные в теле запроса. Для локального примера из раздела выше подойдут такие значения.

   ```json
   {
     "email": "admin@example.test",
     "password": "local-test-password"
   }
   ```

3. Нажми **Execute**. При успешном входе сервер вернёт `200 OK` и профиль пользователя. Браузер сохранит cookie `__Host-sid` из заголовка `Set-Cookie` и отправит её с последующими запросами к этому API.
4. Открой **Users → GET /me** и нажми **Try it out → Execute**, чтобы проверить профиль и роль. Затем вызови **Products → GET /products**. Для запроса `GET /products/{id}` скопируй UUID из поля `id` одного из товаров.
5. Заверши сеанс через **Sessions → POST /auth/sign-out**. Успешный ответ `204 No Content` означает, что сессия отозвана.

Для входа через Swagger UI используй `POST /auth/sign-in`. Поле **Authorize** для `sessionCookie` не позволяет вручную установить cookie с флагом `HttpOnly`. Если защищённый маршрут возвращает `401`, проверь, что используешь тот же адрес, что и при входе. Для cookie с флагом `Secure` открывай API через `http://localhost` при локальной разработке или через HTTPS. Код `403` при записи означает, что запрос отклонён из-за роли или источника запроса.

### Как обновить документацию

Springdoc генерирует OpenAPI 3.0 по контроллерам, DTO и аннотациям работающего приложения. Адреса Swagger UI и JSON заданы в [application.yaml](src/main/resources/application.yaml). Название API и схему cookie-сессии задаёт [OpenApiConfiguration](src/main/java/github/devops/course/api/infra/OpenApiConfiguration.java). Файл [schema.json](schema.json) хранит исходный контракт для сравнения.

1. Опиши назначение маршрута через `@Operation`, ответы и ошибки через `@ApiResponse`, а поля DTO через `@Schema`. Для защищённой операции укажи `@SecurityRequirement(name = "sessionCookie")`. Для регистрации, входа и выхода опиши заголовок `Set-Cookie`.
2. Обнови [HTTP-примеры](http/) в файле соответствующего модуля и перезапусти API. Если запускаешь JAR, сначала пересобери его через `./gradlew bootJar`.
3. Проверь изменения в `/docs-json` и выполни запрос через Swagger UI. Сверь код ответа и тело с описанием операции.

## HTTP-запросы в WebStorm

В HTTP Client выбери окружение `local` из [http-client.env.json](http/http-client.env.json). В нём заданы адрес API и тестовые учётные данные. Если меняешь порт, обнови значение `api` в этом файле.

| Модуль | Запросы |
| --- | --- |
| [users.http](http/users.http) | Создание первого администратора и чтение профиля |
| [auth.http](http/auth.http) | Вход администратора и регистрация покупателя |
| [products.http](http/products.http) | Создание, редактирование, чтение и удаление товаров. Проверка запрета на удаление для покупателя |
| [sessions.http](http/sessions.http) | Выход администратора и покупателя |

Запускай запросы по одному. Обработчики сохраняют `adminCookie`, `customerCookie` и `productId` через `client.global`. Эти переменные доступны в других файлах HTTP Client до перезапуска IDE. После выхода для повторного использования cookie войди заново.

Чтобы проверить весь сценарий на пустой базе, выполни запросы в таком порядке.

1. В `users.http` создай администратора. В `auth.http` войди под его учётной записью.
2. В `products.http` создай товар и измени его цену. В `sessions.http` заверши сессию администратора.
3. В `auth.http` зарегистрируй покупателя. В `users.http` запроси его профиль.
4. В `products.http` запроси каталог и карточку товара. Попробуй удалить товар от имени покупателя и проверь ответ `403 Forbidden`. В `sessions.http` заверши сессию покупателя.
5. Повторно выполни вход администратора из `auth.http`, удали товар в `products.http` и заверши сессию в `sessions.http`.

## Качество кода

Из `apps/api` запускай проверки Java-кода без PostgreSQL.

```bash
./gradlew lint
```

Команда проверяет `src/main/java` и `src/test/java`. Spotless сверяет форматирование с Google Java Format в стиле AOSP, [Checkstyle](config/checkstyle/checkstyle.xml) проверяет именование, импорты и сложность методов, [PMD](config/pmd/ruleset.xml) ищет потенциальные ошибки и нарушения практик Java.

Чтобы применить форматирование и повторить проверки, выполни команды по порядку.

```bash
./gradlew format
./gradlew lint
```

Отчёты Checkstyle и PMD доступны в `build/reports/checkstyle/` и `build/reports/pmd/`. Полная проверка `./gradlew check` также запускает тесты, включая интеграционный тест с PostgreSQL.

## Тесты и сборка

Запусти unit-тесты из `apps/api` без PostgreSQL. Они проверяют сервисы, права доступа, валидацию и обработку JSON без запуска Spring Boot.

```bash
./gradlew unitTest
```

Отчёт находится в `build/reports/tests/unitTest/index.html`. Задача `test` запускает весь набор, включая интеграционный тест.

Тест `contextLoads` запускает контекст Spring и применяет миграции. Используй отдельную тестовую базу. Для PostgreSQL в Compose создай её один раз из корня репозитория.

```bash
docker compose exec postgres sh -c 'createdb -U "$POSTGRES_USER" minimarket_test'
```

В каталоге `apps/api` задай `TEST_DATABASE_URL` с адресом тестовой базы. Для локального Compose используй параметры подключения из `.env` и замени имя базы на `minimarket_test`.

```bash
DATABASE_URL="${TEST_DATABASE_URL:?Укажи адрес тестовой базы}" ./gradlew test
```

Отчёт Gradle доступен в `build/reports/tests/test/index.html`. Для проверки HTTP-маршрутов используй [сценарий в WebStorm](#http-запросы-в-webstorm).

Собрать и запустить исполняемый JAR из `apps/api` можно так.

```bash
./gradlew bootJar
java -jar build/libs/api-0.0.1-SNAPSHOT.jar
```

## Структура проекта

- [modules](src/main/java/github/devops/course/api/modules) — аккаунты, сессии, вход, авторизация и каталог. Контроллеры обрабатывают HTTP-запросы, сервисы реализуют бизнес-логику, репозитории обращаются к PostgreSQL.
- [infra](src/main/java/github/devops/course/api/infra) — подключение к базе, настройка Jackson и публикация OpenAPI.
- [shared](src/main/java/github/devops/course/api/shared) — общие компоненты, включая хеширование паролей.
- [AGENTS.md](AGENTS.md) — правила архитектуры и изменения HTTP-контракта.
