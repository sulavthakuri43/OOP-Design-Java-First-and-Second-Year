# Week 5: Inheritance, Polymorphism and `final`

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Inheritance](#1-inheritance)
2. [Writing inheritance with `extends`](#2-writing-inheritance-in-java)
3. [`protected` in inheritance](#3-the-protected-keyword-in-inheritance)
4. [Types of inheritance](#4-types-of-inheritance)
5. [The `super` keyword](#5-the-super-keyword)
6. [Polymorphism](#6-polymorphism)
7. [Method overloading (compile time)](#7-method-overloading-static-binding)
8. [Method overriding (runtime)](#8-method-overriding-dynamic-binding)
9. [Overloading vs overriding](#9-overloading-vs-overriding)
10. [The `final` keyword](#10-the-final-keyword)
11. [Exam memory hooks](#exam-memory-hooks)

---

## 1. Inheritance

**Inheritance** is when a child class automatically gets the properties (variables) and behaviours (methods) of its parent class.

Analogy: you inherit features from your parents. A child class does not rewrite the same features, it just **extends** the parent.

The relationship is **IS-A**:

- A `Dog` IS-A `Animal`
- A `Car` IS-A `Vehicle`
- A `Bike` IS-A `Vehicle`

### Key terminology

| Term | Also called | Meaning |
|---|---|---|
| Parent class | Super class, base class | The class being inherited **from** |
| Child class | Sub class, derived class | The class that **inherits** |

> Things that are **not** inherited in a usable way: `private` members (they exist in the object but the child cannot access them directly) and constructors.

---

## 2. Writing inheritance in Java

Use the keyword **`extends`**.

```java
// Parent class
class Vehicle {
    int speed = 60;

    void move() {
        System.out.println("Vehicle is moving");
    }
}

// Child class inherits from Vehicle
class Bike extends Vehicle {
    void wheelCount() {
        System.out.println("Bike has 2 wheels");
    }
}

// Using it
Bike b = new Bike();
b.move();                       // inherited from Vehicle
b.wheelCount();                 // Bike's own method
System.out.println(b.speed);    // inherited variable
```

**Most important benefit: code reusability.** Write the code once in the parent and every child class can use it.

---

## 3. The `protected` keyword in inheritance

`protected` is an access modifier especially useful in inheritance. It is accessible:

- within the same class
- within the same package
- in **child classes**, even in a different package

```java
class Vehicle {
    protected int speed = 60;      // child classes can access this
}

class Bike extends Vehicle {
    void show() {
        System.out.println(speed); // works because speed is protected
    }
}
```

Think of `protected` as: **"private to the outside world, but shared within the family (child classes)."**

---

## 4. Types of inheritance

```mermaid
flowchart TD
    subgraph Single
        A1[Vehicle] --> A2[Bike]
    end
    subgraph Multilevel
        B1[Animal] --> B2[Dog] --> B3[Labrador]
    end
    subgraph Hierarchical
        C1[Vehicle] --> C2[Bike]
        C1 --> C3[Car]
        C1 --> C4[Truck]
    end
```

### 4.1 Single inheritance

One parent, one child. The simplest form.

```java
class Vehicle { }
class Bike extends Vehicle { }
```

### 4.2 Multi-level inheritance

A chain: grandparent → parent → child.

```java
class Animal { }
class Dog extends Animal { }
class Labrador extends Dog { }
// Labrador gets the features of BOTH Dog AND Animal
```

### 4.3 Hierarchical inheritance

One parent, **multiple children** (one-to-many).

```java
class Vehicle { }
class Bike extends Vehicle { }
class Car extends Vehicle { }
class Truck extends Vehicle { }
```

### 4.4 Multiple inheritance

One child with **two parents**. Java does **not** support this with classes, to avoid confusion when both parents have the same method. Java supports it only through **interfaces** (see Week 6).

### 4.5 Hybrid inheritance

A mix of two or more types of inheritance. Java does **not** support this with classes either, only through interfaces.

| Type | Supported with classes in Java? |
|---|---|
| Single | Yes |
| Multi-level | Yes |
| Hierarchical | Yes |
| Multiple | No (use interfaces) |
| Hybrid | No (use interfaces) |

---

## 5. The `super` keyword

`super` refers to the **immediate parent class**, used inside a child class. It has three uses.

### Use 1: access a parent variable (when the child has a variable with the same name)

```java
class Vehicle {
    int speed = 60;
}

class Bike extends Vehicle {
    int speed = 100;                       // Bike has its own speed

    void show() {
        System.out.println(speed);         // 100 (Bike's own speed)
        System.out.println(super.speed);   // 60  (parent's speed)
    }
}
```

### Use 2: call a parent method (when the child has overridden it)

```java
class Vehicle {
    void move() {
        System.out.println("Vehicle moving");
    }
}

class Bike extends Vehicle {
    @Override
    void move() {
        super.move();                      // calls parent's move() first
        System.out.println("Bike moving");
    }
}
// Output: Vehicle moving
//         Bike moving
```

### Use 3: call the parent constructor

```java
class Vehicle {
    Vehicle(int s) {
        System.out.println("Speed: " + s);
    }
}

class Bike extends Vehicle {
    Bike() {
        super(60);     // calls Vehicle's constructor with speed = 60
    }
}
```

> `super(...)` must always be the **first line** inside a child constructor. If you do not write it, Java quietly adds `super();` for you, which only works if the parent has a no-argument constructor.

---

## 6. Polymorphism

**Poly** = many, **morph** = forms, so polymorphism means "many forms". In Java, the same method name can behave differently depending on the situation.

Analogies:

- A woman can be a mother, a daughter, a sister and a friend at the same time. She is the same person playing different roles in different situations.
- The `+` operator: `5 + 3 = 8` (adds numbers), but `"Hello" + "Sulav"` = `"HelloSulav"` (joins strings). Same operator, different behaviour by context.

### Advantages

- Code written once can be reused in many ways.
- Programs are easier to read and maintain.
- Reduces **coupling** (different parts depend less on each other).

### Disadvantages

- Runtime polymorphism can be slightly slower (Java must work out which method to call while running).
- Can reduce readability: harder to trace exactly which method runs at a given moment.

### Two types

| Type | Also called | Achieved by | Decided |
|---|---|---|---|
| Compile-time polymorphism | Static binding | Method **overloading** | At compile time |
| Runtime polymorphism | Dynamic binding | Method **overriding** | At runtime |

---

## 7. Method overloading (static binding)

**Method overloading** = several methods with the **same name but different parameters** in the **same class**.

### Way 1: change the number of arguments

```java
class Calculator {
    int add(int a, int b) {
        return a + b;              // 2 numbers
    }

    int add(int a, int b, int c) {
        return a + b + c;          // 3 numbers
    }
}

Calculator c = new Calculator();
c.add(5, 3);        // first method -> 8
c.add(5, 3, 2);     // second method -> 10
```

### Way 2: change the data type of the arguments

```java
class Calculator {
    int add(int a, int b) {
        return a + b;              // integers
    }

    double add(double a, double b) {
        return a + b;              // decimals
    }
}

Calculator c = new Calculator();
c.add(5, 3);        // int version -> 8
c.add(5.5, 3.2);    // double version -> 8.7
```

**Key point:** same method name `add`, but Java picks the right version based on what you pass. The decision is made at **compile time**.

> Changing only the **return type** is **not** valid overloading. The parameter list must differ.

---

## 8. Method overriding (dynamic binding)

**Method overriding** = a child class provides its **own version** of a method that already exists in the parent. Same name, same parameters, different body.

```java
class Animal {
    void makeSound() {
        System.out.println("Some animal sound");
    }
}

class Dog extends Animal {
    @Override
    void makeSound() {
        System.out.println("Woof! Woof!");
    }
}

class Cat extends Animal {
    @Override
    void makeSound() {
        System.out.println("Meow!");
    }
}

// Runtime polymorphism in action
Animal a;

a = new Dog();
a.makeSound();      // prints "Woof! Woof!"  (decided at RUNTIME)

a = new Cat();
a.makeSound();      // prints "Meow!"        (decided at RUNTIME)
```

Java looks at the **actual object in memory** at runtime and decides which `makeSound()` to call: Dog's or Cat's.

`@Override` is an **annotation** (a label) telling Java: "I am intentionally overriding a parent method." It is optional but good practice, because the compiler then reports an error if you made a typo and are not really overriding anything.

---

## 9. Overloading vs overriding

| | Method overloading | Method overriding |
|---|---|---|
| Where | **Same class** | **Parent and child** class |
| Parameters | Must be **different** | Must be the **same** |
| Decided | Compile time | Runtime |
| Type of polymorphism | Static / compile-time | Dynamic / runtime |
| Inheritance needed? | No | Yes |
| Keyword | None | `@Override` (optional) |

### Static binding vs dynamic binding

| Static binding | Dynamic binding |
|---|---|
| Resolved at compile time | Resolved at runtime |
| Uses method overloading | Uses method overriding |
| Faster (decided early) | Slightly slower (decided while running) |
| `add(int, int)` vs `add(double, double)` | `Dog.makeSound()` vs `Cat.makeSound()` |

---

## 10. The `final` keyword

`final` is used to **restrict or prevent change**. It can be applied to three things.

### 10.1 Final variable: value cannot change (a constant)

```java
final int MAX_MARKS = 100;
MAX_MARKS = 90;      // ERROR: cannot change a final variable
```

### 10.2 Final method: cannot be overridden

```java
class Vehicle {
    final void fuelType() {
        System.out.println("Uses petrol");
    }
}

class Bike extends Vehicle {
    void fuelType() { }   // ERROR: cannot override a final method
}
```

### 10.3 Final class: cannot be inherited

```java
final class Vehicle { }
class Bike extends Vehicle { }   // ERROR: cannot extend a final class
```

Real-world example: Java's built-in `String` class is `final` (and immutable), so nobody can subclass it and change how strings behave. The content of a `String` can never be changed after it is created.

---

## Exam memory hooks

- **Constructor** = auto-setup when an object is born.
- **Encapsulation** = data locked inside, accessed through getter/setter keys.
- **Inheritance** = child gets the parent's features via `extends`.
- **`super`** = "Hey parent, I need your version!"
- **Overloading** = same name, different inputs, decided at compile time.
- **Overriding** = child rewrites the parent's method, decided at runtime.
- **`final`** = "This is LOCKED, no changes allowed!"
