package io.koosha.coldmonochrome.ij;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonShortcuts;
import com.intellij.openapi.actionSystem.CustomShortcutSet;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.fileChooser.FileChooserFactory;
import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileWrapper;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.LayoutFocusTraversalPolicy;
import javax.swing.border.Border;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;

/**
 * The small palette window. One at a time: asking for it while it is open only switches the selected slot.
 *
 * <p>It is a modeless dialog, a regular top-level window, rather than a {@code JBPopup}. Popup windows close
 * when focus moves to another application, and on Wayland the compositor dismisses them outright; a dialog stays
 * until Escape or its close button. Changes are stored once the input rests, since there is no OK button.
 */
final class PalettePopup extends DialogWrapper {
  private static final String TITLE = "Cold Monochrome Palette";

  /** This plugin's version from its descriptor, or "(unknown version)" if the platform cannot say. */
  private static String version() {
    IdeaPluginDescriptor plugin = PluginManagerCore.getPlugin(PluginId.getId("io.koosha.coldmonochrome.ij"));
    return plugin != null && plugin.getVersion() != null ? plugin.getVersion() : "(unknown version)";
  }

  private static @Nullable PalettePopup open;
  /** The slot the window last showed, for opening it without a slot. */
  private static int lastSlot = 13;
  /** The palette the window last edited; it reopens on the same one. */
  private static Palettes.Target lastTarget = Palettes.Target.EDITOR;
  /**
   * Whether the shortcut help was open when the window last closed; kept until the IDE exits, not stored. Open on
   * the first window.
   */
  private static boolean helpShown = true;
  /** Undo history of every window, kept until the IDE exits; import clears it. */
  private static final PaletteEditor.Memory memory = new PaletteEditor.Memory();

  private final PaletteEditor editor;
  private final PreviewScheduler scheduler;
  /** The bound action a held key is repeating, and the undo batch its steps join; see {@link #bind}. */
  private @Nullable Object heldAction;
  private @Nullable Object heldBatch;
  /** Ends the hold on any key release. Never consumes the event. */
  private final KeyEventDispatcher releaseWatcher = e -> {
    if (e.getID() == KeyEvent.KEY_RELEASED) {
      heldAction = null;
    }
    return false;
  };

  /**
   * Opens the window on the last slot.
   *
   * <p>An open window without the keyboard focus is closed and opened again: on Wayland the compositor ignores an
   * application raising or focusing its own window, but focuses a new one. Its slot, palette, help and undo history
   * carry over.
   */
  static void show(@Nullable Project project) {
    PalettePopup current = open;
    if (current != null && current.isShowing()) {
      if (current.getWindow().isFocused()) {
        return;
      }
      current.close(CANCEL_EXIT_CODE);
    }
    open = new PalettePopup(project, lastSlot);
    open.show();
    // The window restores its last size, which fits only if the help is shown or hidden as it was then.
    open.pack();
  }

  /** Closes the window, storing pending changes; for unloading the plugin. */
  static void closeIfOpen() {
    PalettePopup current = open;
    if (current != null && !current.isDisposed()) {
      current.close(CANCEL_EXIT_CODE);
    }
    open = null;
  }

  private PalettePopup(@Nullable Project project, int slot) {
    super(project, true, IdeModalityType.MODELESS);
    PreviewScheduler[] pending = new PreviewScheduler[1];
    editor = new PaletteEditor(PaletteSettings.getInstance().palettes(), lastTarget,
                               slot, memory, palettes -> pending[0].changed());
    scheduler = new PreviewScheduler(editor, PalettePopup::store);
    pending[0] = scheduler;
    // Tab cycles through the editor's inputs in layout order.
    editor.setFocusCycleRoot(true);
    editor.setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
    registerKeys();
    KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(releaseWatcher);
    editor.setHelp(HELP, "Cold Monochrome Theme " + version());
    if (helpShown) {
      editor.toggleHelp();
    }
    setTitle(TITLE);
    init();
  }

  /** The shortcut help Alt+H shows; keep it in step with {@link #registerKeys()}. */
  private static final String[][] HELP = {
    {"Alt+\u2190 / \u2192", "prev / next color"},
    {"Alt+Shift+\u2190 / \u2192", "add prev / next color"},
    {"Shift+click", "add / remove color"},
    {"Alt+0\u20269", "color00\u202609"},
    {"Alt+Shift+0\u20265", "color10\u202615"},
    {"Alt+R / G / B", "focus R / G / B"},
    {"Alt+M", "Editor / UI palette"},
    {"Ctrl+R", "reset color"},
    {"Ctrl+W", "copy from other palette"},
    {"Ctrl+Shift+W", "copy all from other palette"},
    {"Ctrl+Shift+R", "reset all colors"},
    {"Ctrl+F", "flip dark / light (again: back)"},
    {"Ctrl+G", "yellow (again: back)"},
    {"Ctrl+E / O", "export / import palettes"},
    {"Ctrl+Z", "swap with last"},
    {"Ctrl+Shift+Z / Y", "undo / redo"},
    {"Shift+\u2193 / \u2191", "slider \u2212 / + 1"},
    {"Ctrl+\u2193 / \u2191", "slider \u2212 / + 5"},
    {"Ctrl+Shift+\u2193 / \u2191", "slider \u2212 / + 20"},
    {"Shift+\u2190 / \u2192", "all \u2212 / + 1"},
    {"Ctrl+\u2190 / \u2192", "all \u2212 / + 5"},
    {"Ctrl+Shift+\u2190 / \u2192", "all \u2212 / + 20"},
    {"Ctrl+\u2212 / +", "darken / brighten"},
    {"Alt+H", "this help"},
    {"Esc", "close"},
  };

  /**
   * Keys while the window has focus:
   * <ul>
   *   <li>Escape closes it; Ctrl+R resets the selected colour, Ctrl+Shift+R every colour of the edited palette as one
   *   undo step; Ctrl+W copies the selected colour from the other palette, Editor or UI, Ctrl+Shift+W every colour
   *   as one undo step; Alt+M switches between the editor and UI palettes.</li>
   *   <li>For debugging: Ctrl+F gives the selected colour that of the slot opposite it in the palette's darkness
   *   order, Ctrl+G turns it pure yellow; pressed again on the colour it set, each brings back the one before.</li>
   *   <li>Ctrl+E exports both palettes, every slot, to a file; Ctrl+O imports such a file, replacing both palettes,
   *   storing them at once and clearing the undo history.</li>
   *   <li>Ctrl+Minus darkens and Ctrl+Plus brightens every selected colour by a quarter of a palette step, each along
   *   the shipped palette's curve ({@link Tone}), as one undo step. Ctrl+Equals and the keypad keys count as plus and
   *   minus too.</li>
   *   <li>Ctrl+Shift+Z undoes the selected colour's changes one step at a time, Ctrl+Shift+Y redoes them; Ctrl+Z
   *   swaps it with its value before the last change. A drag, a nudge, a reset or a hex value is one step; the
   *   repeats of a held key are recorded one by one but undone, redone and swapped as one. Each colour of each
   *   palette has its own history, which lasts until the IDE exits or an import.</li>
   *   <li>Alt+R, Alt+G, Alt+B focus the red, green, blue slider.</li>
   *   <li>Shift, Ctrl and Ctrl+Shift step by 1, 5 and 20: with Down and Up they move the focused slider, with Left
   *   and Right every slider together. Down and Up act only while a slider has the focus, and Left and Right pass
   *   through to the hex field while it has the focus.</li>
   *   <li>Alt+0 to Alt+9 select color00 to color09; Alt+Shift+0 to Alt+Shift+5 select color10 to color15, the
   *   slot's second digit, with Shift for the tens.</li>
   *   <li>Alt+Left and Alt+Right select the previous and next slot, wrapping around; with Shift they add it to the
   *   selection, as Shift+click on a swatch does. Every other edit acts on the slot the controls show.</li>
   *   <li>Alt+H shows or hides the shortcut help.</li>
   * </ul>
   */
  private void registerKeys() {
    DumbAwareAction.create(e -> close(CANCEL_EXIT_CODE))
      .registerCustomShortcutSet(CommonShortcuts.ESCAPE, editor, getDisposable());
    bind(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK, editor::resetSelected);
    bind(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK, editor::copyFromOther);
    bind(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, editor::copyAllFromOther);
    bind(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, editor::swapWithLast);
    bind(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, editor::undo);
    bind(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, editor::redo);
    bind(KeyEvent.VK_M, InputEvent.ALT_DOWN_MASK, editor::toggleTarget);
    bind(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK, this::exportPalettes);
    bind(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, editor::resetPalette);
    bind(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK, this::importPalettes);
    bind(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK, editor::toggleFlip);
    bind(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK, editor::toggleYellow);
    bind(KeyEvent.VK_MINUS, InputEvent.CTRL_DOWN_MASK, () -> editor.stepTone(-1));
    bind(KeyEvent.VK_SUBTRACT, InputEvent.CTRL_DOWN_MASK, () -> editor.stepTone(-1));
    // Plus is Shift+Equals on most layouts; Ctrl+Equals saves reaching for Shift.
    bind(KeyEvent.VK_EQUALS, InputEvent.CTRL_DOWN_MASK, () -> editor.stepTone(1));
    bind(KeyEvent.VK_EQUALS, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, () -> editor.stepTone(1));
    bind(KeyEvent.VK_PLUS, InputEvent.CTRL_DOWN_MASK, () -> editor.stepTone(1));
    bind(KeyEvent.VK_ADD, InputEvent.CTRL_DOWN_MASK, () -> editor.stepTone(1));
    bind(KeyEvent.VK_R, InputEvent.ALT_DOWN_MASK, () -> editor.focusChannel(0));
    bind(KeyEvent.VK_G, InputEvent.ALT_DOWN_MASK, () -> editor.focusChannel(1));
    bind(KeyEvent.VK_B, InputEvent.ALT_DOWN_MASK, () -> editor.focusChannel(2));
    int[][] steps = {{InputEvent.SHIFT_DOWN_MASK, 1}, {InputEvent.CTRL_DOWN_MASK, 5},
                     {InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, 20}};
    for (int[] step : steps) {
      int modifiers = step[0];
      int size = step[1];
      BooleanSupplier onSlider = () -> editor.focusedChannel() >= 0;
      bind(KeyEvent.VK_DOWN, modifiers, onSlider, () -> editor.nudge(editor.focusedChannel(), -size));
      bind(KeyEvent.VK_UP, modifiers, onSlider, () -> editor.nudge(editor.focusedChannel(), size));
      BooleanSupplier notInHex = () -> !editor.isEditingHex();
      bind(KeyEvent.VK_LEFT, modifiers, notInHex, () -> editor.nudge(-1, -size));
      bind(KeyEvent.VK_RIGHT, modifiers, notInHex, () -> editor.nudge(-1, size));
    }
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      int target = slot;
      boolean tens = slot >= 10;
      int keyCode = KeyEvent.VK_0 + slot % 10;
      int modifiers = tens ? InputEvent.ALT_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK : InputEvent.ALT_DOWN_MASK;
      bind(keyCode, modifiers, () -> editor.select(target));
    }
    bind(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK, () -> editor.select((editor.selected() + Palette.SIZE - 1) % Palette.SIZE));
    bind(KeyEvent.VK_RIGHT, InputEvent.ALT_DOWN_MASK, () -> editor.select((editor.selected() + 1) % Palette.SIZE));
    bind(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, () -> editor.extendSelection(-1));
    bind(KeyEvent.VK_RIGHT, InputEvent.ALT_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, () -> editor.extendSelection(1));
    bind(KeyEvent.VK_H, InputEvent.ALT_DOWN_MASK, editor::toggleHelp);
  }

  private void bind(int keyCode, int modifiers, Runnable action) {
    bind(keyCode, modifiers, () -> true, action);
  }

  /**
   * Binds a key that only acts while {@code enabled} holds; otherwise the key goes to the focused component.
   *
   * <p>Holding the key repeats the action; the steps of one hold form one undo batch ({@link PaletteEditor#batched}).
   * A hold is told apart by key events, not by time: it lasts while the same action keeps firing with no key released
   * in between, so two quick presses of the same key, or Ctrl+Plus straight after Ctrl+Minus, stay separate steps.
   * Auto-repeat sends only presses on both toolkits the IDE uses (X11 with detectable auto-repeat, and Wayland).
   */
  private void bind(int keyCode, int modifiers, BooleanSupplier enabled, Runnable action) {
    new DumbAwareAction() {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        if (heldAction != this) {
          heldAction = this;
          heldBatch = new Object();
        }
        editor.batched(heldBatch, action);
      }

      @Override
      public void update(@NotNull AnActionEvent e) {
        e.getPresentation().setEnabled(enabled.getAsBoolean());
      }

      @Override
      public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
      }
    }.registerCustomShortcutSet(new CustomShortcutSet(KeyStroke.getKeyStroke(keyCode, modifiers)), editor, getDisposable());
  }

  @Override
  protected @NotNull JComponent createCenterPanel() {
    return editor;
  }

  @Override
  public @Nullable JComponent getPreferredFocusedComponent() {
    return editor.preferredFocus();
  }

  @Override
  protected Action @NotNull [] createActions() {
    return new Action[0];
  }

  @Override
  protected @Nullable JComponent createSouthPanel() {
    return null;
  }

  @Override
  protected @Nullable Border createContentPaneBorder() {
    return JBUI.Borders.empty();
  }

  @Override
  protected @NotNull String getDimensionServiceKey() {
    return "ColdMonochrome.PaletteWindow";
  }

  @Override
  protected void dispose() {
    KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(releaseWatcher);
    scheduler.flush();
    lastSlot = editor.selected();
    lastTarget = editor.target();
    helpShown = editor.isHelpVisible();
    if (open == this) {
      open = null;
    }
    super.dispose();
  }

  /** Writes both palettes as shown, including changes not yet stored, to a file the user picks. */
  private void exportPalettes() {
    FileSaverDescriptor descriptor = new FileSaverDescriptor("Export Cold Monochrome Palettes", "", "palette");
    VirtualFileWrapper target = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, editor)
      .save(Path.of(System.getProperty("user.home")), "coldmonochrome");
    if (target == null) {
      return;
    }
    try {
      Files.writeString(target.getFile().toPath(), editor.palettes().format(), StandardCharsets.UTF_8);
    }
    catch (IOException e) {
      Messages.showErrorDialog(editor, "Cannot write " + target.getFile() + ": " + e.getMessage(), "Export Failed");
    }
  }

  /** Replaces both palettes with a file the user picks and stores them; a file that does not parse changes nothing. */
  private void importPalettes() {
    VirtualFile file = FileChooser.chooseFile(
      FileChooserDescriptorFactory.singleFile().withTitle("Import Cold Monochrome Palettes"), editor, null, null);
    if (file == null) {
      return;
    }
    Palettes imported;
    try {
      imported = Palettes.parse(VfsUtilCore.loadText(file));
    }
    catch (IOException | IllegalArgumentException e) {
      Messages.showErrorDialog(editor, "Cannot import " + file.getPresentableUrl() + ": " + e.getMessage(),
                               "Import Failed");
      return;
    }
    scheduler.stop();
    editor.setPalettes(imported);
    store(imported);
  }

  private static void store(Palettes palettes) {
    PaletteSettings settings = PaletteSettings.getInstance();
    if (!palettes.equals(settings.palettes())) {
      settings.setPalettes(palettes);
    }
    PaletteApplier.showStored();
  }
}
