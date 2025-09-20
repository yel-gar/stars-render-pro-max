import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class DrawingPanel extends JFrame implements ActionListener {
    private final int FRAME_WIDTH = 900;
    private final int FRAME_HEIGHT = 900;
    private final int TIMER_DELAY = 100;
    private final Timer timer = new Timer(TIMER_DELAY, this);
    private final Random RAND = new Random();


    private int[] dots;  // 1D array for optimization, goes like [p1_x, p1_y, p2_x, p2_y, ...]
    private int[] anchors;  // 1D array as well, amount of anchors should be less than DOT_COUNT and must be divisible
    private float angleOffset = 0;
    private final Canvas canvas;

    private int anchorBoxSize = 300;
    private int dotCount = 300;
    private int anchorCount = 300;
    private float angleChangeSpeed = 0.001f;
    private boolean epilepsyMode = false;
    private boolean randomizeDotSize = false;
    private boolean drawAnchorLines = false;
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

        canvas = new Canvas();
        canvas.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        setContentPane(canvas);

        timer.start();
    }


    public void setAnchorBoxSize(int anchorBoxSize) {
        this.anchorBoxSize = anchorBoxSize;
    }

    public void setDotCount(int dotCount) {
        this.dotCount = dotCount;
    }

    public void setAnchorCount(int anchorCount) {
        this.anchorCount = anchorCount;
    }

    public void setAngleChangeSpeed(float angleChangeSpeed) {
        this.angleChangeSpeed = angleChangeSpeed;
    }

    public void enableEpilepsy() {
        epilepsyMode = true;
    }

    public void enableAnchorLines() {
        drawAnchorLines = true;
    }

    public void setDotSize(int size) {
        dotSize = size;
    }

    public void setRandomizeDotSize(boolean value) {
        randomizeDotSize = value;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        if (actionEvent.getSource() == timer) {
            angleOffset += angleChangeSpeed;
            if (angleOffset > Math.PI * 2) {
                initAnchors();  // shuffle
                angleOffset = 0;
            }
            canvas.repaint();
        }
    }

    private void initDots() {
        dots = new int[dotCount * 2];
        for (int i = 0; i < dotCount * 2; i += 2) {
            dots[i] = RAND.nextInt(FRAME_WIDTH);
            dots[i + 1] = RAND.nextInt(FRAME_HEIGHT);
        }
    }

    private void initAnchors() {
        anchors = new int[anchorCount * 2];
        for (int i = 0; i < anchorCount * 2; i += 2) {
            anchors[i] = RAND.nextInt(FRAME_WIDTH / 2 - anchorBoxSize, FRAME_WIDTH / 2 + anchorBoxSize);
            anchors[i + 1] = RAND.nextInt(FRAME_HEIGHT / 2 - anchorBoxSize, FRAME_HEIGHT / 2 + anchorBoxSize);
        }
    }

    /**
     * @param dotIndex Index of x coord of dot in dots array
     * @return Index of x coord in anchors array
     */
    private int getDotAnchor(int dotIndex) {
        return (int) Math.floor((float) dotIndex / 2 * ((float) anchorCount / dotCount)) * 2;
    }

    class Canvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, FRAME_WIDTH, FRAME_HEIGHT);

            int x, y;
            for (int i = 0; i < dotCount * 2; i += 2) {
                if (epilepsyMode) {
                    g2.setColor(new Color(RAND.nextInt(256), RAND.nextInt(256), RAND.nextInt(256)));
                } else {
                    g2.setColor(Color.WHITE);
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
//            if (x < 0 || x > FRAME_WIDTH || y < 0 || y > FRAME_HEIGHT) {
//                continue;
//            }

                if (randomizeDotSize) {
                    var size = RAND.nextInt(1, 10);
                    g2.fillRect(x, y, size, size);
                } else {
                    g2.fillRect(x, y, dotSize, dotSize);
                }

                if (drawAnchorLines) {
                    g2.setColor(new Color(255, 255, 255, 30));
                    g2.drawLine(a_x, a_y, x, y);
                }
            }
        }
    }
}
