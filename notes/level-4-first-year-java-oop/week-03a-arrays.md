# Week 3 (Part A): Arrays, Linear Search and Bubble Sort

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [What is an array?](#1-what-is-an-array)
2. [Declaring and creating arrays](#2-declaring-and-creating-arrays)
3. [Default values and initialisation](#3-default-values-and-initialisation)
4. [Accessing elements](#4-accessing-elements)
5. [Types of arrays](#5-types-of-arrays)
6. [Array operations](#6-array-operations)
7. [Pros and cons](#7-pros-and-cons-of-arrays)
8. [Linear search](#8-linear-search)
9. [Bubble sort](#9-bubble-sort)
10. [Quick revision](#quick-revision)

---

## 1. What is an array?

An **array** is a fixed-size, ordered collection of elements of the **same data type** (homogeneous), stored in **contiguous** (side-by-side) memory locations. Indexing starts at **0**.

Instead of creating `mark1`, `mark2`, `mark3` ... `mark99`, create **one** array `marks` and use `marks[0]`, `marks[1]`, ..., `marks[99]`.

---

## 2. Declaring and creating arrays

```java
int marks[] = new int[10];   // Method 1 (works, C-style)
int[] marks = new int[10];   // Method 2 (preferred)
```

| Part | Meaning |
|---|---|
| `int` | Data type of **every** element |
| `marks` | Name of the array |
| `[]` | Declares the variable as an array |
| `new int[10]` | Creates space for **10** elements |

Elements are `marks[0]` to `marks[9]`. The last valid index is always `length - 1`.

---

## 3. Default values and initialisation

When you create an array with `new`, Java fills it with **default values**:

| Type | Default |
|---|---|
| `int`, `byte`, `short`, `long` | `0` |
| `double`, `float` | `0.0` |
| `boolean` | `false` |
| `char` | `'\u0000'` (the null character) |
| Objects (for example `String`) | `null` |

**Two ways to initialise**

```java
// 1. Empty array: you must give a fixed size
int[] marks = new int[5];

// 2. Pre-defined values: no size needed, Java counts them
int[] marks = {90, 76, 56, 60, 48};   // array of 5 elements
```

---

## 4. Accessing elements

Use the **index** to read or write an element.

```java
marks[0]          // first element  -> 90
marks[4]          // fifth element  -> 48
marks[2] = 65;    // change the third element
```

> Using an index outside `0` to `length - 1` causes an `ArrayIndexOutOfBoundsException` at run time.

---

## 5. Types of arrays

### 5.1 Single-dimensional array

A simple straight list.

```java
int[] numbers = {1, 2, 3, 4, 5};
```

### 5.2 Multi-dimensional array

Like a table with rows and columns (an array of arrays).

```java
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6}
};

System.out.println(matrix[0][1]);   // 2  (row 0, column 1)
```

---

## 6. Array operations

### Length

```java
marks.length     // number of elements, for example 10
```

`length` is a **property** (no parentheses), unlike `String`'s `length()` method.

### Iteration

Visit every element one by one with a loop.

```java
for (int i = 0; i < marks.length; i++) {
    System.out.println(marks[i]);
}
```

---

## 7. Pros and cons of arrays

| Pros | Cons |
|---|---|
| Efficient storage (memory is side by side) | **Fixed size**: cannot grow or shrink |
| Fast random access using the index | Inserting or deleting in the middle is slow |
| Simple and easy to understand | Size must be decided before use |
| Great for loops and algorithms | Wastes memory if over-allocated |

---

## 8. Linear search

The simplest way to find an element: start at the first element and check each one in turn until you find it or reach the end.

**Steps**

1. Start at index `i = 0`.
2. Compare `array[i]` with the target (`key`).
3. If they match, print the index (success).
4. If not, move to the next element (`i++`).
5. If the end is reached without a match, print "Not Found".

```java
int[] array = {10, 25, 7, 42, 19};
int key = 42;
boolean found = false;

for (int i = 0; i < array.length; i++) {
    if (array[i] == key) {
        System.out.println("Found at index: " + i);
        found = true;
        break;                       // stop once found
    }
}

if (!found) {
    System.out.println("Not Found");
}
// Output: Found at index: 3
```

Analogy: looking for a friend's name in an **unsorted** list, reading from top to bottom until you find it.

- Works on **unsorted** data.
- Worst case: checks every element.

---

## 9. Bubble sort

A simple sorting algorithm. It compares **two adjacent elements** and **swaps** them if they are in the wrong order. After each full pass, the largest unsorted element "bubbles up" to its correct position at the end.

**Steps**

1. Outer loop runs `i` from `0` to `n - 2`.
2. Inner loop runs `j` from `0` to `n - i - 2`.
3. If `arr[j] > arr[j + 1]`, swap them.
4. Repeat until sorted.

```java
int[] arr = {5, 3, 1};
int n = arr.length;

for (int i = 0; i < n - 1; i++) {
    for (int j = 0; j < n - i - 1; j++) {
        if (arr[j] > arr[j + 1]) {
            // swap using a temporary variable
            int temp = arr[j];
            arr[j] = arr[j + 1];
            arr[j + 1] = temp;
        }
    }
}
// arr is now {1, 3, 5}
```

**Trace of `{5, 3, 1}`**

| Pass | Comparisons | Result |
|---|---|---|
| 1 | 5 > 3 swap, then 5 > 1 swap | `{3, 1, 5}` |
| 2 | 3 > 1 swap | `{1, 3, 5}` |

Analogy: sorting a deck of cards by repeatedly swapping neighbouring cards that are out of order.

---

## Quick revision

- Array = fixed size, same type, contiguous memory, index starts at 0.
- `int[] a = new int[10];` creates default values; `int[] a = {1, 2, 3};` gives values directly.
- `a.length` is the size; the last index is `a.length - 1`.
- `int[][]` is a table (rows and columns).
- Linear search: check one by one from the start.
- Bubble sort: swap adjacent out-of-order elements; the largest value moves to the end each pass.
