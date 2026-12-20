package io.koosha.coldmonochrome.ij;

import com.intellij.ide.AppLifecycleListener;
import com.intellij.ide.plugins.DynamicPluginListener;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.ide.ui.LafManager;
import com.intellij.ide.ui.LafManagerListener;
import com.intellij.ide.ui.UITheme;
import com.intellij.ide.ui.laf.UIThemeLookAndFeelInfo;
import com.intellij.ide.ui.laf.UIThemeLookAndFeelInfoImpl;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.colors.ColorKey;
import com.intellij.openapi.editor.colors.EditorColorsListener;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.editor.ex.RangeHighlighterEx;
import com.intellij.openapi.editor.impl.DocumentMarkupModel;
import com.intellij.openapi.editor.markup.MarkupModel;
import com.intellij.openapi.editor.markup.RangeHighlighter;
import com.intellij.openapi.editor.markup.TextAttributes;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.JDOMUtil;
import com.intellij.ui.ColorUtil;
import com.intellij.ui.svg.SvgKt;
import com.intellij.util.SVGLoader;
import org.jdom.Element;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;
import java.awt.Component;
import java.awt.KeyboardFocusManager;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recolours the running IDE with the user's palettes: the UI palette for the theme and icons, the editor palette for
 * the editor colour scheme.
 *
 * <p>The theme JSON and editor scheme in the jar are rendered with the shipped palettes. Every colour they set is
 * a palette slot, optionally with alpha:
 * <ul>
 *   <li>UI defaults: the first time a freshly installed Cold Monochrome LaF is seen, each default whose RGB is a
 *   shipped UI slot is recorded; every refresh rewrites those defaults from the record. The IDE builds them from the
 *   theme JSON, so a slot is known only by its value; the justfile keeps every shipped UI value unique.</li>
 *   <li>Icons: the theme's icon patchers are wrapped by {@link RemappingColorPatcher}, by value as above.</li>
 *   <li>Editor: the scheme template, with its {@code {{colorNN}}} placeholders, is rendered by slot index and
 *   written into the active Cold Monochrome scheme, so editor slots may share a value.</li>
 * </ul>
 * {@link LafManager#updateUI()} reports a look-and-feel change before it updates the windows, so a refresh is
 * "update the UI and let {@link #lookAndFeelChanged} recolour it". Previewing an editor-only change skips that
 * refresh: the UI does not change, and the editor recolours on its own once {@link #recolorEditor} re-resolves the
 * colours highlighting baked into its highlighters.
 */
public final class PaletteApplier implements LafManagerListener, EditorColorsListener, AppLifecycleListener,
                                             DynamicPluginListener {
  private static final Logger LOG = Logger.getInstance(PaletteApplier.class);
  private static final String PLUGIN_ID = "io.koosha.coldmonochrome.ij";
  private static final String THEME_ID = "Cold Monochrome";
  private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{color(\\d{2})}}");
  /** The editor scheme before the justfile renders it, as the justfile bundles it. */
  private static final String SCHEME_TEMPLATE = "/coldmonochrome/coldmonochrome.xml.template";

  private static boolean writingScheme;
  /** The palettes the palette window is previewing; {@code null} means the stored ones. */
  private static @Nullable Palettes preview;
  /** Whether this session wrote a non-shipped palette into the editor scheme. */
  private static boolean editorRecolored;
  /** The UI palette in the UI defaults now, and the one the last full UI refresh installed. */
  private static @Nullable Palette uiShown;
  private static @Nullable Palette uiInstalled;
  /** The editor palette last written into the editor scheme. */
  private static @Nullable Palette editorShown;
  /**
   * The UI defaults table the {@link #snapshot} was taken from. Installing a look and feel creates a new table, so a
   * different table means a fresh install. Both live here rather than in the table, so the IDE never holds an object
   * of this plugin and the plugin can unload without a restart.
   */
  private static WeakReference<UIDefaults> snapshotSource = new WeakReference<>(null);
  private static @Nullable Snapshot snapshot;

  @Override
  public void appFrameCreated(@NotNull List<String> commandLineArgs) {
    ApplicationManager.getApplication().invokeLater(() -> {
      if (!effectivePalettes().isShipped()) {
        refresh();
      }
    });
  }

  @Override
  public void pluginLoaded(@NotNull IdeaPluginDescriptor descriptor) {
    if (isThisPlugin(descriptor)) {
      // Installed or updated without a restart: show the stored palette, as at startup.
      ApplicationManager.getApplication().invokeLater(() -> {
        if (!effectivePalettes().isShipped()) {
          refresh();
        }
      });
    }
  }

  /**
   * Before this plugin unloads, removes every reference the IDE holds to its classes, so the platform can drop the
   * plugin's class loader without a restart: the palette window closes, and icon patching and UI defaults go back
   * to the theme's own. Editor colours stay as they are; they are plain platform objects.
   */
  @Override
  public void beforePluginUnload(@NotNull IdeaPluginDescriptor descriptor, boolean isUpdate) {
    if (!isThisPlugin(descriptor)) {
      return;
    }
    PalettePopup.closeIfOpen();
    preview = null;
    uiShown = null;
    uiInstalled = null;
    editorShown = null;
    UIDefaults defaults = UIManager.getLookAndFeelDefaults();
    Snapshot taken = snapshot;
    if (taken != null && snapshotSource.get() == defaults) {
      taken.apply(defaults, Palettes.shipped().ui());
    }
    snapshot = null;
    snapshotSource = new WeakReference<>(null);
    recolorIcons(Palettes.shipped().ui());
  }

  private static boolean isThisPlugin(IdeaPluginDescriptor descriptor) {
    return PLUGIN_ID.equals(descriptor.getPluginId().getIdString());
  }

  @Override
  public void lookAndFeelChanged(@NotNull LafManager source) {
    Palettes palettes = effectivePalettes();
    recolorUi(palettes.ui());
    uiInstalled = palettes.ui();
    recolorEditor(palettes.editor());
  }

  @Override
  public void globalSchemeChange(@Nullable EditorColorsScheme scheme) {
    if (!writingScheme && scheme != null && isColdMonochromeScheme(scheme)) {
      recolorEditor(effectivePalettes().editor());
    }
  }

  /**
   * Shows {@code palettes} without storing them, until {@link #showStored()}. Recolours and repaints only, so a
   * control being dragged keeps its UI delegate and its drag.
   */
  public static void preview(Palettes palettes) {
    preview = palettes;
    repaintOnly();
  }

  /** Shows the stored palettes, for example right after they changed. */
  public static void showStored() {
    preview = null;
    showSettled();
  }

  /** Recolours the editor, and refreshes the whole UI only when the UI palette is not the one installed. */
  private static void showSettled() {
    Palettes palettes = effectivePalettes();
    if (palettes.ui().equals(uiInstalled)) {
      recolorEditor(palettes.editor());
    }
    else {
      refresh();
    }
  }

  /**
   * Recolours the IDE with the previewed or stored palette and re-installs every component UI. The keyboard
   * focus is restored afterwards, so editing a palette does not send the focus back to the first control.
   */
  private static void refresh() {
    if (!isColdMonochromeActive()) {
      recolorEditor(effectivePalettes().editor());
      return;
    }
    Component focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
    LafManager.getInstance().updateUI();
    if (focused != null && focused.isShowing() && !focused.isFocusOwner()) {
      focused.requestFocusInWindow();
    }
  }

  /**
   * Recolours the IDE without re-installing component UIs, and only the parts whose palette changed. Named colours
   * are read again on the next paint, so most of the IDE follows; the rest catches up on the next {@link #refresh()}.
   */
  private static void repaintOnly() {
    Palettes palettes = effectivePalettes();
    if (isColdMonochromeActive() && !palettes.ui().equals(uiShown)) {
      recolorUi(palettes.ui());
      // The cache LafManager.updateUI() resets for named JBColors.
      UIManager.getLookAndFeelDefaults().put("*cache", new ConcurrentHashMap<String, Color>());
      LafManager.getInstance().repaintUI();
    }
    if (!palettes.editor().equals(editorShown)) {
      recolorEditor(palettes.editor());
    }
  }

  private static Palettes effectivePalettes() {
    Palettes shown = preview;
    return shown != null ? shown : PaletteSettings.getInstance().palettes();
  }

  static boolean isColdMonochromeActive() {
    UIThemeLookAndFeelInfo laf = LafManager.getInstance().getCurrentUIThemeLookAndFeel();
    return laf != null && (THEME_ID.equals(laf.getId()) || THEME_ID.equals(laf.getName()));
  }

  private static void recolorUi(Palette palette) {
    if (!isColdMonochromeActive()) {
      return;
    }
    UIDefaults defaults = UIManager.getLookAndFeelDefaults();
    Snapshot current = snapshot;
    if (current == null || snapshotSource.get() != defaults) {
      current = Snapshot.capture(defaults, Palettes.shipped().ui());
      snapshot = current;
      snapshotSource = new WeakReference<>(defaults);
    }
    current.apply(defaults, palette);
    recolorIcons(palette);
    uiShown = palette;
  }

  private static void recolorIcons(Palette palette) {
    if (!(LafManager.getInstance().getCurrentUIThemeLookAndFeel() instanceof UIThemeLookAndFeelInfoImpl laf)) {
      return;
    }
    try {
      UITheme theme = laf.getTheme();
      SVGLoader.SvgElementColorPatcherProvider icons = theme.getColorPatcher();
      SVGLoader.SvgElementColorPatcherProvider selection = theme.selectionColorPatcher;
      Palette shipped = Palettes.shipped().ui();
      if (palette.equals(shipped)) {
        SVGLoader.setColorPatcherProvider(icons);
        SvgKt.setSelectionColorPatcherProvider(selection);
      }
      else {
        SVGLoader.setColorPatcherProvider(new RemappingColorPatcher(icons, shipped, palette));
        SvgKt.setSelectionColorPatcherProvider(new RemappingColorPatcher(selection, shipped, palette));
      }
    }
    catch (LinkageError e) {
      // Icon patching uses internal IDE API; keep recolouring the rest if a newer IDE changed it.
      LOG.warn("Cold Monochrome cannot recolour icons in this IDE version", e);
    }
  }

  private static boolean isColdMonochromeScheme(EditorColorsScheme scheme) {
    String name = scheme.getName();
    return THEME_ID.equals(name) || ("_@user_" + THEME_ID).equals(name);
  }

  /**
   * Writes {@code palette} into the active Cold Monochrome scheme. The shipped palette is written only to undo an
   * earlier recolour, so a scheme the user edited by hand stays untouched while no palette is set.
   */
  private static void recolorEditor(Palette palette) {
    boolean shipped = palette.equals(Palettes.shipped().editor());
    if (shipped && !editorRecolored) {
      editorShown = palette;
      return;
    }
    EditorColorsManager manager = EditorColorsManager.getInstance();
    EditorColorsScheme scheme = manager.getGlobalScheme();
    if (!isColdMonochromeScheme(scheme) || scheme.isReadOnly()) {
      return;
    }
    editorRecolored = !shipped;
    Element root;
    try (InputStream stream = PaletteApplier.class.getResourceAsStream(SCHEME_TEMPLATE)) {
      if (stream == null) {
        LOG.warn("Missing " + SCHEME_TEMPLATE);
        return;
      }
      String xml = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      root = JDOMUtil.load(render(xml, palette));
    }
    catch (Exception e) {
      LOG.warn("Cold Monochrome cannot read its editor scheme", e);
      return;
    }

    Element colors = root.getChild("colors");
    if (colors != null) {
      for (Element option : colors.getChildren("option")) {
        String value = option.getAttributeValue("value");
        Color color = value == null || value.isEmpty() ? null : ColorUtil.fromHex(value, null);
        scheme.setColor(ColorKey.find(option.getAttributeValue("name")), color);
      }
    }
    // Every key's attributes before any is written, since a key without its own falls back to another's.
    Map<TextAttributesKey, TextAttributes> written = new HashMap<>();
    Map<TextAttributesKey, TextAttributes> previous = new HashMap<>();
    Element attributes = root.getChild("attributes");
    if (attributes != null) {
      for (Element option : attributes.getChildren("option")) {
        Element value = option.getChild("value");
        if (value != null) {
          TextAttributesKey key = TextAttributesKey.find(option.getAttributeValue("name"));
          written.put(key, new TextAttributes(value));
          previous.put(key, scheme.getAttributes(key));
        }
      }
    }
    written.forEach(scheme::setAttributes);

    writingScheme = true;
    try {
      ApplicationManager.getApplication().getMessageBus().syncPublisher(EditorColorsManager.TOPIC).globalSchemeChange(scheme);
    }
    finally {
      writingScheme = false;
    }
    EditorFactory.getInstance().refreshAllEditors();
    recolorHighlighters(previous, scheme);
    editorShown = palette;
  }

  /**
   * Gives highlighters that hold a copy of a scheme entry's previous attributes the entry's new ones.
   *
   * <p>Highlighting passes, among them identifier-under-caret highlighting, resolve a highlighter's attributes from
   * the scheme when they create it and store a copy, so a scheme change shows there only once the pass runs again;
   * passes run only for editors in the focused window, so an editor behind the palette window kept its old colours
   * until clicked. A stored copy is recognised by value: any highlighter whose attributes, or error stripe colour,
   * equal what an entry had before this change gets what the entry has now. This covers each open document's
   * markup and each editor's own.
   */
  private static void recolorHighlighters(Map<TextAttributesKey, TextAttributes> previous, EditorColorsScheme scheme) {
    Map<TextAttributes, TextAttributes> attributes = new HashMap<>();
    Map<Color, Color> stripes = new HashMap<>();
    previous.forEach((key, before) -> {
      TextAttributes after = scheme.getAttributes(key);
      if (before != null && after != null && !before.equals(after)) {
        attributes.putIfAbsent(before, after);
        Color stripe = before.getErrorStripeColor();
        if (stripe != null && !stripe.equals(after.getErrorStripeColor())) {
          stripes.putIfAbsent(stripe, after.getErrorStripeColor());
        }
      }
    });
    if (attributes.isEmpty()) {
      return;
    }
    Set<Document> seen = new HashSet<>();
    for (Editor editor : EditorFactory.getInstance().getAllEditors()) {
      recolorHighlighters(editor.getMarkupModel(), attributes, stripes);
      Project project = editor.getProject();
      Document document = editor.getDocument();
      if (project != null && !project.isDisposed() && seen.add(document)) {
        MarkupModel model = DocumentMarkupModel.forDocument(document, project, false);
        if (model != null) {
          recolorHighlighters(model, attributes, stripes);
        }
      }
    }
  }

  private static void recolorHighlighters(MarkupModel model, Map<TextAttributes, TextAttributes> attributes,
                                          Map<Color, Color> stripes) {
    for (RangeHighlighter highlighter : model.getAllHighlighters()) {
      if (!(highlighter instanceof RangeHighlighterEx ex)) {
        continue;
      }
      TextAttributes forced = ex.getForcedTextAttributes();
      TextAttributes replacement = forced == null ? null : attributes.get(forced);
      if (replacement != null) {
        ex.setTextAttributes(replacement);
      }
      Color stripe = ex.getForcedErrorStripeMarkColor();
      Color stripeReplacement = stripe == null ? null : stripes.get(stripe);
      if (stripeReplacement != null) {
        ex.setErrorStripeMarkColor(stripeReplacement);
      }
    }
  }

  /** Fills each {@code {{colorNN}}} placeholder of the scheme template with slot NN's value in {@code palette}. */
  private static String render(String template, Palette palette) {
    Matcher matcher = PLACEHOLDER.matcher(template);
    StringBuilder out = new StringBuilder(template.length());
    while (matcher.find()) {
      matcher.appendReplacement(out, Palette.hex(palette.rgb(Integer.parseInt(matcher.group(1)))));
    }
    matcher.appendTail(out);
    return out.toString();
  }

  /** The UI defaults a freshly installed Cold Monochrome LaF set to shipped palette slots. */
  private static final class Snapshot {
    private final List<Object> keys = new ArrayList<>();
    private final List<int[]> slotAndAlpha = new ArrayList<>();

    static Snapshot capture(UIDefaults defaults, Palette shipped) {
      Map<Integer, Integer> slotByRgb = new HashMap<>();
      for (int slot = 0; slot < Palette.SIZE; slot++) {
        slotByRgb.put(shipped.rgb(slot), slot);
      }
      Snapshot snapshot = new Snapshot();
      for (Map.Entry<Object, Object> entry : new ArrayList<>(defaults.entrySet())) {
        if (entry.getValue() instanceof Color color) {
          Integer slot = slotByRgb.get(color.getRGB() & 0xFFFFFF);
          if (slot != null) {
            snapshot.keys.add(entry.getKey());
            snapshot.slotAndAlpha.add(new int[]{slot, color.getAlpha()});
          }
        }
      }
      return snapshot;
    }

    void apply(UIDefaults defaults, Palette palette) {
      for (int i = 0; i < keys.size(); i++) {
        int[] entry = slotAndAlpha.get(i);
        int argb = (entry[1] << 24) | palette.rgb(entry[0]);
        defaults.put(keys.get(i), new ColorUIResource(new Color(argb, true)));
      }
    }
  }
}
