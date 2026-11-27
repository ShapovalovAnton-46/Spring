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
