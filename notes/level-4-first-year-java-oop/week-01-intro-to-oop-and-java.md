# Week 1: Introduction to OOP and Java

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Objects and classes](#1-objects-and-classes)
2. [Procedural vs object-oriented](#2-procedural-vs-object-oriented-programming)
3. [Introduction to Java](#3-introduction-to-java)
4. [How Java works](#4-how-java-works)
5. [Java architecture: JDK, JRE, JVM](#5-java-architecture-jdk--jre--jvm)
6. [Features of Java](#6-features-of-java)
7. [First Java program](#7-first-java-program)
8. [Variables and data types](#8-variables-and-data-types)
9. [User input with Scanner](#9-user-input-with-scanner)
10. [Naming conventions](#10-naming-conventions)
11. [Expressions, operators, comments](#11-expressions-operators-and-comments)
12. [Types of errors](#12-types-of-errors)
13. [Eclipse basics](#13-eclipse-basics)

---

## 1. Objects and classes

**Object**: a real-world thing with properties and behaviours. In code, an object bundles **data (attributes)** and **operations (methods)**.

> data + operations = object

**Class**: the blueprint that defines which variables and behaviours its objects will have. Objects are created from a class.

### Features of OOP

Modularity, code reusability, encapsulation, abstraction, ease of maintenance, flexibility and extensibility, real-world modelling, improved problem solving, security, code readability.

### Software evolution

Machine language (1s and 0s) → Assembly language → Procedural languages → Object-oriented languages

---

## 2. Procedural vs object-oriented programming

| Procedural | Object-oriented |
|---|---|
| Program is divided into **functions** | Program is divided into **classes and objects** |
| Focuses on *how* to do things | Focuses on the **data** |
| Weak modelling of real-world problems | Strong modelling of real-world problems |
| Hard to maintain when complex | Easier to maintain even when complex |
| Poor data security | Strong data security |
| Not easily extensible | Highly extensible |
| Lower productivity | Higher productivity |
| Little support for new data types | Supports new data types (classes) |
| Unit of programming: function | Unit of programming: class |
| Examples: C, Pascal, Fortran, BASIC | Examples: Java, C++, C# |

---

## 3. Introduction to Java

- Designed by **James Gosling** at **Sun Microsystems** (now owned by Oracle). Work began in the early 1990s and the first public release was in 1995.
- Originally intended for consumer electronics (TV remotes, set-top boxes), later became famous for **applets** (small programs inside web pages).
- Famous for **WORA: Write Once, Run Anywhere**. Write the code once and run it on Windows, Linux, macOS, etc.
- Influenced many languages, including Kotlin, C#, Scala and Groovy, so Java concepts transfer to them (and to Python).

### Key facts

- Widely used for Android apps, backend and enterprise software.
- **Automatic memory management** (garbage collection).
- Huge standard library.
- **Platform independent** and portable.
- **Object-oriented**: code is organised in classes. (Note: Java's primitive types such as `int` are not objects, so Java is not *purely* object-oriented.)
- Programs run on a **virtual machine** (the JVM), which is available for most operating systems.

---

## 4. How Java works

```mermaid
flowchart TD
    A["Source code (.java)"] --> B["Java compiler (javac)"]
    B --> C["Bytecode (.class)"]
    C --> D["JVM (Java Virtual Machine)"]
    D --> E["Machine code"]
    E --> F["Computer executes"]
```

**Why two steps?**

- Most languages compile straight to machine code, which is different for Windows, Linux and macOS.
- Java compiles to **bytecode**, which is platform neutral.
- The JVM on each machine converts bytecode into that machine's native code.
- This is how **WORA** is achieved.

### Bytecode can travel across a network

Bytecode can run locally or be downloaded over the internet (this is how applets worked). Either way it goes through the **Class Loader + Verifier** (safety check) first, then the class libraries, then the Interpreter/JIT, and finally the OS and hardware.

---

## 5. Java architecture: JDK ⊃ JRE ⊃ JVM

Three nested components: **JDK** (outer) contains **JRE**, which contains **JVM** (inner).

### 5.1 JVM (Java Virtual Machine)

Takes bytecode and converts it into native machine code for the device. This is what makes Java platform independent. Main parts:

**i. Class Loader**
- Runs first when you execute a program.
- Loads the `.class` file into memory and **verifies** it is safe and not corrupted (like a security guard).

**ii. Runtime memory areas**

| Area | Stores | Analogy |
|---|---|---|
| **Method Area** | Class names, method info, static variables | Library (reference info) |
| **Heap** | All objects created with `new` | Warehouse |
| **Stack** | Method calls and local variables | To-do list of what is running |
| **Native Stack** | Calls to non-Java (C/C++) code | Separate to-do list for foreign tasks |

**iii. Execution Engine**: actually runs the bytecode.
- **Interpreter**: reads and executes bytecode line by line. Simple but slow, because it re-reads the same lines every time (like reading a recipe from scratch each time you cook).
- **JIT (Just-In-Time) compiler**: finds code that runs repeatedly ("hot code") and compiles it to native machine code so it can be reused. This makes Java much faster (like memorising the recipe after cooking it 10 times).
- Interpreter + JIT together = smart and fast execution.

**iv. Garbage Collector**
- Automatically frees memory by removing unused objects from the heap.
- Works in two steps: **Mark** (find which objects are still in use) and **Sweep** (delete the abandoned ones).

> **Note:** the course material places the JIT compiler and Garbage Collector inside the Execution Engine (a simplified academic view). Most technical references describe the Execution Engine as **Interpreter + JIT compiler**, and treat the Garbage Collector as a separate JVM subsystem. Learn the course version for the exam, but know the technical view.

### 5.2 JRE (Java Runtime Environment) = JVM + libraries

- Wraps the JVM with ready-made class libraries (networking, file handling, data structures, etc.).
- You can **run** Java programs with the JRE, but you cannot **develop** (compile) them.
- Analogy: a microwave can heat food but cannot cook from scratch.

### 5.3 JDK (Java Development Kit) = JRE + development tools

The complete package to write, compile and run Java.

| Tool | Purpose |
|---|---|
| `javac` | Compiler: converts `.java` to `.class` |
| `java` | Launcher: runs your program |
| `jdb` | Debugger |
| `javadoc` | Generates documentation from your code |
| `jar` | Packages files into a single archive |

Analogy: a full kitchen.

---

## 6. Features of Java

| Feature | Meaning |
|---|---|
| **Simple** | Clean syntax. Removed complex features such as explicit pointers and operator overloading. Automatic garbage collection. |
| **Object-oriented** | Based on classes and objects: inheritance, polymorphism, abstraction, encapsulation. |
| **Dynamic** | Supports dynamic loading of classes. |
| **Secure** | No explicit pointers, and programs run inside the JVM sandbox. |
| **Robust** | Strong memory management, garbage collection, exception handling, type checking. |
| **Architecture-neutral** | No implementation-dependent features. |
| **Portable** | Bytecode can be carried to any platform. |
| **Distributed** | Supports distributed applications (RMI, EJB). |
| **High performance** | Bytecode is close to native code, so faster than traditional interpreted languages (thanks to the JIT). |
| **Multi-threaded** | Can run many threads in one program; threads share a common memory area. |
| **Platform independent** | Same program runs on many systems. |

### Java keywords (reserved words)

`abstract, assert, boolean, break, byte, case, catch, char, class, const, continue, default, do, double, else, enum, extends, final, finally, float, for, goto, if, implements, import, instanceof, int, interface, long, native, new, package, private, protected, public, return, short, static, strictfp, super, switch, synchronized, this, throw, throws, transient, try, void, volatile, while`

---

## 7. First Java program

```java
public class HelloPrinter {
    public static void main(String[] args) {
        System.out.println("Hello, World");
    }
}
```

**Line by line**

| Code | Meaning |
|---|---|
| `public class HelloPrinter` | Declares a class. Every Java program has at least one class. Name it after what the program does. |
| `public static void main(String[] args)` | The **main method**: where the program starts. |
| `System.out.println("Hello, World");` | Calls a library method that prints text. Statements end with a semicolon `;`. |

About `System.out.println`:
- It is code someone else wrote, available from the Java API.
- The dots separate the class, the object and the method.
- The parentheses hold the **arguments** you pass to the method.
- Double quotes mean the argument is a `String`.
- You can also print numbers or expressions: `System.out.println(3 + 4);`

### `print` vs `println`

- `println` prints and then moves to a **new line**.
- `print` prints and **stays on the same line**.

```java
System.out.print("00");
System.out.println(3 + 4);   // prints: 007
```

### Running the program

1. Save the code in a file named **`HelloPrinter.java`** (the file name must match the public class name).
2. Open a terminal in that folder.
3. Compile: `javac HelloPrinter.java`
4. Run: `java HelloPrinter`

---

## 8. Variables and data types

Java is **statically typed**: you tell the compiler the type and the name. Every variable has a **data type**, a **name (identifier)** and a **value**.

```java
int i = 100;
// int = data type, i = identifier, 100 = value
```

### Primitive data types

| Category | Type | Size | Notes |
|---|---|---|---|
| Boolean | `boolean` | 1 bit of information | `true` or `false` |
| Character | `char` | 16 bits | `0` to `65,535` (Unicode) |
| Integer | `byte` | 8 bits | -128 to 127 |
| Integer | `short` | 16 bits | -32,768 to 32,767 |
| Integer | `int` | 32 bits | -2,147,483,648 to 2,147,483,647 |
| Integer | `long` | 64 bits | very large whole numbers |
| Floating point | `float` | 32 bits (4 bytes) | decimal numbers, less precise |
| Floating point | `double` | 64 bits (8 bytes) | decimal numbers, more precise (default for decimals) |

> **Correction:** the course material says `float` is "4 bits" and `double` is "8 bits". They are 4 **bytes** (32 bits) and 8 **bytes** (64 bits). `double` is more precise than `float`, but it is still an approximation, not "exact".

### Non-primitive (reference) data types

Array, class, interface, `String`, enum.

### `char` vs `String`

| `char` | `String` |
|---|---|
| One character | Sequence of characters |
| **Single quotes**: `'r'`, `'1'` | **Double quotes**: `"sulav"`, `"123"` |

### `double` vs `float` literals

Decimal numbers are `double` by default (`12.5`). To make a `float`, add `f` at the end: `12.5f`.

---

## 9. User input with Scanner

`Scanner` is in the `java.util` package. Create a `Scanner` object and call its methods.

```java
import java.util.Scanner;

public class ScannerExample {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = in.nextLine();
        System.out.println("Name is: " + name);
        in.close();
    }
}
```

---

## 10. Naming conventions

| Convention | Used for | Examples |
|---|---|---|
| **lowerCamelCase** | variables, methods | `firstName`, `indexNumber` |
| **UpperCamelCase** | classes, interfaces, enums, records | `TomcatServer`, `WriteOperation` |
| **SCREAMING_SNAKE_CASE** | constants | `INTEREST_RATE`, `MINIMUM_SALARY` |
| **lower.dot.case** | packages | `java.net.http` |
| kebab-case | not recommended in Java | `landing-page.html` |

---

## 11. Expressions, operators and comments

**Expression**: a combination of variables, operators and method calls that evaluates to a **single value**. Keep expressions unambiguous, using parentheses where needed: `(x + y) / 100`.

**Operator groups:** arithmetic, assignment, comparison, logical.

- Logical AND: `&&`
- Logical OR: `||`
- Ternary operator: `condition ? valueIfTrue : valueIfFalse`
- Power: Java has no `^` for powers, so use `Math.pow(5, 3)` for 5³.

**Comments**

```java
// single-line comment

/*
   multi-line comment
*/
```

---

## 12. Types of errors

| Error | When it appears | Details |
|---|---|---|
| **Compile-time error** (syntax error) | While compiling | Spelling, capitalisation, punctuation, missing braces/parentheses. **No `.class` file is created.** Fix the first error listed, then compile again. |
| **Run-time error** | While the program runs | The program starts but may crash (for example dividing by zero). |
| **Logical error** | Program runs normally | The program gives the **wrong result** because of a mistake in the programmer's logic. Neither the compiler nor the JVM detects it. |

---

## 13. Eclipse basics

- `.java` file → compiled → `.class` file.
- Create a project: **File → New → Java Project**, then **New → Class**.
- A **package** is just a folder where source files are created (it can be named anything).
- A source file can contain only one `public` class, and the main class goes there.
- If you have several Java files, **select the file you want** before running, otherwise Eclipse re-runs the previously run file.

---

## Quick revision

- Object = data + behaviour; class = blueprint.
- `.java` → `javac` → `.class` (bytecode) → JVM → machine code.
- JDK ⊃ JRE ⊃ JVM.
- Heap = objects, Stack = method calls and local variables, Method Area = class info and statics.
- Interpreter runs line by line; JIT compiles hot code; Garbage Collector frees unused objects.
- Compile-time error = syntax; run-time error = crash; logical error = wrong output.
