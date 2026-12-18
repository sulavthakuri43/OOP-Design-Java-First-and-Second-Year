# Week 3 (Part A): Encapsulation, Immutability and Polymorphism (Going Deeper)

> Level 5, Semester 3: Object Oriented Design & Programming

> **Already covered in Level 4, so only summarised here:** the two steps of encapsulation (`private` fields + public getters and setters), the four access modifiers and their table, method overloading and overriding, static vs dynamic binding, and the three uses of `final`.
> See [`week-04`](../level4/week-04-constructors-encapsulation.md), [`week-05`](../level4/week-05-inheritance-polymorphism-final.md) and [`week-03b`](../level4/week-03b-classes-objects-methods.md) in the Level 4 notes.
> This note adds the reasoning, the traps and the new topic: **immutable objects**. Type casting is in Part B.

## Contents

1. [Encapsulation: why it matters](#1-encapsulation-why-it-matters)
2. [Getters and setters: details](#2-getters-and-setters-details)
3. [Common mistakes with encapsulation](#3-common-mistakes-with-encapsulation)
4. [Immutable objects](#4-immutable-objects)
5. [Polymorphism: going deeper](#5-polymorphism-going-deeper)
6. [`final` with objects](#6-final-with-objects)
7. [Quick revision](#quick-revision)

---

## 1. Encapsulation: why it matters

> **Encapsulation** is the bundling of data (fields) and the methods that operate on that data into one unit (a class), while **restricting direct access** to some of the object's components.

Look at what goes wrong **without** it:

```java
class BadStudent {
    public int age;          // anyone can set anything
}

BadStudent s = new BadStudent();
s.age = -5;                  // nothing stops this nonsense
System.out.println("Age: " + s.age);     // Age: -5
```

An age of -5 is invalid, but the class cannot prevent it because it does not control its own data. With encapsulation the class keeps control:

```java
class GoodStudent {
    private int age;                           // hidden

    public int getAge() { return age; }

    public void setAge(int age) {
        if (age > 0) {
            this.age = age;                    // only valid values get in
        } else {
            System.out.println("Please provide a valid age.");
        }
    }
}

GoodStudent s = new GoodStudent();
s.setAge(-5);      // rejected
s.setAge(22);      // accepted
// s.age = 10;     // ERROR: age has private access in GoodStudent
```

### Benefits

- **Data protection and validation:** invalid values are rejected in one place.
- **Flexibility:** you can change how data is stored internally without breaking code that uses the class.
- **Read-only or write-only fields:** omit the setter or the getter.
- **Easier debugging:** every change to a field goes through one method, so you know where to look.

---

## 2. Getters and setters: details

| | Getter (accessor) | Setter (mutator) |
|---|---|---|
| Purpose | Returns the value of a private field | Sets (and validates) the value of a private field |
| Name pattern | `get` + FieldName (`getName()`); for **boolean** fields: `isActive()` | `set` + FieldName (`setName(String name)`) |
| Return type | Same as the field's type | `void` |
| Parameters | None | One: the new value |

### Access modifier rule of thumb

Start with the **most restrictive access that works**: `private` fields, and `public` only for the methods you intend to expose. Open up only when you must.

> **Top-level classes** can only be `public` or default (package-private). `private` and `protected` apply to **members** and nested classes.

### Validate in the constructor too

If the constructor assigns `this.age = age` directly, then `new Student("Bob", -3, "B")` sneaks an invalid age in. A tighter design has the **constructor call `setAge(age)`**, so the same rule protects every path.

---

## 3. Common mistakes with encapsulation

| Mistake | Why it hurts |
|---|---|
| **Forgetting `private`** | Leaving fields `public` (or default) defeats the whole purpose |
| **Getters and setters with no logic** | A setter that just copies the value adds no protection. Add validation where rules exist, and **skip the setter entirely** when a field should never change |
| **Leaking internals** | Returning a reference to an internal **mutable** object (a list, a `Date`) lets callers change your private data through the back door (see section 4) |

---

## 4. Immutable objects

> An **immutable object** is an object whose **state cannot be changed after it has been created**. Once built, its fields keep the same values for its entire life.

The most famous example is `String`. Methods that look like they change a `String` actually return a **new** `String`:

```java
String s = "Hello";
s.concat(" World");                    // result is thrown away: s is unchanged
System.out.println(s);                 // Hello

String t = s.concat(" World");         // keep the NEW string
System.out.println(t);                 // Hello World
System.out.println(s);                 // Hello  (the original is untouched)
```

### Immutability vs encapsulation

| Encapsulation | Immutability |
|---|---|
| Hides fields and **controls how they change** | Allows **no change at all** after construction |
| Setters may exist (with validation) | **No setters** |

### The recipe for an immutable class

1. Declare the class **`final`** so it cannot be subclassed (a subclass could add mutability).
2. Make every field **`private` and `final`**.
3. Set all fields **once, in the constructor**.
4. Provide **no setters** (no method that modifies state).
5. If a field holds a **mutable object** (such as `Date` or a list), make a **defensive copy** when receiving it and when returning it.

```java
final class Student {                       // final class: no subclassing
    private final String name;              // final + private fields
    private final int age;

    public Student(String name, int age) {  // values set once, here
        this.name = name;
        this.age = age;
    }

    public String getName() { return name; }    // getters only
    public int getAge()     { return age; }
    // no setters!
}

Student s = new Student("John", 20);
// s.setName("Mike");    // ERROR: there is no setName method
// s.name = "Mike";      // ERROR: name has private access
```

### Defensive copying: the subtle part

A `final` field only stops you **re-pointing the reference**. If the object it points to is itself changeable (`java.util.Date` is), the class is still breakable unless you copy.

```java
import java.util.Date;

final class Event {
    private final String title;
    private final Date when;                       // Date is MUTABLE

    Event(String title, Date when) {
        this.title = title;
        this.when = new Date(when.getTime());      // copy IN: the caller's later changes can't reach us
    }

    Date getWhen() { return new Date(when.getTime()); }   // copy OUT: callers get a throwaway copy
    String getTitle() { return title; }
}

Date d = new Date(1000L);
Event e = new Event("Exam", d);
d.setTime(0L);                    // caller tampers with the original
e.getWhen().setTime(5L);          // caller tampers with the returned copy
System.out.println(e.getTitle() + " still at " + e.getWhen().getTime());   // Exam still at 1000
```

### Why immutable objects are valuable

- **Safe to share:** many parts of a program can hold the same object without fear it will change underneath them.
- **Thread-safe:** nothing can change, so two threads never conflict.
- **Reliable as keys:** objects in a `HashSet` or used as `HashMap` keys must not change after insertion (their hash code would change and they could not be found again). That is why `String` is a popular key.
- **Simple to reason about:** fewer bugs, easier testing and caching.

---

## 5. Polymorphism: going deeper

> **Polymorphism** (Greek: *poly* = many, *morph* = forms) is the ability of one entity (a method, an operator or an object) to take many forms and behave differently in different situations.

Three everyday pictures in code:

- the `+` operator adds numbers (`2 + 3` → `5`) or joins strings (`"a" + "b"` → `"ab"`),
- the same method **name** works with different arguments (**overloading**),
- the same **call** on a parent-type variable runs different code depending on the actual child object (**overriding**).

```java
Animal a = new Dog();   a.sound();    // Woof!
a = new Cat();          a.sound();    // Meow!
a = new Cow();          a.sound();    // Moo!
```

One call, written once. The **JVM picks the version at run time** from the actual object.

### Advantages and disadvantages

| Advantages | Disadvantages |
|---|---|
| **Reusability:** write general code once for the parent type; it works for every current and future child | Run-time polymorphism can be slightly **slower** (the method is looked up while running) |
| **Reduces coupling:** calling code depends on the general type | Can **reduce readability**: you must know which object is behind the variable |
| **Extensibility:** add a new child class without editing the code that uses the parent | |

### The real power: treating many children alike

```java
class Animal { void sound() { System.out.println("Some generic sound"); } }
class Dog extends Animal { @Override void sound() { System.out.println("Woof!"); } }
class Cat extends Animal { @Override void sound() { System.out.println("Meow!"); } }
class Cow extends Animal { @Override void sound() { System.out.println("Moo!"); } }

Animal[] zoo = { new Dog(), new Cat(), new Cow(), new Animal() };
for (Animal a : zoo) {
    a.sound();       // ONE line of code, four different behaviours
}
```

```
Woof!
Meow!
Moo!
Some generic sound
```

> Add a `Duck` class tomorrow and the loop works **unchanged**. That is why polymorphism makes programs extensible.

### What does NOT count as overloading

- Changing **only the return type** is not allowed: `int add(int a, int b)` and `double add(int a, int b)` clash, because the compiler decides using the call's **arguments**, and the return type is not part of the call.
- Changing **only parameter names** is not overloading.
- The compiler picks the version at **compile time** using the **declared types** of the arguments. Constructors can be overloaded the same way.

### Rules of overriding

| Rule | Detail |
|---|---|
| Same name, same parameters | The signature must match exactly (otherwise it is overloading) |
| Return type | Same, or a **subtype** of the parent's (**covariant return**) |
| Access level | Must be the **same or wider** (a `public` method cannot be overridden as `private`) |
| Needs inheritance (IS-A) | Overriding happens between a parent and its child |
| **Cannot override** | `final` methods; `static` methods (they are **hidden**, not overridden); `private` methods (not visible to the child) |
| `@Override` | Optional but **strongly recommended**: the compiler errors if you did not truly override something |

### Overloading vs overriding (extra rows)

| | Overloading | Overriding |
|---|---|---|
| Where | Within one class (or parent and child) | Between parent and child |
| Return type | Can differ (but cannot be the **only** difference) | Same or covariant |
| Purpose | Convenience and readability | Specialised behaviour |

### Static vs dynamic binding: one demo, two mechanisms

*Binding* means connecting a method call to the code that will run.

| | Static binding (early) | Dynamic binding (late) |
|---|---|---|
| Happens at | Compile time | Run time |
| Decided using | The **declared type** of the reference | The **actual object** (its real class) |
| Examples | Overloading (also `private`, `static`, `final` methods) | Overriding |

```java
class Animal { void sound() { System.out.println("Animal sound"); } }
class Dog extends Animal { @Override void sound() { System.out.println("Dog barks"); } }

public class BindingDemo {
    static void show(Animal a) { System.out.println("show(Animal) chosen"); }
    static void show(Dog d)    { System.out.println("show(Dog) chosen"); }

    public static void main(String[] args) {
        Animal a = new Dog();    // declared type Animal, actual object Dog
        show(a);                 // OVERLOADING -> compile time -> uses declared type Animal
        a.sound();               // OVERRIDING  -> run time     -> uses actual object Dog
    }
}
```

```
show(Animal) chosen
Dog barks
```

> **Exam one-liner:** *overloaded* methods are chosen by the **reference type at compile time**; *overridden* methods are chosen by the **object type at run time**.

---

## 6. `final` with objects

```java
final Dog d = new Dog();
```

This means the **reference `d` can never point at a different `Dog`**. It does **not** make the Dog's own fields unchangeable. That is why immutability needs more than `final` (section 4).

Also remember the three uses: a `final` **variable** is a constant (convention: `UPPER_SNAKE_CASE`), a `final` **method** cannot be overridden, and a `final` **class** cannot be inherited (`String` is `final`).

---

## Quick revision

- Encapsulation: `private` fields + public methods; validate in setters **and** in the constructor.
- Boolean getter is `isActive()`; skip the setter when a field should never change.
- Top-level classes are only `public` or default.
- **Immutable** = `final` class + `private final` fields + set in the constructor + no setters + **defensive copies** of mutable fields.
- `final` on a reference does **not** freeze the object it points to.
- Overriding: same signature, same or covariant return, same or wider access; `final`, `static` and `private` methods cannot be overridden.
- Overloading is chosen by the **declared type at compile time**; overriding by the **actual object at run time**.
