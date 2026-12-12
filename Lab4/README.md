# ApartmentRental — лабораторна робота №4

**Тема:** RESTful вебсервіси  
**Основа:** проєкт Spring Boot `ApartmentRental` з лабораторної роботи №3.

У проєкті збережено предметну область «Оренда квартир», модель `Apartment`, репозиторій у пам'яті, сервіс, валідацію та попередній Thymeleaf-інтерфейс. Для лабораторної №4 додано окремий REST-рівень за адресою `/api/v1/apartments`.

## 1. Технології

- Java 17;
- Spring Boot 3.5.7;
- Spring Web (REST-контролер та HTTP-відповіді);
- Thymeleaf (збережений інтерфейс із лабораторної №3);
- Springdoc OpenAPI + Swagger UI;
- zjsonpatch для застосування JSON Patch за RFC 6902;
- Jackson для JSON та JSON Merge Patch за RFC 7386;
- Maven та JUnit 5 / MockMvc для інтеграційних тестів.

## 2. Запуск проєкту

Потрібні JDK 17 або новіший та Maven 3.9+.

1. Розпакуйте архів і відкрийте папку `Lab3` в IntelliJ IDEA як Maven-проєкт.
2. Дочекайтеся завантаження залежностей Maven.
3. Запустіть `src/main/java/com/example/apartmentrental/ApartmentRentalApplication.java` або виконайте з термінала в папці `Lab3`:

   ```bash
   mvn spring-boot:run
   ```

4. Після запуску сервер слухає `http://localhost:8080`.

Дані тестових квартир завантажуються в пам'ять під час створення репозиторію. Це Fake Repository із лабораторної №3: дані не зберігаються після перезапуску застосунку.

## 3. OpenAPI та Swagger UI

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI YAML: <http://localhost:8080/openapi.yaml>
- Автоматично згенерована OpenAPI JSON-специфікація: <http://localhost:8080/v3/api-docs>

Swagger UI налаштовано показувати `src/main/resources/static/openapi.yaml`. Файл можна також імпортувати в Swagger Editor або безпосередньо в Postman. Специфікація описує операції, призначення та параметри, схеми запитів/відповідей і коди HTTP.

## 4. REST API

Базова адреса: `http://localhost:8080/api/v1/apartments`.

| HTTP | Endpoint | Призначення | Основні успішні коди |
|---|---|---|---|
| GET | `/api/v1/apartments` | Список квартир, фільтри, сортування, пагінація | `200 OK` |
| POST | `/api/v1/apartments` | Створити квартиру | `201 Created` + `Location` |
| GET | `/api/v1/apartments/{id}` | Отримати квартиру за ID | `200 OK` |
| PUT | `/api/v1/apartments/{id}` | Повністю замінити редаговані поля | `200 OK` |
| PATCH | `/api/v1/apartments/{id}` | Частково оновити через JSON Patch або Merge Patch | `200 OK` |
| DELETE | `/api/v1/apartments/{id}` | Видалити квартиру | `204 No Content` |

### Модель Apartment

| Поле | Тип | Правило |
|---|---|---|
| `id` | integer | Генерується сервером, незмінний |
| `title` | string | Обов'язкове, не порожнє |
| `address` | string | Обов'язкове, не порожнє |
| `description` | string або null | Опис оголошення |
| `price` | number | Обов'язкове, більше нуля |
| `rooms` | integer | Обов'язкове, не менше 1 |
| `area` | number | Обов'язкове, більше нуля |
| `floor` | integer | Обов'язкове, не менше 0 |
| `furnished` | boolean | Чи є меблі; за замовчуванням `false` |

### Фільтрація, сортування та пагінація

`GET /api/v1/apartments` підтримує параметри:

- `location` — пошук підрядка в назві або адресі, без урахування регістру;
- `rooms` — точна кількість кімнат;
- `minPrice`, `maxPrice` — нижня та верхня межі ціни;
- `minArea`, `maxArea` — межі площі;
- `furnished` — `true` або `false`;
- `page` — номер сторінки, починаючи з `0`;
- `size` — кількість елементів від `1` до `100`;
- `sortBy` — одне з полів `id`, `title`, `address`, `price`, `rooms`, `area`, `floor`;
- `sortDirection` — `asc` або `desc`.

Приклад:

```http
GET http://localhost:8080/api/v1/apartments?location=Київ&rooms=2&page=0&size=5&sortBy=price&sortDirection=asc
```

Відповідь містить `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.

### JSON Patch — RFC 6902

Надсилайте `PATCH` із заголовком `Content-Type: application/json-patch+json`. Підтримуються операції `add`, `remove`, `replace`, `move`, `copy`, `test`. Поле `id` змінювати не можна.

```http
PATCH http://localhost:8080/api/v1/apartments/1
Content-Type: application/json-patch+json
```

```json
[
  { "op": "replace", "path": "/price", "value": 19000 },
  { "op": "add", "path": "/description", "value": "Оновлений опис" }
]
```

### JSON Merge Patch — RFC 7386

Надсилайте `PATCH` із заголовком `Content-Type: application/merge-patch+json`. Передані значення замінюються; об'єкти зливаються рекурсивно; поле зі значенням `null` видаляється з JSON-представлення. Поле `id` змінювати не можна.

```http
PATCH http://localhost:8080/api/v1/apartments/1
Content-Type: application/merge-patch+json
```

```json
{
  "price": 19000,
  "furnished": false,
  "description": null
}
```

## 5. HTTP-коди та формат помилок

| Код | Коли повертається |
|---|---|
| `200 OK` | Успішний GET, PUT або PATCH |
| `201 Created` | Квартиру створено; присутній заголовок `Location` |
| `204 No Content` | Квартиру видалено; тіло відповіді порожнє |
| `400 Bad Request` | Некоректний JSON, параметри запиту або порушення правил валідації |
| `404 Not Found` | Квартиру з указаним ID не знайдено |
| `405 Method Not Allowed` | HTTP-метод не підтримується для ресурсу |
| `415 Unsupported Media Type` | Передано непідтримуваний Content-Type для операції |
| `500 Internal Server Error` | Непередбачена помилка сервера |

Помилки REST API повертаються у структурованому форматі:

```json
{
  "timestamp": "2026-12-12T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Квартиру з id=999 не знайдено.",
  "path": "/api/v1/apartments/999"
}
```

## 6. Тестування через Postman

У папці `postman` містяться:

- `ApartmentRental-Lab4.postman_collection.json` — колекція з 10 запитів та автоматичними перевірками;
- `ApartmentRental-Local.postman_environment.json` — локальне середовище з `baseUrl=http://localhost:8080`.

Порядок дій:

1. Запустіть застосунок.
2. Відкрийте Postman Desktop або Postman Web із Desktop Agent.
3. Натисніть **Import** та імпортуйте обидва JSON-файли з папки `postman`.
4. Виберіть середовище **ApartmentRental Local**.
5. Запустіть колекцію через **Run**. Запити виконуються послідовно; після POST ID зберігається у змінну `apartmentId`.
6. Перегляньте результати тестів у Collection Runner. У кожному запиті є перевірки HTTP-коду та відповідної структури/значень відповіді.

Колекція перевіряє: GET зі фільтрацією та пагінацією; POST (201); GET за ID (200); повторну фільтрацію створеного запису; PUT (200); JSON Patch (200); JSON Merge Patch (200); DELETE (204); GET видаленого запису (404); невалідне створення (400).

## 7. Автоматизовані інтеграційні тести

У директорії `src/test` знаходяться MockMvc-тести повного життєвого циклу REST-ресурсу, фільтрації, пагінації, обох PATCH-форматів, видалення та помилок валідації.

Запуск:

```bash
mvn test
```

## 8. Відповідність завданню лабораторної №4

| Вимога | Реалізація |
|---|---|
| RESTful вебсервіс | `ApartmentRestController`, `/api/v1/apartments` |
| CRUD для ресурсу | POST, GET, PUT, DELETE для `Apartment` |
| Фільтрація та пагінація | GET collection: `location`, `rooms`, межі ціни/площі, `furnished`, `page`, `size` |
| Часткове оновлення RFC 6902 | PATCH з `application/json-patch+json` |
| Часткове оновлення RFC 7386 | PATCH з `application/merge-patch+json` |
| Відповідні HTTP-коди | `RestExceptionHandler`, статуси контролера та Spring MVC |
| OpenAPI | `src/main/resources/static/openapi.yaml`, Swagger UI |
| Тестування Postman | `postman/ApartmentRental-Lab4.postman_collection.json` |

Аутентифікація та авторизація не додавалися, оскільки умова лабораторної роботи дозволяє не реалізовувати функції безпеки.

## 9. Що потрібно виконати вручну

Реєстрація акаунтів Swagger/Postman, встановлення Postman Desktop Agent або Postman Application та фактичний запуск колекції на вашому комп'ютері потребують дій у ваших облікових записах і локальному середовищі. Сам проєкт, OpenAPI-файл і колекція тестів підготовлені в цьому архіві; звіт Postman Runner з вашого середовища можна додати до звіту після запуску.
