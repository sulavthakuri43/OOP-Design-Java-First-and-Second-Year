# Week 9 (Part A): Data Structure Foundations and the Collections Framework

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [What is a data structure?](#1-what-is-a-data-structure)
2. [Why data structures matter](#2-why-data-structures-matter)
3. [Classification of data structures](#3-classification-of-data-structures)
4. [Universal operations](#4-the-universal-operations)
5. [Time and space complexity (Big-O)](#5-time-and-space-complexity-big-o)
6. [ADT vs data structure](#6-abstract-data-type-adt-vs-data-structure)
7. [Framework and collection](#7-framework-and-collection)
8. [Why Java needed the Collections Framework](#8-why-java-needed-the-collections-framework)
9. [Three pillars of the framework](#9-three-pillars-of-the-collections-framework)
10. [The complete hierarchy](#10-the-complete-hierarchy)
11. [Iterable and Iterator](#11-iterable-and-iterator)
12. [The Collection interface](#12-the-collection-interface)
13. [Quick revision](#quick-revision)

---

## 1. What is a data structure?

A **data structure** is a specific way of organising data in memory so that it can be used efficiently. Three things always go together: the **data**, how it is **arranged**, and the **operations** you are allowed to perform on it.

Analogy: a kitchen. You could throw everything into one big box, but finding the cumin means digging through it all. A real kitchen has a spice rack, a knife block and a fridge, each optimised for how its items are used. Data structures are the spice rack, knife block and fridge of programming.

Examples: arrays, linked lists, stacks, queues. They support **insertion, deletion, retrieval and traversal**.

---

## 2. Why data structures matter

| Reason | Meaning |
|---|---|
| **Efficient storage and retrieval** | Store data in a way that matches how you will look it up. Data searched by a unique ID in a `HashMap` is found almost instantly, while a plain list must be checked item by item. |
| **Improved performance** | The right structure reduces **time and space complexity**. For large inputs it can be the difference between milliseconds and never finishing. |
| **Better problem solving** | A social network becomes a graph, a file system becomes a tree, a history of actions becomes a stack. |
| **Abstraction** | The structure hides the messy details. `list.add(item)` hides array resizing and pointer handling. |

Two more reasons: most algorithms (sorting, searching, graph traversal) are really a data structure being manipulated in a clever order, and data structures are the most common subject of technical interviews.

---

## 3. Classification of data structures

```mermaid
flowchart TD
    DS[Data structures] --> P[Primitive]
    DS --> NP[Non-primitive]
    P --> P1["int, float, char, boolean"]
    NP --> L[Linear]
    NP --> NL[Non-linear]
    L --> L1["Array, Linked list, Stack, Queue"]
    NL --> NL1["Tree, Graph"]
```

**Primitive vs non-primitive**

- **Primitive** (`int`, `float`, `char`, `boolean`): built into the language, each holds exactly one raw value.
- **Non-primitive**: built from primitives and organise many values together (arrays, linked lists, stacks, queues, trees, graphs).

**Linear vs non-linear**

- **Linear**: elements are in a sequence. Every element (except the first and last) has one predecessor and one successor. Arrays, linked lists, stacks and queues. Most of Week 9 is linear.
- **Non-linear**: elements can connect to more than one other element. Trees (one parent, many children) and graphs (any node can connect to any other).

**Static vs dynamic**

- **Static**: fixed size, decided at creation. A plain array `new int[10]` cannot grow.
- **Dynamic**: can grow or shrink while the program runs (`ArrayList`, `LinkedList`, `HashMap`). This is why the Collections Framework exists.

---

## 4. The universal operations

Whatever structure you use, you will usually want some of these seven operations. Each structure does some well and others poorly, and that trade-off is why many structures exist.

| Operation | Meaning |
|---|---|
| **Traversal** | Visit every element exactly once |
| **Insertion** | Add an element at the start, end or a position |
| **Deletion** | Remove an element by value or position |
| **Searching** | Find whether a value exists, and where |
| **Sorting** | Arrange elements in a defined order |
| **Merging** | Combine two structures of the same type |
| **Access / update** | Read or change the value at a known position |

---

## 5. Time and space complexity (Big-O)

There is no single "best" data structure. Each trades the speed of one operation for another. **Big-O notation** describes how the running time (or memory) of an operation **grows as the input size `n` grows**. It answers: "If I double the data, how much more work is needed?"

| Notation | Name | Feels like | Example |
|---|---|---|---|
| `O(1)` | Constant | Same speed no matter the data size | Array element by index |
| `O(log n)` | Logarithmic | Barely slows down; doubling data adds one step | Binary search, `TreeMap` lookup |
| `O(n)` | Linear | Double the data, double the time | Scanning a list for a value |
| `O(n log n)` | Linearithmic | Slightly worse than linear | Good sorting, `Collections.sort()` |
| `O(n²)` | Quadratic | Gets painful fast | Comparing every element with every other |

A `HashMap` lookup at `O(1)` vs a `LinkedList` search at `O(n)` may sound academic, but on 10 million records it is the difference between instant and visibly frozen.

---

## 6. Abstract data type (ADT) vs data structure

| ADT | Data structure |
|---|---|
| Describes **what** a structure does: its behaviour and contract | The concrete **how**: the actual implementation |
| "A `List` is an ordered collection that allows duplicates and access by index" | `ArrayList` implements it with a resizable array; `LinkedList` implements it with linked nodes |

Two completely different implementations can satisfy the same contract, so you can **swap the implementation without changing the code that uses it**.

This is why the Collections Framework separates **interfaces** (the ADTs: `List`, `Set`, `Map`, `Queue`) from **implementations** (`ArrayList`, `HashSet`, `HashMap`, `LinkedList`).

---

## 7. Framework and collection

- A **framework** is a set of classes and interfaces that provide a **ready-made architecture**. Using one is optional, but it gives consistency: instead of every developer inventing their own list, set and map with different method names, Java ships one tested, consistent set.
- A **collection** is any group of individual objects represented as a **single unit**. It can be passed around, iterated over and manipulated as a whole.
- The **Collections Framework** was introduced in **JDK 1.2**. It holds all collection classes and interfaces in one coherent package (`java.util`).

---

## 8. Why Java needed the Collections Framework

**Before JDK 1.2** the ways to group objects were arrays, `Vector` and `Hashtable`. They had **no common interface**: each was built independently, so developers had to learn the methods and constructors of every class separately.

**Design goals of the fix**

| Goal | Meaning |
|---|---|
| **High performance** | Fundamental collections (dynamic arrays, linked lists, trees, hash tables) must be highly efficient |
| **Interoperability** | Different collection types work together consistently |
| **Extensibility** | Easy to extend or adapt for new collection types |

The result is a **unified architecture for representing and manipulating collections**, independent of implementation details. For example, `LinkedList` is one implementation (a doubly linked list) of the shared `List` contract.

---

## 9. Three pillars of the Collections Framework

| Pillar | What it is |
|---|---|
| **Interfaces** | Abstract data types (`List`, `Set`, `Queue`, `Map`) that let collections be manipulated independent of how they are built; they form a hierarchy |
| **Implementations** | The concrete, reusable data-structure classes (`ArrayList`, `HashSet`, `HashMap`, ...) |
| **Algorithms** | Methods that perform useful computation (searching, sorting) on collections. They are **polymorphic**: the same `sort()` works on any `List`, whichever class implements it |

---

## 10. The complete hierarchy

There are **two separate hierarchies**, and beginners often assume it is one. This is a common exam trap.

**Collection side**

```mermaid
flowchart TD
    IT[Iterable] --> C[Collection]
    C --> L[List]
    C --> Q[Queue]
    C --> S[Set]
    L --> AL[ArrayList]
    L --> LL[LinkedList]
    L --> V[Vector]
    V --> ST[Stack]
    Q --> PQ[PriorityQueue]
    Q --> D[Deque]
    D --> AD[ArrayDeque]
    LL -.also implements.-> D
    S --> HS[HashSet]
    HS --> LHS[LinkedHashSet]
    S --> SS[SortedSet]
    SS --> TS[TreeSet]
```

**Map side (a separate root)**

```mermaid
flowchart TD
    M[Map] --> HM[HashMap]
    HM --> LHM[LinkedHashMap]
    M --> SM[SortedMap]
    SM --> TM[TreeMap]
```

> **`Map` does NOT extend `Collection`.** A `Map` stores **key-value pairs (entries)**, which do not fit the `Collection` contract built around single elements such as `add(Object)`. You get Collection-style views of a map with `keySet()`, `values()` and `entrySet()`.

Everything on the Collection side traces back to **`Iterable`**, which is why every `List`, `Set` and `Queue` works with a for-each loop.

---

## 11. Iterable and Iterator

### `Iterable`

The root interface for all collection classes (`Collection` extends it). It has one abstract method:

```java
public interface Iterable<T> {
    Iterator<T> iterator();
}
```

### `Iterator`

Steps through the elements of a collection in a **forward direction only**. Three methods:

| Method | Description |
|---|---|
| `boolean hasNext()` | `true` if there are more elements to visit |
| `E next()` | Returns the next element and moves the cursor forward |
| `void remove()` | Removes the last element returned. It is the **only safe way to remove elements while iterating** |

```java
List<String> languages = new ArrayList<>();
languages.add("Java");
languages.add("Python");
languages.add("C++");

// Manual iteration: what the compiler generates for you
Iterator<String> it = languages.iterator();
while (it.hasNext()) {
    String lang = it.next();
    System.out.println(lang);
}

// The for-each loop compiles to the same thing
for (String lang : languages) {
    System.out.println(lang);
}
```

Every for-each loop over a `List`, `Set` or a map's `keySet()` / `values()` / `entrySet()` is shorthand for this Iterator pattern. Removing from a collection inside a for-each loop (with `list.remove(...)`) throws a `ConcurrentModificationException`, so use `it.remove()` instead.

---

## 12. The Collection interface

Every class on the Collection side implements `Collection`. It declares the methods every collection has, which is why `add()`, `remove()`, `size()` and `isEmpty()` work the same on an `ArrayList`, a `HashSet` or an `ArrayDeque`.

| Method | Description |
|---|---|
| `boolean add(Object obj)` | Adds an object to the collection |
| `boolean addAll(Collection c)` | Adds all elements of the given collection |
| `void clear()` | Removes every element |
| `boolean contains(Object obj)` | Checks whether the object exists |
| `boolean isEmpty()` | Checks whether the collection has zero elements |
| `boolean remove(Object obj)` | Removes a single instance of the object |
| `int size()` | Number of elements |
| `Object[] toArray()` | Converts the collection to an array |

Because all implementations share this contract, you can write one method that accepts a `Collection` parameter and it works whichever concrete class is passed in. That is polymorphism doing real work.

---

## Quick revision

- Data structure = a way to organise data plus the operations on it.
- Classification: primitive / non-primitive; linear (array, list, stack, queue) / non-linear (tree, graph); static (fixed size) / dynamic (resizable).
- Big-O: `O(1)` < `O(log n)` < `O(n)` < `O(n log n)` < `O(n²)`.
- ADT = the contract (`List`); data structure = the implementation (`ArrayList`).
- Collections Framework (JDK 1.2) = interfaces + implementations + algorithms.
- `Map` is **not** part of the `Collection` hierarchy.
- `Iterable` → `Iterator` (`hasNext`, `next`, `remove`) powers every for-each loop.
