package io.koosha.coldmonochrome.ij;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The two palettes Cold Monochrome applies, adjusted separately: one for the UI theme and one for the editor colour scheme. */
public record Palettes(Palette ui, Palette editor) {
  /** {@code editor.color07=rrggbb}, {@code ui.color07=rrggbb}, or {@code color07=rrggbb} for both palettes. */
  private static final Pattern ENTRY = Pattern.compile("^(?:(editor|ui)\\.)?(color\\d{2})\\s*=\\s*(\\S+)$");
  private static volatile Palettes shipped;

  /** The part of the IDE a palette colours. */
  public enum Target {
    EDITOR("Editor"),
    UI("UI");

    final String label;

    Target(String label) {
      this.label = label;
    }

    Target other() {
      return this == EDITOR ? UI : EDITOR;
    }
  }

  /**
   * The palettes the jar ships, from the repository's {@code palette} file as the justfile bundles it at
   * {@code /coldmonochrome/palette}: every slot of both palettes, the UI one with each value unique.
   */
  public static Palettes shipped() {
    Palettes result = shipped;
    if (result == null) {
      try (InputStream stream = Palettes.class.getResourceAsStream("/coldmonochrome/palette")) {
        if (stream == null) {
          throw new IllegalStateException("Missing /coldmonochrome/palette resource");
        }
        result = read(new String(stream.readAllBytes(), StandardCharsets.UTF_8), null);
      }
      catch (IOException e) {
        throw new UncheckedIOException(e);
      }
      shipped = result;
    }
    return result;
  }

  public Palette get(Target target) {
    return target == Target.UI ? ui : editor;
  }

  public Palettes with(Target target, Palette palette) {
    return target == Target.UI ? new Palettes(palette, editor) : new Palettes(ui, palette);
  }

  public boolean isShipped() {
    return equals(shipped());
  }

  /** Every slot of both palettes, one {@code editor.colorNN=rrggbb} or {@code ui.colorNN=rrggbb} line each. */
  public String format() {
    StringBuilder text = new StringBuilder("# Cold Monochrome palettes: import in the palette window with Ctrl+O.\n");
    for (Target target : Target.values()) {
      String prefix = target.name().toLowerCase(Locale.ROOT) + ".";
      Palette palette = get(target);
      for (int slot = 0; slot < Palette.SIZE; slot++) {
        text.append(prefix).append(Palette.name(slot)).append('=').append(Palette.hex(palette.rgb(slot))).append('\n');
      }
    }
    return text.toString();
  }

  /**
   * Reads what {@link #format()} writes. A line without a prefix sets the slot in both palettes. Blank lines and
   * {@code #} comments are skipped; slots not named keep their shipped colour.
   *
   * @throws IllegalArgumentException naming the first line that is not an entry, or when there is no entry at all
   */
  public static Palettes parse(String text) {
    return read(text, shipped());
  }

  /**
   * @param base the colours of slots the text does not name; {@code null} requires the text to name every slot of
   *             both palettes
   */
  private static Palettes read(String text, Palettes base) {
    int[][] rgb = new int[2][Palette.SIZE];
    boolean[][] seen = new boolean[2][Palette.SIZE];
    boolean any = false;
    String[] lines = text.split("\\R");
    for (int i = 0; i < lines.length; i++) {
      String line = lines[i].strip();
      if (line.isEmpty() || line.startsWith("#")) {
        continue;
      }
      Matcher matcher = ENTRY.matcher(line);
      int slot = matcher.matches() ? Palette.slotOf(matcher.group(2)) : -1;
      int value = slot >= 0 ? Palette.parseHex(matcher.group(3)) : -1;
      if (value < 0) {
        throw new IllegalArgumentException("Line " + (i + 1) + " is not a palette entry: " + line);
      }
      String target = matcher.group(1);
      for (Target each : Target.values()) {
        if (target == null || target.equals(each.name().toLowerCase(Locale.ROOT))) {
          rgb[each.ordinal()][slot] = value;
          seen[each.ordinal()][slot] = true;
        }
      }
      any = true;
    }
    if (!any) {
      throw new IllegalArgumentException("The file has no palette entries.");
    }
    for (Target each : Target.values()) {
      for (int slot = 0; slot < Palette.SIZE; slot++) {
        if (!seen[each.ordinal()][slot]) {
          if (base == null) {
            throw new IllegalArgumentException("No " + each.name().toLowerCase(Locale.ROOT) + "." + Palette.name(slot));
          }
          rgb[each.ordinal()][slot] = base.get(each).rgb(slot);
        }
      }
    }
    return new Palettes(Palette.of(rgb[Target.UI.ordinal()]), Palette.of(rgb[Target.EDITOR.ordinal()]));
  }
}
