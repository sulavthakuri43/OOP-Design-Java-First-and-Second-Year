# Week 9 (Part B): The List, Queue, Set and Map Families

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

**List family:** [List](#1-the-list-interface) · [ArrayList](#2-arraylist) · [LinkedList](#3-linkedlist) · [ArrayList vs LinkedList](#4-arraylist-vs-linkedlist) · [Vector](#5-vector-legacy) · [Stack](#6-stack-lifo)

**Queue family:** [Queue](#7-the-queue-interface) · [PriorityQueue](#8-priorityqueue) · [Deque](#9-deque-interface) · [ArrayDeque](#10-arraydeque)

**Set family:** [Set](#11-the-set-interface) · [HashSet](#12-hashset) · [LinkedHashSet](#13-linkedhashset) · [TreeSet](#14-sortedset-and-treeset)

**Map family:** [Map](#15-the-map-interface) · [HashMap](#16-hashmap) · [LinkedHashMap](#17-linkedhashmap) · [TreeMap](#18-treemap) · [Comparison](#19-map-family-side-by-side)

---

# Part 1: The List family

## 1. The List interface

`List` is a child of `Collection`. It models an **ordered collection** (a sequence) where every element has an **index**, **duplicates are allowed**, and elements stay in the order you put them. It is implemented by `ArrayList`, `LinkedList`, `Vector` and `Stack`.

You cannot instantiate an interface, so create an implementation, but declare the variable with the **interface type**:

```java
List<String> list = new ArrayList<>();   // program to the interface, not the implementation
```

Later you can change the right-hand side to `new LinkedList<>()` without touching any other line, because everything else was written against the `List` contract.

---

## 2. ArrayList

**What it is:** a **resizable (dynamic) array**, Java's answer to the fixed size of plain arrays. Internally it is backed by an `Object[]`.

**How it works:** each `add()` puts the element in the next free slot. When the backing array is full, `ArrayList` allocates a **new, bigger array (about 1.5× the old capacity)**, copies everything across and carries on. This happens automatically.

**Key characteristics**

- Allows **duplicates** and **null**.
- Keeps **insertion order**.
- **Not synchronised** (not thread-safe).
- **Random access**: `get(i)` jumps straight to the memory address.
- Inserting or removing in the middle is slow, because every later element must shift by one.

| Operation | Time | Why |
|---|---|---|
| `get(index)` / `set(index, val)` | `O(1)` | Direct address calculation |
| `add(element)` at the end | `O(1)` amortised | Usually drops into the next free slot; occasionally resizes |
| `add(index, e)` / `remove(index)` | `O(n)` | Later elements must shift |
| `contains()` / `indexOf()` | `O(n)` | Scans one by one |

**Constructors**

```java
ArrayList<E> list = new ArrayList<>();                          // empty, default capacity
ArrayList<E> list = new ArrayList<>(int initialCapacity);
ArrayList<E> list = new ArrayList<>(Collection<? extends E> c);
```

**Frequently used methods**

| Method | Description |
|---|---|
| `add(E e)` | Appends the element to the end |
| `get(int index)` | Returns the element at the index |
| `set(int index, E e)` | Replaces the element at the index |
| `remove(int index)` | Removes the element at the index |
| `removeAll(Collection c)` | Removes all elements also in the given collection |
| `removeIf(Predicate filter)` | Removes every element that satisfies the condition |
| `size()` | Number of elements |
| `sort(Comparator c)` | Sorts the list using the comparator |
| `subList(int from, int to)` | Returns a view of the portion between two indices |
| `toArray()` | Converts the list to an array |
| `trimToSize()` | Trims the internal capacity down to the current size |

**Example**

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        ArrayList<String> list = new ArrayList<>();
        list.add("Java");
        list.add("Python");
        list.add("C++");
        System.out.println(list);          // [Java, Python, C++]
        System.out.println(list.get(1));   // Python
    }
}
```

> **Pitfall:** on an `ArrayList<Integer>`, `list.remove(2)` removes the element at **index** 2, while `list.remove(Integer.valueOf(2))` removes the **value** 2.

**Use it when:** you read far more than you insert or delete in the middle, and especially when you need access by index. It is the default `List` in almost all Java code.

**Real-world use:** search results or database records shown in a screen, shopping carts, playlists, to-do lists, buffering records before writing them in one go.

---

## 3. LinkedList

**What it is:** a **doubly linked list** implementing both `List` and `Deque`. Data lives in separate **nodes** scattered across memory, and each node points to the **previous** and **next** node.

**How it works:** each element is wrapped in a `Node` holding the data, a previous pointer and a next pointer. `LinkedList` keeps direct references to the **head** and **tail**, so adding or removing at either end only re-points a couple of references.

**Key characteristics**

- Allows duplicates; keeps insertion order; not synchronised.
- Manipulation is fast because **no shifting** is needed.
- Can be used as a **List, Stack or Queue** (it implements `List` and `Deque`).

| Operation | Time | Why |
|---|---|---|
| `addFirst()` / `addLast()` / `removeFirst()` / `removeLast()` | `O(1)` | Only head/tail pointers change |
| `get(index)` | `O(n)` | Must walk node by node from the head (or tail) |
| `add(index, e)` / `remove(index)` | `O(n)` to find, `O(1)` to link | Finding the position dominates the cost |
| `contains()` | `O(n)` | Must walk the chain |

**Frequently used methods**

| Method | Description |
|---|---|
| `addFirst(E e)` / `addLast(E e)` | Insert at the beginning / end |
| `getFirst()` / `getLast()` | Read the first / last element without removing |
| `removeFirst()` / `removeLast()` | Remove and return the first / last element |
| `peek()` / `poll()` | Read / remove the head (queue style) |
| `push(E e)` / `pop()` | Add / remove at the head (stack style) |

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        LinkedList<String> list = new LinkedList<>();
        list.add("Java");
        list.addFirst("Python");
        list.addLast("C++");
        System.out.println(list);   // [Python, Java, C++]
    }
}
```

**Real-world use:** LRU cache logic (paired with a `HashMap`), "next / previous track" navigation, and as the foundation for queues, stacks and deques.

---

## 4. ArrayList vs LinkedList

| ArrayList | LinkedList |
|---|---|
| Uses a **dynamic array** | Uses a **doubly linked list** |
| Manipulation is **slower** (elements must shift) | Manipulation is **faster** (no shifting) |
| Acts only as a `List` | Acts as a `List` **and** a `Queue` / `Deque` |
| Better for **storing and accessing** data (random access) | Better for **manipulating** data (frequent inserts / deletes) |
| Elements stored **contiguously** | Nodes **scattered** and linked by pointers |
| Default capacity of 10 when first populated | No notion of default capacity |

**Decision rule:** reading a lot or access by index → `ArrayList`. Inserting and deleting a lot, especially at the ends → `LinkedList` (or `ArrayDeque`). If unsure, start with `ArrayList`. Its contiguous memory is cache-friendly, so it is often faster in practice even for some insert/delete workloads.

---

## 5. Vector (legacy)

`Vector` exists since Java 1.0 and was retrofitted to implement `List` in JDK 1.2. It behaves almost like `ArrayList` (a resizable, indexed array) with one difference: **every method is synchronised**.

That makes it **slower than `ArrayList`** even in single-threaded code, so modern code almost never uses it. Use `ArrayList`, and if you need thread safety use `Collections.synchronizedList(new ArrayList<>())` or `CopyOnWriteArrayList`. `Vector` matters mainly because **`Stack` extends it**.

---

## 6. Stack (LIFO)

A **stack** stores objects using **Last-In-First-Out (LIFO)**, also called FILO. The last element inserted is the first removed, and only one end, the **top**, is ever touched.

```
push ↓        ↑ pop
     ┌──────┐
     │ C++  │  <- top
     │Python│
     │ Java │
     └──────┘
```

In Java, `java.util.Stack` **extends `Vector`**, so it also carries all of `Vector`'s methods. Import `java.util`.

```java
Stack<Integer> stack = new Stack<>();   // only the no-argument constructor exists
```

| Method | Description |
|---|---|
| `push(E item)` | Pushes an item onto the top and returns it |
| `pop()` | Removes and returns the top item. Throws `EmptyStackException` if empty |
| `peek()` | Returns the top item without removing it |
| `empty()` | `true` if the stack has no elements |
| `search(Object o)` | **1-based** position from the top, or `-1` if not found |

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Stack<String> stack = new Stack<>();
        stack.push("Java");
        stack.push("Python");
        stack.push("C++");
        System.out.println(stack.pop());    // C++  (last in, first out)
        System.out.println(stack.peek());   // Python (now the top)
        System.out.println(stack);          // [Java, Python]
    }
}
```

`push()`, `pop()` and `peek()` are all `O(1)`.

> **Modern note:** because `Stack` extends the synchronised `Vector`, the Java documentation itself recommends **`ArrayDeque`** for stack behaviour in new code. Learn `Stack` as the classic way to understand LIFO, but know `ArrayDeque` is the modern choice.

**Real-world use:** undo/redo, the browser back button, bracket matching and expression evaluation, the **call stack** (every method call pushes a frame, returning pops it), backtracking (mazes, depth-first search) and reversing strings.

---

# Part 2: The Queue and Deque family

## 7. The Queue interface

A `Queue` keeps **First-In-First-Out (FIFO)** order. It is an ordered list holding elements that are about to be processed. `PriorityQueue`, `Deque` and `ArrayDeque` are part of the Queue family. A queue supports every `Collection` method.

- Most queues insert only at the **tail** and remove only at the **head**.
- **Deques** break that rule and support insertion and removal at both ends.
- Queues in `java.util` grow as needed (unbounded). Some queues in `java.util.concurrent` can have a fixed capacity, which helps control resources in multi-threaded programs.

### Two versions of each operation

| Operation | Throws an exception | Returns a special value | When it "fails" |
|---|---|---|---|
| Insert | `add(e)` | `offer(e)` | Queue is at capacity (bounded queues) |
| Remove | `remove()` | `poll()` | Queue is empty |
| Examine | `element()` | `peek()` | Queue is empty |

`offer()`, `poll()` and `peek()` are used more often, because an empty or full queue is a normal situation and you can just check for `null` / `false` instead of wrapping calls in try/catch.

**Real-world use:** print spooling, web server request handling, call centres, and breadth-first search (BFS).

---

## 8. PriorityQueue

`PriorityQueue` implements `Queue` but does **not** keep FIFO order. Elements come out by **priority**: their natural ordering (`Comparable`) or a `Comparator` you supply. It **does not allow `null`**.

**How it works:** it is a **binary heap**, a balanced binary tree stored in an array, with the smallest (highest-priority) element always at the root. Each insertion or removal does a small "bubble up / bubble down" repair, which costs `O(log n)`.

| Operation | Time | Why |
|---|---|---|
| `offer()` / `poll()` | `O(log n)` | May bubble up or down the heap |
| `peek()` | `O(1)` | The top-priority element is always at the root |

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        pq.add(30);
        pq.add(10);
        pq.add(20);
        while (!pq.isEmpty()) {
            System.out.println(pq.poll());   // 10, 20, 30 (smallest first)
        }
    }
}
```

**Real-world use:** hospital triage (by severity, not arrival), Dijkstra's and A* pathfinding (GPS, game AI), CPU process scheduling, Huffman coding for compression.

---

## 9. Deque interface

`Deque` (pronounced "deck") extends `Queue`. It is a **double-ended queue**: you can add and remove at **both ends**.

```java
Deque<String> deque = new ArrayDeque<>();
```

| Method | Description |
|---|---|
| `addFirst(e)` / `addLast(e)` | Insert at the front / back |
| `removeFirst()` / `removeLast()` | Remove from the front / back |
| `offerFirst(e)` / `offerLast(e)` | Safe insert (returns `false` instead of throwing) |
| `peekFirst()` / `peekLast()` | Examine the front / back without removing |

A deque can act as a **queue** (use `addLast` / `removeFirst`) or as a **stack** (use `addFirst` / `removeFirst`).

---

## 10. ArrayDeque

`ArrayDeque` implements `Deque` using a **resizable array used as a circular buffer**. You can add or delete at both ends, and unlike `Stack` or `LinkedList` it is faster and has no capacity restrictions. It does **not allow `null`**.

| Operation | Time | Why |
|---|---|---|
| `addFirst()` / `addLast()` / `removeFirst()` / `removeLast()` | `O(1)` amortised | No node traversal and no shifting of unrelated elements |

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        ArrayDeque<Integer> deque = new ArrayDeque<>();
        deque.addFirst(10);
        deque.addLast(20);
        deque.addFirst(5);
        System.out.println(deque);   // [5, 10, 20]
    }
}
```

**Real-world use:** sliding-window algorithms, modern undo/redo (instead of `Stack`), work-stealing in thread pools, and browser back / forward navigation.

---

# Part 3: The Set family

## 11. The Set interface

`Set` is in `java.util` and extends `Collection`. It represents a set of elements that **does not allow duplicates**. It is implemented by `HashSet`, `LinkedHashSet` and `TreeSet`.

```java
Set<String> set = new HashSet<>();
```

If you add a value that already exists, `add()` **does nothing and returns `false`**. The set ignores the duplicate without throwing an error.

---

## 12. HashSet

`HashSet` implements `Set` using a **hash table**. It contains only **unique** elements, allows **one `null`**, and does **not guarantee order**.

**How it works:** a `HashSet` is a `HashMap` in disguise. Every element you add becomes a **key** in an internal `HashMap`, mapped to a single shared dummy value. So it gets `HashMap`'s `O(1)` average speed and its lack of ordering.

| Operation | Time |
|---|---|
| `add()` / `remove()` / `contains()` | `O(1)` average |

```java
HashSet<String> set = new HashSet<>();
set.add("Java");
set.add("Python");
set.add("Java");            // ignored: already present
System.out.println(set);    // [Java, Python] (order not guaranteed)
```

**Real-world use:** removing duplicates, fast membership tests ("has this user voted?"), tracking visited nodes in graph traversal, counting unique visitors.

---

## 13. LinkedHashSet

`LinkedHashSet` extends `HashSet`. It has only unique elements and allows `null`, **but it maintains insertion order**.

Internally it works like `HashSet` (hash table, `O(1)`) and also threads a **doubly linked list** through the entries just to remember insertion order.

```java
LinkedHashSet<String> set = new LinkedHashSet<>();
set.add("Java");
set.add("Python");
set.add("C++");
System.out.println(set);   // [Java, Python, C++]  always in this order
```

**Real-world use:** removing duplicates while keeping the order of first appearance; any time you want uniqueness plus predictable iteration order.

---

## 14. SortedSet and TreeSet

**`SortedSet`** is a `Set` that keeps its elements in **ascending order**. It adds methods such as `first()`, `last()`, `headSet()` and `tailSet()`.

```java
SortedSet<Integer> set = new TreeSet<>();
```

**`TreeSet`** implements `Set` using a **tree**. Elements are unique and always **sorted**. It is backed by a **Red-Black tree** (a self-balancing binary search tree), the same structure behind `TreeMap`. It does not allow `null`.

| Operation | Time | Why |
|---|---|---|
| `add()` / `remove()` / `contains()` | `O(log n)` | Walks down a balanced tree; slower than hashing but the data stays sorted |

```java
TreeSet<Integer> scores = new TreeSet<>();
scores.add(85);
scores.add(40);
scores.add(97);
System.out.println(scores);   // [40, 85, 97]  always sorted
```

**Real-world use:** a unique, always-sorted collection with no extra sort step; range queries with `headSet(x)` / `tailSet(x)`; leaderboards.

### Set comparison

| | `HashSet` | `LinkedHashSet` | `TreeSet` |
|---|---|---|---|
| Order | None guaranteed | Insertion order | Sorted |
| Backed by | Hash table | Hash table + linked list | Red-Black tree |
| `null` | One allowed | One allowed | Not allowed |
| Speed | `O(1)` avg | `O(1)` avg | `O(log n)` |

---

# Part 4: The Map family

## 15. The Map interface

A `Map` stores values by **key**, as **key-value pairs**. Each pair is called an **entry**. Keys are **unique**; values can repeat. Use a map when you need to search, update or delete by a key instead of a position.

- Duplicate keys are not allowed (adding the same key **replaces the old value**). Duplicate values are allowed.
- `HashMap` and `LinkedHashMap` allow a null key and null values; `TreeMap` does not allow a null key.
- `Map` is **not** a `Collection`. Use `keySet()` (a `Set` of keys), `values()` (a `Collection` of values) and `entrySet()` (a `Set` of entries) to get Collection-style views.

---

## 16. HashMap

The most used data structure in everyday Java. `HashMap` implements `Map` and lives in `java.util`.

### How it works (step by step)

For `map.put("Alice", 30)`:

1. Java calls `"Alice".hashCode()` to get an integer hash code.
2. The hash is "spread" with a bit shift (`hash ^ (hash >>> 16)`) to reduce collisions.
3. It is combined with `(capacity - 1)` using a bitwise AND to get a **bucket index** (a fast form of `hash % capacity`, which works because the capacity is always a power of two).
4. The entry is stored in that bucket of the internal array (the `table`).
5. If another key lands in the same bucket (a **collision**), the entries are chained together, and `.equals()` tells them apart.

### Capacity, load factor and resizing

- Default capacity: **16** buckets. Default load factor: **0.75**.
- When the map is more than 75% full (size > capacity × 0.75), it **doubles** its capacity and redistributes all entries.
- 0.75 is a space-versus-time trade-off: lower wastes memory, higher causes more collisions.

### Treeification (Java 8)

If one bucket's chain grows past **8** entries and the table has at least **64** buckets, that chain becomes a **Red-Black tree**, so the worst-case lookup is `O(log n)` instead of `O(n)`. When it shrinks below **6** entries it turns back into a linked list.

### The `hashCode` / `equals` contract

If you use your own class as a `HashMap` key, **override both `hashCode()` and `equals()` consistently**. `hashCode()` finds the bucket and `equals()` confirms the keys are logically the same. Overriding only one means equal objects can end up in different buckets and never be found.

| Operation | Time |
|---|---|
| `get()` / `put()` / `remove()` / `containsKey()` | `O(1)` average |
| Worst case before Java 8 | `O(n)` |
| Worst case Java 8+ | `O(log n)` |

### Declaration and constructors

```java
import java.util.HashMap;

HashMap<K, V> map = new HashMap<>();
HashMap<K, V> map = new HashMap<>(int initialCapacity);
HashMap<K, V> map = new HashMap<>(int initialCapacity, float loadFactor);
HashMap<K, V> map = new HashMap<>(Map<? extends K, ? extends V> m);
```

### Example

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        HashMap<String, Integer> ages = new HashMap<>();
        ages.put("Alice", 30);
        ages.put("Bob", 25);
        ages.put("Alice", 31);   // replaces the previous value for "Alice"

        for (Map.Entry<String, Integer> entry : ages.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
```

**Real-world use:** caching and memoisation, database indexing, counting frequencies (`HashMap<String, Integer>`), compiler symbol tables, web session storage, settings and feature flags.

---

## 17. LinkedHashMap

`LinkedHashMap` extends `HashMap`. It stores unique keys, may have one null key and multiple null values, is non-synchronised, and **maintains insertion order**. Default capacity is 16 and load factor 0.75.

```java
import java.util.LinkedHashMap;

LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
map.put("Java", 1);
map.put("Python", 2);
map.put("C++", 3);
System.out.println(map);   // {Java=1, Python=2, C++=3}  always in this order
```

### Bonus: an LRU cache

A constructor with an `accessOrder` flag set to `true` moves each accessed entry to the end. Combined with `removeEldestEntry()`, it becomes a **Least-Recently-Used cache**:

```java
LinkedHashMap<Integer, String> lruCache = new LinkedHashMap<>(16, 0.75f, true) {
    protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
        return size() > 3;   // keep only the 3 most recently used entries
    }
};
```

**Real-world use:** LRU caches (browser, database connection pools, CDNs), keeping JSON key order, and predictable iteration order for logs, tests and display.

---

## 18. TreeMap

`TreeMap` is a **Red-Black tree** implementation of `Map` that stores key-value pairs in **sorted order by key**. It implements `NavigableMap` and extends `AbstractMap`. Keys are unique, **no null key** (multiple null values are allowed), and it is non-synchronised.

```java
import java.util.TreeMap;

TreeMap<String, Integer> map = new TreeMap<>();
map.put("zebra", 1);
map.put("apple", 2);
map.put("monkey", 3);
System.out.println(map);   // {apple=2, monkey=3, zebra=1}  sorted by key
```

| Operation | Time | Why |
|---|---|---|
| `get()` / `put()` / `remove()` / `containsKey()` | `O(log n)` | Walks down a balanced Red-Black tree |

**Real-world use:** range queries (`headMap()`, `tailMap()`, `subMap()`), leaderboards or catalogues that must stay sorted by key, alphabetical reports.

---

## 19. Map family side by side

| | `HashMap` | `LinkedHashMap` | `TreeMap` |
|---|---|---|---|
| Order | None guaranteed | Insertion order | Sorted by key |
| Null keys | One allowed | One allowed | Not allowed |
| Backed by | Hash table | Hash table + linked list | Red-Black tree |
| `get` / `put` | `O(1)` average | `O(1)` average | `O(log n)` |
| Best for | Raw speed | Speed + predictable order | Sorted / range queries |

(`SortedMap` is the interface that defines the sorted contract that `TreeMap` fulfils.)

---

## Quick revision

- **List**: ordered, indexed, duplicates allowed. `ArrayList` = dynamic array (fast reads); `LinkedList` = doubly linked (fast ends); `Vector` = legacy synchronised; `Stack` = LIFO (prefer `ArrayDeque`).
- **Queue**: FIFO. `PriorityQueue` = by priority (binary heap, `O(log n)`). `Deque` / `ArrayDeque` = both ends, the modern stack and queue.
- Queue pairs: `add`/`offer`, `remove`/`poll`, `element`/`peek` (exception vs special value).
- **Set**: no duplicates. `HashSet` (fast, no order), `LinkedHashSet` (insertion order), `TreeSet` (sorted).
- **Map**: key-value pairs, unique keys, **not a Collection**. `HashMap` (fast), `LinkedHashMap` (insertion order / LRU), `TreeMap` (sorted keys).
- `HashMap`: hash → bucket → `equals()`; capacity 16, load factor 0.75, treeifies at 8 (Java 8+). Override `hashCode()` and `equals()` together.
