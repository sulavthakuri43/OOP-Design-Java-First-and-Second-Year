# Week 6 (Part A): Abstraction

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [What is abstraction?](#1-what-is-abstraction)
2. [Concrete class vs abstract class](#2-concrete-class-vs-abstract-class)
3. [Abstract class](#3-abstract-class)
4. [Interface](#4-interface)
5. [Abstract class vs interface](#5-abstract-class-vs-interface)
6. [Quick revision](#quick-revision)

---

## 1. What is abstraction?

**Abstraction** means hiding the internal, complex details (the implementation) and showing only what is necessary: the **functionality**.

Analogies:

- **ATM:** you press buttons and get money. You do not see the network calls, bank systems or security checks. The complexity is hidden and you only see the result.
- **Driving a car:** you press the accelerator to go faster without needing to know how the engine works.

### Advantages

| Advantage | Meaning |
|---|---|
| **Security** | Sensitive data and internal logic are hidden from users |
| **Enhancement** | The internal implementation can be improved without affecting users |
| **Maintainability** | One part can change without breaking the others |
| **Modularity** | The system is split into clean, independent parts |

### Two ways to achieve abstraction in Java

1. **Abstract class**: partial abstraction (0% to 100%)
2. **Interface**: full abstraction (traditionally 100%)

---

## 2. Concrete class vs abstract class

A **concrete class** is a normal, regular class from which you **can create objects directly**.

```java
class Student {
    String name;
}

Student s = new Student();   // allowed: Student is a concrete class
```

But what if you want to **prevent** someone from creating a plain `Student` object, and force them to create only `UndergraduateStudent` or `GraduateStudent` objects? That is where abstraction comes in.

---

## 3. Abstract class

An **abstract class** is a **partially implemented** class. It can have:

- some methods **with a body** (normal methods)
- some methods **without a body** (abstract methods: declaration only)

**Key rule:** you **cannot create an object** of an abstract class directly.

```java
abstract class Student {
    // normal method: has a body
    void attend() {
        System.out.println("Student is attending class");
    }

    // abstract method: NO body, just the declaration
    abstract void giveReviewToTeacher();
}

Student s = new Student();   // ERROR: cannot instantiate an abstract class
```

Analogy: an abstract class is an **incomplete house blueprint**. You cannot live in a blueprint, but you can build a real house from it. The child class is the real house.

### Abstract methods

An abstract method has:

- only the **signature** (name + parameters)
- **no body** (no `{ }`)
- ends with a **semicolon**

```java
abstract void giveReviewToTeacher();        // correct: ends with ;
abstract void giveReviewToTeacher() { }     // wrong: has curly braces
```

The child class that extends the abstract class **must provide the full implementation** of every abstract method.

### Rules of abstract classes (very important)

| Rule | Explanation |
|---|---|
| If a class has **at least one abstract method**, the class **must be declared `abstract`** | Otherwise a compile-time error |
| A class can be `abstract` even with **zero** abstract methods | It just cannot be instantiated |
| A child class **must implement ALL abstract methods** | Otherwise the child must also be declared `abstract` |
| You **cannot** create an object of an abstract class | But you **can** create an object of its (concrete) child class |
| An abstract class **can have** constructors, variables and normal methods | Unlike an interface |

> The constructor of an abstract class cannot be called with `new` directly, but it runs when a child object is created (through `super(...)`).

### Abstract class with inheritance

```java
// Abstract parent class
abstract class Student {
    String name;                               // normal variable

    void attend() {                            // normal method with a body
        System.out.println("Attending class");
    }

    abstract void giveReviewToTeacher();       // abstract method: no body
}

// Child class MUST implement the abstract method
class UndergraduateStudent extends Student {
    @Override
    void giveReviewToTeacher() {
        System.out.println("Great teacher!");
    }
}

// Now you can create an object of the CHILD class
UndergraduateStudent u = new UndergraduateStudent();
u.attend();                    // inherited from Student
u.giveReviewToTeacher();       // implemented by UndergraduateStudent
```

**The contract:** when a child class extends an abstract class, it promises "I WILL implement all abstract methods". If it does not, Java gives an error.

You can also use the abstract type as a reference (polymorphism):

```java
Student s = new UndergraduateStudent();   // allowed: reference of abstract type
s.giveReviewToTeacher();                  // runs the child's version
```

### Core idea

Abstraction means defining a **contract** ("these methods must exist") without necessarily saying **how** they are implemented.

---

## 4. Interface

An **interface** is like a 100% abstract contract. It defines a set of rules (methods) that any class implementing it must follow. Traditionally it contains only method declarations, with no implementations (apart from `default` and `static` methods added in Java 8).

Analogy: a **job contract**. The contract does not do the tasks itself. YOU (the implementing class) are responsible for doing them.

### Defining an interface

```java
interface StudentRights {
    // variable: automatically public static final
    int MAX_YEARS_TO_GRADUATE = 5;

    // methods: automatically public abstract
    void giveReviewToTeacher();
    void takeIntermissionLeave();
    void attendGraduationCeremony();
}
```

The keyword is `interface` (not `class`).

### Variables in an interface

Every variable is automatically **`public static final`**, even if you do not write those words.

- `public`: accessible everywhere
- `static`: belongs to the interface itself, not to any object
- `final`: cannot be changed (a constant)

```java
interface StudentRights {
    int MAX_YEARS = 5;
    // Java treats it as: public static final int MAX_YEARS = 5;
}
```

Why only constants? An interface is a set of rules, and rules do not change. You cannot use `private`, `protected`, `transient` or `volatile` on interface variables.

### Methods in an interface

Every method is automatically **`public abstract`**.

```java
interface StudentRights {
    void giveReviewToTeacher();
    // Java treats it as: public abstract void giveReviewToTeacher();
}
```

- Normal interface methods cannot be `protected`, `final` or `synchronized`.
- **Newer Java versions:** since Java 8 an interface can also contain `default` methods (with a body) and `static` methods, and since Java 9 it can have `private` methods. The basic abstract methods are still the core idea.
- **No constructor** in an interface, because an interface cannot be instantiated and it only holds constants, so there is nothing to initialise.

### Using an interface: `implements`

A class uses the keyword **`implements`** (not `extends`) to follow an interface.

```java
class UndergraduateStudent implements StudentRights {
    @Override
    public void giveReviewToTeacher() {
        System.out.println("Teacher is excellent!");
    }

    @Override
    public void takeIntermissionLeave() {
        System.out.println("Taking study leave");
    }

    @Override
    public void attendGraduationCeremony() {
        System.out.println("Attending graduation!");
    }
}
```

> When implementing interface methods you **must use `public`**, because the interface declares them as public and you can never reduce the access level when overriding.

### Big advantage: multiple implementation

Java does **not** support multiple inheritance with classes, but a class **can implement multiple interfaces**.

```java
interface StudentRights {
    void giveReview();
}

interface CollegeActivities {
    void joinClub();
}

// UndergraduateStudent follows BOTH contracts
class UndergraduateStudent implements StudentRights, CollegeActivities {
    public void giveReview() {
        System.out.println("Good teacher!");
    }

    public void joinClub() {
        System.out.println("Joined coding club!");
    }
}
```

This is how Java solves the multiple inheritance problem. A class can also combine both: `class A extends B implements C, D`. An interface can extend other interfaces too.

---

## 5. Abstract class vs interface

A very common exam question.

| Feature | Abstract class | Interface |
|---|---|---|
| Keyword | `abstract class` | `interface` |
| Used when | **Related** classes share common behaviour | **Unrelated** classes follow the same rules |
| Methods | Abstract **and** normal methods | Abstract methods (plus `default` and `static` in Java 8+) |
| Variables | Any type of variable | Only `public static final` (constants) |
| Constructor | Can have constructors | No constructor |
| Multiple inheritance | A class can extend only **one** abstract class | A class can implement **multiple** interfaces |
| Object creation | Cannot create an object directly | Cannot create an object directly |
| Keyword used by the child | `extends` | `implements` |
| Level of abstraction | Partial (0 to 100%) | Full (100% in the traditional sense) |

### When to use which

- Use an **abstract class** when classes are **related** and share some common code (for example `Student` with `UndergraduateStudent` and `GraduateStudent`).
- Use an **interface** when **unrelated** classes need to follow the same set of rules (for example any class can implement `Printable` or `Comparable`).

---

## Quick revision

- Abstraction = hide the how, show the what (ATM example).
- Abstract class: cannot be instantiated; can have normal methods, abstract methods, constructors and variables.
- Abstract method: no body, ends with `;`; child **must** implement it or be abstract itself.
- Interface: a contract; variables are `public static final`; methods are `public abstract`; no constructor.
- `extends` for classes, `implements` for interfaces; a class can implement many interfaces.
- Abstract class = related classes with shared code; interface = unrelated classes with shared rules.
