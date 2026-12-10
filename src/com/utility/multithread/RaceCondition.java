package com.utility.multithread;

public class RaceCondition {
    static long count = 0;
    static void increment(){
        count++;
    }
    void main() throws InterruptedException {
        
        Runnable task = () -> {
            for(int i=0;i<100000;i++){
                increment();
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        t1.join(); 
        t2.join(); 

        IO.println("Count = " + count); // main thread will display this
        IO.println("Excepted Count = 200000");
    }
}