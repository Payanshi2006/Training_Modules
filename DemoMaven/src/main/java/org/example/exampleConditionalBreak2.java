package org.example;

public class exampleConditionalBreak2 {
    public static void main(String[] args) {
        int[] num={16,20,30,40,50};
        for(int i=0;i<num.length;i++){
            int curr=num[i];
            if(curr == 40){
                System.out.println("Current No. "+curr);
            }else {
                System.out.println("Checking: " + curr);
            }
        }
    }
}
