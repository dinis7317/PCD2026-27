package iscot.coordination;

import java.util.TimeZone;

public class ModifiedCountdownLatch {

    private int count;

    public ModifiedCountdownLatch(int count) {
        this.count = count;
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {
        long remainingTime =System.currentTimeMillis() + waitPeriod;
        while (count > 0) {
            long remaining = remainingTime - System.currentTimeMillis();
            if (remaining <= 0) {
                break;
            }
            wait(remaining);
        }
    }

    public synchronized void countdown() {
        if (count > 0) {
            count--;
            if (count == 0) {
                notifyAll();
            }
        }
    }

    public synchronized int getCount() {
        return count;
    }
}
