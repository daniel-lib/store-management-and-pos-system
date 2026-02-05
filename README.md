# POS System

A SME business store management & Point-of-Sale system built with Spring Boot 3, Java Swing, and SQLite.

## Features

- **Inventory Management**: Hierarchical categories, item registration, batch tracking
- **Stock Management**: Multiple batches per item with different prices
- **Sales Processing**: Checkout, cart management, receipt generation
- **User Management**: Role-based access control (OWNER, CASHIER)
- **Reports**: Inventory and sales reports with filtering
- **Modern UI**: FlatLaf theme for professional appearance

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+ (for building from source)

### Running the Application

Download the latest release JAR and run:

```bash
java -jar pos-system-1.0.0.jar
```

### Building from Source

```bash
git clone <repository-url>
cd pos-system
mvn clean package
java -jar target/pos-system-1.0.0.jar
```

## First-Time Setup

1. Launch the application
2. Complete store initialization (name, logo, currency)
3. Create your first user account
4. Start using the system!

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **UI**: Java Swing with FlatLaf 3.2.5
- **Database**: SQLite 3.44.0
- **ORM**: Hibernate with Spring Data JPA
- **Security**: BCrypt password hashing
- **Testing**: JUnit 5, Mockito, jqwik (property-based testing)

## Architecture

The application follows a layered architecture:

- **UI Layer**: Swing components (Spring-managed beans)
- **Service Layer**: Business logic with transaction management
- **Repository Layer**: Spring Data JPA repositories
- **Database Layer**: SQLite embedded database

## Key Features

### Inventory Management
- Hierarchical categories (TopLevel → SubCategory)
- Item registration with barcode/QR code support
- Batch tracking with unique identifiers
- Price variations per batch

### Sales Processing
- Cart management with batch selection
- Automatic inventory deduction
- Receipt generation

### User Management
- Role-based access control
- Privilege system (ITEM_REGISTER, ITEM_RESTOCK, PROCESS_SALE, MANAGE_USERS)
- BCrypt password hashing
- Optional authentication

### Reporting
- Inventory reports with stock levels
- Sales reports with date filtering
- Export capabilities (CSV/PDF)

## Testing

Run all tests:

```bash
mvn test
```

The project includes:
- Unit tests for service layer
- Property-based tests for correctness properties
- Integration tests for end-to-end workflows

## Future Enhancements

The service layer is designed for reusability and can be extended with:
- REST API for web/mobile clients
- Telegram Bot integration
- Multi-store support
- Cloud synchronization
- Advanced analytics
- Complete Barcode scanning support

## Support

For issues, questions, or contributions, please refer to the documentation or contact the development team.

## Version History

### 1.0.0 (Initial Release)
- Complete POS functionality
- Inventory and stock management
- Sales processing
- User management with RBAC
- Reporting capabilities
