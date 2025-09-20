import utils.ColorUtils;

import java.awt.*;

public class Dot {
    private static final int
            MIN_SIZE = 2,
            MAX_SIZE = 10;

    public int x, y;
    private float rotationFactor;
    private Color startColor, endColor;
    private float colorInterpolationFactor;
    private float colorInterpolationSpeed;
    private float sizeInterpolationFactor;
    private float sizeInterpolationSpeed;

    public float getRotationFactor() {
        return rotationFactor;
    }

    public Dot(int x, int y, float colorInterpolationSpeed, float sizeInterpolationSpeed, float rotationFactor) {
        this.x = x;
        this.y = y;
        startColor = ColorUtils.getRandomColor();
        endColor = ColorUtils.getRandomColor();
        this.colorInterpolationSpeed = colorInterpolationSpeed;
        this.sizeInterpolationSpeed = sizeInterpolationSpeed;
        this.rotationFactor = rotationFactor;
    }

    public Color getColor() {
        colorInterpolationFactor += colorInterpolationSpeed;
        if (colorInterpolationFactor > 1) {
            colorInterpolationFactor = 0;
            startColor = endColor;
            endColor = ColorUtils.getRandomColor();
        }

        return ColorUtils.lerp(startColor, endColor, colorInterpolationFactor);
    }

    public int getSize() {
        sizeInterpolationFactor += sizeInterpolationSpeed;
        if (sizeInterpolationFactor >= 1 || sizeInterpolationFactor <= 0) {
            sizeInterpolationSpeed = -sizeInterpolationSpeed;
        }

        return (int) ColorUtils.lerpFloat(MIN_SIZE, MAX_SIZE, sizeInterpolationFactor);
    }
}
