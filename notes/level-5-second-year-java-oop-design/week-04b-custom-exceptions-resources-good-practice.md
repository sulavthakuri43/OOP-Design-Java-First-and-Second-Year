# Week 4 (Part B): Custom Exceptions, Resources and Good Practice

> Level 5, Semester 3: Object Oriented Design & Programming

> **Already covered in Level 4, so only summarised here:** the five steps of a custom exception (class name ending in `Exception`, extend `RuntimeException` or `Exception`, constructor with `super("message")`, `throw`, `try`-`catch`) and `try-with-resources` (syntax, rules, reverse-order closing).
> See [`week-06b`](../level4/week-06b-exception-handling.md) and [`week-10b`](../level4/week-10b-java-io-character-streams-and-modern-io.md) in the Level 4 notes.
> This note adds when to create your own exception, good design, checked custom exceptions, the order of `catch` and `finally` with resources, and the do's and don'ts.

## Contents

1. [Why create your own exception?](#1-why-create-your-own-exception)
2. [Custom exception: from crash to good design](#2-custom-exception-from-crash-to-good-design)
3. [Custom checked exceptions](#3-custom-checked-exceptions)
4. [try-with-resources: the order of things](#4-try-with-resources-the-order-of-things)
5. [Do's and don'ts of exception handling](#5-dos-and-donts-of-exception-handling)
6. [Common exceptions: quick reference](#6-common-exceptions-quick-reference)
7. [Quick revision](#quick-revision)

---

## 1. Why create your own exception?

| Question | Answer |
|---|---|
| **Why?** | To represent **application-specific** error conditions that Java's standard exceptions do not cover. Example: `AgeException` for "age is less than 0". |
| **How?** | Create a class that extends `Exception` (**checked**) or `RuntimeException` (**unchecked**). |
| **Best practice** | Provide constructors that **mirror the standard ones**, especially one taking a `String` message and one taking a `Throwable` cause. |

Before inventing one, ask: *"Do I need an exception type that is not already in the Java platform?"* If `IllegalArgumentException` says what you mean, use it. Create your own when the **name itself adds meaning** (`InsufficientFundsException` says more than `RuntimeException`) or when callers need to **catch that problem separately**.

---

## 2. Custom exception: from crash to good design

### Step by step (summary)

```java
// Steps 1-3: a class ending in "Exception", extending RuntimeException, with a message
public class AgeException extends RuntimeException {
    public AgeException() {
        super("Age cannot be less than 0");    // the message travels up and is stored in Throwable
    }
}
```

`super("...")` is constructor chaining from Week 2: the message is stored in `Throwable`, which is what `getMessage()` later returns. Because the parent is `RuntimeException`, it is **unchecked**.

**Step 4: Java never throws your exception on its own.** You must write `throw new AgeException();` where the invalid state is detected.

### Step 5: test it, and it crashes (as expected)

```java
int inputAge = -21;
if (inputAge < 0) {
    throw new AgeException();                  // we throw it ourselves
} else {
    student.setAge(inputAge);
}
System.out.println("Tada I am here cool!!");   // never executed: the application crashed
```

```
Exception in thread "main" AgeException: Age cannot be less than 0
	at AgeStep5.main(AgeStep5.java:18)
```

### Step 6: add `try` / `catch`

```java
if (inputAge < 0) {
    try {
        throw new AgeException();              // throw...
    } catch (Exception e) {                    // ...and catch (a parent type works)
        System.out.println("Please enter age > 0");
    }
}
System.out.println("Tada I am here cool!!");   // the program survives
```

### Better design

> **Watch out:** throwing an exception and catching it two lines later is a **teaching device**, not good design. In real code the method that **detects** the problem **throws**, and the **caller**, who knows what to do about it, **catches**. Better still, put the rule **inside the setter** so no caller can forget the check. That is encapsulation working with exceptions.

```java
class AgeException extends RuntimeException {
    public AgeException() { super("Age cannot be less than 0"); }
    public AgeException(String message) { super(message); }                          // best practice:
    public AgeException(String message, Throwable cause) { super(message, cause); }  // mirror the standard constructors
}

class Student {
    private int age;
    public int getAge() { return age; }
    public void setAge(int age) {
        if (age < 0) {
            throw new AgeException();           // the class guards its own data
        }
        this.age = age;
    }
}

Student student = new Student();
int[] attempts = {-21, 21};
for (int a : attempts) {
    try {
        student.setAge(a);
        System.out.println("Age accepted: " + student.getAge());
    } catch (AgeException e) {
        System.out.println("Rejected " + a + ": " + e.getMessage());
    }
}
```

```
Rejected -21: Age cannot be less than 0
Age accepted: 21
```

---

## 3. Custom checked exceptions

If you extend `Exception` instead, **every caller is forced to catch or declare it**. Choose this when the problem is one the caller can **reasonably recover** from.

```java
class InsufficientFundsException extends Exception {          // checked
    public InsufficientFundsException(String message) { super(message); }
}

class Account {
    private double balance;
    Account(double balance) { this.balance = balance; }

    void withdraw(double amount) throws InsufficientFundsException {      // must be declared
        if (amount > balance) {
            throw new InsufficientFundsException("Need " + (amount - balance) + " more");
        }
        balance -= amount;
    }
    double getBalance() { return balance; }
}

public class BankDemo {
    public static void main(String[] args) {
        Account acc = new Account(100);
        try {
            acc.withdraw(30);
            acc.withdraw(200);                                     // too much
        } catch (InsufficientFundsException e) {
            System.out.println("Declined: " + e.getMessage());
        }
        System.out.println("Balance: " + acc.getBalance());
    }
}
```

```
Declined: Need 130.0 more
Balance: 70.0
```

### Which one to extend?

| Custom exception extends... | `RuntimeException` (unchecked) | `Exception` (checked) |
|---|---|---|
| Callers must handle it? | No | **Yes** (`catch` or `throws`) |
| Use for | Programming errors and violated rules (bad argument, invalid state) | Recoverable conditions the caller should plan for |
| Example | `AgeException` | `InsufficientFundsException` |

---

## 4. try-with-resources: the order of things

A **resource** is anything that must be closed after use: files, network sockets, database connections, a `Scanner` on a file. Closing it in `finally` is verbose and easy to get wrong because `close()` can itself throw. The resource's class must implement `AutoCloseable`.

```java
// OLD AND VERBOSE (with finally)
Scanner scanner = null;
try {
    scanner = new Scanner(new File("test.txt"));
    while (scanner.hasNext()) System.out.println(scanner.nextLine());
} catch (FileNotFoundException e) {
    e.printStackTrace();
} finally {
    if (scanner != null) {
        scanner.close();            // you must remember to do this
    }
}

// NEW AND ELEGANT (try-with-resources)
try (Scanner scanner = new Scanner(new File("test.txt"))) {
    while (scanner.hasNext()) System.out.println(scanner.nextLine());
} catch (FileNotFoundException e) {
    e.printStackTrace();
}
// scanner is closed automatically here, even if an exception occurred
```

### The order: resources close, then `catch`, then `finally`

A tiny resource that announces itself shows the exact sequence:

```java
class Resource implements AutoCloseable {
    private final String name;
    Resource(String name) { this.name = name; System.out.println("open  " + name); }
    void use(boolean fail) {
        System.out.println("use   " + name);
        if (fail) throw new IllegalStateException("failure while using " + name);
    }
    @Override public void close() { System.out.println("close " + name); }
}

try (Resource a = new Resource("A"); Resource b = new Resource("B")) {
    a.use(false);
    b.use(true);                                    // throws
    System.out.println("not reached");
} catch (IllegalStateException e) {
    System.out.println("catch: " + e.getMessage());
} finally {
    System.out.println("finally runs last");
}
```

```
open  A
open  B
use   A
use   B
close B
close A
catch: failure while using B
finally runs last
```

Resources close in **reverse order** of creation, **before** any `catch` block runs, and `finally` runs **last**.

| | `try`-`finally` | try-with-resources |
|---|---|---|
| Who closes the resource? | You, by hand | Java, automatically |
| Risk of forgetting | High | None |
| Code length | Long, with a nested `try` inside `finally` | Short and readable |
| Requirement | None | Resource implements `AutoCloseable` |
| Closing order (several) | As you write it | Reverse of declaration |

---

## 5. Do's and don'ts of exception handling

| Rule | Bad | Good |
|---|---|---|
| **Be specific** in `catch` blocks | `catch (Exception e)` | `catch (FileNotFoundException e)`, `catch (SQLException e)` |
| **Never leave a `catch` block empty** | `catch (Exception e) { }` (silently ignored!) | At minimum log it: `log.error("Error occurred", e);` |
| **Don't use exceptions for normal control flow** | `try`-`catch` just to test whether a string is a number | Validate first (a check or a regular expression) |
| **Use exception chaining** | `throw new AppException("failed");` (original lost) | `throw new AppException("High-level error", originalException);` |

### Why these rules matter

- **Specific catches:** `catch (Exception e)` also swallows bugs you never meant to hide (such as a `NullPointerException`) and treats completely different failures the same way.
- **No empty catch:** the program "works" but silently does the wrong thing, and the failure surfaces much later, far from its cause. This is the hardest kind of bug to find.
- **No control-flow exceptions:** they are computationally **expensive** (building a stack trace is costly) and hide your intent. Exceptions are for exceptional circumstances.
- **Chaining:** the cause keeps the full stack trace so you can trace the bug back to its real origin.

```java
// BAD: uses an exception to answer a yes/no question
static boolean isNumberBad(String s) {
    try {
        Integer.parseInt(s);
        return true;
    } catch (NumberFormatException e) {
        return false;
    }
}

// GOOD: validate up front, no exception involved
static boolean isNumberGood(String s) {
    return s.matches("-?\\d+");
}

for (String s : new String[] {"42", "4x2", "-7"}) {
    System.out.println(s + "  bad=" + isNumberBad(s) + "  good=" + isNumberGood(s));
}
```

```
42  bad=true  good=true
4x2  bad=false  good=false
-7  bad=true  good=true
```

> **A fair contradiction:** the mobile-number input loop in Part A uses `try`-`catch` to validate input, yet "don't use exceptions for control flow" says never to. Both are right in context: the loop is a teaching example of the syntax, and `Long.parseLong` has no non-throwing version. In real programs, **check first** (`scanner.hasNextLong()`, or a regular expression) and keep `catch` for failures you **cannot predict**.

### Extra good habits

- **Throw early, catch late:** detect and throw the problem where it is found; catch it at the level that can do something useful about it.
- **Do not catch `Throwable` or `Error`** in ordinary code. You would hide `OutOfMemoryError` and other fatal conditions.
- Put a **helpful message** in every exception you create ("Age cannot be less than 0", not "error").
- **Clean up** in `finally` or with try-with-resources. Never rely on the happy path to close things.
- **Never print and rethrow** the same exception at every level. Log it once, at the place that finally handles it.

---

## 6. Common exceptions: quick reference

| Exception | Typical trigger | Kind |
|---|---|---|
| `ArithmeticException` | `10 / 0` with integers | Unchecked |
| `NullPointerException` | Calling a method or reading a field on `null` | Unchecked |
| `ArrayIndexOutOfBoundsException` | Index < 0 or ≥ array length | Unchecked |
| `NumberFormatException` | `Integer.parseInt("abc")` | Unchecked |
| `InputMismatchException` | `Scanner.nextInt()` but the user typed text | Unchecked |
| `ClassCastException` | Wrong downcast (Week 3) | Unchecked |
| `IllegalArgumentException` | A method received a bad argument | Unchecked |
| `FileNotFoundException` | Opening a file that does not exist | Checked |
| `IOException` | Read/write or network failure | Checked |
| `StackOverflowError` / `OutOfMemoryError` | Runaway recursion / memory exhausted | Error (unchecked) |

---

## Quick revision

- Custom exception: extend `Exception` (**checked**) or `RuntimeException` (**unchecked**); `super(message)`; mirror the standard constructors (message, cause).
- You must `throw` it yourself; Java never throws it for you.
- Put the rule **inside the setter** so no caller can forget; the **caller** catches.
- Custom **checked** → callers must `catch` or `throws`. Custom **unchecked** → programming errors and violated rules.
- try-with-resources: resources close in **reverse order**, **before** `catch`; `finally` runs **last**.
- Do: be specific, log with context, chain causes, throw early and catch late.
- Don't: empty `catch`, catch-all `Exception`, catch `Throwable`, exceptions for normal control flow, print and rethrow at every level.
