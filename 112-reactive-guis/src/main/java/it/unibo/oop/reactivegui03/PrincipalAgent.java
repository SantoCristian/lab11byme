package it.unibo.oop.reactivegui03;

import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PrincipalAgent implements Runnable {
    private volatile boolean stop = true;
    private static final Logger LOGGER = LoggerFactory.getLogger(PrincipalAgent.class);
    private volatile boolean up = true;
    private TextUpdater updater;
    private int cont;

    public PrincipalAgent(TextUpdater updater) {
        this.updater = updater;
    }

    @Override
    public void run() {
        while (this.stop) {
            try {
                final String text = Integer.toString(cont);
                SwingUtilities.invokeAndWait(() -> this.updater.updateText(text));
                if (this.up) {
                    this.cont++;
                } else {
                    this.cont--;
                }
                Thread.sleep(100);
            } catch (InterruptedException | InvocationTargetException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }

    public void goUp() {
        this.up = true;
    }

    public void goDown() {
        this.up = false;
    }

    public void stopCounting() {
        this.stop = false;
    }
}
