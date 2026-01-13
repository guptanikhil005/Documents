# 20 Java Threading Problems

## 1. Race Condition
```java
public class Counter {
    private int count = 0;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}

// Usage
Counter counter = new Counter();
Runnable task = () -> {
    for (int i = 0; i < 1000; i++) {
        counter.increment();
    }
};

Thread t1 = new Thread(task);
Thread t2 = new Thread(task);
t1.start();
t2.start();
t1.join();
t2.join();
System.out.println("Count: " + counter.getCount());
```


## 2. Deadlock
```java
public class DeadlockRisk {
    private static Object resource1 = new Object();
    private static Object resource2 = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized(resource1) {
                System.out.println("Thread 1: Holding resource 1...");
                try { Thread.sleep(50); } catch (InterruptedException e) {}
                System.out.println("Thread 1: Waiting for resource 2...");
                synchronized(resource2) {
                    System.out.println("Thread 1: Holding resource 1 and resource 2...");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized(resource2) {
                System.out.println("Thread 2: Holding resource 2...");
                try { Thread.sleep(50); } catch (InterruptedException e) {}
                System.out.println("Thread 2: Waiting for resource 1...");
                synchronized(resource1) {
                    System.out.println("Thread 2: Holding resource 2 and resource 1...");
                }
            }
        });

        t1.start();
        t2.start();
    }
}
```


## 3. Incorrect Use of Volatile
```java
public class VolatileMisuse {
    private volatile boolean flag = false;
    private int count = 0;

    public void increment() {
        if (!flag) {
            flag = true;
            count++;
            flag = false;
        }
    }
}
```
Issue: Volatile doesn't guarantee atomicity for compound actions.
Resolution: Use synchronized method or AtomicInteger for count.

## 4. Thread Interference in Lazy Initialization
```java
public class Singleton {
    private static Singleton instance;

    private Singleton() {}

    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```
Issue: Not thread-safe; multiple instances could be created.
Resolution: Use double-checked locking or initialize eagerly.

## 5. Incorrect Interrupt Handling
```java
public class IncorrectInterruptHandling extends Thread {
    public void run() {
        while (!Thread.interrupted()) {
            // Do some work
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // Ignoring interrupt
            }
        }
    }
}
```
Issue: Interrupt status is cleared when InterruptedException is thrown.
Resolution: Restore interrupt status in catch block or handle appropriately.

## 6. Memory Consistency Error
```java
public class MemoryConsistencyError {
    private boolean flag = false;
    private int data = 0;

    public void writer() {
        data = 42;
        flag = true;
    }

    public void reader() {
        if (flag) {
            System.out.println(data);
        }
    }
}
```
Issue: No happens-before relationship between writer and reader.
Resolution: Use volatile for flag or synchronize both methods.

## 7. Incorrect Use of Thread.stop()
```java
public class ThreadStopExample extends Thread {
    public void run() {
        while (true) {
            // Do some work
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadStopExample thread = new ThreadStopExample();
        thread.start();
        Thread.sleep(1000);
        thread.stop();
    }
}
```
Issue: Thread.stop() is deprecated and unsafe.
Resolution: Implement a flag-based stopping mechanism.

## 8. Misuse of ThreadLocal
```java
public class ThreadLocalMisuse {
    private static ThreadLocal<Connection> connectionHolder = new ThreadLocal<Connection>() {
        protected Connection initialValue() {
            return DriverManager.getConnection("DB_URL");
        }
    };

    public static Connection getConnection() {
        return connectionHolder.get();
    }
}
```
Issue: ThreadLocal connections are not closed, leading to resource leak.
Resolution: Ensure proper cleanup of ThreadLocal resources.

## 9. Incorrect Implementation of Producer-Consumer
```java
public class ProducerConsumerProblem {
    private final Queue<Integer> queue = new LinkedList<>();
    private final int CAPACITY = 10;

    public void produce() throws InterruptedException {
        while (true) {
            synchronized (queue) {
                while (queue.size() == CAPACITY) {
                    wait();
                }
                queue.add(produceItem());
                notify();
            }
        }
    }

    public void consume() throws InterruptedException {
        while (true) {
            synchronized (queue) {
                while (queue.isEmpty()) {
                    wait();
                }
                Integer item = queue.remove();
                notify();
                consumeItem(item);
            }
        }
    }
}
```
Issue: Using notify() instead of notifyAll() can lead to missed signals.
Resolution: Use notifyAll() to wake up all waiting threads.

## 10. Incorrect Use of Thread Pools
```java
public class ThreadPoolMisuse {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 100; i++) {
            executor.execute(new Task());
        }
    }
}
```
Issue: Thread pool is not shut down, leading to program not terminating.
Resolution: Call executor.shutdown() after submitting all tasks.

## 11. Busy Waiting
```java
public class BusyWaiting {
    private volatile boolean flag = false;

    public void waitForFlag() {
        while (!flag) {
            // Busy waiting
        }
    }

    public void setFlag() {
        flag = true;
    }
}
```
Issue: Busy waiting consumes CPU unnecessarily.
Resolution: Use wait() and notify() or a CountDownLatch.

## 12. Incorrect Use of Callable
```java
public class CallableMisuse {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Integer> future = executor.submit(new Callable<Integer>() {
            public Integer call() throws Exception {
                return computeResult();
            }
        });
        // Use result without checking if computation is done
        try {
            System.out.println(future.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```
Issue: Not handling the blocking nature of Future.get().
Resolution: Use timeout with get() or check isDone() before calling get().

## 13. Thread Starvation
```java
public class ThreadStarvation {
    public synchronized void methodA() {
        while (true) {
            // Long running operation
        }
    }

    public synchronized void methodB() {
        // This method will never get a chance to execute
    }
}
```
Issue: methodA never releases the lock, starving other threads.
Resolution: Use fair locks or redesign to allow lock releasing.

## 14. Incorrect Exception Handling in Threads
```java
public class ExceptionInThread implements Runnable {
    public void run() {
        throw new RuntimeException("Exception in thread");
    }

    public static void main(String[] args) {
        new Thread(new ExceptionInThread()).start();
        System.out.println("Main thread continues execution");
    }
}
```
Issue: Uncaught exception in thread terminates the thread silently.
Resolution: Set an UncaughtExceptionHandler for the thread.

## 15. Misuse of Synchronization
```java
public class SynchronizationMisuse {
    private final Object lock = new Object();

    public void method1() {
        synchronized (lock) {
            // Some operations
        }
    }

    public synchronized void method2() {
        // Some operations
    }
}
```
Issue: Inconsistent synchronization using different locks.
Resolution: Use the same lock consistently or synchronize on 'this'.

## 16. Incorrect Implementation of ReadWriteLock
```java
public class ReadWriteLockMisuse {
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock = rwLock.readLock();
    private final Lock writeLock = rwLock.writeLock();

    public void read() {
        readLock.lock();
        try {
            // Read operation
        } finally {
            writeLock.unlock(); // Incorrect: should be readLock.unlock()
        }
    }
}
```
Issue: Mismatched lock and unlock operations.
Resolution: Ensure that the correct lock is unlocked in the finally block.

## 17. Thread Leakage
```java
public class ThreadLeakage {
    public static void processTask(Runnable r) {
        new Thread(r).start();
    }

    public static void main(String[] args) {
        for (int i = 0; i < 1000000; i++) {
            processTask(() -> {
                // Some short task
            });
        }
    }
}
```
Issue: Creating too many threads can lead to resource exhaustion.
Resolution: Use a thread pool to limit the number of threads.

## 18. Incorrect Use of CountDownLatch
```java
public class CountDownLatchMisuse {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(() -> {
            try {
                latch.await();
                System.out.println("Task executed");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        System.out.println("Main thread doing something");
        // Forgot to countDown the latch
    }
}
```
Issue: CountDownLatch is never counted down, causing waiting thread to block indefinitely.
Resolution: Call latch.countDown() after the main thread's work is done.

## 19. Incorrect Implementations of Lock-Free Algorithms
```java
public class LockFreeStackMisuse<E> {
    private AtomicReference<Node<E>> top = new AtomicReference<>();

    public void push(E item) {
        Node<E> newNode = new Node<>(item);
        Node<E> oldTop;
        do {
            oldTop = top.get();
            newNode.next = oldTop;
        } while (!top.compareAndSet(oldTop, newNode));
    }

    public E pop() {
        Node<E> oldTop;
        Node<E> newTop;
        do {
            oldTop = top.get();
            if (oldTop == null) return null;
            newTop = oldTop.next;
        } while (!top.compareAndSet(oldTop, newTop));
        return oldTop.item;
    }

    private static class Node<E> {
        E item;
        Node<E> next;
        Node(E item) { this.item = item; }
    }
}
```
Issue: This implementation suffers from the ABA problem.
Resolution: Use AtomicStampedReference to detect ABA situations.

## 20. Incorrect Use of Condition Variables
```java
public class ConditionVariableMisuse {
    private final Lock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private boolean flag = false;

    public void waitForFlag() throws InterruptedException {
        lock.lock();
        try {
            while (!flag) {
                condition.await();
            }
        } finally {
            lock.unlock();
        }
    }

    public void setFlag() {
        flag = true;
        condition.signal(); // Signal without holding the lock
    }
}
```
Issue: Signaling a condition without holding the lock.
Resolution: Acquire the lock before calling signal() on the condition.
