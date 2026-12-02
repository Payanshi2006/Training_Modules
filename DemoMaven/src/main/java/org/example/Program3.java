package org.example;

import java.util.Scanner;

public class Program3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double[] marks = new double[5];

        for (int i = 0; i < marks.length; i++) {
            System.out.printf("Enter mark %d (0-100): ", i + 1);
            if (!scanner.hasNextDouble()) {
                System.err.println("Invalid input: enter a number for each mark.");
                return;
            }

            marks[i] = scanner.nextDouble();
            if (!Double.isFinite(marks[i]) || marks[i] < 0 || marks[i] > 100) {
                System.err.println("Invalid mark: each mark must be between 0 and 100.");
                return;
            }
        }

        // Bug: division is evaluated before addition, so only the fifth mark is divided by 5.
        double actualAverage =
                marks[0] + marks[1] + marks[2] + marks[3] + marks[4] / 5.0;
        double expectedAverage =
                (marks[0] + marks[1] + marks[2] + marks[3] + marks[4]) / 5.0;

        System.out.printf("Actual average: %.2f%n", actualAverage);
        System.out.printf("Expected average: %.2f%n", expectedAverage);
        System.out.println(
                "The bug is operator precedence: division happens before addition. "
                        + "Only the fifth mark is divided by 5; parentheses are needed around "
                        + "the total.");
    }
}
