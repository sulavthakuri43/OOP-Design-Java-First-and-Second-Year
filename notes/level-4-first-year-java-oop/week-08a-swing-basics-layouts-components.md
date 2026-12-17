# Week 8 (Part A): Java Swing Basics, Layouts and Components

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [What is a GUI?](#1-what-is-a-gui)
2. [Java Swing](#2-java-swing)
3. [AWT vs Swing](#3-awt-vs-swing)
4. [Hierarchy of Swing](#4-hierarchy-of-swing)
5. [Important methods of the Component class](#5-important-methods-of-the-component-class)
6. [JFrame: the main window](#6-jframe-the-main-window)
7. [Three ways to create a JFrame](#7-three-ways-to-create-a-jframe)
8. [Content pane](#8-content-pane)
9. [WindowBuilder (Eclipse plugin)](#9-windowbuilder-eclipse-plugin)
10. [Container components in the palette](#10-container-components-in-the-palette)
11. [Layouts](#11-layouts)
12. [Struts and springs](#12-struts-and-springs-spacing-tools)
13. [Swing components](#13-swing-components)
14. [Menu components](#14-menu-components)
15. [AWT components](#15-awt-components)
16. [Quick revision](#quick-revision)

---

## 1. What is a GUI?

**GUI** = **Graphical User Interface**. It is the visual part of a program: the windows, buttons, text boxes and menus that users see and click.

Analogy: a program is like a restaurant. The backend (Java OOP logic, databases) is the **kitchen**, which users never see. The GUI is the **dining area and menu**, which is what the customer actually interacts with.

| Without GUI | With GUI |
|---|---|
| Runs only in the terminal / console (text on a black screen) | Runs in a window with buttons, labels and text boxes |

---

## 2. Java Swing

**Swing** is a library (a collection of ready-made classes) for building window-based graphical applications in Java. It is part of the **Java Foundation Classes (JFC)**. Think of it as a toolbox of pre-built visual parts: buttons, windows, text fields.

Key features:

- **Platform independent**: the app looks and works the same on Windows, Mac and Linux.
- **Lightweight**: components are drawn by Java itself, not by the operating system.
- Lives in the package **`javax.swing`**.

### Common Swing components

| Class | What it creates |
|---|---|
| `JFrame` | The main window of your app |
| `JButton` | A clickable button |
| `JTextField` | A single-line text input box |
| `JTextArea` | A multi-line text input area |
| `JLabel` | A text or image display (not editable) |
| `JCheckBox` | A tick / check box |
| `JRadioButton` | A radio selection button |
| `JMenu` | A menu (like File, Edit, View in apps) |
| `JComboBox` | A drop-down list |

---

## 3. AWT vs Swing

Before Swing, Java had **AWT (Abstract Window Toolkit)**. Swing is the improved, modern replacement.

| Feature | AWT | Swing |
|---|---|---|
| Full form | Abstract Window Toolkit | Part of Java Foundation Classes |
| Components | **Heavyweight**: uses the OS's native components | **Lightweight**: Java draws them itself |
| Platform look | Looks different on each OS | Looks the same on all platforms |
| Flexibility | Less flexible | More flexible and customisable |
| Package | `java.awt` | `javax.swing` |
| Class names | `Button`, `TextField`, `Frame` | `JButton`, `JTextField`, `JFrame` (note the **J**) |
| Modern? | Older, less used today | Preferred for desktop apps |

**Simple difference:** AWT asks the operating system to draw the buttons (so a button looks like a Windows button on Windows). Swing draws everything itself, so it looks the same everywhere.

> **Notice the J:** all Swing component names start with `J` (`JButton`, `JFrame`, `JLabel`). That is how you tell them apart from AWT.

---

## 4. Hierarchy of Swing

Everything is connected through **inheritance**.

```mermaid
flowchart TD
    O[Object] --> C[Component]
    C --> CT[Container]
    CT --> JC[JComponent]
    JC --> JB[JButton]
    JC --> JL[JLabel]
    JC --> JTF[JTextField]
    JC --> JTA[JTextArea]
    JC --> OT["... other J components"]
    CT --> W[Window]
    W --> F[Frame]
    F --> JF[JFrame]
```

| Class | Role |
|---|---|
| `Component` | Base for all visual things |
| `Container` | A component that can hold other components |
| `JComponent` | Base for all lightweight Swing components |
| `Window` → `Frame` → `JFrame` | Your main application window |

**Why does this matter?** `JFrame`, `JButton` and the rest inherit methods from their parents. Every Swing component automatically has methods like `setVisible()`, `setSize()` and `setBackground()`, inherited from `Component`.

---

## 5. Important methods of the Component class

| Method | What it does |
|---|---|
| `setVisible(true/false)` | Shows or hides the component |
| `setSize(width, height)` | Sets the width and height in pixels |
| `setBackground(Color)` | Sets the background colour |
| `setForeground(Color)` | Sets the text / foreground colour |
| `setFont(Font)` | Sets the font of the text |
| `setBounds(x, y, width, height)` | Sets position **and** size at once |
| `setEnabled(true/false)` | Enables or disables the component |
| `setName(String)` | Gives the component a name |

Think of these like CSS properties: in web development you set colour, width and height in CSS, and in Swing you set them through Java methods.

---

## 6. JFrame: the main window

`JFrame` is the main window container of your application. Everything else (buttons, labels, text boxes) goes inside it.

Analogy: the JFrame is the **room**, and the buttons and labels are the **furniture** you place in it.

```java
JFrame frame = new JFrame();
frame.setTitle("Student App");                          // window title bar text
frame.setBounds(100, 100, 450, 300);                    // x, y, width, height
frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   // close the app when X is clicked
frame.setVisible(true);                                 // make the window appear
```

> `setVisible(true)` is best called **last**, after the components are added.

### Understanding `setBounds(x, y, width, height)`

- `x`, `y`: position on your screen (`0, 0` is the **top-left** corner of the screen)
- `width`: how wide the window is, in pixels
- `height`: how tall the window is, in pixels

So `setBounds(100, 100, 450, 300)` places the window 100 px from the left, 100 px from the top, 450 px wide and 300 px tall.

---

## 7. Three ways to create a JFrame

### Method 1: inside `main()` (quickest)

```java
import javax.swing.*;

public class MyApp {
    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setTitle("My First App");
        frame.setBounds(100, 100, 450, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
```

### Method 2: by association (using a constructor)

Create a class whose constructor builds the JFrame. In `main()`, just create an object of that class.

```java
import javax.swing.*;

public class MyApp {
    // Constructor: sets up the window
    MyApp() {
        JFrame frame = new JFrame();
        frame.setTitle("Student App");
        frame.setBounds(100, 100, 450, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new MyApp();     // creating the object triggers the constructor
    }
}
```

"Association" means your class **has a** JFrame (it contains one), which is the **HAS-A** relationship.

### Method 3: by inheritance (extending JFrame)

Your class **is a** JFrame. This is the most common way in real projects.

```java
import javax.swing.*;

public class MyApp extends JFrame {      // MyApp IS-A JFrame
    MyApp() {
        setTitle("Student App");         // no "frame." needed: 'this' IS the frame
        setBounds(100, 100, 450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new MyApp();
    }
}
```

Cleaner because the class itself is the window, so you call `setTitle()` directly instead of `frame.setTitle()`.

### Comparison

| Method | Relationship | When to use |
|---|---|---|
| Inside `main()` | None | Quick testing, very simple programs |
| By association | HAS-A (contains a JFrame) | Medium-complexity apps |
| By inheritance | IS-A (extends JFrame) | Most common; real projects; WindowBuilder uses this |

> **Tip:** real Swing programs are normally started on the Event Dispatch Thread with `SwingUtilities.invokeLater(() -> new MyApp());`. WindowBuilder generates a similar `EventQueue.invokeLater(...)` for you.

---

## 8. Content pane

A JFrame has layers. The layer where you actually place buttons, labels and text fields is the **content pane**.

Web development analogy:

- **JFrame** = the entire web page
- **Content pane** = the `<body>`, where your actual content goes
- **Menu bar** = sits at the top of the window

```java
// Get the content pane
Container contentPane = frame.getContentPane();

// Add a button to the content pane
JButton btn = new JButton("Click Me");
contentPane.add(btn);
```

Think of the content pane as the **canvas**: you paint everything (buttons, labels, etc.) onto it. (`Container` needs `import java.awt.*;`.)

---

## 9. WindowBuilder (Eclipse plugin)

Coding a GUI by hand (all the `setBounds`, `add()` calls) is slow and painful for complex forms. **WindowBuilder** solves this.

**WindowBuilder** is a **drag-and-drop GUI designer** plugin for Eclipse. You drag a button from a palette onto a visual canvas and WindowBuilder writes the Java code for you.

It is **bi-directional**:

- change the design visually → the code updates automatically
- change the code → the design updates automatically

Analogy: like using Canva or Figma for a Java GUI. You design visually and it handles the code.

### How to install

1. Open Eclipse → **Help**
2. **Eclipse Marketplace**
3. Search "WindowBuilder"
4. Click **Install**

### Create an empty JFrame with WindowBuilder

**File → New → Other → Swing Designer → JFrame**

### Components of WindowBuilder

When you open a file in WindowBuilder you see two tabs at the bottom: **Source** and **Design**.

**Source view:** the normal Java code editor. You can edit the code directly.

**Design view:** the visual canvas where you drag and drop. Its main parts:

| Part | What it is |
|---|---|
| **Component tree** | Shows the parent-child hierarchy of all components (like a DOM tree in web development) |
| **Property pane** | Shows the properties of the selected component (text, font, colour, size) so you can edit them. Like CSS properties: change them visually and the code updates. |
| **Palette** | The toolbox of all available Swing components, organised in categories, ready to drag and drop |
| **Design canvas** | The visual area where you place and arrange components |

Example component tree:

```
JFrame
└── contentPane
    ├── JLabel (Username)
    ├── JTextField
    └── JButton (Login)
```

---

## 10. Container components in the palette

These components **hold other components** inside them.

| Component | What it does |
|---|---|
| `JPanel` | A generic lightweight container, like a `<div>` in HTML. Used to group components. |
| `JScrollPane` | Adds scrollbars to a component when the content is too large |
| `JSplitPane` | Divides the area into exactly two resizable sections |
| `JTabbedPane` | Creates a tabbed interface (like browser tabs) |
| `JToolBar` | A toolbar for commonly used buttons / actions (like in MS Word) |
| `JDesktopPane` | A virtual desktop where multiple internal windows can float |
| `JInternalFrame` | A window inside a window, like a mini window inside your app |

---

## 11. Layouts

A **layout manager** controls **how and where** components are placed inside a container. This is one of the most important Swing concepts.

Analogy: layout is the **furniture arrangement style** of your room (the JFrame).

> Defaults: a JFrame's content pane uses **BorderLayout**; a `JPanel` uses **FlowLayout**.

### 11.1 Absolute layout (null layout)

You set the **exact x, y position and size** of every component yourself with `setBounds()`.

```java
contentPane.setLayout(null);                // absolute / null layout

JButton btn = new JButton("Login");
btn.setBounds(150, 100, 100, 30);           // x=150, y=100, width=100, height=30
contentPane.add(btn);
```

| Pros / cons | |
|---|---|
| Full control over position | Yes |
| Most commonly used in WindowBuilder (you drag things to exact spots) | Yes |
| If the window is resized, components do **not** move or resize with it | Downside |

### 11.2 Flow layout

Components are placed **left to right in a row**, like words in a paragraph. When a row is full, they move to the next line.

```java
contentPane.setLayout(new FlowLayout());
contentPane.add(new JButton("Button 1"));
contentPane.add(new JButton("Button 2"));
contentPane.add(new JButton("Button 3"));
// They line up horizontally: [Button 1] [Button 2] [Button 3]
```

| Pros | Cons |
|---|---|
| Simple, automatic arrangement | Less control over exact positions |
| Components adjust when the window resizes | |

### 11.3 Border layout

Divides the container into **5 fixed regions**:

```
┌─────────────────────┐
│        NORTH        │
├──────┬──────┬───────┤
│ WEST │CENTER│  EAST │
├──────┴──────┴───────┤
│        SOUTH        │
└─────────────────────┘
```

Each region holds **at most one component**. **CENTER** takes all the remaining space.

```java
contentPane.setLayout(new BorderLayout());
contentPane.add(new JButton("Top"),    BorderLayout.NORTH);
contentPane.add(new JButton("Bottom"), BorderLayout.SOUTH);
contentPane.add(new JButton("Left"),   BorderLayout.WEST);
contentPane.add(new JButton("Right"),  BorderLayout.EAST);
contentPane.add(new JButton("Middle"), BorderLayout.CENTER);
```

| Pros | Cons |
|---|---|
| Great for apps with a toolbar (NORTH), status bar (SOUTH), side panels (WEST / EAST) and main content (CENTER) | Only one component per region (put a `JPanel` in a region to hold more) |

### 11.4 Card layout

Treats each component as a **card**, and **only one card is visible at a time**. You flip between cards like a deck of playing cards or the pages of a wizard / form.

```java
CardLayout cards = new CardLayout();
contentPane.setLayout(cards);

contentPane.add(panel1, "Page 1");
contentPane.add(panel2, "Page 2");

cards.show(contentPane, "Page 2");    // switch to Page 2
```

| Pros |
|---|
| Great for multi-step forms, login → dashboard transitions, tab-like interfaces |
| Memory efficient: only one panel is shown at a time |

### Layout summary

| Layout | Arrangement | Best for |
|---|---|---|
| Absolute (null) | Exact x, y you choose | WindowBuilder drag-and-drop designs |
| Flow | Left to right, wraps to the next row | Simple rows of buttons |
| Border | 5 regions (N, S, E, W, Center) | Whole-window app structure |
| Card | One visible "page" at a time | Multi-step forms, screen switching |

---

## 12. Struts and springs (spacing tools)

Invisible **spacing helpers** that create space between components. Think of padding and margin in CSS.

| Name | What it does |
|---|---|
| Horizontal Strut | Fixed invisible **horizontal** space (fixed-width gap) |
| Vertical Strut | Fixed invisible **vertical** space (fixed-height gap) |
| Horizontal Box | Panel that arranges children **left to right** (horizontal `BoxLayout`) |
| Vertical Box | Panel that arranges children **top to bottom** (vertical `BoxLayout`) |
| Horizontal Glue | Flexible invisible space that **expands horizontally** to fill the available space |
| Vertical Glue | Flexible invisible space that **expands vertically** |
| Rigid Area | Fixed invisible space in **both** directions (fixed width AND height) |
| Glue | Flexible space that fills the remaining space in any direction |

> **Strut = fixed spacing. Glue = flexible spacing** (expands to fill whatever space is available).

---

## 13. Swing components

The visible elements you add to your GUI.

### Input components

| Component | HTML equivalent | What it does |
|---|---|---|
| `JLabel` | `<label>` | Displays text or an image (read-only, not clickable) |
| `JTextField` | `<input type="text">` | Single-line text input |
| `JTextArea` | `<textarea>` | Multi-line text input |
| `JPasswordField` | `<input type="password">` | Text field that hides the characters |
| `JButton` | `<button>` | Clickable push button |
| `JCheckBox` | `<input type="checkbox">` | On/off checkbox (several can be selected) |
| `JRadioButton` | `<input type="radio">` | Radio button (only ONE in a group can be selected) |
| `JToggleButton` | toggle switch | Two-state button (on/off) |
| `JComboBox` | `<select>` dropdown | Dropdown list to choose one option |

### Display / data components

| Component | What it does |
|---|---|
| `JList` | A scrollable list of items; the user can select one or more |
| `JTable` | Displays data in rows and columns (like a spreadsheet) |
| `JSlider` | A draggable bar to pick a value (like a volume control) |
| `JProgressBar` | Shows the progress of a task (like a loading bar) |
| `JSeparator` | A horizontal or vertical dividing line |

---

## 14. Menu components

These build the **top menu bar** (like File, Edit, View in any desktop app).

```
[File] [Edit] [View] [Help]     <- JMenuBar holding JMenus
  ├── New                       <- JMenuItem
  ├── Open                      <- JMenuItem
  ├── ───────── (separator)     <- JSeparator
  └── Exit                      <- JMenuItem
```

| Component | What it does |
|---|---|
| `JMenuBar` | The horizontal bar that holds all menus (goes at the top of the JFrame) |
| `JMenu` | A single menu like "File" or "Edit"; it has a dropdown |
| `JMenuItem` | An item inside a menu, like "New", "Open", "Save" |
| `JCheckBoxMenuItem` | A menu item with a checkbox (can be ticked) |
| `JRadioButtonMenuItem` | A menu item with a radio button |
| `JPopupMenu` | A right-click context menu |

```java
// Creating a simple menu
JMenuBar menuBar = new JMenuBar();
JMenu fileMenu = new JMenu("File");
JMenuItem newItem = new JMenuItem("New");
JMenuItem exitItem = new JMenuItem("Exit");

fileMenu.add(newItem);
fileMenu.add(exitItem);
menuBar.add(fileMenu);
frame.setJMenuBar(menuBar);     // attach to the JFrame
```

Add a divider between items with `fileMenu.addSeparator();`.

---

## 15. AWT components

AWT is the older library. Swing is preferred, but AWT components still exist. Their names have **no J prefix**.

| AWT component | Swing equivalent | What it does |
|---|---|---|
| `Panel` | `JPanel` | Basic container |
| `Canvas` | (no direct equivalent) | Blank area for custom drawing |
| `ScrollPane` | `JScrollPane` | Container with scrollbars |
| `Button` | `JButton` | Clickable button |
| `Checkbox` | `JCheckBox` | Tick box |
| `Choice` | `JComboBox` | Dropdown list |
| `List` | `JList` | Scrollable list |
| `Scrollbar` | `JScrollBar` | Manual scrollbar control |
| `TextField` | `JTextField` | Single-line text input |
| `TextArea` | `JTextArea` | Multi-line text input |

---

## Quick revision

- GUI = visual part of a program; **Swing** (`javax.swing`) builds desktop GUIs; Swing names start with **J**.
- AWT = heavyweight, uses OS components; Swing = lightweight, drawn by Java.
- Hierarchy: `Object → Component → Container → JComponent → JButton, JLabel...` and `Container → Window → Frame → JFrame`.
- `JFrame` = main window. Create it in `main()`, by association (HAS-A), or by inheritance (IS-A, most common).
- Always set `setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)` and call `setVisible(true)`.
- `setBounds(x, y, width, height)` sets position and size together.
- Components go on the **content pane**.
- WindowBuilder = drag-and-drop GUI designer for Eclipse (component tree, property pane, palette, canvas).
- Layouts: **Absolute** (exact position), **Flow** (row), **Border** (5 regions), **Card** (one page at a time).
- Strut = fixed space; glue = flexible space.
