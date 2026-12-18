# Week 1: Java Refresher Extras, `toString()`, Software Quality and the SDLC

> Level 5, Semester 3: Object Oriented Design & Programming

This week re-grounds you in Java, then widens the lens: writing code is only one step in building software, so you also learn what **quality** means and how projects are organised (the **SDLC**).

> **Already covered in Level 4, so not repeated here:** what objects and classes are, the Java architecture (JDK / JRE / JVM, bytecode), data types, operators list, naming conventions, error types, comments and constructors (default, no-arg, parameterized, overloading).
> See [`week-01`](../level4/week-01-intro-to-oop-and-java.md), [`week-03b`](../level4/week-03b-classes-objects-methods.md) and [`week-04`](../level4/week-04-constructors-encapsulation.md) in the Level 4 notes.

## Contents

1. [Refresher extras](#1-refresher-extras-not-in-level-4)
2. [The `toString()` method](#2-the-tostring-method)
3. [Software quality](#3-software-quality)
4. [Software Quality Assurance (SQA)](#4-software-quality-assurance-sqa)
5. [The SDLC](#5-the-software-development-life-cycle-sdlc)
6. [Quick revision](#quick-revision)

---

## 1. Refresher extras (not in Level 4)

### 1.1 Reference vs object

A variable of a class type (`Dog`, `String`, `Student`) **never contains the object**. It holds a **reference** (like a remote control) to an object on the heap.

```java
Dog maltese = new Dog();   // new builds the object; maltese holds its address
Dog sameDog = maltese;     // two variables, ONE object
```

This single fact explains later behaviour:

- two variables can point to the **same** object,
- `==` compares **references**, not contents (use `.equals()` for text),
- a parent-type reference can point to a child object (**upcasting**, Week 3).

### 1.2 Three kinds of variables

| Kind | Declared | Lives | Default value? |
|---|---|---|---|
| **Local** | inside a method | until the method ends | **No**: you must assign it before use |
| **Instance (field)** | in the class, outside methods | as long as its object exists | Yes: `0`, `0.0`, `false`, `null` |
| **Static (class variable)** | in the class with `static` | the whole program; one shared copy | Yes |

### 1.3 Widening and narrowing

- **Widening** (small → big, `int` → `double`) is **automatic** and safe.
- **Narrowing** (big → small) must be an **explicit cast** because information can be lost.

```java
int whole = (int) 9.99;   // narrowing: decimals are cut off -> 9
double wide = 7;          // widening: automatic -> 7.0
```

Objects follow the same rule: automatic going up (upcasting), explicit going down (downcasting). See Week 3.

### 1.4 Classic operator traps

- `=` assigns, `==` compares. `if (x = 5)` is a bug.
- `/` on two `int`s is **integer division**: `7 / 2` is `3`; `7 / 2.0` is `3.5`.
- Prefix vs postfix: `int b = a++;` gives `b` the **old** value, then increments; `int c = ++a;` increments **first**.
- For objects such as `String`, `==` compares references. Use `.equals()` to compare content.
- `&&` and `||` are **short-circuit** (the right side is skipped if the left already decides). `&` and `|` always evaluate both sides.
- Precedence: `2 + 3 * 4` is `14`; brackets override: `(2 + 3) * 4` is `20`.

### 1.5 The `this` keyword

Inside an object, `this` means **the object I am currently working on**.

```java
Data(String name) {
    this.name = name;     // this.name = the field; name = the parameter
}
```

Without `this`, `name = name;` just assigns the parameter to itself and the field stays unset (a classic logical error). `this(...)` also calls **another constructor of the same class**.

---

## 2. The `toString()` method

Every class automatically inherits from `java.lang.Object` (inheritance is covered next week). One inherited method is `toString()`, which converts an object to text. `System.out.println(obj)` and string concatenation call it for you.

By default it returns **class name + `@` + hash code in hexadecimal**, which is rarely useful:

```java
class Student {
    String name; int age;
    Student(String name, int age) { this.name = name; this.age = age; }
}

Student student = new Student("Harry", 20);
System.out.println(student);        // Student@15db9742   (the number differs per machine)
```

### Overriding `toString()`

Write your own version with the **same signature**. `@Override` makes the compiler check you really are overriding (it catches typos such as `tostring`).

```java
class Student {
    String name; int age;
    Student(String name, int age) { this.name = name; this.age = age; }

    @Override
    public String toString() {
        return "Person(name='" + name + "', age=" + age + ")";
    }
}

System.out.println(new Student("Harry", 20));   // Person(name='Harry', age=20)
```

This is your first taste of **overriding**: replacing an inherited method with your own version. Weeks 2 and 3 build on it.

---

## 3. Software quality

> **Software quality** is the capability of a software product to meet its **functional and non-functional requirements**, ensuring stakeholder satisfaction and error-free operation.

- **Functional requirements**: what the system must **do** ("a student can submit coursework").
- **Non-functional requirements**: how **well** it must do it (fast, secure, easy to use, always available).
- **Stakeholders**: everyone with an interest (users, clients, developers, managers).

### Three key aspects

| Aspect | Question |
|---|---|
| **Correctness** | Does the software work as expected? |
| **Efficiency** | How well does it perform under constraints (time, memory, load)? |
| **Maintainability** | Can it be updated and extended easily? |

### Why quality matters

| Impact of poor quality | Benefits of high quality |
|---|---|
| Higher maintenance costs | Reliable and robust systems |
| More failures and downtime | Easier debugging and modification |
| Poor user satisfaction, lost reputation | Scalability and adaptability |
| | Fewer bugs and less **technical debt** |

> **Technical debt:** cutting corners to ship faster is like borrowing money. It works now, but you pay interest every time someone struggles to understand or change the messy code.

### Ten quality attributes

| Attribute | Meaning | Everyday question |
|---|---|---|
| **Functionality** | Conforms to the defined requirements and specifications | Does the online shop actually let me pay? |
| **Performance** | How quickly it responds and computes under given conditions | Does the page load in under 2 seconds? |
| **Reliability** | Operates without failure under specified conditions for a period; stable and predictable | Can it run all week without crashing? |
| **Testability** | How easily it can be tested to find defects | Can I test one small method alone? |
| **Availability** | Ready and accessible whenever required; minimal downtime | Is the banking app up at 3 a.m.? |
| **Interoperability** | Interacts and exchanges information with other systems | Can my app share data with another company's app? |
| **Security** | Protects against unauthorised access and data breaches | Can a stranger read my account? |
| **Flexibility** | Adapts to changing requirements with minimal impact | Can we add a new payment method easily? |
| **Efficiency** | Optimal use of memory, CPU and storage | Does it run on a cheap phone without draining the battery? |
| **Usability** | Intuitive and user-friendly | Can a first-time user find "checkout"? |

> **Exam tip:** pair each attribute with a one-line example, and note that some attributes **trade off** (extra security checks can reduce performance and usability).

### Software quality in Java

**Clean code:** code is read far more often than it is written.

- **Naming:** descriptive names (`calculateInvoiceTotal()`, not `calc()`).
- **Formatting:** consistent indentation; let the IDE auto-format.
- **Consistency:** follow Java naming conventions.

```java
// Hard to read
double calc(double a, double b) { double r = a * (1 - b / 100); return r; }

// Self-explanatory
double calculatePriceAfterDiscount(double price, double discountPercent) {
    return price * (1 - discountPercent / 100);
}
```

**Reusability and modularity**

| Reusability | Modularity |
|---|---|
| Break functionality into reusable methods and classes so you never write the same code twice (for example a `FileUtils` utility class) | Divide code into independent modules to reduce dependencies and improve testability (for example packages like `com.example.services`) |

A **package** is a folder-like namespace that groups related classes (`com.example.services` maps to `com/example/services`). It prevents name clashes and gives you the default and `protected` access levels. Typical layout: `model` (the data), `services` (the logic), `utils` (helpers).

**Standards, tools and reviews**

| Practice | What it is | Benefit |
|---|---|---|
| **Static code analysis** | Tools that scan code without running it: **Checkstyle** (style) and **SonarQube** (quality, bugs, smells) | Enforces standards and finds bugs early |
| **Code reviews** | Peers read your code before it is merged (GitHub / GitLab pull or merge requests) | Catches bugs, enforces standards, spreads knowledge |

### Documentation

- **Self-documenting code:** code so clear and well organised that it needs few comments. Use meaningful names, small focused methods (one job each) and clear structure.
- **Javadoc:** structured comments starting with `/**` and using tags like `@param` and `@return`. The `javadoc` tool generates HTML documentation from them. Essential for public APIs and large teams.

```java
/**
 * Calculates the total amount after applying discount.
 *
 * @param price    The original price of the item.
 * @param discount The discount percentage to apply.
 * @return The total amount after discount.
 */
public static double calculateTotal(double price, double discount) {
    return price * (1 - discount / 100);
}
```

> **Good practice:** comment the **why**, not the **what**. `i++; // add one to i` is noise; `// retry once: the server sometimes drops the first request` is useful.

---

## 4. Software Quality Assurance (SQA)

> **SQA** is a set of activities designed to ensure software meets quality standards and is free from defects. It ensures software is developed according to predefined requirements, processes and standards.

**SQA vs testing:** testing looks at the **product** to find bugs after they exist. SQA looks at the **whole process** (planning, standards, reviews, records) to **prevent** bugs and prove the process was followed. Testing is one technique inside SQA.

### Advantages

Increases client confidence, saves money (defects found early are cheaper), boosts customer satisfaction, promotes productivity and efficiency, prevents unforeseen emergencies, reduces end-time client conflicts.

### Six SQA activities

| # | Activity | What it means |
|---|---|---|
| 1 | **Setting the checkpoint** | Regularly check progress, quality and performance at set intervals |
| 2 | **Measure change impact** | After fixing a defect, re-test to ensure it works and caused no new problems; use metrics |
| 3 | **Multiple testing strategy** | Use several kinds of testing so different defects are caught |
| 4 | **Maintaining records and reports** | Keep evidence of what was tested, found and fixed |
| 5 | **Managing good relations** | Good teamwork between developers and testers despite different roles |
| 6 | **SQA management plan** | Plan how SQA will be handled: strategies, processes, roles |

### SQA techniques

| Technique | Meaning |
|---|---|
| **Reviewing** | A team of stakeholders reviews requirements, design or development to find issues |
| **Auditing** | Inspecting work products and data to check standard processes were followed |
| **Functional testing** | Tests *what* the system does, not *how* (also called **black-box testing**) |
| **Standardisation** | All processes and outputs follow agreed standards |
| **Code inspection** | A formal code review led by a trained moderator with entry and exit rules |
| **Stress testing** | Tests performance under heavy load to find the system's limits |

**Standards bodies:** IEEE, ISO, ANSI, IEC, EIA, DOT.

**Disadvantages:** can be difficult to implement, time-consuming and costly. Judge the cost against the cost of shipping faulty software.

---

## 5. The Software Development Life Cycle (SDLC)

> The **SDLC** is a methodology to develop, maintain and replace information systems: a systematic, step-by-step process for developing any system. Its purpose is to ensure software meets quality standards, is delivered on time and fulfils the customer's requirements.

Think of it as the **map of a software project**. It stops teams from jumping straight into code and discovering too late that they built the wrong thing.

### Six phases (a cycle)

```mermaid
flowchart LR
    P1[1 Planning] --> P2[2 Requirement analysis] --> P3[3 Design] --> P4[4 Development] --> P5[5 Integration and test] --> P6[6 Maintenance]
    P6 -.new needs.-> P1
```

| Phase | What happens | Typical output |
|---|---|---|
| **1 Planning** | Develop the project plan; basis for acquiring resources | Project plan, budget, schedule |
| **2 Requirement analysis** | Analyse user needs; create detailed functional requirements | Requirements specification |
| **3 Design** | Turn requirements into a complete system design: *how* to deliver the functionality | Design documents, diagrams |
| **4 Development (implementation)** | Convert the design into a working system: set up environments, code, compile, refine | Working code |
| **5 Integration and test** | Show the system meets the requirements; done by QA staff and users | Test analysis reports |
| **6 Maintenance** | Operate and maintain the system in production: fix bugs, add features | Updates, patches |

> **What vs how:** *Analysis* answers "**what** must the system do?". *Design* answers "**how** will it do it?". Mixing them up is a common exam slip.

### Software development models

A **model** decides how the phases are arranged: one straight line, repeated slices, prototype loops or risk-driven loops. This module covers four.

#### Waterfall

A traditional, **sequential** approach: each phase finishes before the next begins, like water falling down steps. You cannot easily go back up.

```mermaid
flowchart TD
    A[Requirements] --> B[Design] --> C[Implementation] --> D[Verification] --> E[Maintenance]
```

- **Use for:** small projects with well-defined, static requirements; predictable outcomes (internal tools).
- **Challenge:** hard to adapt once a phase is finished. If a requirement was wrong, you find out at the end.

#### Incremental

Divides development into small **increments**. Each increment delivers part of the functionality and builds on the previous ones. Working software appears early and grows.

```mermaid
flowchart LR
    I1["Increment 1: core features"] --> R1[Release 1]
    I2["Increment 2: + more features"] --> R2[Release 2]
    I3["Increment 3: + more features"] --> R3[Release 3]
    R1 --> I2
    R2 --> I3
```

Each increment goes through specify, develop, validate.

- **Use for:** early delivery (an **MVP**, a Minimum Viable Product); evolving requirements such as web apps.
- **Challenge:** integrating new increments with existing components can get complex.

#### Prototype

Build a **prototype** (a working mock-up) first, show it to users, collect feedback and refine the requirements before building the real software. The loop repeats until the customer is satisfied.

```mermaid
flowchart LR
    A[Initial requirements] --> B[Quick design] --> C[Build prototype] --> D{Customer satisfied?}
    D -- no, refine --> B
    D -- yes --> E[Develop the real system] --> F[Test] --> G[Maintain]
```

- **Use for:** unclear requirements (research-style projects); user-centric apps (UI/UX heavy).
- **Challenge:** users may mistake the prototype for the finished product and expect unrealistic things.

#### Spiral

Combines **iterative** development with systematic **risk management**. Work proceeds in loops; each loop passes through four steps, and cost and time grow with each loop.

1. **Planning**: set objectives, scope, alternatives
2. **Risk analysis**: identify and reduce risks (prototype if unsure)
3. **Engineering**: design, code and test the next version
4. **Evaluation**: customer reviews; plan the next loop

- **Use for:** large, high-risk projects (banking, aerospace); complex projects with changing or unclear requirements.
- **Challenge:** expensive, and needs skilled people for detailed risk analysis.

### Choosing a model

| | Waterfall | Incremental | Prototype | Spiral |
|---|---|---|---|---|
| **Structure** | One straight pass | Repeated small builds | Build, show, refine loop | Risk-driven loops |
| **Handles changing requirements?** | Poorly | Well | Very well | Well |
| **Early working software?** | No | Yes | Mock-up only | Yes |
| **Best for** | Small, stable, predictable | MVPs, web apps | Unclear needs, UI/UX | Large, high-risk systems |
| **Main challenge** | Hard to change after a phase | Integration gets complex | Prototype mistaken for product | Costly; needs risk experts |

---

## Quick revision

- A reference variable holds an **address**, not the object; `==` compares references, `.equals()` compares content.
- Local variables have **no default value**; fields and statics do.
- Widening is automatic; narrowing needs a cast (objects: up = automatic, down = explicit).
- `toString()`: override it to print useful object text.
- Quality = **correctness, efficiency, maintainability** plus ten attributes.
- Clean code, reusability, modularity, static analysis, code review, Javadoc.
- **SQA** prevents defects in the **process**; **testing** finds defects in the **product**.
- SDLC phases: planning → analysis (**what**) → design (**how**) → development → integration and test → maintenance.
- Models: **waterfall** (sequential), **incremental** (slices), **prototype** (mock-up loop), **spiral** (risk loops).
