package org.example;
//Calling the method from another
public class exampleCallStack1 {
        static void displayMessage(){
            System.out.println("Hello from display Message");
            System.out.println("Java Debugging");
        }

    public static void main(String[] args){
        System.out.println("Program started");
        displayMessage();
        System.out.println("Program finished");
    }
}
