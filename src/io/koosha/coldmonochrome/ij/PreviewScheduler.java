package io.koosha.coldmonochrome.ij;

import javax.swing.Timer;
import java.util.function.Consumer;

/**
 * Paces live preview for a {@link PaletteEditor}: a light recolour shortly after each change, and a settled
 * action once the input has rested and no slider is being dragged.
 */
final class PreviewScheduler {
  private static final int LIVE_DELAY_MS = 80;
  private static final int SETTLE_DELAY_MS = 500;

  private final PaletteEditor editor;
  private final Consumer<Palettes> onSettled;
  private final Timer live;
  private final Timer settle;

  /** @param onSettled receives the editor's palettes once the user stops changing them */
  PreviewScheduler(PaletteEditor editor, Consumer<Palettes> onSettled) {
    this.editor = editor;
    this.onSettled = onSettled;
    live = new Timer(LIVE_DELAY_MS, e -> PaletteApplier.preview(editor.palettes()));
    live.setRepeats(false);
    settle = new Timer(SETTLE_DELAY_MS, e -> settle());
    settle.setRepeats(false);
  }

  void changed() {
    live.restart();
    settle.restart();
  }

  /** Runs a pending settled action now; for closing the editor. */
  void flush() {
    boolean pending = settle.isRunning();
    stop();
    if (pending) {
      onSettled.accept(editor.palettes());
    }
  }

  void stop() {
    live.stop();
    settle.stop();
  }

  private void settle() {
    // A held slider knob is still input: re-installing its UI now would drop the drag.
    if (editor.isAdjusting()) {
      settle.restart();
    }
    else {
      live.stop();
      onSettled.accept(editor.palettes());
    }
  }
}
