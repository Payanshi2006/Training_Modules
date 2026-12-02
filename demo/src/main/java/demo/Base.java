package demo;

import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class Base {

    public void code() {
        int a, b;

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter value for a: ");
        a = sc.nextInt();

        System.out.print("Enter value for b: ");
        b = sc.nextInt();

        System.out.println("Sum of a & b: " + (a + b));
        System.out.println("Subtraction of a & b: " + (a - b));
        System.out.println("Multiplication of a & b: " + (a * b));

        if (b != 0) {
            System.out.println("Division of a & b: " + ((double) a / b));
        } else {
            System.out.println("Cannot divide by zero.");
        }
    }
}