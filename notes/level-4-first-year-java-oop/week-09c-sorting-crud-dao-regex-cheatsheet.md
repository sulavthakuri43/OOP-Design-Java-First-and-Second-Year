# Week 9 (Part C): Sorting, Searching, CRUD, DAO, Regex and Cheat Sheet

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Collections.sort()](#1-collectionssort)
2. [Comparable vs Comparator](#2-comparable-vs-comparator)
3. [Collections.binarySearch()](#3-collectionsbinarysearch)
4. [CRUD operations with ArrayList](#4-crud-operations-with-arraylist)
5. [The DAO pattern](#5-the-dao-data-access-object-pattern)
6. [Regular expressions](#6-regular-expressions-regex)
7. [Master comparison table](#7-master-comparison-table)
8. [Decision guide](#8-decision-guide)

---

## 1. `Collections.sort()`

`Collections.sort()` sorts a `List`. All elements must be **mutually comparable**. It has two overloads:

| Overload | Behaviour |
|---|---|
| `sort(List list)` | Sorts into **ascending** order using the elements' natural ordering |
| `sort(List list, Comparator c)` | Sorts in the order defined by the comparator |

**Natural order**

```java
List<String> names = new ArrayList<>(List.of("Charlie", "Alice", "Bob"));
Collections.sort(names);
System.out.println(names);   // [Alice, Bob, Charlie]
```

**Descending order**

```java
Collections.sort(names, Collections.reverseOrder());
System.out.println(names);   // [Charlie, Bob, Alice]
```

Sorting costs `O(n log n)`. Real-world use: sorting search results by price or rating, leaderboards by score, logs by timestamp.

---

## 2. Comparable vs Comparator

| `Comparable` | `Comparator` |
|---|---|
| Defined **inside the class** with `compareTo()` | Defined **outside the class** as a separate object with `compare()` |
| The class's one "natural" ordering | You can write as many as you want |
| Example: `Student implements Comparable<Student>` sorting by ID by default | Example: a separate `SortByGrade` comparator used only when needed |

```java
class Student implements Comparable<Student> {
    int id;
    String name;
    int grade;

    Student(int id, String name, int grade) {
        this.id = id;
        this.name = name;
        this.grade = grade;
    }

    @Override
    public int compareTo(Student other) {          // natural order: by id
        return Integer.compare(this.id, other.id);
    }
}

// A separate ordering: by grade, highest first
Comparator<Student> byGrade = (a, b) -> Integer.compare(b.grade, a.grade);

Collections.sort(students);            // uses compareTo (by id)
Collections.sort(students, byGrade);   // uses the comparator (by grade)
```

---

## 3. `Collections.binarySearch()`

Returns the **position** of an object in a **sorted** list. Two overloads:

```java
public static int binarySearch(List list, Object key)
public static int binarySearch(List list, Object key, Comparator c)
```

> **The one rule:** the list **must already be sorted** (usually with `Collections.sort()`). On an unsorted list the result is undefined and may silently be wrong. **Sort first, search second.**

```java
List<Integer> nums = new ArrayList<>(List.of(5, 1, 9, 3));
Collections.sort(nums);                                  // [1, 3, 5, 9]  must sort first
int index = Collections.binarySearch(nums, 5);
System.out.println(index);                               // 2
```

- Time: `O(log n)`. Each comparison removes half of the remaining candidates.
- If the key is **not found**, it returns `-(insertion point) - 1`, a negative number that tells you where the element should be inserted to keep the list sorted.

---

## 4. CRUD operations with ArrayList

**CRUD** = **C**reate, **R**ead, **U**pdate, **D**elete. Almost every "list management" feature (shopping cart, to-do list, admin panel) is some mix of these four.

| Operation | `ArrayList` method |
|---|---|
| **Create** | `add(E e)` |
| **Read** | `get(int index)` |
| **Update** | `set(int index, E element)` |
| **Delete** | `remove(int index)` |

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        ArrayList<String> list = new ArrayList<>();

        // Create
        list.add("Java");
        list.add("Python");
        list.add("C++");
        System.out.println(list);          // [Java, Python, C++]

        // Read
        System.out.println(list.get(0));   // Java

        // Update
        list.set(0, "JavaScript");
        System.out.println(list);          // [JavaScript, Python, C++]

        // Delete
        System.out.println("before removal");
        System.out.println(list);          // [JavaScript, Python, C++]
        list.remove(0);
        System.out.println("after removal");
        System.out.println(list);          // [Python, C++]
    }
}
```

---

## 5. The DAO (Data Access Object) pattern

### What problem it solves

The **DAO pattern** separates **low-level data access** (talking to a database, file or XML source) from **high-level business logic**. Instead of scattering SQL queries or file code everywhere, all data access goes through one dedicated layer, the DAO.

Either side can change independently. You could swap MySQL for PostgreSQL, or a database for an in-memory store, and as long as the DAO interface stays the same, the rest of the app does not change.

### The three participants

| Participant | Role |
|---|---|
| **DAO interface** | Defines the standard operations on a model object (or objects) |
| **DAO concrete class** | Implements the interface and actually gets data from the data source (database, XML, etc.) |
| **Model / value object** | A simple **POJO** (Plain Old Java Object) with getters and setters that carries the data |

### Student example

```java
// Model / value object
public class Student {
    private int id;
    private String name;

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}

// DAO interface: the contract
public interface StudentDao {
    void addStudent(Student s);
    Student getStudent(int id);
    List<Student> getAllStudents();
    void updateStudent(Student s);
    void deleteStudent(int id);
}

// Concrete DAO: the data access logic lives here (an in-memory list for practice)
public class StudentDaoImpl implements StudentDao {
    private List<Student> students = new ArrayList<>();

    public void addStudent(Student s) { students.add(s); }

    public Student getStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    public List<Student> getAllStudents() { return students; }

    public void updateStudent(Student s) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == s.getId()) {
                students.set(i, s);
                return;
            }
        }
    }

    public void deleteStudent(int id) {
        students.removeIf(s -> s.getId() == id);
    }
}
```

A demo class then uses only `StudentDao`:

```java
StudentDao dao = new StudentDaoImpl();     // program to the interface
dao.addStudent(new Student(1, "Sulav"));
System.out.println(dao.getStudent(1).getName());
```

This is the ADT-vs-implementation idea from earlier, applied to your own design: `StudentDao` is the contract, `StudentDaoImpl` is one way to fulfil it.

### DAO today

DAO is a cornerstone of real Java applications, usually used with Spring, Hibernate or JPA (it also works with plain JDBC). In Spring it has largely evolved into the **Repository pattern** (Spring Data JPA), where CRUD methods are generated for you. A classic DAO usually maps to one table with hand-written queries, while a repository is a higher-level abstraction.

**Benefits:** business logic stays independent of how data is stored; you can swap in a fake in-memory DAO for **unit tests**; changing the data source mostly means rewriting only the DAO's concrete class.

---

## 6. Regular expressions (regex)

A **regular expression** is a sequence of characters that forms a **search pattern**. It can be a single character or a complex pattern, used for text searching and replacing, and for grouping strings by a pattern. In Java it lives in the `java.util.regex` package.

### Key classes

| Class | Role |
|---|---|
| `Pattern` | A compiled representation of a regular expression (the most important class) |
| `Matcher` | The engine that performs match operations on text by interpreting a `Pattern` |
| `PatternSyntaxException` | An **unchecked** exception thrown when the regex syntax is invalid |

```java
import java.util.regex.*;

public class Main {
    public static void main(String[] args) {
        String email = "student@gmail.com";
        boolean valid = Pattern.matches(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email);
        System.out.println(valid);   // true
    }
}
```

> **Reminder:** never compare `String` objects with `==`. It checks whether two references point to the **same object**, not whether the **content** is equal. Use `.equals()` (or `.equalsIgnoreCase()`).

### Character classes

| Pattern | Matches |
|---|---|
| `[abc]` | `a`, `b` or `c` |
| `[^abc]` | Any character **except** `a`, `b`, `c` |
| `[a-z]` | Any lowercase letter |
| `[A-Z]` | Any uppercase letter |
| `[a-zA-Z]` | Any letter |
| `[0-9]` | Any digit |

### Quantifiers

| Pattern | Meaning |
|---|---|
| `X?` | `X` occurs 0 or 1 times |
| `X+` | `X` occurs 1 or more times |
| `X*` | `X` occurs 0 or more times |
| `X{n}` | `X` occurs exactly `n` times |
| `X{n,}` | `X` occurs `n` or more times |
| `X{y,z}` | `X` occurs at least `y` times but **not more than** `z` times |

### Real-world use

Email, password-strength and phone-number validation, domain checks, form-input validation, search-and-replace in editors, and log-file parsing.

---

## 7. Master comparison table

| Structure | Implements | Backed by | Duplicates | Nulls | Synchronised | Access | Search | Insert / delete | Best for |
|---|---|---|---|---|---|---|---|---|---|
| **ArrayList** | List | Dynamic array | Yes | Yes | No | `O(1)` | `O(n)` | `O(1)` end / `O(n)` middle | Fast reads, index access |
| **LinkedList** | List, Deque | Doubly linked nodes | Yes | Yes | No | `O(n)` | `O(n)` | `O(1)` ends | Frequent insert / delete at ends |
| **Vector** | List | Dynamic array | Yes | Yes | **Yes** | `O(1)` | `O(n)` | `O(1)` end / `O(n)` middle | Legacy, avoid in new code |
| **Stack** | List (extends Vector) | Dynamic array | Yes | Yes | **Yes** | `O(1)` top | `O(n)` | `O(1)` top | LIFO (or prefer `ArrayDeque`) |
| **ArrayDeque** | Deque, Queue | Circular resizable array | Yes | **No** | No | `O(1)` ends | `O(n)` | `O(1)` ends | Modern stack / queue |
| **PriorityQueue** | Queue | Binary heap | Yes | **No** | No | n/a | `O(n)` | `O(log n)` | Priority-ordered processing |
| **HashSet** | Set | Hash table | **No** | 1 null | No | n/a | `O(1)` avg | `O(1)` avg | Fast uniqueness / membership |
| **LinkedHashSet** | Set | Hash table + linked list | **No** | 1 null | No | n/a | `O(1)` avg | `O(1)` avg | Unique + insertion order |
| **TreeSet** | Set, SortedSet | Red-Black tree | **No** | **No** | No | n/a | `O(log n)` | `O(log n)` | Unique + always sorted |
| **HashMap** | Map | Hash table | Keys: no | 1 null key, many null values | No | `O(1)` avg | `O(1)` avg | `O(1)` avg | General key → value |
| **LinkedHashMap** | Map | Hash table + linked list | Keys: no | 1 null key, many null values | No | `O(1)` avg | `O(1)` avg | `O(1)` avg | Key → value + insertion / LRU order |
| **TreeMap** | Map, SortedMap | Red-Black tree | Keys: no | No null key, many null values | No | `O(log n)` | `O(log n)` | `O(log n)` | Sorted key → value, range queries |

---

## 8. Decision guide

| I need... | Use |
|---|---|
| An ordered list, mostly reading by index | `ArrayList` |
| An ordered list, mostly adding / removing at the ends | `ArrayDeque` (or `LinkedList`) |
| Strict **LIFO** | `ArrayDeque` (modern) or `Stack` (classic) |
| Strict **FIFO** | `ArrayDeque` as a queue, or `LinkedList` |
| Processing by **priority**, not arrival order | `PriorityQueue` |
| **No duplicates**, order does not matter | `HashSet` |
| No duplicates, **insertion order** kept | `LinkedHashSet` |
| No duplicates, **always sorted** | `TreeSet` |
| Fast **key → value** lookup, order does not matter | `HashMap` |
| Key → value lookup with **insertion order** (or an LRU cache) | `LinkedHashMap` |
| Key → value lookup **sorted by key** | `TreeMap` |

**Two questions to ask whenever you pick a structure:**

1. What operation will I perform **most often** on this data?
2. What is the **time complexity** of that operation for each structure that could hold it?

---

## Quick revision

- `Collections.sort(list)` = natural order, `O(n log n)`; `sort(list, comparator)` = custom order.
- `Comparable` (`compareTo`, inside the class, one natural order) vs `Comparator` (`compare`, separate, many orders).
- `binarySearch` needs a **sorted** list, is `O(log n)`, and returns `-(insertion point) - 1` if not found.
- CRUD on `ArrayList`: `add` / `get` / `set` / `remove`.
- DAO = interface + concrete class + model object; separates data access from business logic.
- Regex: `Pattern`, `Matcher`, `PatternSyntaxException`; `X{y,z}` means between `y` and `z` times (inclusive); use `.equals()`, never `==`, for strings.
- Pick the structure by the operation you do most often.
