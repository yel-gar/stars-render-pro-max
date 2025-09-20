public class Main {
    public static void main(String[] args) {
        var panel = new DrawingPanel();
        panel.setAnchorCount(5);
        panel.setDotCount(500);
        panel.setAngleChangeSpeed(0.001f);
        panel.setAnchorBoxSize(300);
        panel.enableAnchorLines();
        panel.start();
        // warning: add -Dsun.java2d.opengl=true as JVM arg for optimal performance
    }
}
