package org.example;
// Calculate the total of 3 numbers
public class ExampleLogPoint2 {
    public static void main(String[] args) {
        int[] num={10,20,30};
        int total=0;
        for(int i=0;i<num.length;i++){
            total = total + num[i];
            System.out.println("Current Total "+total);
        }
        System.out.println("Final Total: "+total);
    }
}
