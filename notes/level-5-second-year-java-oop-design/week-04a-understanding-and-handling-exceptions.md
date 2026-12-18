# Week 4 (Part A): Understanding and Handling Exceptions (Going Deeper)

> Level 5, Semester 3: Object Oriented Design & Programming

> **Already covered in Level 4, so only summarised here:** what an exception is, exception vs error, the `Throwable` hierarchy, checked vs unchecked (and the exact rule), `try` / `catch` / `finally`, `throws`, `throw` vs `throws`, and the three classic unchecked exceptions.
> See [`week-06b`](../level4/week-06b-exception-handling.md) in the Level 4 notes.
> This note adds how a crash actually unfolds, the stack trace, `finally` details, multiple `catch` rules, propagation, rethrowing and chaining.

## Contents

1. [How a crash unfolds](#1-how-a-crash-unfolds)
2. [Reading a stack trace](#2-reading-a-stack-trace)
3. [What every exception can tell you](#3-what-every-exception-can-tell-you)
4. [Causes of exceptions](#4-causes-of-exceptions)
5. [`StackOverflowError`: an Error you can cause](#5-stackoverflowerror-an-error-you-can-cause)
6. [Common unchecked exceptions, triggered](#6-common-unchecked-exceptions-triggered)
7. [Why handle exceptions at all?](#7-why-handle-exceptions-at-all)
8. [`try` / `catch` flow](#8-try--catch-flow)
9. [The `finally` block in detail](#9-the-finally-block-in-detail)
10. [All five keywords together](#10-all-five-keywords-together)
11. [Multiple `catch` blocks](#11-multiple-catch-blocks)
12. [Declaring with `throws`](#12-declaring-exceptions-with-throws)
13. [Propagation, rethrowing and chaining](#13-exception-propagation-rethrowing-and-chaining)
14. [Quick revision](#quick-revision)

---

## 1. How a crash unfolds

Programs are written for the **happy path**: the user types a number, the file exists, the denominator is not zero. Real life breaks those assumptions. When Java hits a statement it cannot carry out, it does three things:

1. **Creates** an exception object describing what went wrong (type, message, location).
2. **Throws** it: normal execution **stops immediately** at that line.
3. **Looks for a handler** (a matching `catch`). If none is found anywhere, the JVM prints the error and **terminates the program**.

```java
public class CrashDemo {
    public static void main(String[] args) {
        int totalMarks = 85 + 80 + 82;
        int noOfSubjects = 0;
        System.out.println("Calculating the average...");
        int average = totalMarks / noOfSubjects;          // ArithmeticException happens here
        System.out.println("Average = " + average);        // never reached
        System.out.println("Tadaa! Cool, here I am.");     // never reached
    }
}
```

```
Calculating the average...
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at CrashDemo.main(CrashDemo.java:7)
```

---

## 2. Reading a stack trace

Learn to read the three important parts of any crash report. It is the most useful debugging skill in this module.

| Part | What it tells you |
|---|---|
| `Exception in thread "main"` | Which thread died (the main program thread) |
| `java.lang.ArithmeticException` | The exception **type** (the class name): what kind of problem |
| `/ by zero` | The **message**: human-readable detail |
| `at CrashDemo.main(CrashDemo.java:7)` | **Where** it happened: class, method, file, line. The **first `at` line is the culprit**; further lines show who called whom |

> **Exam tip:** when shown a crash, answer in this order: **exception name → cause in one sentence → line number → how you would fix or handle it.**

---

## 3. What every exception can tell you

Because every exception inherits from `Throwable`, they all share these methods:

| Method | Returns |
|---|---|
| `getMessage()` | The detail message, for example `/ by zero` |
| `toString()` | Class name + message, for example `java.lang.ArithmeticException: / by zero` |
| `printStackTrace()` | Prints the full stack trace (to the error stream) |
| `getCause()` | The original exception that triggered this one (see section 13) |
| `getStackTrace()` | The trace as an array you can inspect in code |

```java
try {
    int[] marks = new int[3];
    marks[5] = 90;
} catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("getMessage(): " + e.getMessage());
    System.out.println("toString():   " + e);
    System.out.println("class name:   " + e.getClass().getName());
    StackTraceElement where = e.getStackTrace()[0];
    System.out.println("happened in:  " + where.getMethodName() + "() at line " + where.getLineNumber());
}
```

```
getMessage(): Index 5 out of bounds for length 3
toString():   java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 3
class name:   java.lang.ArrayIndexOutOfBoundsException
happened in:  main() at line 5
```

---

## 4. Causes of exceptions

| Cause | Concrete example | Typical exception |
|---|---|---|
| Invalid user input | Text typed where a number is expected | `NumberFormatException`, `InputMismatchException` |
| Device failures | Network drops, printer offline, disk fails | `IOException` (and children) |
| Code logic errors | Bad array index, division by zero, using a `null` reference | `ArrayIndexOutOfBoundsException`, `ArithmeticException`, `NullPointerException` |
| Physical resource limits | Memory or disk space exhausted | `OutOfMemoryError` (an Error) |
| Opening a file that does not exist | `new FileReader("data.txt")` | `FileNotFoundException` |

> **Key idea:** some causes are **bugs you should fix** (null, bad index, divide by zero). Others are **facts of life you must plan for** (user typos, missing files, dropped networks). This split is exactly what the checked / unchecked division is about.

---

## 5. `StackOverflowError`: an Error you can cause

An `Error` does not always mean "the machine is broken". `StackOverflowError` is usually **your bug**: a method that calls itself with no stopping condition fills the call stack.

```java
static int depth = 0;

static void recurse() {         // no base case: calls itself forever
    depth++;
    recurse();
}

public static void main(String[] args) {
    try {
        recurse();
    } catch (StackOverflowError e) {
        System.out.println("StackOverflowError after thousands of calls? " + (depth > 1000));   // true
    }
}
```

Java lets you catch it, but that is only for demonstration. The right fix is to repair the recursion.

---

## 6. Common unchecked exceptions, triggered

Each one triggered and caught, so you can see the real message:

```java
import java.util.InputMismatchException;
import java.util.Scanner;

public class RuntimeCatalogue {
    public static void main(String[] args) {
        try { int result = 10 / 0; }
        catch (ArithmeticException e) { System.out.println("1. " + e); }

        try { Scanner sc = new Scanner("Twenty One"); int age = sc.nextInt(); }
        catch (InputMismatchException e) { System.out.println("2. " + e); }

        try { String name = null; System.out.println(name.length()); }
        catch (NullPointerException e) { System.out.println("3. " + e.getMessage()); }

        try { long mobile = Long.parseLong("98ab"); }
        catch (NumberFormatException e) { System.out.println("4. " + e); }

        try { int[] a = new int[5]; a[10] = 1; }
        catch (ArrayIndexOutOfBoundsException e) { System.out.println("5. " + e); }

        try { Object o = "hello"; Integer n = (Integer) o; }
        catch (ClassCastException e) { System.out.println("6. ClassCastException caught"); }
    }
}
```

```
1. java.lang.ArithmeticException: / by zero
2. java.util.InputMismatchException
3. Cannot invoke "String.length()" because "name" is null
4. java.lang.NumberFormatException: For input string: "98ab"
5. java.lang.ArrayIndexOutOfBoundsException: Index 10 out of bounds for length 5
6. ClassCastException caught
```

### Exceptions are ordinary classes

`ArithmeticException`'s own source is `public class ArithmeticException extends RuntimeException`. That single `extends` is **why it is unchecked**. Their **position in the hierarchy** decides how the compiler treats them. You will use exactly this trick for your own exceptions in Part B.

> **Common misconception:** "common exceptions are always checked and uncommon ones are not". This is the wrong way round and not a real rule. The common bug exceptions (`NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`) are **unchecked**. Checking depends on the class's **position in the hierarchy**, never on how common it is.

Also note `RuntimeException` is itself a child of `Exception`, and it is **not** checked, so "`Exception` is the parent of all checkable exceptions" is only half true.

---

## 7. Why handle exceptions at all?

| Benefit | Meaning |
|---|---|
| **Maintain normal program flow** | Continue running, or end gracefully, instead of crashing |
| **Improve user experience** | Show a meaningful message, not a cryptic JVM stack trace |
| **Release resources** | Close files and database connections even when something fails |
| **Debugging** | Log the exception with context so developers can find the root cause |

---

## 8. `try` / `catch` flow

An input loop turns a crash into a polite "try again":

```java
Scanner scanner = new Scanner("abc 12x 9812345678");     // simulated keyboard input
long mobileNo = 0;
do {
    System.out.println("Enter mobile no");
    String typed = scanner.next();
    System.out.println("  (user typed: " + typed + ")");
    try {
        mobileNo = Long.parseLong(typed);                // may throw NumberFormatException
    } catch (NumberFormatException e) {
        System.out.println("Invalid data - numbers only please");
    }
} while (mobileNo == 0);                                 // repeat until we got a number
System.out.println("Mobile no: " + mobileNo);
```

```mermaid
flowchart TD
    A["try { ... } risky code runs"] --> B{exception thrown?}
    B -- no --> F["catch is skipped"]
    B -- yes --> C["catch (MatchingType e) handler runs"]
    B -- "yes, no matching catch" --> G["finally still runs, then the exception goes up to the caller"]
    C --> D["finally { ... } ALWAYS runs"]
    F --> D
    D --> E["code after the try statement"]
```

- The moment a statement in `try` throws, the **rest of the `try` block is skipped**.
- The `catch` parameter (`e`) is the exception object; the type in brackets says which kind the block handles.
- `try` must be followed by **at least one `catch` or a `finally`**.
- Variables declared inside `try` are **local to it**; declare them before the `try` if you need them afterwards.
- **You must throw to catch.** A `catch` only runs if an exception of that type is actually thrown inside the `try` (by Java itself or by a `throw` you wrote).

---

## 9. The `finally` block in detail

`finally` is the **cleanup guarantee**: it runs after the `try` (and any `catch`) no matter what: normal finish, handled exception, unhandled exception, even a `return` inside the `try`.

```java
static void divide(int a, int b) {
    try {
        System.out.println(a + " / " + b + " = " + (a / b));
    } catch (ArithmeticException e) {
        System.out.println("  caught: " + e.getMessage());
    } finally {
        System.out.println("  finally: cleanup done");        // runs both times
    }
}

static int withReturn() {
    try {
        return 1;                                              // we are leaving the method...
    } finally {
        System.out.println("  finally runs BEFORE the method really returns");
    }
}

divide(10, 2);
divide(10, 0);
System.out.println("withReturn() gave " + withReturn());
```

```
10 / 2 = 5
  finally: cleanup done
  caught: / by zero
  finally: cleanup done
  finally runs BEFORE the method really returns
withReturn() gave 1
```

### `final` vs `finally` vs `finalize` (a classic trick question)

| | Meaning |
|---|---|
| `final` | Keyword for constants, non-overridable methods and non-inheritable classes |
| `finally` | The always-runs block of a `try` statement |
| `finalize()` | An old method the garbage collector called before destroying an object; it is **deprecated** and should not be used |

> **Watch out:** the only things that stop a `finally` block from running are the JVM itself ending (`System.exit()`, a crash) or an infinite loop before it. **Never put a `return` inside `finally`**: it silently overrides any exception or earlier return value.

---

## 10. All five keywords together

A method that **declares** (`throws`), **guards** (`try`), **handles** (`catch`), **rethrows** (`throw`) and **cleans up** (`finally`). The file really does not exist, so you see the whole chain:

```java
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.IOException;

public class KeywordDemo {
    // 'throws' declares: this method might throw an IOException
    public static void processFile(String filename) throws IOException {
        FileReader reader = null;
        try {                                                   // 'try': the risky operation
            reader = new FileReader(filename);
        } catch (FileNotFoundException e) {                     // 'catch': a specific exception
            System.out.println("File not found: " + e.getMessage());
            throw new IOException("Could not process file", e); // 'throw': a NEW exception to the caller
        } finally {                                             // 'finally': always runs
            if (reader != null) {
                try { reader.close(); } catch (IOException e) { /* closing is also risky */ }
            }
            System.out.println("Cleanup in finally complete.");
        }
    }

    public static void main(String[] args) {
        try {
            processFile("missing.txt");
        } catch (IOException e) {
            System.out.println("main caught: " + e.getMessage());
            System.out.println("original cause: " + e.getCause());
        }
    }
}
```

```
File not found: missing.txt (No such file or directory)
Cleanup in finally complete.
main caught: Could not process file
original cause: java.io.FileNotFoundException: missing.txt (No such file or directory)
```

> **Exam tip:** narrate it in order: "`FileReader` throws `FileNotFoundException` → the `catch` runs and rethrows a new `IOException` wrapping the original → the `finally` block still runs → the exception continues to `main`, whose `catch` handles it."

---

## 11. Multiple `catch` blocks

One `try` can risk several problems. Add one `catch` per type. Java runs **only the first one that matches**.

```java
try {
    int num = Integer.parseInt("123");          // fine
    int[] arr = new int[5];
    arr[10] = num;                              // throws ArrayIndexOutOfBoundsException
    System.out.println("not reached");
} catch (NumberFormatException e) {
    System.out.println("Invalid number format.");
} catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("Array index is out of bounds.");
}
System.out.println("Program continues normally.");
```

```
Array index is out of bounds.
Program continues normally.
```

### Rule: order from most specific to most general

Java tests `catch` blocks **top to bottom**. A `catch` for a parent type also catches all its children (polymorphism and upcasting), so putting the parent first makes the child's `catch` **unreachable**. The compiler stops you:

```java
try {
    int[] arr = new int[5];
    arr[10] = 1;
} catch (Exception e) {                         // general catch first...
    System.out.println("general");
} catch (ArrayIndexOutOfBoundsException e) {    // ...so this can never run
    System.out.println("specific");
}
```

```
error: exception ArrayIndexOutOfBoundsException has already been caught
```

### Multi-catch with `|` (Java 7+)

When two exception types need the **same handling**, combine them. The types must **not** be parent and child of each other.

```java
static void test(String text, int index) {
    try {
        int[] data = {10, 20, 30};
        data[index] = Integer.parseInt(text);
        System.out.println("stored " + data[index]);
    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
        System.out.println("Bad input (" + e.getClass().getSimpleName() + ")");
    }
}

test("55", 1);    // stored 55
test("abc", 1);   // Bad input (NumberFormatException)
test("55", 9);    // Bad input (ArrayIndexOutOfBoundsException)
```

---

## 12. Declaring exceptions with `throws`

When a method should not decide how to react, it **declares** the checked exception and lets the **caller** choose. The caller then has the same two options again: catch, or declare too.

```java
import java.io.IOException;

public class ThrowsDemo {
    // Declares the risk; does NOT handle it
    static String readConfig(boolean diskWorks) throws IOException {
        if (!diskWorks) {
            throw new IOException("Disk not reachable");
        }
        return "config loaded";
    }

    public static void main(String[] args) {
        try {
            System.out.println(readConfig(true));
            System.out.println(readConfig(false));
        } catch (IOException e) {                   // the caller decides what to do
            System.out.println("Using default settings because: " + e.getMessage());
        }
    }
}
```

```
config loaded
Using default settings because: Disk not reachable
```

> Prefer `try`-`catch` where you can actually **recover**; use `throws` when the caller is better placed to decide what to do. Without either, a checked exception is a compile error: *"unreported exception FileNotFoundException; must be caught or declared to be thrown"*.

---

## 13. Exception propagation, rethrowing and chaining

### Propagation

> **Propagation:** if an exception is thrown and **not caught** in the current method, it is passed to the method that **called** it, then to that method's caller, and so on **up the call stack** until a handler is found or it reaches `main` (and the program terminates).

```mermaid
flowchart BT
    C["methodC() throws, no handler"] --> B["methodB(): no handler, it ends too"]
    B --> A["methodA(): handler?"]
    A --> M["main(): no handler, program stops"]
```

Where a handler exists, propagation **stops there** and the program carries on from that point:

```java
static void methodC() {
    System.out.println("methodC: about to fail");
    throw new IllegalStateException("boom from methodC");
}
static void methodB() {
    methodC();                                      // no handler in methodB
    System.out.println("methodB: never printed");
}
static void methodA() {
    try {
        methodB();
    } catch (IllegalStateException e) {             // handler found here
        System.out.println("methodA caught: " + e.getMessage());
    }
    System.out.println("methodA: carries on normally");
}

public static void main(String[] args) {
    methodA();
    System.out.println("main: finished");
}
```

```
methodC: about to fail
methodA caught: boom from methodC
methodA: carries on normally
main: finished
```

Remove the handler and the exception reaches `main` with nobody to catch it. The stack trace then shows the whole chain, **newest call first**:

```
Exception in thread "main" java.lang.IllegalStateException: boom from methodC
	at PropagationCrash.methodC(PropagationCrash.java:2)
	at PropagationCrash.methodB(PropagationCrash.java:3)
	at PropagationCrash.methodA(PropagationCrash.java:4)
	at PropagationCrash.main(PropagationCrash.java:7)
```

As the exception moves up, each method **terminates**: the rest of its code is skipped.

### Rethrowing and wrapping (exception chaining)

> **Rethrowing:** catching an exception and throwing it (or a **new** one) again, often wrapped in a more meaningful type. It translates **low-level** problems into **high-level** ones.

The caller of `loadPort` does not care that a `NumberFormatException` happened deep inside. It cares that the **configuration is invalid**. Passing the original as the **cause** keeps the full story for debugging.

```java
class ConfigException extends Exception {                     // a custom checked exception
    public ConfigException(String message, Throwable cause) {
        super(message, cause);                                // keeps the original as the cause
    }
}

static int loadPort(String text) throws ConfigException {
    try {
        return Integer.parseInt(text);
    } catch (NumberFormatException e) {                       // low-level problem...
        throw new ConfigException("Invalid port setting: " + text, e);   // ...high-level meaning
    }
}

try {
    System.out.println("Port = " + loadPort("8080"));
    System.out.println("Port = " + loadPort("80x0"));
} catch (ConfigException e) {
    System.out.println("Error: " + e.getMessage());
    System.out.println("Caused by: " + e.getCause());
}
```

```
Port = 8080
Error: Invalid port setting: 80x0
Caused by: java.lang.NumberFormatException: For input string: "80x0"
```

> **Watch out:** a plain `catch` that does **not** rethrow **swallows** the exception. Callers further up will never know it happened.

---

## Quick revision

- A thrown exception stops the current line; Java looks for a matching `catch`; with none, the JVM prints the trace and ends the program.
- Read a stack trace: **type → message → first `at` line** (where) → fix.
- `getMessage()`, `toString()`, `printStackTrace()`, `getCause()`, `getStackTrace()`.
- `StackOverflowError` is often your own runaway recursion.
- Checked or unchecked depends on **position in the hierarchy**, not on how common it is.
- `finally` runs even with `return`; only `System.exit()` or a crash stops it; never `return` inside `finally`.
- `final` ≠ `finally` ≠ `finalize()`.
- Multiple `catch`: **specific first, general last** (otherwise "already been caught"); `A | B` for identical handling of unrelated types.
- Propagation: unhandled → up the call stack to `main`.
- Rethrow by **wrapping** and passing the original as the **cause**; never silently swallow.
