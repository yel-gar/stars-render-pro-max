import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class DrawingPanel extends JFrame implements ActionListener {
    private final int FRAME_WIDTH = 900;
    private final int FRAME_HEIGHT = 900;
    private final int TIMER_DELAY = 10;
    private final Timer timer = new Timer(TIMER_DELAY, this);
    private final Random RAND = new Random();
    private final Canvas canvas;
    private Dot[] dots;
    private int[] anchors;  // 1D array as well, amount of anchors should be less than DOT_COUNT and must be divisible
    private float angleOffset = 0;
    private int anchorBoxSize = 300;
    private int dotCount = 300;
    private int anchorCount = 300;

    public void setMaxConnectDistance(int maxConnectDistance) {
        this.maxConnectDistance = maxConnectDistance;
    }

    private int maxConnectDistance = 50;
    private float angleChangeSpeed = 0.001f;
    private boolean drawAnchorLines = false;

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
    }

    public void start() {
        timer.start();
    }


    public void setAnchorBoxSize(int anchorBoxSize) {
        this.anchorBoxSize = anchorBoxSize;
        initAnchors();
    }

    public void setDotCount(int dotCount) {
        this.dotCount = dotCount;
        initDots();
    }

    public void setAnchorCount(int anchorCount) {
        this.anchorCount = anchorCount;
        initAnchors();
    }

    public void setAngleChangeSpeed(float angleChangeSpeed) {
        this.angleChangeSpeed = angleChangeSpeed;
    }

    public void enableAnchorLines() {
        drawAnchorLines = true;
    }

    @Override
    public void actionPerformed(ActionEvent actionEvent) {
        if (actionEvent.getSource() == timer) {
            angleOffset += angleChangeSpeed;
            canvas.repaint();
        }
    }

    private void initDots() {
        dots = new Dot[dotCount];
        for (int i = 0; i < dotCount; i++) {
            dots[i] = new Dot(RAND.nextInt(FRAME_WIDTH), RAND.nextInt(FRAME_HEIGHT), RAND.nextFloat(0.0001f, 0.01f), RAND.nextFloat(0.0001f, 0.01f), RAND.nextFloat(-1.0f, 1.0f));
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
        return (int) Math.floor(dotIndex * ((float) anchorCount / dotCount)) * 2;
    }

    class Canvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, FRAME_WIDTH, FRAME_HEIGHT);

            int x, y;
            Dot dot;
            int size;
            int[] remappedDots = new int[dotCount * 2];
            for (int i = 0; i < dotCount; i++) {
                dot = dots[i];
                g2.setColor(dot.getColor());
                x = dot.x;
                y = dot.y;
                // rotate relative to dot anchor
                var anchorIndex = getDotAnchor(i);
                var a_x = anchors[anchorIndex];
                var a_y = anchors[anchorIndex + 1];
                var rel_x = x - a_x;
                var rel_y = y - a_y;
                var offset = angleOffset * dot.getRotationFactor();
                x = Math.toIntExact(Math.round(a_x + rel_x * Math.cos(offset) - rel_y * Math.sin(offset)));
                y = Math.toIntExact(Math.round(a_y + rel_x * Math.sin(offset) + rel_y * Math.cos(offset)));
                remappedDots[i * 2] = x;
                remappedDots[i * 2 + 1] = y;

                size = dot.getSize();
                g2.fillRect(x, y, size, size);

                if (drawAnchorLines) {
                    g2.setColor(new Color(255, 255, 255, 30));
                    g2.drawLine(a_x, a_y, x, y);
                }
            }

            g2.setColor(new Color(255, 255, 255, 30));
            int x2, y2;
            for (int i = 0; i < dotCount * 2; i += 2) {
                x = remappedDots[i];
                y = remappedDots[i + 1];
                for (int j = i + 2; j < dotCount * 2; j += 2) {
                    x2 = remappedDots[j];
                    y2 = remappedDots[j + 1];
                    if (Math.sqrt(Math.pow(x2-x, 2) + Math.pow(y2-y, 2)) < maxConnectDistance) {
                        g2.drawLine(x, y, x2, y2);
                    }
                }
            }
        }
    }
}
