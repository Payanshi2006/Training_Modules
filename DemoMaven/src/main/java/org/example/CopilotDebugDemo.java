package org.example;

import java.util.Scanner;

public class CopilotDebugDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the first number: ");
        double first = scanner.nextDouble();

        System.out.print("Enter the second number: ");
        double second = scanner.nextDouble();

        System.out.println("Addition: " + (first + second));
        System.out.println("Subtraction: " + (first - second));
        // A breakpoint here helps inspect the operands and catch using + instead of *.
        System.out.println("Multiplication: " + (first * second));

        if (second == 0) {
            System.out.println("Division: undefined (cannot divide by zero)");
        } else {
            System.out.println("Division: " + (first / second));
        }
    }
}
