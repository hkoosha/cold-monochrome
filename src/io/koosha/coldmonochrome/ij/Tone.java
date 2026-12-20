package io.koosha.coldmonochrome.ij;

/**
 * Brightness steps along the curve the shipped palette follows, which has two parts:
 * <ul>
 *   <li>Shades. color00 to color08 keep the ratio between their channels (green about 0.886 of blue, red about 0.1
 *   of blue) and each is the next one scaled down, by about 1.37 on average: blue runs 18, 25, 35, 52, 72, 103, 140,
 *   176, 217. Scaling moves every channel by the same factor, so a small channel gains or loses little.</li>
 *   <li>Tints. color12 to color09 are {@code 00bcd4} (color13) mixed with white, by 0.149, 0.302, 0.502 and 0.702:
 *   every channel moves the same fraction of its distance to 255, so a small channel gains the most.</li>
 * </ul>
 * A colour's tone is its <em>pure</em> form, the colour scaled until its brightest channel is 255, and a level in
 * presses. At level 0 it is the pure form; below it the pure form is scaled toward black, above it mixed toward
 * white. A colour that is not yet pure darkens and brightens by scaling, and reaches white by mixing only once its
 * brightest channel is full.
 */
final class Tone {
  /** Presses per step of the shipped palette. */
  private static final int PRESSES_PER_STEP = 4;
  /** The palette's shade factor per step: color00 to color08, blue 18 to 217 over 8 steps. */
  private static final double SHADE_PER_PRESS = Math.log(217.0 / 18.0) / 8 / PRESSES_PER_STEP;
  /** The palette's white fraction per step: color13 to color09, 0 to 0.702 over 4 steps. */
  private static final double TINT_PER_PRESS = 0.702 / 4 / PRESSES_PER_STEP;
  /** The darkest level: the brightest channel scaled down to 1. */
  private static final double MIN_LEVEL = Math.log(1.0 / 255) / SHADE_PER_PRESS;
  /** The level at which the mix is white. */
  private static final double MAX_LEVEL = 1 / TINT_PER_PRESS;

  private final double[] pure;
  private final double level;

  private Tone(double[] pure, double level) {
    this.pure = pure;
    this.level = level;
  }

  /** The tone of {@code rgb}, at the level that gives back {@code rgb}; null for black, which has no hue. */
  static Tone of(int rgb) {
    int[] channels = {rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF};
    int max = Math.max(channels[0], Math.max(channels[1], channels[2]));
    if (max == 0) {
      return null;
    }
    double[] pure = new double[3];
    for (int i = 0; i < 3; i++) {
      pure[i] = channels[i] * 255.0 / max;
    }
    return new Tone(pure, Math.log(max / 255.0) / SHADE_PER_PRESS);
  }

  /** This tone moved by {@code presses}: positive brightens, negative darkens; it stops at white and near black. */
  Tone step(int presses) {
    return new Tone(pure, Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level + presses)));
  }

  int rgb() {
    int rgb = 0;
    for (double channel : pure) {
      double value = level <= 0
                     ? channel * Math.exp(level * SHADE_PER_PRESS)
                     : channel + (255 - channel) * level * TINT_PER_PRESS;
      rgb = rgb << 8 | (int)Math.max(0, Math.min(255, Math.round(value)));
    }
    return rgb;
  }
}
