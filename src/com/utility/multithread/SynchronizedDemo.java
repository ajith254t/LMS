package com.utility.multithread;

public class SynchronizedDemo {
    static long count = 0;

    synchronized static void increment(){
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

        IO.println("Count = " + count); 
        IO.println("Excepted Count = 200000");
    }
}