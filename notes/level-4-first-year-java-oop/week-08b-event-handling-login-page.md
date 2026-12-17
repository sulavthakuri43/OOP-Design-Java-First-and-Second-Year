# Week 8 (Part B): Event Handling and the Login Page Example

> Level 4, Semester 2: Introduction to Object-Oriented Programming

## Contents

1. [Why event handling?](#1-why-event-handling)
2. [Events and event handlers](#2-events-and-event-handlers)
3. [The 3 parts of event handling](#3-the-3-parts-of-event-handling)
4. [ActionListener example](#4-actionlistener-example)
5. [Adding an event handler in WindowBuilder](#5-adding-an-event-handler-in-windowbuilder)
6. [Types of listeners](#6-types-of-listeners)
7. [MouseListener in detail](#7-mouselistener-in-detail)
8. [MouseAdapter vs MouseListener](#8-mouseadapter-vs-mouselistener)
9. [Example: Login page](#9-example-login-page)
10. [Quick revision](#quick-revision)

---

## 1. Why event handling?

You can build a window with buttons, but the buttons **do not do anything** when clicked. To make them respond to user actions you need **event handling**.

---

## 2. Events and event handlers

### What is an event?

An **event** is anything the user does to interact with the UI:

- clicking a button
- typing in a text field
- moving the mouse
- pressing a key
- resizing the window

### What is an event handler?

An **event handler** is the code that runs when a specific event happens. It answers: "What should happen when the user clicks this button?"

Analogy: a **doorbell**.

| Doorbell | Swing |
|---|---|
| The doorbell | The component (button) |
| Someone pressing it | The **event** |
| You walking to the door and opening it | The **event handler** |

---

## 3. The 3 parts of event handling

| Part | Meaning | Example |
|---|---|---|
| **Event source** | The component that generates the event | a `JButton` |
| **Event object** | An object holding information about the event (what happened, where, when) | `ActionEvent`, `MouseEvent` |
| **Event listener** | The code (an interface) that listens for the event and responds to it | `ActionListener` |

Flow: the user acts on the **source** → an **event object** is created → the **listener** is told and its handler method runs.

---

## 4. ActionListener example

```java
JButton loginBtn = new JButton("Login");

// Adding an ActionListener: listens for a button click
loginBtn.addActionListener(new ActionListener() {
    @Override
    public void actionPerformed(ActionEvent e) {
        // this code runs when the button is clicked
        System.out.println("Login button clicked!");
    }
});
```

Needed imports: `java.awt.event.ActionListener` and `java.awt.event.ActionEvent` (or `java.awt.event.*`).

- `addActionListener(...)` **registers** the listener on the button.
- `new ActionListener() { ... }` is an **anonymous class** that implements the interface on the spot.
- `actionPerformed(ActionEvent e)` is the handler method that runs on a click.

> **Shorter form:** because `ActionListener` has only one method, you can write the same thing as a lambda:
> ```java
> loginBtn.addActionListener(e -> System.out.println("Login button clicked!"));
> ```

---

## 5. Adding an event handler in WindowBuilder

**Right-click** the component → **Add event handler** → choose the event type → choose the handler method.

WindowBuilder writes the listener code for you automatically.

---

## 6. Types of listeners

| Listener | When it fires |
|---|---|
| `ActionListener` | Button click, menu item click, Enter key in a text field |
| `MouseListener` | Mouse press, release, click, enter, exit |
| `MouseMotionListener` | Mouse move and drag |
| `KeyListener` | Key press, release, type |
| `WindowListener` | Window open, close, minimise, maximise |
| `FocusListener` | A component gains or loses focus |

---

## 7. MouseListener in detail

Mouse events fire when the user uses the mouse on a component. There are **5 mouse events**:

| Method | When it fires |
|---|---|
| `mouseClicked(MouseEvent e)` | Mouse button pressed **and** released (a full click) |
| `mousePressed(MouseEvent e)` | Mouse button pressed down |
| `mouseReleased(MouseEvent e)` | Mouse button released |
| `mouseEntered(MouseEvent e)` | Mouse cursor moved **into** the component's area |
| `mouseExited(MouseEvent e)` | Mouse cursor moved **out of** the component's area |

```java
JButton btn = new JButton("Hover Me");

btn.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseEntered(MouseEvent e) {
        btn.setBackground(Color.YELLOW);    // turns yellow on hover
    }

    @Override
    public void mouseExited(MouseEvent e) {
        btn.setBackground(Color.WHITE);     // back to white when the mouse leaves
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        System.out.println("Clicked at: " + e.getX() + ", " + e.getY());
    }
});
```

Imports needed: `java.awt.Color`, `java.awt.event.MouseAdapter`, `java.awt.event.MouseEvent`.

### MouseEvent methods

The `MouseEvent` object passed into every mouse method carries useful information:

| Method | What it returns |
|---|---|
| `e.getX()` | X position of the mouse when the event happened |
| `e.getY()` | Y position of the mouse when the event happened |
| `e.getClickCount()` | How many times it was clicked (1 = single, 2 = double) |
| `e.getButton()` | Which mouse button: left, right or middle (returned as a number, compare with `MouseEvent.BUTTON1`, `BUTTON2`, `BUTTON3`) |
| `e.getSource()` | Which component triggered the event |

---

## 8. MouseAdapter vs MouseListener

| `MouseListener` | `MouseAdapter` |
|---|---|
| An **interface** | An **abstract class** |
| If you implement it, you **must write all 5 methods**, even the ones you do not need | Already has all 5 methods with **empty bodies** |
| | You **override only the ones you need** |

Use `MouseAdapter` when you only care about some of the events. It is cleaner because you do not have to write empty methods. The same idea applies to other listeners that have many methods (for example `WindowAdapter` and `KeyAdapter`).

---

## 9. Example: Login page

Putting it all together: a basic login page uses a frame (by inheritance), absolute layout, labels, a text field, a password field, a button and an event handler.

```java
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginPage extends JFrame {

    LoginPage() {
        setTitle("Login");
        setBounds(100, 100, 350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);          // absolute layout

        // Username label
        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(30, 50, 80, 25);
        getContentPane().add(lblUser);

        // Username text field
        JTextField txtUser = new JTextField();
        txtUser.setBounds(120, 50, 150, 25);
        getContentPane().add(txtUser);

        // Password label
        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(30, 90, 80, 25);
        getContentPane().add(lblPass);

        // Password field (hides the text)
        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(120, 90, 150, 25);
        getContentPane().add(txtPass);

        // Login button
        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(120, 140, 80, 30);
        getContentPane().add(btnLogin);

        // Event handler for the Login button
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUser.getText();
                String password = new String(txtPass.getPassword());

                if (username.equals("sulav") && password.equals("1234")) {
                    JOptionPane.showMessageDialog(null, "Login Successful!");
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid credentials!");
                }
            }
        });

        setVisible(true);                           // show the window last
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}
```

### What each part does

| Part | Purpose |
|---|---|
| `extends JFrame` | The class **is** the window (inheritance method) |
| `getContentPane().setLayout(null)` | Absolute layout, so every component uses `setBounds` |
| `JLabel` | Text labels "Username:" and "Password:" |
| `JTextField` | Where the user types the username |
| `JPasswordField` | Password box; typed characters are hidden |
| `JButton` | The Login button |
| `addActionListener(...)` | Registers the event handler for the button |
| `txtUser.getText()` | Reads the username text |
| `txtPass.getPassword()` | Returns a `char[]`, so it is converted with `new String(...)` |
| `JOptionPane.showMessageDialog(...)` | Pops up a message box |
| `setVisible(true)` | Shows the window |

> The hard-coded username and password are only for practice. A real application would check credentials against a database and never store a plain password in the code.

---

## Quick revision

- **Event** = user action; **event handler** = code that responds; **listener** = the interface that connects them.
- 3 parts: **source** (component) → **event object** → **listener**.
- Register a listener with `addActionListener(...)`, `addMouseListener(...)` and so on.
- `ActionListener` → one method, `actionPerformed(ActionEvent e)`.
- `MouseListener` has 5 methods (click, press, release, enter, exit); `MouseAdapter` lets you override only what you need.
- `MouseEvent` methods: `getX()`, `getY()`, `getClickCount()`, `getButton()`, `getSource()`.
- `JPasswordField.getPassword()` returns `char[]`.
- A login page = frame + labels + text field + password field + button + `ActionListener`.
