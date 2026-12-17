# Week 2: Conditional, Loop and Jump Statements

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Types of control statements](#1-types-of-control-statements)
2. [Decision-making statements](#2-decision-making-statements)
3. [Loop statements](#3-loop-statements)
4. [Jump statements](#4-jump-statements)
5. [Quick revision](#quick-revision)

---

## 1. Types of control statements

Control statements decide **which code runs** and **how many times**.

| Category | Statements |
|---|---|
| Decision making (selection / conditional) | `if`, `if-else`, `if-else-if`, nested `if`, ternary `? :`, `switch` |
| Loops (iteration) | `while`, `do-while`, `for`, nested `for`, for-each, infinite loops |
| Jump | `break`, `continue`, `return` |

---

## 2. Decision-making statements

### 2.1 `if` statement

Runs the block only when the condition is `true`.

```java
if (condition) {
    // runs when condition is true
}
```

> If the block has only **one statement**, the curly braces are optional. It is still good practice to keep them.

### 2.2 `if-else` statement

```java
if (condition) {
    // runs when condition is true
} else {
    // runs when condition is false
}
```

### 2.3 `if-else-if` ladder

Checks conditions from top to bottom. The **first true** condition runs, and the rest are skipped.

```java
if (condition1) {
    // runs when condition1 is true
} else if (condition2) {
    // runs when condition2 is true
} else {
    // runs when all conditions are false
}
```

Example:

```java
int marks = 72;

if (marks >= 80) {
    System.out.println("Distinction");
} else if (marks >= 60) {
    System.out.println("Merit");      // this runs
} else if (marks >= 40) {
    System.out.println("Pass");
} else {
    System.out.println("Fail");
}
```

### 2.4 Nested `if`

An `if` inside another `if`.

```java
if (condition1) {
    // runs when condition1 is true
    if (condition2) {
        // runs when condition1 AND condition2 are true
    } else {
        // runs when condition1 is true but condition2 is false
    }
}
```

### 2.5 Ternary operator

A shorthand for a simple `if-else` that produces a value.

```java
String result = (x > 10) ? "Greater" : "Smaller or equal";
```

Syntax: `condition ? valueIfTrue : valueIfFalse`

### 2.6 `switch` statement

Chooses one block of code from many possible values of an expression.

```java
switch (expression) {
    case x:
        // code block
        break;
    case y:
        // code block
        break;
    default:
        // code block
}
```

Example:

```java
int day = 3;

switch (day) {
    case 1:
        System.out.println("Sunday");
        break;
    case 2:
        System.out.println("Monday");
        break;
    case 3:
        System.out.println("Tuesday");   // this runs
        break;
    default:
        System.out.println("Invalid day");
}
```

Key points:

- `break` stops execution of the `switch`. Without it, Java **falls through** and also runs the next cases until it meets a `break`.
- `default` runs when **no case matches**.
- If `default` is the **last** block, it does not need a `break`.
- A `switch` can work with `int`, `char`, `String`, `byte`, `short` and `enum` values.

### `if-else-if` vs `switch`

| `if-else-if` | `switch` |
|---|---|
| Can test ranges and complex conditions (`marks >= 60 && marks < 80`) | Tests a single value against fixed cases |
| Evaluates conditions one by one | Cleaner when many fixed values exist |

---

## 3. Loop statements

Loops repeat a block of code while a condition is true.

### 3.1 `while` loop

The condition is checked **before** each repetition. If it is false at the start, the body never runs.

```java
int i = 1;
while (i <= 10) {
    System.out.print(i + " ");
    i++;
}
// Output: 1 2 3 4 5 6 7 8 9 10
```

### 3.2 `do-while` loop

The condition is checked **after** the loop body, so the body runs **at least once**.

```java
int i = 1;
do {
    System.out.print(i + " ");
    i++;
} while (i <= 10);
// Output: 1 2 3 4 5 6 7 8 9 10
```

| `while` | `do-while` |
|---|---|
| Entry-controlled (checks first) | Exit-controlled (checks last) |
| May run **zero** times | Runs **at least once** |

### 3.3 `for` loop

Best when you know how many times to repeat. It has four parts:

1. **Initialisation**: runs once at the start
2. **Condition**: checked before every repetition
3. **Increment / decrement**: runs after every repetition
4. **Statement (body)**: the code that repeats

```java
for (int i = 1; i <= 10; i++) {
    System.out.print(i + " ");
}
// Output: 1 2 3 4 5 6 7 8 9 10
```

### 3.4 Nested `for` loop

A loop inside a loop. The **inner loop completes fully for each step of the outer loop**.

```java
for (int i = 1; i <= 3; i++) {          // outer loop
    for (int j = 1; j <= 3; j++) {      // inner loop
        System.out.println("Hello World");
    }                                   // end of inner loop (j)
}                                       // end of outer loop (i)
// Prints "Hello World" 3 x 3 = 9 times
```

### 3.5 For-each loop

Goes through every element of an array (or collection) without using an index.

```java
int arr[] = {12, 23, 44, 56, 78};

for (int i : arr) {
    System.out.println(i);
}
```

Read it as: "for each `i` in `arr`". It is read-only in spirit: you get each value, but not its index.

### 3.6 Infinite loops

A loop whose condition never becomes false. It runs until it is stopped with `break`, `return` or by killing the program.

```java
// 1. for loop
for (;;) {
    // code to be executed
}

// 2. while loop
while (true) {
    // code to be executed
}

// 3. do-while loop
do {
    // code to be executed
} while (true);
```

### Choosing a loop

| Situation | Use |
|---|---|
| Known number of repetitions | `for` |
| Unknown number of repetitions, may run zero times | `while` |
| Must run at least once (for example a menu) | `do-while` |
| Visit every element of an array | for-each |

---

## 4. Jump statements

Jump statements change the normal flow of a loop or method.

### 4.1 `break`

Inside a loop (or `switch`), `break` **terminates it immediately**.

```java
for (int i = 1; i <= 10; i++) {
    if (i == 5) {
        break;          // leave the loop completely
    }
    System.out.println(i);
}
// Output: 1 2 3 4
```

### 4.2 `continue`

Inside a loop, `continue` **skips the rest of the current iteration** and jumps to the next one.

```java
for (int i = 1; i <= 5; i++) {
    if (i == 3) {
        continue;       // skip printing 3
    }
    System.out.println(i);
}
// Output: 1 2 4 5
```

### 4.3 `return`

Usually used inside a method to **send a value back** and **end the method** (and any loop inside it).

```java
int findFirstEven(int[] numbers) {
    for (int n : numbers) {
        if (n % 2 == 0) {
            return n;   // exits the loop AND the method
        }
    }
    return -1;          // no even number found
}
```

### `break` vs `continue` vs `return`

| Statement | Effect |
|---|---|
| `break` | Ends the **loop** (or `switch`) |
| `continue` | Skips to the **next iteration** of the loop |
| `return` | Ends the whole **method** |

---

## Quick revision

- `if-else-if`: the first true condition runs; the rest are skipped.
- `switch`: needs `break` to avoid fall-through; `default` handles no-match.
- `while` checks first; `do-while` runs at least once; `for` is best for a known count.
- For-each visits every element of an array.
- `break` ends the loop, `continue` skips one round, `return` ends the method.
