# Week 2: Inheritance and Abstraction (Going Deeper)

> Level 5, Semester 3: Object Oriented Design & Programming

> **Already covered in Level 4, so only summarised here:** inheritance with `extends`, parent / child terms, the types of inheritance and which ones Java supports, the three uses of `super`, abstract classes and abstract methods, interfaces (`public static final` variables, `public abstract` methods, `implements`), and the abstract class vs interface table.
> See [`week-05`](../level4/week-05-inheritance-polymorphism-final.md) and [`week-06a`](../level4/week-06a-abstraction.md) in the Level 4 notes.
> This note adds the design reasoning and the details Level 4 did not cover.

## Contents

1. [IS-A vs HAS-A](#1-is-a-vs-has-a)
2. [What is actually inherited](#2-what-is-actually-inherited)
3. [Hybrid inheritance in code](#3-hybrid-inheritance-in-code)
4. [`super` in more depth](#4-super-in-more-depth)
5. [Abstraction vs encapsulation](#5-abstraction-vs-encapsulation)
6. [Abstract class and interface together](#6-abstract-class-and-interface-together)
7. [Choosing: abstract class or interface](#7-choosing-abstract-class-or-interface)
8. [Multiple inheritance and the diamond problem](#8-multiple-inheritance-and-the-diamond-problem)
9. [Quick revision](#quick-revision)

---

## 1. IS-A vs HAS-A

Inheritance models an **IS-A** relationship. Everything true of a `Vehicle` (can move, has a speed) is true of a `Car` and a `Bike`, so you write it once in `Vehicle` and let the children inherit it.

**The IS-A test:** say it out loud.

- "Dog IS-A Animal" sounds right, so `Dog extends Animal` is good design.
- "Engine IS-A Car" sounds wrong (a car **has** an engine), so that is **not** inheritance.

| IS-A | HAS-A |
|---|---|
| Inheritance (`extends`) | A class holds another object as a field (**composition**) |
| `class Dog extends Animal` | `class Car { Engine engine; }` |

Beginners over-use inheritance. If the IS-A test fails, use HAS-A.

**Why use inheritance:** code reusability, one place to fix shared behaviour, a natural hierarchy (Animal → Mammal → Dog), and it makes **polymorphism** possible (a parent-type variable can refer to any child object).

---

## 2. What is actually inherited

| Member | Does the child get it? |
|---|---|
| `public` and `protected` fields and methods | Yes, usable directly |
| Package-private (no modifier) members | Yes, but **only if the child is in the same package** |
| `private` members | **Not accessible by name.** They exist inside the object, but the child must use the parent's public getters or setters |
| **Constructors** | **Never inherited.** A child calls the parent's with `super(...)` |

### The root class `Object`

If you write `class Dog` with no `extends`, Java silently makes it `extends Object`. Every class descends from `Object`, which is why every object already has `toString()`, `equals()` and `hashCode()`. A class can have only **one direct parent class**.

> `protected` applies to **members** (fields, methods, constructors), not to ordinary top-level classes. It means "my family (subclasses) may use this, strangers may not".

---

## 3. Hybrid inheritance in code

Java forbids multiple inheritance with classes, so a hybrid design is built from **classes plus interfaces**.

```java
class Animal { void eat() { System.out.println("Animal is eating"); } }

interface Swimmer { void swim(); }    // swimming ability
interface Flyer   { void fly();  }    // flying ability

class Dog extends Animal implements Swimmer {      // single inheritance + interface
    void bark() { System.out.println("Dog is barking"); }
    public void swim() { System.out.println("Dog is swimming"); }
}

class Bird extends Animal implements Flyer {
    public void fly() { System.out.println("Bird is flying"); }
}

class Parrot extends Bird {                         // multilevel: Parrot -> Bird -> Animal
    void talk() { System.out.println("Parrot is talking"); }
}

public class HybridInheritance {
    public static void main(String[] args) {
        Dog dog = new Dog();
        dog.eat();      // inherited from Animal
        dog.bark();     // part of Dog
        dog.swim();     // implemented from Swimmer

        Parrot parrot = new Parrot();
        parrot.eat();   // inherited from Animal (two levels up)
        parrot.fly();   // inherited from Bird, which implements Flyer
        parrot.talk();  // part of Parrot
    }
}
```

**Output:**

```
Animal is eating
Dog is barking
Dog is swimming
Animal is eating
Bird is flying
Parrot is talking
```

---

## 4. `super` in more depth

> `super` is a reference to the **immediate parent part of the current object**.

**One object, not two.** When you create a child, only **one** object is created. The parent's constructor runs first to initialise the parent's share of that object. There is no separate parent object. `super` just gives you access to the parent's members and constructor from inside the child.

### Constructor chaining: parent first

Constructors run from the **top of the hierarchy down**: grandparent, then parent, then child. A child may rely on things the parent set up, so the parent must be ready first.

```java
class A { A() { System.out.println("A constructor"); } }
class B extends A { B() { System.out.println("B constructor"); } }   // compiler adds super(); here
class C extends B { C() { System.out.println("C constructor"); } }

new C();
```

```
A constructor
B constructor
C constructor
```

### The invisible `super()`

If you do not write `super(...)`, the compiler inserts `super();` (the **no-arg** call) as the first line. If the parent has **only parameterized constructors**, that hidden call fails to compile ("constructor Animal in class Animal cannot be applied"). The fix is to call `super(args)` explicitly:

```java
class Animal {
    String name, sound;
    public Animal(String name, String sound) { this.name = name; this.sound = sound; }
}

class Dog extends Animal {
    public Dog(String name, String sound) {
        super(name, sound);     // MUST be the first statement
    }
}
```

### `this` vs `super`

| `this` | `super` |
|---|---|
| The current object's own members | The parent part of the current object |
| `this.name`, `this.method()`, `this(...)` (another constructor of the same class) | `super.name`, `super.method()`, `super(...)` (a constructor of the parent) |

---

## 5. Abstraction vs encapsulation

They are often confused.

| Abstraction | Encapsulation (Week 3) |
|---|---|
| A **design** idea: expose a simple view, hide the complexity (*what* vs *how*) | An **implementation** idea: protect the data |
| Done with **abstract classes and interfaces** | Done with **`private` fields** and controlled methods |

Real-life picture: the accelerator pedal is the abstraction and the engine is the hidden implementation. An ATM, a TV remote and `System.out.println()` are all the same idea: you know **what** they do, not **how**.

---

## 6. Abstract class and interface together

A class can **extend one abstract class and implement interfaces** at the same time.

```mermaid
classDiagram
    class Student {
        <<abstract>>
        -name
        -course
        -phoneNum
        +getName()
        +giveReviewToTeacher()*
    }
    class StudentRights {
        <<interface>>
        MAX_YEARS_TO_GRADUATE = 5
        +takeIntermissionLeave()
        +participateInGraduationCeremony()
    }
    class UnderGraduateStudent {
        -finalGrade
    }
    Student <|-- UnderGraduateStudent : extends
    StudentRights <|.. UnderGraduateStudent : implements
```

```java
interface StudentRights {
    int MAX_YEARS_TO_GRADUATE = 5;                 // implicitly public static final
    void takeIntermissionLeave();                  // implicitly public abstract
    void participateInGraduationCeremony();
}

abstract class Student {
    abstract void giveReviewToTeacher();
}

class UnderGraduateStudent extends Student implements StudentRights {
    @Override
    void giveReviewToTeacher() { System.out.println("Review of Sir/Maam"); }
    @Override
    public void takeIntermissionLeave() { System.out.println("Taking intermission leave"); }
    @Override
    public void participateInGraduationCeremony() { System.out.println("Attending graduation"); }
}

UnderGraduateStudent s = new UnderGraduateStudent();
System.out.println("Max years: " + StudentRights.MAX_YEARS_TO_GRADUATE);   // access via the interface name

StudentRights r = s;               // an interface can be used as a variable TYPE
r.takeIntermissionLeave();         // but only its declared methods are visible
```

Key points:

- Interface constants are reached through the **interface name**.
- An interface works as a **variable type**: the same object can be viewed as `StudentRights`, but only the interface's methods are visible through that variable.
- A concrete child must implement **every** inherited abstract method, or be declared `abstract` itself.
- Three benefits of interfaces: **abstraction** (what, never how), **multiple inheritance** of type, and **loose coupling** (code depends on the interface, so classes can be swapped).
- Since Java 8 an interface may also have `default` and `static` methods, and since Java 9 `private` helper methods.

---

## 7. Choosing: abstract class or interface

| | Abstract class | Interface |
|---|---|---|
| Relationship | **"is a kind of"** (closely related classes) | **"can do"** (a capability, even for unrelated classes) |
| Fields | Any: instance or static, final or not, any access | Only constants (`public static final`) |
| Members' access | Any (`private`, `protected`, ...) | Methods are implicitly `public` |
| Constructors | Yes | No |
| How many can a class use? | Extend **one** | Implement **many** |

**Use an abstract class when...**

- you want to **share code** among several closely related classes,
- you want **non-static or non-final fields**,
- you expect subclasses to have many common methods or fields, or to need access modifiers other than `public`.

**Use an interface when...**

- you expect **unrelated classes** to implement it (for example `Comparable`),
- you want to specify the **behaviour** of a type without caring who implements it,
- you want to take advantage of **multiple inheritance**.

---

## 8. Multiple inheritance and the diamond problem

**The problem.** Suppose classes `A` and `B` both define `msg()` with different bodies, and `class C extends A, B` were allowed. When you call `c.msg()`, **which copy runs?** There is no right answer. This ambiguity is the **diamond problem** (strictly, when `A` and `B` share a common ancestor). Java avoids the whole class of confusion by refusing multiple inheritance with classes, which also simplifies the language.

**The solution: interfaces.** A (classic) interface method has **no body**, so the implementing class must write exactly **one**. There is nothing to choose between.

```java
interface Flyable { void fly(); }
interface Camera  { void capture(); }

class Drone implements Flyable, Camera {
    public void fly()     { System.out.println("Flying..."); }
    public void capture() { System.out.println("Taking photo..."); }
}

Drone d = new Drone();
Flyable f = d;        // the same object can be seen as either type
Camera c = d;
f.fly();
c.capture();
```

A drone flies and takes photos. "Flyable" and "Camera" are **capabilities** that unrelated things share (a bird can fly, a phone has a camera), so interfaces are the natural fit.

> **Real Java does this everywhere:** `ArrayList` extends one class and implements `List`, `RandomAccess`, `Cloneable` and `Serializable`. If two interfaces supply the **same default method**, the class must **override it itself** to resolve the clash, so Java still never guesses.

---

## Quick revision

- IS-A → `extends`; HAS-A → a field (composition). Use the sentence test.
- Constructors are **never inherited**; `private` members are not accessible by name; every class extends `Object`.
- Hybrid inheritance = classes + interfaces.
- `super` gives access to the parent part of **one** object; the parent's constructor runs **first**; the compiler adds `super();` if you do not.
- Abstraction = hide **how**, show **what** (design). Encapsulation = hide **data** (implementation).
- A class can `extends` one (abstract) class **and** `implements` many interfaces.
- Abstract class = "is a kind of", shares code and state. Interface = "can do", a capability.
- Diamond problem: two parents with the same method bodies are ambiguous, so classes get one parent and interfaces provide multiple inheritance of type.
