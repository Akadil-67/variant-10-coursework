# Тапсырыс пен төлем сервисі

Spring Boot жобасы тапсырыстарды тіркеуге, қарауға, күйін өзгертуге және төлеуге арналған. Тапсырыс сервисінің REST API-ы v1 және v2 нұсқаларын қолдайды. Төлемді бөлек демо сервис өңдейді.

## Талаптар

- JDK 17 немесе одан жаңа үйлесімді JDK.
- Apache Maven 3.9+. Алғашқы іске қосу кезінде Maven тәуелділіктерді жүктейді.
- 8081 және 8083 порттары бос болуы тиіс. Екі сервис деректі жедел жадта сақтайды, сондықтан дерекқор орнату қажет емес. Қайта іске қосқанда демо деректері өшеді.

```text
java -version
mvn -version
```

## Іске қосу

1. Жоба бумасынан бірінші терминалда төлем сервисін қосыңыз.

   ```sh
   cd payment-service
   mvn spring-boot:run
   ```

2. Жоба бумасынан екінші терминалда тапсырыс сервисін қосыңыз.

   ```sh
   cd order-service
   mvn spring-boot:run
   ```

3. [Swagger UI](http://localhost:8083/swagger-ui.html) ашып, жоғарғы мәзірден **v2** тобын таңдаңыз. Тапсырыс сервисі 8083, төлем сервисі 8081 портында жұмыс істейді.

## API-ді Swagger UI арқылы тексеру

1. **POST /api/v2/orders** ашып, **Try it out** түймесін басыңыз.
2. Төмендегі JSON-ды енгізіп, **Execute** түймесін басыңыз. Жауап **201 Created** болады. Жауаптағы `id` мәнін алыңыз.

   ```json
   {
     "firstName": "Асан",
     "lastName": "Омар",
     "item": "Кітап",
     "quantity": 1
   }
   ```

3. **POST /api/v2/orders/{id}/pay** бөлімінде сол `id` мәнін беріңіз. Демо төлем үшін жауап **200**, ал тапсырыс күйі **PAID** болады.

v1 толық атты `customer` арқылы, ал v2 аты мен тегін `firstName` және `lastName` арқылы береді. Мүмкін жауап кодтары мен DTO мысалдары [v1 OpenAPI](http://localhost:8083/v3/api-docs/v1) және [v2 OpenAPI](http://localhost:8083/v3/api-docs/v2) құжаттарында көрсетілген.

## Жоба құрылымы

| Бума | Мазмұны |
|---|---|
| `order-service/src/main/java/com/example/orders/api/` | v1/v2 контроллерлері, сұраныс және жауап DTO-лары, қате өңдегіші |
| `order-service/src/main/java/com/example/orders/service/` | Тапсырыс логикасы, жедел жадтағы репозиторий және төлем порты |
| `order-service/src/main/java/com/example/orders/domain/` | Тапсырыс пен оның күйлері |
| `order-service/src/main/java/com/example/orders/integration/` | Сыртқы төлем адаптері және оның ішкі DTO-лары |
| `payment-service/` | Демо төлем сервисі |
| `docs/adr/` | Архитектуралық шешімдер мен сәйкестік тексерісі |

## Тесттер

Жоба түбірінен іске қосыңыз. Бұл тесттер үшін екі сервисті бөлек қосу қажет емес.

```sh
mvn -f order-service/pom.xml test
```

## Құжаттама картасы

| Құжат | Қандай сұраққа жауап береді? | Қайда орналасқан? |
|---|---|---|
| README | Жобаны қалай іске қосамын және тексеремін? | Осы файл |
| Service Javadoc | Бизнес әдісі не істейді, қандай параметр алады және қандай қате бере алады? | [OrderService.java](order-service/src/main/java/com/example/orders/service/OrderService.java) |
| Controller Javadoc | Әр HTTP операциясы ішкі кодта қалай қолданылады? | [v1 контроллері](order-service/src/main/java/com/example/orders/api/v1/OrderControllerV1.java), [v2 контроллері](order-service/src/main/java/com/example/orders/api/v2/OrderControllerV2.java) |
| Swagger/OpenAPI | Клиент қандай сұраныс жібере алады және не алады? | [Swagger UI](http://localhost:8083/swagger-ui.html), OpenAPI топтары |
| ADR | Төлемге адаптер мен ақаудан қорғау неге енгізілді? | [ADR-003](docs/adr/ADR-003.md), [кодпен сәйкестік](docs/adr/verification.md) |
| Конфигурация | Төлем адресі, тайм-аут пен retry қай жерде бапталады? | [application.yml](order-service/src/main/resources/application.yml), [payment application.properties](payment-service/src/main/resources/application.properties) |

[ADR бумасы](docs/adr/) және [бұрынғы интеграция құжаты](Integration_Section.docx).

## Variant 10 — asynchronous payment

From the extracted project root, start the existing payment-service on 8081 and order-service on 8083 in separate PowerShell windows using the commands above. In a third window run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\variant10-demo.ps1
```

This shows 202, operation ID reuse and polling until SUCCEEDED. In Swagger choose v3. Create a v3 order first; legacy order IDs belong to v1/v2. The editable diagram and the OpenAPI contract are in docs. The v3 implementation uses a single JVM and a local JSON queue with atomic replacement. Use a separate queue path for each instance; shared storage and multi-instance operation are outside this demo. The application has no authentication in this base project and is intended for a local lab.

## Практикалық жұмыс — №10 вариант (Тұрғанбай Ақәділ)

Бұл қосымша тапсырмада төлем провайдерінің сыртқы хабарлама пішімі өзгерген жағдай қарастырылады. Үзіліссіз жаңарту Blue-Green арқылы жоспарланған, ескі/жаңа форматтар `PaymentAdapter` шекарасында оқшауланады.

- ADR-006: `docs/adr/ADR-006-versioning-upgrade.md`
- PaymentAdapter жаңғырту жоспары: `docs/modernization-plan.md`
- UML Deployment Diagram (өңделетін Draw.io): `docs/diagrams/variant-10-blue-green.drawio`
- CI workflow: `.github/workflows/ci.yml`
- SemVer скрипті: `scripts/next-version.sh`
- Есеп және қорғау сөзі: `docs/variant-10-architecture-ci-report.docx`

GitHub Actions Maven verify, соңғы Conventional Commit хабарламасынан SemVer есептеу және нұсқасы көрсетілген JAR артефактілерін жүктеуді орындайды. CI тармағы мен Pull Request GitHub репозиторийіне push жасағаннан кейін ғана нақты іске қосылады. CD және трафик ауыстыруы осы практиканың жоспарлау деңгейінде қалады.

## Variant 10 CI demo
External payment format v2 is a breaking change, so SemVer must bump MAJOR.
