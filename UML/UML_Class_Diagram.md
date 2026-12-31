# UML Class Diagram

## 1. Basics

UML diagrams show a software design visually instead of in long paragraphs. There are 14 types in two groups:

| Group | Also called | Shows | Count | Key example |
| --- | --- | --- | --- | --- |
| Structural | Static | The parts of the system and how they are connected | 7 | Class diagram |
| Behavioural | Dynamic | How objects interact over time | 7 | Sequence diagram |

A **class diagram** shows the classes in a system, their attributes and methods, and the relationships between them. It is very common in exams and low-level design (LLD) interviews.

**Why use class diagrams:** they speed up analysis and design, make OOP concepts clearer and help developers communicate with stakeholders. They also document the system and support forward engineering (diagram to code) and reverse engineering (code to diagram). Common uses are software architecture, database modelling and maintenance.

## 2. Drawing a class

A class is a rectangle with three compartments: name, attributes and methods.

```
+---------------------------+
|            Car            |
+---------------------------+
| - brand : String          |
| - model : String          |
| - engineCC : int          |
+---------------------------+
| + startEngine() : void    |
| + stopEngine() : void     |
| + accelerate() : void     |
| + brake() : void          |
+---------------------------+
```

- Write attributes as `name : type` and methods as `name(parameters) : returnType`.
- An abstract class has its name in *italics* or is marked `<<abstract>>`. It cannot be instantiated. A concrete class needs no mark.

## 3. Visibility

| Symbol | Visibility | Who can access it |
| --- | --- | --- |
| + | Public | Any class |
| - | Private | Only the same class |
| # | Protected | The same class and its subclasses |
| \~ | Package | Classes in the same package |

The usual practice (encapsulation) is private attributes and public methods.

## 4. Relationships

| Relationship | Meaning | Notation | Example |
| --- | --- | --- | --- |
| Association | Two classes are linked | Solid line, with an open arrow if one-way | Arjun lives in a House |
| Aggregation | Weak “has-a”: the part can exist without the whole | Hollow diamond at the whole | Branch and Account |
| Composition | Strong “has-a”: the part’s life depends on the whole | Filled diamond at the whole | Bank and Branch |
| Inheritance (generalization) | “is-a” | Solid line, hollow triangle at the parent | Cow is an Animal |
| Realization | A class implements an interface | Dashed line, hollow triangle at the interface | OnlinePayment implements Payment |
| Dependency | One class temporarily uses another | Dashed line, open arrow at the class used | Account uses VerificationAuthority |

```
Association    Arjun ────────> House
Aggregation    Branch ◇─────── Account
Composition    Bank ◆───────── Branch
Inheritance    Cow ──────────▷ Animal
Realization    OnlinePayment ┄┄▷ Payment
Dependency     Account ┄┄┄┄┄> VerificationAuthority
```

**Simple association is drawn with a solid line.** A plain line (`Customer ──── Loan`) shows that two classes are linked. Adding an open arrowhead (`Arjun ────> House`) shows one-way navigation: Arjun knows about the House. A dashed line with an open arrow is different, as it means dependency.

**Aggregation vs composition (often asked):** if the Bank is destroyed, its Branches go too (composition). If a Branch closes, its Accounts can be moved to another branch (aggregation).

Sometimes the choice depends on your design. A restaurant’s menu is usually modelled as composition, but could be aggregation if menus can exist or be shared on their own.

## 5. Multiplicity

Multiplicity says how many objects of one class can be linked to one object of the other.

| Notation | Meaning |
| --- | --- |
| 1 | Exactly one |
| 0..1 | Zero or one |
| \* or 0..\* | Zero or more |
| 1..\* | One or more |

## 6. Worked example: banking system

| Class | Attributes | Methods |
| --- | --- | --- |
| Bank | name, location, code | addBranch, removeBranch, getBranch, getAllBranches |
| Branch | branch\_code, city | addAccount, removeAccount |
| Account (parent) | acc\_no, balance | deposit, withdraw, addloan, removeloan |
| Loan | loan\_no, amount, type | addCustomer, getEMI |
| Saving\_Account | min\_balance, opening\_date | addCustomer, removeCustomer |
| Current\_Account | int\_rate, opening\_date | addCustomer, removeCustomer |
| Customer | cust\_ID, name, address | none shown |

In the diagram, attributes are private (-) and methods are public (+).

- Bank to Branch is composition, 1 to many.
- Branch to Account is aggregation, 1 to 0..\*.
- Loan, Saving\_Account and Current\_Account inherit from Account.
- One Customer can have 0..\* loans, 0..1 savings account and 0..1 current account.

**Design note:** “a Loan is an Account” is doubtful. Naming the class Loan\_Account, or linking Loan to Account or Customer by association, would be clearer.

## 7. Relationships in code (Java)

```java
class Animal {}
class Cow extends Animal {}             // inheritance

class Account {}
class Branch {
    private Account account;            // aggregation: created outside
    Branch(Account account) {
        this.account = account;
    }
}

class Seat {}
class Chair {
    private final Seat seat = new Seat(); // composition: created and owned by Chair
}
```

### Interface example: notifications

An interface lists what a class must do, and each class that implements it decides how. Here two classes realize the same `Notifier` interface.

```
              <<interface>>
                Notifier
        + send(message : String) : void
                   △
          ┌┄┄┄┄┄┄┄┄┴┄┄┄┄┄┄┄┄┐
   EmailNotifier       SmsNotifier
```

```java
interface Notifier {
    void send(String message);
}

class EmailNotifier implements Notifier {
    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

class SmsNotifier implements Notifier {
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

public class Main {
    public static void main(String[] args) {
        Notifier first = new EmailNotifier();
        Notifier second = new SmsNotifier();
        first.send("Fees are due");    // Email: Fees are due
        second.send("Class at 7 AM");  // SMS: Class at 7 AM
    }
}
```

Both objects are used through the `Notifier` type, so a new kind of notification can be added without changing the existing classes.

## 8. Quick revision

- Three compartments: name, attributes, methods.
- `+` public, `-` private, `#` protected, `~` package.
- Inheritance is “is-a”. Aggregation and composition are “has-a”.
- The diamond always goes on the whole. Filled means composition.
