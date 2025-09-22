import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.stream.IntStream;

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

            // Create a buffered image for thread-safe pixel manipulation
            BufferedImage buffer = new BufferedImage(FRAME_WIDTH, FRAME_HEIGHT, BufferedImage.TYPE_INT_RGB);

// Parallel processing of each row (y-coordinate)
            IntStream.range(0, FRAME_HEIGHT).parallel().forEach(j -> {
                for (int i = 0; i < FRAME_WIDTH; i++) {
                    double minDist = minDistance;
                    // Iterate over each dot to find the minimum distance
                    for (int k = 0; k < dotCount * 2; k += 2) {
                        double x1 = remap[k];
                        double y1 = remap[k + 1];
                        double dx = x1 - i;
                        double dy = y1 - j;
                        // Avoid Math.sqrt for comparison, use squared distance
                        double squaredDist = dx * dx + dy * dy;
                        if (squaredDist < minDist * minDist) {
                            minDist = Math.sqrt(squaredDist);
                        }
                    }
                    // Compute color value and clamp between 0-255
                    int color = (int) ((minDist / minDistance) * 255);
                    color = Math.min(255, Math.max(0, color));
                    // Set RGB value directly in the buffer
                    buffer.setRGB(i, j, new Color(0, color, color).getRGB());
                }
            });

// Draw the buffered image in one operation
            g2.drawImage(buffer, 0, 0, null);
        }
    }
}
