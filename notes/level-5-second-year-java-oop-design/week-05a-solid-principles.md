# Week 5 (Part A): The SOLID Principles

> Level 5, Semester 3: Object Oriented Design & Programming

SOLID is the first topic in this module about **design** (how to arrange classes), not just syntax. It builds directly on abstraction, interfaces and polymorphism, so those are assumed here: see [`week-02`](week-02-inheritance-and-abstraction.md) and [`week-03a`](week-03a-encapsulation-immutability-polymorphism.md). Composition and aggregation are in [`week-05b`](week-05b-composition-and-aggregation.md).

## Contents

1. [Why SOLID?](#1-why-solid)
2. [S: Single Responsibility Principle](#2-s-single-responsibility-principle-srp)
3. [O: Open/Closed Principle](#3-o-openclosed-principle-ocp)
4. [L: Liskov Substitution Principle](#4-l-liskov-substitution-principle-lsp)
5. [I: Interface Segregation Principle](#5-i-interface-segregation-principle-isp)
6. [D: Dependency Inversion Principle](#6-d-dependency-inversion-principle-dip)
7. [Summary table](#7-solid-at-a-glance)
8. [Keep it in proportion](#8-keep-it-in-proportion)
9. [Quick revision](#quick-revision)

---

## 1. Why SOLID?

Imagine your team built a working food-ordering app. A new requirement arrives: add **QR payment** and **WhatsApp receipts**. If that small change accidentally breaks the **bill calculation**, you have **fragile, tightly coupled** code.

SOLID is a set of five design principles that help you create software that is more **maintainable, understandable and flexible**.

- Introduced by **Robert C. Martin** in his 2000 paper *Design Principles and Design Patterns*.
- The acronym **SOLID** was coined later by **Michael Feathers**.

| Why it matters | Meaning |
|---|---|
| **Readability and maintenance** | Code is read and modified far more often than it is written from scratch |
| **Local changes** | Updating one feature (tax rules) should not break an unrelated one (printing receipts) |
| **Testability** | Decoupled classes let you test pricing logic without sending real emails or touching a live database |

| Letter | Principle | One-line idea |
|---|---|---|
| **S** | Single Responsibility | One class, one job, one reason to change |
| **O** | Open / Closed | Open for extension, closed for modification |
| **L** | Liskov Substitution | A subclass must work wherever its parent is expected |
| **I** | Interface Segregation | Many small interfaces beat one giant one |
| **D** | Dependency **Inversion** | Depend on abstractions, not concrete classes |

> **Careful with the last letter:** D stands for Dependency **Inversion**, not "Dependency Injection". Injection is a **technique** used to apply the principle (section 6). Writing "injection" for the D in an exam loses marks.

### How the five fit together

You will notice the same fix appearing again and again: **introduce an interface and program against it**. That is abstraction and polymorphism doing real design work.

---

## 2. S: Single Responsibility Principle (SRP)

> **Rule:** a class should have **only one responsibility**, and therefore only **one reason to change**.

Analogy: a **cashier** takes the order, a **chef** cooks it and a **printer** prints the receipt. Nobody does all three jobs.

| Benefits | Cost |
|---|---|
| **Testing:** small classes are easy to test alone | More small classes, which can feel excessive for a tiny 20-line script |
| **Lower coupling:** changes stay local | |
| **Organisation:** easy to read and to split among teammates (fewer Git merge conflicts) | |

### Violation

A `Car` class that both **drives** and **repairs** itself has two responsibilities.

```java
public class Car {
    public void drive() {
        System.out.println("Driving...");
    }
    public void repair() {
        System.out.println("Repairing...");
    }
}
```

Driving logic changes for one reason (how the vehicle behaves), repair logic for another (how maintenance is done). Two reasons to change means a violation.

### Solution: separate the concerns

```java
public interface Vehicle {
    void drive();
}

public class Car implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving...");
    }
}

public class Mechanic {
    public void repair(Vehicle vehicle) {
        System.out.println("Repairing...");
    }
}
```

### Explanation

- **`Vehicle` interface:** defines `drive()`, the vehicle's functionality.
- **`Car`:** implements `Vehicle` with the specific way a car drives.
- **`Mechanic`:** handles the repair process and can take **any** vehicle.

### Second example: the order class with three reasons to change

```java
// BAD: 3 reasons to change
class Order {
    public void calculateTotal() { System.out.println("Adding 13% VAT..."); }
    public void saveToDatabase() { System.out.println("Saving to MySQL..."); }
    public void printReceipt()   { System.out.println("Printing receipt..."); }
}

// GOOD: 1 responsibility per class
class OrderCalculator {
    public void calculateTotal() { System.out.println("Adding 13% VAT..."); }
}
class OrderSaver {
    public void save(OrderCalculator o) { System.out.println("Saving to MySQL..."); }
}
class ReceiptPrinter {
    public void print(OrderCalculator o) { System.out.println("Printing receipt..."); }
}
```

**Quick check:** *"If the tax rate changes next year, which single file do we open?"* With the good design the answer is `OrderCalculator` only. With the bad design you open `Order`, a file that also contains database and printing code you could accidentally break.

**Spotting it:** a class doing unrelated tasks (calculation + database + printing).

### Task 1 (tutorial): refactor `StudentRecord`

> A `StudentRecord` class has `calculateGPA()`, `saveToFile()` and `sendResultEmail()`. Identify the three reasons it might change, then refactor into three classes.

**The three reasons to change**

1. The **grading rules** change (how GPA is calculated).
2. The **storage** changes (a file today, a database tomorrow).
3. The **email** changes (new wording, a new email provider).

**One possible solution**

```java
class StudentRecord {                         // just the data
    private final String name;
    private final double[] marks;
    StudentRecord(String name, double[] marks) { this.name = name; this.marks = marks; }
    String getName() { return name; }
    double[] getMarks() { return marks; }
}

class GpaCalculator {                         // reason 1: grading rules
    double calculateGpa(StudentRecord r) {
        double sum = 0;
        for (double m : r.getMarks()) sum += m;
        return sum / r.getMarks().length;
    }
}

class StudentRecordFileSaver {                // reason 2: storage
    void saveToFile(StudentRecord r) { System.out.println("Saving " + r.getName() + " to file"); }
}

class ResultEmailSender {                     // reason 3: email
    void sendResultEmail(StudentRecord r, double gpa) {
        System.out.println("Emailing " + r.getName() + ": GPA " + gpa);
    }
}
```

---

## 3. O: Open/Closed Principle (OCP)

> **Rule:** classes should be **open for extension** but **closed for modification**.

You add new behaviour by writing **new code (new classes)**, not by editing code that already works. That prevents new bugs in code that was tested.

Analogy: a **power socket**. You plug in new devices without opening the wall and rewiring the socket.

| Advantage | Disadvantage |
|---|---|
| Protects already-tested, working code from accidental bugs when new features arrive | Adds extra interfaces and classes up front, so use it where change is **expected** |

### Violation

Calculating or drawing different shapes with a type check:

```java
public class ShapeDrawer {
    public void drawShape(String shapeType) {
        if (shapeType.equals("CIRCLE")) {
            System.out.println("Drawing a Circle");
        } else if (shapeType.equals("RECTANGLE")) {
            System.out.println("Drawing a Rectangle");
        }
    }
}
```

To add a `Triangle` you must **modify** `drawShape`, risking a break in the Circle and Rectangle code.

### Solution

**Step 1: define an interface.**

```java
public interface Shape {
    void draw();
}
```

**Step 2: create a class for each shape.**

```java
public class Circle implements Shape {
    @Override
    public void draw() { System.out.println("Drawing a Circle"); }
}

public class Rectangle implements Shape {
    @Override
    public void draw() { System.out.println("Drawing a Rectangle"); }
}
```

**Step 3: the drawer depends only on the interface.**

```java
public class ShapeDrawer {
    public void drawShape(Shape shape) {
        shape.draw();
    }
}
```

```java
public class Main {
    public static void main(String[] args) {
        ShapeDrawer shapeDrawer = new ShapeDrawer();
        Shape circle = new Circle();
        Shape rectangle = new Rectangle();
        shapeDrawer.drawShape(circle);       // Drawing a Circle
        shapeDrawer.drawShape(rectangle);    // Drawing a Rectangle
    }
}
```

### Explanation

- **Closed for modification:** `ShapeDrawer` never needs editing to support new shapes.
- **Open for extension:** add `Triangle` or `Square` by creating a new class that implements `Shape`.

This works through **polymorphism**: the call `shape.draw()` runs whichever `draw()` belongs to the actual object (dynamic binding).

### Second example: payment methods

> The BAD and GOOD versions below reuse the same class names, so read them as **two alternatives**, not as one file.


```java
// BAD: must edit this method for every new payment method
class PaymentProcessor {
    public void pay(String method, double amt) {
        if (method.equals("CASH")) {
            System.out.println("Cash: " + amt);
        } else if (method.equals("CARD")) {
            System.out.println("Card: " + amt);
        }
        // Must edit here again for QR!
    }
}

// GOOD: extend via new classes
interface PaymentMethod { void pay(double amount); }

class CashPayment implements PaymentMethod {
    public void pay(double amt) { System.out.println("Cash: " + amt); }
}
class CardPayment implements PaymentMethod {
    public void pay(double amt) { System.out.println("Card: " + amt); }
}

class PaymentProcessor {
    public void process(PaymentMethod m, double a) { m.pay(a); }
}
```

**Quick check:** *"If you add a `QrPayment` class, how many lines inside `PaymentProcessor` do you need to edit?"* **Zero.** You only write the new class.

**Spotting it:** a long `if-else` or `switch` chain that checks a **type**.

### Task 2 (tutorial): discounts with a strategy interface

> A cafe app calculates discounts with an if-else chain in `DiscountCalculator` for "STUDENT" (10%) and "FESTIVAL" (20%). Refactor with a `DiscountStrategy` interface so that adding "VIP" (30%) needs only a new class.

```java
interface DiscountStrategy {
    double apply(double price);
}

class StudentDiscount implements DiscountStrategy {
    public double apply(double price) { return price * 0.90; }
}
class FestivalDiscount implements DiscountStrategy {
    public double apply(double price) { return price * 0.80; }
}
class VipDiscount implements DiscountStrategy {          // the NEW requirement: just a new class
    public double apply(double price) { return price * 0.70; }
}

class DiscountCalculator {                               // never edited again
    double calculate(double price, DiscountStrategy strategy) {
        return strategy.apply(price);
    }
}

DiscountCalculator calc = new DiscountCalculator();
System.out.println(calc.calculate(100, new StudentDiscount()));   // 90.0
System.out.println(calc.calculate(100, new VipDiscount()));       // 70.0
```

This arrangement is called the **Strategy pattern**: each discount rule is a swappable object.

---

## 4. L: Liskov Substitution Principle (LSP)

> **Rule:** a subclass must be usable **anywhere its parent class is expected**, without changing the expected behaviour. A subclass should **extend** the parent's behaviour, not break it.

It is described as the most complex of the five. Analogy: any **3-pin appliance** plugged into a **3-pin socket** should work safely without blowing a fuse.

| Advantage | Disadvantage |
|---|---|
| Catches design mistakes at **compile time** instead of crashing in front of users at run time | Requires careful thought about inheritance instead of blindly using `extends` |

> **Red flag:** overriding a method just to throw `UnsupportedOperationException` is a classic LSP violation.

### Violation

```java
public class Bird {
    public void fly() {
        System.out.println("Flying...");
    }
}

public class Penguin extends Bird {
    @Override
    public void fly() {
        throw new UnsupportedOperationException("Penguins can't fly");
    }
}
```

Code that receives a `Bird` expects `fly()` to work. Replace that `Bird` with a `Penguin` and it **throws an exception**. The inheritance said "a Penguin IS-A Bird", but the behaviour says "not really". The code compiles but fails at run time.

### Solution: only birds that can fly get `fly()`

```java
public interface Flyable {
    void fly();
}

public class Bird {                                      // behaviour ALL birds share
    public void eat() {
        System.out.println("This bird is eating.");
    }
}

public class Sparrow extends Bird implements Flyable {
    @Override
    public void fly() { System.out.println("Sparrow is flying!"); }
}

public class Penguin extends Bird {
    public void swim() { System.out.println("Penguin is swimming!"); }
}
```

```java
public class Main {
    public static void main(String[] args) {
        Sparrow sparrow = new Sparrow();
        Penguin penguin = new Penguin();
        letBirdFly(sparrow);     // Sparrow is flying!
        penguin.swim();          // Penguin is swimming!
        // letBirdFly(penguin);  // COMPILE ERROR: Penguin is not Flyable
    }

    public static void letBirdFly(Flyable bird) {
        bird.fly();
    }
}
```

### Explanation

- **Adheres to LSP:** `letBirdFly` accepts only `Flyable` objects. `Sparrow` is a valid substitute; `Penguin` is not `Flyable`, so it is never passed in and no run-time error can occur.
- **Clear usage:** trying `letBirdFly(penguin)` **does not compile**, telling you straight away that a penguin cannot fly.

### Second example: delivery orders

> The BAD and GOOD versions below reuse the same class names, so read them as **two alternatives**, not as one file.


```java
// BAD: the subclass breaks its parent's promise
class DeliveryOrder {
    public void deliver() { System.out.println("Delivering..."); }
}
class DineInOrder extends DeliveryOrder {
    @Override
    public void deliver() {
        throw new UnsupportedOperationException("Dine-in orders aren't delivered!");
    }
}

// GOOD: separate shared behaviour from optional behaviour
class Order {
    public void confirm() { System.out.println("Order confirmed!"); }
}
interface Deliverable { void deliver(); }

class DeliveryOrder extends Order implements Deliverable {
    public void deliver() { System.out.println("Delivering..."); }
}
class DineInOrder extends Order {
    public void serveAtTable() { System.out.println("Serving at table..."); }
}
```

**Quick check:** *can a `DineInOrder` be passed where a delivery is expected?* In the good design it **cannot** (a compile error), which is exactly the point.

> **A way to test it:** say "if X is a subtype of Y, can I use X everywhere I use Y **without surprises**?" If the child removes, refuses or contradicts something the parent promised, the answer is no and the hierarchy is wrong (this is the same IS-A test from Week 2, taken seriously).

### Task 3 (tutorial): loyalty points

> `LoyaltyAccount` has `withdrawPoints(int pts)`. `GuestAccount extends LoyaltyAccount` and overrides it to throw because guests cannot redeem. Redesign so a `GuestAccount` can **never** be passed where redemption is expected.

```java
abstract class Account {                                  // what ALL accounts can do
    protected int points;
    public void earnPoints(int pts) { points += pts; }
    public int getPoints() { return points; }
}

interface Redeemable {                                    // the OPTIONAL capability
    void withdrawPoints(int pts);
}

class MemberAccount extends Account implements Redeemable {
    @Override
    public void withdrawPoints(int pts) {
        if (pts > points) throw new IllegalArgumentException("Not enough points");
        points -= pts;
    }
}

class GuestAccount extends Account { }                    // earns and views points, cannot redeem

class RewardsDesk {
    static void redeem(Redeemable account, int pts) {     // only redeemable accounts get in
        account.withdrawPoints(pts);
    }
}

RewardsDesk.redeem(new MemberAccount(), 10);              // fine
// RewardsDesk.redeem(new GuestAccount(), 10);            // COMPILE ERROR
```

---

## 5. I: Interface Segregation Principle (ISP)

> **Rule:** a larger interface should be **split into smaller ones**, so a class only has to know about the methods it cares about. Small, focused interfaces beat one giant one.

Analogy: a yoga-only gym member should not have to sign the swimming-pool locker rules.

| Advantage | Disadvantage |
|---|---|
| Keeps classes clean | Splitting into too many **single-method** interfaces without need can clutter a small project |

### Violation

A `Worker` interface for a workplace, and two kinds of worker: an `Employee` (works and eats) and a `Robot` (only works).

```java
public interface Worker {
    void work();
    void eat();
}

public class Employee implements Worker {
    @Override public void work() { System.out.println("Employee is working."); }
    @Override public void eat()  { System.out.println("Employee is eating."); }
}

public class Robot implements Worker {
    @Override public void work() { System.out.println("Robot is working."); }
    @Override public void eat() {
        // Robots don't eat, so this method is irrelevant
        throw new UnsupportedOperationException("Robots don't eat.");
    }
}
```

`Robot` is **forced to implement `eat()`** even though it makes no sense. It depends on a method it does not use.

### Solution: split the interface

```java
public interface Workable { void work(); }
public interface Eatable  { void eat(); }

public class Employee implements Workable, Eatable {
    @Override public void work() { System.out.println("Employee is working."); }
    @Override public void eat()  { System.out.println("Employee is eating."); }
}

public class Robot implements Workable {                 // only what it needs
    @Override public void work() { System.out.println("Robot is working."); }
}
```

```java
public class Main {
    public static void main(String[] args) {
        Employee employee = new Employee();
        Robot robot = new Robot();
        employee.work();     // Employee is working.
        employee.eat();      // Employee is eating.
        robot.work();        // Robot is working.
    }
}
```

> The course version of `main` declares `Workable employee = new Employee();` and then downcasts: `((Eatable) employee).eat();`. It works, but the cast is unnecessary. Declaring the variable as `Employee` (or as `Eatable`) avoids it. Remember from Week 3: every downcast is a small risk.

### Explanation

- Splitting `Worker` into `Workable` and `Eatable` means classes implement **only the methods they need**.
- **Clearer design:** `Employee` can both work and eat, `Robot` only works. Each class contains only relevant methods.

### Second example: restaurant staff

> The BAD and GOOD versions below reuse the same class names, so read them as **two alternatives**, not as one file.


```java
// BAD: bloated interface forces fake methods
interface RestaurantWorker {
    void cookFood();
    void takePayment();
    void deliverOrder();
}
class Cashier implements RestaurantWorker {
    public void takePayment() { System.out.println("Taking payment..."); }
    public void cookFood() { /* Unused! */ }
    public void deliverOrder() { /* Unused! */ }
}

// GOOD: small, role-specific interfaces
interface Cookable { void cookFood(); }
interface Payable { void takePayment(); }
interface DeliverableRole { void deliverOrder(); }

class Cashier implements Payable {
    public void takePayment() { System.out.println("Taking payment..."); }
}
class Chef implements Cookable {
    public void cookFood() { System.out.println("Cooking..."); }
}
```

**Spotting it:** empty or fake `@Override` methods (empty bodies or `UnsupportedOperationException`).

### Task 4 (tutorial): smart appliances

> A `SmartAppliance` interface has `turnOn()`, `brewCoffee()` and `heatFood()`. A `Toaster` is forced to write an empty `brewCoffee()`. Split it and show which interfaces `Toaster` and `CoffeeMaker` implement.

```java
interface Switchable { void turnOn(); }            // every appliance
interface CoffeeBrewer { void brewCoffee(); }      // only coffee machines
interface FoodHeater { void heatFood(); }          // only things that heat food

class Toaster implements Switchable, FoodHeater {
    public void turnOn()   { System.out.println("Toaster on"); }
    public void heatFood() { System.out.println("Toasting bread"); }
}

class CoffeeMaker implements Switchable, CoffeeBrewer {
    public void turnOn()     { System.out.println("Coffee maker on"); }
    public void brewCoffee() { System.out.println("Brewing coffee"); }
}
```

---

## 6. D: Dependency Inversion Principle (DIP)

> **Rule:** **high-level** modules should **not depend on low-level** modules. **Both** should depend on **abstractions**. Abstractions should not depend on details; **details should depend on abstractions**.

In plain words: **depend on interfaces, not concrete classes.** It decouples software modules.

> **Principle vs technique:** *Dependency Inversion* is the **principle** (depend on abstractions). *Dependency Injection* (passing the dependency in through the constructor) is the **technique** you use to follow it.

### Violation

An email notification:

```java
public class EmailService {
    public void sendEmail(String message) {
        System.out.println("Sending email: " + message);
    }
}

public class Notification {
    private EmailService emailService;

    public Notification() {
        this.emailService = new EmailService();    // Tight coupling
    }

    public void notify(String message) {
        emailService.sendEmail(message);
    }
}
```

`Notification` is **tightly coupled** to `EmailService` (it builds one with `new`). To add SMS or push notifications you would have to **modify `Notification`**.

### Solution

**Step 1: create an abstraction.**

```java
public interface NotificationService {
    void sendNotification(String message);
}
```

**Step 2: implement it.**

```java
public class EmailService implements NotificationService {
    @Override
    public void sendNotification(String message) {
        System.out.println("Sending email: " + message);
    }
}

public class SMSService implements NotificationService {
    @Override
    public void sendNotification(String message) {
        System.out.println("Sending SMS: " + message);
    }
}
```

**Step 3: depend on the interface and receive it through the constructor.**

```java
public class Notification {
    private NotificationService notificationService;

    public Notification(NotificationService notificationService) {
        this.notificationService = notificationService;    // Depend on abstraction
    }

    public void notify(String message) {
        notificationService.sendNotification(message);
    }
}
```

**Step 4: switch freely.**

```java
public class Main {
    public static void main(String[] args) {
        NotificationService emailService = new EmailService();
        Notification notificationEmail = new Notification(emailService);
        notificationEmail.notify("This is an email notification.");

        NotificationService smsService = new SMSService();
        Notification notificationSMS = new Notification(smsService);
        notificationSMS.notify("This is an SMS notification.");
    }
}
```

### Explanation

- **Abstraction:** `Notification` depends on `NotificationService`, not on `EmailService` or `SMSService`.
- **Flexibility:** new notification types are added by creating **another implementation**, without modifying `Notification`.

> **Naming note:** `Object` already has a method called `notify()` (used with threads). Your `notify(String)` is a legal overload, but in real code a clearer name such as `send(...)` avoids confusion.

### Second example: order notifier

> The BAD and GOOD versions below reuse the same class names, so read them as **two alternatives**, not as one file.


```java
// BAD: hardcoded dependency with new
class EmailSender {
    public void send(String msg) { System.out.println("Email: " + msg); }
}
class OrderNotifier {
    private EmailSender s = new EmailSender();
    public void notifyCustomer(String msg) { s.send(msg); }
}

// GOOD: constructor injection + interface
interface MessageSender { void send(String m); }

class EmailSender implements MessageSender {
    public void send(String m) { System.out.println("Email: " + m); }
}
class SmsSender implements MessageSender {
    public void send(String m) { System.out.println("SMS: " + m); }
}

class OrderNotifier {
    private MessageSender sender;
    public OrderNotifier(MessageSender sender) { this.sender = sender; }
    public void notifyCustomer(String msg) { sender.send(msg); }
}
```

| Advantages | Disadvantages |
|---|---|
| Swap `EmailSender` for `SmsSender` or `WhatsAppSender` **without editing** `OrderNotifier` | Slightly more setup code in `main()` to wire the objects together |

**Spotting it:** `new SomeService()` written directly inside another class.

### Task 5 (tutorial): report exporter

> `ReportExporter` creates `private PdfWriter writer = new PdfWriter();` in its constructor. Refactor it to depend on a `ReportWriter` interface injected through the constructor, write a `CsvWriter`, and show how to swap both in `main()`.

```java
interface ReportWriter {
    void write(String content);
}

class PdfWriter implements ReportWriter {
    public void write(String content) { System.out.println("PDF: " + content); }
}
class CsvWriter implements ReportWriter {
    public void write(String content) { System.out.println("CSV: " + content); }
}

class ReportExporter {
    private final ReportWriter writer;
    public ReportExporter(ReportWriter writer) { this.writer = writer; }   // injected
    public void export(String data) { writer.write(data); }
}

public class Main {
    public static void main(String[] args) {
        new ReportExporter(new PdfWriter()).export("Sales report");   // PDF: Sales report
        new ReportExporter(new CsvWriter()).export("Sales report");   // CSV: Sales report
    }
}
```

`ReportExporter` never changes. Only the object handed in from `main()` does.

---

## 7. SOLID at a glance

### Short definitions to memorise

| Principle | Definition (exam wording) | In simple words |
|---|---|---|
| **SRP** | "A class should have only one reason to change." | Each class should have only **one responsibility** |
| **OCP** | "A class should be open for extension but closed for modification." | Add new functionality **without changing existing code** |
| **LSP** | "Objects of a subclass should be able to replace objects of their parent class without breaking the program." | A child class should behave as expected **when used in place of its parent** |
| **ISP** | "A class should not be forced to implement methods that it does not need." | Prefer **smaller interfaces with specific responsibilities** over one large interface of unrelated methods |
| **DIP** | "High-level modules should not depend on low-level modules. Both should depend on abstractions (interfaces)." | A class should depend on an **interface**, not a specific class |

### Table of red flags and fixes

| Principle | One-line rule | Code red flag |
|---|---|---|
| **S**: SRP | One class, one job (one reason to change) | A class doing unrelated tasks (calculation + database + printing) |
| **O**: OCP | Add new classes instead of editing old logic | Long `if-else` / `switch` chains checking types |
| **L**: LSP | Don't lie with `extends` | A subclass throwing `UnsupportedOperationException` |
| **I**: ISP | Small, focused interfaces over giant ones | Empty or fake `@Override` methods |
| **D**: DIP | Depend on interfaces, not concrete classes | `new SomeService()` hardcoded inside a class |

| Principle | Typical fix | Main trade-off |
|---|---|---|
| SRP | Split the class | More small classes |
| OCP | Interface + one class per variation | Extra interfaces up front |
| LSP | Rethink the hierarchy (interface or base class) | Careful design needed |
| ISP | Split the interface | Too many tiny interfaces can clutter |
| DIP | Interface + constructor injection | A little more wiring in `main()` |

---

## 8. Keep it in proportion

- SOLID is a set of **guidelines, not rigid laws**.
- For a **40-line homework script** that will never grow, creating five interfaces adds unnecessary complexity. SOLID pays off in **large, changing codebases**.
- **Write simple code first**, and refactor toward SOLID when you actually see requirements repeating or changing.

---

## Quick revision

- SOLID (Robert C. Martin; acronym by Michael Feathers) = more maintainable, understandable, flexible code.
- **S:** one class, one reason to change (split the cashier, chef and printer).
- **O:** extend with new classes (an interface plus implementations), never edit tested code; red flag is `if-else` on type.
- **L:** a subclass must work wherever its parent does; throwing `UnsupportedOperationException` is the warning sign; only birds that can fly get `fly()`.
- **I:** split fat interfaces (`Worker` → `Workable` + `Eatable`); no empty or fake methods.
- **D:** depend on abstractions; **Inversion** is the principle, **Injection** (constructor) is the technique.
- The same fix repeats: **introduce an interface, program against it**.
- Use SOLID with judgement: simple code first, refactor when change shows up.
