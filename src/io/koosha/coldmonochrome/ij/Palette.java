package io.koosha.coldmonochrome.ij;

import java.awt.Color;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The sixteen Cold Monochrome colour slots, {@code color00} to {@code color15}, as 24-bit RGB values. The shipped ones are
 * {@link Palettes#shipped()}.
 */
public final class Palette {
  public static final int SIZE = 16;

  private static final Pattern HEX = Pattern.compile("^#?([0-9a-fA-F]{6})$");

  private final int[] rgb;

  private Palette(int[] rgb) {
    this.rgb = rgb;
  }

  /** The palette with {@code rgb[slot]} in each slot; the array must have {@link #SIZE} entries. */
  static Palette of(int[] rgb) {
    if (rgb.length != SIZE) {
      throw new IllegalArgumentException("A palette has " + SIZE + " slots, not " + rgb.length);
    }
    int[] copy = new int[SIZE];
    for (int slot = 0; slot < SIZE; slot++) {
      copy[slot] = rgb[slot] & 0xFFFFFF;
    }
    return new Palette(copy);
  }

  public static String name(int slot) {
    return String.format(Locale.ROOT, "color%02d", slot);
  }

  /** Parses {@code color07} into 7; returns -1 for anything else. */
  public static int slotOf(String name) {
    if (name == null || !name.matches("color\\d{2}")) {
      return -1;
    }
    int slot = Integer.parseInt(name.substring(5));
    return slot < SIZE ? slot : -1;
  }

  /** Lowercase {@code rrggbb} without a leading hash. */
  public static String hex(int rgb) {
    return String.format(Locale.ROOT, "%06x", rgb & 0xFFFFFF);
  }

  /** Parses {@code rrggbb} or {@code #rrggbb}; returns -1 when the text is not a colour. */
  public static int parseHex(String text) {
    Matcher matcher = HEX.matcher(text == null ? "" : text.trim());
    return matcher.matches() ? Integer.parseInt(matcher.group(1), 16) : -1;
  }

  public int rgb(int slot) {
    return rgb[slot];
  }

  public Color color(int slot) {
    return new Color(rgb[slot]);
  }

  public Palette with(int slot, int value) {
    int[] copy = rgb.clone();
    copy[slot] = value & 0xFFFFFF;
    return new Palette(copy);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Palette palette && Arrays.equals(rgb, palette.rgb);
  }

  @Override
  public int hashCode() {
    return Arrays.hashCode(rgb);
  }
}
