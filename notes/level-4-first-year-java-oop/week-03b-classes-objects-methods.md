# Week 3 (Part B): Classes, Objects and Methods

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Classes](#1-java-classes)
2. [Objects](#2-java-objects)
3. [Class vs object](#3-class-vs-object)
4. [Methods](#4-java-methods)
5. [Instance vs static methods](#5-instance-vs-static-methods)
6. [Overriding and binding](#6-overriding-and-binding)
7. [Naming rules and method calling](#7-naming-rules-for-methods-and-method-calling)
8. [Variables: class and instance](#8-variables-in-java)
9. [Access modifiers](#9-access-modifiers)
10. [Multithreading and multiprocessing](#10-multithreading-and-multiprocessing)
11. [Quick revision](#quick-revision)

---

## 1. Java classes

A **class** is a blueprint (template). It is not a real thing by itself. It only describes what an object will look like and what it can do.

Analogy: a house plan. The plan is not a house, but you can build many houses (objects) from one plan.

- A class does not create any object memory on its own. Memory for an object is allocated only when you create one.
- A class contains **variables** (data / attributes) and **methods** (behaviours / actions).

```java
public class Student {
    // variables (attributes)
    String name;
    int age;

    // method (behaviour)
    void study() {
        System.out.println("Student is studying");
    }
}
```

### Components of a class declaration

| Component | Meaning |
|---|---|
| Modifier (`public`) | Who can access this class |
| `class` keyword | Tells Java "this is a class" |
| Class name | Starts with a capital letter (for example `Student`) |
| Superclass (`extends`), optional | The parent class it inherits from. A class can extend **only one** parent. |
| Interfaces (`implements`), optional | Extra contracts it follows. A class can implement **more than one** interface. |
| Body `{ }` | Contains all variables and methods |

Parts of a simple class with a `main` method:

```java
public class Student {                                   // public = access modifier, class = keyword, Student = class name
    public static void main(String[] args) {             // main method declaration
        System.out.println("Hello World. Our First Program");  // System = class, out = object, println = method call
    }
}
```

---

## 2. Java objects

An **object** is an actual **instance** of a class. It occupies real memory and holds real values. Every object has three things:

| Part | Meaning | Example |
|---|---|---|
| **State** | The values of its variables (its attributes / properties) | `name = "Sulav"`, `age = 22` |
| **Behaviour** | The methods it can call | `study()` |
| **Identity** | A unique reference in memory (like a unique address) | |

Real-world analogy: if `Planet` is the class, then Earth and Venus are objects of that class.

### Creating an object (instantiating a class)

```java
public class MotorBike {
    int speed;                       // data / state / field

    void run() {                     // behaviour / method
        System.out.println("Bike running at 100 km/h");
    }

    public static void main(String[] args) {
        MotorBike ducati = new MotorBike();   // object of MotorBike
        MotorBike honda  = new MotorBike();   // another object of MotorBike
    }
}
```

| Part | Meaning |
|---|---|
| `MotorBike` | The class (blueprint) |
| `ducati` | The object name (a reference variable) |
| `new MotorBike()` | Creates a new object in memory (on the heap) |

Creating an object from a class is called **instantiating** the class. A class can have any number of instances. `ducati` and `honda` are separate objects that share the same class structure, but each has its own copy of the instance variables.

---

## 3. Class vs object

| Class | Object |
|---|---|
| Blueprint / template | Real-world entity (instance) |
| Declared once | Can be created many times |
| No object memory allocated | Memory allocated when created |
| `class Student { }` | `Student s = new Student();` |

---

## 4. Java methods

A **method** is a block of code that performs a specific task. Write it once and call it as many times as needed. This is **code reusability**.

```java
public int findSum(int a, int b) {
    return a + b;
}
```

| Part | Example | Meaning |
|---|---|---|
| Access specifier | `public` | Who can use this method |
| Return type | `int` | Type of value it gives back |
| Method name | `findSum` | Name of the method |
| Parameter list | `(int a, int b)` | Inputs the method takes |
| Method body | `{ return a + b; }` | What the method does |

- **Method header** = access specifier + return type + name + parameter list.
- **Method signature** = method name + parameter list. Every method has one.
- If a method returns nothing, use `void` as the return type.

### Types of methods

1. **Predefined methods**: already built into Java, such as `Math.sqrt()`, `String.length()` and `System.out.println()`.
2. **User-defined methods**: methods you write yourself.

```java
void greet() {
    System.out.println("Hello, Sulav!");
}
```

---

## 5. Instance vs static methods

### 5.1 Instance method

Belongs to an **object**. You must create an object to use it.

```java
class MyClass {
    public void printMessage() {
        System.out.println("Hello World!");
    }
}

class InstanceMethod {
    public static void main(String[] args) {
        MyClass object = new MyClass();
        object.printMessage();          // called using the object name
    }
}
```

### 5.2 Static method

Belongs to the **class** itself. You can call it **without creating an object**.

```java
class MyClass {
    public static void printMessage() {
        System.out.println("Hello World!");
    }
}

class StaticMethod {
    public static void main(String[] args) {
        MyClass.printMessage();         // called using the class name
    }
}
```

### Comparison

| Instance method | Static (class) method |
|---|---|
| Needs an object to call | Called using the class name directly |
| Can use instance variables directly | Cannot use instance variables directly (no object exists) |
| Can be overridden | Cannot be overridden (a subclass can only *hide* it) |
| Resolved at **runtime** (when overridden) | Resolved at **compile time** |

---

## 6. Overriding and binding

**Overriding** means a child class rewrites a method that already exists in the parent class, with the **same name and same parameters** but different behaviour.

Analogy: a college rule says "all students submit assignments on paper". The Computer Science department overrides it: "CS students submit online". Same rule name, different behaviour for the child.

```java
// Parent class
class Animal {
    void makeSound() {
        System.out.println("Some animal sound");
    }
}

// Child class OVERRIDES the method
class Dog extends Animal {
    @Override
    void makeSound() {
        System.out.println("Woof! Woof!");   // different behaviour
    }
}
```

Calling `makeSound()` on a `Dog` object runs the Dog's version.

**Why can't static methods be overridden?** Static methods belong to the class, not to any object, and overriding is an object-level idea that only works when Java picks a method based on the actual object.

### Compile-time resolution (static binding / early binding)

Java decides which method to call **while compiling**. It happens with static methods: Java looks at the declared class and locks in the decision early.

```java
ClassName.methodName();   // Java knows exactly which method at compile time
```

### Runtime resolution (dynamic binding / late binding)

Java decides which method to call **while the program runs**. It happens with overridden instance methods: Java looks at the **actual object** in memory at that moment.

```java
Animal a = new Dog();   // declared as Animal, but the actual object is a Dog
a.makeSound();          // Java checks at runtime -> runs Dog's makeSound()
```

### Memory hooks

- **Override** = child class rewrites the parent's method with its own version.
- **Compile-time resolved** = Java decides *before* running (static).
- **Runtime resolved** = Java decides *while* running (instance, overridden).

---

## 7. Naming rules for methods and method calling

**Naming**

- Start with a **lowercase** letter.
- Should be a **verb** (action word): `calculateSum`, `printResult`.
- For several words, capitalise the first letter of each later word (camelCase).

**A method stops running when**

1. It finishes all its statements.
2. It reaches a `return` statement.
3. An error (exception) occurs.

---

## 8. Variables in Java

### 8.1 Class variables (static variables)

- Declared with the `static` keyword.
- **Shared** among all objects of the class.
- Only **one copy** exists, no matter how many objects there are.

```java
static int totalStudents = 0;
```

### 8.2 Instance variables

- Declared inside a class but **outside any method**.
- **Each object gets its own copy**.
- Stored in the **heap** with the object when it is created.

```java
String name;   // each Student object has its own name
```

### 8.3 `final` vs `static`

| `final` | `static` |
|---|---|
| Value **cannot change** after it is assigned | **Shared** across all objects |
| Works like a constant (for example `PI = 3.14`) | One copy for all instances |
| `final int MAX = 100;` | `static int count = 0;` |

They can be combined: `static final double PI = 3.14;` is a shared constant.

---

## 9. Access modifiers

Access modifiers control **who can see and use** a variable, method or class. There are four.

| Modifier | Same class | Same package | Subclass (child) | Everywhere |
|---|:---:|:---:|:---:|:---:|
| `private` | Yes | No | No | No |
| default (no keyword) | Yes | Yes | No (only if same package) | No |
| `protected` | Yes | Yes | Yes | No |
| `public` | Yes | Yes | Yes | Yes |

Analogy:

- `private` = your personal diary (only you can read it)
- default = notice board in your department only
- `protected` = notice board for your department plus students from related courses
- `public` = notice board open to the entire college

### What "`protected` is accessible outside the package only through a subclass" means

**Step 1.** A class in one package with three kinds of variables:

```java
// File: src/diffPackage/Class2.java
package diffPackage;

public class Class2 {
    public int publicVar = 10;
    protected int protectedVar = 20;
    int defaultVar = 30;              // default (package-private)
}
```

**Step 2.** A subclass in **another** package:

```java
// File: src/week3workshop/SubClass.java
package week3workshop;

import diffPackage.Class2;

public class SubClass extends Class2 {
    public void show() {
        System.out.println("ProtectedVar: " + protectedVar);   // Allowed: inherited
        // System.out.println(defaultVar);                     // Not allowed: package-private
    }
}
```

**Step 3.** Test from a normal class in the subclass's package:

```java
// File: src/week3workshop/Workshop.java
package week3workshop;

public class Workshop {
    public static void main(String[] args) {
        SubClass obj = new SubClass();
        obj.show();                              // prints ProtectedVar: 20

        // System.out.println(obj.protectedVar); // Not allowed: Workshop is not a subclass
        System.out.println(obj.publicVar);       // Allowed: public
    }
}
```

So `protected` members from another package can be used **inside the subclass's own code**, but not by unrelated classes.

---

## 10. Multithreading and multiprocessing

### Process

A **process** is a program that is currently running. Chrome, VS Code and Spotify are each a process. Each process has its **own separate memory space** and resources.

### Thread

A **thread** is a small unit of work **inside** a process. One process can have several threads.

Analogy: a process is a restaurant and threads are the waiters. They all work at the same time and share the same kitchen (memory).

| | Multiprocessing | Multithreading |
|---|---|---|
| What runs | Multiple **processes** | Multiple **threads inside one process** |
| Memory | Each process has its own memory | All threads **share** the same memory |
| Communication | Harder (no shared memory) | Easier (shared memory) |
| Speed | Slower to create and switch | Faster to create and switch |
| If one crashes | Others are safe | Can affect the whole process |
| Cost | Heavy | Lightweight |
| Example | Running Chrome and VS Code together | Chrome loading several tabs at once |

Java has built-in support for multithreading:

```java
class MyThread extends Thread {
    public void run() {
        System.out.println("Thread is running!");
    }
}

public class Main {
    public static void main(String[] args) {
        MyThread t1 = new MyThread();
        t1.start();      // starts the thread (calls run() in a new thread)
    }
}
```

> Call `start()`, not `run()`. Calling `run()` directly just runs the method in the current thread without creating a new one.

Threads are covered in more detail in a later week.

---

## Quick revision

- Class = blueprint; object = instance with **state, behaviour, identity**.
- `new ClassName()` creates an object on the heap.
- Method signature = name + parameter list; `void` means no return value.
- Instance methods need an object; static methods are called with the class name.
- Overriding = same name and parameters in a child class; resolved at runtime (dynamic binding).
- Static variable = one shared copy; instance variable = one copy per object; `final` = cannot change.
- Access: `private` < default < `protected` < `public`.
- Multithreading = many threads sharing one process's memory; start a thread with `start()`.
