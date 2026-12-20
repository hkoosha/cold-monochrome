package io.koosha.coldmonochrome.ij;

import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Swatches for the sixteen slots and red, green and blue sliders for the selected one, in either palette: a switch
 * names the one being edited, Editor or UI, with the active one underlined.
 *
 * <p>The palette window's editor: one row of swatches, a line with the slot, its hex value, the switch and links,
 * then the sliders.
 */
final class PaletteEditor extends JPanel {
  private static final String[] CHANNEL_LETTERS = {"R", "G", "B"};

  /** What each slot colours in the editor scheme, from {@code templates/themes/coldmonochrome.xml}. */
  private static final String[] EDITOR_ROLES = {
    "Background, gutter, console",
    "Caret row, folded text, inlay hint fills",
    "Indent guides, right margin, lookup and doc popups",
    "Identifier under caret, whitespace",
    "Selection (active and inactive), scroll thumbs, deprecated strikeout",
    "Line numbers, unused code, hovered scroll thumbs",
    "Keywords, operators, punctuation, tags",
    "Doc tags, inlay hint text, VCS blame text",
    "Constants, numbers, annotations, errors, deleted lines",
    "Locals and parameters, Markdown headings, warnings",
    "Plain text, types, modified lines",
    "Functions, added lines",
    "Fields, keys, attributes, code spans",
    "Caret, links, string escapes",
    "Strings, visited links",
    "Comments",
  };

  /** What each slot colours in the UI theme, from {@code templates/themes/coldmonochrome.theme.json}. */
  private static final String[] UI_ROLES = {
    "Window, tool window and dialog background, text on accent",
    "Table stripes, current branch rows",
    "Menus, popups, tooltips, notifications, hairlines",
    "Inactive selection, progress tracks, secondary badges",
    "Scroll thumbs, slider track, disabled borders",
    "Popup and menu borders, inactive tab underline",
    "Disabled text, control borders",
    "Secondary text: hints, shortcuts, accelerators",
    "Errors",
    "Focus outline, warnings, completion matches",
    "Text, icons, button outlines",
    "Success, run button, green badges",
    "Link hover",
    "Accent: selection, default button, links, hover",
    "Visited links, purple badges and icons",
    "Rarely used: a mid tone of the parent theme's ramps",
  };

  private final Consumer<Palettes> onChange;
  private final Swatch[] swatches = new Swatch[Palette.SIZE];
  private final JSlider[] sliders = new JSlider[3];
  private final JBLabel[] valueLabels = new JBLabel[3];
  private final JBLabel title = new JBLabel();
  private final JBLabel role = new JBLabel();
  /**
   * Sized from the text it holds rather than a column count: the column width and the field's inner padding vary
   * with the font and the theme, and a seven-column field cut off the first characters.
   */
  private final JBTextField hexField = new JBTextField() {
    @Override
    public Dimension getPreferredSize() {
      Dimension size = super.getPreferredSize();
      Insets insets = getInsets();
      int text = getFontMetrics(getFont()).stringWidth("#WWWWWW") + insets.left + insets.right + JBUI.scale(5);
      return new Dimension(Math.max(size.width, text), size.height);
    }
  };
  /** The shortcut help, hidden until asked for. */
  private final JPanel helpPanel = new JPanel();
  private final Map<Palettes.Target, JBLabel> targetLabels = new EnumMap<>(Palettes.Target.class);
  /** Undo history and debugging switches; owned by the caller, so it can outlive this editor. */
  private final Memory memory;
  private Palettes working;
  private Palettes.Target target;
  private int selected;
  private boolean updatingControls;
  /** Whether a drag has recorded its step, so its further changes join that step rather than adding more. */
  private boolean stepOpen;
  /** The batch the steps being recorded join, or null for steps that stand alone; see {@link #batched}. */
  private Object batch;
  /**
   * Per slot, the tone the last brighten or darken left, kept so that steps in a row follow one curve exactly and
   * undo each other; any other change to a colour, or the other palette, starts a new one from the colour shown.
   */
  private final Tone[] tones = new Tone[Palette.SIZE];
  private final int[] toneRgbs = new int[Palette.SIZE];
  private Palettes.Target toneTarget;
  /** Slots selected with Shift besides {@link #selected}; brighten and darken change them all. */
  private final boolean[] alsoSelected = new boolean[Palette.SIZE];
  private static final int YELLOW = 0xFFFF00;

  /** @param memory the undo history to use and extend; {@link #setPalettes} clears it */
  PaletteEditor(Palettes initial, Palettes.Target target, int slot, Memory memory,
                Consumer<Palettes> onChange) {
    super(new BorderLayout());
    this.working = initial;
    this.target = target;
    this.selected = slot;
    this.memory = memory;
    this.onChange = onChange;

    hexField.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        int rgb = Palette.parseHex(hexField.getText());
        if (!updatingControls && rgb >= 0) {
          change(rgb, true);
        }
      }
    });
    for (int i = 0; i < Palette.SIZE; i++) {
      swatches[i] = new Swatch(i);
    }
    for (int i = 0; i < 3; i++) {
      sliders[i] = createSlider(i);
      valueLabels[i] = new JBLabel();
      // Wide enough for "255", so the slider keeps its width as values change.
      valueLabels[i].setPreferredSize(new Dimension(JBUI.scale(30), valueLabels[i].getPreferredSize().height));
    }
    add(buildPanel(), BorderLayout.NORTH);
    showTarget();
    showSelected();
  }

  private JSlider createSlider(int channel) {
    JSlider slider = new JumpSlider();
    // The wheel nudges by one, or by ten with Shift, which is easier to aim than dragging the knob.
    slider.addMouseWheelListener(e -> {
      int direction = (int)Math.signum(e.getPreciseWheelRotation());
      slider.setValue(slider.getValue() - direction * (e.isShiftDown() ? 10 : 1));
    });
    slider.addChangeListener(e -> {
      valueLabels[channel].setText(Integer.toString(slider.getValue()));
      if (!updatingControls) {
        change(sliderRgb(), false);
        // Releasing the knob ends the drag's step, even when the release itself changes nothing.
        if (!slider.getValueIsAdjusting()) {
          stepOpen = false;
        }
      }
    });
    return slider;
  }

  private JComponent buildPanel() {
    JPanel strip = new JPanel(new GridLayout(1, Palette.SIZE, JBUI.scale(2), 0));
    for (Swatch swatch : swatches) {
      strip.add(swatch);
    }

    ActionLink resetLink = new ActionLink("Reset");
    resetLink.addActionListener(e -> resetSelected());
    // Sits in the existing row, so the collapsed help adds no height.
    ActionLink helpLink = new ActionLink("?");
    helpLink.setToolTipText("Shortcuts (Alt+H)");
    helpLink.addActionListener(e -> toggleHelp());

    JPanel west = new JPanel(new FlowLayout(FlowLayout.LEFT, JBUI.scale(5), 0));
    west.add(title);
    west.add(hexField);
    JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, JBUI.scale(10), 0));
    east.add(targetSwitch());
    east.add(resetLink);
    east.add(helpLink);
    JPanel bar = new JPanel(new BorderLayout());
    bar.add(west, BorderLayout.WEST);
    bar.add(east, BorderLayout.EAST);

    JPanel rows = new JPanel(new GridLayout(3, 1, 0, 0));
    for (int i = 0; i < 3; i++) {
      JPanel row = new JPanel(new BorderLayout(JBUI.scale(5), 0));
      row.add(new JBLabel(CHANNEL_LETTERS[i]), BorderLayout.WEST);
      row.add(sliderRow(i), BorderLayout.CENTER);
      rows.add(row);
    }
    // The footnote: what the selected colour is used for, or the hovered one's.
    role.setFont(JBUI.Fonts.smallFont());
    role.setForeground(JBUI.CurrentTheme.ContextHelp.FOREGROUND);
    JPanel south = new JPanel(new BorderLayout(0, JBUI.scale(5)));
    south.add(rows, BorderLayout.CENTER);
    south.add(role, BorderLayout.SOUTH);

    JPanel panel = new JPanel(new BorderLayout(0, JBUI.scale(5)));
    panel.add(strip, BorderLayout.NORTH);
    panel.add(bar, BorderLayout.CENTER);
    panel.add(south, BorderLayout.SOUTH);

    helpPanel.setVisible(false);
    JPanel outer = new JPanel(new BorderLayout(0, JBUI.scale(10)));
    outer.setBorder(JBUI.Borders.empty(10));
    outer.add(panel, BorderLayout.CENTER);
    outer.add(helpPanel, BorderLayout.SOUTH);
    return outer;
  }

  /** "Editor · UI": a click on either name edits that palette. */
  private JComponent targetSwitch() {
    JPanel targetSwitch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    for (Palettes.Target each : Palettes.Target.values()) {
      if (!targetLabels.isEmpty()) {
        JBLabel separator = new JBLabel("\u00b7");
        separator.setForeground(JBUI.CurrentTheme.ContextHelp.FOREGROUND);
        separator.setBorder(JBUI.Borders.empty(0, 6));
        targetSwitch.add(separator);
      }
      JBLabel label = new JBLabel(each.label);
      label.setForeground(JBUI.CurrentTheme.Link.Foreground.ENABLED);
      label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      label.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
          setTarget(each);
        }
      });
      targetLabels.put(each, label);
      targetSwitch.add(label);
    }
    return targetSwitch;
  }

  private JComponent sliderRow(int channel) {
    JPanel row = new JPanel(new BorderLayout(JBUI.scale(5), 0));
    row.add(sliders[channel], BorderLayout.CENTER);
    row.add(valueLabels[channel], BorderLayout.EAST);
    return row;
  }

  /**
   * Fills the shortcut help: one {@code {keys, action}} pair per entry, in two columns that each
   * read top to bottom, then {@code footer} on its own line below. Each column is only as wide as its own entries,
   * so the help adds as little width as it can.
   */
  void setHelp(String[][] entries, String footer) {
    helpPanel.removeAll();
    helpPanel.setLayout(new GridBagLayout());
    int rows = (entries.length + 1) / 2;
    for (int index = 0; index < entries.length; index++) {
      int column = index / rows;
      int row = index % rows;
      GridBagConstraints at = new GridBagConstraints();
      at.gridy = row;
      at.anchor = GridBagConstraints.WEST;

      JBLabel keys = new JBLabel(entries[index][0]);
      keys.setFont(JBUI.Fonts.smallFont().asBold());
      at.gridx = column * 2;
      at.insets = JBUI.insets(1, column == 0 ? 0 : 20, 1, 8);
      helpPanel.add(keys, at);

      JBLabel action = new JBLabel(entries[index][1]);
      action.setFont(JBUI.Fonts.smallFont());
      action.setForeground(JBUI.CurrentTheme.ContextHelp.FOREGROUND);
      at.gridx = column * 2 + 1;
      at.insets = JBUI.insets(1, 0);
      // The last column takes the spare width, keeping both columns against the left edge.
      at.weightx = column == 1 ? 1 : 0;
      helpPanel.add(action, at);
    }
    JBLabel note = new JBLabel(footer);
    note.setFont(JBUI.Fonts.smallFont());
    note.setForeground(JBUI.CurrentTheme.ContextHelp.FOREGROUND);
    GridBagConstraints at = new GridBagConstraints();
    at.gridx = 0;
    at.gridy = rows;
    at.gridwidth = 4;
    at.anchor = GridBagConstraints.WEST;
    at.insets = JBUI.insetsTop(8);
    helpPanel.add(note, at);
  }

  /** Shows or hides the shortcut help and resizes the window around it. */
  void toggleHelp() {
    helpPanel.setVisible(!helpPanel.isVisible());
    revalidate();
    Window window = SwingUtilities.getWindowAncestor(this);
    if (window != null) {
      window.pack();
    }
  }

  boolean isHelpVisible() {
    return helpPanel.isVisible();
  }

  Palettes palettes() {
    return working;
  }

  Palettes.Target target() {
    return target;
  }

  /** Whether a slider knob is held down. */
  boolean isAdjusting() {
    for (JSlider slider : sliders) {
      if (slider.getValueIsAdjusting()) {
        return true;
      }
    }
    return false;
  }

  int selected() {
    return selected;
  }

  JComponent preferredFocus() {
    return sliders[0];
  }

  /** Selects {@code slot} alone. */
  void select(int slot) {
    selected = slot;
    Arrays.fill(alsoSelected, false);
    stepOpen = false;
    showSelected();
  }

  /** Adds {@code slot} to the selection, or takes it out again; the slot the controls show stays. */
  void toggleAlsoSelected(int slot) {
    if (slot != selected) {
      alsoSelected[slot] = !alsoSelected[slot];
      showSelected();
    }
  }

  /** Extends the selection to the slot {@code delta} away, wrapping around, and shows that one in the controls. */
  void extendSelection(int delta) {
    alsoSelected[selected] = true;
    selected = (selected + delta + Palette.SIZE) % Palette.SIZE;
    alsoSelected[selected] = false;
    stepOpen = false;
    showSelected();
  }

  /** Whether {@code slot} is selected, as the slot the controls show or with Shift. */
  private boolean isSelected(int slot) {
    return slot == selected || alsoSelected[slot];
  }

  /** Switches to editing the other palette; the selected slot stays. */
  void toggleTarget() {
    setTarget(target.other());
  }

  private void setTarget(Palettes.Target next) {
    target = next;
    stepOpen = false;
    showTarget();
    showSelected();
  }

  /** Underlines the edited palette's name in the switch. */
  private void showTarget() {
    for (Map.Entry<Palettes.Target, JBLabel> entry : targetLabels.entrySet()) {
      Font font = entry.getValue().getFont();
      Map<TextAttribute, Object> attributes = new HashMap<>(font.getAttributes());
      attributes.put(TextAttribute.UNDERLINE, entry.getKey() == target ? TextAttribute.UNDERLINE_ON : -1);
      entry.getValue().setFont(font.deriveFont(attributes));
    }
  }

  /**
   * Steps the selected colour back to its value before the last change; nothing when there is none. A change made
   * as part of a batch, such as a held key or a reset of the whole palette, steps back as a whole: every step of it
   * in the selected colour, and in every other colour whose latest steps belong to it.
   */
  void undo() {
    travel(h -> h.undo, h -> h.redo, false);
  }

  /** Reapplies the selected colour's last undone change, the whole batch when it was one; nothing when there is none. */
  void redo() {
    travel(h -> h.redo, h -> h.undo, false);
  }

  /**
   * Swaps the selected colour with its value before the last change, so pressing it again swaps back; a batch swaps
   * as one, folding into a single step. Otherwise the history keeps its length: undo afterwards goes to whichever of
   * the two is not showing.
   */
  void swapWithLast() {
    travel(h -> h.undo, h -> h.undo, true);
  }

  /**
   * Records the steps {@code action} makes as part of {@code batch}, an identity token: undo, redo and swap then take
   * all consecutive steps of one batch together. Each step is still recorded on its own. A null batch records each
   * step alone.
   */
  void batched(Object batch, Runnable action) {
    Object outer = this.batch;
    this.batch = batch;
    try {
      action.run();
    }
    finally {
      this.batch = outer;
    }
  }

  /**
   * Takes the selected slot's top step off {@code from}, and with it the steps under it of the same batch, shows the
   * colour they lead back to and puts the colours they replace on {@code to}. A batch also takes along every other
   * slot whose top steps on {@code from} belong to it. Records no new step.
   *
   * @param fold put only one step on {@code to} per slot, the colour shown before; for swapping, where {@code from}
   *             and {@code to} are the same history
   */
  private void travel(Function<History, Deque<Step>> from, Function<History, Deque<Step>> to, boolean fold) {
    History[] slots = memory.histories.get(target);
    Step top = from.apply(slots[selected]).peek();
    if (top == null) {
      return;
    }
    Object group = top.group();
    Palette palette = current();
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      Deque<Step> source = from.apply(slots[slot]);
      if (slot != selected && (group == null || source.peek() == null || source.peek().group() != group)) {
        continue;
      }
      // Pop first and push after: for a swap the two are the same stack.
      int shown = palette.rgb(slot);
      Deque<Step> replaced = new ArrayDeque<>();
      int rgb = shown;
      do {
        Step step = source.pop();
        replaced.addLast(new Step(rgb, group));
        rgb = step.rgb();
      }
      while (group != null && source.peek() != null && source.peek().group() == group);
      Deque<Step> destination = to.apply(slots[slot]);
      if (fold) {
        destination.push(new Step(shown, group));
      }
      else {
        replaced.forEach(destination::push);
      }
      palette = palette.with(slot, rgb);
    }
    stepOpen = false;
    working = working.with(target, palette);
    showSelected();
    onChange.accept(working);
  }

  /** Replaces both palettes, as on import or reset; the undo history of the replaced colours goes with them. */
  void setPalettes(Palettes palettes) {
    working = palettes;
    clearHistory();
    showSelected();
  }

  /** Drops the undo history and debugging switches, and the tone being stepped. */
  private void clearHistory() {
    memory.clear();
    stepOpen = false;
    Arrays.fill(tones, null);
  }

  /** Restores the selected slot's shipped colour in the edited palette. */
  void resetSelected() {
    change(Palettes.shipped().get(target).rgb(selected), false);
  }

  /** Gives the selected slot of the edited palette that slot's colour in the other palette, as one undo step. */
  void copyFromOther() {
    change(working.get(target.other()).rgb(selected), false);
  }

  /**
   * Gives the selected slot the colour of the slot opposite it on the edited palette's darkness spectrum: the slots
   * ordered by relative luminance, darkest first, the first trading with the last. On a colour this set, brings back
   * the colour it had. For debugging.
   */
  void toggleFlip() {
    toggle(memory.flip, current().rgb(mirrorSlot()));
  }

  /**
   * Makes the selected colour pure yellow, {@code ffff00}, to spot where it is used; on a colour this made yellow,
   * brings back the colour it had. For debugging.
   */
  void toggleYellow() {
    toggle(memory.yellow, YELLOW);
  }

  /**
   * Sets the selected slot to {@code replacement}, remembering its colour; when the slot still shows the colour
   * {@code toggle} last set there, restores the remembered one instead. Either way it is an undo step.
   */
  private void toggle(Toggle toggle, int replacement) {
    int[] before = toggle.before[target.ordinal()];
    int[] after = toggle.after[target.ordinal()];
    int rgb = current().rgb(selected);
    if (before[selected] >= 0 && after[selected] == rgb) {
      int previous = before[selected];
      before[selected] = -1;
      change(previous, false);
    }
    else {
      before[selected] = rgb;
      after[selected] = replacement;
      change(replacement, false);
    }
  }

  /** The slot at the selected one's mirrored place in the edited palette's luminance order; ties keep slot order. */
  private int mirrorSlot() {
    Palette palette = current();
    double[] luminance = new double[Palette.SIZE];
    Integer[] order = new Integer[Palette.SIZE];
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      luminance[slot] = luminance(palette.rgb(slot));
      order[slot] = slot;
    }
    Arrays.sort(order, (a, b) -> Double.compare(luminance[a], luminance[b]));
    int rank = Arrays.asList(order).indexOf(selected);
    return order[Palette.SIZE - 1 - rank];
  }

  /** WCAG relative luminance of an sRGB colour, 0 for black to 1 for white. */
  private static double luminance(int rgb) {
    double[] weights = {0.2126, 0.7152, 0.0722};
    double sum = 0;
    for (int i = 0; i < 3; i++) {
      double c = (rgb >> (16 - 8 * i) & 0xFF) / 255.0;
      sum += weights[i] * (c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4));
    }
    return sum;
  }

  /**
   * Restores every shipped colour of the edited palette as one undo step: undoing it on any colour it changed brings
   * back each of those colours that has not changed since.
   */
  void resetPalette() {
    replacePalette(Palettes.shipped().get(target));
  }

  /** Gives the edited palette every colour of the other palette, Editor or UI, as one undo step like a reset. */
  void copyAllFromOther() {
    replacePalette(working.get(target.other()));
  }

  /** Sets the edited palette to {@code next}; every colour that changes gets a step of one shared undo batch. */
  private void replacePalette(Palette next) {
    Palette palette = current();
    if (palette.equals(next)) {
      return;
    }
    Object group = new Object();
    History[] slots = memory.histories.get(target);
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (palette.rgb(slot) != next.rgb(slot)) {
        slots[slot].undo.push(new Step(palette.rgb(slot), group));
        slots[slot].redo.clear();
      }
    }
    stepOpen = false;
    working = working.with(target, next);
    showSelected();
    onChange.accept(working);
  }

  void focusChannel(int channel) {
    sliders[channel].requestFocusInWindow();
  }

  /** The index of the slider holding the keyboard focus, or -1 when none does. */
  int focusedChannel() {
    for (int i = 0; i < sliders.length; i++) {
      if (sliders[i].isFocusOwner()) {
        return i;
      }
    }
    return -1;
  }

  /** Whether the hex field holds the keyboard focus, so typing and its editing keys belong to it. */
  boolean isEditingHex() {
    return hexField.isFocusOwner();
  }

  /**
   * Moves slider {@code channel} (0, 1 or 2), or every slider for -1, by {@code delta}. A slider already at its end
   * stays there while the others move; the result is one colour change.
   */
  void nudge(int channel, int delta) {
    int[] values = new int[3];
    for (int i = 0; i < 3; i++) {
      int value = sliders[i].getValue();
      values[i] = channel < 0 || channel == i ? Math.max(0, Math.min(255, value + delta)) : value;
    }
    change(rgb(values), false);
  }

  /**
   * Brightens every selected colour for positive {@code presses}, darkens it for negative, each along the shipped
   * palette's curve ({@link Tone}) from its own colour. Black has no hue to keep and stays black.
   */
  void stepTone(int presses) {
    if (toneTarget != target) {
      Arrays.fill(tones, null);
      toneTarget = target;
    }
    Palette palette = current();
    int[] next = new int[Palette.SIZE];
    Arrays.fill(next, -1);
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (!isSelected(slot)) {
        continue;
      }
      int rgb = palette.rgb(slot);
      Tone tone = tones[slot];
      if (tone == null || toneRgbs[slot] != rgb) {
        tone = Tone.of(rgb);
        if (tone == null) {
          continue;
        }
      }
      tone = tone.step(presses);
      tones[slot] = tone;
      toneRgbs[slot] = tone.rgb();
      next[slot] = toneRgbs[slot];
    }
    changeSlots(next);
  }

  /**
   * Sets each slot of the edited palette whose entry in {@code next} is not -1. Changing several slots is one undo
   * step: their steps share the current batch, or a new one outside a batch.
   */
  private void changeSlots(int[] next) {
    Palette palette = current();
    Palette updated = palette;
    int changed = 0;
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (next[slot] >= 0 && next[slot] != palette.rgb(slot)) {
        updated = updated.with(slot, next[slot]);
        changed++;
      }
    }
    if (changed == 0) {
      return;
    }
    Object group = batch != null ? batch : changed > 1 ? new Object() : null;
    History[] slots = memory.histories.get(target);
    for (int slot = 0; slot < Palette.SIZE; slot++) {
      if (updated.rgb(slot) != palette.rgb(slot)) {
        slots[slot].undo.push(new Step(palette.rgb(slot), group));
        slots[slot].redo.clear();
      }
    }
    stepOpen = false;
    working = working.with(target, updated);
    showSelected();
    onChange.accept(working);
  }

  /** Sets the selected slot of the edited palette and syncs the controls; the hex field keeps text being typed. */
  private void change(int rgb, boolean fromHexField) {
    Palette palette = current();
    if (palette.rgb(selected) == rgb) {
      return;
    }
    // A drag is one step: its first change records the colour before it and later ones join that step.
    boolean dragging = isAdjusting();
    if (!(dragging && stepOpen)) {
      History history = history();
      history.undo.push(new Step(palette.rgb(selected), batch));
      history.redo.clear();
    }
    stepOpen = dragging;
    working = working.with(target, palette.with(selected, rgb));
    updatingControls = true;
    try {
      if (!fromHexField) {
        hexField.setText("#" + Palette.hex(rgb));
      }
      showSliders(rgb);
    }
    finally {
      updatingControls = false;
    }
    repaintSwatches();
    onChange.accept(working);
  }

  private String[] roles() {
    return target == Palettes.Target.UI ? UI_ROLES : EDITOR_ROLES;
  }

  private Palette current() {
    return working.get(target);
  }

  private History history() {
    return memory.histories.get(target)[selected];
  }

  private void showSelected() {
    int rgb = current().rgb(selected);
    updatingControls = true;
    try {
      int others = 0;
      for (boolean also : alsoSelected) {
        others += also ? 1 : 0;
      }
      title.setText(others == 0 ? Palette.name(selected) : Palette.name(selected) + " +" + others);
      role.setText(roles()[selected]);
      hexField.setText("#" + Palette.hex(rgb));
      showSliders(rgb);
    }
    finally {
      updatingControls = false;
    }
    repaintSwatches();
  }

  private void showSliders(int rgb) {
    int[] values = {(rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF};
    for (int i = 0; i < 3; i++) {
      sliders[i].setValue(values[i]);
      valueLabels[i].setText(Integer.toString(values[i]));
    }
  }

  private int sliderRgb() {
    return rgb(new int[]{sliders[0].getValue(), sliders[1].getValue(), sliders[2].getValue()});
  }

  private static int rgb(int[] channels) {
    return (channels[0] << 16) | (channels[1] << 8) | channels[2];
  }

  private void repaintSwatches() {
    for (Swatch swatch : swatches) {
      swatch.repaint();
    }
  }

  /**
   * A slider that jumps to a press on its track, then drags from there, instead of stepping a block toward it. A
   * press on the knob drags it as usual.
   */
  private static final class JumpSlider extends JSlider {
    JumpSlider() {
      super(0, 255);
    }

    @Override
    protected void processMouseEvent(MouseEvent e) {
      if (e.getID() == MouseEvent.MOUSE_PRESSED && SwingUtilities.isLeftMouseButton(e) && isEnabled()
          && getUI() instanceof BasicSliderUI ui) {
        int reach = JBUI.scale(6);
        int value = getValue();
        if (value < ui.valueForXPosition(e.getX() - reach) || value > ui.valueForXPosition(e.getX() + reach)) {
          // Adjusting from the press on, so the jump and a drag that follows are one change; release ends it.
          setValueIsAdjusting(true);
          setValue(ui.valueForXPosition(e.getX()));
        }
      }
      // The knob is under the pointer now, so the slider's own handling starts a drag rather than a block step.
      super.processMouseEvent(e);
    }
  }

  /** One slot's colours before each change, most recent first, and the undone ones for redo. */
  private static final class History {
    final Deque<Step> undo = new ArrayDeque<>();
    final Deque<Step> redo = new ArrayDeque<>();
  }

  /**
   * A slot's colour before or after one change. Steps of one batch share {@code group}, an identity token: the
   * changes a held key repeats, or a reset of several slots. A change that stands alone has none.
   */
  private record Step(int rgb, Object group) {
  }

  /** Per palette and slot, the colour a debugging switch replaced (-1 for none) and the colour it put there. */
  private static final class Toggle {
    final int[][] before = new int[Palettes.Target.values().length][Palette.SIZE];
    final int[][] after = new int[Palettes.Target.values().length][Palette.SIZE];

    void clear() {
      for (int[] slots : before) {
        Arrays.fill(slots, -1);
      }
    }
  }

  /**
   * Each palette's undo and redo steps per slot, and the colours the debugging switches replaced. An editor keeps
   * it only as long as its owner does, so a window can reopen on the history it had.
   */
  static final class Memory {
    private final Map<Palettes.Target, History[]> histories = new EnumMap<>(Palettes.Target.class);
    private final Toggle flip = new Toggle();
    private final Toggle yellow = new Toggle();

    Memory() {
      clear();
    }

    private void clear() {
      for (Palettes.Target each : Palettes.Target.values()) {
        History[] slots = new History[Palette.SIZE];
        Arrays.setAll(slots, i -> new History());
        histories.put(each, slots);
      }
      flip.clear();
      yellow.clear();
    }
  }

  /**
   * A flat square of one slot's colour; the slot the controls show gets a two-pixel outline, other selected slots a
   * one-pixel one. A click selects the slot alone; Shift+click adds it to the selection or takes it out.
   */
  private final class Swatch extends JComponent {
    private static final int SIZE = 24;
    private final int slot;

    Swatch(int slot) {
      this.slot = slot;
      setPreferredSize(new Dimension(JBUI.scale(SIZE), JBUI.scale(SIZE)));
      // Swatches are picked with the mouse or the per-slot shortcuts; Tab moves between the inputs.
      setFocusable(false);
      addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
          if (e.isShiftDown()) {
            toggleAlsoSelected(Swatch.this.slot);
          }
          else {
            select(Swatch.this.slot);
          }
        }

        // The role line names the hovered colour's use, in place of a tooltip.
        @Override
        public void mouseEntered(MouseEvent e) {
          if (Swatch.this.slot != selected) {
            role.setText(Palette.name(Swatch.this.slot) + ": " + roles()[Swatch.this.slot]);
          }
        }

        @Override
        public void mouseExited(MouseEvent e) {
          role.setText(roles()[selected]);
        }
      });
    }

    @Override
    protected void paintComponent(Graphics g) {
      int inset = JBUI.scale(3);
      g.setColor(current().color(slot));
      g.fillRect(inset, inset, getWidth() - 2 * inset, getHeight() - 2 * inset);
      if (isSelected(slot)) {
        g.setColor(JBColor.namedColor("Component.focusColor", JBColor.foreground()));
        int stroke = slot == selected ? JBUI.scale(2) : JBUI.scale(1);
        for (int i = 0; i < stroke; i++) {
          g.drawRect(i, i, getWidth() - 1 - 2 * i, getHeight() - 1 - 2 * i);
        }
      }
    }
  }
}
