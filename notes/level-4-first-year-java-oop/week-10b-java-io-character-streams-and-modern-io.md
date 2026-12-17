# Week 10 (Part B): Java I/O: Character Streams, Modern I/O and Quick Reference

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Reader and Writer](#1-reader-and-writer-the-roots-of-character-streams)
2. [FileWriter](#2-filewriter)
3. [FileReader](#3-filereader)
4. [The charset trap](#4-the-charset-trap)
5. [BufferedWriter](#5-bufferedwriter)
6. [BufferedReader](#6-bufferedreader)
7. [Worked examples](#7-worked-examples)
8. [try-with-resources](#8-try-with-resources)
9. [java.nio.file](#9-a-quick-look-ahead-javaniofile)
10. [Master comparison table](#10-master-comparison-table)
11. [Which stream should I use?](#11-which-stream-should-i-use)
12. [Common mistakes](#12-common-mistakes-and-the-fix)
13. [Glossary](#13-glossary)
14. [Test yourself](#14-test-yourself)

---

## 1. Reader and Writer: the roots of character streams

- **`Writer`**: an abstract class for **writing character streams**.
- **`Reader`**: an abstract class for **reading character streams**.

They are the character world's equivalents of `OutputStream` and `InputStream`: same idea and shape, but working with **characters** instead of raw bytes.

| Byte-stream class | Character-stream equivalent | Difference |
|---|---|---|
| `OutputStream` (root) | `Writer` (root) | characters instead of bytes |
| `InputStream` (root) | `Reader` (root) | characters instead of bytes |
| `FileOutputStream` | `FileWriter` | writes text to a file |
| `FileInputStream` | `FileReader` | reads text from a file |
| `BufferedOutputStream` | `BufferedWriter` | buffered text writing, plus `newLine()` |
| `BufferedInputStream` | `BufferedReader` | buffered text reading, plus `readLine()` |

### Where the classes sit

```
Writer
├── OutputStreamWriter    the "bridge": turns characters into bytes using a charset
│   └── FileWriter        an OutputStreamWriter already connected to a file
└── BufferedWriter        adds a buffer and newLine()

Reader
├── InputStreamReader     the "bridge": turns bytes into characters using a charset
│   └── FileReader        an InputStreamReader already connected to a file
└── BufferedReader        adds a buffer and readLine()
```

(There are more, such as `PrintWriter`, `StringWriter` and `StringReader`, but these are the ones in your course.)

### Key methods

| Class | Key methods |
|---|---|
| `Writer` | `write(String s)`, `write(char[] c)`, `write(int c)` (one character), `flush()`, `close()` |
| `Reader` | `read()` (one character as an `int` from 0 to 65535, or **`-1`** at the end), `read(char[] buf)`, `close()` |

> **Bytes vs characters in the method itself:** `OutputStream.write(int)` uses only the **low 8 bits** (one byte, 0 to 255). `Writer.write(int)` uses the **low 16 bits** (one character, 0 to 65535). That bigger range is what lets character streams handle text from any language.

---

## 2. FileWriter

`FileWriter` writes **character-oriented data** to a file. Unlike `FileOutputStream`, it is **not required to convert the `String` into a byte array**. It can write a `String` directly.

```java
public static void write() {
    try {
        FileWriter fileWriter = new FileWriter("file-writer.txt");
        fileWriter.write("Writing into the file with file writer");
        fileWriter.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Result:** `file-writer.txt` contains `Writing into the file with file writer`.

### Line by line

1. `new FileWriter("file-writer.txt")` opens the file for writing (creating it, or erasing an existing one).
2. `write("...")` accepts the **String directly**. With `FileOutputStream` you needed `.getBytes()`. That one difference is why `FileWriter` exists.
3. `close()` releases the file.

Behind the scenes `FileWriter` converts your characters into bytes using a **character encoding** (see section 4).

> **Common mistake: `FileWriter` overwrites by default**, just like `FileOutputStream`. In a test, opening `new FileWriter("app.txt")` twice and writing `first run` then `second run` left only `second run`.

To **append**:

```java
try (FileWriter w = new FileWriter("app.txt", true)) {   // true = append
    w.write("appended\n");
}
```

---

## 3. FileReader

`FileReader` is **used to read data from a file**, the read-side counterpart of `FileWriter`.

> **A note on wording:** some course material says `FileReader` "returns data in byte format like `FileInputStream`". More precisely, `FileReader` reads bytes from the file and **decodes them into characters**. What `read()` gives you is a **character** (an `int` from 0 to 65535), not a raw byte. That is the real difference between `FileReader` and `FileInputStream`.

```java
public static void read() {
    try {
        FileReader fileReader = new FileReader("file-writer.txt");
        int i;
        while ((i = fileReader.read()) != -1) {
            System.out.print((char) i);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Output:**

```
Writing into the file with file writer
```

### Line by line

1. `new FileReader("file-writer.txt")` opens the existing file. If it does not exist, `FileNotFoundException` is thrown.
2. `fileReader.read()` returns the next **character** as an `int`, or `-1` at the end.
3. `while ((i = fileReader.read()) != -1)` assigns **and** tests in one step: read a character, store it in `i`, and loop until it is `-1`.
4. `(char) i` converts the `int` to a character so `print` shows letters.

> **Common mistake: this example never closes the reader.** There is no `fileReader.close()`, so the file stays open until the program ends or the garbage collector gets to it. In a real program that is a **resource leak**. Always close, or use try-with-resources.

**Real-world use:** configuration files, CSV, JSON, XML, source code, text reports, log parsers and word counters.

---

## 4. The charset trap

When `FileWriter` turns characters into bytes (and `FileReader` turns them back) it needs an **encoding (charset)** such as UTF-8.

### Characters are not bytes (measured)

| Text | Characters | Bytes in a UTF-8 file |
|---|---|---|
| `café` | 4 | 5 |
| `café, naïve, résumé` | 19 | 23 |

Every accented letter costs two bytes. That is why a character stream must **decode**, and must decode with the **same** encoding the file was written with.

### The trap

`new FileWriter("data.txt")` and `new FileReader("data.txt")` with no charset use the JVM's **default charset**. Before **Java 18**, that default depended on the operating system and locale, so a file written on one machine and read on another could come out **silently garbled**, with no error at all.

- Since **Java 18** (JEP 400) the default charset is **UTF-8 on every platform**.
- Code that runs on older Java versions, or on systems configured differently, can still hit the problem.
- The safest habit on any version: **say the charset explicitly.**

### Saying it explicitly

Since **Java 11**, `FileWriter` and `FileReader` accept a charset:

```java
import java.io.*;
import java.nio.charset.StandardCharsets;

try (Writer w = new FileWriter("notes.txt", StandardCharsets.UTF_8)) {
    w.write("café, naïve, résumé");
}

try (Reader r = new FileReader("notes.txt", StandardCharsets.UTF_8)) {
    int c;
    while ((c = r.read()) != -1) {
        System.out.print((char) c);
    }
}
```

On **any** Java version you can use the **bridge classes**:

```java
try (Writer w = new OutputStreamWriter(
        new FileOutputStream("notes.txt"), StandardCharsets.UTF_8)) {
    w.write("café, naïve, résumé");
}
```

> **The bridge classes:** `InputStreamReader` and `OutputStreamWriter` are the **bridge** between the byte world and the character world. They wrap a byte stream and convert using a charset you choose. `FileReader` is really `InputStreamReader` + `FileInputStream`; `FileWriter` is `OutputStreamWriter` + `FileOutputStream`.

---

## 5. BufferedWriter

`BufferedWriter` **provides buffering for `Writer` instances**, makes performance fast, **inherits `Writer`**, and writes single characters, arrays and strings efficiently. It is the character twin of `BufferedOutputStream`: it **wraps another `Writer`** (usually a `FileWriter`) and adds a buffer.

```java
public static void write() {
    try {
        BufferedWriter bufferedWriter =
                new BufferedWriter(new FileWriter("file-writer.txt"));
        bufferedWriter.write("Writing into the file with buffered writer");
        bufferedWriter.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

### Line by line

1. `new FileWriter(...)` is the raw stream that reaches the file, built **first**.
2. `new BufferedWriter( ... )` wraps it (the same inside-out Decorator pattern).
3. `write(...)` puts the text into the **memory buffer**.
4. `close()` **flushes** the buffer to the file and closes everything.

### Several lines with `newLine()`

```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter("file-writer.txt"))) {
    bw.write("Writing into the file with buffered writer");
    bw.newLine();
    bw.write("second line");
    bw.newLine();
    bw.write("third line");
} catch (IOException e) {
    e.printStackTrace();
}
```

**Result:**

```
Writing into the file with buffered writer
second line
third line
```

> **Why `newLine()` and not `"\n"`?** `newLine()` writes the correct **line separator for the operating system**: `\n` on Linux and macOS, `\r\n` on Windows. Hard-coding `"\n"` can give files that look wrong on other systems.

> **Same flush / close rule:** text written to a `BufferedWriter` sits in memory until it is flushed or closed. In a test, after `write("lost data")` the file was **0 bytes**, and after `flush()` it was **9 bytes**.

**Real-world use:** reports and exports written line by line (a CSV export is a loop of `write(...)` and `newLine()`), and log files.

---

## 6. BufferedReader

`BufferedReader` **reads text from a character-based input stream**, can read **line by line** with `readLine()`, and **inherits `Reader`**. It wraps another `Reader` (usually a `FileReader`), keeps a block of characters in memory so most reads are answered from memory, and adds `readLine()`.

```java
public static void read() {
    try {
        BufferedReader bufferedReader =
                new BufferedReader(new FileReader("file-writer.txt"));
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            System.out.println(line);
        }
        bufferedReader.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Output** (when the file holds the three lines above):

```
Writing into the file with buffered writer
second line
third line
```

### Line by line

1. The raw `FileReader` is built first, then wrapped in a `BufferedReader`.
2. `String line;` holds each line.
3. `readLine()` reads **one whole line** and returns it **without** the line-break characters. At the end of the file it returns **`null`**.
4. `while ((line = ...) != null)` reads a line, stores it in `line` and loops until `readLine()` returns `null`.
5. `System.out.println(line)` prints it. `println` adds back the line break that `readLine()` removed.
6. `close()` releases the file.

### `-1` or `null`?

| Method | Returns | At the end of the data |
|---|---|---|
| `FileInputStream.read()` | an `int` (a byte, 0 to 255) | **`-1`** |
| `FileReader.read()` | an `int` (a character) | **`-1`** |
| `BufferedReader.readLine()` | a `String` (a whole line) | **`null`** |

`read()` returns an `int` and no real byte or character can be `-1`, so `-1` is the safe signal. `readLine()` returns a `String`, and `null` is the natural "nothing here" value. Mixing them up (testing `readLine()` against `-1`, or `read()` against `null`) is one of the most common beginner mistakes.

### Reading from the keyboard

`BufferedReader` wraps **any** `Reader`. To read what a user types, wrap `System.in` (a byte stream) in a bridge class first:

```java
BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
System.out.print("Your name: ");
String name = keyboard.readLine();
System.out.println("Hello, " + name + "!");
```

Three layers, each with one job: `System.in` supplies **bytes** → `InputStreamReader` turns them into **characters** → `BufferedReader` adds **buffering and `readLine()`**. `readLine()` can throw `IOException`, so this code must be inside `try/catch` or a method that declares `throws IOException`. (`Scanner` is another popular way to read keyboard input.)

**Real-world use:** reading CSV, log and config files line by line, console programs, and reading a big text file without loading it all at once (only one line is in memory at a time).

---

## 7. Worked examples

### Example A: write a file, then read it back

The complete pattern: **wrap, act, close** for writing, then **wrap, loop, close** for reading.

```java
import java.io.*;

public class TextFileDemo {
    public static void main(String[] args) {
        String fileName = "log.txt";

        // WRITE
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("Hello");
            writer.newLine();
            writer.write("second line");
            writer.newLine();
            writer.write("third line");
        } catch (IOException e) {
            e.printStackTrace();
        }

        // READ IT BACK
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

**Output:**

```
Hello
second line
third line
```

```mermaid
flowchart LR
    A["1. Open + wrap writer"] --> B["2. write + newLine"] --> C["3. Close (flushes)"]
    C --> D["4. Open + wrap reader"] --> E["5. Loop until null"] --> F["6. Close"]
```

Step 3 must finish **before** the reading half starts, or the reader could find an empty file.

**Try it:**

- Delete the two `newLine()` calls. It prints one long line: `Hellosecond linethird line`.
- Use `new FileWriter(fileName, true)` and run twice. The file keeps growing.
- Delete the write block and run in a fresh folder. You get `FileNotFoundException`.

### Example B: filter a log file

Copy only the lines containing `ERROR` from `server.log` into `errors.log`.

`server.log`:

```
INFO  server started
ERROR disk almost full
INFO  request handled
ERROR timeout while connecting
```

```java
try (BufferedReader in = new BufferedReader(new FileReader("server.log"));
     BufferedWriter out = new BufferedWriter(new FileWriter("errors.log"))) {
    String line;
    while ((line = in.readLine()) != null) {
        if (line.contains("ERROR")) {
            out.write(line);
            out.newLine();
        }
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

`errors.log` afterwards:

```
ERROR disk almost full
ERROR timeout while connecting
```

It reads **one line at a time**, so it would handle a log with millions of lines. `readLine()` strips the line break, so `newLine()` puts one back. Both streams are in the `try ( ... )` header, so both close automatically, and closing `out` flushes the last buffered lines.

### Example C: number the lines of a file

```java
try (BufferedReader reader = new BufferedReader(new FileReader("log.txt"))) {
    String line;
    int number = 1;
    while ((line = reader.readLine()) != null) {
        System.out.println(number + ": " + line);
        number++;
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

**Output:**

```
1: Hello
2: second line
3: third line
```

Once you own the read-until-`null` loop, new tasks only change what happens **inside** it.

---

## 8. try-with-resources

### The problem with `close()` at the end of `try`

```java
try {
    FileReader reader = new FileReader("data.txt");
    // ... use the reader ...
    reader.close();          // <-- the ONLY place the file gets closed
} catch (IOException e) {
    e.printStackTrace();
}
```

If an exception is thrown anywhere before that `close()`, it is **skipped** and the file stays open (a **resource leak**). For buffered output it is worse: bytes still in the buffer are lost.

### The old fix: `finally`

```java
BufferedReader reader = null;
try {
    reader = new BufferedReader(new FileReader("data.txt"));
    System.out.println(reader.readLine());
} catch (IOException e) {
    e.printStackTrace();
} finally {
    try {
        if (reader != null) reader.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

It works, but needs a `null` check and a second `try/catch` just to close.

### The modern fix: try-with-resources (Java 7+)

```java
try (BufferedReader reader = new BufferedReader(new FileReader("data.txt"))) {
    System.out.println(reader.readLine());
} catch (IOException e) {
    e.printStackTrace();
}
```

### The rules

- Declare the resource in the **parentheses after `try`**. It must implement `AutoCloseable` (every stream, reader and writer here does).
- Java calls `close()` **automatically when the block ends**, whether normally **or because of an exception**.
- Several resources are separated by `;` and closed in **reverse order** (last opened, first closed).
- The resource variable exists **only inside** the `try` block.
- Resources are closed **before** any `catch` block runs.
- No `finally` is needed just for closing.
- Close only the **outermost** wrapper; closing the `BufferedReader` also closes the `FileReader` inside.
- If both the body and `close()` throw, the body's exception is the main one and the other is attached as a **suppressed** exception (`getSuppressed()`).

### Watch it happen

```java
class Res implements AutoCloseable {
    final String n;
    Res(String n) { this.n = n; System.out.println("open " + n); }
    public void close() { System.out.println("close " + n); }
}
```

```java
try (Res a = new Res("A"); Res b = new Res("B")) {
    System.out.println("body");
}
```

```
open A
open B
body
close B
close A
```

With an exception inside the block, the resource is closed **before** the `catch` runs:

```java
try (Res a = new Res("A2")) {
    throw new RuntimeException("boom");
} catch (RuntimeException e) {
    System.out.println("caught " + e.getMessage());
}
```

```
open A2
close A2
caught boom
```

| | `close()` at the end of `try` | try-with-resources |
|---|---|---|
| Closed if an exception is thrown? | **No** (unless you add `finally`) | **Always** |
| Amount of code | short, but unsafe | short **and** safe |
| Available since | always | Java 7 |
| Good for | learning, and matching course examples | what to write in real code |

The `close()`-at-the-end style is valid Java and works. It just does not protect you when something fails. Learn it for your course, but **write try-with-resources in your own code**.

---

## 9. A quick look ahead: `java.nio.file`

Since Java 7 there is also **`java.nio.file`** ("NIO.2"), built around `Path` and the `Files` helper class. For everyday whole-file jobs it is much shorter:

```java
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

Path path = Path.of("notes.txt");     // Java 11+ (older code: Paths.get("notes.txt"))

// write a whole String to a file (Java 11+)
Files.writeString(path, "Hello NIO\nsecond line\nthird line\n");

// read the whole file back as one String (Java 11+)
String text = Files.readString(path);

// or as a list of lines
List<String> lines = Files.readAllLines(path);
// -> [Hello NIO, second line, third line]

// or stream the lines lazily, one at a time
try (Stream<String> s = Files.lines(path)) {
    s.forEach(System.out::println);
}

// copy a file in one call
Files.copy(path, Path.of("notes-copy.txt"), StandardCopyOption.REPLACE_EXISTING);
```

You can also get the same `BufferedReader` / `BufferedWriter` from `Files`:

```java
try (BufferedWriter w = Files.newBufferedWriter(Path.of("nio2.txt"))) {
    w.write("Hello");
    w.newLine();
    w.write("NIO");
}

try (BufferedReader r = Files.newBufferedReader(Path.of("nio2.txt"))) {
    String line;
    while ((line = r.readLine()) != null) {
        System.out.println(line);
    }
}
```

- These methods use **UTF-8 by default**, which avoids the charset trap.
- `readString` and `readAllLines` load the **whole file into memory**. Great for small files, wrong for huge ones. `Files.lines()` and `newBufferedReader()` work piece by piece. `Files.lines()` keeps the file open, so use it inside try-with-resources.
- `Path.of`, `Files.readString` and `Files.writeString` need **Java 11 or newer**.
- This is **not** the channel / buffer / selector part of NIO, which is a different, more advanced non-blocking I/O API.

| Situation | Reach for |
|---|---|
| Course labs and exam questions | the `java.io` classes above |
| Read or write a small text file in one go | `Files.readString` / `Files.writeString` / `Files.readAllLines` |
| Process a large text file line by line | `BufferedReader` (or `Files.lines`) |
| Copy a file | `Files.copy`, or the chunk loop from Part A |
| Binary data with full control | `FileInputStream` / `FileOutputStream`, buffered |

---

## 10. Master comparison table

| Class | Family | Direction | Talks to / wraps | Buffered? | End-of-data signal | Best for |
|---|---|---|---|---|---|---|
| `FileOutputStream` | Byte | Write | a file | No | n/a | raw binary output |
| `FileInputStream` | Byte | Read | a file | No | `read()` returns `-1` | raw binary input |
| `BufferedOutputStream` | Byte | Write | wraps any `OutputStream` | Yes | n/a | fast binary output |
| `BufferedInputStream` | Byte | Read | wraps any `InputStream` | Yes | `read()` returns `-1` | fast binary input |
| `FileWriter` | Character | Write | a file | No (wrap it) | n/a | simple text output |
| `FileReader` | Character | Read | a file | No (wrap it) | `read()` returns `-1` | simple text input |
| `BufferedWriter` | Character | Write | wraps any `Writer` | Yes | n/a | fast text output, `newLine()` |
| `BufferedReader` | Character | Read | wraps any `Reader` | Yes | `readLine()` returns `null` | line-by-line text input |
| `OutputStreamWriter` | Bridge | Write | wraps a byte `OutputStream` | n/a | n/a | choosing the charset |
| `InputStreamReader` | Bridge | Read | wraps a byte `InputStream` | n/a | `read()` returns `-1` | choosing the charset; keyboard input |

`FileWriter` / `FileReader` convert between characters and bytes through a small internal byte buffer, but the **characters themselves are not buffered**. The Java documentation advises wrapping them in `BufferedWriter` / `BufferedReader` "for top efficiency".

### Methods at a glance

| Task | Byte streams | Character streams |
|---|---|---|
| Write one unit | `write(int)`: one byte (low 8 bits) | `write(int)`: one character (low 16 bits) |
| Write many | `write(byte[])`, `write(byte[], off, len)` | `write(String)`, `write(char[])` |
| Write a line break | write the bytes yourself | `bufferedWriter.newLine()` |
| Read one unit | `read()` → `int` or `-1` | `read()` → `int` or `-1` |
| Read many | `read(byte[])` → count or `-1`; `readAllBytes()` | `read(char[])` → count or `-1` |
| Read a whole line | not available | `bufferedReader.readLine()` → `String` or `null` |
| Force buffered data out | `flush()` | `flush()` |
| Release the resource | `close()` | `close()` |

---

## 11. Which stream should I use?

```
Is the data text a person could open and read?
│
├── YES  →  character streams
│     ├── reading  →  new BufferedReader(new FileReader("file.txt"))     then readLine() until null
│     └── writing  →  new BufferedWriter(new FileWriter("file.txt"))     then write() + newLine()
│
└── NO (image, audio, zip, mixed binary)  →  byte streams
      ├── reading  →  new BufferedInputStream(new FileInputStream("file.bin"))     read() until -1
      └── writing  →  new BufferedOutputStream(new FileOutputStream("file.bin"))   write(...)
```

More questions to ask:

- **Need a specific encoding?** → `FileReader` / `FileWriter` with `StandardCharsets.UTF_8` (Java 11+), or `InputStreamReader` / `OutputStreamWriter`.
- **Overwrite or append?** → the default overwrites; pass `true` as the second argument to append.
- **Reading the keyboard?** → `new BufferedReader(new InputStreamReader(System.in))`.
- **Small file, whole thing at once?** → `Files.readString(...)` / `Files.readAllLines(...)`.
- **Huge file?** → read in chunks (bytes) or line by line (text), never `readAllBytes()`.
- **Always:** close with try-with-resources.

---

## 12. Common mistakes (and the fix)

| Mistake | What goes wrong | Fix |
|---|---|---|
| Forgetting `close()` or `flush()` | resource leak; buffered output may never reach the file (a test left a **0-byte** file) | try-with-resources |
| Mixing up `-1` and `null` | `readLine()` compared with `-1`, or `read()` compared with `null`, does not compile | `read()` → `-1`; `readLine()` → `null` |
| Storing `read()` in a `byte` or `char` | a `byte` turns 255 into `-1` and the loop stops early; a `char` can never equal `-1`, so the loop never ends | store the result in an **`int`** |
| `(char)` on bytes of non-English text | wrong characters (`é` became two wrong characters) | use a `Reader` with an explicit charset |
| Opening `FileOutputStream` / `FileWriter` when you meant to append | the existing file is erased | add `true` as the second argument |
| Ignoring the charset | text garbled across machines or older Java versions | say `UTF-8` explicitly |
| `out.write(chunk)` instead of `out.write(chunk, 0, n)` | stale leftover bytes get copied | write only the `n` bytes you read |
| Relative path from the wrong folder | `FileNotFoundException` even though the file exists somewhere | relative paths start at the program's **working directory**; print `new File("abc.txt").getAbsolutePath()` |
| `readAllBytes()` / `readAllLines()` on a huge file | whole file loaded into memory; possible `OutOfMemoryError` | read in chunks or line by line |
| Not handling `IOException` | compile error: unreported exception | `try/catch`, or declare `throws IOException` |
| Wrapping the wrong way round | `new FileReader(new BufferedReader(...))` does not compile | build the raw stream first, then wrap **outward** |
| Reading a file before the writer has closed | the reader may see an empty or partial file | close (or flush) the writer first |

---

## 13. Glossary

| Term | Meaning |
|---|---|
| **Stream** | a sequence of data flowing in one direction |
| **Input / output stream** | reads data from a source / writes data to a destination, from your **program's** point of view |
| **Byte stream** | reads and writes raw 8-bit bytes (`InputStream` / `OutputStream`) |
| **Character stream** | reads and writes text characters (`Reader` / `Writer`) |
| **Charset / encoding** | the rule for converting between characters and bytes, such as UTF-8 |
| **Buffer** | a block of memory holding data temporarily so there are fewer slow operations |
| **Flush** | push buffered data out to its destination right now |
| **System call** | a request from your program to the operating system, such as reading from disk |
| **Decorator pattern** | wrapping an object to add a feature while keeping the same interface (`Buffered*` around `File*`) |
| **EOF (end of file)** | where no more data can be read: `-1` from `read()`, `null` from `readLine()` |
| **Resource leak** | failing to release something that was opened, such as a file |
| **Checked exception** | an exception the compiler forces you to catch or declare, such as `IOException` |
| **try-with-resources** | a `try` that closes its resources automatically (Java 7+) |
| **Serialization** | saving a whole object as bytes (`ObjectOutputStream`) |

---

## 14. Test yourself

Cover the answers and try each question.

**Q1. What is the difference between an `InputStream` and a `Reader`?**

<details><summary>Answer</summary>
An `InputStream` reads raw <b>bytes</b> and works for any data. A `Reader` reads <b>characters</b>: it decodes bytes into text using a charset, so it is for text only.
</details>

**Q2. Why does `fileOutputStream.write(65)` put the letter `A` in the file?**

<details><summary>Answer</summary>
`write(int)` writes one <b>byte</b> with that value. 65 is the ASCII code of `A`, so a text viewer shows `A`. The file does not contain the characters "6" and "5".
</details>

**Q3. What does `read()` return at the end of a file? What does `readLine()` return?**

<details><summary>Answer</summary>
`read()` returns <b>-1</b>. `readLine()` returns <b>null</b>.
</details>

**Q4. Why does `read()` return an `int` instead of a `byte`?**

<details><summary>Answer</summary>
All 256 byte values are real data, so no byte value is left to mean "the end". Returning an `int` lets -1, impossible for a real byte, be the end-of-file signal.
</details>

**Q5. Why is `new BufferedReader(new FileReader("f.txt"))` written inside-out, and what design pattern is it?**

<details><summary>Answer</summary>
You build the raw stream first and then wrap it to add a feature. That is the <b>Decorator pattern</b>: the buffered class adds buffering around the file class while still being a `Reader`.
</details>

**Q6. What can happen if you forget to close a `BufferedWriter`?**

<details><summary>Answer</summary>
The text may stay in the memory buffer and never reach the file (in a test the file stayed empty), and the file handle leaks.
</details>

**Q7. How do you append to a file instead of overwriting it?**

<details><summary>Answer</summary>
Pass `true` as the second constructor argument: `new FileWriter("f.txt", true)` or `new FileOutputStream("f.txt", true)`.
</details>

**Q8. When would you choose `FileInputStream` over `FileReader`?**

<details><summary>Answer</summary>
For binary data (images, audio, archives) or whenever you need the exact raw bytes. Use `FileReader` only for text.
</details>

**Q9. What does `InputStreamReader` do?**

<details><summary>Answer</summary>
It is a <b>bridge</b>: it wraps a byte `InputStream` and decodes the bytes into characters using a charset. For example, `new InputStreamReader(System.in)` turns keyboard bytes into characters.
</details>

**Q10. What is the advantage of try-with-resources over `close()` at the end of the `try` block?**

<details><summary>Answer</summary>
The stream is closed <b>automatically, even if an exception is thrown</b>, with far less code than a `finally` block. With several resources they close in reverse order.
</details>

**Q11. A file contains the two letters `AB`. What does `System.out.println(in.read());` print for the first call?**

<details><summary>Answer</summary>
<b>65</b>. `read()` returns the byte's value as an `int`, not the letter. Cast it with `(char)` to see `A`.
</details>

**Q12. What does `abc.txt` contain after this code runs?**

```java
try (FileWriter w = new FileWriter("abc.txt")) { w.write("one"); }
try (FileWriter w = new FileWriter("abc.txt")) { w.write("two"); }
```

<details><summary>Answer</summary>
Just <b>two</b>. Opening a `FileWriter` without `true` erases the existing file, so the second block overwrote the first.
</details>

---

## Quick revision

- Character streams: `Writer` / `Reader`; `FileWriter` writes a `String` directly (no `getBytes()`).
- `FileWriter` / `FileReader` convert bytes and characters with a **charset**. Say `UTF-8` explicitly (Java 18+ defaults to UTF-8).
- `InputStreamReader` / `OutputStreamWriter` are the **bridge** between bytes and characters.
- `BufferedWriter` adds `newLine()`; `BufferedReader` adds `readLine()` (returns **`null`** at the end).
- `read()` → `-1`, `readLine()` → `null`. Store `read()` in an **`int`**.
- Keyboard: `new BufferedReader(new InputStreamReader(System.in))`.
- **Always** use try-with-resources: auto-closes, even on exceptions, in reverse order.
- Small files: `Files.readString` / `writeString` / `readAllLines`; big files: line by line or in chunks.
