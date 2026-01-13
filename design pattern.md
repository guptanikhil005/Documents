Code-Level Design Patterns for Microservices
Creational Patterns
1. Singleton Pattern
Ensures a class has only one instance (use cautiously in microservices)
javapublic class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        // Initialize connection
    }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
}
Microservices Context: Used for connection pools, configuration managers, logger instances

2. Factory Pattern
Creating objects without specifying exact class
javapublic interface PaymentProcessor {
    void processPayment(Order order);
}

public class PaymentProcessorFactory {
    public static PaymentProcessor createProcessor(String type) {
        switch(type) {
            case "CREDIT_CARD":
                return new CreditCardProcessor();
            case "PAYPAL":
                return new PayPalProcessor();
            case "CRYPTO":
                return new CryptoProcessor();
            default:
                throw new IllegalArgumentException("Unknown payment type");
        }
    }
}
Microservices Context: Creating different service clients, message handlers, data repositories

3. Builder Pattern
Constructing complex objects step by step
javapublic class HttpRequest {
    private String url;
    private String method;
    private Map<String, String> headers;
    private String body;
    
    private HttpRequest(Builder builder) {
        this.url = builder.url;
        this.method = builder.method;
        this.headers = builder.headers;
        this.body = builder.body;
    }
    
    public static class Builder {
        private String url;
        private String method = "GET";
        private Map<String, String> headers = new HashMap<>();
        private String body;
        
        public Builder url(String url) {
            this.url = url;
            return this;
        }
        
        public Builder method(String method) {
            this.method = method;
            return this;
        }
        
        public Builder header(String key, String value) {
            this.headers.put(key, value);
            return this;
        }
        
        public Builder body(String body) {
            this.body = body;
            return this;
        }
        
        public HttpRequest build() {
            return new HttpRequest(this);
        }
    }
}

// Usage
HttpRequest request = new HttpRequest.Builder()
    .url("https://api.example.com/users")
    .method("POST")
    .header("Authorization", "Bearer token")
    .body("{\"name\":\"John\"}")
    .build();
Microservices Context: Building DTOs, API requests, configuration objects

Structural Patterns
4. Adapter Pattern
Converting interface of a class into another interface
java// Legacy system interface
public interface LegacyOrderService {
    void placeOrder(String orderId, String customerId, double amount);
}

// New system interface
public interface ModernOrderService {
    OrderResult createOrder(OrderRequest request);
}

// Adapter
public class OrderServiceAdapter implements ModernOrderService {
    private LegacyOrderService legacyService;
    
    public OrderServiceAdapter(LegacyOrderService legacyService) {
        this.legacyService = legacyService;
    }
    
    @Override
    public OrderResult createOrder(OrderRequest request) {
        // Adapt new request to legacy format
        legacyService.placeOrder(
            request.getOrderId(),
            request.getCustomerId(),
            request.getTotalAmount()
        );
        return new OrderResult(true, "Order placed");
    }
}
Microservices Context: Integrating legacy systems, third-party API wrappers, anti-corruption layers

5. Decorator Pattern
Adding behavior to objects dynamically
javapublic interface NotificationService {
    void send(String message, String recipient);
}

public class EmailNotificationService implements NotificationService {
    @Override
    public void send(String message, String recipient) {
        System.out.println("Sending email to " + recipient);
    }
}

// Decorator for logging
public class LoggingNotificationDecorator implements NotificationService {
    private NotificationService wrapped;
    private Logger logger;
    
    public LoggingNotificationDecorator(NotificationService wrapped) {
        this.wrapped = wrapped;
        this.logger = LoggerFactory.getLogger(this.getClass());
    }
    
    @Override
    public void send(String message, String recipient) {
        logger.info("Sending notification to {}", recipient);
        wrapped.send(message, recipient);
        logger.info("Notification sent successfully");
    }
}

// Decorator for retry logic
public class RetryNotificationDecorator implements NotificationService {
    private NotificationService wrapped;
    private int maxRetries;
    
    public RetryNotificationDecorator(NotificationService wrapped, int maxRetries) {
        this.wrapped = wrapped;
        this.maxRetries = maxRetries;
    }
    
    @Override
    public void send(String message, String recipient) {
        int attempts = 0;
        while (attempts < maxRetries) {
            try {
                wrapped.send(message, recipient);
                return;
            } catch (Exception e) {
                attempts++;
                if (attempts >= maxRetries) throw e;
            }
        }
    }
}

// Usage - stack decorators
NotificationService service = new EmailNotificationService();
service = new LoggingNotificationDecorator(service);
service = new RetryNotificationDecorator(service, 3);
Microservices Context: Adding cross-cutting concerns (logging, retry, circuit breaker, caching)

6. Facade Pattern
Simplified interface to complex subsystem
java// Complex subsystems
public class InventoryService {
    public boolean checkStock(String productId, int quantity) { }
}

public class PaymentService {
    public boolean processPayment(String customerId, double amount) { }
}

public class ShippingService {
    public String scheduleDelivery(Order order) { }
}

public class NotificationService {
    public void sendConfirmation(String customerId, Order order) { }
}

// Facade
public class OrderFacade {
    private InventoryService inventoryService;
    private PaymentService paymentService;
    private ShippingService shippingService;
    private NotificationService notificationService;
    
    public OrderFacade() {
        this.inventoryService = new InventoryService();
        this.paymentService = new PaymentService();
        this.shippingService = new ShippingService();
        this.notificationService = new NotificationService();
    }
    
    public OrderResult placeOrder(OrderRequest request) {
        // Simplified interface for complex operations
        if (!inventoryService.checkStock(request.getProductId(), request.getQuantity())) {
            return OrderResult.failure("Out of stock");
        }
        
        if (!paymentService.processPayment(request.getCustomerId(), request.getAmount())) {
            return OrderResult.failure("Payment failed");
        }
        
        Order order = createOrder(request);
        String trackingNumber = shippingService.scheduleDelivery(order);
        notificationService.sendConfirmation(request.getCustomerId(), order);
        
        return OrderResult.success(order, trackingNumber);
    }
}
Microservices Context: Orchestrating multiple microservices, BFF pattern implementation

7. Proxy Pattern
Providing surrogate/placeholder for another object
javapublic interface UserService {
    User getUser(String userId);
}

public class UserServiceImpl implements UserService {
    @Override
    public User getUser(String userId) {
        // Actual database call
        return database.fetchUser(userId);
    }
}

// Caching Proxy
public class CachingUserServiceProxy implements UserService {
    private UserService realService;
    private Map<String, User> cache;
    
    public CachingUserServiceProxy(UserService realService) {
        this.realService = realService;
        this.cache = new ConcurrentHashMap<>();
    }
    
    @Override
    public User getUser(String userId) {
        if (cache.containsKey(userId)) {
            return cache.get(userId);
        }
        User user = realService.getUser(userId);
        cache.put(userId, user);
        return user;
    }
}

// Circuit Breaker Proxy
public class CircuitBreakerUserServiceProxy implements UserService {
    private UserService realService;
    private CircuitBreaker circuitBreaker;
    
    @Override
    public User getUser(String userId) {
        if (circuitBreaker.isOpen()) {
            throw new ServiceUnavailableException("Circuit breaker is open");
        }
        
        try {
            User user = realService.getUser(userId);
            circuitBreaker.recordSuccess();
            return user;
        } catch (Exception e) {
            circuitBreaker.recordFailure();
            throw e;
        }
    }
}
Microservices Context: Remote service calls, caching, circuit breakers, rate limiting

Behavioral Patterns
8. Strategy Pattern
Defining family of algorithms and making them interchangeable
javapublic interface PricingStrategy {
    double calculatePrice(Order order);
}

public class RegularPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(Order order) {
        return order.getSubtotal();
    }
}

public class BlackFridayPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(Order order) {
        return order.getSubtotal() * 0.7; // 30% off
    }
}

public class LoyaltyPricingStrategy implements PricingStrategy {
    private int loyaltyPoints;
    
    @Override
    public double calculatePrice(Order order) {
        double discount = loyaltyPoints * 0.01;
        return order.getSubtotal() * (1 - discount);
    }
}

public class PricingContext {
    private PricingStrategy strategy;
    
    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }
    
    public double calculatePrice(Order order) {
        return strategy.calculatePrice(order);
    }
}

// Usage
PricingContext context = new PricingContext();
if (isBlackFriday()) {
    context.setStrategy(new BlackFridayPricingStrategy());
} else if (customer.isLoyaltyMember()) {
    context.setStrategy(new LoyaltyPricingStrategy(customer.getPoints()));
} else {
    context.setStrategy(new RegularPricingStrategy());
}
Microservices Context: Different algorithms for same operation, A/B testing implementations

9. Observer Pattern
Define one-to-many dependency between objects
javapublic interface OrderEventListener {
    void onOrderCreated(Order order);
    void onOrderShipped(Order order);
    void onOrderDelivered(Order order);
}

public class OrderService {
    private List<OrderEventListener> listeners = new ArrayList<>();
    
    public void addListener(OrderEventListener listener) {
        listeners.add(listener);
    }
    
    public void createOrder(OrderRequest request) {
        Order order = new Order(request);
        // Save order
        notifyOrderCreated(order);
    }
    
    private void notifyOrderCreated(Order order) {
        for (OrderEventListener listener : listeners) {
            listener.onOrderCreated(order);
        }
    }
}

// Listeners
public class InventoryListener implements OrderEventListener {
    @Override
    public void onOrderCreated(Order order) {
        // Update inventory
    }
}

public class NotificationListener implements OrderEventListener {
    @Override
    public void onOrderCreated(Order order) {
        // Send email
    }
}

public class AnalyticsListener implements OrderEventListener {
    @Override
    public void onOrderCreated(Order order) {
        // Track analytics
    }
}
Microservices Context: Event-driven architecture, pub/sub messaging, reactive systems

10. Chain of Responsibility Pattern
Pass request along chain of handlers
javapublic abstract class RequestHandler {
    protected RequestHandler next;
    
    public void setNext(RequestHandler next) {
        this.next = next;
    }
    
    public abstract boolean handle(HttpRequest request);
}

public class AuthenticationHandler extends RequestHandler {
    @Override
    public boolean handle(HttpRequest request) {
        if (!request.hasValidToken()) {
            throw new UnauthorizedException();
        }
        if (next != null) {
            return next.handle(request);
        }
        return true;
    }
}

public class AuthorizationHandler extends RequestHandler {
    @Override
    public boolean handle(HttpRequest request) {
        if (!request.hasPermission()) {
            throw new ForbiddenException();
        }
        if (next != null) {
            return next.handle(request);
        }
        return true;
    }
}

public class RateLimitHandler extends RequestHandler {
    @Override
    public boolean handle(HttpRequest request) {
        if (rateLimitExceeded(request.getUserId())) {
            throw new TooManyRequestsException();
        }
        if (next != null) {
            return next.handle(request);
        }
        return true;
    }
}

public class LoggingHandler extends RequestHandler {
    @Override
    public boolean handle(HttpRequest request) {
        logger.info("Processing request: {}", request);
        if (next != null) {
            return next.handle(request);
        }
        return true;
    }
}

// Setup chain
RequestHandler chain = new LoggingHandler();
chain.setNext(new AuthenticationHandler())
     .setNext(new AuthorizationHandler())
     .setNext(new RateLimitHandler());
     
chain.handle(request);
Microservices Context: Middleware chains, request/response filters, validation pipelines

11. Template Method Pattern
Define skeleton of algorithm in base class
javapublic abstract class DataProcessor {
    // Template method
    public final void process() {
        loadData();
        validateData();
        transformData();
        saveData();
        sendNotification();
    }
    
    protected abstract void loadData();
    protected abstract void transformData();
    
    // Common implementation
    protected void validateData() {
        // Default validation logic
    }
    
    protected void saveData() {
        // Default save logic
    }
    
    protected void sendNotification() {
        // Optional: can be overridden
    }
}

public class CsvDataProcessor extends DataProcessor {
    @Override
    protected void loadData() {
        // Load from CSV
    }
    
    @Override
    protected void transformData() {
        // CSV-specific transformation
    }
}

public class JsonDataProcessor extends DataProcessor {
    @Override
    protected void loadData() {
        // Load from JSON
    }
    
    @Override
    protected void transformData() {
        // JSON-specific transformation
    }
}
Microservices Context: ETL pipelines, request processing workflows, saga implementations

12. Command Pattern
Encapsulate request as an object
javapublic interface Command {
    void execute();
    void undo();
}

public class CreateOrderCommand implements Command {
    private OrderService orderService;
    private OrderRequest request;
    private String orderId;
    
    @Override
    public void execute() {
        orderId = orderService.createOrder(request);
    }
    
    @Override
    public void undo() {
        orderService.cancelOrder(orderId);
    }
}

public class UpdateInventoryCommand implements Command {
    private InventoryService inventoryService;
    private String productId;
    private int quantity;
    
    @Override
    public void execute() {
        inventoryService.reduceStock(productId, quantity);
    }
    
    @Override
    public void undo() {
        inventoryService.increaseStock(productId, quantity);
    }
}

// Command Orchestrator (Saga)
public class OrderSagaOrchestrator {
    private List<Command> commands = new ArrayList<>();
    private int currentIndex = 0;
    
    public void addCommand(Command command) {
        commands.add(command);
    }
    
    public void execute() {
        try {
            for (Command command : commands) {
                command.execute();
                currentIndex++;
            }
        } catch (Exception e) {
            rollback();
            throw e;
        }
    }
    
    private void rollback() {
        for (int i = currentIndex - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
Microservices Context: Saga pattern, undo/redo operations, transaction management

Microservices-Specific Patterns
13. Repository Pattern
Abstraction for data access
javapublic interface OrderRepository {
    Order findById(String orderId);
    List<Order> findByCustomerId(String customerId);
    void save(Order order);
    void delete(String orderId);
}

public class MongoOrderRepository implements OrderRepository {
    private MongoTemplate mongoTemplate;
    
    @Override
    public Order findById(String orderId) {
        return mongoTemplate.findById(orderId, Order.class);
    }
    
    @Override
    public void save(Order order) {
        mongoTemplate.save(order);
    }
}

public class PostgresOrderRepository implements OrderRepository {
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public Order findById(String orderId) {
        return jdbcTemplate.queryForObject(
            "SELECT * FROM orders WHERE id = ?",
            new OrderRowMapper(),
            orderId
        );
    }
}
Microservices Context: Database abstraction, polyglot persistence, testability

14. Unit of Work Pattern
Maintain list of objects affected by transaction
javapublic class UnitOfWork {
    private List<Entity> newEntities = new ArrayList<>();
    private List<Entity> dirtyEntities = new ArrayList<>();
    private List<Entity> removedEntities = new ArrayList<>();
    
    public void registerNew(Entity entity) {
        newEntities.add(entity);
    }
    
    public void registerDirty(Entity entity) {
        dirtyEntities.add(entity);
    }
    
    public void registerRemoved(Entity entity) {
        removedEntities.add(entity);
    }
    
    public void commit() {
        // Start transaction
        insertNew();
        updateDirty();
        deleteRemoved();
        // Commit transaction
        clear();
    }
    
    private void insertNew() {
        for (Entity entity : newEntities) {
            repository.insert(entity);
        }
    }
    
    private void updateDirty() {
        for (Entity entity : dirtyEntities) {
            repository.update(entity);
        }
    }
    
    private void deleteRemoved() {
        for (Entity entity : removedEntities) {
            repository.delete(entity);
        }
    }
}

15. Service Locator Pattern (Anti-pattern in modern architectures, prefer DI)
javapublic class ServiceLocator {
    private static Map<String, Object> services = new HashMap<>();
    
    public static void registerService(String name, Object service) {
        services.put(name, service);
    }
    
    public static Object getService(String name) {
        return services.get(name);
    }
}

// Better approach: Dependency Injection
@Service
public class OrderService {
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    
    @Autowired
    public OrderService(PaymentService paymentService, 
                       InventoryService inventoryService) {
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
    }
}

16. Circuit Breaker Pattern (Code Implementation)
javapublic class CircuitBreaker {
    private enum State { CLOSED, OPEN, HALF_OPEN }
    
    private State state = State.CLOSED;
    private int failureCount = 0;
    private int successCount = 0;
    private final int failureThreshold;
    private final int successThreshold;
    private final long timeout;
    private long lastFailureTime;
    
    public CircuitBreaker(int failureThreshold, int successThreshold, long timeout) {
        this.failureThreshold = failureThreshold;
        this.successThreshold = successThreshold;
        this.timeout = timeout;
    }
    
    public <T> T execute(Supplier<T> operation) throws Exception {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - lastFailureTime >= timeout) {
                state = State.HALF_OPEN;
                successCount = 0;
            } else {
                throw new CircuitBreakerOpenException();
            }
        }
        
        try {
            T result = operation.get();
            onSuccess();
            return result;
        } catch (Exception e) {
            onFailure();
            throw e;
        }
    }
    
    private void onSuccess() {
        failureCount = 0;
        if (state == State.HALF_OPEN) {
            successCount++;
            if (successCount >= successThreshold) {
                state = State.CLOSED;
            }
        }
    }
    
    private void onFailure() {
        failureCount++;
        lastFailureTime = System.currentTimeMillis();
        if (failureCount >= failureThreshold) {
            state = State.OPEN;
        }
    }
}

// Usage
CircuitBreaker breaker = new CircuitBreaker(5, 2, 60000);
try {
    User user = breaker.execute(() -> userService.getUser(userId));
} catch (CircuitBreakerOpenException e) {
    // Return cached data or default response
}

17. Retry Pattern with Exponential Backoff
javapublic class RetryHandler<T> {
    private final int maxRetries;
    private final long initialDelay;
    private final double multiplier;
    
    public RetryHandler(int maxRetries, long initialDelay, double multiplier) {
        this.maxRetries = maxRetries;
        this.initialDelay = initialDelay;
        this.multiplier = multiplier;
    }
    
    public T execute(Supplier<T> operation) throws Exception {
        Exception lastException = null;
        long delay = initialDelay;
        
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                return operation.get();
            } catch (Exception e) {
                lastException = e;
                if (attempt < maxRetries) {
                    Thread.sleep(delay);
                    delay = (long) (delay * multiplier);
                }
            }
        }
        throw lastException;
    }
}

// Usage with specific exceptions
public class SmartRetryHandler<T> {
    public T execute(Supplier<T> operation) {
        RetryHandler<T> retry = new RetryHandler<>(3, 1000, 2.0);
        
        return retry.execute(() -> {
            try {
                return operation.get();
            } catch (TransientException e) {
                // Retry these
                throw e;
            } catch (PermanentException e) {
                // Don't retry these
                throw new RuntimeException(e);
            }
        });
    }
}

18. Bulkhead Pattern
javapublic class BulkheadExecutor {
    private final Map<String, ExecutorService> executors;
    private final int poolSize;
    
    public BulkheadExecutor(int poolSize) {
        this.poolSize = poolSize;
        this.executors = new ConcurrentHashMap<>();
    }
    
    public <T> CompletableFuture<T> execute(String bulkhead, Supplier<T> task) {
        ExecutorService executor = executors.computeIfAbsent(
            bulkhead,
            k -> Executors.newFixedThreadPool(poolSize)
        );
        
        return CompletableFuture.supplyAsync(task, executor);
    }
}

// Usage - isolate different services
BulkheadExecutor bulkhead = new BulkheadExecutor(10);

CompletableFuture<User> userFuture = 
    bulkhead.execute("user-service", () -> userService.getUser(id));
    
CompletableFuture<Order> orderFuture = 
    bulkhead.execute("order-service", () -> orderService.getOrder(id));

19. Saga Pattern (Orchestration)
javapublic class OrderSaga {
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;
    private final ShippingService shippingService;
    
    public SagaResult execute(OrderRequest request) {
        String orderId = null;
        String paymentId = null;
        String inventoryReservation = null;
        
        try {
            // Step 1: Create Order
            orderId = orderService.createOrder(request);
            
            // Step 2: Process Payment
            paymentId = paymentService.processPayment(
                request.getCustomerId(),
                request.getAmount()
            );
            
            // Step 3: Reserve Inventory
            inventoryReservation = inventoryService.reserveStock(
                request.getProductId(),
                request.getQuantity()
            );
            
            // Step 4: Schedule Shipping
            String trackingNumber = shippingService.scheduleDelivery(orderId);
            
            return SagaResult.success(orderId, trackingNumber);
            
        } catch (Exception e) {
            // Compensating transactions
            compensate(orderId, paymentId, inventoryReservation);
            return SagaResult.failure(e.getMessage());
        }
    }
    
    private void compensate(String orderId, String paymentId, String reservation) {
        if (reservation != null) {
            inventoryService.releaseReservation(reservation);
        }
        if (paymentId != null) {
            paymentService.refund(paymentId);
        }
        if (orderId != null) {
            orderService.cancelOrder(orderId);
        }
    }
}

20. Event Sourcing Pattern
javapublic abstract class Event {
    private final String aggregateId;
    private final LocalDateTime timestamp;
    
    protected Event(String aggregateId) {
        this.aggregateId = aggregateId;
        this.timestamp = LocalDateTime.now();
    }
}

public class OrderCreatedEvent extends Event {
    private final String customerId;
    private final List<OrderItem> items;
    
    public OrderCreatedEvent(String orderId, String customerId, List<OrderItem> items) {
        super(orderId);
        this.customerId = customerId;
        this.items = items;
    }
}

public class OrderShippedEvent extends Event {
    private final String trackingNumber;
    
    public OrderShippedEvent(String orderId, String trackingNumber) {
        super(orderId);
        this.trackingNumber = trackingNumber;
    }
}

public class OrderAggregate {
    private String orderId;
    private String customerId;
    private OrderStatus status;
    private List<OrderItem> items;
    private List<Event> changes = new ArrayList<>();
    
    public void createOrder(String customerId, List<OrderItem> items) {
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, customerId, items);
        apply(event);
        changes.add(event);
    }
    
    public void shipOrder(String trackingNumber) {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Order must be paid before shipping");
        }
        OrderShippedEvent event = new OrderShippedEvent(orderId, trackingNumber);
        apply(event);
        changes.add(event);
    }
    
    private void apply(OrderCreatedEvent event) {
        this.orderId = event.getAggregateId();
        this.customerId = event.getCustomerId();
        this.items = event.getItems();
        this.status = OrderStatus.CREATED;
    }
    
    private void apply(OrderShippedEvent event) {
        this.status = OrderStatus.SHIPPED;
    }
    
    public static OrderAggregate rebuild(List<Event> events) {
        OrderAggregate order = new OrderAggregate();
        for (Event event : events) {
            if (event instanceof OrderCreatedEvent) {
                order.apply((OrderCreatedEvent) event);
            } else if (event instanceof OrderShippedEvent) {
                order.apply((OrderShippedEvent) event);
            }
        }
        return order;
    }
    
    public List<Event> getUncommittedChanges() {
        return new ArrayList<>(changes);
    }
}

Interview Questions by Level (Code-Focused)
Junior Level (0-2 Years)
Q1: Implement a simple Factory pattern for creating different types of notification senders
java// Create EmailSender, SmsSender, PushNotificationSender
// Implement NotificationFactory
Q2: What's wrong with this Singleton implementation? Fix it.
javapublic class Logger {
    private static Logger instance;
    
    public static Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
}
Answer: Not thread-safe. Use synchronized or enum singleton.
Q3: Implement the Builder pattern for a User object with optional fields
java// User has: id (required), name (required), email (optional), phone (optional), address (optional)
Q4: Explain the difference between Adapter and Decorator patterns with code examples
Q5: Write a simple Observer pattern implementation for order status updates

Mid Level (3-5 Years)
Q1: Implement a Circuit Breaker pattern from scratch
Requirements: Track failures, open after threshold, half-open state, automatic recovery
Q2: Design a retry mechanism with exponential backoff for API calls
javapublic interface ApiClient {
    Response call(Request request);
}
// Add retry logic with configurable attempts and backoff
Q3: Implement Chain of Responsibility for request validation
Requirements: Authentication → Authorization → Rate Limiting → Logging
Q4: Create a Command pattern implementation for a saga with compensation
java// Implement: CreateOrderCommand, ReserveInventoryCommand, ProcessPaymentCommand
// Each should have execute() and compensate() methods
Q5: Implement a Repository pattern with caching decorator
javapublic interface ProductRepository {
    Product findById(String id);
    List<Product> findAll();
    void save(Product product);
}
// Add caching layer using Decorator pattern
Q6: Write a Strategy pattern for different pricing calculations
Scenarios: Regular pricing, Black Friday discount, Loyalty program, Bulk discount
Q7: Implement the Template Method pattern for data processing pipeline
Steps: Load → Validate → Transform → Save → Notify
Q8: Create a Proxy pattern for remote service calls with timeout and fallback
Q9: Design an event sourcing implementation for an Order aggregate
Events: OrderCreated, OrderPaid, OrderShipped, OrderDelivered, OrderCancelled
Q10: Implement Bulkhead pattern using thread pools
Requirements: Separate pools for different services, configurable sizes

Senior Level (6-10 Years)
Q1: Design a complete Saga orchestrator with timeout and compensation
Requirements:

Support multiple steps
Timeout for each step
RetryNGContinue
Automatic compensation on failure
Idempotency handling
State persistence

javapublic interface SagaStep<T, R> {
    R execute(T input) throws Exception;
    void compensate(T input, R result);
    long getTimeoutMs();
}

public class SagaOrchestrator<T> {
    private final List<SagaStep<?, ?>> steps;
    private final SagaStateRepository stateRepository;
    
    public SagaResult execute(String sagaId, T initialInput) {
        SagaState state = stateRepository.findById(sagaId)
            .orElse(new SagaState(sagaId));
        
        if (state.isCompleted()) {
            return SagaResult.alreadyCompleted();
        }
        
        List<StepResult> completedSteps = new ArrayList<>();
        Object currentInput = initialInput;
        
        try {
            for (int i = state.getCurrentStep(); i < steps.size(); i++) {
                SagaStep step = steps.get(i);
                
                // Execute with timeout
                Object result = executeWithTimeout(step, currentInput);
                
                // Save step result
                completedSteps.add(new StepResult(i, currentInput, result));
                state.recordStepCompleted(i, result);
                stateRepository.save(state);
                
                currentInput = result;
            }
            
            state.markCompleted();
            stateRepository.save(state);
            return SagaResult.success(currentInput);
            
        } catch (Exception e) {
            // Compensate in reverse order
            compensateSteps(completedSteps);
            state.markFailed(e.getMessage());
            stateRepository.save(state);
            return SagaResult.failure(e);
        }
    }
    
    private Object executeWithTimeout(SagaStep step, Object input) 
            throws TimeoutException, ExecutionException, InterruptedException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Object> future = executor.submit(() -> step.execute(input));
        
        try {
            return future.get(step.getTimeoutMs(), TimeUnit.MILLISECONDS);
        } finally {
            executor.shutdown();
        }
    }
    
    private void compensateSteps(List<StepResult> completedSteps) {
        for (int i = completedSteps.size() - 1; i >= 0; i--) {
            StepResult stepResult = completedSteps.get(i);
            SagaStep step = steps.get(stepResult.getStepIndex());
            
            try {
                step.compensate(stepResult.getInput(), stepResult.getResult());
            } catch (Exception e) {
                // Log compensation failure, may need manual intervention
                logger.error("Compensation failed for step {}", i, e);
            }
        }
    }
}
Q2: Implement a distributed cache with read-through and write-through strategies
javapublic interface CacheStrategy<K, V> {
    V get(K key);
    void put(K key, V value);
    void evict(K key);
}

// Read-Through Cache
public class ReadThroughCache<K, V> implements CacheStrategy<K, V> {
    private final Map<K, V> cache;
    private final DataSource<K, V> dataSource;
    private final int maxSize;
    private final long ttlMs;
    
    @Override
    public V get(K key) {
        CacheEntry<V> entry = cache.get(key);
        
        if (entry != null && !entry.isExpired()) {
            return entry.getValue();
        }
        
        // Cache miss - load from data source
        V value = dataSource.load(key);
        if (value != null) {
            put(key, value);
        }
        return value;
    }
    
    @Override
    public void put(K key, V value) {
        if (cache.size() >= maxSize) {
            evictLRU();
        }
        cache.put(key, new CacheEntry<>(value, System.currentTimeMillis() + ttlMs));
    }
}

// Write-Through Cache
public class WriteThroughCache<K, V> implements CacheStrategy<K, V> {
    private final Map<K, V> cache;
    private final DataSource<K, V> dataSource;
    
    @Override
    public void put(K key, V value) {
        // Write to data source first
        dataSource.save(key, value);
        // Then update cache
        cache.put(key, value);
    }
}

// Write-Behind (Async) Cache
public class WriteBehindCache<K, V> implements CacheStrategy<K, V> {
    private final Map<K, V> cache;
    private final DataSource<K, V> dataSource;
    private final BlockingQueue<WriteOperation<K, V>> writeQueue;
    private final ExecutorService writeExecutor;
    
    public WriteBehindCache(DataSource<K, V> dataSource, int queueSize) {
        this.cache = new ConcurrentHashMap<>();
        this.dataSource = dataSource;
        this.writeQueue = new LinkedBlockingQueue<>(queueSize);
        this.writeExecutor = Executors.newFixedThreadPool(4);
        
        startWriteWorkers();
    }
    
    @Override
    public void put(K key, V value) {
        // Update cache immediately
        cache.put(key, value);
        
        // Queue write operation
        writeQueue.offer(new WriteOperation<>(key, value));
    }
    
    private void startWriteWorkers() {
        for (int i = 0; i < 4; i++) {
            writeExecutor.submit(() -> {
                while (!Thread.interrupted()) {
                    try {
                        WriteOperation<K, V> op = writeQueue.take();
                        dataSource.save(op.getKey(), op.getValue());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        // Log and retry
                    }
                }
            });
        }
    }
}

// Cache with Multiple Strategies
public class MultiStrategyCache<K, V> {
    private final Map<K, V> l1Cache; // In-memory
    private final RedisCache<K, V> l2Cache; // Distributed
    private final DataSource<K, V> dataSource;
    
    public V get(K key) {
        // Try L1 cache
        V value = l1Cache.get(key);
        if (value != null) {
            return value;
        }
        
        // Try L2 cache
        value = l2Cache.get(key);
        if (value != null) {
            l1Cache.put(key, value); // Populate L1
            return value;
        }
        
        // Load from data source
        value = dataSource.load(key);
        if (value != null) {
            l1Cache.put(key, value);
            l2Cache.put(key, value);
        }
        return value;
    }
}
Q3: Design an advanced rate limiter supporting multiple algorithms
javapublic interface RateLimiter {
    boolean allowRequest(String userId);
    long waitTimeMs(String userId);
}

// Token Bucket Algorithm
public class TokenBucketRateLimiter implements RateLimiter {
    private final Map<String, TokenBucket> buckets;
    private final int capacity;
    private final int refillRate; // tokens per second
    
    private static class TokenBucket {
        private double tokens;
        private long lastRefillTime;
        
        synchronized boolean tryConsume(int capacity, int refillRate) {
            refill(capacity, refillRate);
            
            if (tokens >= 1) {
                tokens -= 1;
                return true;
            }
            return false;
        }
        
        private void refill(int capacity, int refillRate) {
            long now = System.currentTimeMillis();
            long timePassed = now - lastRefillTime;
            double tokensToAdd = (timePassed / 1000.0) * refillRate;
            
            tokens = Math.min(capacity, tokens + tokensToAdd);
            lastRefillTime = now;
        }
    }
    
    @Override
    public boolean allowRequest(String userId) {
        TokenBucket bucket = buckets.computeIfAbsent(
            userId, 
            k -> new TokenBucket(capacity, System.currentTimeMillis())
        );
        return bucket.tryConsume(capacity, refillRate);
    }
}

// Leaky Bucket Algorithm
public class LeakyBucketRateLimiter implements RateLimiter {
    private final Map<String, LeakyBucket> buckets;
    private final int capacity;
    private final int leakRate;
    
    private static class LeakyBucket {
        private final Queue<Long> requests;
        private final int capacity;
        private final int leakRate;
        
        synchronized boolean tryAdd() {
            long now = System.currentTimeMillis();
            
            // Remove old requests (leak)
            while (!requests.isEmpty() && 
                   now - requests.peek() > 1000 / leakRate) {
                requests.poll();
            }
            
            if (requests.size() < capacity) {
                requests.offer(now);
                return true;
            }
            return false;
        }
    }
}

// Sliding Window Log Algorithm
public class SlidingWindowLogRateLimiter implements RateLimiter {
    private final Map<String, SortedSet<Long>> requestLogs;
    private final int maxRequests;
    private final long windowMs;
    
    @Override
    public boolean allowRequest(String userId) {
        long now = System.currentTimeMillis();
        SortedSet<Long> logs = requestLogs.computeIfAbsent(
            userId,
            k -> new TreeSet<>()
        );
        
        synchronized (logs) {
            // Remove old entries outside window
            logs.removeIf(timestamp -> now - timestamp > windowMs);
            
            if (logs.size() < maxRequests) {
                logs.add(now);
                return true;
            }
            return false;
        }
    }
    
    @Override
    public long waitTimeMs(String userId) {
        SortedSet<Long> logs = requestLogs.get(userId);
        if (logs == null || logs.size() < maxRequests) {
            return 0;
        }
        
        long oldestRequest = logs.first();
        long windowStart = System.currentTimeMillis() - windowMs;
        return Math.max(0, oldestRequest - windowStart);
    }
}

// Sliding Window Counter Algorithm (Memory Efficient)
public class SlidingWindowCounterRateLimiter implements RateLimiter {
    private final Map<String, WindowCounter> counters;
    private final int maxRequests;
    private final long windowMs;
    
    private static class WindowCounter {
        private long currentWindowStart;
        private int currentCount;
        private int previousCount;
        
        synchronized boolean tryIncrement(int maxRequests, long windowMs) {
            long now = System.currentTimeMillis();
            long currentWindow = now / windowMs;
            
            if (currentWindow > currentWindowStart) {
                previousCount = currentCount;
                currentCount = 0;
                currentWindowStart = currentWindow;
            }
            
            // Calculate weighted count
            long windowStart = currentWindow * windowMs;
            double percentageInCurrent = (double)(now - windowStart) / windowMs;
            double weightedCount = previousCount * (1 - percentageInCurrent) + currentCount;
            
            if (weightedCount < maxRequests) {
                currentCount++;
                return true;
            }
            return false;
        }
    }
}

// Distributed Rate Limiter using Redis
public class RedisRateLimiter implements RateLimiter {
    private final RedisTemplate<String, String> redis;
    private final int maxRequests;
    private final long windowMs;
    
    @Override
    public boolean allowRequest(String userId) {
        String key = "rate_limit:" + userId;
        long now = System.currentTimeMillis();
        
        // Use Redis sorted set for sliding window
        redis.opsForZSet().removeRangeByScore(key, 0, now - windowMs);
        
        Long count = redis.opsForZSet().zCard(key);
        if (count != null && count < maxRequests) {
            redis.opsForZSet().add(key, UUID.randomUUID().toString(), now);
            redis.expire(key, windowMs, TimeUnit.MILLISECONDS);
            return true;
        }
        return false;
    }
}

// Hierarchical Rate Limiter (per user, per API, global)
public class HierarchicalRateLimiter implements RateLimiter {
    private final RateLimiter userLimiter;
    private final RateLimiter apiLimiter;
    private final RateLimiter globalLimiter;
    
    @Override
    public boolean allowRequest(String userId) {
        return globalLimiter.allowRequest("global") &&
               apiLimiter.allowRequest(extractApi(userId)) &&
               userLimiter.allowRequest(userId);
    }
}
Q4: Implement an Outbox pattern for reliable event publishing
javapublic class OutboxPattern {
    
    // Outbox table entity
    @Entity
    public class OutboxEvent {
        @Id
        private String id;
        private String aggregateId;
        private String eventType;
        private String payload;
        private LocalDateTime createdAt;
        private EventStatus status;
        private int retryCount;
    }
    
    // Service that writes to outbox
    @Service
    public class OrderService {
        private final OrderRepository orderRepository;
        private final OutboxRepository outboxRepository;
        
        @Transactional
        public void createOrder(OrderRequest request) {
            // 1. Save the order
            Order order = new Order(request);
            orderRepository.save(order);
            
            // 2. Save event to outbox (same transaction)
            OutboxEvent event = new OutboxEvent(
                UUID.randomUUID().toString(),
                order.getId(),
                "OrderCreated",
                toJson(new OrderCreatedEvent(order)),
                LocalDateTime.now(),
                EventStatus.PENDING,
                0
            );
            outboxRepository.save(event);
            
            // Transaction commits - both saved atomically
        }
    }
    
    // Outbox Publisher (separate process/thread)
    @Component
    public class OutboxPublisher {
        private final OutboxRepository outboxRepository;
        private final EventPublisher eventPublisher;
        
        @Scheduled(fixedDelay = 1000)
        public void publishPendingEvents() {
            List<OutboxEvent> pendingEvents = outboxRepository
                .findByStatusOrderByCreatedAtAsc(EventStatus.PENDING, PageRequest.of(0, 100));
            
            for (OutboxEvent event : pendingEvents) {
                try {
                    // Publish to message broker
                    eventPublisher.publish(event.getEventType(), event.getPayload());
                    
                    // Mark as published
                    event.setStatus(EventStatus.PUBLISHED);
                    outboxRepository.save(event);
                    
                } catch (Exception e) {
                    // Increment retry count
                    event.setRetryCount(event.getRetryCount() + 1);
                    
                    if (event.getRetryCount() >= 5) {
                        event.setStatus(EventStatus.FAILED);
                    }
                    outboxRepository.save(event);
                    
                    logger.error("Failed to publish event: " + event.getId(), e);
                }
            }
        }
    }
    
    // With Change Data Capture (CDC) - Debezium approach
    @Component
    public class DebeziumOutboxPublisher {
        // Debezium watches the outbox table
        // When new row inserted, it automatically publishes to Kafka
        // No need for polling, more real-time
        
        @KafkaListener(topics = "outbox.events")
        public void handleOutboxEvent(ConsumerRecord<String, String> record) {
            OutboxEvent event = parseEvent(record.value());
            
            // Transform and publish to appropriate topic
            String targetTopic = getTargetTopic(event.getEventType());
            kafkaTemplate.send(targetTopic, event.getPayload());
        }
    }
}
Q5: Design a distributed lock implementation with multiple backends
javapublic interface DistributedLock {
    boolean acquire(String lockKey, long timeoutMs);
    void release(String lockKey);
    boolean extendLock(String lockKey, long additionalMs);
}

// Redis-based implementation
public class RedisDistributedLock implements DistributedLock {
    private final RedisTemplate<String, String> redis;
    private final String instanceId;
    
    @Override
    public boolean acquire(String lockKey, long timeoutMs) {
        String key = "lock:" + lockKey;
        String value = instanceId + ":" + Thread.currentThread().getId();
        
        // SET if not exists with expiration
        Boolean acquired = redis.opsForValue().setIfAbsent(
            key, 
            value, 
            timeoutMs, 
            TimeUnit.MILLISECONDS
        );
        
        return Boolean.TRUE.equals(acquired);
    }
    
    @Override
    public void release(String lockKey) {
        String key = "lock:" + lockKey;
        String expectedValue = instanceId + ":" + Thread.currentThread().getId();
        
        // Lua script for atomic check and delete
        String script = 
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('del', KEYS[1]) " +
            "else " +
            "    return 0 " +
            "end";
        
        redis.execute(
            new DefaultRedisScript<>(script, Long.class),
            Collections.singletonList(key),
            expectedValue
        );
    }
    
    @Override
    public boolean extendLock(String lockKey, long additionalMs) {
        String key = "lock:" + lockKey;
        String expectedValue = instanceId + ":" + Thread.currentThread().getId();
        
        String script =
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('pexpire', KEYS[1], ARGV[2]) " +
            "else " +
            "    return 0 " +
            "end";
        
        Long result = redis.execute(
            new DefaultRedisScript<>(script, Long.class),
            Collections.singletonList(key),
            expectedValue,
            String.valueOf(additionalMs)
        );
        
        return result != null && result == 1;
    }
}

// Redlock algorithm (Redis cluster)
public class RedlockDistributedLock implements DistributedLock {
    private final List<RedisDistributedLock> locks;
    private final int quorum;
    
    public RedlockDistributedLock(List<RedisTemplate<String, String>> redisInstances) {
        this.locks = redisInstances.stream()
            .map(RedisDistributedLock::new)
            .collect(Collectors.toList());
        this.quorum = locks.size() / 2 + 1;
    }
    
    @Override
    public boolean acquire(String lockKey, long timeoutMs) {
        long startTime = System.currentTimeMillis();
        int successCount = 0;
        
        // Try to acquire lock from all instances
        for (RedisDistributedLock lock : locks) {
            if (lock.acquire(lockKey, timeoutMs)) {
                successCount++;
            }
        }
        
        long elapsedTime = System.currentTimeMillis() - startTime;
        long validityTime = timeoutMs - elapsedTime - CLOCK_DRIFT_MS;
        
        // Check if we have quorum and time is still valid
        if (successCount >= quorum && validityTime > 0) {
            return true;
        }
        
        // Failed to acquire quorum, release all locks
        release(lockKey);
        return false;
    }
    
    @Override
    public void release(String lockKey) {
        for (RedisDistributedLock lock : locks) {
            try {
                lock.release(lockKey);
            } catch (Exception e) {
                // Log but continue
            }
        }
    }
}

// Database-based implementation
public class DatabaseDistributedLock implements DistributedLock {
    private final JdbcTemplate jdbc;
    private final String instanceId;
    
    @Override
    public boolean acquire(String lockKey, long timeoutMs) {
        try {
            String sql = 
                "INSERT INTO distributed_locks (lock_key, owner, acquired_at, expires_at) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (lock_key) DO NOTHING";
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + timeoutMs);
            
            int rows = jdbc.update(sql, lockKey, instanceId, now, expiresAt);
            return rows > 0;
            
        } catch (DuplicateKeyException e) {
            // Lock already exists, try to acquire expired lock
            return tryAcquireExpiredLock(lockKey, timeoutMs);
        }
    }
    
    private boolean tryAcquireExpiredLock(String lockKey, long timeoutMs) {
        String sql = 
            "UPDATE distributed_locks " +
            "SET owner = ?, acquired_at = ?, expires_at = ? " +
            "WHERE lock_key = ? AND expires_at < ?";
        
        Timestamp now = new Timestamp(System.currentTimeMillis());
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + timeoutMs);
        
        int rows = jdbc.update(sql, instanceId, now, expiresAt, lockKey, now);
        return rows > 0;
    }
}

// ZooKeeper-based implementation
public class ZooKeeperDistributedLock implements DistributedLock {
    private final CuratorFramework curator;
    private final Map<String, InterProcessMutex> locks;
    
    @Override
    public boolean acquire(String lockKey, long timeoutMs) {
        String path = "/locks/" + lockKey;
        InterProcessMutex mutex = new InterProcessMutex(curator, path);
        locks.put(lockKey, mutex);
        
        try {
            return mutex.acquire(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public void release(String lockKey) {
        InterProcessMutex mutex = locks.remove(lockKey);
        if (mutex != null) {
            try {
                mutex.release();
            } catch (Exception e) {
                logger.error("Failed to release lock", e);
            }
        }
    }
}

// Lock with automatic renewal (keep-alive)
public class RenewableDistributedLock {
    private final DistributedLock delegate;
    private final ScheduledExecutorService scheduler;
    private final Map<String, ScheduledFuture<?>> renewalTasks;
    
    public boolean acquireWithRenewal(String lockKey, long timeoutMs, long renewIntervalMs) {
        if (delegate.acquire(lockKey, timeoutMs)) {
            // Schedule renewal task
            ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(
                () -> delegate.extendLock(lockKey, timeoutMs),
                renewIntervalMs,
                renewIntervalMs,
                TimeUnit.MILLISECONDS
            );
            renewalTasks.put(lockKey, task);
            return true;
        }
        return false;
    }
    
    public void release(String lockKey) {
        // Cancel renewal
        ScheduledFuture<?> task = renewalTasks.remove(lockKey);
        if (task != null) {
            task.cancel(false);
        }
        delegate.release(lockKey);
    }
}
Q6: Implement an API Gateway with advanced routing, load balancing, and circuit breaking
java@Component
public class ApiGateway {
    
    // Route configuration
    public static class Route {
        private String path;
        private String serviceId;
        private List<String> methods;
        private Map<String, String> headers;
        private RateLimitConfig rateLimit;
        private CircuitBreakerConfig circuitBreaker;
        private RetryConfig retry;
        private LoadBalancingStrategy loadBalancing;
    }
    
    // Request routing
    @Service
    public class RouteResolver {
        private final List<Route> routes;
        
        public Route resolveRoute(HttpServletRequest request) {
            String path = request.getRequestURI();
            String method = request.getMethod();
            
            return routes.stream()
                .filter(r -> matchesPath(r.getPath(), path))
                .filter(r -> r.getMethods().contains(method))
                .findFirst()
                .orElseThrow(() -> new RouteNotFoundException(path));
        }
        
        private boolean matchesPath(String pattern, String path) {
            // Support path variables: /users/{id}, wildcards: /api/**
            PathMatcher matcher = new AntPathMatcher();
            return matcher.match(pattern, path);
        }
    }
    
    // Load balancing strategies
    public interface LoadBalancer {
        ServiceInstance selectInstance(List<ServiceInstance> instances);
    }
    
    public class RoundRobinLoadBalancer implements LoadBalancer {
        private final AtomicInteger counter = new AtomicInteger(0);
        
        @Override
        public ServiceInstance selectInstance(List<ServiceInstance> instances) {
            int index = counter.getAndIncrement() % instances.size();
            return instances.get(index);
        }
    }
    
    public class WeightedRoundRobinLoadBalancer implements LoadBalancer {
        @Override
        public ServiceInstance selectInstance(List<ServiceInstance> instances) {
            int totalWeight = instances.stream()
                .mapToInt(ServiceInstance::getWeight)
                .sum();
            
            int random = ThreadLocalRandom.current().nextInt(totalWeight);
            int cumulative = 0;
            
            for (ServiceInstance instance : instances) {
                cumulative += instance.getWeight();
                if (random < cumulative) {
                    return instance;
                }
            }
            return instances.get(0);
        }
    }
    
    public class LeastConnectionsLoadBalancer implements LoadBalancer {
        private final Map<String, AtomicInteger> activeConnections;
        
        @Override
        public ServiceInstance selectInstance(List<ServiceInstance> instances) {
            return instances.stream()
                .min(Comparator.comparingInt(i -> 
                    activeConnections.getOrDefault(i.getId(), new AtomicInteger(0)).get()
                ))
                .orElse(instances.get(0));
        }
    }
    
    // Gateway filter chain
    public interface GatewayFilter {
        Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain);
    }
    
    @Component
    public class AuthenticationFilter implements GatewayFilter {
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            String token = exchange.getRequest().getHeaders().getFirst("Authorization");
            
            if (token == null || !isValidToken(token)) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
            
            // Add user context to request
            exchange.getAttributes().put("userId", extractUserId(token));
            return chain.filter(exchange);
        }
    }
    
    @Component
    public class RateLimitFilter implements GatewayFilter {
        private final RateLimiter rateLimiter;
        
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            String userId = exchange.getAttribute("userId");
            
            if (!rateLimiter.allowRequest(userId)) {
                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                return exchange.getResponse().setComplete();
            }
            
            return chain.filter(exchange);
        }
    }
    
    @Component
    public class CircuitBreakerFilter implements GatewayFilter {
        private final Map<String, CircuitBreaker> circuitBreakers;
        
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            Route route = exchange.getAttribute("route");
            CircuitBreaker breaker = circuitBreakers.get(route.getServiceId());
            
            if (breaker.isOpen()) {
                return handleFallback(exchange);
            }
            
            return chain.filter(exchange)
                .doOnSuccess(v -> breaker.recordSuccess())
                .doOnError(e -> breaker.recordFailure());
        }
        
        private Mono<Void> handleFallback(ServerWebExchange exchange) {
            exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
            return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse()
                    .bufferFactory()
                    .wrap("{\"error\":\"Service temporarily unavailable\"}".getBytes()))
            );
        }
    }
    
    @Component
    public class RequestLoggingFilter implements GatewayFilter {
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            long startTime = System.currentTimeMillis();
            
            return chain.filter(exchange)
                .doFinally(signal -> {
                    long duration = System.currentTimeMillis() - startTime;
                    logger.info("Request: {} {} - Status: {} - Duration: {}ms",
                        exchange.getRequest().getMethod(),
                        exchange.getRequest().getURI(),
                        exchange.getResponse().getStatusCode(),
                        duration
                    );
                });
        }
    }
    
    // Main gateway handler
    @Component
    public class GatewayHandler {
        private final RouteResolver routeResolver;
        private final LoadBalancer loadBalancer;
        private final List<GatewayFilter> filters;
        private final WebClient webClient;
        
        public Mono<ServerResponse> handleRequest(ServerRequest request) {
            // 1. Resolve route
            Route route = routeResolver.resolveRoute(request);
            
            // 2. Select instance
            List<ServiceInstance> instances = serviceDiscovery.getInstances(route.getServiceId());
            ServiceInstance instance = loadBalancer.selectInstance(instances);
            
            // 3. Build target URL
            String targetUrl = buildTargetUrl(instance, request.path());
            
            // 4. Apply filters and forward request
            return applyFilters(request)
                .then(forwardRequest(targetUrl, request))
                .flatMap(response -> ServerResponse
                    .status(response.statusCode())
                    .headers(h -> h.addAll(response.headers().asHttpHeaders()))
                    .body(response.bodyToMono(String.class), String.class)
                );
        }
        
        private Mono<ClientResponse> forwardRequest(String url, ServerRequest request) {
            return webClient
                .method(request.method())
                .uri(url)
                .headers(h -> h.addAll(request.headers().asHttpHeaders()))
                .body(request.bodyToMono(String.class), String.class)
                .exchange();RetryNGContinuejava        }
        
        private Mono<Void> applyFilters(ServerRequest request) {
            GatewayFilterChain chain = new DefaultGatewayFilterChain(filters);
            ServerWebExchange exchange = createExchange(request);
            return chain.filter(exchange);
        }
    }
    
    // Request/Response transformation
    @Component
    public class RequestTransformerFilter implements GatewayFilter {
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            // Add/modify headers
            exchange.getRequest().mutate()
                .header("X-Gateway-Time", String.valueOf(System.currentTimeMillis()))
                .header("X-Forwarded-For", getClientIp(exchange))
                .build();
            
            return chain.filter(exchange);
        }
    }
    
    // Response caching
    @Component
    public class ResponseCacheFilter implements GatewayFilter {
        private final CacheManager cacheManager;
        
        @Override
        public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
            String cacheKey = buildCacheKey(exchange.getRequest());
            
            // Try cache first
            CachedResponse cached = cacheManager.get(cacheKey);
            if (cached != null && !cached.isExpired()) {
                return writeCachedResponse(exchange, cached);
            }
            
            // Proceed with request and cache response
            return chain.filter(exchange)
                .doOnSuccess(v -> {
                    if (isCacheable(exchange.getResponse())) {
                        cacheResponse(cacheKey, exchange.getResponse());
                    }
                });
        }
        
        private boolean isCacheable(ServerHttpResponse response) {
            return response.getStatusCode() == HttpStatus.OK &&
                   response.getHeaders().getFirst("Cache-Control") != null;
        }
    }
}
Q7: Design a comprehensive event-driven system with guaranteed ordering and exactly-once processing
javapublic class EventDrivenSystem {
    
    // Event with metadata
    public class DomainEvent {
        private String eventId;
        private String aggregateId;
        private String eventType;
        private long version;
        private LocalDateTime timestamp;
        private String payload;
        private Map<String, String> metadata;
    }
    
    // Event publisher with ordering guarantee
    @Service
    public class OrderedEventPublisher {
        private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
        
        public void publish(DomainEvent event) {
            // Use aggregateId as partition key to ensure ordering per aggregate
            kafkaTemplate.send(
                event.getEventType(),
                event.getAggregateId(), // partition key
                event
            ).addCallback(
                success -> logger.info("Published event: {}", event.getEventId()),
                failure -> handlePublishFailure(event, failure)
            );
        }
        
        private void handlePublishFailure(DomainEvent event, Throwable error) {
            // Retry logic or dead letter queue
            logger.error("Failed to publish event: {}", event.getEventId(), error);
        }
    }
    
    // Exactly-once event consumer using idempotency
    @Service
    public class IdempotentEventConsumer {
        private final ProcessedEventRepository processedEvents;
        
        @KafkaListener(topics = "order-events", groupId = "order-processor")
        public void handleEvent(ConsumerRecord<String, DomainEvent> record) {
            DomainEvent event = record.value();
            
            // Check if already processed (idempotency)
            if (processedEvents.exists(event.getEventId())) {
                logger.info("Event already processed: {}", event.getEventId());
                return;
            }
            
            try {
                // Process event
                processEvent(event);
                
                // Mark as processed (in same transaction)
                markAsProcessed(event);
                
            } catch (Exception e) {
                handleProcessingError(event, e);
            }
        }
        
        @Transactional
        private void processEvent(DomainEvent event) {
            // Business logic
            switch (event.getEventType()) {
                case "OrderCreated":
                    handleOrderCreated(event);
                    break;
                case "OrderPaid":
                    handleOrderPaid(event);
                    break;
                // ... other events
            }
        }
        
        @Transactional
        private void markAsProcessed(DomainEvent event) {
            ProcessedEvent processed = new ProcessedEvent(
                event.getEventId(),
                event.getEventType(),
                LocalDateTime.now()
            );
            processedEvents.save(processed);
        }
    }
    
    // Event ordering with version checking
    @Service
    public class VersionedEventHandler {
        private final Map<String, Long> aggregateVersions;
        private final Queue<DomainEvent> pendingEvents;
        
        public void handleEvent(DomainEvent event) {
            String aggregateId = event.getAggregateId();
            Long currentVersion = aggregateVersions.getOrDefault(aggregateId, 0L);
            
            if (event.getVersion() == currentVersion + 1) {
                // Expected version - process immediately
                processInOrder(event);
                aggregateVersions.put(aggregateId, event.getVersion());
                
                // Check if there are pending events that can now be processed
                processPendingEvents(aggregateId);
                
            } else if (event.getVersion() > currentVersion + 1) {
                // Future event - queue it
                pendingEvents.offer(event);
                logger.warn("Received future event version {} for aggregate {}, current: {}",
                    event.getVersion(), aggregateId, currentVersion);
                
            } else {
                // Old event - already processed
                logger.info("Ignoring old event version {} for aggregate {}, current: {}",
                    event.getVersion(), aggregateId, currentVersion);
            }
        }
        
        private void processPendingEvents(String aggregateId) {
            Long currentVersion = aggregateVersions.get(aggregateId);
            
            List<DomainEvent> toProcess = pendingEvents.stream()
                .filter(e -> e.getAggregateId().equals(aggregateId))
                .filter(e -> e.getVersion() == currentVersion + 1)
                .sorted(Comparator.comparingLong(DomainEvent::getVersion))
                .collect(Collectors.toList());
            
            for (DomainEvent event : toProcess) {
                processInOrder(event);
                aggregateVersions.put(aggregateId, event.getVersion());
                pendingEvents.remove(event);
            }
        }
    }
    
    // Event sourcing with snapshots
    @Service
    public class EventSourcedRepository<T extends Aggregate> {
        private final EventStore eventStore;
        private final SnapshotStore snapshotStore;
        private final int snapshotFrequency = 50;
        
        public T load(String aggregateId) {
            // Try loading from snapshot
            Snapshot<T> snapshot = snapshotStore.getLatest(aggregateId);
            
            long fromVersion = 0;
            T aggregate = null;
            
            if (snapshot != null) {
                aggregate = snapshot.getState();
                fromVersion = snapshot.getVersion();
            } else {
                aggregate = createNewAggregate();
            }
            
            // Load events after snapshot
            List<DomainEvent> events = eventStore.getEvents(aggregateId, fromVersion);
            
            // Replay events
            for (DomainEvent event : events) {
                aggregate.apply(event);
            }
            
            return aggregate;
        }
        
        public void save(T aggregate) {
            List<DomainEvent> uncommittedEvents = aggregate.getUncommittedEvents();
            
            // Save events
            for (DomainEvent event : uncommittedEvents) {
                eventStore.save(event);
            }
            
            // Create snapshot if needed
            if (aggregate.getVersion() % snapshotFrequency == 0) {
                Snapshot<T> snapshot = new Snapshot<>(
                    aggregate.getId(),
                    aggregate.getVersion(),
                    aggregate
                );
                snapshotStore.save(snapshot);
            }
            
            aggregate.markEventsAsCommitted();
        }
    }
    
    // Distributed transaction with Saga
    @Service
    public class EventDrivenSaga {
        private final EventPublisher eventPublisher;
        private final SagaStateRepository sagaStateRepository;
        
        @KafkaListener(topics = "order-events")
        public void handleOrderCreated(OrderCreatedEvent event) {
            String sagaId = event.getOrderId();
            SagaState state = sagaStateRepository.findById(sagaId)
                .orElse(new SagaState(sagaId));
            
            if (state.isCompleted()) {
                return; // Idempotency
            }
            
            try {
                // Execute saga steps
                if (!state.hasCompletedStep("RESERVE_INVENTORY")) {
                    eventPublisher.publish(new ReserveInventoryCommand(event.getOrderId()));
                    state.markStepCompleted("RESERVE_INVENTORY");
                    sagaStateRepository.save(state);
                }
                
            } catch (Exception e) {
                // Trigger compensation
                compensate(state);
            }
        }
        
        @KafkaListener(topics = "inventory-events")
        public void handleInventoryReserved(InventoryReservedEvent event) {
            String sagaId = event.getOrderId();
            SagaState state = sagaStateRepository.findById(sagaId).orElseThrow();
            
            if (!state.hasCompletedStep("PROCESS_PAYMENT")) {
                eventPublisher.publish(new ProcessPaymentCommand(event.getOrderId()));
                state.markStepCompleted("PROCESS_PAYMENT");
                sagaStateRepository.save(state);
            }
        }
        
        private void compensate(SagaState state) {
            List<String> completedSteps = state.getCompletedSteps();
            
            for (int i = completedSteps.size() - 1; i >= 0; i--) {
                String step = completedSteps.get(i);
                eventPublisher.publish(getCompensationEvent(step, state.getSagaId()));
            }
            
            state.markFailed();
            sagaStateRepository.save(state);
        }
    }
    
    // Event replay for rebuilding projections
    @Service
    public class EventReplayService {
        private final EventStore eventStore;
        private final List<EventHandler> handlers;
        
        public void rebuildProjection(String projectionName, LocalDateTime fromDate) {
            logger.info("Rebuilding projection: {}", projectionName);
            
            // Get all events from date
            Stream<DomainEvent> events = eventStore.streamEvents(fromDate);
            
            // Replay events
            events.forEach(event -> {
                for (EventHandler handler : handlers) {
                    if (handler.canHandle(event)) {
                        handler.handle(event);
                    }
                }
            });
            
            logger.info("Projection rebuild completed: {}", projectionName);
        }
        
        public void catchUpProjection(String projectionName) {
            // Get last processed event version
            Long lastVersion = projectionRepository.getLastProcessedVersion(projectionName);
            
            // Stream events from that version
            Stream<DomainEvent> events = eventStore.streamEventsFromVersion(lastVersion + 1);
            
            events.forEach(event -> {
                processEvent(event);
                projectionRepository.updateLastProcessedVersion(projectionName, event.getVersion());
            });
        }
    }
    
    // Dead Letter Queue handler
    @Service
    public class DeadLetterQueueHandler {
        
        @KafkaListener(topics = "order-events.DLT")
        public void handleDeadLetter(ConsumerRecord<String, DomainEvent> record) {
            DomainEvent event = record.value();
            
            logger.error("Event moved to DLT: {}", event.getEventId());
            
            // Store in database for manual review
            DeadLetterEvent dlEvent = new DeadLetterEvent(
                event.getEventId(),
                event.getEventType(),
                event.getPayload(),
                record.offset(),
                LocalDateTime.now()
            );
            deadLetterRepository.save(dlEvent);
            
            // Send alert
            alertService.sendAlert("Event processing failed", event);
        }
        
        public void retryDeadLetterEvent(String eventId) {
            DeadLetterEvent dlEvent = deadLetterRepository.findById(eventId)
                .orElseThrow();
            
            DomainEvent event = reconstructEvent(dlEvent);
            eventPublisher.publish(event);
            
            deadLetterRepository.delete(dlEvent);
        }
    }
}
Q8: Implement a multi-tenant system with data isolation strategies
javapublic class MultiTenantSystem {
    
    // Tenant context holder
    public class TenantContext {
        private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
        
        public static void setTenantId(String tenantId) {
            currentTenant.set(tenantId);
        }
        
        public static String getTenantId() {
            String tenantId = currentTenant.get();
            if (tenantId == null) {
                throw new TenantNotSetException();
            }
            return tenantId;
        }
        
        public static void clear() {
            currentTenant.remove();
        }
    }
    
    // Strategy 1: Separate Database per Tenant
    @Configuration
    public class SeparateDatabaseStrategy {
        private final Map<String, DataSource> tenantDataSources;
        
        @Bean
        public DataSource dataSource() {
            return new TenantRoutingDataSource();
        }
        
        public class TenantRoutingDataSource extends AbstractRoutingDataSource {
            @Override
            protected Object determineCurrentLookupKey() {
                return TenantContext.getTenantId();
            }
        }
        
        @PostConstruct
        public void initializeTenantDataSources() {
            List<Tenant> tenants = tenantRepository.findAll();
            
            for (Tenant tenant : tenants) {
                HikariDataSource ds = new HikariDataSource();
                ds.setJdbcUrl(tenant.getJdbcUrl());
                ds.setUsername(tenant.getDbUsername());
                ds.setPassword(tenant.getDbPassword());
                
                tenantDataSources.put(tenant.getId(), ds);
            }
        }
    }
    
    // Strategy 2: Shared Database with Discriminator Column
    @Entity
    @Table(name = "orders")
    @FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
    @Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
    public class Order {
        @Id
        private String id;
        
        @Column(name = "tenant_id", nullable = false)
        private String tenantId;
        
        private String customerId;
        private BigDecimal amount;
        
        @PrePersist
        public void setTenant() {
            this.tenantId = TenantContext.getTenantId();
        }
    }
    
    @Component
    public class TenantFilterAspect {
        @Autowired
        private EntityManager entityManager;
        
        @Before("execution(* com.example.repository.*.*(..))")
        public void enableTenantFilter() {
            Session session = entityManager.unwrap(Session.class);
            Filter filter = session.enableFilter("tenantFilter");
            filter.setParameter("tenantId", TenantContext.getTenantId());
        }
    }
    
    // Strategy 3: Separate Schema per Tenant
    @Configuration
    public class SchemaPerTenantStrategy {
        
        public class TenantSchemaResolver {
            public String resolveTenantSchema(String tenantId) {
                return "tenant_" + tenantId;
            }
        }
        
        @Bean
        public MultiTenantConnectionProvider multiTenantConnectionProvider() {
            return new SchemaBasedMultiTenantConnectionProvider();
        }
        
        public class SchemaBasedMultiTenantConnectionProvider 
                implements MultiTenantConnectionProvider {
            
            private final DataSource dataSource;
            private final TenantSchemaResolver schemaResolver;
            
            @Override
            public Connection getConnection(String tenantIdentifier) throws SQLException {
                Connection connection = dataSource.getConnection();
                String schema = schemaResolver.resolveTenantSchema(tenantIdentifier);
                connection.setSchema(schema);
                return connection;
            }
            
            @Override
            public void releaseConnection(String tenantIdentifier, Connection connection) 
                    throws SQLException {
                connection.setSchema("public");
                connection.close();
            }
        }
    }
    
    // Tenant interceptor
    @Component
    public class TenantInterceptor implements HandlerInterceptor {
        
        @Override
        public boolean preHandle(HttpServletRequest request, 
                                HttpServletResponse response, 
                                Object handler) {
            // Extract tenant from header, subdomain, or JWT
            String tenantId = extractTenantId(request);
            
            if (tenantId == null) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return false;
            }
            
            // Validate tenant
            if (!tenantRepository.exists(tenantId)) {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                return false;
            }
            
            TenantContext.setTenantId(tenantId);
            return true;
        }
        
        @Override
        public void afterCompletion(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   Object handler, 
                                   Exception ex) {
            TenantContext.clear();
        }
        
        private String extractTenantId(HttpServletRequest request) {
            // From header
            String tenantId = request.getHeader("X-Tenant-ID");
            if (tenantId != null) return tenantId;
            
            // From subdomain
            String host = request.getServerName();
            if (host.contains(".")) {
                return host.substring(0, host.indexOf('.'));
            }
            
            // From JWT token
            String token = request.getHeader("Authorization");
            if (token != null) {
                return extractTenantFromJWT(token);
            }
            
            return null;
        }
    }
    
    // Tenant-aware caching
    @Service
    public class TenantAwareCacheManager {
        private final CacheManager cacheManager;
        
        public <T> T getCached(String key, Supplier<T> loader) {
            String tenantId = TenantContext.getTenantId();
            String tenantKey = tenantId + ":" + key;
            
            Cache cache = cacheManager.getCache("tenant-cache");
            T value = cache.get(tenantKey, (Class<T>) Object.class);
            
            if (value == null) {
                value = loader.get();
                cache.put(tenantKey, value);
            }
            
            return value;
        }
        
        public void evictTenantCache() {
            String tenantId = TenantContext.getTenantId();
            Cache cache = cacheManager.getCache("tenant-cache");
            
            // Evict all keys for this tenant
            cache.getNativeCache().keySet().stream()
                .filter(key -> key.toString().startsWith(tenantId + ":"))
                .forEach(cache::evict);
        }
    }
    
    // Tenant provisioning
    @Service
    public class TenantProvisioningService {
        
        @Transactional
        public Tenant createTenant(TenantRequest request) {
            // 1. Create tenant record
            Tenant tenant = new Tenant(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getEmail()
            );
            tenantRepository.save(tenant);
            
            // 2. Provision database/schema
            provisionDatabase(tenant);
            
            // 3. Run migrations
            runMigrations(tenant);
            
            // 4. Create default data
            createDefaultData(tenant);
            
            // 5. Setup billing
            billingService.setupBilling(tenant);
            
            return tenant;
        }
        
        private void provisionDatabase(Tenant tenant) {
            switch (isolationStrategy) {
                case SEPARATE_DATABASE:
                    createDatabase(tenant);
                    break;
                case SEPARATE_SCHEMA:
                    createSchema(tenant);
                    break;
                case SHARED_DATABASE:
                    // No additional provisioning needed
                    break;
            }
        }
        
        private void createSchema(Tenant tenant) {
            String schema = "tenant_" + tenant.getId();
            jdbcTemplate.execute("CREATE SCHEMA " + schema);
            
            // Run schema migrations
            Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .load();
            flyway.migrate();
        }
    }
    
    // Tenant-aware message queue
    @Service
    public class TenantAwareMessageProducer {
        private final KafkaTemplate<String, Object> kafkaTemplate;
        
        public void sendMessage(String topic, Object message) {
            String tenantId = TenantContext.getTenantId();
            
            // Add tenant to message headers
            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, message);
            record.headers().add("tenantId", tenantId.getBytes());
            
            kafkaTemplate.send(record);
        }
    }
    
    @Service
    public class TenantAwareMessageConsumer {
        
        @KafkaListener(topics = "orders")
        public void handleMessage(ConsumerRecord<String, Object> record) {
            // Extract tenant from headers
            Header tenantHeader = record.headers().lastHeader("tenantId");
            if (tenantHeader == null) {
                logger.error("Message without tenant ID");
                return;
            }
            
            String tenantId = new String(tenantHeader.value());
            TenantContext.setTenantId(tenantId);
            
            try {
                processMessage(record.value());
            } finally {
                TenantContext.clear();
            }
        }
    }
}
Q9: Design an advanced monitoring and observability system
javapublic class ObservabilitySystem {
    
    // Distributed tracing
    @Component
    public class DistributedTracingAspect {
        private final Tracer tracer;
        
        @Around("@annotation(Traced)")
        public Object trace(ProceedingJoinPoint joinPoint) throws Throwable {
            String operationName = joinPoint.getSignature().getName();
            
            Span span = tracer.buildSpan(operationName)
                .asChildOf(tracer.activeSpan())
                .start();
            
            try (Scope scope = tracer.scopeManager().activate(span)) {
                // Add tags
                span.setTag("class", joinPoint.getTarget().getClass().getSimpleName());
                span.setTag("method", operationName);
                
                // Add baggage (propagated across services)
                span.setBaggageItem("userId", getUserId());
                span.setBaggageItem("tenantId", TenantContext.getTenantId());
                
                Object result = joinPoint.proceed();
                
                span.setTag("status", "success");
                return result;
                
            } catch (Exception e) {
                span.setTag("error", true);
                span.log(Map.of(
                    "event", "error",
                    "error.object", e,
                    "message", e.getMessage()
                ));
                throw e;
            } finally {
                span.finish();
            }
        }
    }
    
    // Custom metrics
    @Component
    public class MetricsCollector {
        private final MeterRegistry registry;
        
        // Counters
        private final Counter orderCreatedCounter;
        private final Counter paymentFailedCounter;
        
        // Gauges
        private final AtomicInteger activeConnections;
        
        // Timers
        private final Timer orderProcessingTimer;
        
        // Distribution Summary
        private final DistributionSummary orderAmountSummary;
        
        public MetricsCollector(MeterRegistry registry) {
            this.registry = registry;
            
            this.orderCreatedCounter = Counter.builder("orders.created")
                .description("Total number of orders created")
                .tags("service", "order-service")
                .register(registry);
            
            this.orderProcessingTimer = Timer.builder("orders.processing.time")
                .description("Time to process an order")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
            
            this.orderAmountSummary = DistributionSummary.builder("orders.amount")
                .description("Order amounts")
                .baseUnit("dollars")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
            
            this.activeConnections = registry.gauge(
                "connections.active",
                new AtomicInteger(0)
            );
        }
        
        public void recordOrderCreated(Order order) {
            orderCreatedCounter.increment();
            orderAmountSummary.record(order.getAmount().doubleValue());
        }
        
        public <T> T timeOrderProcessing(Supplier<T> operation) {
            return orderProcessingTimer.record(operation);
        }
    }
    
    // Structured logging
    @Component
    public class StructuredLogger {
        private final Logger logger = LoggerFactory.getLogger(StructuredLogger.class);
        
        public void logOrderCreated(Order order) {
            MDC.put("orderId", order.getId());
            MDC.put("customerId", order.getCustomerId());
            MDC.put("amount", order.getAmount().toString());
            MDC.put("tenantId", TenantContext.getTenantId());
            MDC.put("traceId", getTraceId());
            
            logger.info("Order created");
            
            MDC.clear();
        }
        
        public void logWithContext(String message, Map<String, String> context) {
            context.forEach(MDC::put);
            logger.info(message);
            MDC.clear();
        }
    }
    
    // Health checks
    @Component
    public class CustomHealthIndicator implements HealthIndicator {
        
        private final DataSource dataSource;
        private final RedisConnectionFactory redis;
        private final RestTemplate externalApi;
        
        @Override
        public Health health() {
            Health.Builder builder = new Health.Builder();
            
            // Check database
            if (!checkDatabase()) {
                return builder.down()
                    .withDetail("database", "Connection failed")
                    .build();
            }
            
            // Check Redis
            if (!checkRedis()) {
                builder.down().withDetail("redis", "Connection failed");
            }
            
            // Check external dependencies
            if (!checkExternalApi()) {
                builder.degraded().withDetail("external-api", "Degraded");
            }
            
            return builder.up()
                .withDetail("database", "ok")
                .withDetail("redis", "ok")
                .withDetail("version", "1.0.0")
                .build();
        }
        
        private boolean checkDatabase() {
            try {
                dataSource.getConnection().close();
                return true;
            } catch (SQLException e) {
                return false;
            }
        }
    }
    
    // Alerts and anomaly detection
    @Service
    public class AlertingService {
        
        @Scheduled(fixedRate = 60000) // Every minute
        public void checkMetrics() {
            // Get metrics
            double errorRate = getErrorRate();
            double responseTime = getAverageResponseTime();
            double cpuUsage = getCpuUsage();
            
            // Check thresholds
            if (errorRate > 0.05) { // 5% error rate
                sendAlert(AlertSeverity.HIGH, 
                    "High error rate detected: " + errorRate);
            }
            
            if (responseTime > 1000) { // 1 second
                sendAlert(AlertSeverity.MEDIUM,
                    "High response time: " + responseTime + "ms");
            }
            
            // Anomaly detection
            if (isAnomaly(errorRate)) {
                sendAlert(AlertSeverity.HIGH,
                    "Anomaly detected in error rate");
            }
        }
        
        private boolean isAnomaly(double currentValue) {
            // Simple moving average with standard deviation
            List<Double> historicalValues = getHistoricalValues();
            double mean = historicalValues.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
            
            double stdDev = calculateStandardDeviation(historicalValues, mean);
            
            // Alert if current value is 3 standard deviations from mean
            return Math.abs(currentValue - mean) > 3 * stdDev;
        }
        
        private void sendAlert(AlertSeverity severity, String message) {
            Alert alert = new Alert(severity, message, LocalDateTime.now());
            
            // Send to multiple channels
            slackService.sendAlert(alert);
            pagerDutyService.triggerIncident(alert);
            emailService.sendAlert(alert);
            
            // Store in database
            alertRepository.save(alert);
        }
    }
    
    // Application Performance Monitoring (APM)
    @Aspect
    @Component
    public class PerformanceMonitoringAspect {
        
        @Around("@annotation(MonitorPerformance)")
        public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
            String methodName = joinPoint.getSignature().toShortString();
            long startTime = System.nanoTime();
            
            Object result = null;
            try {
                result = joinPoint.proceed();
                return result;
            } finally {
                long duration = System.nanoTime() - startTime;
                
                // Record metrics
                recordMethodExecution(methodName, duration);
                
                // Log slow methods
                if (duration > 1_000_000_000) { // 1 second
                    logger.warn("Slow method execution: {} took {}ms", 
                        methodName, duration / 1_000_000);
                }
            }
        }
    }
}

Architect/Lead Level (10+ Years)
Q1: Design a complete platform for microservices including developer experience, deployment, and observability
Requirements:

Self-service developer portal
Automated CI/CD
Service mesh integration
Multi-cloud support
Cost optimization
Security and compliance

Q2: Architect a system to handle 1 billion requests per day with 99.99% availability
Discuss:

Horizontal scaling strategy
Database sharding and partitioning
Caching layers
Load balancing
Disaster recovery
Cost considerations

Q3: Design a migration strategy from a monolith to microservices for a 10-year-old system
Include:

Risk assessment
Phased approach
Data migration strategy
Team organization
Rollback plans
Success metrics

Q4: Implement a chaos engineering framework for microservices
Requirements:

Fault injection
RetryNGContinuejava// Automated testing scenarios
// Monitoring and rollback
// Reporting and insights

public class ChaosEngineeringFramework {
    
    // Chaos experiment definition
    public class ChaosExperiment {
        private String id;
        private String name;
        private String description;
        private ChaosFaultType faultType;
        private TargetSelection targetSelection;
        private Map<String, Object> parameters;
        private SteadyStateHypothesis steadyState;
        private Duration duration;
        private boolean rollbackOnFailure;
    }
    
    public enum ChaosFaultType {
        LATENCY_INJECTION,
        ERROR_INJECTION,
        RESOURCE_EXHAUSTION,
        NETWORK_PARTITION,
        POD_FAILURE,
        NODE_FAILURE,
        DISK_FAILURE,
        CPU_STRESS,
        MEMORY_STRESS
    }
    
    // Steady state hypothesis - what "normal" looks like
    public class SteadyStateHypothesis {
        private String title;
        private List<Probe> probes;
        
        public boolean isValid() {
            return probes.stream().allMatch(Probe::check);
        }
    }
    
    public interface Probe {
        boolean check();
        String getName();
        Map<String, Object> getMetrics();
    }
    
    // Example probes
    public class ResponseTimeProbe implements Probe {
        private final MetricsService metricsService;
        private final double maxResponseTimeMs;
        
        @Override
        public boolean check() {
            double avgResponseTime = metricsService.getAverageResponseTime();
            return avgResponseTime < maxResponseTimeMs;
        }
    }
    
    public class ErrorRateProbe implements Probe {
        private final MetricsService metricsService;
        private final double maxErrorRate;
        
        @Override
        public boolean check() {
            double errorRate = metricsService.getErrorRate();
            return errorRate < maxErrorRate;
        }
    }
    
    public class AvailabilityProbe implements Probe {
        private final String serviceUrl;
        private final RestTemplate restTemplate;
        
        @Override
        public boolean check() {
            try {
                ResponseEntity<String> response = restTemplate.getForEntity(
                    serviceUrl + "/health", 
                    String.class
                );
                return response.getStatusCode().is2xxSuccessful();
            } catch (Exception e) {
                return false;
            }
        }
    }
    
    // Chaos experiment executor
    @Service
    public class ChaosExperimentExecutor {
        
        public ExperimentResult execute(ChaosExperiment experiment) {
            logger.info("Starting chaos experiment: {}", experiment.getName());
            
            ExperimentResult result = new ExperimentResult(experiment.getId());
            
            try {
                // 1. Verify steady state before experiment
                if (!experiment.getSteadyState().isValid()) {
                    result.setStatus(ExperimentStatus.FAILED);
                    result.setMessage("Steady state not valid before experiment");
                    return result;
                }
                result.recordSteadyStateBefore(true);
                
                // 2. Inject fault
                FaultInjector injector = getFaultInjector(experiment.getFaultType());
                FaultContext faultContext = injector.inject(
                    experiment.getTargetSelection(),
                    experiment.getParameters()
                );
                result.recordFaultInjected(faultContext);
                
                // 3. Observe system behavior during fault
                observeSystem(experiment.getDuration(), result);
                
                // 4. Check steady state during fault (system should be resilient)
                boolean steadyStateDuringFault = experiment.getSteadyState().isValid();
                result.recordSteadyStateDuring(steadyStateDuringFault);
                
                // 5. Remove fault
                injector.remove(faultContext);
                result.recordFaultRemoved();
                
                // 6. Wait for system to recover
                Thread.sleep(5000);
                
                // 7. Verify steady state after experiment
                boolean steadyStateAfter = experiment.getSteadyState().isValid();
                result.recordSteadyStateAfter(steadyStateAfter);
                
                // 8. Determine experiment outcome
                if (steadyStateDuringFault && steadyStateAfter) {
                    result.setStatus(ExperimentStatus.SUCCESSFUL);
                    result.setMessage("System remained resilient during chaos");
                } else {
                    result.setStatus(ExperimentStatus.FAILED);
                    result.setMessage("System did not maintain steady state");
                    
                    if (experiment.isRollbackOnFailure()) {
                        performRollback(experiment);
                    }
                }
                
            } catch (Exception e) {
                result.setStatus(ExperimentStatus.ERROR);
                result.setMessage("Experiment failed with error: " + e.getMessage());
                result.setException(e);
                
                // Emergency rollback
                emergencyRollback(experiment);
            }
            
            // 9. Generate report
            generateReport(result);
            
            return result;
        }
        
        private void observeSystem(Duration duration, ExperimentResult result) {
            long startTime = System.currentTimeMillis();
            long endTime = startTime + duration.toMillis();
            
            while (System.currentTimeMillis() < endTime) {
                MetricsSnapshot snapshot = captureMetrics();
                result.addMetricsSnapshot(snapshot);
                
                try {
                    Thread.sleep(1000); // Capture metrics every second
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
    
    // Fault injectors
    public interface FaultInjector {
        FaultContext inject(TargetSelection targets, Map<String, Object> parameters);
        void remove(FaultContext context);
    }
    
    // Latency injection
    public class LatencyInjector implements FaultInjector {
        private final Map<String, Filter> injectedFilters = new ConcurrentHashMap<>();
        
        @Override
        public FaultContext inject(TargetSelection targets, Map<String, Object> parameters) {
            int latencyMs = (int) parameters.get("latencyMs");
            double percentage = (double) parameters.getOrDefault("percentage", 100.0);
            
            List<String> targetServices = selectTargets(targets);
            String contextId = UUID.randomUUID().toString();
            
            for (String serviceId : targetServices) {
                Filter latencyFilter = new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request,
                                                   HttpServletResponse response,
                                                   FilterChain filterChain) 
                            throws ServletException, IOException {
                        
                        if (ThreadLocalRandom.current().nextDouble() * 100 < percentage) {
                            try {
                                Thread.sleep(latencyMs);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }
                        
                        filterChain.doFilter(request, response);
                    }
                };
                
                injectedFilters.put(contextId + ":" + serviceId, latencyFilter);
                registerFilter(serviceId, latencyFilter);
            }
            
            return new FaultContext(contextId, targetServices, parameters);
        }
        
        @Override
        public void remove(FaultContext context) {
            for (String serviceId : context.getTargetServices()) {
                Filter filter = injectedFilters.remove(context.getId() + ":" + serviceId);
                unregisterFilter(serviceId, filter);
            }
        }
    }
    
    // Error injection
    public class ErrorInjector implements FaultInjector {
        
        @Override
        public FaultContext inject(TargetSelection targets, Map<String, Object> parameters) {
            int statusCode = (int) parameters.getOrDefault("statusCode", 500);
            double percentage = (double) parameters.getOrDefault("percentage", 100.0);
            String errorMessage = (String) parameters.getOrDefault("message", "Chaos error");
            
            List<String> targetServices = selectTargets(targets);
            String contextId = UUID.randomUUID().toString();
            
            for (String serviceId : targetServices) {
                Filter errorFilter = new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request,
                                                   HttpServletResponse response,
                                                   FilterChain filterChain) 
                            throws ServletException, IOException {
                        
                        if (ThreadLocalRandom.current().nextDouble() * 100 < percentage) {
                            response.setStatus(statusCode);
                            response.getWriter().write(errorMessage);
                            return;
                        }
                        
                        filterChain.doFilter(request, response);
                    }
                };
                
                registerFilter(serviceId, errorFilter);
            }
            
            return new FaultContext(contextId, targetServices, parameters);
        }
    }
    
    // Pod/Container failure injection (Kubernetes)
    public class PodFailureInjector implements FaultInjector {
        private final KubernetesClient k8sClient;
        
        @Override
        public FaultContext inject(TargetSelection targets, Map<String, Object> parameters) {
            String namespace = (String) parameters.getOrDefault("namespace", "default");
            int killCount = (int) parameters.getOrDefault("killCount", 1);
            
            List<Pod> targetPods = selectPods(targets, namespace);
            List<String> killedPods = new ArrayList<>();
            
            for (int i = 0; i < Math.min(killCount, targetPods.size()); i++) {
                Pod pod = targetPods.get(i);
                k8sClient.pods()
                    .inNamespace(namespace)
                    .withName(pod.getMetadata().getName())
                    .delete();
                killedPods.add(pod.getMetadata().getName());
            }
            
            String contextId = UUID.randomUUID().toString();
            return new FaultContext(contextId, killedPods, parameters);
        }
        
        @Override
        public void remove(FaultContext context) {
            // Pods will be recreated automatically by Kubernetes
            // Just log the recovery
            logger.info("Waiting for pods to recover: {}", context.getTargetServices());
        }
    }
    
    // Network partition injection (using iptables or service mesh)
    public class NetworkPartitionInjector implements FaultInjector {
        
        @Override
        public FaultContext inject(TargetSelection targets, Map<String, Object> parameters) {
            String sourceService = (String) parameters.get("sourceService");
            String targetService = (String) parameters.get("targetService");
            
            // Using Istio VirtualService for network partition
            String virtualServiceYaml = String.format("""
                apiVersion: networking.istio.io/v1beta1
                kind: VirtualService
                metadata:
                  name: chaos-network-partition
                spec:
                  hosts:
                  - %s
                  http:
                  - match:
                    - sourceLabels:
                        app: %s
                    fault:
                      abort:
                        percentage:
                          value: 100
                        httpStatus: 503
                """, targetService, sourceService);
            
            k8sClient.load(new ByteArrayInputStream(virtualServiceYaml.getBytes()))
                .createOrReplace();
            
            return new FaultContext(UUID.randomUUID().toString(), 
                List.of(sourceService, targetService), parameters);
        }
        
        @Override
        public void remove(FaultContext context) {
            k8sClient.network().v1beta1().virtualServices()
                .withName("chaos-network-partition")
                .delete();
        }
    }
    
    // Resource exhaustion (CPU/Memory stress)
    public class ResourceStressInjector implements FaultInjector {
        
        @Override
        public FaultContext inject(TargetSelection targets, Map<String, Object> parameters) {
            String resourceType = (String) parameters.get("resourceType"); // CPU or MEMORY
            int percentage = (int) parameters.getOrDefault("percentage", 80);
            
            List<String> targetPods = selectTargets(targets);
            
            for (String podName : targetPods) {
                if ("CPU".equals(resourceType)) {
                    injectCpuStress(podName, percentage);
                } else if ("MEMORY".equals(resourceType)) {
                    injectMemoryStress(podName, percentage);
                }
            }
            
            return new FaultContext(UUID.randomUUID().toString(), targetPods, parameters);
        }
        
        private void injectCpuStress(String podName, int percentage) {
            // Execute stress-ng in the pod
            String command = String.format("stress-ng --cpu 0 --cpu-load %d", percentage);
            k8sClient.pods()
                .withName(podName)
                .inContainer("app")
                .writingOutput(System.out)
                .writingError(System.err)
                .exec("sh", "-c", command);
        }
    }
    
    // Automated chaos testing
    @Service
    public class AutomatedChaosScheduler {
        
        @Scheduled(cron = "0 0 2 * * *") // Run at 2 AM daily
        public void runDailyChaosTests() {
            List<ChaosExperiment> experiments = getChaosTestSuite();
            
            for (ChaosExperiment experiment : experiments) {
                try {
                    ExperimentResult result = chaosExecutor.execute(experiment);
                    
                    if (result.getStatus() == ExperimentStatus.FAILED) {
                        alertService.sendAlert(
                            AlertSeverity.HIGH,
                            "Chaos experiment failed: " + experiment.getName()
                        );
                    }
                    
                    // Store results
                    experimentResultRepository.save(result);
                    
                } catch (Exception e) {
                    logger.error("Failed to execute chaos experiment", e);
                }
                
                // Wait between experiments
                Thread.sleep(60000);
            }
        }
        
        private List<ChaosExperiment> getChaosTestSuite() {
            return List.of(
                // Test 1: Service latency
                ChaosExperiment.builder()
                    .name("Order Service Latency")
                    .faultType(ChaosFaultType.LATENCY_INJECTION)
                    .targetSelection(TargetSelection.byLabel("app", "order-service"))
                    .parameter("latencyMs", 2000)
                    .parameter("percentage", 50.0)
                    .duration(Duration.ofMinutes(5))
                    .steadyState(new SteadyStateHypothesis(
                        List.of(
                            new ResponseTimeProbe(5000),
                            new ErrorRateProbe(0.05),
                            new AvailabilityProbe("http://order-service")
                        )
                    ))
                    .build(),
                
                // Test 2: Pod failure
                ChaosExperiment.builder()
                    .name("Payment Service Pod Failure")
                    .faultType(ChaosFaultType.POD_FAILURE)
                    .targetSelection(TargetSelection.byLabel("app", "payment-service"))
                    .parameter("killCount", 1)
                    .duration(Duration.ofMinutes(10))
                    .steadyState(new SteadyStateHypothesis(
                        List.of(
                            new AvailabilityProbe("http://payment-service"),
                            new ErrorRateProbe(0.01)
                        )
                    ))
                    .build(),
                
                // Test 3: Network partition
                ChaosExperiment.builder()
                    .name("Order to Inventory Network Partition")
                    .faultType(ChaosFaultType.NETWORK_PARTITION)
                    .parameter("sourceService", "order-service")
                    .parameter("targetService", "inventory-service")
                    .duration(Duration.ofMinutes(3))
                    .steadyState(new SteadyStateHypothesis(
                        List.of(
                            new CircuitBreakerProbe("order-service"),
                            new ErrorRateProbe(0.1)
                        )
                    ))
                    .build(),
                
                // Test 4: Resource exhaustion
                ChaosExperiment.builder()
                    .name("High CPU Load on Recommendation Service")
                    .faultType(ChaosFaultType.CPU_STRESS)
                    .targetSelection(TargetSelection.byLabel("app", "recommendation-service"))
                    .parameter("resourceType", "CPU")
                    .parameter("percentage", 90)
                    .duration(Duration.ofMinutes(5))
                    .steadyState(new SteadyStateHypothesis(
                        List.of(
                            new ResponseTimeProbe(3000),
                            new ErrorRateProbe(0.05)
                        )
                    ))
                    .build()
            );
        }
    }
    
    // Game days - coordinated chaos testing
    @Service
    public class GameDayOrchestrator {
        
        public GameDayResult conductGameDay(GameDayScenario scenario) {
            logger.info("Starting Game Day: {}", scenario.getName());
            
            GameDayResult result = new GameDayResult(scenario.getId());
            
            // 1. Setup monitoring
            setupEnhancedMonitoring();
            
            // 2. Notify teams
            notifyTeams(scenario);
            
            // 3. Execute chaos scenarios in sequence
            for (ChaosExperiment experiment : scenario.getExperiments()) {
                logger.info("Executing experiment: {}", experiment.getName());
                
                ExperimentResult expResult = chaosExecutor.execute(experiment);
                result.addExperimentResult(expResult);
                
                // Allow time for observation
                Thread.sleep(scenario.getObservationPeriod().toMillis());
            }
            
            // 4. Execute combined scenarios (multiple faults simultaneously)
            if (scenario.hasCombinedScenarios()) {
                executeCombinedScenarios(scenario.getCombinedScenarios(), result);
            }
            
            // 5. Generate comprehensive report
            GameDayReport report = generateGameDayReport(result);
            
            // 6. Debrief and lessons learned
            scheduleDebrief(scenario, report);
            
            return result;
        }
        
        private void executeCombinedScenarios(List<CombinedScenario> scenarios, 
                                              GameDayResult result) {
            for (CombinedScenario combined : scenarios) {
                logger.info("Executing combined scenario: {}", combined.getName());
                
                // Inject multiple faults simultaneously
                List<FaultContext> activeFaults = new ArrayList<>();
                
                for (ChaosExperiment experiment : combined.getExperiments()) {
                    FaultInjector injector = getFaultInjector(experiment.getFaultType());
                    FaultContext context = injector.inject(
                        experiment.getTargetSelection(),
                        experiment.getParameters()
                    );
                    activeFaults.add(context);
                }
                
                // Observe system behavior with multiple faults
                observeSystemBehavior(combined.getDuration());
                
                // Remove all faults
                for (FaultContext context : activeFaults) {
                    getFaultInjector(context.getFaultType()).remove(context);
                }
            }
        }
    }
    
    // Chaos testing in CI/CD pipeline
    @Service
    public class CICDChaosIntegration {
        
        public boolean runPreProductionChaosTests(String deploymentId) {
            logger.info("Running chaos tests for deployment: {}", deploymentId);
            
            // Deploy to staging environment
            deployToStaging(deploymentId);
            
            // Run lightweight chaos tests
            List<ChaosExperiment> tests = getPreProductionTests();
            
            for (ChaosExperiment test : tests) {
                ExperimentResult result = chaosExecutor.execute(test);
                
                if (result.getStatus() == ExperimentStatus.FAILED) {
                    logger.error("Chaos test failed: {}", test.getName());
                    
                    // Block deployment
                    markDeploymentAsFailed(deploymentId, result);
                    return false;
                }
            }
            
            logger.info("All chaos tests passed for deployment: {}", deploymentId);
            return true;
        }
        
        private List<ChaosExperiment> getPreProductionTests() {
            return List.of(
                // Quick smoke tests with chaos
                createLatencyTest(500, Duration.ofMinutes(2)),
                createErrorInjectionTest(5, Duration.ofMinutes(2)),
                createPodFailureTest(1, Duration.ofMinutes(3))
            );
        }
    }
    
    // Chaos engineering metrics and insights
    @Service
    public class ChaosMetricsAnalyzer {
        
        public ChaosInsights analyzeExperimentResults(List<ExperimentResult> results) {
            ChaosInsights insights = new ChaosInsights();
            
            // Calculate resilience score
            double resilienceScore = calculateResilienceScore(results);
            insights.setResilienceScore(resilienceScore);
            
            // Identify weaknesses
            List<Weakness> weaknesses = identifyWeaknesses(results);
            insights.setWeaknesses(weaknesses);
            
            // Calculate MTTR (Mean Time To Recovery)
            Duration mttr = calculateMTTR(results);
            insights.setMttr(mttr);
            
            // Blast radius analysis
            Map<String, Integer> blastRadius = analyzeBlastRadius(results);
            insights.setBlastRadius(blastRadius);
            
            // Trends over time
            List<ResilienceTrend> trends = analyzeTrends();
            insights.setTrends(trends);
            
            return insights;
        }
        
        private double calculateResilienceScore(List<ExperimentResult> results) {
            if (results.isEmpty()) return 0.0;
            
            long successfulExperiments = results.stream()
                .filter(r -> r.getStatus() == ExperimentStatus.SUCCESSFUL)
                .count();
            
            return (double) successfulExperiments / results.size() * 100;
        }
        
        private List<Weakness> identifyWeaknesses(List<ExperimentResult> results) {
            List<Weakness> weaknesses = new ArrayList<>();
            
            // Group failures by service
            Map<String, Long> failuresByService = results.stream()
                .filter(r -> r.getStatus() == ExperimentStatus.FAILED)
                .flatMap(r -> r.getAffectedServices().stream())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
            
            // Identify services with most failures
            failuresByService.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> {
                    Weakness weakness = new Weakness(
                        entry.getKey(),
                        "High failure rate",
                        entry.getValue(),
                        Severity.HIGH
                    );
                    weaknesses.add(weakness);
                });
            
            return weaknesses;
        }
        
        private Duration calculateMTTR(List<ExperimentResult> results) {
            return results.stream()
                .filter(r -> r.getRecoveryTime() != null)
                .map(ExperimentResult::getRecoveryTime)
                .reduce(Duration.ZERO, Duration::plus)
                .dividedBy(results.size());
        }
    }
    
    // Report generation
    @Service
    public class ChaosReportGenerator {
        
        public void generateReport(ExperimentResult result) {
            ChaosReport report = new ChaosReport();
            
            // Executive summary
            report.setExecutiveSummary(generateExecutiveSummary(result));
            
            // Detailed timeline
            report.setTimeline(generateTimeline(result));
            
            // Metrics visualization
            report.setMetricsCharts(generateMetricsCharts(result));
            
            // Recommendations
            report.setRecommendations(generateRecommendations(result));
            
            // Export to PDF
            pdfGenerator.generate(report, "chaos-report-" + result.getId() + ".pdf");
            
            // Send to stakeholders
            emailService.sendReport(report, getStakeholders());
        }
        
        private String generateExecutiveSummary(ExperimentResult result) {
            return String.format("""
                Chaos Experiment: %s
                Status: %s
                Duration: %s
                
                System Resilience: %s
                Recovery Time: %s
                
                Key Findings:
                - Steady state maintained during fault: %s
                - Steady state recovered after fault: %s
                - Services affected: %d
                
                Recommendations: %s
                """,
                result.getExperimentName(),
                result.getStatus(),
                result.getDuration(),
                result.wasResilient() ? "GOOD" : "NEEDS IMPROVEMENT",
                result.getRecoveryTime(),
                result.wasSteadyStateDuringFault(),
                result.wasSteadyStateAfterFault(),
                result.getAffectedServices().size(),
                String.join("\n- ", result.getRecommendations())
            );
        }
    }
}
Q5: Design a complete API versioning and deprecation strategy
javapublic class APIVersioningStrategy {
    
    // URL versioning
    @RestController
    @RequestMapping("/api/v1/users")
    public class UserControllerV1 {
        @GetMapping("/{id}")
        public UserV1Response getUser(@PathVariable String id) {
            return userService.getUserV1(id);
        }
    }
    
    @RestController
    @RequestMapping("/api/v2/users")
    public class UserControllerV2 {
        @GetMapping("/{id}")
        public UserV2Response getUser(@PathVariable String id) {
            return userService.getUserV2(id);
        }
    }
    
    // Header versioning
    @RestController
    @RequestMapping("/api/users")
    public class UserController {
        
        @GetMapping("/{id}")
        public ResponseEntity<?> getUser(
                @PathVariable String id,
                @RequestHeader(value = "API-Version", defaultValue = "1") String version) {
            
            return switch (version) {
                case "1" -> ResponseEntity.ok(userService.getUserV1(id));
                case "2" -> ResponseEntity.ok(userService.getUserV2(id));
                default -> ResponseEntity.badRequest()
                    .body("Unsupported API version: " + version);
            };
        }
    }
    
    // Content negotiation versioning
    @RestController
    @RequestMapping("/api/users")
    public class UserControllerContentNegotiation {
        
        @GetMapping(value = "/{id}", produces = "application/vnd.company.v1+json")
        public UserV1Response getUserV1(@PathVariable String id) {
            return userService.getUserV1(id);
        }
        
        @GetMapping(value = "/{id}", produces = "application/vnd.company.v2+json")
        public UserV2Response getUserV2(@PathVariable String id) {
            return userService.getUserV2(id);
        }
    }
    
    // Query parameter versioning
    @RestController
    @RequestMapping("/api/users")
    public class UserControllerQueryParam {
        
        @GetMapping("/{id}")
        public ResponseEntity<?> getUser(
                @PathVariable String id,
                @RequestParam(value = "version", defaultValue = "1") String version) {
            
            return switch (version) {
                case "1" -> ResponseEntity.ok(userService.getUserV1(id));
                case "2" -> ResponseEntity.ok(userService.getUserV2(id));
                default -> ResponseEntity.badRequest()
                    .body("Unsupported version");
            };
        }
    }
    
    // Deprecation annotations and warnings
    @Target({ElementType.METHOD, ElementType.TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Deprecated {
        String since();
        String forRemoval() default "";
        String useInstead() default "";
        String reason() default "";
    }
    
    @Aspect
    @Component
    public class DeprecationWarningAspect {
        
        @Around("@annotation(deprecated)")
        public Object addDeprecationWarning(ProceedingJoinPoint joinPoint, 
                                           com.example.Deprecated deprecated) 
                throws Throwable {
            
            // Log usage
            logger.warn("Deprecated API called: {} - Use {} instead",
                joinPoint.getSignature().getName(),
                deprecated.useInstead());
            
            // Add header to response
            HttpServletResponse response = getResponse();
            response.addHeader("Deprecation", "true");
            response.addHeader("Sunset", deprecated.forRemoval());
            response.addHeader("Link", 
                String.format("<%s>; rel=\"successor-version\"", deprecated.useInstead()));
            
            // Track usage metrics
            metricsService.recordDeprecatedApiUsage(
                joinPoint.getSignature().getName(),
                getUserId()
            );
            
            return joinPoint.proceed();
        }
    }
    
    // Version compatibility layer
    @Service
    public class UserServiceVersionAdapter {
        
        public UserV1Response getUserV1(String id) {
            // Get latest version internally
            UserV2Response v2 = getUserV2(id);
            
            // Adapt to V1 format
            return UserV1Response.builder()
                .id(v2.getId())
                .name(v2.getFullName()) // combined field
                .email(v2.getEmail())
                // V1 doesn't have phoneNumber field
                .build();
        }
        
        public UserV2Response getUserV2(String id) {
            User user = userRepository.findById(id);
            
            return UserV2Response.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber()) // new field in V2
                .build();
        }
    }
    
    // Gradual rollout and A/B testing
    @Service
    public class VersionRoutingService {
        
        public String determineVersion(String userId) {
            // Check if user is in beta group
            if (betaUserRepository.exists(userId)) {
                return "v2";
            }
            
            // Gradual rollout - percentage based
            int rolloutPercentage = configService.getV2RolloutPercentage();
            int hash = Math.abs(userId.hashCode() % 100);
            
            if (hash < rolloutPercentage) {
                return "v2";
            }
            
            return "v1";
        }
    }
    
    // API Gateway version routing
    @Component
    public class APIGatewayVersionRouter {
        
        public Route routeRequest(HttpServletRequest request) {
            String version = extractVersion(request);
            String userId = extractUserId(request);
            
            // Determine actual version to use
            String targetVersion = versionRoutingService.determineRetryNGContinueVersion(userId);
        // Route to appropriate backend
        String serviceUrl = getServiceUrl(version, targetVersion);
        
        // Add version tracking headers
        request.setAttribute("requested-version", version);
        request.setAttribute("routed-version", targetVersion);
        
        return new Route(serviceUrl, targetVersion);
    }
    
    private String extractVersion(HttpServletRequest request) {
        // Try multiple sources in priority order
        
        // 1. URL path
        String path = request.getRequestURI();
        Matcher matcher = Pattern.compile("/api/v(\\d+)/").matcher(path);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // 2. Header
        String headerVersion = request.getHeader("API-Version");
        if (headerVersion != null) {
            return headerVersion;
        }
        
        // 3. Accept header (content negotiation)
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("vnd.company.v")) {
            matcher = Pattern.compile("vnd\\.company\\.v(\\d+)").matcher(accept);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        
        // 4. Query parameter
        String queryVersion = request.getParameter("version");
        if (queryVersion != null) {
            return queryVersion;
        }
        
        // Default to latest stable version
        return configService.getLatestStableVersion();
    }
}

// Deprecation lifecycle management
@Service
public class APIDeprecationManager {
    
    public enum DeprecationPhase {
        ACTIVE,           // Current version, fully supported
        DEPRECATED,       // Deprecated but still functional
        SUNSET,          // Will be removed soon, warnings issued
        RETIRED          // No longer available
    }
    
    @Scheduled(cron = "0 0 0 * * *") // Daily
    public void updateDeprecationStatus() {
        List<APIVersion> versions = apiVersionRepository.findAll();
        
        for (APIVersion version : versions) {
            LocalDate now = LocalDate.now();
            
            if (version.getPhase() == DeprecationPhase.ACTIVE) {
                // Check if deprecation date has passed
                if (now.isAfter(version.getDeprecationDate())) {
                    version.setPhase(DeprecationPhase.DEPRECATED);
                    notifyDeprecation(version);
                }
            }
            
            if (version.getPhase() == DeprecationPhase.DEPRECATED) {
                // Check if sunset date is approaching (30 days before)
                if (now.isAfter(version.getSunsetDate().minusDays(30))) {
                    version.setPhase(DeprecationPhase.SUNSET);
                    notifySunset(version);
                }
            }
            
            if (version.getPhase() == DeprecationPhase.SUNSET) {
                // Check if retirement date has passed
                if (now.isAfter(version.getRetirementDate())) {
                    version.setPhase(DeprecationPhase.RETIRED);
                    notifyRetirement(version);
                }
            }
            
            apiVersionRepository.save(version);
        }
    }
    
    private void notifyDeprecation(APIVersion version) {
        // Get all active consumers of this version
        List<Consumer> consumers = consumerRepository.findByVersion(version.getVersion());
        
        for (Consumer consumer : consumers) {
            emailService.send(consumer.getEmail(), 
                "API Version Deprecation Notice",
                String.format("""
                    Dear %s,
                    
                    This is to inform you that API version %s has been deprecated.
                    
                    Deprecation Date: %s
                    Sunset Date: %s
                    Retirement Date: %s
                    
                    Please migrate to version %s as soon as possible.
                    Migration guide: %s
                    
                    Best regards,
                    API Team
                    """,
                    consumer.getName(),
                    version.getVersion(),
                    version.getDeprecationDate(),
                    version.getSunsetDate(),
                    version.getRetirementDate(),
                    version.getSuccessorVersion(),
                    version.getMigrationGuideUrl()
                )
            );
        }
    }
}

// Consumer migration tracking
@Service
public class ConsumerMigrationTracker {
    
    public MigrationStatus trackMigration(String consumerId) {
        Consumer consumer = consumerRepository.findById(consumerId);
        
        // Analyze their API usage over time
        Map<String, Long> versionUsage = getVersionUsageStats(consumerId);
        
        String currentVersion = consumer.getCurrentVersion();
        String targetVersion = configService.getLatestStableVersion();
        
        // Calculate migration progress
        long oldVersionCalls = versionUsage.getOrDefault(currentVersion, 0L);
        long newVersionCalls = versionUsage.getOrDefault(targetVersion, 0L);
        long totalCalls = oldVersionCalls + newVersionCalls;
        
        double migrationPercentage = totalCalls > 0 
            ? (double) newVersionCalls / totalCalls * 100 
            : 0;
        
        return MigrationStatus.builder()
            .consumerId(consumerId)
            .currentVersion(currentVersion)
            .targetVersion(targetVersion)
            .migrationPercentage(migrationPercentage)
            .oldVersionCallsLastWeek(oldVersionCalls)
            .newVersionCallsLastWeek(newVersionCalls)
            .estimatedCompletionDate(estimateCompletionDate(migrationPercentage))
            .build();
    }
    
    @Scheduled(cron = "0 0 9 * * MON") // Every Monday at 9 AM
    public void sendMigrationReminders() {
        List<Consumer> consumers = consumerRepository.findByDeprecatedVersions();
        
        for (Consumer consumer : consumers) {
            MigrationStatus status = trackMigration(consumer.getId());
            
            if (status.getMigrationPercentage() < 100) {
                emailService.send(consumer.getEmail(),
                    "API Migration Reminder",
                    String.format("""
                        Dear %s,
                        
                        Migration Progress: %.2f%%
                        
                        You are still using deprecated API version %s.
                        Old version calls last week: %d
                        New version calls last week: %d
                        
                        Estimated completion: %s
                        
                        Please complete your migration before the retirement date.
                        
                        Need help? Contact us at api-support@company.com
                        """,
                        consumer.getName(),
                        status.getMigrationPercentage(),
                        status.getCurrentVersion(),
                        status.getOldVersionCallsLastWeek(),
                        status.getNewVersionCallsLastWeek(),
                        status.getEstimatedCompletionDate()
                    )
                );
            }
        }
    }
}

// Breaking change detection
@Service
public class BreakingChangeDetector {
    
    public List<BreakingChange> detectBreakingChanges(APISpec oldSpec, APISpec newSpec) {
        List<BreakingChange> breakingChanges = new ArrayList<>();
        
        // Check removed endpoints
        Set<String> removedEndpoints = new HashSet<>(oldSpec.getEndpoints());
        removedEndpoints.removeAll(newSpec.getEndpoints());
        for (String endpoint : removedEndpoints) {
            breakingChanges.add(new BreakingChange(
                BreakingChangeType.ENDPOINT_REMOVED,
                endpoint,
                "Endpoint has been removed"
            ));
        }
        
        // Check for changes in existing endpoints
        for (String endpoint : oldSpec.getEndpoints()) {
            if (newSpec.hasEndpoint(endpoint)) {
                EndpointSpec oldEndpoint = oldSpec.getEndpoint(endpoint);
                EndpointSpec newEndpoint = newSpec.getEndpoint(endpoint);
                
                // Check removed required fields
                Set<String> removedFields = new HashSet<>(oldEndpoint.getResponseFields());
                removedFields.removeAll(newEndpoint.getResponseFields());
                for (String field : removedFields) {
                    breakingChanges.add(new BreakingChange(
                        BreakingChangeType.FIELD_REMOVED,
                        endpoint + "." + field,
                        "Response field has been removed"
                    ));
                }
                
                // Check new required request fields
                Set<String> newRequiredFields = new HashSet<>(newEndpoint.getRequiredRequestFields());
                newRequiredFields.removeAll(oldEndpoint.getRequiredRequestFields());
                for (String field : newRequiredFields) {
                    breakingChanges.add(new BreakingChange(
                        BreakingChangeType.NEW_REQUIRED_FIELD,
                        endpoint + "." + field,
                        "New required field added to request"
                    ));
                }
                
                // Check type changes
                for (String field : oldEndpoint.getResponseFields()) {
                    if (newEndpoint.hasField(field)) {
                        String oldType = oldEndpoint.getFieldType(field);
                        String newType = newEndpoint.getFieldType(field);
                        
                        if (!oldType.equals(newType)) {
                            breakingChanges.add(new BreakingChange(
                                BreakingChangeType.TYPE_CHANGED,
                                endpoint + "." + field,
                                String.format("Type changed from %s to %s", oldType, newType)
                            ));
                        }
                    }
                }
            }
        }
        
        return breakingChanges;
    }
}

// Contract testing for version compatibility
@Service
public class APIContractTester {
    
    public ContractTestResult testBackwardCompatibility(String version) {
        ContractTestResult result = new ContractTestResult(version);
        
        // Load contract tests for this version
        List<ContractTest> tests = contractTestRepository.findByVersion(version);
        
        for (ContractTest test : tests) {
            try {
                // Execute contract test against current implementation
                Response response = executeTest(test);
                
                // Validate response matches contract
                boolean isValid = validateResponse(response, test.getExpectedSchema());
                
                if (!isValid) {
                    result.addFailure(new ContractViolation(
                        test.getName(),
                        "Response does not match contract",
                        test.getExpectedSchema(),
                        response.getBody()
                    ));
                }
                
            } catch (Exception e) {
                result.addError(new ContractTestError(
                    test.getName(),
                    e.getMessage()
                ));
            }
        }
        
        return result;
    }
    
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void runContinuousContractTests() {
        List<String> activeVersions = apiVersionRepository.findActiveVersions();
        
        for (String version : activeVersions) {
            ContractTestResult result = testBackwardCompatibility(version);
            
            if (!result.isSuccessful()) {
                alertService.sendAlert(
                    AlertSeverity.CRITICAL,
                    String.format("Contract test failed for version %s", version)
                );
            }
            
            contractTestResultRepository.save(result);
        }
    }
}

// API documentation versioning
@Service
public class APIDocumentationService {
    
    public void generateVersionedDocs() {
        List<APIVersion> versions = apiVersionRepository.findAll();
        
        for (APIVersion version : versions) {
            // Generate OpenAPI/Swagger spec
            OpenAPISpec spec = generateOpenAPISpec(version);
            
            // Generate human-readable documentation
            String markdown = generateMarkdownDocs(version);
            
            // Generate migration guide if previous version exists
            if (version.getPreviousVersion() != null) {
                String migrationGuide = generateMigrationGuide(
                    version.getPreviousVersion(),
                    version
                );
                docRepository.save(version.getVersion(), "migration.md", migrationGuide);
            }
            
            // Publish docs
            docRepository.save(version.getVersion(), "openapi.yaml", spec.toYaml());
            docRepository.save(version.getVersion(), "README.md", markdown);
        }
    }
    
    private String generateMigrationGuide(String fromVersion, APIVersion toVersion) {
        List<BreakingChange> changes = breakingChangeDetector.detectBreakingChanges(
            getSpec(fromVersion),
            getSpec(toVersion.getVersion())
        );
        
        StringBuilder guide = new StringBuilder();
        guide.append(String.format("# Migration Guide: v%s to v%s\n\n", 
            fromVersion, toVersion.getVersion()));
        
        guide.append("## Breaking Changes\n\n");
        for (BreakingChange change : changes) {
            guide.append(String.format("### %s\n", change.getType()));
            guide.append(String.format("**Affected:** %s\n", change.getLocation()));
            guide.append(String.format("**Description:** %s\n\n", change.getDescription()));
            guide.append(String.format("**Migration:** %s\n\n", change.getMigrationInstructions()));
        }
        
        guide.append("## New Features\n\n");
        for (Feature feature : toVersion.getNewFeatures()) {
            guide.append(String.format("- %s: %s\n", feature.getName(), feature.getDescription()));
        }
        
        guide.append("\n## Code Examples\n\n");
        guide.append(generateCodeExamples(fromVersion, toVersion.getVersion()));
        
        return guide.toString();
    }
}

// Version sunset automation
@Service
public class VersionSunsetAutomation {
    
    @Scheduled(cron = "0 0 0 * * *") // Daily
    public void checkSunsetReadiness() {
        List<APIVersion> sunsettingVersions = apiVersionRepository
            .findByPhase(DeprecationPhase.SUNSET);
        
        for (APIVersion version : sunsettingVersions) {
            SunsetReadiness readiness = assessSunsetReadiness(version);
            
            if (readiness.isReadyForRetirement()) {
                // All consumers have migrated
                retireVersion(version);
            } else if (readiness.requiresIntervention()) {
                // Some consumers still using, send escalation
                escalateSunsetIssue(version, readiness);
            }
        }
    }
    
    private SunsetReadiness assessSunsetReadiness(APIVersion version) {
        // Check if any consumers are still using this version
        long activeConsumers = consumerRepository.countByVersion(version.getVersion());
        
        // Check usage in last 7 days
        long requestsLastWeek = metricsService.getRequestCount(
            version.getVersion(),
            LocalDateTime.now().minusDays(7),
            LocalDateTime.now()
        );
        
        // Check if retirement date has passed
        boolean pastRetirementDate = LocalDate.now()
            .isAfter(version.getRetirementDate());
        
        return SunsetReadiness.builder()
            .version(version.getVersion())
            .activeConsumers(activeConsumers)
            .requestsLastWeek(requestsLastWeek)
            .pastRetirementDate(pastRetirementDate)
            .readyForRetirement(activeConsumers == 0 && pastRetirementDate)
            .requiresIntervention(activeConsumers > 0 && pastRetirementDate)
            .build();
    }
    
    private void retireVersion(APIVersion version) {
        logger.info("Retiring API version: {}", version.getVersion());
        
        // Update version status
        version.setPhase(DeprecationPhase.RETIRED);
        version.setRetiredDate(LocalDate.now());
        apiVersionRepository.save(version);
        
        // Disable endpoints for this version
        disableVersionEndpoints(version);
        
        // Archive documentation
        archiveDocumentation(version);
        
        // Send notification
        notificationService.sendVersionRetired(version);
    }
    
    private void escalateSunsetIssue(APIVersion version, SunsetReadiness readiness) {
        List<Consumer> activeConsumers = consumerRepository
            .findByVersion(version.getVersion());
        
        // Send urgent notification to consumers
        for (Consumer consumer : activeConsumers) {
            emailService.send(consumer.getEmail(),
                "URGENT: API Version Retirement",
                String.format("""
                    Dear %s,
                    
                    API version %s was scheduled for retirement on %s.
                    
                    Your application is still using this version:
                    - Requests in last 7 days: %d
                    
                    This version will be FORCEFULLY retired in 7 days.
                    
                    IMMEDIATE ACTION REQUIRED:
                    1. Migrate to version %s
                    2. Update your application
                    3. Test thoroughly
                    
                    Need urgent support? Call: +1-XXX-XXX-XXXX
                    """,
                    consumer.getName(),
                    version.getVersion(),
                    version.getRetirementDate(),
                    readiness.getRequestsLastWeek(),
                    version.getSuccessorVersion()
                )
            );
        }
        
        // Notify internal teams
        slackService.sendMessage("#api-team",
            String.format("⚠️ Version %s has %d active consumers after retirement date",
                version.getVersion(), readiness.getActiveConsumers())
        );
    }
}
}

---

## **Additional Complex Scenario Questions**

### Q10: Design a Blue-Green deployment system with automated rollback
**Requirements:**
- Zero-downtime deployment
- Automated health checks
- Canary analysis
- Instant rollback capability
- Database migration handling

### Q11: Implement a comprehensive API rate limiting system supporting multiple dimensions
**Requirements:**
- Per-user limits
- Per-API endpoint limits
- Burst allowance
- Distributed rate limiting
- Fair queuing
- Premium tier support

### Q12: Design a data consistency solution for microservices with eventual consistency
**Requirements:**
- Conflict resolution strategies
- Version vectors or CRDTs
- Read-your-writes consistency
- Monotonic reads
- Session consistency

### Q13: Implement a service mesh from scratch
**Requirements:**
- Service discovery
- Load balancing
- Circuit breaking
- Mutual TLS
- Distributed tracing
- Traffic shaping

### Q14: Design a comprehensive backup and disaster recovery system
**Requirements:**
- Point-in-time recovery
- Cross-region replication
- Automated failover
- Data validation
- Recovery testing
- RTO/RPO compliance

### Q15: Implement a distributed cron/scheduler for microservices
**Requirements:**
- High availability
- Exactly-once execution
- Dynamic scheduling
- Failure handling
- Progress tracking
- Distributed locking

---

## **Practical Coding Exercises**

### Exercise 1: Implement a Memory-Efficient LRU Cache with TTL
```java
// Requirements:
// - O(1) get and put operations
// - Automatic expiration based on TTL
// - Thread-safe
// - Memory efficient
// - Support for max size limit
```

### Exercise 2: Build a Request Deduplication System
```java
// Requirements:
// - Detect duplicate requests within a time window
// - Handle idempotency keys
// - Return cached response for duplicates
// - Distribute across multiple instances
```

### Exercise 3: Create a Custom Connection Pool
```java
// Requirements:
// - Min/max connections
// - Connection validation
// - Timeout handling
// - Fair queuing
// - Connection recycling
// - Health monitoring
```

### Exercise 4: Implement Event Sourcing Repository
```java
// Requirements:
// - Store events
// - Rebuild aggregate from events
// - Snapshot support
// - Event replay
// - Concurrent modification handling
```

### Exercise 5: Design Distributed Transaction Coordinator
```java
// Requirements:
// - Two-phase commit
// - Timeout handling
// - Participant registration
// - Rollback support
// - Transaction log persistence
```

---

These comprehensive code-level design patterns and interview questions cover the full spectrum from junior to architect level, emphasizing practical implementation, system design thinking, and real-world problem-solving skills essential for microservices architecture.