public class Main {
    public static void main(String[] args) {
        var panel = new DrawingPanel();
        panel.setDotSize(10);
        panel.setAnchorCount(30);
        panel.setDotCount(300);
        panel.setAngleChangeSpeed(0.01f);
        panel.setAnchorBoxSize(300);
        panel.setRandomizeDotSize(true);
        panel.enableAnchorLines();
        panel.enableEpilepsy();  // raAInBOWwws
        // warning: add -Dsun.java2d.opengl=true as JVM arg for optimal performance
    }
}
