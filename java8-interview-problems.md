# 20 Java 8 Interview Problems

## 1. Lambda Expression Basics
Problem: Write a lambda expression to create a functional interface that checks if a number is even.

Solution:
```java
Predicate<Integer> isEven = n -> n % 2 == 0;
```

## 2. Stream API - Filtering and Mapping
Problem: Given a list of integers, use Stream API to filter out odd numbers and double the even numbers.

Solution:
```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
List<Integer> result = numbers.stream()
                              .filter(n -> n % 2 == 0)
                              .map(n -> n * 2)
                              .collect(Collectors.toList());
```

## 3. Optional Class Usage
Problem: Write a method that finds the average of a list of integers using Optional to handle empty lists.

Solution:
```java
public static Optional<Double> average(List<Integer> numbers) {
    return numbers.isEmpty() 
           ? Optional.empty() 
           : Optional.of(numbers.stream().mapToInt(Integer::intValue).average().getAsDouble());
}
```

## 4. Method Reference
Problem: Use method reference to sort a list of strings by their length.

Solution:
```java
List<String> words = Arrays.asList("apple", "banana", "cherry", "date");
words.sort(Comparator.(String::length));
```

## 5. Default Method in Interface
Problem: Create an interface with a default method that reverses a string.

Solution:
```java
interface StringManipulator {
    default String reverse(String str) {
        return new StringBuilder(str).reverse().toString();
    }
}
```

## 6. Functional Interface
Problem: Create a functional interface for a math operation and use it with lambda expressions for addition and multiplication.

Solution:
```java
@FunctionalInterface
interface MathOperation {
    int operate(int a, int b);
}

MathOperation addition = (a, b) -> a + b;
MathOperation multiplication = (a, b) -> a * b;
```

## 7. Stream API - Grouping
Problem: Given a list of employees with name and department, group them by department.

Solution:
```java
class Employee {
    String name;
    String department;
    // constructor, getters, setters
}

List<Employee> employees = // ... initialize list
Map<String, List<Employee>> groupedByDept = employees.stream()
    .collect(Collectors.groupingBy(Employee::getDepartment));
```

## 8. Parallel Streams
Problem: Use parallel streams to find the sum of squares of all even numbers in a large list.

Solution:
```java
List<Integer> numbers = // ... large list of integers
long sum = numbers.parallelStream()
                  .filter(n -> n % 2 == 0)
                  .mapToLong(n -> n * n)
                  .sum();
```

## 9. CompletableFuture
Problem: Use CompletableFuture to asynchronously fetch data from two different sources and combine the results.

Solution:
```java
CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> fetchFromSource1());
CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> fetchFromSource2());

CompletableFuture<String> combined = future1.thenCombine(future2, (s1, s2) -> s1 + s2);
```

## 10. Date and Time API
Problem: Calculate the duration between two dates using the new Date and Time API.

Solution:
```java
LocalDate date1 = LocalDate.of(2023, 1, 1);
LocalDate date2 = LocalDate.of(2024, 1, 1);
Period period = Period.between(date1, date2);
```

## 11. Stream API - Reduce
Problem: Use the reduce operation to find the longest string in a list of strings.

Solution:
```java
List<String> strings = Arrays.asList("apple", "banana", "cherry", "date", "elderberry");
String longest = strings.stream()
                        .reduce((s1, s2) -> s1.length() > s2.length() ? s1 : s2)
                        .orElse("");
```

## 12. Functional Programming - Currying
Problem: Implement a curried function for multiplication of three numbers.

Solution:
```java
Function<Integer, Function<Integer, Function<Integer, Integer>>> curry = 
    x -> y -> z -> x * y * z;

int result = curry.apply(2).apply(3).apply(4); // 24
```

## 13. Stream API - Infinite Streams
Problem: Generate an infinite stream of Fibonacci numbers and limit it to the first 10 numbers.

Solution:
```java
Stream<BigInteger> fibonacciStream = Stream.generate(new Supplier<BigInteger[]>() {
    BigInteger[] arr = new BigInteger[]{BigInteger.ZERO, BigInteger.ONE};
    public BigInteger[] get() {
        BigInteger[] current = arr.clone();
        arr[0] = arr[1];
        arr[1] = current[0].add(current[1]);
        return current;
    }
}).map(arr -> arr[0]);

List<BigInteger> first10Fibonacci = fibonacciStream.limit(10).collect(Collectors.toList());
```

## 14. Collectors - Custom Collector
Problem: Create a custom collector that joins strings with a comma and surrounds the result with brackets.

Solution:
```java
Collector<String, StringBuilder, String> customCollector = Collector.of(
    StringBuilder::new,
    (sb, str) -> {
        if (sb.length() > 1) sb.append(", ");
        sb.append(str);
    },
    StringBuilder::append,
    sb -> "[" + sb.toString() + "]"
);

List<String> list = Arrays.asList("apple", "banana", "cherry");
String result = list.stream().collect(customCollector); // "[apple, banana, cherry]"
```

## 15. Optional - OrElseThrow
Problem: Use Optional's orElseThrow to throw a custom exception if a value is not present.

Solution:
```java
public String getValueOrThrow(Optional<String> optional) {
    return optional.orElseThrow(() -> new CustomException("Value not present"));
}
```

## 16. Stream API - FlatMap
Problem: Given a list of lists, use flatMap to create a single list of all elements.

Solution:
```java
List<List<Integer>> listOfLists = Arrays.asList(
    Arrays.asList(1, 2, 3),
    Arrays.asList(4, 5, 6),
    Arrays.asList(7, 8, 9)
);

List<Integer> flatList = listOfLists.stream()
                                    .flatMap(List::stream)
                                    .collect(Collectors.toList());
```

## 17. Functional Interface - Composition
Problem: Compose two functions using the andThen method of Function interface.

Solution:
```java
Function<Integer, Integer> times2 = x -> x * 2;
Function<Integer, Integer> squared = x -> x * x;

Function<Integer, Integer> composed = times2.andThen(squared);
int result = composed.apply(4); // (4 * 2)^2 = 64
```

## 18. Stream API - Partitioning
Problem: Use partitioningBy to separate a list of numbers into even and odd.

Solution:
```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
Map<Boolean, List<Integer>> evenOddMap = numbers.stream()
    .collect(Collectors.partitioningBy(n -> n % 2 == 0));
```

## 19. Method Reference - Constructor Reference
Problem: Use a constructor reference to create instances of a class from a list of strings.

Solution:
```java
class Person {
    String name;
    Person(String name) { this.name = name; }
}

List<String> names = Arrays.asList("Alice", "Bob", "Charlie");
List<Person> people = names.stream()
                           .map(Person::new)
                           .collect(Collectors.toList());
```

## 20. CompletableFuture - Exception Handling
Problem: Use exceptionally to handle exceptions in a CompletableFuture chain.

Solution:
```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    if (Math.random() < 0.5) throw new RuntimeException("Error occurred");
    return "Success";
}).exceptionally(ex -> "Error: " + ex.getMessage());
```


