import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class DrawingPanel extends JFrame implements ActionListener {
    private final int FRAME_WIDTH = 900;
    private final int FRAME_HEIGHT = 900;
    private final int TIMER_DELAY = 10;
    private final int PRECISION_STEP = 4;
    private final Timer timer = new Timer(TIMER_DELAY, this);
    private final Random RAND = new Random();


    private int[] dots;  // 1D array for optimization, goes like [p1_x, p1_y, p2_x, p2_y, ...]
    private int[] anchors;  // 1D array as well, amount of anchors should be less than DOT_COUNT and must be divisible
    private float angleOffset = 0;
    private final Canvas canvas;

    private int anchorBoxSize = 300;
    private int dotCount = 300;
    private int anchorCount = 300;
    private int minDistance = 100;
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
            int[] remap = new int[dotCount * 2];
            for (int i = 0; i < dotCount * 2; i += 2) {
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
                remap[i] = x;
                remap[i + 1] = y;
            }

            double minDist;
            int color;
            for (int i = 0; i < FRAME_WIDTH; i += PRECISION_STEP) {
                for (int j = 0; j < FRAME_HEIGHT; j += PRECISION_STEP) {
                    minDist = minDistance;
                    for (int k = 0; k < dotCount * 2; k += 2) {
                        x = remap[k];
                        y = remap[k + 1];
                        minDist = Math.min(minDist, Math.sqrt(Math.pow(x - i, 2) + Math.pow(y - j, 2)));
                    }
                    color = (int) ((minDist / minDistance) * 255);

                    g2.setColor(new Color(color, color, color));
                    g2.drawRect(i, j, 1, 1);
                }
            }
        }
    }
}
