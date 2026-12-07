package it.unibo.oop.reactivegui03;

import java.io.Serial;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import it.unibo.oop.JFrameUtil;


/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame implements TextUpdater{

    @Serial
    private static final long serialVersionUID = 1L;
    private static final int TIME_TO_PASS = 10000;

    private final JLabel display = new JLabel();
    private final PrincipalAgent agentP = new PrincipalAgent(this);
    private final JButton stop = new JButton("Stop");
    private final JButton up = new JButton("Up");
    private final JButton down = new JButton("Down");

    public AnotherConcurrentGUI() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(display);
        panel.add(stop);
        panel.add(up);
        panel.add(down);
        this.getContentPane().add(panel);
        JFrameUtil.dimensionJFrame(this);
        this.setVisible(true);

        final TimeAgent agentT = new TimeAgent(this, TIME_TO_PASS);
        new Thread(agentP).start();
        new Thread(agentT).start();

        stop.addActionListener(e -> agentP.stopCounting());
        up.addActionListener(e -> agentP.goUp());
        down.addActionListener(e -> agentP.goDown());
    }

    public void updateText(String s) {
        this.display.setText(s);
    }

    public void timePassed() {
        agentP.stopCounting();
        stop.setEnabled(false);
        up.setEnabled(false);
        down.setEnabled(false);
    }
}
