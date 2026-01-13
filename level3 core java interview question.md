## Advanced Level

- What is the Java Memory Model (Heap, Stack, Metaspace)?
- Explain garbage collection: types (Serial, Parallel, G1), how it works.
- What is OutOfMemoryError vs StackOverflowError?

In a senior Java interview, these questions test your understanding of how the JVM manages resources "under the hood." Getting these right shows you can build scalable, high-performance applications.

---

### 1. Java Memory Model (JVM Architecture)

The JVM divides memory into specific areas to manage data efficiently.

* **Stack Memory:**
* **What it stores:** Local variables, method calls, and partial results.
* **Nature:** Each thread has its own private stack. It follows LIFO (Last-In-First-Out).
* **Lifetime:** Memory is allocated when a method is called and freed as soon as it returns.


* **Heap Memory:**
* **What it stores:** All objects (e.g., `new String()`) and their instance variables.
* **Nature:** Shared by all threads. This is where Garbage Collection (GC) happens.
* **Lifetime:** Objects live here until they are no longer referenced and are cleared by the GC.


* **Metaspace (formerly PermGen):**
* **What it stores:** Class metadata, static variables, and method definitions.
* **Nature:** It uses **native memory** (outside the JVM heap). It grows automatically based on the OS limits.



---

### 2. Garbage Collection (GC)

Garbage Collection is the process of identifying and deleting objects that are no longer reachable by the application to free up heap space.

#### **How it works: The Mark-and-Sweep Algorithm**

1. **Mark:** The GC starts from "GC Roots" (like static variables or active threads) and marks every object it can reach as "alive."
2. **Sweep:** It scans the heap and removes any object that wasn't marked.
3. **Compact:** It moves the remaining objects together to prevent memory fragmentation.

#### **Types of Garbage Collectors**

* **Serial GC:** Uses a single thread for GC. Good for small applications with low memory requirements.
* **Parallel GC (Throughput Collector):** Uses multiple threads to perform GC. It is the default in many older Java versions and is optimized for high-volume processing.
* **G1 (Garbage First) GC:** The default in modern Java (9+). It divides the heap into regions and prioritizes collecting regions that are mostly empty (hence "Garbage First"). It is designed for low-pause times.
* **ZGC:** A modern, ultra-low-latency collector designed for massive heaps (terabytes) with pauses shorter than 10ms.

---

### 3. OutOfMemoryError vs. StackOverflowError

Both are fatal errors, but they happen in different parts of the memory.

| Feature | `StackOverflowError` | `OutOfMemoryError` (OOM) |
| --- | --- | --- |
| **Location** | **Stack Memory**. | **Heap Memory** (usually). |
| **Primary Cause** | **Deep Recursion**. A method calls itself indefinitely without a base case. | **Memory Leaks** or creating too many objects that stay in use. |
| **Example** | `void recurse() { recurse(); }` | `while(true) { list.add(new Object()); }` |
| **Fix** | Fix the recursive logic or increase `-Xss` (stack size). | Increase `-Xmx` (heap size) or fix the memory leak. |

---

### Interview "Pro Tip": Memory Leaks

If an interviewer asks, *"Can Java have memory leaks even with a Garbage Collector?"*
**Your Answer:** "Yes. A memory leak in Java occurs when an object is no longer needed by the logic, but it is **still referenced** by a static variable or a long-lived collection. Because a reference exists, the GC cannot remove it, eventually leading to an `OutOfMemoryError`."

---

### Summary Checklist

* **Stack** is for execution; **Heap** is for storage.
* **G1 GC** is generally the best all-rounder for modern apps.
* **Metaspace** replaced PermGen in Java 8 to avoid fixed-size memory issues for class metadata.




- Describe class loading process (Bootstrap, Extension, Application loader).
- What is JVM architecture (Class Loader, Runtime Data Areas, Execution Engine)?



In a senior Java interview, these questions test your knowledge of how the JVM transforms a compiled `.class` file into a running program and how it manages the hardware resources of your computer.

---

### 1. JVM Architecture

The JVM is divided into three main subsystems that work together to execute Java programs.

#### **A. Class Loader Subsystem**

This is the first component that handles the loading, linking, and initialization of the `.class` files.

#### **B. Runtime Data Areas (Memory)**

This is the memory allocated by the JVM to the program:

* **Method Area:** Stores class-level data (name, hierarchy) and static variables.
* **Heap Area:** Stores all objects and their instance variables.
* **Stack Area:** Stores local variables and method call "frames." Each thread has its own stack.
* **PC Registers:** Stores the address of the current instruction being executed by the thread.
* **Native Method Stack:** Stores native method information (code written in C/C++).

#### **C. Execution Engine**

This is where the bytecode is actually executed:

* **Interpreter:** Reads bytecode instructions and executes them one by one. It is fast to start but slow to execute.
* **JIT Compiler (Just-In-Time):** Identifies "hot spots" (frequently executed code) and compiles them into native machine code to improve performance.
* **Garbage Collector (GC):** Automatically manages memory by deleting unreachable objects.

---

### 2. The Class Loading Process

Java uses a **Delegation Hierarchy Model** for loading classes. When the JVM needs a class, it doesn't just look for it; it follows a specific chain of command.

#### **The Three Class Loaders:**

1. **Bootstrap Class Loader:** The "Grandparent." It is written in native code (C/C++) and loads core Java APIs located in the `rt.jar` (e.g., `java.lang.*`, `java.util.*`).
2. **Extension Class Loader:** The "Parent." It loads classes from the standard Java extension directories (usually `lib/ext`).
3. **Application (System) Class Loader:** The "Child." It loads classes found on the environment variable `CLASSPATH` or the `-cp` command line option. This is where your custom classes are loaded from.

#### **The Loading Steps (Linking):**

* **Verify:** Ensures the bytecode is valid and doesn't violate security constraints.
* **Prepare:** Allocates memory for static variables and assigns them default values (e.g., `int` becomes `0`).
* **Resolve:** Replaces symbolic references in the code with actual memory addresses.

---

### 3. Interview "Deep Dive": The Delegation Principle

If an interviewer asks, **"What is the Delegation Principle?"**, provide this answer:

> "When a Class Loader receives a request to load a class, it doesn't try to find it itself. It **delegates** the request to its parent. This continues until it reaches the Bootstrap Class Loader. If the Bootstrap cannot find the class, the request trickles back down. If the Application Class Loader also cannot find it, only then do we see the famous `ClassNotFoundException`."

**Why does this matter?** It provides **Security**. Because the request always goes to the Bootstrap loader first, a hacker cannot create a malicious version of `java.lang.Object` and trick the JVM into loading it—the JVM will always find and load the official version from the Bootstrap loader first.

---

- Explain volatile keyword and its use in multithreading.

In a Java concurrency interview, the `volatile` keyword is a "must-know" topic. It addresses how threads communicate with each other through memory and ensures **visibility** of changes across different CPU cores.

---

### 1. What is the `volatile` keyword?

The `volatile` keyword is used to mark a Java variable as "being stored in main memory."

Every thread in Java has its own **local cache** (L1/L2 cache of the CPU) where it stores copies of variables to improve performance. Without `volatile`, if Thread A updates a variable, Thread B might still be looking at its own local cached copy and never see the update. This is known as the **Visibility Problem**.

### 2. How it works

When a variable is declared as `volatile`:

1. **Read:** Every time a thread reads the variable, it goes directly to **Main Memory**, bypassing its local CPU cache.
2. **Write:** Every time a thread writes to the variable, the value is immediately flushed back to **Main Memory**.

This ensures that all threads always see the most recent value of the variable.

---

### 3. Key Use Case: The "Flag" Pattern

The most common use of `volatile` is for a "stop" or "status" flag that is checked by one thread and changed by another.

```java
public class MyThread extends Thread {
    private volatile boolean running = true; // Volatile ensures visibility

    public void run() {
        while (running) {
            // Do some work...
        }
        System.out.println("Thread stopped.");
    }

    public void stopThread() {
        this.running = false;
    }
}

```

**If `running` was NOT volatile:** The `run()` method might enter an infinite loop because the thread might keep reading the initial `true` value from its own CPU cache, even after another thread called `stopThread()`.

---

### 4. Important Interview Distinction: Visibility vs. Atomicity

This is the most common "trap" question regarding `volatile`.

* **Visibility (Solved by `volatile`):** Ensuring that when one thread changes a variable, others see it.
* **Atomicity (NOT solved by `volatile`):** Ensuring that an operation (like `count++`) happens as a single, uninterruptible step.

**Why `volatile` fails at `count++`:**
The operation `i++` is actually three steps:

1. Read `i`.
2. Increment `i`.
3. Write `i`.

If two threads do this at the same time, even with `volatile`, they might both read `5`, increment to `6`, and write `6` back. One increment is lost. To fix this, you need **`synchronized`** or **`AtomicInteger`**.

---

### 5. Summary Table for Interviews

| Feature | `volatile` | `synchronized` |
| --- | --- | --- |
| **Type** | Variable modifier. | Method or Block modifier. |
| **Visibility** | Guarantees visibility. | Guarantees visibility. |
| **Atomicity** | **No** (Cannot handle `i++`). | **Yes** (Prevents race conditions). |
| **Locking** | Non-blocking (very fast). | Blocking (slower due to overhead). |
| **Nullability** | Can be used with nulls. | Used with object monitors. |

---

### Interview "Pro Tip": Happens-Before Guarantee

If an interviewer asks about **"Happens-Before,"** mention that writing to a `volatile` field "happens-before" every subsequent read of that same field. This prevents the compiler from **reordering** code around the volatile variable, which is crucial for things like the **Double-Checked Locking** pattern in Singletons.


- What is synchronization? synchronized method vs block?

In a multi-threading interview, **Synchronization** is the mechanism used to control the access of multiple threads to shared resources. Without it, you face **Race Conditions**, where two threads try to modify the same data at the same time, leading to corrupted values.

---

### 1. What is Synchronization?

Synchronization ensures that only **one thread at a time** can execute a specific section of code that accesses a shared resource.

In Java, every object has a built-in "Lock" (also called a **Monitor**). When a thread enters a synchronized area, it acquires the lock. Any other thread trying to enter must wait until the first thread releases the lock.

---

### 2. Synchronized Method vs. Synchronized Block

This is a frequent comparison question used to check if you understand performance optimization.

#### **A. Synchronized Method**

When you apply the keyword to a whole method, the thread locks the **entire object** for the duration of the method call.

* **Scope:** Entire method.
* **Lock:** On `this` (the current instance).
* **Performance:** Slower, as it locks even the code that might not need protection.

#### **B. Synchronized Block**

You wrap only a specific portion of the code inside `synchronized(lockObject) { ... }`.

* **Scope:** Specific lines of code.
* **Lock:** On any object you specify (often `this` or a dedicated `private final Object lock = new Object();`).
* **Performance:** Faster and more efficient because it reduces the "locking overhead" and allows other threads to access non-critical parts of the method.

---

### 3. Comparison Table for Interview

| Feature | Synchronized Method | Synchronized Block |
| --- | --- | --- |
| **Lock Object** | Locked on current instance (`this`). | Locked on any specific object. |
| **Granularity** | Coarse-grained (locks everything). | Fine-grained (locks only what’s needed). |
| **Performance** | Lower (other threads wait longer). | Higher (shorter waiting time). |
| **Static Use** | Locks the `Class` object. | Can lock the `Class` or a static object. |

---

### 4. Interview "Deep Dive": Static Synchronization

**Interviewer:** "What happens if I have two different objects of the same class? Can two threads enter the synchronized method at the same time?"
**Your Answer:** "Yes, they can! Since each object has its own lock, two threads can enter the synchronized method of *different* instances. If you want to prevent this, you must use **Static Synchronization**, which locks the **Class Object** rather than the instance."

```java
// Locks the entire class, no thread can enter this for ANY instance
public static synchronized void globalUpdate() { 
    // code
}

```

---

### 5. The "Deadlock" Warning

If you are talking about synchronization, the interviewer will likely ask about **Deadlock**.

* **Definition:** A situation where Thread A holds Lock 1 and waits for Lock 2, while Thread B holds Lock 2 and waits for Lock 1.
* **Result:** Both threads are stuck forever.
* **Prevention:** Always acquire locks in the same order across all threads.

---

- Explain Thread vs Runnable. Ways to create threads.
- What is deadlock? Conditions for deadlock. How to detect/avoid?
- Explain wait(), notify(), notifyAll(). Differences from sleep().

In a multi-threading interview, these questions test your ability to manage thread communication and prevent system-wide freezes.

---

### 1. Ways to Create Threads: Thread vs. Runnable

There are two primary ways to create a thread in Java.

* **Extending the `Thread` class:**
* **Usage:** `class MyThread extends Thread { public void run() { ... } }`
* **Cons:** Since Java doesn't support multiple inheritance, you cannot extend any other class if you use this.


* **Implementing the `Runnable` interface:**
* **Usage:** `class MyTask implements Runnable { public void run() { ... } }`
* **Pros:** **Preferred approach.** It allows you to extend another class and keeps your task logic separate from the thread control logic.



---

### 2. Deadlock: The System Freeze

**Deadlock** is a situation where two or more threads are blocked forever, each waiting for a lock held by the other.

#### **The 4 Necessary Conditions (Coffman Conditions):**

1. **Mutual Exclusion:** Only one thread can use a resource at a time.
2. **Hold and Wait:** A thread holding a resource waits for another resource.
3. **No Preemption:** A resource cannot be forcibly taken from a thread.
4. **Circular Wait:** A closed chain of threads exists where each thread holds a resource the next one needs.

#### **How to Detect and Avoid:**

* **Avoidance:** Always acquire locks in a **consistent order**. If all threads lock "A" then "B", a deadlock cannot occur.
* **Timed Locking:** Use `ReentrantLock.tryLock(timeout)` instead of `synchronized` so a thread can give up if it can't get a lock.
* **Detection:** Use tools like **jConsole** or **jVisualVM**, or run a thread dump (`jstack`) to see which threads are stuck.

---

### 3. Thread Communication: `wait()`, `notify()`, and `notifyAll()`

These methods are used for inter-thread communication and belong to the **`Object` class**, not the `Thread` class.

* **`wait()`**: Tells the current thread to release the lock and go to sleep until another thread calls `notify()`.
* **`notify()`**: Wakes up **one** random thread that is waiting on this object's lock.
* **`notifyAll()`**: Wakes up **all** threads waiting on this object. (Generally safer to use).

> **Important Rule:** These methods **must** be called from within a `synchronized` context, otherwise, they throw an `IllegalMonitorStateException`.

---

### 4. `wait()` vs. `sleep()`

This is a very popular comparison question.

| Feature | `wait()` | `sleep()` |
| --- | --- | --- |
| **Class** | `java.lang.Object` | `java.lang.Thread` |
| **Lock Release** | **Releases the lock** while waiting. | **Does NOT release** the lock. |
| **Wake up** | Wakes up via `notify()` or timeout. | Wakes up after the time expires. |
| **Context** | Must be in a `synchronized` block. | Can be called anywhere. |

---

### Interview "Pro Tip": The Consumer-Producer Problem

If an interviewer asks for a real-world use of these methods, mention the **Producer-Consumer pattern**.

* The **Producer** adds data to a queue and calls `notify()` to tell the Consumer data is ready.
* The **Consumer** calls `wait()` if the queue is empty, waiting for the Producer to add something.


- What is Executor framework? ThreadPoolExecutor parameters.
- Explain ReentrantLock vs synchronized. TryLock, fairness.
- What is AtomicInteger? Use cases over synchronized counter.


In advanced Java interviews, these questions move beyond basic threading into **concurrency utilities** (`java.util.concurrent`), which are essential for building high-performance, production-grade applications.

---

### 1. The Executor Framework

The **Executor Framework** was introduced in Java 5 to decouple task submission from task execution. Instead of manually creating `new Thread()` for every task, you use a **Thread Pool**.

**Why use it?** * **Resource Management:** Creating threads is expensive. Reusing existing threads saves memory and CPU.

* **Responsiveness:** Tasks don't have to wait for a new thread to be "spun up."

#### **ThreadPoolExecutor Parameters:**

To truly understand how a thread pool behaves, you must know these five parameters:

1. **Core Pool Size:** The number of threads to keep in the pool, even if they are idle.
2. **Maximum Pool Size:** The maximum number of threads allowed in the pool.
3. **Keep Alive Time:** When the number of threads is greater than the core, this is the maximum time that excess idle threads will wait for new tasks before terminating.
4. **Work Queue:** The queue used to hold tasks before they are executed (e.g., `LinkedBlockingQueue`).
5. **Handler (RejectedExecutionHandler):** The strategy used when a task cannot be accepted (e.g., the queue is full and max threads are reached).

---

### 2. `ReentrantLock` vs. `synchronized`

While `synchronized` is a keyword built into the language, `ReentrantLock` is a class that provides more sophisticated locking features.

| Feature | `synchronized` | `ReentrantLock` |
| --- | --- | --- |
| **Locking** | Implicit (handled by JVM). | Explicit (must call `lock()` and `unlock()`). |
| **Flexibility** | Block-structured (start/end). | Can lock in one method and unlock in another. |
| **TryLock** | No. Thread must wait forever. | **Yes.** `tryLock()` allows a thread to back off if the lock is busy. |
| **Fairness** | No. Any thread can grab the lock. | **Yes.** Can set `fairness = true` to give the lock to the longest-waiting thread. |
| **Interruptibility** | Cannot interrupt a thread waiting for the lock. | Can be interrupted using `lockInterruptibly()`. |

> **Interview Tip:** Always mention that you must use a `finally` block to call `lock.unlock()`. If you forget, the lock is never released, causing a deadlock.

---

### 3. AtomicInteger and Atomic Variables

`AtomicInteger` is used in multi-threaded environments to perform thread-safe operations on a single variable without using `synchronized`.

**How it works (CAS):** It uses a low-level CPU instruction called **Compare-And-Swap (CAS)**. Instead of locking the variable, it checks: *"Is the current value still 5? If yes, change it to 6. If no, someone else changed it, so I will try again."*

**Use Cases over Synchronized Counter:**

* **Performance:** It is much faster than `synchronized` because it is **non-blocking**. It doesn't put threads to sleep or incur context-switching overhead.
* **Simplicity:** No need for complex `try-catch-finally` or lock management for a simple counter.

```java
// Thread-safe without a single 'synchronized' keyword
AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet(); // Atomic version of ++i

```

---

### Summary Checklist for Concurrency

* **Use Executors** for managing groups of threads.
* **Use ReentrantLock** when you need `tryLock()` or fairness.
* **Use Atomics** for simple counters or flags to gain maximum performance.



- ConcurrentHashMap vs HashMap. How CHM ensures thread-safety.
- Explain Java 8 features: lambda, functional interfaces, method reference.
- What are Streams? Intermediate vs terminal operations.
- Optional class: why use it? Methods like ofNullable, orElse.

In a senior Java interview, these topics are the most frequent because they cover how Java has evolved to handle modern hardware (concurrency) and modern coding styles (functional programming).

---

### 1. ConcurrentHashMap (CHM) vs. HashMap

While `HashMap` is not thread-safe, `ConcurrentHashMap` is designed for high-performance concurrent access.

* **How CHM ensures thread-safety:**
* **Java 7 (Segment Locking):** It divided the map into segments, locking only the segment being modified.
* **Java 8+ (Node-Level Locking):** It moved to a finer-grained approach using **CAS (Compare-And-Swap)** for new insertions and **`synchronized` on the bucket head (node)** only during a collision.


* **Key Differences:**
* **Locking:** `HashMap` has no locking; `CHM` locks only specific buckets, allowing multiple threads to read and write to different parts of the map simultaneously.
* **Nulls:** `HashMap` allows one null key; `CHM` **strictly forbids** null keys and values (to avoid ambiguity in a concurrent environment).



---

### 2. Java 8: Lambda & Functional Interfaces

Java 8 moved the language toward **Functional Programming**.

* **Lambda Expressions:** Anonymous functions that allow you to treat code as data.
* *Syntax:* `(parameters) -> { body }`


* **Functional Interfaces:** An interface with exactly **one abstract method**. It is the target type for lambdas.
* *Examples:* `Predicate<T>` (returns boolean), `Function<T, R>` (transforms data), `Consumer<T>` (consumes data).
* **`@FunctionalInterface`**: An optional annotation that ensures the interface stays functional.


* **Method References:** A shorthand for lambdas that call an existing method.
* *Syntax:* `ClassName::methodName` (e.g., `System.out::println`).



---

### 3. Java 8: Streams API

Streams are a sequence of elements from a source (like a List) that support aggregate operations. **Streams do not store data; they move it.**

* **Intermediate Operations:** These are **lazy**. They return a new stream and don't execute until a terminal operation is called.
* *Examples:* `filter()`, `map()`, `sorted()`, `distinct()`.


* **Terminal Operations:** These trigger the processing of the stream and return a result or void.
* *Examples:* `collect()`, `forEach()`, `reduce()`, `count()`.



> **Interview Tip:** Mention that Streams are **declarative**. Instead of saying *how* to iterate (for-loops), you say *what* you want to achieve (filter and collect).

---

### 4. Optional Class

`Optional<T>` is a container object used to represent the presence or absence of a value. It was introduced to reduce **NullPointerExceptions**.

* **Why use it?** It forces the caller to think about the "null case," making the code more readable and safer.
* **Key Methods:**
* **`ofNullable(T value)`:** Returns an Optional describing the value, or an empty Optional if the value is null.
* **`orElse(T other)`:** Returns the value if present, otherwise returns the "other" default value.
* **`ifPresent(Consumer action)`:** Executes the code only if a value is actually there.



---

### 5. Final Interview "Pro Tip": Default & Static Methods in Interfaces

Before Java 8, interfaces could only have abstract methods. Java 8 added:

* **Default Methods:** Methods with a body in an interface. This allows you to add new functionality to existing interfaces (like `forEach` in `Collection`) without breaking the classes that implement them.
* **Static Methods:** Helper methods that belong to the interface class itself.

---

### Summary Table for Java 8 Features

| Feature | Purpose |
| --- | --- |
| **Lambda** | Reduces boilerplate code for anonymous classes. |
| **Streams** | Facilitates functional-style operations on collections. |
| **Optional** | Elegant handling of `null` without `if (x != null)`. |
| **Functional Interface** | The foundation that allows Lambdas to work. |

**You have covered almost the entire Core Java Interview roadmap! Would you like to finish with some Design Patterns (Singleton, Factory) or look at some common String/Array coding logic questions?**



- What is reflection? Pros, cons, getMethod(), invoke().
- Explain annotations: @Override, custom annotation creation.
- What is enum? Can it have constructor, fields, methods?
- Generics: type erasure, bounded types <? extends T>, PECS principle.
- What is covariant return type in overriding?
- Explain transient keyword in serialization.
- What is the difference between shallow and deep copy (cloneable)?
- JVM tuning: -Xms, -Xmx, XX:NewRatio flags.


This final set of questions covers the more advanced and "internal" aspects of Java. These are often used in interviews for Senior or Lead roles to test if a developer understands the language's meta-programming and memory management.

---

### 1. Reflection API

**Reflection** is a feature that allows a program to inspect and modify its own structure (classes, methods, fields) at **runtime**, even if they are private.

* **`getMethod(String name)`**: Used to find a specific public method of a class by its name.
* **`invoke(Object obj, Object... args)`**: Used to execute the method on a specific instance.
* **Pros:** Highly flexible; essential for frameworks like Spring (Dependency Injection) and JUnit (finding `@Test` methods).
* **Cons:** **Slow performance** (bypasses JVM optimizations) and **Security risks** (can break encapsulation by accessing private fields).

---

### 2. Annotations

Annotations provide **metadata** about the code but do not directly affect the logic.

* **`@Override`**: A marker annotation that tells the compiler a method is intended to override a parent method. If the signature doesn't match, the compiler throws an error.
* **Custom Annotations**: Created using `@interface`. You can define when it's available using `@Retention` (e.g., `RUNTIME`) and where it can be used using `@Target` (e.g., `METHOD`).

---

### 3. Enums (Enumerations)

An **Enum** is a special "class" that represents a group of constants.

* **Can it have fields/methods?** **Yes.** Enums in Java are very powerful. They can have constructors, instance variables, and methods.
* **Constructor:** Enum constructors are always **private**. You cannot create an enum instance using `new`.

---

### 4. Generics and PECS

Generics ensure **Type Safety** at compile time.

* **Type Erasure**: To maintain backward compatibility, the JVM "erases" all generic type information at compile time and replaces it with `Object`. This means `List<String>` and `List<Integer>` look the same to the JVM at runtime.
* **Bounded Types**: `<? extends T>` (Upper Bound) means T or any subclass. `<? super T>` (Lower Bound) means T or any superclass.
* **PECS Principle**: **P**roducer **E**xtends, **C**onsumer **S**uper.
* Use `extends` if you are getting data *from* a collection.
* Use `super` if you are adding data *into* a collection.



---

### 5. Covariant Return Type

In method overriding, a **Covariant Return Type** allows the child class method to return a **sub-type** of the return type declared in the parent class.

* *Example:* If `Parent.get()` returns `Animal`, `Child.get()` can return `Dog`. This makes the code more specific and avoids unnecessary casting.

---

### 6. Transient Keyword

The `transient` keyword is used in **Serialization**.

* If a field is marked as `transient`, it will **not be serialized**.
* When the object is reconstructed (deserialized), the transient variable will be assigned its **default value** (e.g., `null` for objects, `0` for ints).
* **Use case:** Storing sensitive data like passwords or temporary cache values that shouldn't be saved to a file.

---

### 7. Shallow Copy vs. Deep Copy

This relates to the `Cloneable` interface and the `clone()` method.

* **Shallow Copy:** The default behavior. It creates a new object, but if that object contains references to other objects, it only copies the **references** (both objects point to the same internal data).
* **Deep Copy:** Creates a new object AND recursively creates new copies of all internal objects. They are completely independent.

---

### 8. JVM Tuning Flags

Interviewers ask this to see if you can optimize a production environment.

| Flag | Meaning |
| --- | --- |
| **`-Xms`** | Initial Heap Size (e.g., `-Xms512m`). |
| **`-Xmx`** | Maximum Heap Size (e.g., `-Xmx2g`). |
| **`-XX:NewRatio`** | Ratio between Young and Old generation (e.g., `2` means Old Gen is 2x larger than Young Gen). |
| **`-Xss`** | Thread Stack Size. |

---