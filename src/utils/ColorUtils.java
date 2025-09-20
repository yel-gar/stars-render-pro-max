package utils;

import java.awt.*;
import java.awt.color.ColorSpace;
import java.util.Random;

public class ColorUtils {
    private static final Random RAND = new Random();

    public static Color getRandomColor() {
        return new Color(RAND.nextInt(256), RAND.nextInt(256), RAND.nextInt(256));
    }

    public static Color lerp(Color c1, Color c2, float factor) {
        var comp1 = c1.getColorComponents(null);
        var comp2 = c2.getColorComponents(null);
        var compOut = new float[3];

        for (int i = 0; i < 3; i++) {
            compOut[i] = lerpFloat(comp1[i], comp2[i], factor);
        }

        return new Color(compOut[0], compOut[1], compOut[2]);
    }

    public static float lerpFloat(float v1, float v2, float factor) {
        return v1 + (v2 - v1) * factor;
    }
}
