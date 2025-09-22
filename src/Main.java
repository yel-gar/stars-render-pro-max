public class Main {
    public static void main(String[] args) {
        var panel = new DrawingPanel();
        panel.setAnchorCount(20);
        panel.setDotCount(300);
        panel.setAngleChangeSpeed(0.001f);
        panel.setAnchorBoxSize(300);
        panel.setMaxConnectDistance(100);
        //panel.enableAnchorLines();
        panel.start();
        // warning: add -Dsun.java2d.opengl=true as JVM arg for optimal performance
    }
}
