# Top 50 Java 8 OOP Interview Questions and Answers

## Basic OOP Concepts

1. **What are the main principles of OOP in Java?**
   - Encapsulation: Bundling data and methods that operate on that data within a single unit/class
   - Inheritance: Creating new classes based on existing ones
   - Polymorphism: Ability of objects to take multiple forms
   - Abstraction: Hiding complex implementation details and showing only necessary features

2. **What is the difference between an Object and a Class?**
   - Class: Blueprint/template for creating objects
   - Object: Instance of a class with state and behavior

3. **Explain encapsulation and its benefits.**
   - Bundling of data and methods that operate on that data within a single unit
   - Achieved through private fields and public getter/setter methods
   - Benefits: Data hiding, increased security, maintainability

4. **What is the difference between method overloading and overriding?**
   - Overloading: Multiple methods with same name but different parameters in same class
   - Overriding: Implementing parent class method in child class with same signature

## Inheritance and Polymorphism

5. **What types of inheritance are supported in Java?**
   - Single inheritance
   - Multiple inheritance (through interfaces)
   - Multilevel inheritance
   - Hierarchical inheritance
   - Note: No multiple inheritance with classes

6. **What is the difference between abstract class and interface in Java 8?**
   - Abstract class: Can have constructor, instance variables, default method implementation
   - Interface (Java 8): Can have default methods, static methods, no constructor
   - Class can extend only one abstract class but implement multiple interfaces

7. **Explain Runtime Polymorphism with example.**
```java
class Animal {
    void makeSound() { }
}
class Dog extends Animal {
    void makeSound() { System.out.println("Bark"); }
}
Animal animal = new Dog(); // Runtime polymorphism
```

8. **What is the 'super' keyword used for?**
   - Access parent class constructor
   - Access parent class methods
   - Access parent class fields

## Advanced Concepts

9. **What are marker interfaces in Java?**
   - Interfaces with no methods (e.g., Serializable, Cloneable)
   - Used to indicate something to JVM

10. **Explain the concept of composition vs inheritance.**
    - Inheritance: "is-a" relationship
    - Composition: "has-a" relationship
    - Composition often preferred for better flexibility

11. **What are Java 8 default methods in interfaces?**
```java
interface Vehicle {
    default void start() {
        System.out.println("Starting vehicle");
    }
}
```

12. **What is the diamond problem in inheritance?**
    - Ambiguity in multiple inheritance
    - Java avoids it by not supporting multiple class inheritance

## Object Class Methods

13. **Explain the importance of equals() and hashCode() methods.**
    - equals(): Object comparison
    - hashCode(): Used in hash-based collections
    - Both should be overridden together

14. **What is the purpose of toString() method?**
    - Returns string representation of object
    - Should be overridden for meaningful output

15. **What is the clone() method used for?**
    - Creates copy of object
    - Class must implement Cloneable interface

## Access Modifiers

16. **Explain different access modifiers in Java.**
    - public: Accessible everywhere
    - protected: Same package and subclasses
    - default (package-private): Same package only
    - private: Same class only

17. **What is the difference between public and default access?**
    - public: Accessible from any package
    - default: Only accessible within same package

## Constructor Concepts

18. **What are the different types of constructors?**
    - Default constructor
    - Parameterized constructor
    - Copy constructor
    - Private constructor (Singleton pattern)

19. **Can we have private constructors?**
    - Yes, used in:
      - Singleton pattern
      - Utility classes
      - Static factory methods

## Static and Final

20. **What is the static keyword used for?**
    - Static variables (class variables)
    - Static methods (class methods)
    - Static blocks
    - Static nested classes

21. **Explain final keyword with classes, methods, and variables.**
    - final class: Cannot be inherited
    - final method: Cannot be overridden
    - final variable: Cannot be changed after initialization

## Java 8 Specific OOP Features

22. **What are functional interfaces?**
    - Interface with exactly one abstract method
    - Can have default and static methods
    - @FunctionalInterface annotation

23. **How has interface changed in Java 8?**
    - Default methods added
    - Static methods added
    - Multiple inheritance of behavior possible

24. **What is the role of default methods in Java 8?**
    - Add new methods to interfaces without breaking implementing classes
    - Enable interface evolution

## Exception Handling

25. **What is the difference between checked and unchecked exceptions?**
    - Checked: Compile-time exceptions (must be handled)
    - Unchecked: Runtime exceptions

26. **Can we override a method with throws clause?**
    - Yes, with same or subclass exceptions
    - Cannot throw broader exceptions

## Advanced Object Creation

27. **What is object cloning?**
    - Creating exact copy of object
    - Shallow vs Deep cloning
    - Implements Cloneable interface

28. **What is serialization in Java?**
    - Converting object to byte stream
    - Object must implement Serializable interface

## Design Patterns

29. **What is Singleton pattern?**
```java
public class Singleton {
    private static Singleton instance;
    private Singleton() {}
    public static Singleton getInstance() {
        if(instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

30. **What is Factory pattern?**
    - Creates objects without exposing creation logic
    - Uses factory method to create objects

## Immutability

31. **How to create immutable class in Java?**
    - Make class final
    - Make fields private final
    - No setter methods
    - Deep copy in constructor

32. **Why String is immutable in Java?**
    - Security
    - Thread safety
    - Hash code caching

## Lambda and Method References

33. **How do lambda expressions relate to OOP?**
    - Implement functional interfaces
    - Enable functional programming in OOP

34. **What are method references in Java 8?**
    - Shorthand notation for lambda expressions
    - Types: static, instance, constructor

## Collections and Generics

35. **What is the role of generics in OOP?**
    - Type safety
    - Code reusability
    - Compile-time type checking

36. **What is type erasure in Java generics?**
    - Process of removing type parameters at compile time
    - Backward compatibility

## Memory Management

37. **What is garbage collection in Java?**
    - Automatic memory management
    - Removes unused objects
    - Cannot be forced

38. **What is the finalize() method?**
    - Called before garbage collection
    - Not guaranteed to be called
    - Deprecated in newer versions

## Inner Classes

39. **What are the types of inner classes?**
    - Member inner classes
    - Static nested classes
    - Local inner classes
    - Anonymous inner classes

40. **What are anonymous inner classes?**
    - Class without name
    - Used for one-time use
    - Can be replaced with lambda in Java 8

## Stream API and OOP

41. **How does Stream API relate to OOP?**
    - Works with objects
    - Supports method chaining
    - Functional programming features

42. **What is method chaining?**
    - Calling multiple methods in single line
    - Each method returns object reference

## Best Practices

43. **What is the SOLID principle?**
    - Single Responsibility
    - Open/Closed
    - Liskov Substitution
    - Interface Segregation
    - Dependency Inversion

44. **What is loose coupling?**
    - Minimal dependencies between classes
    - Achieved through interfaces

## Advanced Features

45. **What is reflection in Java?**
    - Examine/modify runtime behavior
    - Access private members
    - Create objects dynamically

46. **What are annotations?**
    - Metadata about program
    - Can be processed at runtime
    - Example: @Override

## Threading and OOP

47. **What is thread safety in OOP?**
    - Safe execution in multi-threaded environment
    - Achieved through synchronization

48. **What is synchronization in Java?**
    - Control access to shared resources
    - Using synchronized keyword

## Error Handling

49. **What is try-with-resources?**
    - Automatic resource management
    - Implements AutoCloseable interface

50. **What is the difference between error and exception?**
    - Error: Serious problems, shouldn't be caught
    - Exception: Recoverable problems

