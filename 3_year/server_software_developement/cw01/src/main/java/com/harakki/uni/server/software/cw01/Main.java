package com.harakki.uni.server.software.cw01;

public class Main {

    public static void main(String[] args) {
        Storage storage = new Storage();
        Thread[] threads = new Thread[3];

        for (int i = 0; i < threads.length; i++) {
            Thread t = new Thread(new StorageExecutionService(storage, 1000 + i * 1000), "TH" + i);
            threads[i] = t;
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }
        }
    }

}
