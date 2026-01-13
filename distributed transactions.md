3. How do you implement distributed transactions?
# Implementing Distributed Transactions

## The Problem

```
Scenario: E-commerce Order Processing
1. Deduct $100 from Payment Service (Database A)
2. Reserve item from Inventory Service (Database B)
3. Create order in Order Service (Database C)

Challenge: What if step 2 fails after step 1 succeeds?
Result: Money deducted but no order created! 💸
```

**Distributed transactions ensure ALL operations succeed or ALL fail together across multiple services/databases.**

---

## Approaches to Distributed Transactions

### **1. Two-Phase Commit (2PC)** ⚙️

The traditional approach with a coordinator ensuring atomicity.

#### **How it Works:**

```
Phase 1: PREPARE (Voting Phase)
─────────────────────────────────
Coordinator: "Can everyone commit?"
Service A: "Yes, I'm ready" ✓
Service B: "Yes, I'm ready" ✓
Service C: "No, I failed" ✗

Phase 2: COMMIT/ABORT (Decision Phase)
──────────────────────────────────────
Coordinator: "Everyone ABORT!" (because C failed)
Service A: Rolls back
Service B: Rolls back
Service C: Already failed
```

#### **Implementation Example:**

```java
// Coordinator (Transaction Manager)
public class TwoPhaseCommitCoordinator {
    
    public boolean executeTransaction(List<Participant> participants, 
                                     Transaction transaction) {
        String transactionId = UUID.randomUUID().toString();
        
        // PHASE 1: PREPARE
        List<Boolean> votes = new ArrayList<>();
        for (Participant participant : participants) {
            try {
                boolean vote = participant.prepare(transactionId, transaction);
                votes.add(vote);
                
                if (!vote) {
                    // Early abort if any participant votes NO
                    abortAll(participants, transactionId);
                    return false;
                }
            } catch (Exception e) {
                // Network failure or timeout
                abortAll(participants, transactionId);
                return false;
            }
        }
        
        // All voted YES - PHASE 2: COMMIT
        try {
            commitAll(participants, transactionId);
            return true;
        } catch (Exception e) {
            // This is problematic - some may have committed!
            // Need recovery mechanism
            handleCommitFailure(participants, transactionId);
            return false;
        }
    }
    
    private void abortAll(List<Participant> participants, String txId) {
        for (Participant p : participants) {
            try {
                p.abort(txId);
            } catch (Exception e) {
                // Log and retry
                logFailure(p, txId, "abort");
            }
        }
    }
    
    private void commitAll(List<Participant> participants, String txId) {
        for (Participant p : participants) {
            p.commit(txId);
        }
    }
}

// Participant (Individual Service)
public class PaymentServiceParticipant implements Participant {
    
    private Map<String, Transaction> preparedTransactions = new ConcurrentHashMap<>();
    
    @Override
    public boolean prepare(String transactionId, Transaction tx) {
        try {
            // 1. Validate transaction
            if (!validatePayment(tx)) {
                return false; // Vote NO
            }
            
            // 2. Lock resources (pessimistic locking)
            lockAccount(tx.getAccountId());
            
            // 3. Execute but DON'T commit
            boolean canExecute = executeWithoutCommit(tx);
            
            if (canExecute) {
                // 4. Save transaction state for phase 2
                preparedTransactions.put(transactionId, tx);
                
                // 5. Write to transaction log (durability)
                writeToTransactionLog(transactionId, "PREPARED");
                
                return true; // Vote YES
            }
            
            return false; // Vote NO
            
        } catch (Exception e) {
            return false; // Vote NO on error
        }
    }
    
    @Override
    public void commit(String transactionId) {
        Transaction tx = preparedTransactions.get(transactionId);
        
        // Actually commit to database
        dbConnection.commit();
        
        // Release locks
        unlockAccount(tx.getAccountId());
        
        // Update log
        writeToTransactionLog(transactionId, "COMMITTED");
        
        // Clean up
        preparedTransactions.remove(transactionId);
    }
    
    @Override
    public void abort(String transactionId) {
        Transaction tx = preparedTransactions.get(transactionId);
        
        // Rollback changes
        dbConnection.rollback();
        
        // Release locks
        unlockAccount(tx.getAccountId());
        
        // Update log
        writeToTransactionLog(transactionId, "ABORTED");
        
        // Clean up
        preparedTransactions.remove(transactionId);
    }
}
```

#### **Pros & Cons:**

✅ **Pros:**
- Strong consistency (ACID guarantees)
- All-or-nothing guarantee
- Well understood and proven

❌ **Cons:**
- **Blocking protocol** - participants locked during prepare phase
- **Single point of failure** - coordinator failure blocks everything
- **Poor performance** - synchronous, multiple round trips
- **Not suitable for microservices** - tight coupling

#### **Real-World Usage:**
- Traditional databases (Oracle, MySQL with XA transactions)
- Legacy enterprise systems
- **Rarely used in modern microservices** due to performance issues

---

### **2. Saga Pattern** 🎭

The modern approach for microservices - a sequence of local transactions with compensating actions.

#### **Two Flavors:**

### **A. Choreography (Event-Driven)**

Each service listens to events and knows what to do next.

```
Order Created → Payment Deducted → Inventory Reserved → Order Confirmed
     ↓               ↓                    ↓                    ↓
   Event           Event                Event              Event

If Inventory fails: Emit InventoryFailed event
Payment Service listens and refunds automatically
```

#### **Implementation:**

```java
// Order Service
@Service
public class OrderService {
    
    @Autowired
    private KafkaTemplate<String, Event> kafkaTemplate;
    
    @Transactional
    public void createOrder(OrderRequest request) {
        // 1. Create order in PENDING state
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        order.setAmount(request.getAmount());
        orderRepository.save(order);
        
        // 2. Emit event for next service
        OrderCreatedEvent event = new OrderCreatedEvent(
            order.getId(),
            request.getUserId(),
            request.getAmount(),
            request.getItemId()
        );
        
        kafkaTemplate.send("order-created", event);
    }
    
    // Listen for success/failure from downstream services
    @KafkaListener(topics = "payment-completed")
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        Order order = orderRepository.findById(event.getOrderId());
        order.setStatus(OrderStatus.PAYMENT_COMPLETED);
        orderRepository.save(order);
        // No need to emit event - Payment service already did
    }
    
    @KafkaListener(topics = "payment-failed")
    public void onPaymentFailed(PaymentFailedEvent event) {
        Order order = orderRepository.findById(event.getOrderId());
        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);
        // Saga ends here
    }
    
    @KafkaListener(topics = "inventory-failed")
    public void onInventoryFailed(InventoryFailedEvent event) {
        Order order = orderRepository.findById(event.getOrderId());
        order.setStatus(OrderStatus.FAILED);
        orderRepository.save(order);
        // Don't need to do anything else - Payment service 
        // is also listening and will refund
    }
}

// Payment Service
@Service
public class PaymentService {
    
    @KafkaListener(topics = "order-created")
    @Transactional
    public void processPayment(OrderCreatedEvent event) {
        try {
            // 1. Deduct payment
            Payment payment = new Payment();
            payment.setOrderId(event.getOrderId());
            payment.setUserId(event.getUserId());
            payment.setAmount(event.getAmount());
            payment.setStatus(PaymentStatus.COMPLETED);
            
            paymentRepository.save(payment);
            
            // 2. Emit success event
            PaymentCompletedEvent successEvent = new PaymentCompletedEvent(
                event.getOrderId(),
                event.getUserId(),
                event.getAmount(),
                event.getItemId()
            );
            kafkaTemplate.send("payment-completed", successEvent);
            
        } catch (InsufficientFundsException e) {
            // Emit failure event
            PaymentFailedEvent failEvent = new PaymentFailedEvent(
                event.getOrderId(),
                "Insufficient funds"
            );
            kafkaTemplate.send("payment-failed", failEvent);
        }
    }
    
    // COMPENSATING TRANSACTION - Refund
    @KafkaListener(topics = "inventory-failed")
    @Transactional
    public void refundPayment(InventoryFailedEvent event) {
        Payment payment = paymentRepository.findByOrderId(event.getOrderId());
        
        if (payment != null && payment.getStatus() == PaymentStatus.COMPLETED) {
            // Create refund
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
            
            // Emit refund event
            PaymentRefundedEvent refundEvent = new PaymentRefundedEvent(
                event.getOrderId(),
                payment.getAmount()
            );
            kafkaTemplate.send("payment-refunded", refundEvent);
        }
    }
}

// Inventory Service
@Service
public class InventoryService {
    
    @KafkaListener(topics = "payment-completed")
    @Transactional
    public void reserveInventory(PaymentCompletedEvent event) {
        try {
            // 1. Check and reserve inventory
            Inventory inventory = inventoryRepository.findByItemId(event.getItemId());
            
            if (inventory.getQuantity() < 1) {
                throw new OutOfStockException();
            }
            
            inventory.setQuantity(inventory.getQuantity() - 1);
            inventoryRepository.save(inventory);
            
            // 2. Emit success event
            InventoryReservedEvent successEvent = new InventoryReservedEvent(
                event.getOrderId(),
                event.getItemId()
            );
            kafkaTemplate.send("inventory-reserved", successEvent);
            
        } catch (OutOfStockException e) {
            // Emit failure - triggers compensating transactions
            InventoryFailedEvent failEvent = new InventoryFailedEvent(
                event.getOrderId(),
                event.getItemId(),
                "Out of stock"
            );
            kafkaTemplate.send("inventory-failed", failEvent);
        }
    }
    
    // COMPENSATING TRANSACTION - Release inventory
    @KafkaListener(topics = "order-cancelled")
    @Transactional
    public void releaseInventory(OrderCancelledEvent event) {
        Inventory inventory = inventoryRepository.findByItemId(event.getItemId());
        inventory.setQuantity(inventory.getQuantity() + 1);
        inventoryRepository.save(inventory);
    }
}
```

#### **Flow Visualization:**

```
SUCCESS FLOW:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Order Service:  Create Order (PENDING)
                     ↓
                order-created event
                     ↓
Payment Service: Deduct $100 (COMPLETED)
                     ↓
                payment-completed event
                     ↓
Inventory Service: Reserve Item (RESERVED)
                     ↓
                inventory-reserved event
                     ↓
Order Service:  Update Order (CONFIRMED) ✅


FAILURE FLOW (Inventory fails):
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Order Service:  Create Order (PENDING)
                     ↓
Payment Service: Deduct $100 (COMPLETED)
                     ↓
Inventory Service: Out of Stock ❌
                     ↓
                inventory-failed event
                     ↓
          ┌──────────┴──────────┐
          ↓                     ↓
Payment Service:         Order Service:
Refund $100 ↩️           Mark FAILED
(Compensating)           (Compensating)
```

---

### **B. Orchestration (Centralized Coordinator)**

A central orchestrator manages the saga workflow.

```java
// Saga Orchestrator
@Service
public class OrderSagaOrchestrator {
    
    @Autowired
    private PaymentServiceClient paymentClient;
    
    @Autowired
    private InventoryServiceClient inventoryClient;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private SagaStateRepository sagaStateRepository;
    
    public void executeOrderSaga(OrderRequest request) {
        String sagaId = UUID.randomUUID().toString();
        SagaState state = new SagaState(sagaId);
        
        try {
            // Step 1: Create Order
            state.setCurrentStep(SagaStep.ORDER_CREATED);
            Order order = createOrder(request);
            state.setOrderId(order.getId());
            sagaStateRepository.save(state);
            
            // Step 2: Process Payment
            state.setCurrentStep(SagaStep.PAYMENT_PROCESSING);
            sagaStateRepository.save(state);
            
            PaymentResponse paymentResponse = paymentClient.processPayment(
                new PaymentRequest(order.getId(), request.getAmount())
            );
            
            if (!paymentResponse.isSuccess()) {
                throw new PaymentFailedException();
            }
            
            state.setPaymentId(paymentResponse.getPaymentId());
            state.setCurrentStep(SagaStep.PAYMENT_COMPLETED);
            sagaStateRepository.save(state);
            
            // Step 3: Reserve Inventory
            state.setCurrentStep(SagaStep.INVENTORY_RESERVING);
            sagaStateRepository.save(state);
            
            InventoryResponse inventoryResponse = inventoryClient.reserveInventory(
                new InventoryRequest(order.getId(), request.getItemId())
            );
            
            if (!inventoryResponse.isSuccess()) {
                throw new InventoryFailedException();
            }
            
            // SUCCESS - Mark saga as completed
            state.setCurrentStep(SagaStep.COMPLETED);
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
            sagaStateRepository.save(state);
            
        } catch (PaymentFailedException e) {
            // Compensate: Cancel order
            compensateOrderCreation(state);
            
        } catch (InventoryFailedException e) {
            // Compensate: Refund payment, cancel order
            compensatePayment(state);
            compensateOrderCreation(state);
            
        } catch (Exception e) {
            // Generic failure - compensate all completed steps
            compensateAll(state);
        }
    }
    
    private void compensatePayment(SagaState state) {
        if (state.getPaymentId() != null) {
            try {
                paymentClient.refundPayment(state.getPaymentId());
                state.addCompensation("Payment refunded");
            } catch (Exception e) {
                // Log for manual intervention
                alertOps("Failed to refund payment", state);
            }
        }
    }
    
    private void compensateOrderCreation(SagaState state) {
        if (state.getOrderId() != null) {
            Order order = orderRepository.findById(state.getOrderId());
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            state.addCompensation("Order cancelled");
        }
    }
    
    private void compensateAll(SagaState state) {
        // Compensate in reverse order
        switch (state.getCurrentStep()) {
            case INVENTORY_RESERVING:
            case INVENTORY_COMPLETED:
                compensateInventory(state);
                // Fall through
            case PAYMENT_PROCESSING:
            case PAYMENT_COMPLETED:
                compensatePayment(state);
                // Fall through
            case ORDER_CREATED:
                compensateOrderCreation(state);
                break;
        }
        
        state.setCurrentStep(SagaStep.COMPENSATED);
        sagaStateRepository.save(state);
    }
}

// Saga State for recovery
@Entity
public class SagaState {
    @Id
    private String sagaId;
    private String orderId;
    private String paymentId;
    private SagaStep currentStep;
    private List<String> compensations = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters/setters
}

enum SagaStep {
    ORDER_CREATED,
    PAYMENT_PROCESSING,
    PAYMENT_COMPLETED,
    INVENTORY_RESERVING,
    INVENTORY_COMPLETED,
    COMPLETED,
    COMPENSATING,
    COMPENSATED,
    FAILED
}
```

---

## **Comparison: Choreography vs Orchestration**

| Aspect | Choreography | Orchestration |
|--------|--------------|---------------|
| **Coordination** | Distributed (event-driven) | Centralized |
| **Coupling** | Loose | Tighter |
| **Complexity** | Distributed across services | Centralized in orchestrator |
| **Visibility** | Harder to track flow | Easy to track in one place |
| **Failure Handling** | Each service handles own | Orchestrator manages |
| **Scalability** | Better (no bottleneck) | Orchestrator can bottleneck |
| **Testing** | Harder (distributed) | Easier (one component) |
| **Best For** | Simple flows, few services | Complex flows, many steps |

---

### **3. Outbox Pattern** 📮

Ensures reliability by writing to database and message queue atomically.

#### **The Problem:**

```java
// ❌ Problem: Non-atomic operations
@Transactional
public void createOrder(Order order) {
    orderRepository.save(order);  // Succeeds ✓
    kafkaTemplate.send("order-created", event);  // Fails ✗
    // Event never sent but order exists in DB!
}
```

#### **Solution: Outbox Pattern**

```java
// Order Service
@Transactional
public void createOrder(OrderRequest request) {
    // 1. Save order to database
    Order order = new Order();
    order.setStatus(OrderStatus.PENDING);
    orderRepository.save(order);
    
    // 2. Save event to outbox table (SAME transaction)
    OutboxEvent outboxEvent = new OutboxEvent();
    outboxEvent.setAggregateType("Order");
    outboxEvent.setAggregateId(order.getId());
    outboxEvent.setEventType("OrderCreated");
    outboxEvent.setPayload(serializeOrderCreatedEvent(order));
    outboxEvent.setCreatedAt(LocalDateTime.now());
    
    outboxRepository.save(outboxEvent);
    
    // Both writes are atomic! ✓
}

// Separate process: Outbox Publisher (polls or CDC)
@Scheduled(fixedDelay = 1000)
public void publishEvents() {
    List<OutboxEvent> unpublishedEvents = outboxRepository
        .findByPublishedFalse()
        .limit(100);
    
    for (OutboxEvent event : unpublishedEvents) {
        try {
            // Publish to Kafka
            kafkaTemplate.send(
                event.getEventType().toLowerCase(),
                event.getPayload()
            );
            
            // Mark as published
            event.setPublished(true);
            event.setPublishedAt(LocalDateTime.now());
            outboxRepository.save(event);
            
        } catch (Exception e) {
            // Will retry in next cycle
            log.error("Failed to publish event", e);
        }
    }
}

// Outbox Table Schema
@Entity
@Table(name = "outbox")
public class OutboxEvent {
    @Id
    @GeneratedValue
    private Long id;
    
    private String aggregateType;  // "Order", "Payment"
    private String aggregateId;    // Order ID
    private String eventType;      // "OrderCreated"
    
    @Column(columnDefinition = "TEXT")
    private String payload;        // JSON of event
    
    private boolean published = false;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    
    @Version
    private Long version;  // Optimistic locking
}
```

#### **Alternative: Change Data Capture (CDC)**

Instead of polling, use tools like:
- **Debezium**: Reads database transaction logs
- **AWS DMS**: For AWS databases
- **Maxwell**: For MySQL

```yaml
# Debezium connector config
{
  "name": "order-outbox-connector",
  "config": {
    "connector.class": "io.debezium.connector.mysql.MySqlConnector",
    "database.hostname": "localhost",
    "database.port": "3306",
    "database.user": "debezium",
    "database.password": "dbz",
    "database.server.id": "184054",
    "database.server.name": "orderdb",
    "table.include.list": "public.outbox",
    "transforms": "outbox",
    "transforms.outbox.type": "io.debezium.transforms.outbox.EventRouter"
  }
}
```

---

### **4. Event Sourcing** 📝

Store all changes as events, derive current state by replaying events.

```java
// Event Store
@Entity
public class OrderEvent {
    @Id
    private String eventId;
    private String orderId;
    private String eventType;  // "OrderCreated", "PaymentProcessed"
    private String eventData;  // JSON
    private int version;       // Event sequence number
    private LocalDateTime timestamp;
}

@Service
public class OrderEventStore {
    
    public void saveEvent(String orderId, DomainEvent event) {
        OrderEvent orderEvent = new OrderEvent();
        orderEvent.setEventId(UUID.randomUUID().toString());
        orderEvent.setOrderId(orderId);
        orderEvent.setEventType(event.getClass().getSimpleName());
        orderEvent.setEventData(serialize(event));
        orderEvent.setVersion(getNextVersion(orderId));
        orderEvent.setTimestamp(LocalDateTime.now());
        
        eventRepository.save(orderEvent);
        
        // Publish to event bus
        eventBus.publish(event);
    }
    
    public Order rebuildOrder(String orderId) {
        List<OrderEvent> events = eventRepository
            .findByOrderIdOrderByVersionAsc(orderId);
        
        Order order = new Order(orderId);
        
        for (OrderEvent event : events) {
            DomainEvent domainEvent = deserialize(event);
            order.apply(domainEvent);  // Replay event
        }
        
        return order;
    }
}

// Order Aggregate
public class Order {
    private String orderId;
    private OrderStatus status;
    private BigDecimal amount;
    private List<DomainEvent> uncommittedEvents = new ArrayList<>();
    
    // Apply events to rebuild state
    public void apply(DomainEvent event) {
        if (event instanceof OrderCreatedEvent) {
            OrderCreatedEvent e = (OrderCreatedEvent) event;
            this.orderId = e.getOrderId();
            this.amount = e.getAmount();
            this.status = OrderStatus.PENDING;
            
        } else if (event instanceof PaymentProcessedEvent) {
            this.status = OrderStatus.PAYMENT_COMPLETED;
            
        } else if (event instanceof InventoryReservedEvent) {
            this.status = OrderStatus.CONFIRMED;
            
        } else if (event instanceof OrderCancelledEvent) {
            this.status = OrderStatus.CANCELLED;
        }
    }
    
    // Command handlers create new events
    public void createOrder(CreateOrderCommand cmd) {
        OrderCreatedEvent event = new OrderCreatedEvent(
            cmd.getOrderId(),
            cmd.getAmount(),
            cmd.getItemId()
        );
        
        apply(event);
        uncommittedEvents.add(event);
    }
}
```

**Benefits:**
- Complete audit trail
- Time-travel debugging (replay to any point)
- Easy to add new views/projections
- Natural fit for event-driven systems

**Challenges:**
- More complex
- Schema evolution
- Event versioning

---

## **5. Try-Confirm/Cancel (TCC)** 

Three-phase protocol for distributed transactions.

```java
public interface TCCParticipant {
    // Phase 1: Reserve resources
    boolean try(TransactionContext context);
    
    // Phase 2a: Commit if all succeeded
    void confirm(TransactionContext context);
    
    // Phase 2b: Rollback if any failed
    void cancel(TransactionContext context);
}

@Service
public class PaymentTCCService implements TCCParticipant {
    
    @Override
    public boolean try(TransactionContext context) {
        // Reserve money (don't actually deduct yet)
        String reservationId = UUID.randomUUID().toString();
        
        PaymentReservation reservation = new PaymentReservation();
        reservation.setId(reservationId);
        reservation.setUserId(context.getUserId());
        reservation.setAmount(context.getAmount());
        reservation.setStatus(ReservationStatus.RESERVED);
        reservation.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        
        reservationRepository.save(reservation);
        
        context.put("paymentReservationId", reservationId);
        return true;
    }
    
    @Override
    public void confirm(TransactionContext context) {
        String reservationId = context.get("paymentReservationId");
        PaymentReservation reservation = reservationRepository.findById(reservationId);
        
        // Actually deduct money
        Payment payment = new Payment();
        payment.setAmount(reservation.getAmount());
        payment.setStatus(PaymentStatus.COMPLETED);
        paymentRepository.save(payment);
        
        // Remove reservation
        reservationRepository.delete(reservation);
    }
    
    @Override
    public void cancel(TransactionContext context) {
        String reservationId = context.get("paymentReservationId");
        PaymentReservation reservation = reservationRepository.findById(reservationId);
        
        // Release reservation
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
}

// TCC Coordinator
@Service
public class TCCCoordinator {
    
    public boolean execute(List<TCCParticipant> participants, 
                          TransactionContext context) {
        // Phase 1: TRY on all participants
        for (TCCParticipant participant : participants) {
            if (!participant.try(context)) {
                // One failed, cancel all
                cancelAll(participants, context);
                return false;
            }
        }
        
        // Phase 2: All succeeded, CONFIRM all
        try {
            confirmAll(participants, context);
            return true;
        } catch (Exception e) {
            // Cleanup best effort
            cancelAll(participants, context);
            return false;
        }
    }
}
```

---

## **Decision Matrix: Which Approach to Use?**

| Scenario | Recommended Approach |
|----------|---------------------|
| Strong consistency required | 2PC (if legacy) or TCC |
| Microservices architecture | Saga (Choreography or Orchestration) |
| High throughput needed | Saga with Choreography |
| Complex workflows | Saga with Orchestration |
| Need audit trail | Event Sourcing + Saga |
| Simple 2-service transaction | Saga with Outbox |
| Eventual consistency acceptable | Saga Choreography |
| Need to replay history | Event Sourcing |

---

## **Best Practices**

### **1. Idempotency**
```java
@Service
public class PaymentService {
    
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // Check if already processed
        Payment existing = paymentRepository
            .findByIdempotencyKey(request.getIdempotencyKey());
        
        if (existing != null) {
            return PaymentResponse.fromPayment(existing);
        }
        
        // Process payment...
        Payment payment = new Payment();
        payment.setIdempotencyKey(request.getIdempotencyKey());
        // ...
        
        return PaymentResponse.fromPayment(payment);
    }
}
```

### **2. Timeout Handling**
```java
@CircuitBreaker(name = "payment", fallbackMethod = "paymentFallback")
@Timeout(duration = 5000)
public PaymentResponse callPaymentService(PaymentRequest request) {
    return paymentClient.process(request);
}
```

### **3. Saga State Persistence**
```java
// Always persist saga state for recovery
@Entity
public class SagaInstance {
    @Id
    private String sagaId;
    private SagaType type;
    private SagaStatus status;
    private String currentStep;
    private String payload;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
```

### **4. Monitoring**
```java
// Add metrics and tracing
@Timed("saga.execution")
@Traced
public void executeSaga(SagaContext context) {
    meterRegistry.counter("saga.started", "type", "order").increment();
    
    try {
        // Execute saga
        meterRegistry.counter("saga.completed", "type", "order").increment();
    } catch (Exception e) {
        meterRegistry.counter("saga.failed", "type", "order").increment();
        throw e;
    }
}
```

---

## **Key Takeaways**

1. **Avoid 2PC in microservices** - use Sagas instead
2. **Use Outbox Pattern** for reliable event publishing
3. **Make operations idempotent** - critical for retries
4. **Choose Choreography** for simple flows, **Orchestration** for complex
5. **Always persist saga state** for failure recovery
6. **Implement compensating transactions** carefully
7. **Add comprehensive monitoring** - distributed transactions are hard to debug!

**The golden rule:** In distributed systems, perfect consistency is expensive. Design for eventual consistency with compensation, not distributed transactions!


========================================

The **Two-Phase Commit (2PC)** protocol is a distributed algorithm that ensures **atomicity** for transactions across multiple, separate computer systems (e.g., databases, microservices).

In simple terms, its goal is to make a distributed transaction an **"all or nothing"** operation. Either all participating systems successfully commit their part of the transaction, or they all roll back (abort), leaving no system in a partially completed state.

---

### The Roles

1.  **Coordinator:** The single node responsible for managing the transaction. It's the "boss" that tells everyone what to do and makes the final decision.
2.  **Participants (or Cohorts):** The 1+ nodes (databases, services, etc.) that are all involved in the transaction. They each perform a piece of the work.

---

### The Two Phases

Imagine a coordinator (a boss) trying to get two participants (Alice and Bob) to both sign a critical, binding contract at the same time.

#### Phase 1: The Prepare Phase (or Voting Phase)

In this phase, the coordinator checks if every participant is *ready and able* to commit.

1.  **Prepare Request:** The coordinator sends a "PREPARE" message to all participants.
    * *Analogy: The boss asks, "Alice, are you 100% ready to sign? Bob, are you 100% ready to sign?"*
2.  **Participant Voting:** Each participant does all the work necessary for the transaction (e.g., validating data, acquiring locks on database rows, writing changes to a temporary log).
    * If a participant *can* guarantee it will be able to commit (no matter what), it durably saves its work and votes **"YES"** (or "READY") back to the coordinator. By voting "YES," it makes a binding promise: it *cannot* unilaterally back out anymore.
    * If a participant *cannot* complete its work for any reason (e.g., a database constraint violation, low disk space), it votes **"NO"** (or "ABORT").
    * *Analogy: Alice and Bob pick up their pens. Alice checks her part of the contract, finds no errors, and says, "YES, I'm ready." Bob checks his part, finds a mistake, and says, "NO, I can't sign this."*

---

#### Phase 2: The Commit Phase (or Completion Phase)

In this phase, the coordinator makes the final, irreversible decision based on the votes.

This phase has two possible outcomes:

**Outcome A: Success (All Voted "YES")**

1.  **Global Commit Decision:** If the coordinator receives a "YES" from *all* participants, it makes the final decision to **COMMIT**.
2.  **Commit Message:** The coordinator sends a "COMMIT" message to all participants.
3.  **Final Commit:** Each participant receives the "COMMIT" message, makes their changes permanent (e.g., applies the log to the database), and releases their locks. They then send an "ACK" (acknowledgment) back to the coordinator.
4.  **Completion:** Once the coordinator gets an "ACK" from all participants, the transaction is complete.
    * *Analogy: The boss hears "YES" from both Alice and Bob. He declares, "Okay, EVERYONE SIGN." Alice signs her page. Bob signs his page. The deal is done.*

**Outcome B: Failure (At Least One Voted "NO")**

1.  **Global Abort Decision:** If the coordinator receives even *one* "NO" vote (or if a participant times out), it makes the final decision to **ABORT**.
2.  **Abort Message:** The coordinator sends an "ABORT" message to all participants.
3.  **Rollback:** Each participant receives the "ABORT" message and rolls back any changes it prepared, discarding its work and releasing its locks.
4.  **Completion:** The transaction is officially failed, and the database is left in its original state.
    * *Analogy: The boss hears "NO" from Bob. He immediately declares, "The deal is OFF. Everyone put your pens down." Alice and Bob tear up their contract pages.*

---

### The Major Drawback: It's a "Blocking" Protocol

2PC is powerful, but it has a famous and severe weakness: **it is a blocking protocol.** The problem lies in what happens if the **coordinator fails**.

* **Scenario:** Imagine in Phase 1, all participants voted "YES" and are now waiting for the coordinator's final decision.
* **The Failure:** The coordinator crashes before it can send the "COMMIT" or "ABORT" message.
* **The Block:** All the participants are now **stuck**. They cannot do anything.
    * They can't **commit**, because the coordinator might have decided to abort (maybe another participant voted "NO" just before the crash).
    * They can't **abort**, because the coordinator might have already decided to commit.
    * Because they voted "YES," they are holding locks on database resources, and they must hold them indefinitely.

These "stuck" participants must wait until the coordinator is rebooted and can tell them the final decision. This can bring parts of the system to a complete halt, which is why 2PC is often avoided in modern, high-availability systems in favor of other patterns (like Sagas or protocols like Paxos/Raft).

***

This video explains the concept of distributed transactions and the role of the 2PC protocol.
* [Distributed Transactions with 2PC](https://www.youtube.com/watch?v=7FgU1D4EnpQ)

http://googleusercontent.com/youtube_content/0