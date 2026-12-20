package io.koosha.coldmonochrome.ij;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.TreeMap;

/** Stores the slots the user changed in each palette; untouched slots follow the shipped palette. */
@Service(Service.Level.APP)
@State(name = "ColdMonochromePalette", storages = @Storage("coldmonochrome.xml"))
public final class PaletteSettings implements PersistentStateComponent<PaletteSettings.Overrides> {
  public static final class Overrides {
    /** UI palette: slot name ({@code color07}) to {@code rrggbb}. */
    public Map<String, String> uiColors = new TreeMap<>();
    /** Editor palette, in the same form. */
    public Map<String, String> editorColors = new TreeMap<>();
    /** The single palette of versions before 1.5, which coloured both; {@link #loadState} moves it into both. */
    public Map<String, String> colors = new TreeMap<>();
  }

  private Overrides overrides = new Overrides();

  public static PaletteSettings getInstance() {
    return ApplicationManager.getApplication().getService(PaletteSettings.class);
  }

  @Override
  public @NotNull Overrides getState() {
    return overrides;
  }

  @Override
  public void loadState(@NotNull Overrides state) {
    if (!state.colors.isEmpty()) {
      if (state.uiColors.isEmpty() && state.editorColors.isEmpty()) {
        state.uiColors = new TreeMap<>(state.colors);
        state.editorColors = new TreeMap<>(state.colors);
      }
      state.colors = new TreeMap<>();
    }
    overrides = state;
  }

  public Palettes palettes() {
    Palettes shipped = Palettes.shipped();
    return new Palettes(palette(overrides.uiColors, shipped.ui()), palette(overrides.editorColors, shipped.editor()));
  }

  public void setPalettes(Palettes palettes) {
    Palettes shipped = Palettes.shipped();
    Overrides next = new Overrides();
    next.uiColors = changedSlots(palettes.ui(), shipped.ui());
    next.editorColors = changedSlots(palettes.editor(), shipped.editor());
    overrides = next;
  }

  private static Palette palette(Map<String, String> colors, Palette shipped) {
    Palette palette = shipped;
    for (Map.Entry<String, String> entry : colors.entrySet()) {
      int slot = Palette.slotOf(entry.getKey());
      int rgb = Palette.parseHex(entry.getValue());
      if (slot >= 0 && rgb >= 0) {
        palette = palette.with(slot, rgb);
      }
    }
    return palette;
  }

  private static Map<String, String> changedSlots(Palette palette, Palette shipped) {
    Map<String, String> colors = new TreeMap<>();
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (palette.rgb(slot) != shipped.rgb(slot)) {
        colors.put(Palette.name(slot), Palette.hex(palette.rgb(slot)));
      }
    }
    return colors;
  }
}
