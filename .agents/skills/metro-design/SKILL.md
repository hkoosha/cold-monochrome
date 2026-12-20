---
name: metro-design
description: Design, mock up, build or re-theme user interfaces in Microsoft's classic Metro design language (Windows 8, Windows 8.1 and Windows Phone 8.1) - the 20 px grid and page silhouette, the Segoe UI type ramp, flat colour and glyph icons, hub and flat navigation, app bars, flyouts, live tiles, motion and touch rules. Use this skill whenever the user mentions Metro, Modern UI, Microsoft design language, Windows 8 style, Windows Phone style, live tiles, a Start-screen or tile-based look, or content before chrome, or asks to make an app, website, dashboard or mockup look or feel like Windows 8, and also when reviewing an existing design against Metro rules. Not for Windows 10 or 11 Fluent Design.
---

# Metro design

Rules of Microsoft's classic Metro design language, as published for Windows 8, Windows 8.1 and Windows Phone 8.1. Use them to design a new interface in that style, to restyle an existing app, or to review a design against the style.

"Metro" was the code name. The official name is "Microsoft design language".

## Scope

This skill covers the classic generation only. Windows 10 kept the principles but changed the numbers and the patterns: a 4-pixel grid, a larger type ramp, a hamburger navigation pane, an always-visible command bar. Those are left out on purpose. Don't blend them in, because a design that mixes the two generations matches neither.

## How to work

### Designing a new interface

1. Name the one thing the app is great at, and cut what doesn't serve it. Metro asks an app to be great at something instead of mediocre at many things.
2. List the user flows and remove steps.
3. Choose the navigation structure: a hub hierarchy for large or sectioned content, flat pages for a few peers (`references/layout-and-navigation.md`).
4. For each page, decide what content fills the canvas. Everything else needs a reason to be visible.
5. Give every command a surface, using "Where things go" below.
6. Set the tokens: dark or light theme, one accent colour, the type ramp.
7. Lay the page out on the grid, in the page silhouette.
8. Define the narrow and tall layouts.
9. Choose controls (`references/controls.md`).
10. Assign motion and check touch targets (`references/motion-and-touch.md`).
11. Run the review checklist at the end of this file.

### Re-theming an existing app

Keep the features. Change where they live and how they look. Work in this order, because the early steps change the most: typography and spacing, then colour, then removing chrome, then moving commands to the right surfaces, then motion. Use the "Re-theming map" below.

### Reviewing a design

Go through the checklist. For each problem, name the rule it breaks and give the Metro treatment.

### Reference files

Read a reference file when the work reaches its topic. Each one is self-contained.

| File | Read it when |
|---|---|
| `references/layout-and-navigation.md` | Adapting pages to window sizes and orientations, choosing hub or flat navigation, designing a phone hub or pivot, or expressing a brand |
| `references/commands-and-surfaces.md` | Arranging an app bar, or designing context menus, flyouts, dialogs, error messages, settings, sign-in or search |
| `references/controls.md` | Choosing or specifying a control, laying out a form, or showing progress |
| `references/motion-and-touch.md` | Adding animation, defining gestures, sizing touch targets, or designing panning and semantic zoom |
| `references/tiles-and-notifications.md` | Designing tiles, badges, a splash screen or toasts, or needing to know what the Windows shell provided around an app |
| `references/sources-and-gaps.md` | Checking where a rule comes from, what the sources leave unspecified, where Windows 8 and 8.1 differ, or how to adapt the style outside Windows |

### Sources and honesty

The rules come from Microsoft's own guideline documents. Tags mark the origin where it matters:

- `[8]` is the Windows 8 User experience guidelines (2012).
- `[8.1]` is the Windows 8 Design and coding guidelines, updated for Windows 8.1 (2014). Where the two differ, follow `[8.1]`.
- `[IT]` is Introducing Windows 8.1 for IT Professionals (2013), used only for facts about the Windows shell.
- "Derived" marks a value computed from source values. "Sampled" marks a colour measured from an illustration in a source. Neither is a stated rule.

`px` means a pixel at 100% scale: treat it as a CSS pixel. `pt` is a typographic point.

The sources leave real gaps: no accent palette, no animation durations, few control dimensions. When you fill a gap, choose a value that fits the grid, apply it everywhere, and tell the user it is your choice and not a Metro rule.

## The style in brief

Metro puts content on a flat, full-bleed canvas and removes almost everything else. Hierarchy comes from the size, weight and position of type and from generous empty space, not from boxes, rules and decoration. One typeface, Segoe UI, in a handful of sizes carries the interface. Colour is bold but sparse: one or two brand colours on black, near-black or white. Icons are flat, single-colour glyphs. Controls are plain rectangles and circles. Commands stay out of sight until the user asks for them. Motion shows where things come from and where they go.

### The five principles

| Principle | Meaning | In practice |
|---|---|---|
| Pride in craftsmanship | Polish the small things that users see often | Align everything to the grid. Use balance, symmetry and hierarchy. Make it safe, reliable and accessible. |
| Be fast and fluid | People act directly on content and get an immediate, proportionate response | Design for touch first. Animate transitions so each screen connects to the one before and after. Never leave an action without feedback. |
| Authentically digital | It is pixels on a screen, so don't imitate physical materials or objects | Bold, vibrant colour. Careful typography. Purposeful motion. Live, connected content. |
| Do more with less | Reduce to the essence: content before chrome | Show only what is relevant now. Move secondary commands off the canvas. Remove redundancy. |
| Win as one | Fit the platform and work with other apps | Use standard gestures, controls and surfaces instead of inventing new ones. Use system features for search, share and settings. |

"Chrome" is persistent interface furniture: menus, toolbars, status bars, tab strips, borders. The test for any element is whether it helps the user with the content on screen right now. The goal is to remove distraction, not to make every command visible.

## Tokens

### Grid

- One unit is 20×20 px. One sub-unit is 5×5 px. A unit holds 16 sub-units.
- Make every size, margin and gutter a multiple of 5 px. Other sizes shift when the system scales the interface to 140% or 180%.
- The grid is invisible. It shows only as alignment.

### Page silhouette `[8]`

The signature shape is a wide margin at the top, bottom and left, with content running off the right edge. The wide left margin and the open right edge tell the user that the page pans sideways.

| Element | Value |
|---|---|
| Page header baseline | 100 px from the top (5 units) |
| Page header left edge | 120 px from the left (6 units) |
| Content region top | 140 px from the top (7 units) |
| Content region left | 120 px from the left |
| Content region bottom, horizontal panning | Between 50 px and 130 px above the bottom edge |
| Content region bottom, vertical panning | None. Content scrolls off the bottom. Top and left stay the same. |
| Image or tile to its own text | 10 px |
| Between columns of images or tiles | 10 px |
| Between columns of text lists | 40 px |
| Between rows in text lists and tile-with-text lists | 20 px |
| Between rows of images | 10 px |
| Between groups | 80 px |

A back button, drawn as an arrow in a circle, sits to the left of the page header on every page of a hierarchy except the first.

When the window is narrower than 500 px `[8.1]`: left margin 20 px, page header at 20 pt, the smaller back button, and smaller offsets for page and content transitions.

### Fonts

| Use | Font | Notes |
|---|---|---|
| All interface elements | Segoe UI | Light is weight 200, Semilight 300, Regular 400, Semibold 600, Bold 700 |
| Text the user both reads and writes (mail, chat) | Calibri, 13 pt, normal weight | 13 pt Calibri has the same x-height as 11 pt Segoe UI |
| Long-form reading (books, magazines, feeds) | Cambria at 9, 11 or 20 pt, normal or bold | Keep columns narrow. Break long text into sections. |
| Icons and control glyphs | Segoe UI Symbol | Glyphs live in the Unicode Private Use Area, so they render only when that font is specified |

A brand may use its own typeface when typography is part of the brand. Keep the number of sizes and weights just as small.

### Type ramp `[8.1]`

| Role | Font | Size | Derived CSS px | Notes |
|---|---|---|---|---|
| Page header | Segoe UI Light | 42 pt | 56 | One or two words on one line. Not at widths of 500 px or less. |
| Page subheader, section header | Segoe UI Light | 20 pt | 26.7 | Must fit one line |
| Interactive subheader | Segoe UI Light | 20 pt | 26.7 | Followed by a chevron glyph (Segoe UI Symbol U+E26B), 10 px after the text |
| Dense-list alternative to 20 pt | Segoe UI Semilight | 16 pt | 21.3 | Never use 16 pt and 20 pt on the same page |
| Item title, small subheader | Segoe UI Semibold | 11 pt | 14.7 | |
| Navigation item | Segoe UI Regular | 11 pt | 14.7 | |
| Body | Segoe UI Semilight | 11 pt | 14.7 | The default for most text |
| Link | Segoe UI Semilight | 11 pt | 14.7 | Coloured (see Colour) |
| Caption, tertiary info, button caption | Segoe UI Regular | 9 pt | 12 | The smallest size |

Four sizes do nearly all the work: 42 for titles, 20 for headings, 11 for body, 9 for captions. The sources call a wide variety of sizes and weights a hallmark of amateur typography, because it blurs the hierarchy.

The ramp is tuned for light text on a dark background. For dark text on a light background, Light and Semilight are too thin at small sizes: use Regular or Semibold for 11 pt and 9 pt text.

Tracking (letter-spacing): 0 em at 42 pt, 0.01 em at 20 pt, 0.02 em at every other size. Leave Calibri and Cambria at their defaults.

### Text states `[8.1]`

| State | Opacity of the text colour |
|---|---|
| Primary text, at rest | 100% |
| Secondary text, at rest | 60% |
| Hover | 80% |
| Pressed, black or white text | 40% |
| Pressed, coloured text (links) | 60% |

Text is white on the dark style sheet and black on the light one. Greys come from these opacities, not from separate grey colours. Body text has no hover or pressed state.

### Typography rules `[8.1]`

- Lay text out on the grid. The space around text matters as much as its size.
- Use sentence case. Don't style text in all capitals or all lower case, because that doesn't translate to scripts with one case.
- Left-align text and hyphenate. Don't justify, because justified text opens rivers of white space.
- Don't use italics in the interface.
- Distinguish elements by contrast of weight, size and position.
- Truncate a long header with the ellipsis character (U+2026) directly after the text, with no space before it.
- Use proper characters: curly quotation marks and apostrophes, an en dash for number ranges, the multiplication sign instead of the letter x, and real fractions.
- With Segoe UI, turn on kerning, discretionary ligatures and stylistic set 20. With other fonts, turn on kerning and standard ligatures only.
- Reading apps should let the user pick the text size (small 11 pt, medium 14 pt, large 18 pt) and a light or dark page.

### Colour

What the sources state:
- Use bold, vibrant colour, selectively. A small palette reads as clean. One brand primary plus a complementary accent is enough.
- When full-colour photography is the content, keep interface colours neutral so they don't compete.
- Text needs a contrast ratio of at least 4.5:1 against its background.
- Never use colour as the only carrier of information.
- Two themes exist, dark and light.
- Default link colours `[8.1]`: `rgb(148, 102, 255)` on dark, `rgb(79, 26, 203)` on light. Hover is 80% opacity, pressed 60%.
- Avoid loud colours on tiles. Simple and clean beats attention-seeking.

Sampled from illustrations in `[8.1]` (not stated as rules):

| Use in the illustration | Colour |
|---|---|
| Dark-theme canvas, Windows apps | `#1D1D1D` |
| Dark-theme canvas, Windows Phone | `#000000` |
| Button hover fill on the dark canvas | `#3A3A3A` |
| Selected list row and slider fill, default accent | `#4617B4` |
| Pressed state in phone illustrations (the example accent) | `#E51400` |
| Disabled text and borders | `#777777` |

The sources contain no accent palette. Take the accent from the brand, or ask the user.

### Icons

- Treat an icon as a touch target or a status glyph. Icons are not bullets, decoration or detailed illustrations.
- Draw icons flat, with no perspective, in a single colour.
- Use few. Let type do the work. One of Microsoft's sample designs uses no icons at all.
- Prefer font glyphs to bitmaps: they scale cleanly and can sit in line with text.
- The "+" glyph means "new" and nothing else.
- The search glyph is a right-pointing magnifying glass, usually at 15 pt. Don't mirror it for right-to-left languages. Do mirror directional glyphs.

### Shapes and surfaces

Read from the illustrations in `[8.1]`. The text does not spell these out.

- Corners are square. There are no shadows, bevels, gloss or textures on controls.
- Button: a rectangle with a thin border in the text colour and no fill. Hover adds a faint fill. Pressed inverts it: the fill takes the text colour and the label takes the background colour. On Windows Phone the pressed fill is the accent colour. Disabled dims both border and label.
- Check box: a square. A check mark means checked. A small filled square means indeterminate.
- Radio button: a circle, with a filled inner dot when selected.
- Toggle switch: a flat rectangular track with a rectangular thumb. The track fills with the accent colour when on.
- Slider: a thin flat track, filled with the accent colour up to a small rectangular thumb.
- Progress: a determinate bar is an accent-coloured bar growing along a grey track. An indeterminate bar or ring is a set of moving accent-coloured dots.
- List selection: the selected row is a solid accent-coloured rectangle with white text.
- Text box: a rectangle with a thin border. A clear (×) button appears inside it while editing.
- App bar: a solid band along the screen edge. Each command is a glyph in a circle with a short label beneath.
- Settings screen: a solid accent-coloured navigation column on the left, content on white.
- Keyboard focus: a dotted rectangle of alternating black and white pixels.

One exception to flatness: the system applies a gradient to the brand colour behind a tile logo.

## Where things go

Putting each command on the right surface is what makes an interface behave like Metro, not just look like it.

| Need | Surface |
|---|---|
| Something the user can do by touching the content itself | No command. Use direct manipulation: drag to reorder, pinch to zoom, turn to rotate. |
| A command needed to finish the page's core task (buy, take picture, send) | On the canvas, beside the content it affects. Keep these few. |
| Commands for the current page or the current selection | Bottom app bar, hidden until asked for |
| Moving between sections | Top app bar `[8.1]`, or the header menu `[8]` |
| Clipboard actions, and actions on things that can't be selected | Context menu |
| Confirming an action the user just took, a little extra input, a menu from a button, more detail on an item | Flyout anchored to the control that opened it |
| Something the user must acknowledge or answer before continuing | Message dialog. The last resort. |
| Settings, accounts, sign in and out, help, about, privacy | Settings flyout, opened from the Settings charm |
| Search | Search charm `[8]`, or a search box on the canvas or in the app bar `[8.1]` |
| Sharing, sending to a device, printing | Share and Devices charms |
| An error | Inline text first, then text at the top of the page, then an error bar, then a dialog |
| Real-time, personally relevant news while the app is in the background | Toast |
| Glanceable status while the app isn't running | Live tile and badge |

The user should be able to complete the core scenarios on the canvas alone. Don't duplicate on the canvas or app bar what a system surface already does. The rules for each surface are in `references/commands-and-surfaces.md`.

## Re-theming map

| Existing element | Metro treatment |
|---|---|
| Menu bar, persistent toolbars | Move commands to the app bar. Keep only core-task commands on the canvas. |
| Tab strip across many sections | A hub with section pages, or flat pages switched from the top app bar |
| Tree views and deep menus | A hub, section and detail hierarchy with a back button, plus semantic zoom |
| Panels, group boxes, divider lines, card borders | Remove them. Group with space (80 px between groups) and type. |
| Shadows, gradients, bevels, rounded corners, textures | Flat fills and square corners |
| Many font sizes, weights and colours | Collapse to the ramp. Derive greys from opacity. |
| Italic, justified or all-capitals text | Regular, left-aligned, sentence case |
| Multi-colour or detailed icons used as decoration | Few single-colour glyphs, used only as targets or status |
| Confirmation dialogs | A flyout on the control that started the action |
| Error pop-ups | Inline text first, then the escalation order above |
| Settings dialog with OK, Cancel and Apply | A settings pane where every change applies at once |
| On/off check boxes that act immediately | Toggle switches |
| Paged lists | A panning grid or list with snap points and semantic zoom |
| Status bar | Status text in an upper corner, or a progress bar at the top |
| Wait cursor, spinners scattered across the page | One progress ring or bar |
| Close and Exit buttons | Remove |
| Small, tightly packed click targets | 9 mm (48 px) targets with 2 mm padding |
| Splash screen with version or advertising | Logo on a solid colour |

## Accessibility and languages

- Give every element a name, role, state and value for screen readers. Mark regions that change by themselves as live regions.
- Make everything reachable with Tab and the arrow keys and operable with Space and Enter. Provide keyboard shortcuts. Keep non-interactive elements out of the tab order.
- The interface must work in high-contrast themes and at larger text sizes.
- Never change context or start an action unless the user acts on a focused element.
- Nothing may flash more than three times a second.
- Prefer standard controls. They are accessible already.
- Mirror the layout for right-to-left languages. Allow for longer strings in labels, buttons and tile names.
- Other scripts use other fonts: Microsoft YaHei UI (Simplified Chinese), Microsoft JhengHei UI (Traditional Chinese), Meiryo UI (Japanese), Malgun Gothic (Korean), Leelawadee UI (Thai, Khmer, Lao), Nirmala UI (Indian languages), Ebrima (African languages), Gadugi (American indigenous languages).

## Building it outside Windows

These notes are not from Microsoft's documents. They are suggestions for web and other platforms. `references/sources-and-gaps.md` has more.

- Convert points with px = pt × 4/3. The ramp becomes 56, 26.7, 14.7 and 12 px.
- Segoe UI ships with Windows only. Name it first and fall back to the system sans-serif, or use a licensed humanist sans-serif that has Light and Semilight weights. Check thin weights at small sizes on the fallback font.
- Charms and edge swipes don't exist elsewhere. Keep the intent: search on the canvas, settings in a pane that slides in from the right, sharing through the platform's own share feature.
- Edge swipes and right-click aren't discoverable on the web. Give the hidden app bar a small visible control that opens it, and say that this departs from the original.
- Horizontal panning needs a wheel-to-horizontal mapping or visible paging controls for mouse users.

## Review checklist

Content and chrome
- [ ] Content fills the canvas, and nothing persistent on screen lacks a reason to be there.
- [ ] No borders, boxes, rules, shadows or gradients are doing work that space and type could do.
- [ ] The core task can be completed on the canvas.

Type and colour
- [ ] Only ramp sizes and weights are used. No italics, no justified text, no all-capitals styling.
- [ ] No 16 pt and 20 pt on the same page, and no 42 pt header at 500 px or narrower.
- [ ] Secondary text is the primary colour at 60% opacity.
- [ ] One accent colour, used sparingly. Text contrast is at least 4.5:1.
- [ ] Icons are single-colour, flat and few. "+" means only "new".

Layout
- [ ] Every measurement is a multiple of 5 px.
- [ ] The header baseline is at 100 px, content starts 140 px from the top and 120 px from the left, and groups are 80 px apart.
- [ ] The narrow or tall layout pans vertically in one column and keeps the user's place.
- [ ] Wide screens show more content, not more blank space.

Navigation and commands
- [ ] One navigation pattern, applied consistently. Back appears only in hierarchies.
- [ ] Every command sits on the surface that "Where things go" names.
- [ ] App bar order: selection commands left, "New" far right, Accept before Cancel, the same positions on every page.
- [ ] Flyouts are anchored to what opened them and have no Close or Cancel button.
- [ ] Dialogs appear only for blocking questions and critical errors.
- [ ] Errors follow the escalation order. One colour is used for all error bars.
- [ ] Settings apply immediately and live in the settings pane.

Controls and input
- [ ] Toggle or check box, and drop-down or list box, are chosen by the rules in `references/controls.md`.
- [ ] Touch targets are at least 7 mm with 2 mm padding, and 9 mm for frequent or destructive actions.
- [ ] Every interactive element shows pressed feedback immediately.
- [ ] No custom gesture replaces a standard one. Nothing depends on timing or on the number of fingers.
- [ ] Nested panning regions pan on perpendicular axes.
- [ ] Everything works with the keyboard alone and in high contrast.

Motion
- [ ] Pages enter in 2 to 5 staggered regions, against the reading direction.
- [ ] Shared elements stay still during transitions.
- [ ] Each change uses the animation that `references/motion-and-touch.md` assigns to it.
- [ ] Progress appears only for waits over two seconds, with one indicator per task group.

Honesty
- [ ] Any value that the sources don't give (accent colour, durations, control sizes) is named to the user as a choice.
