Here’s a **quick summary of Java 8 key features** (introduced in March 2014) 👇

---

### 🌟 **Core Java 8 Features**

1. **Lambda Expressions**

   * Enables writing anonymous methods concisely.
   * **Example:**

     ```java
     List<Integer> list = Arrays.asList(1, 2, 3);
     list.forEach(n -> System.out.println(n));
     ```

2. **Functional Interfaces**

   * An interface with **exactly one abstract method**.
   * Annotated with `@FunctionalInterface`.
   * Example: `Runnable`, `Callable`, `Comparator`.

3. **Stream API**

   * Used to process collections in a **functional style**.
   * Supports operations like `filter`, `map`, `reduce`, `collect`.
   * **Example:**

     ```java
     List<String> names = Arrays.asList("John", "Jane", "Jack");
     names.stream().filter(n -> n.startsWith("J")).forEach(System.out::println);
     ```

4. **Default & Static Methods in Interfaces**

   * Allows adding new methods in interfaces without breaking old implementations.
   * **Example:**

     ```java
     interface Vehicle {
         default void start() { System.out.println("Starting..."); }
     }
     ```

5. **Optional Class**

   * Helps avoid `NullPointerException`.
   * **Example:**

     ```java
     Optional<String> name = Optional.ofNullable(null);
     System.out.println(name.orElse("Default"));
     ```

6. **Date & Time API (java.time)**

   * Modern replacement for `java.util.Date` & `Calendar`.
   * **Example:**

     ```java
     LocalDate today = LocalDate.now();
     LocalDate nextWeek = today.plusWeeks(1);
     ```

7. **Method References**

   * Shorter syntax for calling existing methods.
   * **Example:**

     ```java
     list.forEach(System.out::println);
     ```

8. **Collectors API**

   * Part of `Stream` terminal operations for aggregation.
   * **Example:**

     ```java
     Map<Integer, Long> freq = list.stream()
         .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
     ```

9. **Nashorn JavaScript Engine**

   * Allows execution of JavaScript code inside Java.

10. **Parallel Streams**

    * Enables parallel execution for performance.
    * **Example:**

      ```java
      list.parallelStream().forEach(System.out::println);
      ```

---

Would you like me to give **interview-level questions** (with short answers) based on these features next?



=================


The `compareTo` method in Java is defined in the `Comparable` interface and is used to impose a natural ordering on objects of a class. It compares the current object with another object of the same type and returns an integer indicating their relative order.

### Function Signature
```java
int compareTo(T obj);
```

### Return Values
- A **negative integer** (<0) if the current object is less than the specified object.
- **Zero** (0) if the current object is equal to the specified object.
- A **positive integer** (>0) if the current object is greater than the specified object.

### Purpose
- Defines the natural ordering of objects.
- Used by sorting methods like `Collections.sort()` and binary search algorithms.
- Ensures consistent sorting and comparison behavior.

### Requirements and Characteristics
- Must be consistent with `equals()`: if `compareTo` returns 0, `equals()` should return true.
- Must be transitive: if `a.compareTo(b) > 0` and `b.compareTo(c) > 0`, then `a.compareTo(c) > 0`.
- Must be antisymmetric: `sign(a.compareTo(b)) == -sign(b.compareTo(a))`.

### Typical Implementation Example
```java
public class Person implements Comparable<Person> {
    private String name;
    private int age;

    @Override
    public int compareTo(Person other) {
        // Compare by name first 
        int nameCompare = this.name.compareTo(other.name);
        if (nameCompare != 0) {
            return nameCompare;
        }
        // If names are equal, compare by age
        return Integer.compare(this.age, other.age);
    }
}
```

### Key Points
- `compareTo` is the only method in the `Comparable` interface.
- Allows objects to be sorted naturally.
- Often overridden to define multiple-level comparisons (e.g., by multiple fields).
- Throws `ClassCastException` if the other object is not of a compatible type.

This method enables classes to define how their objects should be ordered relative to each other, which is fundamental for sorting and searching operations in Java collections and APIs.[1][4][5][8]

[1](https://www.geeksforgeeks.org/java/comparable-interface-in-java-with-examples/)
[2](https://www.baeldung.com/java-compareto)
[3](https://stackoverflow.com/questions/18757805/implementing-custom-compareto)
[4](https://jenkov.com/tutorials/java-collections/comparable.html)
[5](http://www.javapractices.com/topic/TopicAction.do?Id=10)
[6](https://www.w3schools.com/java/ref_string_compareto.asp)
[7](https://www.youtube.com/watch?v=wxfb2JxEOtI)
[8](https://docs.oracle.com/javase/8/docs/api/java/lang/Comparable.html)
[9](https://java-programming.mooc.fi/part-10/2-interface-comparable/)


=============================


The primary difference between the `compareTo` method in the `Comparable` interface and the `compare` method in the `Comparator` interface lies in their usage, design purpose, and how they compare objects.

### Comparable (`compareTo` method)
- **Purpose**: Defines the natural ordering of objects within the class itself.
- **Method Signature**: `int compareTo(T obj)`
- **Usage**: The object on which `compareTo` is called compares itself with the specified object.
- **Implementation**: The class whose objects are to be compared implements the `Comparable` interface and overrides `compareTo`.
- **Nature**: *Single sorting sequence* per class (only one `compareTo` logic possible).
- **Example**: 
  ```java
  public class Employee implements Comparable<Employee> {
      private int id;
      @Override
      public int compareTo(Employee other) {
          return this.id - other.id;
      }
  }
  ```
- **Package**: `java.lang`

### Comparator (`compare` method)
- **Purpose**: Defines custom, external sorting logic separate from the object class itself.
- **Method Signature**: `int compare(T obj1, T obj2)`
- **Usage**: A separate class implements the `Comparator` interface and compares two distinct objects passed as arguments.
- **Implementation**: Allows multiple sorting sequences by creating different Comparator implementations.
- **Nature**: *Multiple sorting sequences* possible without modifying object classes.
- **Example**: 
  ```java
  public class EmployeeNameComparator implements Comparator<Employee> {
      public int compare(Employee e1, Employee e2) {
          return e1.getName().compareTo(e2.getName());
      }
  }
  ```
- **Package**: `java.util`

| Feature                | Comparable (compareTo)                      | Comparator (compare)                       |
|------------------------|--------------------------------------------|-------------------------------------------|
| Location of logic      | In the class of objects to be compared     | Separate class implementing Comparator    |
| Number of sorting rules| One natural ordering                        | Multiple custom orderings                  |
| Method signature       | `int compareTo(T obj)`                      | `int compare(T obj1, T obj2)`              |
| Allows modification    | Requires modifying the class                | Works without modifying the class         |
| Usage example          | `obj1.compareTo(obj2)`                       | `comparator.compare(obj1, obj2)`          |

In conclusion, use `Comparable` and `compareTo` when you want an object to have a natural, default ordering. Use `Comparator` and `compare` when you want to define multiple or custom orderings externally without changing the object's code.[1][2][3][6][7]

[1](https://www.youtube.com/watch?v=ZA2oNhtNk3w)
[2](https://www.geeksforgeeks.org/java/comparable-vs-comparator-in-java/)
[3](https://stackoverflow.com/questions/420223/what-is-the-difference-between-compare-and-compareto)
[4](https://www.w3schools.com/java/java_advanced_sorting.asp)
[5](https://sudarshandoiphode.hashnode.dev/comparable-comparator-in-easy-way)
[6](https://www.scaler.com/topics/java/comparable-and-comparator-in-java/)
[7](https://www.tutorialspoint.com/what-are-the-differences-between-compareto-and-compare-methods-in-java)



===============================

The default initial capacity of a Java HashMap is 16. This means that when you create a HashMap without specifying its capacity, it starts with an internal array (bucket array) size of 16.

### Additional Details:
- The default load factor is 0.75, which means the HashMap will resize itself (grow) once it is 75% full (i.e., it reaches 12 elements for a capacity of 16).
- Resizing doubles the capacity to maintain efficient performance and reduce collisions.
- The capacity is always a power of two to optimize the hash spreading.
- You can specify an initial capacity if you know approximately how many entries the map will hold, to minimize resizing overhead.

### Summary
- **Default initial capacity:** 16
- **Default load factor:** 0.75
- **Resize threshold:** $$16 \times 0.75 = 12$$ entries
- **Growth on resize:** capacity doubles (e.g., 16 to 32, then 64, and so on)

This setup provides a balance between memory efficiency and performant access.[2][4][5][6][9]

[1](https://stackoverflow.com/questions/434989/hashmap-initialization-parameters-load-initialcapacity)
[2](https://www.baeldung.com/java-hashmap-load-factor)
[3](https://docs.oracle.com/javase/7/docs/api/java/util/HashMap.html)
[4](https://www.geeksforgeeks.org/dsa/load-factor-in-hashmap-in-java-with-examples/)
[5](https://howtodoinjava.com/java/collections/hashmap/initialize-hashmap-examples/)
[6](https://www.sw-engineering-candies.com/blog-1/howtoinitializeajavahashmapwithreasonablevalues)
[7](https://blog.heaphero.io/optimizing-the-capacity-of-a-hashmap/)
[8](https://docs.oracle.com/javase/8/docs/api/java/util/HashMap.html)
[9](https://www.geeksforgeeks.org/java/java-util-hashmap-in-java-with-examples/)


========================================

PriorityQueue in Java is a data structure that implements the Queue interface and orders its elements based on their priority rather than insertion order. By default, it functions as a **min-heap**, meaning the smallest element (according to natural ordering or a provided Comparator) is always at the head of the queue.

### Key Features:
- Implements the Queue interface with heap-based internal structure.
- Default initial capacity of 11.
- Elements are ordered based on natural ordering or a custom Comparator.
- Null elements are not allowed.
- Not thread-safe.
- Supports efficient insertion, removal, and access operations with O(log n) time complexity.

### Constructors:
- `PriorityQueue()`: Default capacity with natural ordering.
- `PriorityQueue(int initialCapacity)`: Specified capacity.
- `PriorityQueue(Comparator<? super E> comparator)`: Natural capacity, custom ordering.
- `PriorityQueue(int initialCapacity, Comparator<? super E> comparator)`: Specified capacity with custom ordering.
- `PriorityQueue(Collection<? extends E> c)`: Creates from existing collection.

### Common Methods:
- `add(E e)` / `offer(E e)`: Insert an element.
- `peek()`: Retrieves the head element without removing it.
- `poll()`: Retrieves and removes the head element.
- `remove(Object o)`: Removes a specific element.
- `iterator()`: Returns an iterator over elements (iteration order not guaranteed).

### Example:
```java
import java.util.PriorityQueue;

public class Example {
    public static void main(String[] args) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        pq.offer(30);
        pq.offer(10);
        pq.offer(20);

        System.out.println("PriorityQueue: " + pq); // Output may vary in order but head is smallest
        System.out.println("Head of queue: " + pq.peek()); // 10

        pq.poll();
        System.out.println("After polling: " + pq); // Head removed, next smallest is new head
    }
}
```

### Behavior Summary:
- The head of the queue is the smallest element (or highest priority).
- On insertion, the queue reorders elements to maintain the heap property.
- Efficient for priority-based scheduling, event-driven simulations, and algorithms like Dijkstra's shortest path.

This makes PriorityQueue a flexible and efficient structure when processing elements by priority is required.[1][2][5][7]

[1](https://www.codingshuttle.com/java-programming-handbook/java-priority-queue)
[2](https://www.geeksforgeeks.org/java/priority-queue-in-java/)
[3](https://docs.oracle.com/javase/8/docs/api/java/util/PriorityQueue.html)
[4](https://stackoverflow.com/questions/7830483/how-is-the-java-util-priorityqueue-implemented)
[5](https://www.programiz.com/java-programming/priorityqueue)
[6](https://interviewkickstart.com/blogs/learn/priorityqueue-in-java)
[7](https://www.baeldung.com/java-priorityqueue)
[8](https://redisson.pro/glossary/java-priority-queue.html)
[9](https://codesignal.com/learn/courses/interview-prep-the-last-mile-in-java/lessons/heaps-and-priority-queues-in-java)

====================================


