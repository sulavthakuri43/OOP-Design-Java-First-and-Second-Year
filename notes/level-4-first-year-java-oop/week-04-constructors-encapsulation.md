# Week 4: Constructors and Encapsulation

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Constructors](#1-java-constructors)
2. [Rules for creating a constructor](#2-rules-for-creating-a-constructor)
3. [Constructor vs method](#3-constructor-vs-method)
4. [Types of constructors](#4-types-of-constructors)
5. [Constructor overloading](#5-constructor-overloading)
6. [The four pillars of OOP](#6-the-four-pillars-of-oop)
7. [Encapsulation](#7-encapsulation)
8. [Quick revision](#quick-revision)

---

## 1. Java constructors

A **constructor** is a special method that runs **automatically** when you create an object with `new`. Its job is to **initialise** the object with starting values.

Analogy: a new phone comes with factory settings already configured. A constructor sets the "factory settings" of your object the moment it is created.

```java
class Student {
    String name;
    int age;

    // This is a constructor
    Student() {
        name = "Unknown";
        age = 0;
    }
}

Student s = new Student();
// The constructor runs automatically: name = "Unknown", age = 0
```

---

## 2. Rules for creating a constructor

Only two strict rules:

1. The constructor name must be **exactly the same as the class name**.
2. A constructor must have **no return type** (not even `void`).

```java
class Student {
    Student() { }        // Correct: same name, no return type
    void Student() { }   // Wrong: has a return type, so it is just a regular method
}
```

### Why no return type?

A constructor's job is fixed: when you write `new Student()`, Java creates the object and gives you a reference to it. You never declare what a constructor returns, because the `new` expression always produces the new object. Normal methods are different, because each one can return something different:

```java
int add() { return 5; }      // returns an int
void greet() { }             // returns nothing
String getName() { return "x"; }   // returns a String
```

### What if you write `void` by mistake?

```java
class Student {
    void Student() {                 // NOT a constructor any more
        System.out.println("Hello");
    }
}
```

Java gives **no error**. It treats `void Student()` as an ordinary method, so `new Student()` will **not** run it automatically and the object will not be initialised as you expected.

> This is a sneaky beginner bug. If your constructor "does nothing", check for an accidental return type.

---

## 3. Constructor vs method

| Constructor | Method |
|---|---|
| Same name as the class | Any name (usually a lowercase verb) |
| No return type at all | Must have a return type (or `void`) |
| Called **automatically** when the object is created | Must be **called manually** |
| Used to **initialise** an object | Used to **perform a task** |
| Example: `Student()` | Example: `void study()` |

---

## 4. Types of constructors

### 4.1 Default constructor (no-argument)

If you write **no constructor** at all, Java provides one automatically. It sets every variable to its default value (`0` for `int`, `null` for `String`, `false` for `boolean`).

```java
class Student {
    String name;
    int age;
    // No constructor written: Java provides one automatically
}

Student s = new Student();   // Java's default constructor runs here
```

> As soon as you write **any** constructor yourself, Java stops providing the default one. If you then still want `new Student()`, you must write a no-argument constructor yourself.

### 4.2 Parameterized constructor

Accepts arguments so you can set specific values when creating the object.

```java
class Student {
    String name;
    int age;

    // Parameterized constructor
    Student(String n, int a) {
        name = n;
        age = a;
    }
}

Student s = new Student("Sulav", 20);
// s.name = "Sulav" and s.age = 20
```

Why use it? Each object can start with its own unique values, just like each student has their own name and age.

> **Tip:** most programmers name the parameters the same as the fields and use `this` to tell them apart: `this.name = name;`. The `this` keyword means "the current object".

---

## 5. Constructor overloading

Just like method overloading, a class can have **several constructors with different parameters**. Java picks the right one based on the arguments you pass.

```java
class Student {
    String name;
    int age;

    // Constructor 1: no arguments
    Student() {
        name = "Unknown";
        age = 0;
    }

    // Constructor 2: name only
    Student(String n) {
        name = n;
        age = 0;
    }

    // Constructor 3: name and age
    Student(String n, int a) {
        name = n;
        age = a;
    }
}

Student s1 = new Student();                 // uses Constructor 1
Student s2 = new Student("Sulav");          // uses Constructor 2
Student s3 = new Student("Sulav", 20);      // uses Constructor 3
```

Each constructor does a different job depending on how many (and what type of) arguments are passed.

---

## 6. The four pillars of OOP

The four most important concepts that make Java an object-oriented language. Think of them as the four legs of a table.

| Pillar | One-line meaning |
|---|---|
| **Encapsulation** | Hiding internal data and exposing only what is needed |
| **Inheritance** | A child class gets properties from a parent class |
| **Polymorphism** | The same method behaving differently in different situations |
| **Abstraction** | Showing only essential features and hiding complex background details |

Encapsulation is covered below. Inheritance and polymorphism are covered in Week 5. Abstraction is covered in Week 6.

---

## 7. Encapsulation

**Encapsulation** means bundling the **data** (variables) and the **code that works on it** (methods) into a single unit (a class), and **hiding the data** from the outside world.

Analogy: a medicine capsule. The powder (data) is hidden inside the shell (class). You cannot touch the powder directly. You use it only through the capsule (methods).

### How to achieve encapsulation: 2 steps

1. Declare all variables as **`private`**, so nothing outside the class can access them directly.
2. Provide **`public` getter and setter methods** so other classes can read and update them in a controlled way.

```java
class Person {
    private String name;    // Step 1: private variables
    private int age;

    // Getter: reads the value
    public String getName() {
        return name;
    }

    // Setter: updates the value
    public void setName(String n) {
        name = n;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int a) {
        if (a > 0) {        // validation can be added here
            age = a;
        }
    }
}
```

### Getters and setters

| | Getter | Setter |
|---|---|---|
| Purpose | Reads a private variable | Updates a private variable |
| Name | `get` + variable name (`getName`) | `set` + variable name (`setName`) |
| Return type | Same as the variable's type | `void` |
| Parameter | None | One (the new value) |

```java
Person p = new Person();
p.setName("Sulav");                    // setter sets the name
p.setAge(20);                          // setter sets the age
System.out.println(p.getName());       // getter reads: prints Sulav
System.out.println(p.getAge());        // prints 20
```

**Why is this useful?** Inside a setter you can add **validation**. With the setter above, `p.setAge(-500)` is ignored. If `age` were `public`, anyone could write `p.age = -500` with no check at all.

---

## Quick revision

- Constructor = auto-setup when an object is created; same name as the class; **no return type**.
- Writing `void` before the name turns it into a normal method (silent bug).
- If you write no constructor, Java gives a default one; write any constructor and the default disappears.
- Constructor overloading = several constructors with different parameters.
- Encapsulation = `private` data + `public` getters/setters, with validation inside setters.
