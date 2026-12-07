package it.unibo.oop.reactivegui03;

import javax.swing.SwingUtilities;

public final class TimeAgent implements Runnable {
    private volatile boolean stop = true;
    private TextUpdater updater;
    private final int timeToWait;

    public TimeAgent(TextUpdater updater, int time) {
        this.updater = updater;
        this.timeToWait = time;
    }
    @Override
    public void run() {
        final long startTime = System.currentTimeMillis();
        final long dieciSecondiInMillis = timeToWait;

        while (this.stop) {
            if (System.currentTimeMillis() - startTime >= dieciSecondiInMillis) {
                SwingUtilities.invokeLater(() -> this.updater.timePassed());
                stop = false;
            }
        }
    }
}