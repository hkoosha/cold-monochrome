package io.koosha.coldmonochrome.ij;

import com.intellij.ui.svg.SvgAttributePatcher;
import com.intellij.util.SVGLoader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Runs the theme's own icon patcher, then swaps every shipped palette colour for the user's.
 * The theme maps icon colours to shipped palette values, so one swap covers all themed icons,
 * including this plugin's own SVGs.
 */
final class RemappingColorPatcher implements SVGLoader.SvgElementColorPatcherProvider {
  private static final long PATCHER_ID = 0x1CEC01DL;
  private static final String[] COLOR_ATTRIBUTES = {"fill", "stroke", "stop-color"};

  private final @Nullable SVGLoader.SvgElementColorPatcherProvider base;
  private final Map<String, String> replacements;
  private final long paletteHash;

  RemappingColorPatcher(@Nullable SVGLoader.SvgElementColorPatcherProvider base, Palette from, Palette to) {
    this.base = base;
    this.replacements = new HashMap<>();
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (from.rgb(slot) != to.rgb(slot)) {
        replacements.put("#" + Palette.hex(from.rgb(slot)), "#" + Palette.hex(to.rgb(slot)));
      }
    }
    this.paletteHash = to.hashCode();
  }

  @Override
  public @NotNull SvgAttributePatcher attributeForPath(@NotNull String path) {
    SvgAttributePatcher inner = base == null ? null : base.attributeForPath(path);
    return new SvgAttributePatcher() {
      @Override
      public void patchColors(@NotNull Map<String, String> attributes) {
        if (inner != null) {
          inner.patchColors(attributes);
        }
        for (String name : COLOR_ATTRIBUTES) {
          String value = attributes.get(name);
          if (value != null) {
            String replacement = replacements.get(canonical(value));
            if (replacement != null) {
              attributes.put(name, replacement);
            }
          }
        }
      }
    };
  }

  @Override
  public long @NotNull [] digest() {
    long[] inner = base == null ? new long[0] : base.digest();
    long[] result = Arrays.copyOf(inner, inner.length + 2);
    result[inner.length] = paletteHash;
    result[inner.length + 1] = PATCHER_ID;
    return result;
  }

  private static String canonical(String value) {
    String color = value.trim().toLowerCase(Locale.ROOT);
    if (color.length() == 4 && color.charAt(0) == '#') {
      return "#" + color.charAt(1) + color.charAt(1) + color.charAt(2) + color.charAt(2) + color.charAt(3) + color.charAt(3);
    }
    return color;
  }
}
