package com.harakki.uni.server.software.cw01;

public class StorageExecutionService implements Runnable {

    private final Storage storage;
    private final int period;

    public StorageExecutionService(Storage storage, int period) {
        this.storage = storage;
        this.period = period;
    }

    @Override
    public void run() {
        // while (true) {
        synchronized (System.out) {
            var data = storage.get();
            System.out.println(Thread.currentThread().getName() + ": " + data);

            try {
                Thread.sleep(period);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // break;
            }
            // }
        }
    }

}
