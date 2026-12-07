package it.unibo.oop.reactivegui02;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentGUI.class);
    /*
     Logger importante: registra messaggi e eventi durante l'esecuzione del programma, utile per il debug e il monitoraggio
     usato al posto di println
     non si usas mai con la new ma con un metodo statico "factory" che prende come parametro la classe in cui si trova il logger
     t is important to note that the Logger returned by one of the getLogger factory methods may be garbage collected at any time if a strong reference to the Logger is not kept.
     */
    private final JLabel display = new JLabel();

    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(display);
        this.getContentPane().add(panel);
        final JButton up = new JButton("up");
        final JButton down = new JButton("down");
        final JButton stop = new JButton("stop");
        panel.add(up);
        panel.add(down);
        panel.add(stop);
        this.getContentPane().add(panel);
        this.setVisible(true);

        final MyAgent agent = new MyAgent();
        new Thread(agent).start();

        stop.addActionListener(e -> agent.stopCounting());
        up.addActionListener(e -> agent.goUp());
        down.addActionListener(e -> agent.goDown());
    }

    private final class MyAgent implements Runnable{
        private volatile boolean stop = true;
        private volatile boolean up; //questi due vanno aggiornati dall'EDT
        private int cont;

        @Override
        public void run() {
            /*Quella riga ordina al thread dedicato all'interfaccia grafica (EDT) di aggiornare il testo sullo schermo e
                    mette in pausa il thread corrente finché l'aggiornamento non è finito.
                    In Java Swing, i componenti grafici (come JLabel o JTextField, ovvero il tuo display)
                    non sono thread-safe.
                    Se il tuo thread in background provasse a chiamare direttamente display.setText(nextText),
                    l'interfaccia grafica potrebbe bloccarsi o mostrare errori grafici.
                    Esiste anche il metodo .invokeLater() che non aspetta che l'EDT
                    termini l'aggiornamento della gui per continuare*/
            while(this.stop) {
                try {
                    final String text = Integer.toString(cont);
                    SwingUtilities.invokeAndWait(() -> ConcurrentGUI.this.display.setText(text));
                    if(this.up) {
                        this.cont++;
                    } else {
                        this.cont--;
                    }
                    Thread.sleep(100);
                }catch(InterruptedException | InvocationTargetException e) {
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
}
