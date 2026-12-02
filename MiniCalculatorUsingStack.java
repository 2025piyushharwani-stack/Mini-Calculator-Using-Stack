import java.util.Scanner;

public class MiniCalculatorUsingStack {

    // Array-based stack (no Java built-in Stack class)
    static class Stack {
        double[] items = new double[100];
        int top = -1;

        void push(double value) {
            if (top == items.length - 1) {
                System.out.println("Stack is full.");
            } else {
                items[++top] = value;
            }
        }

        double pop() {
            if (top == -1) {
                System.out.println("Invalid expression.");
                return 0;
            }
            return items[top--];
        }

        double peek() {
            if (top == -1) {
                return 0;
            }
            return items[top];
        }

        boolean isEmpty() {
            return top == -1;
        }
    }

    static int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/' || op == '%') return 2;
        return 0;
    }

    static boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' ||
               ch == '/' || ch == '%';
    }

    static String infixToPostfix(String expression) {
        char[] operators = new char[100];
        int top = -1;
        String postfix = "";

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);

            if (ch == ' ' || ch == '\t') {
                continue;
            }

            // Read a number, including decimal numbers and unary minus.
            boolean unaryMinus = ch == '-' &&
                (i == 0 || expression.charAt(i - 1) == '(' ||
                 isOperator(expression.charAt(i - 1)));

            if ((ch >= '0' && ch <= '9') || ch == '.' || unaryMinus) {
                if (unaryMinus) {
                    postfix += "0 ";
                }

                while (i < expression.length()) {
                    char numberChar = expression.charAt(i);
                    if ((numberChar >= '0' && numberChar <= '9') ||
                        numberChar == '.') {
                        postfix += numberChar;
                        i++;
                    } else {
                        i--;
                        break;
                    }
                }
                postfix += " ";
            } else if (ch == '(') {
                operators[++top] = ch;
            } else if (ch == ')') {
                while (top >= 0 && operators[top] != '(') {
                    postfix += operators[top--] + " ";
                }
                if (top < 0) {
                    return "INVALID";
                }
                top--; // Remove '('
            } else if (isOperator(ch)) {
                while (top >= 0 && operators[top] != '(' &&
                       precedence(operators[top]) >= precedence(ch)) {
                    postfix += operators[top--] + " ";
                }
                operators[++top] = ch;
            } else {
                return "INVALID";
            }
        }

        while (top >= 0) {
            if (operators[top] == '(') {
                return "INVALID";
            }
            postfix += operators[top--] + " ";
        }

        return postfix;
    }

    static double evaluatePostfix(String postfix) {
        Stack values = new Stack();
        String number = "";

        for (int i = 0; i <= postfix.length(); i++) {
            char ch = (i == postfix.length()) ? ' ' : postfix.charAt(i);

            if (ch != ' ') {
                number += ch;
            } else if (!number.equals("")) {
                if (number.length() == 1 && isOperator(number.charAt(0))) {
                    double b = values.pop();
                    double a = values.pop();
                    char op = number.charAt(0);

                    if (op == '+') values.push(a + b);
                    else if (op == '-') values.push(a - b);
                    else if (op == '*') values.push(a * b);
                    else if (op == '/') {
                        if (b == 0) throw new ArithmeticException();
                        values.push(a / b);
                    } else if (op == '%') {
                        if (b == 0) throw new ArithmeticException();
                        values.push(a % b);
                    }
                } else {
                    values.push(Double.parseDouble(number));
                }
                number = "";
            }
        }

        if (values.top != 0) {
            throw new IllegalArgumentException();
        }
        return values.pop();
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n==================================");
            System.out.println("     MINI CALCULATOR USING STACK");
            System.out.println("==================================");
            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");
            System.out.println("5. Modulus");
            System.out.println("6. Evaluate Full Expression");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            while (!input.hasNextInt()) {
                System.out.print("Please enter a valid menu number: ");
                input.next();
            }
            choice = input.nextInt();

            if (choice >= 1 && choice <= 5) {
                System.out.print("Enter first number: ");
                double a = input.nextDouble();
                System.out.print("Enter second number: ");
                double b = input.nextDouble();

                if ((choice == 4 || choice == 5) && b == 0) {
                    System.out.println("Error: Cannot divide by zero.");
                } else if (choice == 1) {
                    System.out.println("Result = " + (a + b));
                } else if (choice == 2) {
                    System.out.println("Result = " + (a - b));
                } else if (choice == 3) {
                    System.out.println("Result = " + (a * b));
                } else if (choice == 4) {
                    System.out.println("Result = " + (a / b));
                } else {
                    System.out.println("Result = " + (a % b));
                }
            } else if (choice == 6) {
                input.nextLine(); // Clear newline
                System.out.print("Enter infix expression: ");
                String expression = input.nextLine();
                String postfix = infixToPostfix(expression);

                if (postfix.equals("INVALID")) {
                    System.out.println("Error: Invalid expression or brackets.");
                } else {
                    try {
                        double answer = evaluatePostfix(postfix);
                        System.out.println("Postfix Expression: " + postfix);
                        System.out.println("Result = " + answer);
                    } catch (ArithmeticException e) {
                        System.out.println("Error: Division by zero.");
                    } catch (Exception e) {
                        System.out.println("Error: Invalid expression.");
                    }
                }
            } else if (choice == 7) {
                System.out.println("Thank you for using Mini Calculator!");
            } else {
                System.out.println("Invalid choice. Please select 1 to 7.");
            }

        } while (choice != 7);

        input.close();
    }
}