# Account Service - Comprehensive Architecture & Design Analysis

## 1. DESIGN PATTERNS USED

### Architectural Patterns

#### **Layered Architecture (N-Tier)**
- Controller → Service → Repository → Database
- Clear separation of concerns
- Each layer has specific responsibilities

#### **Repository Pattern (Data Access Abstraction)**
- `AccountRepository` extends `JpaRepository`
- `TransactionRepository` extends `JpaRepository`
- Abstracts database operations from business logic

#### **Service Facade Pattern**
- `AccountServiceImpl` orchestrates business logic
- `TransactionServiceImpl` handles transaction recording
- Single point of entry for business operations

#### **DTO Pattern (Data Transfer Object)**
- `CreateAccountRequest`, `FundsRequest` (Input DTOs)
- `AccountResponse`, `TransactionResponse` (Output DTOs)
- Decouples entity model from API contracts

#### **Builder Pattern**
- Used in models and DTOs via Lombok `@Builder`
- Example: `Account.builder().name(...).build()`
- Provides fluent API for object construction

#### **Strategy Pattern (Implicit)**
- Different transaction types (DEPOSIT, WITHDRAWAL)
- `Transaction.TransactionType` enum with different behaviors
- Extensible for future transaction types

#### **Singleton Pattern**
- Spring `@Service`, `@Repository`, `@Configuration` beans
- Application context manages singleton instances
- Single instance per application lifecycle

#### **Template Method Pattern**
- `@PrePersist`, `@PreUpdate` lifecycle callbacks
- Define template for entity lifecycle
- Automatically called at specific points

---

## 2. SPRING FRAMEWORK ANNOTATIONS

### Core Framework
- `@SpringBootApplication` - Main entry point configuration
- `@Configuration` - Marks class as configuration source
- `@Component` - Generic Spring component
- `@Service` - Business logic component
- `@Repository` - Data access component
- `@RestController` - REST endpoint controller
- `@Controller` - MVC controller

### Request Mapping & HTTP
- `@RequestMapping("/accounts")` - Base path for endpoints
- `@GetMapping` - Maps HTTP GET requests
- `@PostMapping` - Maps HTTP POST requests
- `@PathVariable` - Extract path parameters ({id})
- `@RequestBody` - Bind request body to parameter
- `@Valid` - Enable JSR-380 validation on parameters

### Data Access (JPA/ORM)
- `@Entity` - Marks class as JPA entity
- `@Table(name = "...")` - Maps to database table
- `@Id` - Designates primary key field
- `@Column` - Column mapping with constraints
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` - Auto-increment IDs
- `@ManyToOne` - Many-to-one relationship mapping
- `@JoinColumn` - Foreign key column mapping
- `@Enumerated(EnumType.STRING)` - Enum to string mapping
- `@FetchType.LAZY` - Lazy loading strategy
- `@PrePersist`, `@PreUpdate` - Entity lifecycle callbacks

### Transaction Management
- `@Transactional` - Marks method as transactional
- `@Transactional(readOnly = true)` - Read-only transaction optimization

### Dependency Injection
- `@Autowired` - Auto-wire dependencies
- `@RequiredArgsConstructor` - Lombok constructor injection
- `@MockBean` - Mock beans in tests
- `@Mock` - Create mock objects
- `@InjectMocks` - Inject mocks into tested class

### Configuration & Properties
- `@Profile("test")` - Conditional bean based on active profile
- `@Bean` - Define Spring bean

### Testing
- `@ExtendWith(MockitoExtension.class)` - Enable Mockito in JUnit 5
- `@WebMvcTest` - Test web layer only
- `@BeforeEach` - Setup before each test method
- `@Test` - Mark method as test

### Validation (Jakarta Bean Validation)
- `@NotBlank` - Field cannot be null or blank
- `@NotNull` - Field cannot be null
- `@Email` - Email format validation
- `@Size(min, max)` - String length validation
- `@DecimalMin`, `@DecimalMax` - Numeric range validation

### Lombok Annotations
- `@Data` - Generates getters, setters, equals, hashCode, toString
- `@Builder` - Builder pattern implementation
- `@NoArgsConstructor` - No-arguments constructor
- `@AllArgsConstructor` - All-arguments constructor
- `@Slf4j` - Logger injection

---

## 3. SOLID PRINCIPLES & BEST PRACTICES

### ✅ Single Responsibility Principle (SRP)
Each class has a single, well-defined responsibility:
- **Controller**: Handle HTTP requests/responses only
- **Service**: Business logic and validation only
- **Repository**: Data access operations only
- **Entity**: Data model representation only
- **DTO**: Data transfer/serialization only

### ✅ Open/Closed Principle (OCP)
- Service interface `AccountService` abstracts implementation
- New transaction types can be added without changing existing code
- Extension points for future enhancements

### ✅ Liskov Substitution Principle (LSP)
- `AccountServiceImpl` can be substituted for `AccountService` interface
- Spring Data `JpaRepository` can be mocked/replaced in tests
- Contract adherence allows seamless substitution

### ✅ Interface Segregation Principle (ISP)
- `AccountService` interface has focused, cohesive methods
- DTOs define specific request/response contracts
- No unnecessary method dependencies

### ✅ Dependency Inversion Principle (DIP)
- Depends on abstractions (`AccountService` interface)
- Not on concrete implementations
- Dependency injection via constructor eliminates hard coupling

### Other Best Practices

#### Transaction Consistency
- `@Transactional` ensures ACID properties
- Atomic balance updates with transaction recording
- Rollback on error prevents inconsistent state

#### Performance Optimization
- `@Transactional(readOnly = true)` for read-only queries
- Lazy loading with `@FetchType.LAZY`
- Proper database indexing on foreign keys

#### Type Safety
- `BigDecimal` for monetary values (not float/double)
- Prevents rounding and precision errors
- Financial data integrity guaranteed

#### Immutability & Security
- Immutable DTOs with builders
- Entity builders for safe object construction
- No direct field mutation

#### Error Handling
- Centralized exception handling with `@RestControllerAdvice`
- Custom domain exceptions for specific errors
- Proper HTTP status codes for different scenarios

#### Code Quality
- Input validation at multiple layers
  - DTO level: Jakarta annotations
  - Service level: Business logic validation
  - Database level: Constraints
- Logging with SLF4J for debugging
- Clear, descriptive error messages

---

## 4. FRONTEND (Vue.js 3) - index.html

### Vue.js 3 Features Used

#### Composition API
- `createApp()` - Create Vue application
- `data()` - Define reactive state
- `methods` - Define component methods

#### Reactive Data Binding
```javascript
data() {
    return {
        currentUser: null,
        loading: false,
        message: null,
        history: [],
        form: { name: '', email: '', accountId: '' },
        operationForm: { amount: null, description: '' }
    };
}
```

#### Template Directives
- `v-if` / `v-else` - Conditional rendering
- `v-for` - List rendering with `key` binding
- `v-model` - Two-way data binding
- `v-model.number` - Type-bound binding
- `:class` - Dynamic CSS classes
- `@click` - Event handling
- `:disabled` - Property binding
- `{{ expression }}` - Interpolation

### Application State Management

```javascript
currentUser: null           // Current logged-in user object
showRegister: boolean       // Toggle between register/login views
activeTab: 'deposit'        // Active tab (deposit/withdraw)
loading: boolean            // Loading state for async operations
loadingHistory: boolean     // Loading state for history fetch
message: { type, text }     // Success/Error/Info messages
history: []                 // Transaction history array
form: {}                    // Form input fields (name, email, accountId)
operationForm: {}           // Deposit/Withdrawal form fields
apiUrl: '/api/accounts'     // Backend API endpoint base URL
```

### Core Methods

#### Authentication
- `register()` - Create new account via POST
- `login()` - Fetch existing account via GET
- `logout()` - Clear session and reset state

#### Operations
- `deposit()` - POST deposit operation
- `withdraw()` - POST withdraw operation
- `loadHistory()` - Fetch transaction history
- `refreshData()` - Reload account data from server

#### Utilities
- `formatDate()` - Format ISO timestamps to readable format
- Message display/clearing logic

### API Communication

```javascript
// Fetch-based HTTP requests
fetch(`${this.apiUrl}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
});

// Error handling
try {
    const response = await fetch(url);
    if (response.ok) {
        const data = await response.json();
        // Handle success
    } else {
        const error = await response.json();
        // Handle error
    }
} catch (error) {
    // Handle network error
}
```

### UI Components

#### Authentication Screen
- **Registration Form**: Name and email inputs
- **Login Form**: Account ID input
- Toggle between register/login views

#### Dashboard Screen
- **Account Info**: Display name, email, balance
- **Logout Button**: Clear session
- **Fund Operations**: Deposit/Withdraw forms with tabs
- **Transaction History**: List with details and formatting
- **Refresh Button**: Reload all data

#### Alert System
- Success messages (green background)
- Error messages (red background)
- Info messages (blue background)
- Auto-hide after 2 seconds

#### Loading States
- Disabled buttons during requests
- "Loading..." text on buttons
- Loading message in history section

### Styling Approach

#### Color Scheme
- Success: `#28a745` (green)
- Error: `#dc3545` (red)
- Info: `#0c5460` (blue)
- Primary: `#333` (dark gray)
- Secondary: `#555` (medium gray)
- Tertiary: `#999` (light gray)

#### Design Principles
- Classic, minimal aesthetic (no gradients or shadows)
- Clean, readable typography
- Whitespace and alignment
- Responsive mobile design

#### Responsive Design
```css
@media (max-width: 480px) {
    .container { padding: 20px; }
    h1 { font-size: 24px; }
}
```

### Features

- ✅ Client-side form validation
- ✅ Real-time balance display with formatting
- ✅ Transaction history with before/after balances
- ✅ Dynamic UI state management
- ✅ Comprehensive error handling and user feedback
- ✅ Loading indicators for async operations
- ✅ Mobile-responsive design
- ✅ Transaction type indicators (DEPOSIT/WITHDRAWAL)
- ✅ Date/time formatting for transactions
- ✅ Scrollable transaction history

---

## 5. TESTING STRATEGY

### Testing Technologies

- **JUnit 5** - Modern test framework
- **Mockito** - Mocking framework
- **MockMvc** - Spring MVC test support
- **Spring Boot Test** - Auto-configuration for tests
- **H2 Database** - In-memory test database
- **AssertJ / JUnit Assertions** - Test assertions

### Test Structure

#### Unit Tests (AccountServiceTest)

**Setup:**
```java
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private TransactionService transactionService;
    @InjectMocks private AccountServiceImpl accountService;
    
    @BeforeEach void setUp() { /* Initialize test data */ }
}
```

**Test Scenarios:**
- ✅ Create account successfully
- ✅ Prevent duplicate email registration
- ✅ Get account details
- ✅ Get non-existent account throws `AccountNotFoundException`
- ✅ Add funds updates balance correctly
- ✅ Withdraw funds updates balance correctly
- ✅ Prevent withdrawal with insufficient funds
- ✅ Allow withdrawal of exact balance amount

**Mocking Strategy:**
```java
when(accountRepository.findByEmail(email)).thenReturn(Optional.empty());
when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);
verify(accountRepository).save(any(Account.class));
verify(accountRepository, never()).save(any(Account.class));
```

#### Integration Tests (AccountControllerTest)

**Setup:**
```java
@WebMvcTest(AccountController.class)
class AccountControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private AccountService accountService;
    @Autowired private ObjectMapper objectMapper;
}
```

**Test Scenarios:**
- ✅ POST /accounts with valid data returns 201 Created
- ✅ Validation constraints enforced (email format, size)
- ✅ GET /accounts/{id} returns account details
- ✅ GET non-existent account returns 404 Not Found
- ✅ Deposit operation returns updated account
- ✅ Withdraw operation returns updated account
- ✅ Get transaction history returns list

**HTTP Testing:**
```java
mockMvc.perform(post("/accounts")
    .contentType(MediaType.APPLICATION_JSON)
    .content(objectMapper.writeValueAsString(request)))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.id").value(1L));
```

### Test Database

**TestDataSourceConfig:**
```java
@Configuration
@Profile("test")
public class TestDataSourceConfig {
    // H2 in-memory database
    // HikariCP connection pool
    // Auto-create tables
}
```

**Benefits:**
- Fast test execution (in-memory)
- Isolated test data per test run
- No external database dependencies
- Automatic cleanup between tests

### Test Coverage Areas

1. **Business Logic**
   - Balance calculations
   - Validation rules
   - Exception handling

2. **Data Access**
   - Repository queries
   - Entity persistence
   - Transaction recording

3. **API Layer**
   - Request parsing
   - Response formatting
   - Status codes
   - Validation

4. **Error Scenarios**
   - Invalid input
   - Business rule violations
   - Resource not found
   - Duplicate data

---

## 6. TECHNOLOGY STACK SUMMARY

| Category | Technology | Purpose |
|----------|-----------|---------|
| **Backend Framework** | Spring Boot 3.2.0 | REST API framework |
| **Language** | Java 17 | Core language |
| **Database (Prod)** | PostgreSQL | Production database |
| **Database (Test)** | H2 | In-memory test database |
| **ORM** | JPA/Hibernate | Object-relational mapping |
| **Persistence** | Spring Data JPA | Repository abstraction |
| **Migrations** | Flyway | Database versioning |
| **Build Tool** | Maven | Dependency and build management |
| **DI Container** | Spring IoC | Dependency injection |
| **Testing** | JUnit 5, Mockito, MockMvc | Unit/integration testing |
| **Validation** | Jakarta Bean Validation | Input validation |
| **Frontend** | Vue.js 3 | Client-side framework |
| **HTTP Client** | Fetch API | API communication |
| **Styling** | Vanilla CSS | UI styling |
| **Code Generation** | Lombok, Groovy | Boilerplate reduction |
| **Logging** | SLF4J | Logging facade |
| **Configuration** | Spring Boot Config | Application configuration |

---

## 7. KEY ARCHITECTURAL DECISIONS

### 1. Layered Architecture
- **Benefit**: Clear separation of concerns
- **Cost**: Extra layers add complexity
- **Decision**: Justified for scalability and testability

### 2. Repository Pattern
- **Benefit**: Database-agnostic code
- **Implementation**: Spring Data JPA
- **Allows**: Easy switching between databases

### 3. DTO Pattern
- **Benefit**: Decouples API from entities
- **Cost**: Extra mapping layer
- **Decision**: Essential for API stability

### 4. Transactional Service Layer
- **Benefit**: ACID guarantees
- **Implementation**: `@Transactional` annotation
- **Ensures**: Consistent state across operations

### 5. Centralized Exception Handling
- **Benefit**: Consistent error responses
- **Implementation**: `@RestControllerAdvice`
- **Provides**: Better client error handling

### 6. H2 Test Database
- **Benefit**: Fast, isolated tests
- **Cost**: Slightly different than production
- **Decision**: Worth for speed and isolation

### 7. Vue.js Frontend
- **Benefit**: Dynamic UI without build step
- **Implementation**: CDN-based, no webpack
- **Decision**: Suitable for simple applications

---

## 8. EXTENSIBILITY & FUTURE IMPROVEMENTS

### Current Strengths
- ✅ Clean, maintainable code
- ✅ Easy to add new features
- ✅ Comprehensive validation
- ✅ Proper error handling
- ✅ Well-tested core functionality

### Future Enhancement Points

#### Backend
1. Add Spring Security for authentication
2. Implement idempotent operations
3. Add API rate limiting
4. Implement pagination for history
5. Add caching layer (Redis)
6. Add metrics and monitoring (Micrometer)
7. Implement soft deletes
8. Add transaction fees calculation
9. Add account status management
10. Implement async processing

#### Frontend
1. Add form validation messages
2. Implement client-side caching
3. Add dark mode support
4. Create separate components
5. Add TypeScript support
6. Implement pagination UI
7. Add export/download features
8. Add advanced filtering

#### DevOps
1. Docker containerization
2. Kubernetes deployment
3. CI/CD pipeline
4. Monitoring and alerting
5. Performance profiling
6. Load testing

---

## CONCLUSION

This Account Service demonstrates enterprise-grade architecture with:
- ✅ Well-applied design patterns
- ✅ SOLID principles adherence
- ✅ Comprehensive testing
- ✅ Clean code practices
- ✅ Proper separation of concerns
- ✅ Transaction safety
- ✅ Validation at multiple layers
- ✅ Modern Spring Boot practices
- ✅ Professional code organization

The solution is production-ready and serves as an excellent example of modern Java/Spring development practices.
