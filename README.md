# FreshMart Grocery Delivery System

A console-based grocery ordering and delivery system written in **Java 21**, built as Coursework 2 for *CI6115 Programming III* (Kingston University, via ESoft). It uses a layered, object-oriented design and enforces the business rules of the FreshMart case study (category discounts, tax, delivery fees, minimum order values, stock status and order cancellation).

## Features

**Administrator**
- Add, update and remove products
- Update stock quantity and stock status
- View inventory by category
- View all orders and update order status

**Customer**
- Register and log in with a NIC
- Browse products by category, or search by name or product ID
- Build a cart and place a delivery order (date and time slot)
- View order history and invoices
- Cancel an order before it is out for delivery
- Update account details

## Business rules

| Rule | Behaviour |
|------|-----------|
| Discount | Applied per category, only when that category's product total is **above LKR 10,000** |
| Tax | Calculated on the amount after discount |
| Delivery fee | One fee per order: the highest fee among the categories ordered |
| Minimum order | Each category in the cart must reach its own minimum order value |
| Stock | Reduced when an order is placed, restored when it is cancelled |
| Stock status | 0 = Out of Stock, 1–10 = Low Stock, above 10 = In Stock |
| Cancellation | Only before the status becomes *Out for Delivery*, and only by the owning customer |

| Category | Delivery fee (LKR) | Minimum order (LKR) | Discount | Tax |
|----------|-------------------:|--------------------:|---------:|----:|
| Vegetables | 300 | 2,000 | 5% | 5% |
| Fruits | 350 | 2,500 | 5% | 5% |
| Dairy | 400 | 3,000 | 8% | 8% |
| Household Essentials | 500 | 4,000 | 10% | 10% |

## Project structure

```
FreshMartGrocery/
├── src/
│   ├── models/          Data classes and enums (User, Admin, Customer, Product, Order, OrderItem, Invoice, Category, ...)
│   ├── services/        Business logic (ProductService, CustomerService, OrderService, BillingService)
│   ├── userInterface/   Console menus (Main, AdminMenu, CustomerMenu, ConsoleHelper)
│   └── utils/           Helpers (InputValidator, IdGenerator, DateUtil)
├── screenshots/         Test and output screenshots
└── README.md
```

## Object-oriented concepts used

- **Encapsulation**: private fields with getters and setters
- **Inheritance and abstraction**: abstract `User` with `Admin` and `Customer` subclasses
- **Polymorphism**: overridden `getRole()` and `toString()`
- **Enums with data and behaviour**: `Category`, `StockStatus`, `OrderStatus`, `DeliveryTimeSlot`
- **Generics**: `ConsoleHelper.chooseFromList<T>`
- **Method overloading**: `searchProducts(keyword)` and `searchProducts(keyword, category)`
- **Composition and dependency injection**: `Order` contains `OrderItem`s; `OrderService` receives a `BillingService`
- **Collections**: `TreeMap` (products), `HashMap` (customers), `LinkedHashMap` (orders, cart), `EnumMap` (category subtotals), `ArrayList` (order items)

## Getting started

### Requirements
- JDK 21 or later
- VS Code with the *Extension Pack for Java*, or Eclipse

### Run in VS Code or Eclipse
1. Open the `FreshMartGrocery` folder.
2. Run `src/userInterface/Main.java`.

### Run from the command line
From the project root:

```bash
# Windows (PowerShell) / macOS / Linux
javac -d bin -sourcepath src src/userInterface/Main.java
java -cp bin userInterface.Main
```

## Demo accounts

Sample data is loaded each time the program starts (12 products, P001–P012).

| Role | Login |
|------|-------|
| Administrator | username `admin`, password `admin123` |
| Customer | NIC `912345678V` |

> These credentials are demo data for coursework. Data is kept in memory only, so everything resets when the program exits.

## Testing

31 manual console test cases (login, registration, product management, search, ordering and billing, cancellation) were run against the application, and all passed. Billing results were checked against hand calculations. The full test tables and screenshots are in the coursework report.

## Known limitations

- Data is stored in memory only (no file or database persistence)
- The admin password is visible while typing (`System.console().readPassword()` would hide it)
- No way to step back during order entry
- Console interface only

## Author

**S. Sasarish** (Student ID E157281), BSc top-up, Kingston University via ESoft

## Academic note

This project was submitted as coursework. If you are a student, do not copy it for your own submission.