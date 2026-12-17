# Week 10 (Part A): Java I/O: Streams, Byte Streams and Buffering

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Study map](#1-study-map)
2. [What is Java I/O?](#2-what-is-java-io)
3. [What is a stream?](#3-what-is-a-stream)
4. [Input vs output](#4-input-vs-output)
5. [Byte streams vs character streams](#5-byte-streams-vs-character-streams)
6. [OutputStream: root of byte output](#6-outputstream-the-root-of-byte-output)
7. [InputStream: root of byte input](#7-inputstream-the-root-of-byte-input)
8. [FileOutputStream](#8-fileoutputstream)
9. [FileInputStream](#9-fileinputstream)
10. [Worked example: byte write and read](#10-worked-example-byte-level-write-and-read)
11. [Buffers and why they matter](#11-what-is-a-buffer-and-why-does-it-matter)
12. [BufferedOutputStream](#12-bufferedoutputstream)
13. [BufferedInputStream](#13-bufferedinputstream)
14. [Worked example: copying a file](#14-worked-example-copying-a-file)
15. [Quick revision](#quick-revision)

---

## 1. Study map

Everything in file I/O (`java.io`) descends from **four root classes**:

| | Reads (input) | Writes (output) |
|---|---|---|
| **Bytes** (any data) | `InputStream` | `OutputStream` |
| **Characters** (text) | `Reader` | `Writer` |

Every file class comes as a **pair: raw + buffered**.

| Family | Raw stream (talks to the file) | Buffered wrapper (makes it fast) |
|---|---|---|
| Byte output | `FileOutputStream` | `BufferedOutputStream` |
| Byte input | `FileInputStream` | `BufferedInputStream` |
| Character output | `FileWriter` | `BufferedWriter` |
| Character input | `FileReader` | `BufferedReader` |

The raw stream reaches the file. The buffered wrapper goes around it and adds **speed** (and, for text, `readLine()` and `newLine()`). The key idea of this week: **wrap a raw stream in a buffered one.**

### Eight ideas to take away

1. A **stream** is data flowing in one direction. **Input** = into your program, **output** = out of it.
2. Two families: **byte streams** (`InputStream` / `OutputStream`) for any data, and **character streams** (`Reader` / `Writer`) for text.
3. `File*` classes talk to files. `Buffered*` classes wrap another stream to make it fast.
4. Wrapping is written **inside-out**: `new BufferedReader(new FileReader("f.txt"))`.
5. End of data: `read()` returns **`-1`**; `readLine()` returns **`null`**.
6. **Always close** (or use try-with-resources). Buffered output may never reach the file if it is not flushed or closed.
7. `FileOutputStream` and `FileWriter` **overwrite** by default. Pass `true` as the second argument to **append**.
8. For text, mind the **character encoding**. Say `UTF-8` explicitly when it matters.

---

## 2. What is Java I/O?

**I/O** = **Input/Output**: getting data **into** your program (input) and **out of** it (output). Without it a program cannot open a saved file, take user input, receive network data or keep its results.

Java I/O is used to **process the input and produce the output**. It uses the concept of a **stream** to make I/O operations fast, and the **`java.io` package** contains all the classes for input and output, accessing information on **disks, the file system, the network or memory**.

**Why its own package?** Reading a file, the keyboard and a network connection are three very different jobs at the operating-system level. Java hides the differences behind **one model: the stream**. Learn it once and it works for files, keyboards, sockets and memory.

**Real-world use:** loading settings or save files, uploading and downloading in web apps, command-line tools that process text files.

---

## 3. What is a stream?

A **stream** is a **sequence of data**, composed of **bytes**. It is called a stream because it is like a stream of water: data flows past in order, one piece after another, in one direction.

```mermaid
flowchart LR
    S[Source: file, keyboard, socket] --> IS[InputStream]
    IS --> A[Your application]
    A --> OS[OutputStream]
    OS --> D[Destination: file, screen, socket]
```

### The three streams Java creates automatically

| Stream | What it is | Java type | Purpose |
|---|---|---|---|
| `System.out` | standard output | `PrintStream` | prints normal output to the console |
| `System.in` | standard input | `InputStream` | reads what the user types |
| `System.err` | standard error | `PrintStream` | prints error messages, kept separate from normal output |

- `System.out.println(...)` is just a method call on a stream object.
- `System.err` is separate so errors can be redirected elsewhere (for example `java Program 2> errors.log`).
- Streams are **sequential** (data comes out in the order it went in) and **blocking** (a call such as `System.in.read()` waits until data is available).

---

## 4. Input vs output

Two mirror-image sentences worth memorising exactly:

- An **output stream** is used to **write** data to the **destination**.
- An **input stream** is used to **read** data from the **source**.

Source and destination can each be a **file**, the **console** (keyboard / screen) or a **socket** (network connection).

> **Direction is from your program's point of view.** Input = into your program. Output = out of your program. So *saving* text *to a file* uses an **output** stream, even though the file is the one receiving.

First question before choosing any I/O class: *am I bringing data in, or sending data out?*

---

## 5. Byte streams vs character streams

Java I/O has **two parallel families**, not one.

| | Byte streams | Character streams |
|---|---|---|
| Root classes | `InputStream` / `OutputStream` | `Reader` / `Writer` |
| Unit of data | raw 8-bit **bytes** | 16-bit Unicode **characters** |
| Safe for | **anything**: images, audio, video, zip files, any binary data | **human-readable text** |
| Needs a character encoding? | No, bytes are just bytes | **Yes**: bytes must be turned into characters with an encoding such as UTF-8 |

`FileReader` and `FileWriter` are essentially `FileInputStream` / `FileOutputStream` bundled with an automatic byte-to-character conversion.

**Why two families?** Because text is not just bytes. It is bytes **plus a rule (an encoding)** for turning them into characters. A byte stream has no idea whether its bytes are English text, Japanese text or a JPEG photo.

### A character is not always one byte

The word **café** is 4 characters but **5 bytes** in UTF-8, because `é` needs two:

| Character | c | a | f | é |
|---|---|---|---|---|
| UTF-8 bytes (hex) | `63` | `61` | `66` | `C3 A9` |

Basic English letters, digits and punctuation take 1 byte each in UTF-8. Many other characters take 2 to 4. So "one byte = one character" is only true for basic English text, and mixing them up causes garbled output.

**Rule of thumb:** text you will open and read → `Reader` / `Writer`. Anything else (images, audio, binary) → `InputStream` / `OutputStream`. Avoid writing with one family and reading with another using a different encoding.

---

## 6. OutputStream: the root of byte output

`OutputStream` is the **superclass of all classes representing an output stream of bytes**. It is **abstract**, so you never write `new OutputStream()`. You create one of its subclasses.

```
OutputStream
├── FileOutputStream        writes bytes to a file
├── ByteArrayOutputStream   writes bytes to an in-memory array
├── FilterOutputStream      wraps another OutputStream to add a feature
│   ├── DataOutputStream      writes primitive values (int, double, ...) in binary
│   ├── BufferedOutputStream  adds a buffer
│   └── PrintStream           adds print()/println()  (this is System.out)
├── PipedOutputStream       connects to another thread's PipedInputStream
└── ObjectOutputStream      writes whole Java objects (serialization)
```

### Methods every output stream has

| Method | What it does |
|---|---|
| `write(int b)` | writes **one byte** (only the low 8 bits of `b` are used) |
| `write(byte[] b)` | writes all the bytes in the array |
| `write(byte[] b, int off, int len)` | writes `len` bytes starting at position `off` |
| `flush()` | forces any buffered bytes to be written out now |
| `close()` | releases the stream's resource (buffered streams flush first) |

---

## 7. InputStream: the root of byte input

`InputStream` is the **superclass of all classes representing an input stream of bytes**. It reads data from the source.

```
InputStream
├── FileInputStream         reads bytes from a file
├── ByteArrayInputStream    reads bytes from an in-memory array
├── FilterInputStream       wraps another InputStream to add a feature
│   ├── DataInputStream       reads primitive values back from binary
│   ├── BufferedInputStream   adds a buffer
│   └── PushbackInputStream   lets you "unread" a byte
├── PipedInputStream        receives from another thread's PipedOutputStream
└── ObjectInputStream       reads whole Java objects back (deserialization)
```

### Methods every input stream has

| Method | What it does |
|---|---|
| `read()` | returns the next byte as an `int` from 0 to 255, or **`-1`** when nothing is left |
| `read(byte[] b)` | reads up to `b.length` bytes into the array and returns **how many** it read (or `-1` at the end) |
| `readAllBytes()` | reads **everything that remains** into a `byte[]` (Java 9+) |
| `available()` | an estimate of how many bytes can be read right now without waiting |
| `close()` | releases the stream's resource |

> **The two trees are mirror images.** For almost every `XxxInputStream` there is an `XxxOutputStream` with the same role. And because a `BufferedOutputStream` **is an** `OutputStream`, it can wrap **any** other output stream (a file, memory, a network connection).

---

## 8. FileOutputStream

`FileOutputStream` **writes data to a file**. It is mostly used to write primitive / raw values, can write byte- and character-oriented data, and **extends `OutputStream`**.

It opens the named file for writing, **creating it if it does not exist**.

```java
new FileOutputStream("abc.txt");          // creates the file, or EMPTIES it if it already exists
new FileOutputStream("abc.txt", true);    // true = append to the end instead of overwriting
```

### Code example

```java
public static void write() {
    try {
        FileOutputStream fileOutputStream = new FileOutputStream("abc.txt");
        fileOutputStream.write(65);
        fileOutputStream.write("\n".getBytes());
        fileOutputStream.write("Hello World 1.2".getBytes());
        fileOutputStream.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Result:** `abc.txt` contains

```
A
Hello World 1.2
```

### Line by line

1. `new FileOutputStream("abc.txt")` opens the file. An existing file's content is **erased**.
2. `write(65)` writes **one byte whose value is 65**. In ASCII / UTF-8, 65 is `A`.
3. `write("\n".getBytes())`: `write` cannot take a `String` directly, so `getBytes()` converts it to a `byte[]` first.
4. `write("Hello World 1.2".getBytes())` writes the 15 bytes of the text.
5. `close()` releases the file. The file now holds **17 bytes** (1 + 1 + 15).
6. If anything goes wrong (disk full, no permission) an `IOException` is thrown and the `catch` block runs.

> **Why does `65` become `A`?** `write(int)` writes a single raw **byte**: the number itself, not the characters "6" and "5". 65 is the code for capital `A`. Only the **low 8 bits** are used, so `write(321)` also gives `A` (321 = 256 + 65).

> **Common mistake: it overwrites by default.** `new FileOutputStream("abc.txt")` empties an existing file the moment it is opened. Pass `true` as the second argument to append.

If the file cannot be opened (for example, the folder does not exist) the constructor throws `FileNotFoundException`, a subclass of `IOException`, so `catch (IOException e)` covers it.

**Real-world use:** writing raw binary data exactly as-is (sensor readings, images), custom binary file formats, and as the foundation under classes like `ObjectOutputStream`.

---

## 9. FileInputStream

The read-side mirror of `FileOutputStream`. It **reads data from a file**, **obtains input bytes** from it, can read byte- and character-oriented data, and **extends `InputStream`**.

The file **must already exist**, otherwise the constructor throws `FileNotFoundException`.

### Code example

```java
public static void read() {
    try {
        FileInputStream fileInputStream = new FileInputStream("abc.txt");
        byte[] bytes = fileInputStream.readAllBytes();
        for (byte aByte : bytes) {
            System.out.print((char) aByte);
        }
        fileInputStream.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Output** (reading the file from section 8):

```
A
Hello World 1.2
```

### Line by line

1. `new FileInputStream("abc.txt")` opens the existing file.
2. `readAllBytes()` reads the **whole file** into a `byte[]` (17 bytes here).
3. The loop visits each byte, and `(char) aByte` turns it into a character so `print` shows `A`, not 65.
4. `close()` releases the file.

### The classic alternative: one byte at a time

```java
try (FileInputStream in = new FileInputStream("abc.txt")) {
    int content;
    while ((content = in.read()) != -1) {
        System.out.print((char) content);
    }
}
```

`read()` returns the next byte as an `int` from 0 to 255, and returns **exactly `-1`** when the file is finished.

> **Why does `read()` return an `int`, not a `byte`?** A byte holds 256 values and **all 256 are real data**, so no byte value is left to mean "the end". Returning an `int` lets `-1`, which no real byte can be, signal end of file. That is why the loop variable must be an `int` and the cast to `(char)` happens only when printing.

> **Common mistake: `(char)` on a byte only works for basic English text.** The cast turns each byte into one character. A file holding `café` is **5 bytes**, and casting them one by one printed `c`, `a`, `f` and then **two wrong characters** instead of `é`. Turning bytes into the right characters is the job of a `Reader` with an encoding.

> **`readAllBytes()` loads everything into memory.** Fine for small files. For huge files, read in chunks instead (see the file copy in section 14).

**Real-world use:** reading a file exactly as it is on disk (images, executables, archives), computing checksums or hashes, streaming a file into a network connection.

---

## 10. Worked example: byte-level write and read

```java
import java.io.*;

public class ByteFileDemo {
    public static void main(String[] args) {
        // 1. WRITE
        try (FileOutputStream out = new FileOutputStream("data.bin")) {
            out.write(65);                       // one byte: the letter 'A'
            out.write("Hello I/O".getBytes());   // nine more bytes
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 2. READ IT BACK
        try (FileInputStream in = new FileInputStream("data.bin")) {
            int b;
            while ((b = in.read()) != -1) {
                System.out.print((char) b);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```

**Output:**

```
AHello I/O
```

- Each `try (...)` block **opens a stream, uses it and closes it automatically**. This is try-with-resources (covered in Part B).
- The write half produces **10 bytes** (1 + 9); the read half reads them back until `read()` returns `-1`.
- Both halves use **byte streams**, so it is safe for any data. Writing text this way only works because the text is plain English.

**Try it:**

- Change `out.write(65)` to `out.write(66)`. The first letter becomes `B`.
- Use `new FileOutputStream("data.bin", true)` and run twice (starting with no old file). The first run prints `AHello I/O`; the second prints `AHello I/OAHello I/O`.

---

## 11. What is a buffer, and why does it matter?

A **buffer** is an internal block of memory used to **temporarily hold data** before it is read from or written to the stream.

- It **improves performance by reducing the number of system calls**.
- A **large block of data can be written with a single system call**.
- The **buffer size** decides how much data is held before the actual read or write happens.

### Why this is a big deal

Every direct `read()` or `write()` on a `FileInputStream` / `FileOutputStream` is a **system call**, a request that crosses from your program into the operating system. That crossing is far slower than working with memory already inside your program. Reading a file one byte at a time with an unbuffered stream pays that cost **for every single byte**.

```mermaid
flowchart LR
    subgraph Unbuffered
        A1[Program] -- "1 byte" --> B1[OS / disk]
        A1 -- "1 byte" --> B1
        A1 -- "1 byte" --> B1
    end
    subgraph Buffered
        A2[Program] --> M[Memory buffer]
        M -- "one big block" --> B2[OS / disk]
    end
```

A buffered stream sits in front of the real stream:

- **Reading:** it fetches a big block at once and answers your `read()` calls from memory, refilling only when it runs empty.
- **Writing:** it gathers your bytes in memory and sends them out in big blocks.

### Measured (same 2 MB file, one run on Java 21)

| Way of copying | Time (approx.) |
|---|---|
| A. Plain streams, one byte at a time | ~1,500 ms |
| B. **Same loop**, wrapped in `Buffered*` streams | ~130 ms (about **12x faster**) |
| C. Plain streams, reading 8 KB chunks | ~1 ms |
| D. Buffered streams + 8 KB chunks | ~2 ms |

These are from a single run, so treat them as a **pattern**, not a benchmark. **A → B:** you only wrapped the streams and changed nothing in the loop. **C and D:** moving data in big chunks yourself gets the speed directly.

---

## 12. BufferedOutputStream

`BufferedOutputStream` is used for **buffering an output stream**. It internally uses a buffer to store data, which makes performance fast.

It is one of the `Filter*` classes: it does not talk to a destination itself. It **wraps another `OutputStream`** and adds buffering. The default buffer is typically about **8 KB**, and you can pick another size with a second constructor argument.

### Code example

```java
public static void write() {
    try {
        BufferedOutputStream bufferedOutputStream =
                new BufferedOutputStream(new FileOutputStream("abc.txt"));
        bufferedOutputStream.write("BufferOutputStream demo".getBytes());
        bufferedOutputStream.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Result:** `abc.txt` contains `BufferOutputStream demo`.

### Line by line

1. `new FileOutputStream("abc.txt")` is built **first**. It is the real stream that reaches the file.
2. `new BufferedOutputStream( ... )` **wraps** it. From now on you talk to the wrapper.
3. `write(...)` puts the 23 bytes into the wrapper's **memory buffer**. They may not have reached the file yet.
4. `close()` first **flushes** the buffer (sends the remaining bytes to the file), then closes the inner `FileOutputStream`.

> **This is the Decorator pattern.** `new BufferedOutputStream(new FileOutputStream(...))` reads **inside-out**: build the plain stream, then wrap it. The wrapper does not replace `FileOutputStream`, it **adds a feature (buffering) around it** while still being an `OutputStream`. Closing the **outermost** wrapper also closes the stream inside it, so you only close the outer one.

> **Common mistake: forgetting to `flush()` or `close()`.** Bytes sit in **memory** until the buffer fills or you call `flush()` / `close()`. In a test, after `write("lost data".getBytes())` the file on disk was still **0 bytes**, and after `flush()` it was **9 bytes**. A buffered stream that was written to but never flushed or closed, in a program that then ended normally, left a **0-byte file**: the data silently vanished.

**Real-world use:** log writers (collect many lines and write them together), saving large files, exports and downloads.

---

## 13. BufferedInputStream

The read-side mirror. `BufferedInputStream` **reads information from the stream** and uses a **buffer mechanism** to make performance fast.

### Code example

```java
public static void read() {
    try {
        BufferedInputStream bufferedInputStream =
                new BufferedInputStream(new FileInputStream("abc.txt"));
        byte[] bytes = bufferedInputStream.readAllBytes();
        System.out.println(bufferedInputStream.available());
        for (byte aByte : bytes) {
            System.out.print((char) aByte);
        }
        bufferedInputStream.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```

**Output** (reading the file from section 12):

```
0
BufferOutputStream demo
```

### Line by line

1. The plain `FileInputStream` is built first, then wrapped in a `BufferedInputStream` (the same inside-out pattern).
2. `readAllBytes()` reads the entire file into the array.
3. `available()` estimates how many bytes can still be read without waiting. Everything was already read, so it prints **`0`**.
4. The loop prints each byte as a character, then `close()` releases the file.

The methods are **exactly the same** as on a plain `FileInputStream` (`read()`, `readAllBytes()`, `-1` at the end). Buffering is a pure speed upgrade and never changes **how you use** the stream. Almost every real program that reads or writes files wraps its streams in `Buffered*` classes.

---

## 14. Worked example: copying a file

**Task:** copy `photo.jpg` to `photo-copy.jpg`. A photo is binary data, so this must use **byte streams**. A `Reader` would try to decode the bytes as text and corrupt them.

### Version 1: just wrap it

```java
try (InputStream in = new BufferedInputStream(new FileInputStream("photo.jpg"));
     OutputStream out = new BufferedOutputStream(new FileOutputStream("photo-copy.jpg"))) {
    int b;
    while ((b = in.read()) != -1) {
        out.write(b);
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

### Version 2: move bytes in chunks

```java
try (InputStream in = new BufferedInputStream(new FileInputStream("photo.jpg"));
     OutputStream out = new BufferedOutputStream(new FileOutputStream("photo-copy.jpg"))) {
    byte[] chunk = new byte[8192];       // a working array of 8 KB
    int n;
    while ((n = in.read(chunk)) != -1) {
        out.write(chunk, 0, n);          // write only the n bytes actually read
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

### How Version 2 works

1. `in.read(chunk)` fills the array with **up to 8,192 bytes** and returns **how many it actually read** (`n`), or `-1` when the file is finished.
2. `out.write(chunk, 0, n)` writes the first `n` bytes of the array, starting at position 0.
3. The loop repeats until `read` returns `-1`.
4. Both streams are declared in the `try ( ... )` header, so **both close automatically**, in reverse order (`out` first, then `in`).

> **Common mistake: use `n`, never `chunk.length`.** `read(chunk)` may return **fewer** bytes than the array holds, even before the end of the file. Writing `out.write(chunk)` instead of `out.write(chunk, 0, n)` would copy **stale leftover bytes** from the last partly filled chunk and usually make the copy larger than the original.

This loop is how file-copy utilities, upload / download handlers and backup tools move data. It uses a small, fixed amount of memory however large the file is.

---

## Quick revision

- Four roots: `InputStream` / `OutputStream` (bytes) and `Reader` / `Writer` (characters).
- Input / output are from **your program's** point of view.
- A character is not always one byte (`café` = 4 characters, 5 bytes in UTF-8).
- `write(int)` writes **one byte** (low 8 bits); `read()` returns an `int` 0 to 255, or **`-1`** at the end.
- `FileOutputStream` / `FileInputStream` talk to files; `FileOutputStream` **overwrites** unless you pass `true`.
- Buffers cut slow system calls: wrap the raw stream (`Decorator` pattern, inside-out).
- Buffered output must be **flushed or closed**, or data can be lost.
- Copy files in **chunks** and write `out.write(chunk, 0, n)`.
