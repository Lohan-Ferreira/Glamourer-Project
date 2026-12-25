package nax.glamourer.paint;

import java.util.List;

/**
 * Pure colour logic shared by palette rendering, live previews and (indirectly) server validation.
 * All colours passed to this class are opaque 0xRRGGBB values; pixel alpha is handled separately.
 */
public final class PaintLogic {
    private static final float GRAY_SATURATION = 0.12F;
    private static final float GRAY_MATCH_SATURATION = 0.18F;
    private static final float HUE_TOLERANCE = 34.0F;
    private static final float MIN_MATCH_VALUE = 0.065F;
    private static final float MIN_MATCH_SATURATION = 0.08F;

    private PaintLogic() {
    }

    public static int recolorRgb(int rgb, List<PaintOp> operations) {
        int current = rgb & PaintOp.MAX_COLOR;
        for (PaintOp operation : operations) {
            if (current == operation.fromColor()) {
                current = operation.toColor();
            } else if (operation.recolorSimilarShades() && isSimilarShade(current, operation.fromColor())) {
                current = remapSimilarShade(current, operation.fromColor(), operation.toColor());
            }
        }
        return current;
    }

    /**
     * Whether a pixel colour belongs to the same colour family as the picked swatch. Ordinary
     * coloured materials match by hue (with dark outlines and near-white highlights excluded);
     * neutral materials match a brightness band of grey shades.
     */
    public static boolean isSimilarShade(int candidate, int reference) {
        if ((candidate & PaintOp.MAX_COLOR) == (reference & PaintOp.MAX_COLOR)) {
            return true;
        }

        Hsv referenceHsv = rgbToHsv(reference);
        Hsv candidateHsv = rgbToHsv(candidate);

        if (referenceHsv.value() < MIN_MATCH_VALUE) {
            return candidateHsv.saturation() <= 0.30F && candidateHsv.value() <= 0.22F;
        }

        if (referenceHsv.saturation() < GRAY_SATURATION) {
            return candidateHsv.saturation() <= GRAY_MATCH_SATURATION
                    && Math.abs(candidateHsv.value() - referenceHsv.value()) <= 0.45F;
        }

        if (candidateHsv.value() < MIN_MATCH_VALUE || candidateHsv.saturation() < MIN_MATCH_SATURATION) {
            return false;
        }

        float hueDistance = Math.abs(candidateHsv.hue() - referenceHsv.hue());
        hueDistance = Math.min(hueDistance, 360.0F - hueDistance);
        return hueDistance <= HUE_TOLERANCE;
    }

    /**
     * Maps a matching shade along a ramp while preserving its luminance relative to the reference
     * colour. For example, a highlight brighter than the picked swatch stays brighter by the same
     * ratio after the swatch is moved to the replacement colour.
     */
    public static int remapSimilarShade(int candidate, int reference, int replacement) {
        if ((candidate & PaintOp.MAX_COLOR) == (reference & PaintOp.MAX_COLOR)) {
            return replacement & PaintOp.MAX_COLOR;
        }

        float referenceLuminance = relativeLuminance(reference);
        float replacementLuminance = relativeLuminance(replacement);
        float candidateLuminance = relativeLuminance(candidate);

        float newLuminance;
        if (referenceLuminance < 1.0E-5F) {
            newLuminance = replacementLuminance;
        } else {
            newLuminance = replacementLuminance * (candidateLuminance / referenceLuminance);
        }
        newLuminance = clamp(newLuminance, 0.0F, 1.0F);

        if (newLuminance <= 1.0E-6F) {
            return 0;
        }

        Hsv replacementHsv = rgbToHsv(replacement);
        if (replacementHsv.saturation() < 1.0E-4F) {
            int gray = linearToSrgbByte(newLuminance);
            return gray << 16 | gray << 8 | gray;
        }

        // Find the value for the replacement hue/saturation that gives the required luminance.
        float low = 0.0F;
        float high = 1.0F;
        for (int i = 0; i < 14; i++) {
            float middle = (low + high) * 0.5F;
            float luminance = relativeLuminance(hsvToRgb(replacementHsv.hue(), replacementHsv.saturation(), middle));
            if (luminance < newLuminance) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return hsvToRgb(replacementHsv.hue(), replacementHsv.saturation(), (low + high) * 0.5F);
    }

    public static float relativeLuminance(int rgb) {
        float red = srgbToLinear((rgb >> 16 & 0xFF) / 255.0F);
        float green = srgbToLinear((rgb >> 8 & 0xFF) / 255.0F);
        float blue = srgbToLinear((rgb & 0xFF) / 255.0F);
        return 0.2126F * red + 0.7152F * green + 0.0722F * blue;
    }

    public static Hsv rgbToHsv(int rgb) {
        float red = (rgb >> 16 & 0xFF) / 255.0F;
        float green = (rgb >> 8 & 0xFF) / 255.0F;
        float blue = (rgb & 0xFF) / 255.0F;
        float max = Math.max(red, Math.max(green, blue));
        float min = Math.min(red, Math.min(green, blue));
        float delta = max - min;

        float hue = 0.0F;
        if (delta > 1.0E-6F) {
            if (max == red) {
                hue = 60.0F * (((green - blue) / delta) % 6.0F);
            } else if (max == green) {
                hue = 60.0F * ((blue - red) / delta + 2.0F);
            } else {
                hue = 60.0F * ((red - green) / delta + 4.0F);
            }
        }
        if (hue < 0.0F) {
            hue += 360.0F;
        }

        float saturation = max <= 1.0E-6F ? 0.0F : delta / max;
        return new Hsv(hue, saturation, max);
    }

    public static int hsvToRgb(float hue, float saturation, float value) {
        hue = ((hue % 360.0F) + 360.0F) % 360.0F;
        saturation = clamp(saturation, 0.0F, 1.0F);
        value = clamp(value, 0.0F, 1.0F);

        float chroma = value * saturation;
        float section = hue / 60.0F;
        float second = chroma * (1.0F - Math.abs(section % 2.0F - 1.0F));
        float match = value - chroma;

        float red;
        float green;
        float blue;
        if (section < 1.0F) {
            red = chroma;
            green = second;
            blue = 0.0F;
        } else if (section < 2.0F) {
            red = second;
            green = chroma;
            blue = 0.0F;
        } else if (section < 3.0F) {
            red = 0.0F;
            green = chroma;
            blue = second;
        } else if (section < 4.0F) {
            red = 0.0F;
            green = second;
            blue = chroma;
        } else if (section < 5.0F) {
            red = second;
            green = 0.0F;
            blue = chroma;
        } else {
            red = chroma;
            green = 0.0F;
            blue = second;
        }

        int r = Math.round(clamp(red + match, 0.0F, 1.0F) * 255.0F);
        int g = Math.round(clamp(green + match, 0.0F, 1.0F) * 255.0F);
        int b = Math.round(clamp(blue + match, 0.0F, 1.0F) * 255.0F);
        return r << 16 | g << 8 | b;
    }

    public static String toHex(int rgb) {
        return String.format("#%06X", rgb & PaintOp.MAX_COLOR);
    }

    public static int parseHex(String text) {
        if (text == null) {
            return -1;
        }
        String cleaned = text.trim();
        if (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        }
        if (cleaned.length() != 6) {
            return -1;
        }
        try {
            return Integer.parseInt(cleaned, 16) & PaintOp.MAX_COLOR;
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private static float srgbToLinear(float channel) {
        return channel <= 0.04045F ? channel / 12.92F : (float) Math.pow((channel + 0.055F) / 1.055F, 2.4F);
    }

    private static int linearToSrgbByte(float linear) {
        float channel = linear <= 0.0031308F ? linear * 12.92F : 1.055F * (float) Math.pow(linear, 1.0F / 2.4F) - 0.055F;
        return Math.round(clamp(channel, 0.0F, 1.0F) * 255.0F);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public record Hsv(float hue, float saturation, float value) {
    }
}
