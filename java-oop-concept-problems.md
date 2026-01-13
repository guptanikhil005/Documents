# 20 Java OOP Concept Problems

## 1. Incorrect Inheritance
```java
class Animal {
    public void makeSound() {
        System.out.println("Some sound");
    }
}

class Dog extends Animal {
    public void makeSound(String sound) {
        System.out.println(sound);
    }
}
```
Issue: The `makeSound` method in `Dog` doesn't override the method in `Animal`, it overloads it.
Resolution: Use the `@Override` annotation and match the method signature in the `Dog` class.

## 2. Violating Encapsulation
```java
public class BankAccount {
    public double balance;

    public void deposit(double amount) {
        balance += amount;
    }
}
```
Issue: The `balance` field is publicly accessible, violating encapsulation.
Resolution: Make `balance` private and provide getter methods if necessary.

## 3. Misuse of Static
```java
public class Counter {
    private static int count = 0;

    public static void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}
```
Issue: The `getCount` method is non-static but accesses a static variable.
Resolution: Make `getCount` static or make `count` non-static, depending on the intended behavior.

## 4. Incorrect Abstract Class Usage
```java
abstract class Shape {
    abstract double getArea();
}

class Circle extends Shape {
    private double radius;

    public Circle(double radius) {
        this.radius = radius;
    }
}
```
Issue: The `Circle` class doesn't implement the abstract method `getArea`.
Resolution: Implement the `getArea` method in the `Circle` class.

## 5. Interface Implementation Error
```java
interface Swimmer {
    void swim();
}

class Fish implements Swimmer {
    public void swim() {
        System.out.println("Fish is swimming");
    }
}

class Duck implements Swimmer {
    void swim() {
        System.out.println("Duck is swimming");
    }
}
```
Issue: The `swim` method in `Duck` is not public, which is required for interface implementation.
Resolution: Make the `swim` method in `Duck` public.

## 6. Improper Use of Final
```java
final class Animal {
    public void eat() {
        System.out.println("Animal is eating");
    }
}

class Dog extends Animal {
    public void bark() {
        System.out.println("Dog is barking");
    }
}
```
Issue: Cannot inherit from final class `Animal`.
Resolution: Remove the `final` modifier from the `Animal` class if inheritance is intended.

## 7. Polymorphism Misunderstanding
```java
class Animal {
    public void makeSound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {
    public void makeSound() {
        System.out.println("Bark");
    }
}

public class Main {
    public static void main(String[] args) {
        Animal myDog = new Dog();
        myDog.bark();
    }
}
```
Issue: The `bark` method is not defined in the `Animal` class.
Resolution: Either add the `bark` method to `Animal` or cast `myDog` to `Dog` before calling `bark`.

## 8. Incorrect Method Overriding
```java
class Parent {
    protected void display() {
        System.out.println("Parent's display");
    }
}

class Child extends Parent {
    private void display() {
        System.out.println("Child's display");
    }
}
```
Issue: The `display` method in `Child` has a more restrictive access modifier.
Resolution: Make the `display` method in `Child` protected or public.

## 9. Constructor Chaining Error
```java
class Parent {
    public Parent(int x) {
        System.out.println("Parent constructor");
    }
}

class Child extends Parent {
    public Child() {
        System.out.println("Child constructor");
    }
}
```
Issue: The `Child` constructor doesn't explicitly call the `Parent` constructor.
Resolution: Add a call to `super(someValue)` in the `Child` constructor.

## 10. Misuse of super Keyword
```java
class Animal {
    public void eat() {
        System.out.println("Animal eating");
    }
}

class Dog extends Animal {
    public void eat() {
        super.super.eat();
    }
}
```
Issue: Incorrect use of `super.super` to call a method.
Resolution: Use just `super.eat()` to call the parent method.

## 11. Incorrect Implementation of Singleton Pattern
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
Issue: This implementation is not thread-safe.
Resolution: Use double-checked locking or initialize the instance eagerly.

## 12. Overriding vs Overloading Confusion
```java
class Animal {
    public void move(int speed) {
        System.out.println("Animal is moving at " + speed + " mph");
    }
}

class Cheetah extends Animal {
    public void move(double speed) {
        System.out.println("Cheetah is running at " + speed + " mph");
    }
}
```
Issue: The `move` method in `Cheetah` overloads rather than overrides the method in `Animal`.
Resolution: Change the parameter type in `Cheetah's move` method to `int` to override.

## 13. Incorrect Use of Interfaces
```java
interface Vehicle {
    void start();
    void stop();
    int fuelLevel = 100;
}

class Car implements Vehicle {
    public void start() {
        System.out.println("Car started");
    }
    public void stop() {
        System.out.println("Car stopped");
    }
    public void setFuelLevel(int level) {
        fuelLevel = level;  // Attempting to modify interface field
    }
}
```
Issue: Attempting to modify a field from an interface, which is implicitly `public static final`.
Resolution: Remove the `setFuelLevel` method or change it to work with a non-interface field.

## 14. Misunderstanding of `this` Keyword
```java
public class Person {
    private String name;

    public Person(String name) {
        name = name;
    }

    public String getName() {
        return name;
    }
}
```
Issue: The constructor doesn't set the `name` field due to parameter shadowing.
Resolution: Use `this.name = name;` in the constructor.

## 15. Incorrect Implementation of Comparable Interface
```java
import java.util.ArrayList;
import java.util.Collections;

public class Student implements Comparable {
    private String name;
    private int grade;

    // Constructor and other methods...

    public int compareTo(Student other) {
        return this.grade - other.grade;
    }
}
```
Issue: The `compareTo` method doesn't match the `Comparable` interface signature.
Resolution: Change the method signature to `public int compareTo(Object other)` or use generics.

## 16. Misuse of Abstract Methods
```java
abstract class Animal {
    public abstract void makeSound() {
        System.out.println("Some generic sound");
    }
}

class Dog extends Animal {
    public void makeSound() {
        System.out.println("Bark");
    }
}
```
Issue: Abstract methods cannot have a body.
Resolution: Remove the body from the abstract method in the `Animal` class.

## 17. Incorrect Use of `instanceof`
```java
class Animal {}
class Dog extends Animal {}

public class Main {
    public static void main(String[] args) {
        Animal myPet = new Dog();
        if (myPet instanceof Dog) {
            Dog myDog = myPet;
            myDog.bark();
        }
    }
}
```
Issue: Casting is still required after `instanceof` check.
Resolution: Add explicit cast: `Dog myDog = (Dog) myPet;`

## 18. Violating Liskov Substitution Principle
```java
class Rectangle {
    protected int width, height;

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getArea() {
        return width * height;
    }
}

class Square extends Rectangle {
    public void setWidth(int width) {
        this.width = width;
        this.height = width;
    }

    public void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}
```
Issue: The `Square` class violates LSP by changing the behavior of `setWidth` and `setHeight`.
Resolution: Redesign the class hierarchy, possibly using composition instead of inheritance.

## 19. Incorrect Implementation of Factory Method Pattern
```java
interface Animal {
    void makeSound();
}

class Dog implements Animal {
    public void makeSound() {
        System.out.println("Bark");
    }
}

class Cat implements Animal {
    public void makeSound() {
        System.out.println("Meow");
    }
}

class AnimalFactory {
    public Animal getAnimal(String type) {
        if (type.equalsIgnoreCase("DOG")) {
            return new Dog();
        } else if (type.equalsIgnoreCase("CAT")) {
            return new Cat();
        }
    }
}
```
Issue: The factory method doesn't handle unknown types and doesn't have a default return.
Resolution: Add a default case or throw an exception for unknown types.

## 20. Incorrect Implementation of Cloneable Interface
```java
class Person implements Cloneable {
    private String name;
    private Address address;

    // Constructor and other methods...

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

class Address {
    private String street;
    private String city;

    // Constructor and other methods...
}
```
Issue: Shallow copy is performed, which can lead to issues with mutable objects like `Address`.
Resolution: Implement deep copy by cloning the `Address` object as well in the `clone` method.
