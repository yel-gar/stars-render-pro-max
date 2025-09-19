import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class DrawingPanel extends JFrame implements ActionListener {
    private final int FRAME_WIDTH = 1600;
    private final int FRAME_HEIGHT = 900;
    private final int TIMER_DELAY = 100;
    private final Timer timer = new Timer(TIMER_DELAY, this);
    private final Random RAND = new Random();

    private final int DOT_COUNT = 500;
    private final int ANCHOR_COUNT = 20;
    private int[] dots;  // 1D array for optimization, goes like [p1_x, p1_y, p2_x, p2_y, ...]
    private int[] anchors;  // 1D array as well, amount of anchors should be less than DOT_COUNT and must be divisible

    private final float ANGLE_CHANGE_SPEED = 0.005f;
    private float angleOffset = 0;

    private boolean epilepsyMode = false;
    private boolean randomizeDotSize = false;
    private int dotSize = 3;

    public DrawingPanel() {
        super();
        initDots();
        initAnchors();
        setTitle("Voronoi");
        setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setResizable(false);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        timer.start();
    }

    public void enableEpilepsy() {
        epilepsyMode = true;
    }

    public void setDotSize(int size) {
        dotSize = size;
    }

    public void setRandomizeDotSize(boolean value) {
        randomizeDotSize = value;
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, FRAME_WIDTH, FRAME_HEIGHT);

        if (!epilepsyMode) {
            g2.setColor(Color.WHITE);
        }
        int x, y;
        for (int i = 0; i < DOT_COUNT * 2; i += 2) {
            if (epilepsyMode) {
                g2.setColor(new Color(RAND.nextInt(256), RAND.nextInt(256), RAND.nextInt(256)));
            }
            x = dots[i];
            y = dots[i + 1];
            // rotate relative to dot anchor
            var anchorIndex = getDotAnchor(i);
            var a_x = anchors[anchorIndex];
            var a_y = anchors[anchorIndex + 1];
            var rel_x = x - a_x;
            var rel_y = y - a_y;
            x = Math.toIntExact(Math.round(a_x + rel_x * Math.cos(angleOffset) - rel_y * Math.sin(angleOffset)));
            y = Math.toIntExact(Math.round(a_y + rel_x * Math.sin(angleOffset) + rel_y * Math.cos(angleOffset)));
            if (x < 0 || x > FRAME_WIDTH || y < 0 || y > FRAME_HEIGHT) {
                continue;
            }

            if (randomizeDotSize) {
                var size = RAND.nextInt(1, 10);
                g2.fillRect(x, y, size, size);
            } else {
                g2.fillRect(x, y, dotSize, dotSize);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        if (actionEvent.getSource() == timer) {
            angleOffset += ANGLE_CHANGE_SPEED;
            if (angleOffset > Math.PI * 2) {
                initAnchors();  // shuffle
                angleOffset = 0;
            }
            repaint();
        }
    }

    private void initDots() {
        dots = new int[DOT_COUNT * 2];
        for (int i = 0; i < DOT_COUNT * 2; i += 2) {
            dots[i] = RAND.nextInt(FRAME_WIDTH);
            dots[i + 1] = RAND.nextInt(FRAME_HEIGHT);
        }
    }

    private void initAnchors() {
        anchors = new int[ANCHOR_COUNT * 2];
        for (int i = 0; i < ANCHOR_COUNT * 2; i += 2) {
            anchors[i] = RAND.nextInt(FRAME_WIDTH);
            anchors[i + 1] = RAND.nextInt(FRAME_HEIGHT);
        }
    }

    /**
     * @param dotIndex Index of x coord of dot in dots array
     * @return Index of x coord in anchors array
     */
    private int getDotAnchor(int dotIndex) {
        return (int) Math.floor((float) dotIndex / 2 * ((float) ANCHOR_COUNT / DOT_COUNT)) * 2;
    }
}
