# NEXORA Backend: Module 1, Product Management

A Spring Boot REST API that stores products in MySQL and supports **GET, POST, PUT and DELETE**. Every Java file has line-by-line comments, so read the code next to this guide.

---

## 1. What you need installed

| Tool | Check with | Why |
|---|---|---|
| JDK 17 or 21 | `java -version` | Spring Boot 3 needs Java 17 or newer |
| MySQL 8 | `mysql --version` | Stores the products |
| IntelliJ IDEA | | Runs Spring Boot and includes Maven |
| Postman | | Tests the API without a frontend |

You do not need to install Maven separately if you use IntelliJ.

---

## 2. Run it (step by step)

**Step 1: Start MySQL.**
- On Windows, open *Services* and start **MySQL80**, or start it from MySQL Workbench.
- On a Mac, run `brew services start mysql`.

You do NOT need to create the database. `createDatabaseIfNotExist=true` in the connection URL does it for you.

**Step 2: Set your MySQL password.** Open `src/main/resources/application.properties` and change `root` in this line to your real MySQL password:
```properties
spring.datasource.password=${DB_PASSWORD:root}
```

**Step 3: Open the project in IntelliJ.**
1. Choose File → Open → select the `nexora-backend` folder, the one containing `pom.xml`.
2. Wait for Maven to download the libraries. There's a progress bar at the bottom right, and the first time takes a few minutes.
3. Check File → Project Structure → SDK is set to 17 or 21.

**Step 4: Run it.** Open `NexoraBackendApplication.java` and click the green ▶ next to `main`.

**Step 5: Check the console.** It should end with lines like:
```
Inserted 12 sample products.
Tomcat started on port 8080 (http) with context path '/'
Started NexoraBackendApplication in 4.2 seconds
```

**Step 6: Quick test.** Open http://localhost:8080/api/products in your browser. You should see JSON.

To run from a terminal instead, use `mvn spring-boot:run` (needs Maven installed).

---

## 3. Folder structure (layered architecture)

```
src/main/java/com/nexora/backend/
├── NexoraBackendApplication.java   Starts everything
├── controller/
│   └── ProductController.java      HTTP layer: URLs, status codes, JSON in/out
├── service/
│   ├── ProductService.java         Business-logic contract (interface)
│   └── impl/ProductServiceImpl.java  Business rules + calls the repository
├── repository/
│   └── ProductRepository.java      Database access (Spring Data JPA)
├── entity/
│   └── Product.java                Java class ⇄ "products" table
├── dto/
│   ├── ProductRequest.java         JSON the client SENDS (with validation)
│   └── ProductResponse.java        JSON the API RETURNS
├── mapper/
│   └── ProductMapper.java          Converts DTO ⇄ Entity
├── exception/
│   ├── ResourceNotFoundException   → 404
│   ├── DuplicateResourceException  → 409
│   ├── BadRequestException         → 400
│   ├── ErrorResponse               Same JSON shape for every error
│   └── GlobalExceptionHandler      Turns exceptions into clean JSON
└── config/
    ├── CorsConfig.java             Lets the React app (port 5173) call the API
    └── DataSeeder.java             Inserts 12 sample products on first run
```

**Why layers?** Each layer has one job, like departments in a shop:
- the **controller** is the front desk (talks to customers),
- the **service** is the manager (applies the rules),
- the **repository** is the warehouse (stores and fetches things).

You can change one layer without breaking the others, and each one is easy to test on its own.

---

## 4. The API

Base URL: `http://localhost:8080/api`

| Method | URL | What it does | Success |
|---|---|---|---|
| GET | `/products` | List all products | 200 OK |
| GET | `/products?search=orbit` | Search name, brand and category | 200 OK |
| GET | `/products?category=audio` | Filter by category | 200 OK |
| GET | `/products?featured=true` | Only featured products | 200 OK |
| GET | `/products/{id}` | One product | 200 OK |
| POST | `/products` | Create a product | 201 Created |
| PUT | `/products/{id}` | Replace a product's details | 200 OK |
| DELETE | `/products/{id}` | Delete a product | 204 No Content |

---

## 5. Testing with Postman

**Fastest way:** in Postman, choose **File → Import** and pick `postman/NEXORA-Products.postman_collection.json`. Run the requests from top to bottom. Request 06 saves the new product's id automatically, so 07 and 08 use the right id.

**Manual way:** for each test below, pick the method, type the URL and click **Send**. For POST and PUT:
1. Open the **Body** tab.
2. Choose **raw**.
3. Choose **JSON** from the dropdown.
4. Paste the JSON.

### Test 1: GET all products
`GET http://localhost:8080/api/products` should return **200 OK** with a list of 12 products:
```json
[
  {
    "id": 1,
    "name": "Pulse ANC Headphones",
    "brand": "Nexora Audio",
    "category": "audio",
    "description": "Wireless over-ear headphones with adaptive noise cancelling, 40-hour battery life and plush memory-foam cushions.",
    "price": 12999.00,
    "originalPrice": 17999.00,
    "rating": 4.8,
    "reviewCount": 1284,
    "stock": 32,
    "badge": "Bestseller",
    "featured": true,
    "imageUrl": null,
    "createdAt": "2026-12-03T17:30:12.481",
    "updatedAt": "2026-12-03T17:30:12.481"
  },
  { "id": 2, "name": "Orbit Pro 5G Smartphone", "...": "..." }
]
```
Your timestamps will be different.

### Test 2: Search
`GET http://localhost:8080/api/products?search=orbit` should return **200 OK** with 3 products: Orbit Pro 5G Smartphone, Orbit Lite Smartphone and Orbit Fold X.

Also try `?category=audio`, which should return 3 products, and `?featured=true`, which should return 7.

### Test 3: GET one product
`GET http://localhost:8080/api/products/1` should return **200 OK** with one product object like the one in Test 1.

### Test 4: POST (create)
`POST http://localhost:8080/api/products` with this body:
```json
{
  "name": "Nova Tab 11",
  "brand": "Orbit",
  "category": "smartphones",
  "description": "11-inch tablet with a 120 Hz display and stylus support.",
  "price": 32999,
  "originalPrice": 36999,
  "rating": 4.5,
  "reviewCount": 0,
  "stock": 25,
  "badge": "New",
  "featured": false,
  "imageUrl": null
}
```
It should return **201 Created**. The **Headers** tab shows `Location: http://localhost:8080/api/products/13`, and the body is:
```json
{
  "id": 13,
  "name": "Nova Tab 11",
  "brand": "Orbit",
  "category": "smartphones",
  "description": "11-inch tablet with a 120 Hz display and stylus support.",
  "price": 32999,
  "originalPrice": 36999,
  "rating": 4.5,
  "reviewCount": 0,
  "stock": 25,
  "badge": "New",
  "featured": false,
  "imageUrl": null,
  "createdAt": "2026-12-03T17:41:05.112",
  "updatedAt": "2026-12-03T17:41:05.112"
}
```

### Test 5: PUT (update)
`PUT http://localhost:8080/api/products/13`. Send the same body as Test 4 with `"price": 29999`, `"stock": 20`, `"badge": "Sale"` and `"featured": true`.

It should return **200 OK** with the updated product. `updatedAt` changes, and `createdAt` stays the same.

PUT replaces all editable fields, so always send the complete product. A field you leave out becomes `null`, or its default value.

### Test 6: DELETE
`DELETE http://localhost:8080/api/products/13` should return **204 No Content** with an empty body.

Now `GET /api/products/13` returns 404, which proves the delete worked.

### Test 7: Errors (these SHOULD fail)

**Product does not exist:** `GET /api/products/999` should return **404 Not Found**:
```json
{
  "timestamp": "2026-12-03T17:45:00.123",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id 999",
  "path": "/api/products/999"
}
```

**Invalid data:** `POST /api/products` with this body:
```json
{ "name": "", "brand": "Orbit", "category": "Smart Phones", "price": -5, "stock": 10 }
```
It should return **400 Bad Request**:
```json
{
  "timestamp": "2026-12-03T17:46:00.456",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/products",
  "fieldErrors": {
    "name": "Product name is required",
    "category": "Category must be a lowercase slug like 'smartphones' or 'home-living'",
    "price": "Price must be greater than 0"
  }
}
```
The order of `fieldErrors` may differ.

**Business rule:** POST with `"price": 5000, "originalPrice": 4000` should return **400** with the message `"Original price must be greater than or equal to the selling price"`.

**Duplicate name:** POST a product named `"Pulse ANC Headphones"` should return **409 Conflict** with the message `"A product named 'Pulse ANC Headphones' already exists"`.

**Wrong id type:** `GET /api/products/abc` should return **400** with the message `"Invalid value 'abc' for parameter 'id'"`.

### Check the database
In MySQL Workbench or the terminal, run:
```sql
USE nexora_db;
SELECT id, name, price, stock FROM products;
```
You will see the same rows the API returns.

---

## 6. Dependency Injection (DI), explained

**The problem.** `ProductController` needs a `ProductService`, and `ProductServiceImpl` needs a `ProductRepository`. Without Spring you would write:
```java
ProductRepository repo = new ???();        // It's an interface: we can't create it ourselves!
ProductService service = new ProductServiceImpl(repo);
ProductController controller = new ProductController(service);
```
You would have to build every object, in the right order, everywhere. Each class would also be tied to one exact implementation.

**The Spring solution.** Spring has a container called the **ApplicationContext**. At startup it:
1. **Scans** your packages for `@RestController`, `@Service`, `@Repository`, `@Component` and `@Configuration`.
2. **Creates one object (a "bean")** of each, and keeps it in the container. It also generates the code for `ProductRepository`.
3. **Looks at each constructor.** `ProductServiceImpl(ProductRepository productRepository)` means "I need a ProductRepository", so Spring passes in the repository bean. This is **injection**.
4. Does the same for `ProductController(ProductService productService)`. Spring finds the bean that implements `ProductService`, which is `ProductServiceImpl`, and passes it in.

```
Spring container (ApplicationContext)
 ┌─────────────────────────────────────────────────────────┐
 │  ProductRepository bean ──injected into──► ProductServiceImpl bean
 │                                               │
 │                              injected into ───┘
 │                                    ▼
 │                          ProductController bean
 └─────────────────────────────────────────────────────────┘
```

**Why it is better:**
- **Loose coupling.** The controller only knows the `ProductService` interface, not which class does the work.
- **Easy testing.** In a unit test you can pass a fake service into the controller's constructor.
- **One shared object.** Beans are *singletons*: one instance is reused for every request, which saves memory.
- **Less code.** No `new` chains and no manual wiring.

**Why constructor injection?** You may see `@Autowired` written on fields in older tutorials. Constructor injection is the recommended style because:
- the fields can be `final`, so they can't change after creation;
- the class can't be created without its dependencies;
- tests can create it with plain `new`.

When a class has only one constructor, `@Autowired` is optional.

---

## 7. The complete request-response flow

Here's what happens when Postman sends `POST /api/products` with a JSON body:

```
 Postman / React
      │  1. HTTP request: POST /api/products  + JSON body
      ▼
 Embedded Tomcat (port 8080)
      │  2. Receives the raw HTTP request, hands it to Spring
      ▼
 DispatcherServlet  (Spring MVC's "front controller")
      │  3. Finds the method mapped to POST /api/products
      │     → ProductController.createProduct()
      │  4. Jackson converts the JSON body → ProductRequest object
      │  5. @Valid runs the validation rules
      │       ✗ fails → MethodArgumentNotValidException → GlobalExceptionHandler → 400 JSON
      ▼
 ProductController        (controller layer)
      │  6. Calls productService.createProduct(request)
      ▼
 ProductServiceImpl       (service layer, inside a @Transactional transaction)
      │  7. Business rules: duplicate name? (409)  originalPrice < price? (400)
      │  8. ProductMapper.toEntity(request) → Product entity
      │  9. Calls productRepository.save(product)
      ▼
 ProductRepository        (repository layer, Spring Data JPA)
      │ 10. Hibernate turns save() into SQL:
      │     INSERT INTO products (name, brand, ..., price, stock) VALUES (?, ?, ..., ?, ?)
      ▼
 MySQL (nexora_db.products)
      │ 11. Stores the row, generates id = 13
      ▲
      │ 12. Hibernate puts id 13 into the Product object and returns it
 ProductServiceImpl
      │ 13. Transaction COMMITS (changes become permanent)
      │ 14. ProductMapper.toResponse(saved) → ProductResponse
 ProductController
      │ 15. Builds ResponseEntity: status 201 + Location header + body
 DispatcherServlet
      │ 16. Jackson converts ProductResponse → JSON
      ▼
 Postman / React  ◄── 17. HTTP response: 201 Created + JSON
```

If ANY step throws an exception:
1. the transaction is rolled back, so nothing is saved;
2. Spring passes the exception to `GlobalExceptionHandler`;
3. the client gets the matching status code and the standard error JSON.

A GET request follows the same path. It skips validation, and the repository runs a `SELECT` instead of an `INSERT`.

---

## 8. Common errors and fixes

| You see | Meaning | Fix |
|---|---|---|
| `Access denied for user 'root'@'localhost'` | Wrong MySQL password | Fix `spring.datasource.password` |
| `Communications link failure` | MySQL isn't running | Start the MySQL service |
| `Port 8080 was already in use` | Another app is using 8080 | Stop it, or set `server.port=8081` |
| `release version 17 not supported` | Project SDK is older than 17 | File → Project Structure → SDK 17/21 |
| `Cannot resolve symbol 'springframework'` | Maven hasn't loaded yet | Maven tool window → ⟳ Reload |
| 415 Unsupported Media Type in Postman | Body isn't marked as JSON | Body → raw → **JSON** |
| 404 on every URL | Wrong URL | URLs start with `/api/products` |

If you see any other error, copy the **first red lines** of the console and send them to your mentor.

---

## 9. Connecting the React app (optional check)

With this backend running, start the `nexora-frontend` from Stage 1 (`npm run dev`). The products now come from MySQL instead of the mock data. To prove it, change a price in Postman and refresh the shop page.

Category tiles still use the frontend's sample list, because the categories API comes in a later module.
