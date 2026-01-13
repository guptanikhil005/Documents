Here is a **clean, interview-friendly, production-grade** explanation of **Spring Boot Transaction Management**, including how @Transactional works, isolation levels, propagation, common pitfalls, and real examples.

---

# ✅ **Spring Boot Transaction Management (Complete Guide)**

Spring Boot uses **Spring Transaction Management** on top of JDBC/JPA/Hibernate to ensure that a group of database operations **executes together (commit)** or **rolls back completely** if an error occurs.

The main annotation is:

```java
@Transactional
```

---

# 🔥 **1. What is a Transaction?**

A **transaction** is a unit of work that must be treated as a single logical operation.

It follows **ACID**:

| Property          | Meaning                                         |
| ----------------- | ----------------------------------------------- |
| **A** Atomicity   | All operations succeed or all fail.             |
| **C** Consistency | DB constraints remain valid.                    |
| **I** Isolation   | One transaction doesn’t affect others.          |
| **D** Durability  | Once committed, data persists even after crash. |

---

# 🔥 **2. How @Transactional Works Internally**

When you annotate a method with `@Transactional`, Spring creates a **proxy** around the method.
When the method is called:

1. **Transaction begins**
2. Your method executes queries
3. If method completes normally → **commit**
4. If runtime exception is thrown → **rollback**

---

# 🔥 **3. Simple Example**

```java
@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Transactional
    public void createUser(User u) {
        repo.save(u);     // insert
    }
}
```

---

# 🔥 **4. Rollback Example**

```java
@Transactional
public void transferMoney(Long from, Long to, int amount) {
    accountRepo.debit(from, amount);
    
    if (amount > 10000) {
        throw new RuntimeException("Amount too large!");
    }

    accountRepo.credit(to, amount);
}
```

If exception occurs → **both debit and credit rollback**.

---

# 🔥 **5. Checked Exception vs Unchecked Exception**

By default:

* **RuntimeException** → rollback
* **Checked Exception** → NOT rollback

To rollback on checked exceptions:

```java
@Transactional(rollbackFor = Exception.class)
public void serviceMethod() throws Exception {
    ...
}
```

---

# 🔥 **6. Transaction Propagation Types**

Propagation defines **what happens when a transactional method calls another transactional method.**

| Type                   | Meaning                                          |
| ---------------------- | ------------------------------------------------ |
| **REQUIRED (default)** | Join existing transaction or create new one      |
| **REQUIRES_NEW**       | Always create a new transaction                  |
| **MANDATORY**          | Must already be inside a transaction             |
| **SUPPORTS**           | If transaction exists, join it; else run without |
| **NOT_SUPPORTED**      | Suspend a running transaction                    |
| **NEVER**              | Must NOT run inside a transaction                |
| **NESTED**             | Savepoint inside a transaction                   |

### Example:

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void logEvent(String msg) {
    logRepo.save(msg);
}
```

---

# 🔥 **7. Transaction Isolation Levels**

Isolation levels determine how concurrent transactions see data.

| Level                | Problems Prevented                    |
| -------------------- | ------------------------------------- |
| **READ_UNCOMMITTED** | Nothing prevented                     |
| **READ_COMMITTED**   | Prevents Dirty Reads                  |
| **REPEATABLE_READ**  | Prevents Dirty + Non-repeatable Reads |
| **SERIALIZABLE**     | Full isolation (slowest)              |

Example:

```java
@Transactional(isolation = Isolation.REPEATABLE_READ)
public void fetchData() {
    ...
}
```

---

# 🔥 **8. Common Pitfalls (Important)**

### ❌ 1. @Transactional **won’t work on private methods**

Spring proxy only wraps **public** methods.

### ❌ 2. Calling @Transactional method from the same class

Self-invocation bypasses proxy → transactional logic won’t run.

### ❌ 3. Using @Transactional on controller layer

Controllers should not contain business logic.

### ❌ 4. Using @Transactional on read-only logic incorrectly

Use:

```java
@Transactional(readOnly = true)
```

Optimizes Hibernate.

---

# 🔥 **9. @Transactional with Read-Only Optimization**

```java
@Transactional(readOnly = true)
public User getUser(Long id) {
    return repo.findById(id).orElse(null);
}
```

Benefits:

* Hibernate disables dirty-checking
* Faster queries

---

# 🔥 **10. Transaction Boundaries in Spring Boot + JPA**

If a service calls multiple repositories:

```java
@Transactional
public void registerUser(User user, Address address) {
    userRepo.save(user);
    addressRepo.save(address);
}
```

Either:

* both INSERTs succeed
* or both rollback if any fails.

---

# 🔥 **11. Real Use Case — Audit Logging with REQUIRES_NEW**

Your system uses audit logs (you mentioned this in context memory).
Even if main transaction fails, you still want audit entry saved.

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void writeAudit(AuditLog log) {
    auditRepo.save(log);
}
```

Even if outer transaction fails, audit transaction commits independently.

---

# Do you want?

✔ A diagram of how Spring Transaction Proxy works
✔ Code showing nested transactions
✔ Code showing failed self-invocation
✔ Your own real project example rewritten with proper @Transactional usage

Just tell me!





Great — here is **everything you requested**, explained clearly and with production-ready examples:

* ✅ A diagram showing **how Spring Transaction Proxy works**
* ✅ Code showing **nested transactions**
* ✅ Code showing **failed self-invocation**
* ✅ A **real example rewritten** using correct `@Transactional` patterns
* ✅ Full explanation of **self-invocation problem**

---

# 📌 **1. How Spring Transaction Proxy Works (Diagram)**

When you add `@Transactional` to a method, Spring does **not** modify your class.
Instead, Spring creates a **Proxy class** around your service.

### 📘 **Diagram**

```
                ┌───────────────────────────┐
                │   Your Service Class       │
                │   (UserService)            │
                └───────────────┬───────────┘
                                ▲
                                │ calls method internally
                                │ (self-invocation)
                                │
                ┌───────────────┴───────────┐
                │   Spring Proxy Layer       │
                │  (Transactional Interceptor)│
                └───────────────┬───────────┘
                                ▲
                                │ only triggered when
                                │ method is called
                                │ from OUTSIDE the class
                ┌───────────────┴───────────┐
                │   Other Service or Controller │
                └──────────────────────────────┘
```

### ✔️ Meaning:

* When another class calls your service → **Proxy intercepts**, starts transaction → works correctly.
* When your class calls its own method → the call bypasses the proxy → **transaction does NOT start**.

---

# 📌 **2. Why Self-Invocation Breaks @Transactional**

### ❌ Wrong (transaction will not run):

```java
@Service
public class OrderService {

    @Transactional
    public void placeOrder() {
        saveOrder();  // INTERNAL CALL → NO TRANSACTION
    }

    @Transactional
    public void saveOrder() {
        // INSERT into DB
    }
}
```

➡ `placeOrder()` calls `saveOrder()` *inside the same object*, not through Spring Proxy.
➡ Proxy cannot intercept → **no transaction**, no rollback.

---

# 📌 **3. Correct Fix (Move Method to Another Bean)**

```java
@Service
public class OrderService {

    @Autowired
    private OrderSaver saver;

    public void placeOrder() {
        saver.saveOrder();  // goes through PROXY → works
    }
}

@Service
public class OrderSaver {

    @Transactional
    public void saveOrder() {
        // DB write, rollback logic works
    }
}
```

Now the call goes through proxy → **transaction applies**.

---

# 📌 **4. Code Showing Nested Transactions**

Spring supports nested transactions using:

```java
Propagation.NESTED
```

### Example:

```java
@Service
public class PaymentService {

    @Autowired
    private LedgerService ledger;

    @Transactional
    public void completePayment() {
        // Part 1 (main transaction)
        savePayment();

        // Part 2 (nested)
        ledger.updateLedger();
    }
}

@Service
public class LedgerService {

    @Transactional(propagation = Propagation.NESTED)
    public void updateLedger() {
        // Has its own SAVEPOINT
        // if this fails → only nested part rolls back
    }
}
```

### 🔍 Behaviour:

* Outer transaction begins.
* Nested transaction creates a **savepoint**.
* If nested fails → rollback only to savepoint.

---

# 📌 **5. Code Showing Failed Self-Invocation**

### ❌ Example where `@Transactional` DOES NOT WORK:

```java
@Service
public class ReportService {

    @Transactional
    public void generateReport() {
        saveReport();   // self-invocation → proxy bypassed → NO TRANSACTION
    }

    @Transactional
    public void saveReport() {
        // DB operations (will NOT be conducted in a transaction)
    }
}
```

### ✔ Why does it fail?

Because the proxy only intercepts **external calls** like:

```
controller -> reportService.generateReport()
```

But internal calls like:

```
generateReport() -> saveReport()
```

bypass Spring proxy → no transactional behavior.

---

# 📌 **6. Real Project Example (Correct Transactional Usage)**

### Your real context:

You are running:

* **Audit logging**
* **Multi-tenant onboarding**
* **Kafka + DB writes**
* **Spring Boot services**

Here’s a **correct pattern** for your audit logging that needs `REQUIRES_NEW`.

---

## ✔ Correct Version (used in production-grade systems)

### `UserService.java`

```java
@Service
public class UserService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private AuditService audit;

    @Transactional
    public void onboardUser(User user) {
        repo.save(user);   // part of main transaction

        audit.logEvent("User onboarded: " + user.getName());  
    }
}
```

### `AuditService.java`

```java
@Service
public class AuditService {

    @Autowired
    private AuditRepository repo;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEvent(String msg) {
        AuditLog log = new AuditLog(msg, LocalDateTime.now());
        repo.save(log);  // committed EVEN IF main transaction fails
    }
}
```

### 💡 Benefit:

* User creation and audit log run in **separate transactions**.
* If user creation fails → audit entry still gets saved.

---

# 📌 **7. Complete Summary (Interview-Ready)**

### ✔ @Transactional works using proxies

### ✔ Self-invocation bypasses proxy → no transaction

### ✔ Move transactional logic to another bean OR use self-injection

### ✔ Propagation defines how multiple transactions interact

### ✔ `REQUIRES_NEW` is best for audit logging

### ✔ `NESTED` uses savepoints

### ✔ `READ_ONLY` improves performance for select queries

---

# Want Me To Also Provide?

✅ A real **diagram of nested transaction savepoints**
✅ A **visual timeline** of how rollback happens
✅ A sample **Spring Boot project structure** for transactional services
✅ A **full working example with controller + service + repo**

Just say **"show me full project example"**.
