# 20 Java Problems with Code Issues

## 1. NullPointerException
```java
public class StringLengthChecker {
    public static void main(String[] args) {
        String str = null;
        System.out.println(str.length());
    }
}
```
Issue: NullPointerException will be thrown when trying to call a method on a null object.
Resolution: Add a null check before calling the method.

## 2. Integer Division
```java
public class DivisionCalculator {
    public static void main(String[] args) {
        int result = 5 / 2;
        System.out.println("Result: " + result);
    }
}
```
Issue: Integer division truncates the decimal part.
Resolution: Use floating-point numbers or cast to double.

## 3. Unclosed Resources
```java
import java.io.*;

public class FileReader {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader("file.txt"));
        String line = reader.readLine();
        System.out.println(line);
    }
}
```
Issue: Resource leak; the BufferedReader is not closed.
Resolution: Use try-with-resources or finally block to close the reader.

## 4. Incorrect Equals Method Override
```java
public class Person {
    private String name;

    public boolean equals(Person other) {
        return this.name.equals(other.name);
    }
}
```
Issue: Incorrect signature for equals method override.
Resolution: Change the parameter type to Object and add necessary type checks.

## 5. Comparing Strings with ==
```java
public class StringComparer {
    public static void main(String[] args) {
        String s1 = new String("hello");
        String s2 = new String("hello");
        System.out.println(s1 == s2);
    }
}
```
Issue: Using == to compare String objects compares references, not content.
Resolution: Use the equals() method to compare String contents.

## 6. Forgetting Break in Switch
```java
public class DayPrinter {
    public static void main(String[] args) {
        int day = 2;
        switch (day) {
            case 1: System.out.println("Monday");
            case 2: System.out.println("Tuesday");
            case 3: System.out.println("Wednesday");
        }
    }
}
```
Issue: Missing break statements cause fall-through behavior.
Resolution: Add break statements after each case.

## 7. Modifying a Collection During Iteration
```java
import java.util.*;

public class ListModifier {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        for (Integer num : numbers) {
            if (num % 2 == 0) {
                numbers.remove(num);
            }
        }
    }
}
```
Issue: ConcurrentModificationException due to modifying the list while iterating.
Resolution: Use an Iterator or removeIf() method.

## 8. Ignoring Exception
```java
public class ExceptionIgnorer {
    public static void main(String[] args) {
        try {
            int result = 10 / 0;
        } catch (Exception e) {
            // Do nothing
        }
        System.out.println("Program continues...");
    }
}
```
Issue: Catching and ignoring exceptions can hide serious problems.
Resolution: At least log the exception or handle it appropriately.

## 9. Incorrect Overloading
```java
public class Adder {
    public static int add(int a, int b) {
        return a + b;
    }

    public static double add(int a, int b) {
        return (double) a + b;
    }
}
```
Issue: Method overloading based only on return type is not allowed.
Resolution: Change parameter types or remove one of the methods.

## 10. Forgetting to Implement Serializable
```java
import java.io.*;

public class Person implements Serializable {
    private String name;
    private transient int age;
    private Address address;
}

class Address {
    private String street;
    private String city;
}
```
Issue: Address class is not Serializable, which will cause issues when serializing Person.
Resolution: Make Address implement Serializable or mark it as transient in Person.

## 11. Integer Overflow
```java
public class IntegerOverflowExample {
    public static void main(String[] args) {
        int maxValue = Integer.MAX_VALUE;
        System.out.println(maxValue + 1);
    }
}
```
Issue: Adding 1 to Integer.MAX_VALUE causes overflow, resulting in a negative number.
Resolution: Use long for larger numbers or check for overflow before performing the operation.

## 12. Accessing Non-Static Member from Static Context
```java
public class StaticContextError {
    private int value = 10;

    public static void main(String[] args) {
        System.out.println(value);
    }
}
```
Issue: Cannot access non-static field 'value' from static context.
Resolution: Either make 'value' static or access it through an instance of the class.

## 13. Unchecked Cast Warning
```java
import java.util.*;

public class UncheckedCastExample {
    public static void main(String[] args) {
        List<String> strings = new ArrayList();
        strings.add("Hello");
        strings.add("World");
    }
}
```
Issue: Raw use of parameterized class 'ArrayList' and unchecked cast.
Resolution: Use diamond operator or specify the type parameter.

## 14. Potential Deadlock
```java
public class DeadlockRisk {
    private static Object resource1 = new Object();
    private static Object resource2 = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized(resource1) {
                synchronized(resource2) {
                    // Do something
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized(resource2) {
                synchronized(resource1) {
                    // Do something else
                }
            }
        });

        t1.start();
        t2.start();
    }
}
```
Issue: Potential deadlock due to inconsistent lock ordering.
Resolution: Ensure consistent lock ordering or use lock hierarchies.

## 15. Incorrect HashMap Usage
```java
import java.util.*;

public class HashMapMisuse {
    public static void main(String[] args) {
        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(10);
        map.put(key, "Value");
        key.setValue(20);
        System.out.println(map.get(key));
    }
}

class MutableKey {
    private int value;
    public MutableKey(int value) { this.value = value; }
    public void setValue(int value) { this.value = value; }
    // hashCode and equals methods using 'value'
}
```
Issue: Using mutable objects as HashMap keys can lead to lost entries.
Resolution: Use immutable objects as keys or don't modify key objects after insertion.

## 16. Incorrect Usage of Generics
```java
import java.util.*;

public class GenericsMisuse {
    public static void main(String[] args) {
        List<Integer> ints = new ArrayList<>();
        ints.add(1);
        ints.add(2);
        List<Number> nums = ints; // Compile-time error
        nums.add(3.14);
    }
}
```
Issue: Incorrect assumption about covariance with generics.
Resolution: Use wildcards or redesign to avoid this type of assignment.

## 17. Forgetting to Override hashCode() When Overriding equals()
```java
public class EqualsHashCodeMismatch {
    private int id;
    private String name;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof EqualsHashCodeMismatch)) return false;
        EqualsHashCodeMismatch that = (EqualsHashCodeMismatch) obj;
        return id == that.id && name.equals(that.name);
    }

    // hashCode() is not overridden
}
```
Issue: Overriding equals() without overriding hashCode() can break hash-based collections.
Resolution: Always override both equals() and hashCode() methods together.

## 18. Incorrect Exception Handling Order
```java
public class ExceptionOrderMistake {
    public static void main(String[] args) {
        try {
            // Some code that might throw exceptions
        } catch (Exception e) {
            System.out.println("Generic Exception");
        } catch (NullPointerException e) {
            System.out.println("NullPointerException");
        }
    }
}
```
Issue: More specific exception (NullPointerException) is unreachable due to the catch order.
Resolution: Place more specific exceptions before more general ones.

## 19. Off-By-One Error in Loop
```java
public class ArrayIndexError {
    public static void main(String[] args) {
        int[] array = {1, 2, 3, 4, 5};
        for (int i = 0; i <= array.length; i++) {
            System.out.println(array[i]);
        }
    }
}
```
Issue: ArrayIndexOutOfBoundsException due to incorrect loop condition.
Resolution: Change loop condition to `i < array.length`.

## 20. Incorrect Use of Volatile
```java
public class VolatileMisuse {
    private volatile int counter = 0;

    public void increment() {
        counter++;
    }

    public int getCounter() {
        return counter;
    }
}
```
Issue: Volatile doesn't guarantee atomicity for compound operations like increment.
Resolution: Use AtomicInteger or synchronize the increment method.
