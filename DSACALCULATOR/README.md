# Interactive Calculator

An interactive arithmetic expression evaluator built in Java, combining expression parsing, validation, and evaluation with fundamental Data Structures and Algorithms.

The project demonstrates how stacks, lists, and queues can be integrated into a single application to process mathematical expressions, perform calculations, and visualize internal operations.

## 🚀 Features

### 🧮 Expression Processing
- Accepts infix arithmetic expressions.
- Supports `+`, `-`, `*`, `/`, `%`, and `^` operators.
- Handles decimal numbers, negative numbers, and parentheses.
- Detects invalid characters, malformed numbers, and incomplete expressions.
- Allows users to continue typing incomplete expressions.
- Detects unmatched parentheses and interactively asks where to insert missing brackets.

### 🔄 Infix to Postfix Conversion
- Implements the **Shunting Yard Algorithm**.
- Handles operator precedence and associativity.
- Distinguishes unary negation from binary subtraction.
- Converts infix expressions into postfix notation for evaluation.

### 🧠 Custom Stack Implementation
- Implements a generic, array-based stack from scratch.
- Supports:
  - `push()`
  - `pop()`
  - `peek()`
  - `isEmpty()`
- Dynamically resizes its underlying array when capacity is reached.
- Uses the custom stack for expression conversion and evaluation.

### ⚙️ Step-by-Step Evaluation
- Evaluates postfix expressions using a stack.
- Displays every operation performed during evaluation.
- Visualizes the stack's state after each operation.
- Handles division and modulo by zero through interactive divisor replacement.

### 📚 Multiple Data Structure Representations

Choose how operands and expressions are represented:

**1. ArrayList**
- Displays the expression as a conventional list.
- Separately displays even and odd operands.

**2. LinkedList**
- Displays elements in linked-list style.
- Uses the representation `a -> b -> c -> null`.

**3. Queue**
- Allows users to define queue capacities.
- Automatically partitions elements into multiple queues when capacity is reached.
- Maintains separate queues for expression operands, even numbers, and odd numbers.

### 📊 Even & Odd Number Tracking
- Identifies even and odd integer operands.
- Maintains separate collections for each.
- Excludes non-integer decimal operands from parity classification.

### 🕘 Calculation History
- Maintains calculation history during the current session.
- Displays previously evaluated expressions and results.
- Records when a zero divisor was replaced.

---

## 🛠️ Tech Stack

- **Language:** Java
- **Data Structures:** ArrayList, LinkedList, Queue, Custom Array-Based Stack
- **Algorithms:** Shunting Yard Algorithm, Postfix Evaluation
- **Libraries:** Java Standard Library
- **External Dependencies:** None

## ▶️ How to Run

**Requirements:** Java 17 or later.

1. Clone the repository:

```bash
git clone https://github.com/AdityaMutyala/JAVA-PROJECTS.git
```

2. Navigate to the project directory:

```bash
cd JAVA-PROJECTS
```

3.Navigate to the project folder:
```bash
cd "DSA CALCULATOR"
```

4. Compile the program:

```bash
javac DsaCalculator.java
```

5. Run the application:

```bash
java DsaCalculator
```

## 💻 Sample Expression

```text
Input: 2+4*(5-3)^2

Postfix: 2 4 5 3 - 2 ^ * +

Steps:
  push 2       [2]
  push 4       [2, 4]
  push 5       [2, 4, 5]
  push 3       [2, 4, 5, 3]
  -            [2, 4, 2]
  push 2       [2, 4, 2, 2]
  ^            [2, 4, 4]
  *            [2, 16]
  +            [18]

Result: 18
```

## 🎯 Project Objective

To demonstrate the practical application of Data Structures and Algorithms through an interactive computational application.

Rather than implementing data structures independently, this project integrates them into a working system, demonstrating their roles in expression parsing, evaluation, storage, and representation.

---

**Built with Java | Focused on Data Structures, Algorithms, and Problem Solving.**
