# Sources, gaps and adaptation

## Contents

1. Sources
2. How Windows 8 and 8.1 differ
3. What the sources don't specify
4. Adapting outside Windows
5. What this skill leaves out

## 1. Sources

| Tag | Document | Dated | Contributes |
|---|---|---|---|
| `[8]` | Windows 8 User experience guidelines (Microsoft) | Aug 2012 | Page grid and margins, view states, navigation, commanding, touch, tiles, sample brand treatments |
| `[8.1]` | Windows 8 Design and coding guidelines, updated for Windows 8.1 (Microsoft) | May 2014 | Type ramp, animation distances, control rules, form sizing, narrow layouts, four tile sizes, Windows Phone hub and pivot |
| `[IT]` | Introducing Windows 8.1 for IT Professionals (Ed Bott, Microsoft Press) | 2013 | Shell facts only: Start screen, tile sizes, charms, apps side by side |

Kinds of statement in this skill:
- A plain rule is stated in the text of a source.
- "Read from the illustrations" means the source shows it but doesn't say it. The shapes of controls are the main case.
- "Sampled" is a colour measured from an illustration.
- "Derived" is arithmetic on source values, such as points to pixels or millimetres to pixels.
- "Not from Microsoft's documents" marks advice added for platforms the sources never considered.

When a user asks why, or challenges a rule, say which kind it is.

## 2. How Windows 8 and 8.1 differ

Follow `[8.1]` unless the user asks for Windows 8 specifically.

| Topic | Windows 8 `[8]` | Windows 8.1 `[8.1]` |
|---|---|---|
| Sharing the screen | Three view states: full screen, snapped, fill. Snap needs a display at least 1366 px wide. | Any width down to a minimum: 500 px by default, 320 px by choice |
| Narrow layout | Design a snapped view | Below 500 px: 20 px left margin, 20 pt header, small back button |
| Navigation between sections | Header menu that drops from the page title | Top app bar as the navigation bar |
| Search | Search charm only. Don't build a search box. | In-app search box allowed, and preferred when search is central. Use the box or the charm's pane, not both. |
| Context menu size | 5 commands | 6 commands |
| Animating dialogs and tooltips | Pop-up animation | Fade |
| Tile sizes | Square (150×150) and wide (310×150) | Adds small (70×70) and large (310×310) |
| Minimum touch target | 7 mm recommended minimum, 9 mm when accuracy matters, 5 mm as a floor | 7 mm minimum, 9 mm recommended |
| Scale factors | 100, 140, 180% | Same, plus 100, 140, 240% on Windows Phone |
| Phone patterns | Not covered | Hub and pivot for Windows Phone |

One leftover: the text-input section of `[8.1]` still repeats the `[8]` advice not to use a text box for search. The `[8.1]` search section replaces it.

## 3. What the sources don't specify

- **Colour palette.** There are no hex values beyond the two link colours. The sampled colours in `SKILL.md` were measured from illustrations.
- **Animation timing.** There are no durations or easing curves. The platform's built-in animations supplied them.
- **Control dimensions.** Only the form rows in `references/controls.md` and the touch targets in `references/motion-and-touch.md` have numbers. Button height, border width and padding are not given.
- **Corner radius, shadow, elevation.** These are never mentioned. Illustrations show square corners and flat surfaces throughout.
- **Line height.** Not given for the type ramp.
- **Width of the Windows 8 snapped view.** `[8]` doesn't state it. `[8.1]` gives 320 px as the optional minimum app width.

When a value is missing:
1. Choose one that is a multiple of 5 px and consistent with the values that are given.
2. Apply it everywhere.
3. Tell the user it is a choice, not a Metro rule. Don't present a remembered or invented value as if the guidelines stated it.

## 4. Adapting outside Windows

These notes are not from Microsoft's documents. They are suggestions for web and other platforms.

- **Units.** Read `px` as CSS pixels. Convert points with px = pt × 4/3: 42 pt is 56 px, 20 pt is about 26.7 px, 16 pt is about 21.3 px, 11 pt is about 14.7 px, 9 pt is 12 px.
- **Fonts.** Segoe UI ships with Windows only. Elsewhere, name it first and fall back to the system sans-serif, or license a humanist sans-serif that has Light and Semilight weights. Thin weights at small sizes need checking on the actual fallback font. The sources themselves warn that most font licences do not allow embedding a font in an app.
- **Icons.** Segoe UI Symbol is Windows-only too. Use any single-colour, flat glyph set, or SVG.
- **Charms and edge swipes.** These don't exist elsewhere. Keep the intent: search on the canvas, settings in a pane that slides in from the right at 346 px or 646 px wide, sharing through the platform's own share feature.
- **Hidden app bar.** Edge swipes and right-click aren't discoverable on the web. Give the bar a small visible control that opens it, and tell the user that this departs from the original.
- **Horizontal panning.** It works well with touch and with trackpads. For mouse-wheel users, map the wheel to horizontal movement or provide visible paging controls.
- **Touch target sizes in pixels.** The millimetre sizes convert at 135 pixels per inch. On the web, treat 48 px as the standard target and 37 px as the floor.
- **Tiles, badges, toasts, splash screens.** Apply these only where the target platform has equivalents.

## 5. What this skill leaves out

- **Windows 10 and later.** The Universal Windows Platform guidelines (4-pixel grid, a 46/34/24/20/15/12 type ramp, navigation pane, command bar with overflow) and Fluent Design are a different generation. If a user asks for those, say this skill doesn't cover them.
- **Platform services.** The sources also cover file pickers and file types, location and geofencing, printing, proximity, roaming data, audio, camera capture and push-notification delivery. Those are about system features, not interface design.
- **The icon glyph catalogue.** The code-point tables for Segoe UI Symbol are not reproduced.
- **Windows administration.** The rest of `[IT]` is about deployment, security, networking and device management.
