# ApartmentRental

Навчальний Spring Boot-застосунок для теми «Оренда квартир».

## Технології
- Java 17
- Spring Boot 3.5.7
- Spring Web
- Thymeleaf
- Maven

## Запуск
1. Відкрийте папку проєкту в IntelliJ IDEA як Maven-проєкт.
2. Дочекайтеся завантаження залежностей.
3. Запустіть `ApartmentRentalApplication.java`.
4. Відкрийте http://localhost:8080/.

## Можливості
- Перегляд квартир.
- Пошук за адресою/назвою, кількістю кімнат, максимальною ціною та мінімальною площею.
- Додавання, редагування та видалення оголошень.
- Fake Repository: дані зберігаються в пам'яті та скидаються після перезапуску.

## Демонстрація Spring
- `@Controller`: `ApartmentController`
- `@Service`: `ApartmentService`
- `@Repository`: `ApartmentRepository`
- `@Component`: `ApartmentValidator`, `BeanScopeDemo`
- `@Bean`: `AppConfig`
- Singleton: `RentalSettings`
- Prototype: `ApartmentSearchParameters`
- Constructor injection: конструктори `ApartmentService` та `ApartmentController`
- Setter injection: `ApartmentService.setRentalSettings`
- Field injection: поле `ApartmentService.apartmentValidator`

Під час запуску в консолі мають з'явитися:
- `Singleton: true`
- `Prototype: true`

## Вимоги до рівня представлення (лабораторна робота)
- Контролер `ApartmentController` передає дані в Thymeleaf-шаблони; HTML формується на сервері.
- `apartments.html` використовує `th:if`, `th:unless` та Elvis-оператор `?:` для умовного відображення.
- `apartments.html` використовує `th:switch` разом із `th:case` для вибору тексту за кількістю кімнат.
- `th:each` перебирає список квартир і створює HTML-картку для кожної квартири.
- Захист від XSS: динамічні значення виводяться через `th:text`, а значення форм - через `th:field`. Ці механізми екранують HTML-символи. У шаблонах не використовується `th:utext`, який виводить вміст без HTML-екранування.
- Аутентифікація та авторизація не реалізовані, оскільки для цієї лабораторної вони не вимагаються.

### Перевірка XSS-захисту
Під час створення квартири можна ввести в поле опису тестовий рядок `<script>alert('XSS')</script>`. Після збереження він має відображатися як звичайний текст, а JavaScript не повинен виконуватися. Це працює завдяки використанню `th:text` замість `th:utext`.
