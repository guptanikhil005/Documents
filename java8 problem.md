Summary of Differences
Aspect 	== Operator	equals() Method
Comparison Type	Reference equality (memory address)	Content/Value equality
Used For	Primitives and object references	Objects only
Customizable	No, cannot be overridden	Yes, can be overridden in custom classes
Default in Object	Compares memory addresses	Compares memory addresses (same as ==)

String s1 = new String("hello");
String s2 = new String("hello");
String s3 = "hello"; // Stored in the String pool

System.out.println(s1 == s2);      // Output: false (s1 and s2 are different objects in memory)
System.out.println(s1.equals(s2)); // Output: true (contents are the same)
System.out.println(s1 == s3);      // Output: false (s1 is a new object, s3 is from the pool)
System.out.println(s3.equals(s1)); // Output: true (contents are the same)
String s4 = "hello";
System.out.println(s3 == s4);      // Output: true (s3 and s4 refer to the same object in the pool)


Perfect 👌 — you want **short, interview-style Java 8 questions** that test both **coding logic and conceptual understanding** of **Streams, Collections, Map/FlatMap/Reduce, grouping, etc.**

Here’s a **well-rounded list (25 concise questions)** you can use to prepare 👇

---

### 💡 Java 8 Stream & Collection Interview Practice Questions

1. Given a list of integers, how would you find all **duplicate elements** using Java 8 streams?

2. How can you get the **frequency of each character** in a string using `Collectors.groupingBy`?

3. Given a list of strings, how do you get a **single list of all distinct characters** across all strings? *(Hint: flatMap)*

4. How would you use `map()` vs `flatMap()`? Explain with an example (like list of lists).

5. Given a list of transactions, how would you find the **total amount** using `reduce()`?

6. How to **count the number of occurrences** of each word in a sentence using Streams?

7. What’s the difference between `map()` and `peek()`? When would you use `peek()`?

8. How can you find the **first non-repeated character** in a string using Java 8?

9. Given a map, how can you **sort entries by value** in ascending order using streams?

10. How can you **partition a list of integers** into even and odd numbers? *(Hint: partitioningBy)*

11. How can you get the **second highest** element in a list using streams?

12. What’s the difference between `findFirst()` and `findAny()`? When would you use each?

13. How can you find the **average** of numbers in a list using streams?

14. How can you **join all strings in a list** into a single comma-separated string? *(Hint: joining)*

15. When should you use `Collectors.groupingBy()` vs `Collectors.partitioningBy()`?

16. Given a list of employees, how do you **group them by department** using streams?

17. How do you use `Optional` with streams to **handle missing values** safely?

18. How can you **flatten a list of lists** of integers into a single list using Java 8? *(Hint: flatMap)*

19. How would you get the **longest word** in a sentence using streams?

20. How can you check if **all elements** in a list satisfy a condition using streams? *(Hint: allMatch)*

21. How can you check if **any element** in a list matches a condition? *(Hint: anyMatch)*

22. How would you use `distinct()` in streams? Give an example with duplicates.

23. What is the use of `reduce()`? Show how you’d use it to sum a list of integers.

24. How do `parallelStream()` and `stream()` differ? When should you use each?

25. How can you **convert a List to Map** using Java 8 collectors (e.g., Employee → id:name)?

---

✅ **Tip for interview prep:**
If you can explain when to use these keywords confidently —

* **`map()`** → transform elements
* **`flatMap()`** → flatten nested structures
* **`filter()`** → remove unwanted elements
* **`reduce()`** → combine elements into one result
* **`collect()`** → gather results into a list, set, or map
* **`groupingBy()`** → aggregate based on a key
* **`partitioningBy()`** → split into two groups (true/false)

— then you’re interview-ready.

---

Would you like me to give you a **separate list of conceptual (theory-style)** questions next — e.g., “Difference between Stream and Collection,” “Why streams are lazy,” etc.? That pairs well with this practical set.



# Java 8 Streams - Comprehensive Guide

Let me answer each of these questions with practical examples:

## 1. Find All Duplicate Elements

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 2, 4, 5, 3, 6);

Set<Integer> duplicates = numbers.stream()
    .filter(n -> Collections.frequency(numbers, n) > 1)
    .collect(Collectors.toSet());

// Better approach using groupingBy:
Set<Integer> duplicates = numbers.stream()
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
    .entrySet().stream()
    .filter(entry -> entry.getValue() > 1)
    .map(Map.Entry::getKey)
    .collect(Collectors.toSet());
```

## 2. Character Frequency in String

```java
String str = "hello world";

Map<Character, Long> charFrequency = str.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

// Result: {h=1, e=1, l=3, o=2, w=1, r=1, d=1, ' '=1}
```

## 3. Distinct Characters Across All Strings (flatMap)

```java
List<String> words = Arrays.asList("hello", "world", "java");

List<Character> distinctChars = words.stream()
    .flatMap(word -> word.chars().mapToObj(c -> (char) c))
    .distinct()
    .collect(Collectors.toList());

// Result: [h, e, l, o, w, r, d, j, a, v]
```

## 4. map() vs flatMap()

**`map()`**: Transforms each element one-to-one (1 → 1)
**`flatMap()`**: Transforms and flattens (1 → many → flatten)

```java
// map() - creates Stream<List<Integer>>
List<List<Integer>> listOfLists = Arrays.asList(
    Arrays.asList(1, 2, 3),
    Arrays.asList(4, 5),
    Arrays.asList(6, 7, 8)
);

Stream<List<Integer>> mapped = listOfLists.stream()
    .map(list -> list); // Returns Stream<List<Integer>>

// flatMap() - creates Stream<Integer>
List<Integer> flattened = listOfLists.stream()
    .flatMap(list -> list.stream()) // Flattens to Stream<Integer>
    .collect(Collectors.toList());
// Result: [1, 2, 3, 4, 5, 6, 7, 8]
```

## 5. Total Amount Using reduce()

```java
class Transaction {
    private double amount;
    // constructor, getters
}

List<Transaction> transactions = Arrays.asList(
    new Transaction(100.0),
    new Transaction(250.0),
    new Transaction(75.5)
);

double total = transactions.stream()
    .map(Transaction::getAmount)
    .reduce(0.0, Double::sum);

// Or using mapToDouble:
double total = transactions.stream()
    .mapToDouble(Transaction::getAmount)
    .sum();
```

## 6. Word Frequency Count

```java
String sentence = "java is great and java is powerful";

Map<String, Long> wordCount = Arrays.stream(sentence.split("\\s+"))
    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

// Result: {java=2, is=2, great=1, and=1, powerful=1}
```

## 7. map() vs peek()

**`map()`**: Transforms elements (returns new stream with transformed elements)
**`peek()`**: Performs action without transforming (for debugging/side effects)

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);

// map() - transforms
List<Integer> doubled = numbers.stream()
    .map(n -> n * 2)
    .collect(Collectors.toList());

// peek() - for debugging (doesn't transform)
List<Integer> result = numbers.stream()
    .peek(n -> System.out.println("Processing: " + n))
    .filter(n -> n > 2)
    .peek(n -> System.out.println("Filtered: " + n))
    .collect(Collectors.toList());
```

## 8. First Non-Repeated Character

```java
String str = "aabbcdeff";

Character firstNonRepeated = str.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(Function.identity(), 
             LinkedHashMap::new, Collectors.counting()))
    .entrySet().stream()
    .filter(entry -> entry.getValue() == 1)
    .map(Map.Entry::getKey)
    .findFirst()
    .orElse(null);

// Result: 'c'
```

## 9. Sort Map by Value

```java
Map<String, Integer> map = new HashMap<>();
map.put("John", 30);
map.put("Alice", 25);
map.put("Bob", 35);

Map<String, Integer> sorted = map.entrySet().stream()
    .sorted(Map.Entry.comparingByValue())
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (e1, e2) -> e1,
        LinkedHashMap::new
    ));

// Result: {Alice=25, John=30, Bob=35}
```

## 10. Partition Even and Odd Numbers

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8);

Map<Boolean, List<Integer>> partitioned = numbers.stream()
    .collect(Collectors.partitioningBy(n -> n % 2 == 0));

List<Integer> evens = partitioned.get(true);   // [2, 4, 6, 8]
List<Integer> odds = partitioned.get(false);   // [1, 3, 5, 7]
```

## 11. Second Highest Element

```java
List<Integer> numbers = Arrays.asList(10, 5, 20, 15, 30, 25);

Integer secondHighest = numbers.stream()
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(1)
    .findFirst()
    .orElse(null);

// Result: 25
```

## 12. findFirst() vs findAny()

**`findFirst()`**: Returns first element (deterministic, respects encounter order)
**`findAny()`**: Returns any element (non-deterministic, better for parallel streams)

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);

// findFirst() - always returns 2
Optional<Integer> first = numbers.stream()
    .filter(n -> n > 1)
    .findFirst();  // Always: 2

// findAny() - returns any matching element (in parallel could be different)
Optional<Integer> any = numbers.parallelStream()
    .filter(n -> n > 1)
    .findAny();  // Could be: 2, 3, 4, or 5
```

## 13. Average of Numbers

```java
List<Integer> numbers = Arrays.asList(10, 20, 30, 40, 50);

double average = numbers.stream()
    .mapToInt(Integer::intValue)
    .average()
    .orElse(0.0);

// Or using collectors:
double average = numbers.stream()
    .collect(Collectors.averagingInt(Integer::intValue));

// Result: 30.0
```

## 14. Join Strings with Delimiter

```java
List<String> words = Arrays.asList("Java", "Python", "C++", "JavaScript");

String joined = words.stream()
    .collect(Collectors.joining(", "));

// Result: "Java, Python, C++, JavaScript"

// With prefix and suffix:
String formatted = words.stream()
    .collect(Collectors.joining(", ", "[", "]"));
// Result: "[Java, Python, C++, JavaScript]"
```

## 15. groupingBy() vs partitioningBy()

**`groupingBy()`**: Groups by any classifier function (returns Map<K, List<T>>)
**`partitioningBy()`**: Groups by boolean predicate only (returns Map<Boolean, List<T>>)

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

// partitioningBy - ONLY for boolean (2 groups max)
Map<Boolean, List<Integer>> partitioned = numbers.stream()
    .collect(Collectors.partitioningBy(n -> n % 2 == 0));

// groupingBy - for any number of groups
Map<Integer, List<Integer>> grouped = numbers.stream()
    .collect(Collectors.groupingBy(n -> n % 3));
// Groups: {0=[3,6,9], 1=[1,4,7,10], 2=[2,5,8]}
```

## 16. Group Employees by Department

```java
class Employee {
    private String name;
    private String department;
    // constructor, getters
}

List<Employee> employees = Arrays.asList(
    new Employee("John", "IT"),
    new Employee("Alice", "HR"),
    new Employee("Bob", "IT"),
    new Employee("Carol", "Finance")
);

Map<String, List<Employee>> byDept = employees.stream()
    .collect(Collectors.groupingBy(Employee::getDepartment));

// Get just names:
Map<String, List<String>> namesByDept = employees.stream()
    .collect(Collectors.groupingBy(
        Employee::getDepartment,
        Collectors.mapping(Employee::getName, Collectors.toList())
    ));
```

## 17. Optional with Streams

```java
List<String> names = Arrays.asList("John", "Alice", "Bob");

// Find first name starting with 'A'
Optional<String> result = names.stream()
    .filter(name -> name.startsWith("A"))
    .findFirst();

result.ifPresent(name -> System.out.println("Found: " + name));
String name = result.orElse("Default");
String name2 = result.orElseGet(() -> "Computed Default");
String name3 = result.orElseThrow(() -> new RuntimeException("Not found"));

// Using Optional in stream pipeline:
List<String> uppercased = names.stream()
    .map(String::toUpperCase)
    .collect(Collectors.toList());
```

## 18. Flatten List of Lists

```java
List<List<Integer>> listOfLists = Arrays.asList(
    Arrays.asList(1, 2, 3),
    Arrays.asList(4, 5),
    Arrays.asList(6, 7, 8, 9)
);

List<Integer> flattened = listOfLists.stream()
    .flatMap(List::stream)
    .collect(Collectors.toList());

// Result: [1, 2, 3, 4, 5, 6, 7, 8, 9]
```

## 19. Longest Word in Sentence

```java
String sentence = "Java is a powerful programming language";

String longest = Arrays.stream(sentence.split("\\s+"))
    .max(Comparator.comparingInt(String::length))
    .orElse("");

// Result: "programming"

// Alternative:
String longest = Arrays.stream(sentence.split("\\s+"))
    .reduce((w1, w2) -> w1.length() > w2.length() ? w1 : w2)
    .orElse("");
```

## 20. allMatch() - Check All Elements

```java
List<Integer> numbers = Arrays.asList(2, 4, 6, 8, 10);

boolean allEven = numbers.stream()
    .allMatch(n -> n % 2 == 0);  // true

boolean allPositive = numbers.stream()
    .allMatch(n -> n > 0);  // true

boolean allGreaterThan5 = numbers.stream()
    .allMatch(n -> n > 5);  // false
```

## 21. anyMatch() - Check Any Element

```java
List<Integer> numbers = Arrays.asList(1, 3, 5, 7, 8);

boolean hasEven = numbers.stream()
    .anyMatch(n -> n % 2 == 0);  // true (8 is even)

boolean hasNegative = numbers.stream()
    .anyMatch(n -> n < 0);  // false

// Also: noneMatch()
boolean noneNegative = numbers.stream()
    .noneMatch(n -> n < 0);  // true
```

## 22. distinct() - Remove Duplicates

```java
List<Integer> numbers = Arrays.asList(1, 2, 2, 3, 3, 3, 4, 5, 5);

List<Integer> unique = numbers.stream()
    .distinct()
    .collect(Collectors.toList());

// Result: [1, 2, 3, 4, 5]

// With custom objects:
class Person {
    String name;
    int age;
    // Need proper equals() and hashCode() for distinct() to work
}
```

## 23. reduce() - Sum Integers

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);

// Method 1: reduce with identity
int sum = numbers.stream()
    .reduce(0, Integer::sum);  // 15

// Method 2: reduce with BinaryOperator
int sum = numbers.stream()
    .reduce(0, (a, b) -> a + b);  // 15

// Method 3: reduce without identity
Optional<Integer> sum = numbers.stream()
    .reduce(Integer::sum);  // Optional[15]

// Other examples:
int product = numbers.stream()
    .reduce(1, (a, b) -> a * b);  // 120

int max = numbers.stream()
    .reduce(Integer::max)
    .orElse(0);  // 5
```

## 24. parallelStream() vs stream()

**`stream()`**: Sequential processing (single thread)
**`parallelStream()`**: Parallel processing (multiple threads, uses ForkJoinPool)

```java
List<Integer> largeList = IntStream.rangeClosed(1, 1000000)
    .boxed()
    .collect(Collectors.toList());

// Sequential - processes in order
long startSeq = System.currentTimeMillis();
long sumSeq = largeList.stream()
    .mapToLong(Integer::longValue)
    .sum();
long timeSeq = System.currentTimeMillis() - startSeq;

// Parallel - splits work across threads
long startPar = System.currentTimeMillis();
long sumPar = largeList.parallelStream()
    .mapToLong(Integer::longValue)
    .sum();
long timePar = System.currentTimeMillis() - startPar;

// Use parallelStream() when:
// - Large datasets
// - CPU-intensive operations
// - Operations are stateless and independent
// 
// Avoid parallelStream() when:
// - Small datasets (overhead > benefit)
// - Order matters (use forEachOrdered if needed)
// - Shared mutable state
```

## 25. Convert List to Map

```java
class Employee {
    private int id;
    private String name;
    // constructor, getters
}

List<Employee> employees = Arrays.asList(
    new Employee(1, "John"),
    new Employee(2, "Alice"),
    new Employee(3, "Bob")
);

// Simple: id -> name
Map<Integer, String> map = employees.stream()
    .collect(Collectors.toMap(
        Employee::getId,
        Employee::getName
    ));
// Result: {1=John, 2=Alice, 3=Bob}

// Keep entire object: id -> Employee
Map<Integer, Employee> empMap = employees.stream()
    .collect(Collectors.toMap(
        Employee::getId,
        Function.identity()
    ));

// Handle duplicate keys:
Map<Integer, String> map = employees.stream()
    .collect(Collectors.toMap(
        Employee::getId,
        Employee::getName,
        (existing, replacement) -> existing  // Keep first
    ));

// Use specific Map implementation:
Map<Integer, String> linkedMap = employees.stream()
    .collect(Collectors.toMap(
        Employee::getId,
        Employee::getName,
        (e1, e2) -> e1,
        LinkedHashMap::new  // Maintains insertion order
    ));
```

---

## Key Takeaways:

1. **Intermediate operations** (map, filter, flatMap, distinct, sorted, peek) are lazy - they don't execute until a terminal operation is called
2. **Terminal operations** (collect, forEach, reduce, count, anyMatch, findFirst) trigger stream execution
3. **flatMap** is essential for working with nested structures
4. **Collectors** provide powerful aggregation capabilities
5. **Optional** helps handle null-safe operations
6. Use **parallelStream** wisely - measure performance before using it
7. Streams are **not reusable** - create a new stream for each operation chain























package com.test;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        
        
        /*
        * Got it 👍 — you’re asking for **Java 8 style coding problems** that are small, practical, and commonly asked in interviews (like character frequency using `Collectors.groupingBy`).

Here are **10 Java 8 coding problems** with a short description of what they test:

---

### 🔟 Java 8 Interview-Style Coding Problems

1. **Character Frequency in a String**

   * Input: `"NikhilGupta"`
   * Output: `{N=1, i=2, k=1, h=1, l=1, G=1, u=1, p=1, t=1, a=1}`
   * Concept: `Stream + groupingBy`

---

2. **Find Duplicate Elements in a List**

   * Input: `[1, 2, 3, 4, 2, 3, 5]`
   * Output: `[2, 3]`
   * Concept: `Collectors.groupingBy`, `filter`

---

3. **Find First Non-Repeated Character in a String**

   * Input: `"swiss"`
   * Output: `'w'`
   * Concept: `LinkedHashMap + Streams`

---

4. **Sort a Map by Its Values**

   * Input: `{a=10, b=5, c=20}`
   * Output: `{b=5, a=10, c=20}`
   * Concept: `entrySet().stream().sorted(...)`

---

5. **Find Maximum and Minimum Number in a List**

   * Input: `[5, 10, 2, 8]`
   * Output: `min=2, max=10`
   * Concept: `Stream.min`, `Stream.max`

---

6. **Reverse Each Word in a Sentence**

   * Input: `"Java 8 Streams"`
   * Output: `"avaJ 8 smaertS"`
   * Concept: `Arrays.stream(...).map(...).collect(...)`

---

7. **Count Occurrences of Each Word in a Sentence**

   * Input: `"Java is Java and Java is powerful"`
   * Output: `{Java=3, is=2, and=1, powerful=1}`
   * Concept: `split + groupingBy`

---

8. **Find Second Highest Number in a List**

   * Input: `[10, 30, 20, 50, 40]`
   * Output: `40`
   * Concept: `distinct().sorted(Comparator.reverseOrder()).skip(1).findFirst()`

---

9. **Check If Two Strings Are Anagrams**

   * Input: `"listen", "silent"`
   * Output: `true`
   * Concept: `chars().sorted().collect(...)`

---

10. **Find Common Elements Between Two Lists**

* Input: `[1, 2, 3, 4]` and `[3, 4, 5, 6]`
* Output: `[3, 4]`
* Concept: `stream().filter(list2::contains)`

---

⚡ These are **classic coding questions** where Java 8 streams + lambdas make solutions much more concise.

👉 Do you want me to also **provide solutions** (Java 8 code) for all these 10 problems in one go, or do you want to try solving them first and then I’ll review your code?

        * */
        
        

        System.out.println("Hello world!");
        String s= "NikhilGupta";
        System.out.println(s.chars().mapToObj(c -> (char) c).collect(Collectors.groupingBy(Function.identity(), Collectors.counting())));

        List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4, 2, 3, 5));
        List<Integer> duplicates = list.stream().collect(Collectors.groupingBy(Function.identity(),Collectors.counting()))
                .entrySet().stream().filter(entry -> entry.getValue()>1).map(Map.Entry::getKey).collect(Collectors.toList());
        System.out.println(duplicates);

        String s1 = "skwists";
        System.out.println(s1.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new,Collectors.counting()))
                .entrySet().stream().filter(entry -> entry.getValue()==1).findFirst());

        Map<String, Integer> input = new HashMap<>();
        input.put("a", 10);
        input.put("b", 5);
        input.put("c", 20);

       Map<String, Integer> sortedMap = input.entrySet().stream().
               sorted(Map.Entry.comparingByValue()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

        System.out.println(sortedMap);

        int min = list.stream().min(Integer :: compareTo).orElseThrow(NoSuchElementException :: new);
        int max =list.stream().max(Integer :: compareTo).orElseThrow(NoSuchElementException :: new);

        System.out.println("max="+max  +", min="+min);

        String reverseString= "Java 8 Streams";
        String[] slp= reverseString.split("//s");
        System.out.println(Arrays.stream(reverseString.split(" ")).map(word -> new StringBuilder(word).reverse().toString()).collect(Collectors.joining(" ")));

        String problem7= "Java is Java and Java is powerful";
        System.out.println(Arrays.stream(problem7.split(" ")).collect(Collectors.groupingBy(Function.identity(), Collectors.counting())));

        System.out.println(list.stream().distinct().sorted(Comparator.reverseOrder()).skip(1).findFirst());

        String str1 = "listen";
        String str2 = "silent1";
        boolean b = str1.length() == str2.length() && Arrays.equals(str1.chars().sorted().toArray(), str2.chars().sorted().toArray());
        System.out.println(b);

        List<Integer> listA = new ArrayList<>(List.of(1, 2, 3, 4));
        List<Integer> listB = new ArrayList<>(List.of(3, 4, 5, 6));
        System.out.println(listA.stream().filter(listB::contains).collect(Collectors.toList()));


       


    }
}