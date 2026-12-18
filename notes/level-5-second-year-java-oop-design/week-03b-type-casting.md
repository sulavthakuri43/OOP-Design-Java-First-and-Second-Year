# Week 3 (Part B): Type Casting for Objects

> Level 5, Semester 3: Object Oriented Design & Programming

Type casting of objects is **new at Level 5** (Level 4 covered only the primitive widening and narrowing idea). It relies on inheritance and polymorphism: see [`week-05`](../level4/week-05-inheritance-polymorphism-final.md) in the Level 4 notes and [`week-03a`](week-03a-encapsulation-immutability-polymorphism.md) here.

## Contents

1. [The idea](#1-type-casting-the-idea)
2. [Upcasting](#2-upcasting)
3. [Why upcasting matters](#3-why-upcasting-matters-what-if-we-do-not-use-it)
4. [Downcasting](#4-downcasting)
5. [Upcasting vs downcasting](#5-upcasting-vs-downcasting)
6. [Quick revision](#quick-revision)

---

## 1. Type casting: the idea

With primitives you cast like `(int) 9.99`. **Object casting** is the same idea for classes that are **related by inheritance**: treating an object as a different type in its family tree. There are exactly **two directions**, and the direction decides whether the cast is automatic and safe.

```mermaid
flowchart TB
    A["Animal (parent)<br/>reference a: type Animal"]
    D["Dog (child)<br/>the real object"]
    D -- "UP: implicit, safe" --> A
    A -- "DOWN: explicit cast, risky" --> D
```

```java
Animal a = new Dog();
```

> **The reference type decides what you may CALL; the object decides which version RUNS.**

**Casting never changes the object.** It only changes how the reference **views** it. A `new Animal()` can never become a `Dog` by casting.

---

## 2. Upcasting

> **Upcasting** is treating a child object as its parent type: a parent-type reference variable refers to a child-class object. It moves **up** the hierarchy, is **implicit** (automatic) and **always safe**.

It is safe because of **IS-A**: every `Dog` is an `Animal`, so anywhere that needs an `Animal` can accept a `Dog`.

```java
class Animal {
    void sound() { System.out.println("Animal makes a sound"); }
}

class Dog extends Animal {
    @Override void sound() { System.out.println("Dog barks"); }
    void fetch() { System.out.println("Dog fetches the ball"); }   // Dog-only method
}

Animal a = new Dog();     // UPCASTING: no cast operator needed
a.sound();                // runs Dog's override -> "Dog barks"   (dynamic binding)
// a.fetch();             // ERROR: the type Animal has no fetch(), even though the object does
```

### Key points

- Upcasting is implicit and **cannot fail**.
- Through the parent-type variable you can only call methods **declared in the parent**. Child-only methods are **invisible**.
- If the child **overrides** a parent method, the **child's version runs** (dynamic method dispatch).
- Upcasting is what makes polymorphism possible: `Animal[]`, `List<Employee>`, a method parameter of type `Shape`.

---

## 3. Why upcasting matters: what if we do not use it?

Imagine a company with `Employee` as the parent and `Manager` and `Developer` as children, each calculating salary differently.

**Without upcasting:** every kind of employee needs its own variable and code path.

```java
static void printSalary(Manager m)   { System.out.println(m.name + ": " + m.calculateSalary()); }
static void printSalary(Developer d) { System.out.println(d.name + ": " + d.calculateSalary()); }   // duplicate!

// Need a collection of all employees? A Manager[] and a Developer[], processed separately.
```

**With upcasting:** one parent type for everything.

```java
import java.util.ArrayList;
import java.util.List;

class Employee {
    protected String name; protected double baseSalary;
    Employee(String name, double baseSalary) { this.name = name; this.baseSalary = baseSalary; }
    double calculateSalary() { return baseSalary; }
}

class Manager extends Employee {
    private double bonus;
    Manager(String name, double baseSalary, double bonus) { super(name, baseSalary); this.bonus = bonus; }
    @Override double calculateSalary() { return baseSalary + bonus; }
}

class Developer extends Employee {
    private double overtimeHours, overtimeRate;
    Developer(String name, double baseSalary, double hours, double rate) {
        super(name, baseSalary); this.overtimeHours = hours; this.overtimeRate = rate;
    }
    @Override double calculateSalary() { return baseSalary + overtimeHours * overtimeRate; }
}

public class WithUpcasting {
    static void printSalary(Employee e) {                         // ONE method for all employee types
        System.out.println(e.name + ": " + e.calculateSalary());
    }

    public static void main(String[] args) {
        List<Employee> staff = new ArrayList<>();                  // ONE collection for all types
        staff.add(new Manager("John", 50000, 10000));              // upcasting happens here
        staff.add(new Developer("Alice", 40000, 10, 500));         // ...and here
        for (Employee e : staff) printSalary(e);
    }
}
```

```
John: 60000.0
Alice: 45000.0
```

### Four problems upcasting solves

| Without upcasting | With upcasting |
|---|---|
| **Code duplication:** a separate method per subclass (`drive(Car)`, `drive(Bike)`) | One method taking the parent (`drive(Vehicle v)`) |
| **Poor extensibility:** every new subclass means editing existing code | New subclasses work with existing code **unchanged** |
| **Awkward collections:** a separate array or list per subclass | One `List<Vehicle>` holds them all |
| **Tight coupling:** code is welded to specific classes | Code depends on the general type (**loose coupling**) |

---

## 4. Downcasting

> **Downcasting** converts a parent-type reference **back to a child type**. It moves **down** the hierarchy, must be **explicit** (you write the cast) and is **risky**: it can fail at run time.

**Why would you?** After upcasting you can only see the parent's methods. To use a method that exists only in the child (like `fetch()`), you must get the child type back.

**Why is it risky?** The compiler only checks that `Animal` and `Dog` are **related**. It cannot know what the variable **really holds** at run time. If the object is not truly a `Dog`, the JVM throws a **`ClassCastException`**.

```java
class Animal { void sound() { System.out.println("Animal sound"); } }
class Dog extends Animal {
    void fetch() { System.out.println("Dog fetches the ball"); }
}

public class DowncastDemo {
    public static void main(String[] args) {
        // GOOD: the object really is a Dog
        Animal a1 = new Dog();          // upcast (automatic)
        Dog d1 = (Dog) a1;              // downcast (explicit cast operator)
        d1.fetch();                     // child-only method is now available

        // BAD: the object is only an Animal
        Animal a2 = new Animal();
        try {
            Dog d2 = (Dog) a2;          // compiles fine, FAILS while running
            d2.fetch();
        } catch (ClassCastException e) {
            System.out.println("ClassCastException caught: " + e.getMessage());
        }

        // SAFE: check first with instanceof
        Animal a3 = new Animal();
        if (a3 instanceof Dog) {
            Dog d3 = (Dog) a3;
            d3.fetch();
        } else {
            System.out.println("a3 is not a Dog, so the cast was skipped");
        }

        // MODERN shortcut (Java 16+): test and cast in one step
        Animal a4 = new Dog();
        if (a4 instanceof Dog dog) {
            dog.fetch();
        }
    }
}
```

**Output:**

```
Dog fetches the ball
ClassCastException caught: class Animal cannot be cast to class Dog (Animal and Dog are in unnamed module of loader 'app')
a3 is not a Dog, so the cast was skipped
Dog fetches the ball
```

> **Always guard a downcast.** Write `if (x instanceof Dog)` before `(Dog) x`. `instanceof` asks the object "are you really (or a subclass of) this type?" and returns `true` or `false`, turning a possible crash into a harmless decision.

### A realistic use

Process all staff polymorphically, but run a manager-only task only on managers (assume `void conductMeeting()` exists in `Manager`):

```java
for (Employee e : staff) {
    System.out.println(e.name + ": " + e.calculateSalary());   // works for every employee
    if (e instanceof Manager) {
        ((Manager) e).conductMeeting();                         // downcast only when safe
    }
}
```

---

## 5. Upcasting vs downcasting

| | Upcasting | Downcasting |
|---|---|---|
| **Direction** | Child → Parent (up) | Parent → Child (down) |
| **Syntax** | Implicit: `Animal a = new Dog();` | Explicit: `Dog d = (Dog) a;` |
| **Safety** | Always safe | Can throw `ClassCastException` |
| **Guard needed?** | No | **Yes**: use `instanceof` |
| **What you can access** | Only parent members (child overrides still run) | The full child's members |
| **Purpose** | Generic code, polymorphism, collections | Recover child-specific behaviour |
| **Same family as...** | Widening (`int` → `double`) | Narrowing (`double` → `int`) |

---

## Quick revision

- Object casting works only between classes **related by inheritance**.
- **Upcasting:** implicit, safe, parent-type reference to a child object; only parent methods visible, but child **overrides still run**.
- Upcasting gives one method, one collection and loose coupling for many subclasses.
- **Downcasting:** explicit `(Child) ref`, can throw **`ClassCastException`** at run time.
- Guard every downcast with **`instanceof`** (Java 16+: `if (x instanceof Dog dog)`).
- Casting changes the **view**, never the **object**.
