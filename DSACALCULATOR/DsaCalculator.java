import java.util.*;

public class DsaCalculator_1 {
    private static final Scanner sc = new Scanner(System.in);
    private static final List<String> history = new ArrayList<>();

    private static boolean divisorReplaced;

    /** Our own array-based stack. */
    static class ArrayStack<T> {
        private Object[] items = new Object[8];
        private int size = 0;

        void push(T item) {
            if (size == items.length) items = Arrays.copyOf(items, size * 2);
            items[size++] = item;
        }

        T pop() {
            T top = peek();
            items[--size] = null;
            return top;
        }

        @SuppressWarnings("unchecked")
        T peek() {
            if (size == 0) throw new RuntimeException("Stack is empty");
            return (T) items[size - 1];
        }

        boolean isEmpty() { return size == 0; }

        @Override
        public String toString() {
            StringJoiner out = new StringJoiner(", ", "[", "]");
            for (int i = 0; i < size; i++) out.add(format(items[i]));
            return out.toString();
        }
    }

    public static void main(String[] args) {
        System.out.println("Welcome to DSACALCULATOR");
        System.out.println("Operators: + - * / % ^ and brackets");
        while (true) {
            System.out.print("\nEnter an expression ('h' for history, -1 to exit): ");
            String input = readLine();
            if (input.equals("-1")) break;
            if (input.equalsIgnoreCase("h")) {
                printHistory();
                continue;
            }
            String expr = prepare(input);
            if (expr == null) continue;

            System.out.println("\nExpression: " + expr);
            List<Object> tokens = tokenize(expr);
            List<Object> postfix = toPostfix(tokens);
            System.out.println("Postfix: " + join(postfix));

            divisorReplaced = false;
            double result = evaluate(postfix);
            System.out.println("Result: " + format(result));
            String note = divisorReplaced ? " (zero divisor replaced)" : "";
            history.add(expr + " = " + format(result) + note);

            showRepresentations(tokens);
        }
        System.out.println("Exiting...");
    }

    // ---------------- Input and checking ---------------- //

    private static String readLine() {
        return sc.nextLine().replaceAll("\\s+", "");
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(readLine());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
                // not a number: ask again
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    /** Returns a complete, valid expression, or null if the input is rejected. */
    private static String prepare(String expr) {
        while (expr.matches(".*[-+*/%^(]")) {
            System.out.println("Incomplete: " + expr);
            System.out.print("Continue typing (blank to cancel): ");
            String more = readLine();
            if (more.isEmpty()) return null;
            expr += more;
        }
        String error = findError(expr);
        if (error != null) {
            System.out.println("Invalid expression: " + error);
            return null;
        }
        return fixBrackets(expr);
    }

    /** Checks everything except bracket matching. Returns null if there is no error. */
    private static String findError(String expr) {
        if (expr.isEmpty()) return "it is empty";
        if (!expr.matches("[0-9+\\-*/%^().]+")) return "it contains invalid characters";

        boolean needValue = true; // true when a number or '(' must come next
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                int start = i;
                i = numberEnd(expr, i);
                String number = expr.substring(start, i);
                if (!number.matches("\\d+(\\.\\d+)?")) return "bad number '" + number + "'";
                if (!needValue) return "missing operator before " + number;
                needValue = false;
                continue;
            }
            if (c == '(') {
                if (!needValue) return "missing operator before '(' at position " + i;
            } else if (c == ')') {
                if (needValue) return "missing number before ')' at position " + i;
            } else if (needValue) {
                if (c != '-') return "unexpected '" + c + "' at position " + i;
            } else {
                needValue = true;
            }
            i++;
        }
        return needValue ? "it ends too early" : null;
    }

    private static int numberEnd(String expr, int i) {
        while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) i++;
        return i;
    }

    /** Asks the user where to put each missing bracket. */
    private static String fixBrackets(String expr) {
        while (true) {
            ArrayStack<Integer> open = new ArrayStack<>();
            int extraClose = -1;
            for (int i = 0; i < expr.length() && extraClose < 0; i++) {
                if (expr.charAt(i) == '(') {
                    open.push(i);
                } else if (expr.charAt(i) == ')') {
                    if (open.isEmpty()) extraClose = i;
                    else open.pop();
                }
            }
            if (extraClose < 0 && open.isEmpty()) return expr;

            char missing;
            int min, max;
            if (extraClose >= 0) {
                System.out.println("\nUnmatched ')' at position " + extraClose);
                missing = '(';
                min = 0;
                max = extraClose;
            } else {
                int position = open.peek();
                System.out.println("\nUnmatched '(' at position " + position);
                missing = ')';
                min = position + 1;
                max = expr.length();
            }
            System.out.println("Expression: " + expr);
            System.out.println("Position 0 is before the first character.");

            int index = readInt("Insert '" + missing + "' at position (" + min + " to " + max + "): ", min, max);
            String fixed = expr.substring(0, index) + missing + expr.substring(index);
            String error = findError(fixed);
            if (error == null) expr = fixed;
            else System.out.println("That doesn't work: " + error);
        }
    }

    // ---------------- Infix, postfix, evaluation ---------------- //

    /** Numbers become Doubles, everything else a String. A minus sign for negation becomes "neg". */
    private static List<Object> tokenize(String expr) {
        List<Object> tokens = new ArrayList<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isDigit(c)) {
                int end = numberEnd(expr, i);
                tokens.add(Double.parseDouble(expr.substring(i, end)));
                i = end;
                continue;
            }
            Object previous = tokens.isEmpty() ? null : tokens.get(tokens.size() - 1);
            boolean unary = c == '-' && (previous == null
                    || (previous instanceof String && !previous.equals(")")));
            tokens.add(unary ? "neg" : String.valueOf(c));
            i++;
        }
        return tokens;
    }

    private static int precedence(String op) {
        return switch (op) {
            case "+", "-" -> 1;
            case "*", "/", "%" -> 2;
            case "neg" -> 3;
            case "^" -> 4;
            default -> 0; // "("
        };
    }

    private static List<Object> toPostfix(List<Object> infix) {
        List<Object> postfix = new ArrayList<>();
        ArrayStack<String> ops = new ArrayStack<>();
        for (Object token : infix) {
            if (token instanceof Double) {
                postfix.add(token);
                continue;
            }
            String op = (String) token;
            if (op.equals("(") || op.equals("neg")) {
                ops.push(op);
            } else if (op.equals(")")) {
                while (!ops.peek().equals("(")) postfix.add(ops.pop());
                ops.pop();
            } else {
                // ^ groups from the right, the others from the left
                while (!ops.isEmpty() && (precedence(ops.peek()) > precedence(op)
                        || (precedence(ops.peek()) == precedence(op) && !op.equals("^")))) {
                    postfix.add(ops.pop());
                }
                ops.push(op);
            }
        }
        while (!ops.isEmpty()) postfix.add(ops.pop());
        return postfix;
    }

    private static double evaluate(List<Object> postfix) {
        ArrayStack<Double> stack = new ArrayStack<>();
        System.out.println("\nSteps:");
        for (Object token : postfix) {
            String action;
            if (token instanceof Double number) {
                stack.push(number);
                action = "push " + format(number);
            } else if (token.equals("neg")) {
                stack.push(-stack.pop());
                action = "neg";
            } else {
                String op = (String) token;
                double b = stack.pop();
                double a = stack.pop();
                while (b == 0 && (op.equals("/") || op.equals("%"))) {
                    b = readReplacement(a, op);
                    divisorReplaced = true;
                }
                stack.push(switch (op) {
                    case "+" -> a + b;
                    case "-" -> a - b;
                    case "*" -> a * b;
                    case "/" -> a / b;
                    case "%" -> a % b;
                    default -> Math.pow(a, b);
                });
                action = op;
            }
            System.out.printf("  %-12s %s%n", action, stack);
        }
        return stack.pop();
    }

    private static double readReplacement(double a, String op) {
        while (true) {
            System.out.println("Cannot do " + format(a) + " " + op + " 0");
            System.out.print("Enter a replacement for 0: ");
            try {
                return Double.parseDouble(readLine());
            } catch (NumberFormatException e) {
                System.out.println("That is not a number.");
            }
        }
    }

    // ---------------- Representations ---------------- //

    private static void showRepresentations(List<Object> tokens) {
        List<Double> even = new ArrayList<>();
        List<Double> odd = new ArrayList<>();
        for (Object token : tokens) {
            if (token instanceof Double n) {
                if (n % 2 == 0) even.add(n);
                else if (n % 1 == 0) odd.add(n); // decimals are neither
            }
        }

        while (true) {
            System.out.println("\n1. ArrayList  2. LinkedList  3. Queue (limited capacity)  4. New expression");
            int choice = readInt("Choose: ", 1, 4);
            if (choice == 4) return;

            if (choice == 1) {
                System.out.println("Representation: " + format(tokens));
                System.out.println("Even Numbers: " + format(even));
                System.out.println("Odd Numbers: " + format(odd));
            } else if (choice == 2) {
                printLinks("Representation", new LinkedList<>(tokens));
                printLinks("Even Numbers", new LinkedList<>(even));
                printLinks("Odd Numbers", new LinkedList<>(odd));
            } else {
                int inputCapacity = readInt("Input queue capacity: ", 1, 1000);
                int parityCapacity = readInt("Even/Odd queue capacity: ", 1, 1000);
                List<Object> numbers = new ArrayList<>(tokens);
                numbers.removeIf(t -> !(t instanceof Double));
                printQueues("Input", numbers, inputCapacity);
                printQueues("Even", even, parityCapacity);
                printQueues("Odd", odd, parityCapacity);
            }
        }
    }

    private static void printLinks(String title, LinkedList<?> list) {
        System.out.print(title + ": ");
        for (Object o : list) System.out.print(format(o) + " -> ");
        System.out.println("null");
    }

    /** Fills one queue up to its capacity, then starts the next. */
    private static void printQueues(String title, List<?> values, int capacity) {
        System.out.println(title + " Queues:");
        Queue<Object> queue = new ArrayDeque<>();
        int count = 1;
        for (Object value : values) {
            queue.offer(value);
            if (queue.size() == capacity) {
                System.out.println("  Queue " + count++ + ": " + format(queue));
                queue.clear();
            }
        }
        if (!queue.isEmpty()) System.out.println("  Queue " + count + ": " + format(queue));
    }

    // ---------------- Printing helpers ---------------- //

    private static String format(Object o) {
        if (o instanceof Double d && d % 1 == 0 && Math.abs(d) < 1e15) {
            return String.valueOf(d.longValue());
        }
        return String.valueOf(o);
    }

    private static String format(Collection<?> items) {
        StringJoiner out = new StringJoiner(", ", "[", "]");
        for (Object o : items) out.add(format(o));
        return out.toString();
    }

    private static String join(List<?> items) {
        StringJoiner out = new StringJoiner(" ");
        for (Object o : items) out.add(format(o));
        return out.toString();
    }

    private static void printHistory() {
        if (history.isEmpty()) System.out.println("No history yet.");
        else history.forEach(System.out::println);
    }
}
