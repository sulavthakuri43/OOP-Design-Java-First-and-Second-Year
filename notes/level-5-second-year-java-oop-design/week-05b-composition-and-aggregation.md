# Week 5 (Part B): Composition and Aggregation

> Level 5, Semester 3: Object Oriented Design & Programming

Both are **HAS-A** relationships. Week 2 introduced HAS-A as the alternative to inheritance (IS-A): see [`week-02`](week-02-inheritance-and-abstraction.md). This note goes deeper and, most importantly, teaches you to tell the two apart. The SOLID principles are in [`week-05a`](week-05a-solid-principles.md).

## Contents

1. [HAS-A relationships](#1-has-a-relationships)
2. [Composition](#2-composition)
3. [Why favour composition over inheritance](#3-why-favour-composition-over-inheritance)
4. [Composition in code: SmartKitchen](#4-composition-in-code-smartkitchen)
5. [Aggregation](#5-aggregation)
6. [Aggregation in code: MusicPlayer](#6-aggregation-in-code-musicplayer)
7. [Composition vs aggregation](#7-composition-vs-aggregation)
8. [Task 6: classify the pairs](#8-task-6-classify-the-pairs)
9. [Connecting the dots with SOLID](#9-connecting-the-dots-with-solid)
10. [Week 5 summary](#10-week-5-summary)
11. [Quick revision](#quick-revision)

---

## 1. HAS-A relationships

| IS-A (inheritance) | HAS-A (composition / aggregation) |
|---|---|
| `class Dog extends Animal` | `class Car { Engine engine; }` |
| A Dog **is** an Animal | A Car **has** an Engine |

In a HAS-A relationship, one class contains an object of another class as a **member variable (field)**. There are two flavours, and the difference is about **who owns the part** and **what happens to the part when the whole is destroyed**.

```mermaid
classDiagram
    class House
    class Kitchen
    class Playlist
    class Song
    House "1" *-- "1" Kitchen : composition (filled diamond)
    Playlist "1" o-- "*" Song : aggregation (hollow diamond)
```

In UML diagrams a **filled diamond** marks composition (strong ownership) and a **hollow diamond** marks aggregation (weak, shared).

### The two types at a glance

Depending on **how tightly the two objects are bound together**, a HAS-A relationship is divided into two forms. Both are special kinds of **association** (one class knowing about or using another); aggregation is the **weak** kind and composition is the **strong** kind.

| | **Aggregation (weak association)** | **Composition (strong association)** |
|---|---|---|
| **Existence** | **Both objects can exist independently.** If the container is destroyed, the contained object still survives | The child **cannot exist meaningfully** without the parent. Their lifecycles are **tightly linked** |
| **Example** | A **Department** has **Students**. If the department closes, the students still exist | A **House** has **Rooms**. If you demolish the house, the rooms cease to exist |
| **In code** | The child object is usually **created outside** the parent class and **passed in** (via a constructor or a setter) | The child object is **instantiated directly inside** the parent class (like `new Engine()` inside `Car`) |

```java
import java.util.ArrayList;
import java.util.List;

// AGGREGATION: a Department HAS Students (they are created outside and passed in)
class Student {
    String name;
    Student(String name) { this.name = name; }
}

class Department {
    private List<Student> students = new ArrayList<>();
    void enrol(Student s) { students.add(s); }          // arrives from outside (setter-style)
}

Student asha = new Student("Asha");                      // exists on its own
Department cs = new Department();
cs.enrol(asha);
cs = null;                                               // department closes...
System.out.println(asha.name + " still exists");         // ...the student survives

// COMPOSITION: a House HAS Rooms (they are created inside and die with the house)
class Room {
    String type;
    Room(String type) { this.type = type; }
}

class House {
    private final List<Room> rooms = new ArrayList<>();
    House() {
        rooms.add(new Room("Kitchen"));                  // new inside the owner
        rooms.add(new Room("Bedroom"));
    }
}

// The classic one-liner: Car OWNS its Engine
class Engine { }
class Car {
    private Engine engine = new Engine();                // new Engine() inside Car
}
```

> **Why "weak" and "strong"?** In aggregation the link between the two objects is **loose**: either one makes sense without the other, so the connection can be changed or removed easily. In composition the link is **tight**: take the part away from its whole and it loses its purpose (a room without a house). That is the same ownership idea from sections 2 and 5, just described by the strength of the bond.

---

## 2. Composition

> **Composition** shows that one class **has another class inside it**: the main class contains an object of another class as a field, and **owns** it. It is a strong **"owns-a"** relationship.

- **Builds complex functionality:** instead of inheriting every feature of a parent, the main class is **built by combining different objects**.
- **More flexible than inheritance:** you can swap or replace a component without affecting the whole system.
- **Lifecycle:** the part is created **by** the whole and **dies with** it. If the parent is destroyed, the part is destroyed too.

Analogy: a **House** and its **Kitchen**. Demolish the house and that kitchen is gone with it.

---

## 3. Why favour composition over inheritance

There is a famous rule in programming: **"Favour composition over inheritance."**

| Reason | Explanation |
|---|---|
| **Flexibility (loose coupling)** | With inheritance, changing the parent class can **break the child class**. With composition the classes are separate, so you can swap one component for another (like changing a flat tyre on a car) without breaking the whole program |
| **Bypassing Java's limits** | Java does not support multiple inheritance (a class cannot have two parents), but a class can have **unlimited composed objects**: 5, 10, 20 parts |
| **Better testing** | It is easier to test small independent components (just the `Engine`) than a huge hierarchy of inherited classes |
| **Code reusability** | Write `Engine` once and reuse it in a `Car`, a `Truck` and a `Boat` without forcing them to be related by inheritance |

> **When inheritance is still right:** when the **IS-A** test genuinely passes (a `Dog` is an `Animal`) and the child honours everything its parent promises (LSP, from Part A). If the sentence "X **has** a Y" is more natural than "X **is** a Y", use composition.

---

## 4. Composition in code: SmartKitchen

**Scenario:** a `SmartKitchen` that **has a** `Kitchen` and **has a** `SecuritySystem`.

Three steps:

1. Create the **independent classes** (the parts).
2. Create the **main class**.
3. Declare the parts as **`private` fields** inside the main class (and create them there).

**Step A: the parts**

```java
// Component 1
class Kitchen {
    public void cookFood() {
        System.out.println("The stove is on. Cooking dinner...");
    }
}

// Component 2
class SecuritySystem {
    public void activate() {
        System.out.println("Alarm armed. Sensors are active.");
    }
}
```

**Steps B and C: the main class owns the parts**

```java
public class SmartKitchen {
    // 1. Declare the objects as fields (the "Has-A" relationship)
    private Kitchen myKitchen;
    private SecuritySystem myAlarm;

    // 2. Initialise them in the constructor
    public SmartKitchen() {
        this.myKitchen = new Kitchen();
        this.myAlarm = new SecuritySystem();
    }

    // 3. Create methods that use these objects
    public void eveningRoutine() {
        System.out.println("Starting evening routine:");
        // Delegate the work to the composed objects
        myKitchen.cookFood();
        myAlarm.activate();
    }

    // Main method to run the program
    public static void main(String[] args) {
        SmartKitchen house = new SmartKitchen();
        house.eveningRoutine();
    }
}
```

**Output:**

```
Starting evening routine:
The stove is on. Cooking dinner...
Alarm armed. Sensors are active.
```

Things to notice:

- The **`new` keyword is inside the owner's constructor**: `SmartKitchen` creates its own parts.
- The parts are `private`: encapsulation still applies.
- `SmartKitchen` **delegates** work to its parts instead of doing it all itself. That also keeps each class to one job (SRP).
- Nobody outside can get hold of `myKitchen`. When the `SmartKitchen` object becomes unreachable, its `Kitchen` and `SecuritySystem` do too.

### A second composition example: Car and Engine

The shortest possible composition: **a car owns its engine.** (This and the Teacher example below are separate programs, each with its own `Main`.)

```java
class Engine {
    public void start() {
        System.out.println("Engine started");
    }
}

class Car {
    private final Engine engine;            // Step 2: the Car contains an Engine

    public Car() {
        engine = new Engine();              // Step 3: the Car creates its OWN Engine
    }

    public void startCar() {
        engine.start();                     // delegate to the part
        System.out.println("Car started");
    }
}

public class Main {
    public static void main(String[] args) {
        Car car = new Car();
        car.startCar();
    }
}
```

**Output:**

```
Engine started
Car started
```

| Step | What happens | Code |
|---|---|---|
| 1 | Create the `Engine` class | `class Engine { ... }` |
| 2 | The `Car` class **contains** an `Engine` object | `private final Engine engine;` |
| 3 | The `Car` **creates its own** `Engine` | `engine = new Engine();` |

This is composition because the **`Car` controls the creation of its `Engine`**.

> **Key point:** the engine is **owned by the car and is not shared** with other cars. Two details enforce that: the field is `private` (nobody outside can reach the engine) and `final` (the car can never swap in a different one, so the engine's life is tied to the car's).

---

## 5. Aggregation

> **Aggregation** is a HAS-A relationship with a clear difference between the container (the **whole**) and the contained (the **part**). It is a **non-owning "whole-part"** relationship: the whole **uses** the part but does not own it, so the part **can continue to exist** even if the whole is gone.

- **Loose connection:** the objects are independent. The lifetime of the contained object does **not** depend on the container, which makes aggregation a **weaker** form of association.
- **Promotes reuse across classes:** because aggregated objects are created **externally**, they can be **shared** by several classes.

Analogy: a **Playlist** and its **Songs**. Delete the playlist and every song still exists.

### Why choose aggregation over composition?

| Reason | Explanation |
|---|---|
| **Independence (lifecycle)** | In composition, if the parent dies, the child dies. In aggregation the objects remain alive. Useful when **data must be shared** across parts of an application |
| **Reusability** | Write a `Player` class once and pass the **same** player object into a `ClubTeam` and later into a `NationalTeam`, without recreating the data |
| **Flexibility** | Relationships can be **dynamic**: a `Car` has a `Driver`, and you can swap the driver for another without changing the car's structure |
| **Testing** | Objects are created externally and passed in, so you can pass **mock** objects into the main class for testing |

Three steps:

1. Create the **independent classes** (the parts).
2. Create the **main class**.
3. **Pass the parts in** through the constructor (or a method) instead of creating them inside.

---

## 6. Aggregation in code: MusicPlayer

**Scenario:** a `MusicPlayer` with `Song` objects and a `Playlist`.

**Step A: the independent part**

```java
package workshop;

public class Song {
    String title;

    public Song(String title) {
        this.title = title;
    }
}
```

**Step B: the container.** Notice there is **no `new Song()`** inside this class. It expects to receive songs that already exist.

```java
import java.util.ArrayList;
import java.util.List;

public class Playlist {
    private String name;
    // Aggregation: the Playlist holds references to Songs, but doesn't own them.
    private List<Song> songs;

    public Playlist(String name) {
        this.name = name;
        this.songs = new ArrayList<>();
    }

    // We add an EXISTING song object here
    public void addSong(Song song) {
        this.songs.add(song);
    }

    public void playAll() {
        System.out.println("Playing playlist: " + name);
        for (Song s : songs) {
            System.out.println("Now playing: " + s.title);
        }
    }
}
```

**Step C: the "proof of life"**

```java
public class MusicApp {
    public static void main(String[] args) {
        // 1. Create the resources INDEPENDENTLY
        Song hitSong = new Song("Flowers");
        Song classicSong = new Song("Home");

        // 2. Create the container
        Playlist gymMix = new Playlist("Gym Jams");

        // 3. Aggregate (pass the reference)
        gymMix.addSong(hitSong);
        gymMix.addSong(classicSong);
        gymMix.playAll();

        // --- THE AGGREGATION TEST ---
        // We destroy the Playlist
        gymMix = null;

        // Does the song still exist? Yes.
        System.out.println("Playlist is deleted, but the song exists: " + hitSong.title);
    }
}
```

**Output:**

```
Playing playlist: Gym Jams
Now playing: Flowers
Now playing: Home
Playlist is deleted, but the song exists: Flowers
```

**What `gymMix = null` really does:** it removes the **reference** to the playlist, making it eligible for garbage collection. The `Song` objects survive because `main` still holds its own references (`hitSong`, `classicSong`). That is aggregation: the songs were created **outside**, so they are not tied to the playlist's life.

### A second aggregation example: Teacher and Department

The shortest possible aggregation: **a department has a teacher.**

```java
class Teacher {
    String name;

    public Teacher(String name) {
        this.name = name;
    }

    public void display() {
        System.out.println("Teacher: " + name);
    }
}

class Department {
    private Teacher teacher;

    public Department(Teacher teacher) {   // the Teacher arrives from OUTSIDE
        this.teacher = teacher;            // only a reference is stored
    }

    public void showTeacher() {
        teacher.display();
    }
}

public class Main {
    public static void main(String[] args) {
        Teacher teacher = new Teacher("Ram");                  // Step 1: created independently
        Department department = new Department(teacher);      // Step 2: passed to the constructor
        department.showTeacher();
    }
}
```

**Output:**

```
Teacher: Ram
```

| Step | What happens | Code |
|---|---|---|
| 1 | Create the `Teacher` object **independently** | `Teacher teacher = new Teacher("Ram");` |
| 2 | **Pass** that object to the `Department` constructor | `new Department(teacher);` |
| 3 | The `Department` **stores a reference** to the existing `Teacher` | `this.teacher = teacher;` |

This is aggregation because the **teacher exists independently of the department**. Notice there is **no `new Teacher(...)` inside `Department`**.

> **Key point:** even if the `Department` object is removed, the `Teacher` object can still exist.

**Try it: sharing.** Because only a reference is stored, one teacher can belong to several departments, which a composed engine never could:

```java
Teacher ram = new Teacher("Ram");
Department cs = new Department(ram);
Department it = new Department(ram);     // the SAME teacher object in two departments
cs.showTeacher();                        // Teacher: Ram
it.showTeacher();                        // Teacher: Ram
cs = null;                               // remove one department...
ram.display();                           // Teacher: Ram  (...the teacher still exists)
```

---

## 7. Composition vs aggregation

It is easy to confuse them. The quick way to tell:

> Look at **where the `new` keyword lives**, and ask **what happens when the container object is destroyed**.

| Feature | Composition (strong "owns-a") | Aggregation (weak "uses-a") |
|---|---|---|
| **Where is the part created?** | **Inside** the main class using `new` | **Outside**, then passed in via the constructor or a setter |
| **Lifecycle** | Parent destroyed → part is destroyed | Parent destroyed → part **still survives** |
| **Everyday analogy** | A House and its Kitchen | A Playlist and its Song objects |
| **More examples** | House and Rooms, Car and Engine | Department and Teachers, Library and Books |
| **Strength of the bond** | **Strong** ownership | **Weak** ownership (a loose reference) |
| **One-line rule** | Owns the part (created inside) | Borrows the part (passed in from outside) |
| **UML symbol** | Filled diamond | Hollow diamond |

### The same relationship, written both ways

```java
// COMPOSITION: the Receipt is born and dies with the order
class OrderWithReceipt {
    // Created INSIDE the owner class
    private Receipt receipt = new Receipt();
}

// AGGREGATION: the Dishes survive deletion of the menu
class ComboMenu {
    private List<Dish> dishes;

    // Created OUTSIDE, passed in here
    public ComboMenu(List<Dish> dishes) {
        this.dishes = dishes;
    }
}
```

> **Remember:** composition means **strong ownership**; aggregation means **weak ownership**.

> **A useful refinement:** "created with `new` inside" is the usual **sign** of composition, but the real idea is **ownership**. If a class creates a part and then hands it out for others to keep, it is not really owning it. Decide by asking: *does this part make sense on its own, outside this whole?* The answer depends on how you **model** the problem.

---

## 8. Task 6: classify the pairs

> Classify each pair as composition or aggregation and briefly say why, based on the object lifecycle.

| Pair | Type | Reason (lifecycle) |
|---|---|---|
| **University and Student** | **Aggregation** | A student exists independently of the university: if the university closes, the student (the person and their record) still exists and can enrol elsewhere. Students are created elsewhere and **passed in / enrolled** |
| **Car and Engine** | **Composition** | The engine is normally created as part of the car and has no role without it. If the car is scrapped, that engine goes with it (the `Car` constructor does `new Engine()`) |
| **Library and Book** | **Aggregation** | Books exist independently: if the library closes, the books survive and can move to another library or be donated |
| **Invoice and LineItem** | **Composition** | A line item has no meaning outside its invoice: delete the invoice and its line items go too |

> **State your assumption.** Models differ: if your program treated an engine as a spare part that can be removed and installed in another car, `Car`–`Engine` would become aggregation. In an exam, **name the assumption** you used about lifecycle ("I assume the engine is created inside the car and is never shared").

---

## 9. Connecting the dots with SOLID

- **Aggregation by constructor is the same mechanism as dependency injection** (Part A, section 6). `new Notification(emailService)` and `new Playlist(...).addSong(song)` both receive objects from outside. DIP adds the extra rule: declare the received part as an **interface** (`NotificationService`), not a concrete class.
- **Composition supports SRP:** the `SmartKitchen` delegates to `Kitchen` and `SecuritySystem`, so each class keeps one job.
- **Composition supports LSP** by avoiding bad `extends`. Instead of `Penguin extends Bird` and then disabling `fly()`, give the class only the parts and abilities it really has.
- **Composition and aggregation fix inheritance's rigidity**: you swap a component (`SmsService` for `EmailService`) instead of editing a hierarchy (OCP).

---

## 10. Week 5 summary

| Concept | One-line rule | Code red flag |
|---|---|---|
| **S**: SRP | One class, one job (one reason to change) | A class doing unrelated tasks (calculation + database + printing) |
| **O**: OCP | Add new classes instead of editing old logic | Long `if-else` / `switch` chains checking types |
| **L**: LSP | Don't lie with `extends` | A subclass throwing `UnsupportedOperationException` |
| **I**: ISP | Small, focused interfaces over giant ones | Empty or fake `@Override` methods |
| **D**: DIP | Depend on interfaces, not concrete classes | `new SomeService()` hardcoded inside a class |
| **Composition** | Owns the part (created inside) | Parent dies → part dies too |
| **Aggregation** | Borrows the part (passed in from outside) | Parent dies → part survives |

> Remember the closing advice: SOLID and these patterns are **guidelines, not rigid laws**. Write simple code first, then refactor when requirements start repeating or changing.

---

## Quick revision

- **HAS-A** = a field holding another object; two kinds depending on how tightly they are bound: **composition** (strong association, owns) and **aggregation** (weak association, borrows).
- **Composition:** parts created **inside** with `new`; the part **cannot exist meaningfully** without the whole and **dies with** it; filled diamond. Examples: House and Rooms, `Car` with `new Engine()`, `SmartKitchen`.
- **Aggregation:** parts created **outside** and **passed in** (constructor or setter); both objects can exist independently, so the part **survives**; hollow diamond. Examples: Department and Students, Playlist and Song.
- Three steps for each: create the parts, create the main class, then declare them as private fields (composition) **or** pass them through the constructor (aggregation).
- "Favour composition over inheritance": looser coupling, unlimited parts, easier testing, reuse without a hierarchy.
- Quick test: **where does `new` live?** and **what happens when the container is destroyed?**
- **Remember:** composition = **strong** ownership, aggregation = **weak** ownership.
- Short examples: `Car` owns its `Engine` (composition); `Department` is given a `Teacher` (aggregation).
- Task 6: University–Student (aggregation), Car–Engine (composition), Library–Book (aggregation), Invoice–LineItem (composition). State your assumptions.
