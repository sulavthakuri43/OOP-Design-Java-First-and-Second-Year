# Week 6 (Part B): Exception Handling

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [What is an exception?](#1-what-is-an-exception)
2. [Exception vs error](#2-exception-vs-error)
3. [Exception class hierarchy](#3-java-exception-class-hierarchy)
4. [Checked exceptions](#4-checked-exceptions)
5. [Unchecked exceptions](#5-unchecked-exceptions-runtime-exceptions)
6. [The `throws` keyword](#6-the-throws-keyword)
7. [Custom exceptions](#7-custom-exceptions-user-defined)
8. [`throw` vs `throws`](#8-throw-vs-throws)
9. [Complete try-catch-finally](#9-complete-try-catch-finally-structure)
10. [Quick revision](#quick-revision)

---

## 1. What is an exception?

An **exception** is an unexpected, unwanted event that happens **during the execution** of a program and disturbs its normal flow.

Analogy: you are driving normally (program running) and a cow suddenly crosses the road (unexpected event). If you do not handle it, you crash (the program terminates). If you handle it (swerve around it), you continue your journey.

### What is exception handling?

Exception handling means providing an **alternative way to continue** the rest of the program normally when an exception occurs.

- The main (risky) code goes in a **`try`** block.
- The backup code goes in a **`catch`** block.

```java
try {
    // risky code that might throw an exception
} catch (ExceptionType e) {
    // what to do if that exception happens
}
```

---

## 2. Exception vs error

| Exception | Error |
|---|---|
| Caused by **your program** or its input | Caused by the **system / environment** (the JVM) |
| **Recoverable**: you can handle it | Serious problem; a program normally should **not** try to recover |
| Example: `FileNotFoundException` (file missing, so use a local file instead) | Example: `OutOfMemoryError` (system ran out of memory) |
| The programmer is responsible | The system / server administrator is usually responsible |

---

## 3. Java exception class hierarchy

All exceptions and errors in Java come from one root class: **`Throwable`**. This is why you can only `throw` and `catch` objects that are instances of `Throwable` or its subclasses.

```mermaid
flowchart TD
    T[Throwable] --> E[Exception]
    T --> ER[Error]
    E --> IO[IOException - checked]
    E --> SQL[SQLException - checked]
    E --> RT[RuntimeException - unchecked]
    IO --> FNF[FileNotFoundException]
    RT --> AE[ArithmeticException]
    RT --> NPE[NullPointerException]
    RT --> IME[InputMismatchException]
    RT --> IOOB[IndexOutOfBoundsException]
    RT --> CCE[ClassCastException]
    IOOB --> AIOOB[ArrayIndexOutOfBoundsException]
    ER --> OOM[OutOfMemoryError]
    ER --> SO[StackOverflowError]
```

Text version:

```
Throwable
├── Exception            <- things your program can handle
│   ├── IOException              (checked)
│   │   └── FileNotFoundException
│   ├── SQLException             (checked)
│   └── RuntimeException         (unchecked)
│       ├── ArithmeticException
│       ├── NullPointerException
│       ├── InputMismatchException
│       └── IndexOutOfBoundsException
│           └── ArrayIndexOutOfBoundsException
└── Error                <- serious system problems
    ├── OutOfMemoryError
    └── StackOverflowError
```

### Types of exceptions

| Category | Checked | Unchecked |
|---|---|---|
| **Built-in** examples | `ClassNotFoundException`, `InterruptedException`, `IOException`, `InstantiationException`, `SQLException`, `FileNotFoundException` | `ArithmeticException`, `ClassCastException`, `NullPointerException`, `ArrayIndexOutOfBoundsException`, `ArrayStoreException`, `IllegalThreadStateException` |
| **User-defined** | Extend `Exception` | Extend `RuntimeException` |

---

## 4. Checked exceptions

**Checked exceptions** are checked by the **compiler** while compiling. If you do not handle them, your code **will not compile**.

- They are predictable problems: the compiler knows they might happen.
- You must handle them with **`try-catch`** OR declare them with **`throws`**.

```java
// Reading a file: FileNotFoundException is a checked exception
try {
    FileReader file = new FileReader("data.txt");   // might throw an exception
} catch (FileNotFoundException e) {
    System.out.println("File not found! Using default data.");
}
```

Analogy: your teacher says "You MUST bring your ID card tomorrow or you will not enter the exam." The compiler is like the teacher: it forces you to handle the situation in advance.

---

## 5. Unchecked exceptions (runtime exceptions)

**Unchecked exceptions** are **not** checked by the compiler. They appear only when the program is actually **running**.

- They usually come from **programming mistakes** (bugs).
- The compiler does not warn you, so you only see them when running.

The three most common ones:

### 5.1 `ArithmeticException`

A mathematical error, such as **integer** division by zero.

```java
int result = 10 / 0;    // ArithmeticException: / by zero
```

```java
try {
    int result = 10 / 0;
} catch (ArithmeticException e) {
    System.out.println("Cannot divide by zero!");
}
```

> Only **integer** division by zero throws this. `10.0 / 0` gives `Infinity` instead.

### 5.2 `InputMismatchException`

The user gives the wrong type of input.

```java
Scanner sc = new Scanner(System.in);
int num = sc.nextInt();    // user types "hello" instead of a number
// InputMismatchException: expected int, got String
```

```java
try {
    int num = sc.nextInt();
} catch (InputMismatchException e) {
    System.out.println("Please enter a valid number!");
    sc.next();             // clear the bad input so the next read works
}
```

### 5.3 `NullPointerException`

You try to use an object that is `null` (points to nothing).

```java
Student student = null;     // student points to NOTHING
student.getName();          // NullPointerException: nothing to call getName() on
```

```java
try {
    student.getName();
} catch (NullPointerException e) {
    System.out.println("Student object is null!");
}
```

Analogy: calling a phone number that does not exist. There is nobody there to pick up.

> In real code it is usually better to **check for null** (`if (student != null)`) than to catch a `NullPointerException`.

### Checked vs unchecked: quick rule

```
RuntimeException and its children = Unchecked
Error and its children            = Unchecked
Everything else (under Exception) = Checked
```

| | Checked | Unchecked |
|---|---|---|
| Checked by | Compiler | Not checked at compile time |
| Must handle or declare? | **Yes** | No (optional) |
| Usually caused by | Outside conditions (files, network, database) | Programming bugs |

---

## 6. The `throws` keyword

`throws` is used in a **method signature** to pass the responsibility of handling an exception to the method that **called** this method.

```java
void readFile() throws FileNotFoundException {
    FileReader file = new FileReader("data.txt");
    // if an exception occurs, it is passed to whoever calls readFile()
}
```

- `throws` does **not** handle the exception. It only passes it on.
- `try-catch` is recommended because it actually **handles** the problem.

Analogy: `throws` = "I do not want to deal with this problem, you handle it!" while `try-catch` = dealing with the problem yourself.

---

## 7. Custom exceptions (user-defined)

Sometimes Java's built-in exceptions do not fit your situation. For example, if someone enters `age = -5`, there is no built-in `AgeException`, so you create your own.

### Steps

**Step 1.** Create a class whose name ends with `Exception`.

**Step 2.** Apply inheritance: extend `RuntimeException` (unchecked) or `Exception` (checked).

**Step 3.** Add a constructor and call `super("Your message")`.

```java
class AgeException extends RuntimeException {
    AgeException() {
        super("Age cannot be less than 0");
    }
}
```

**Step 4.** `throw` your exception when the condition is wrong.

```java
void setAge(int age) {
    if (age < 0) {
        throw new AgeException();    // manually throw the custom exception
    }
    this.age = age;
}
```

**Step 5.** Wrap the call in `try-catch` when using it.

```java
try {
    setAge(-5);
} catch (AgeException e) {
    System.out.println(e.getMessage());    // prints: Age cannot be less than 0
}
```

> If your custom exception extends `Exception` (checked), the method that throws it must declare `throws AgeException`, and callers must handle it.

---

## 8. `throw` vs `throws`

A very common confusion. Know the difference.

| | `throw` | `throws` |
|---|---|---|
| Meaning | **Actually throws** an exception object | **Declares** that the method might throw an exception |
| Where | Inside a method body | In the method signature |
| Example | `throw new X();` | `void method() throws X` |
| Memory hook | "I am throwing this exception RIGHT NOW" | "This method MIGHT throw, you deal with it" |

---

## 9. Complete try-catch-finally structure

```java
try {
    // Step 1: put risky code here
    int result = 10 / 0;
    System.out.println("This won't print if an exception occurs above");

} catch (ArithmeticException e) {
    // Step 2: what to do when that specific exception happens
    System.out.println("Error: " + e.getMessage());

} finally {
    // Step 3 (optional): ALWAYS runs, exception or not
    System.out.println("This always executes");
}
```

Output:

```
Error: / by zero
This always executes
```

- The **`finally`** block always runs, whether or not an exception occurred. It is used for cleanup such as closing files or database connections.
- You can write **several `catch` blocks** for one `try`. Put the **more specific** exception first and the more general one (like `Exception`) last.
- Once an exception is thrown, the rest of the `try` block is skipped.

---

## Quick revision

- Exception = unwanted event during execution; handle it with `try-catch`.
- `Throwable` is the root; it has two children: `Exception` (handle it) and `Error` (serious, usually do not handle).
- **Checked** = compiler forces you to handle or declare (`IOException`, `SQLException`, `FileNotFoundException`).
- **Unchecked** = `RuntimeException` and `Error` families (`ArithmeticException`, `NullPointerException`, `InputMismatchException`).
- `throws` passes the problem to the caller; `try-catch` actually handles it.
- Custom exception: a class ending in `Exception` that extends `Exception` or `RuntimeException` and calls `super("message")`.
- `throw` = do it now; `throws` = might happen.
- `finally` always runs (cleanup).
