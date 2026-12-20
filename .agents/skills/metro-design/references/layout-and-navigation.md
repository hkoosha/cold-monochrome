# Layout and navigation

Tags: `[8]` Windows 8 guidelines, `[8.1]` Windows 8.1 guidelines, `[IT]` Windows 8.1 IT overview. Where they differ, follow `[8.1]`. Grid, margins and type are in `SKILL.md`.

## Contents

1. Windows and sizes
2. Direction of travel
3. Resizing rules
4. Fixed layouts and pixel density
5. Hierarchical navigation: the hub
6. Flat navigation
7. Finding content: filter, pivot, sort, view
8. Phone: hub and pivot
9. Expressing a brand

## 1. Windows and sizes

How an app shares the screen:

- Windows 8 has three view states: full screen, snapped (a narrow strip at one side) and fill (the rest of the screen beside a snapped app). Snapped and fill exist only on displays at least 1366 px wide `[8]`.
- Windows 8.1 lets the user set any width, from full screen down to the app's minimum. The minimum is 500 px by default and 320 px if the app opts in. Height is never adjustable, and up to four apps fit side by side on a large display `[8.1]` `[IT]`.
- Support the 320 px minimum when multitasking matters, when users will keep the app on screen beside another, or when the app adapts well to narrow widths. Don't support it if most functionality would be lost `[8.1]`.

Reference sizes `[8.1]`:

| Width × height | Meaning |
|---|---|
| 1366×768 | Baseline tablet and laptop |
| 1920×1080 | Large laptop |
| 2560×1440 | Large all-in-one |
| 1024×768 | Small landscape device, and the Windows 8 minimum |
| 1280×800 | Small 16:10 device |
| 672×768 | Half of a 1366 px screen |
| 500×768 | Default minimum app width |
| 320×768 | Optional minimum app width |
| 384×640, 400×711, 450×800, 491×873 | Phones from 4.5 in to 6 in |

Design for 1024×768 with nothing clipped and for 1366×768 with nothing blank `[8]`.

## 2. Direction of travel

- Design for landscape first, then make portrait work.
- Grids pan horizontally. Items fill top to bottom, then left to right.
- Lists pan vertically. Use a list when the window is narrow or taller than it is wide.
- The wide left margin and the open right edge are the cue that the page pans sideways.
- When the window becomes taller than wide, switch horizontal panning to vertical. If the panning direction changes, make that clear in the interface.
- A multi-column page collapses to one column or pane when the window is taller than wide. Add navigation between the panes `[8.1]`.
- Don't put a vertically panning section inside a horizontally panning hub. Swipe selection and mouse scrolling stop working as expected `[8.1]`.

## 3. Resizing rules

- Use fluid layouts. Avoid absolute positioning. Give every input field a minimum size so it never vanishes.
- A resized or snapped app is the same app, not a gadget or a minimised window. Keep the current page, scroll position, selection and focus. Never navigate somewhere else because the window changed size.
- Keep feature parity at every size. If a feature can't fit, leave an entry point to it.
- Fill large screens with more content: more items in a collection, more columns of text, a larger canvas for images. Never leave large blank areas.
- Check that app bars, dialogs, flyouts and the settings pane all work at the minimum width.
- Check that the touch keyboard doesn't cover input fields. It can take half the screen in landscape.
- Narrower than 500 px: left margin 20 px, page header 20 pt, the smaller back button, smaller transition offsets `[8.1]`.

## 4. Fixed layouts and pixel density

Fixed layouts:
- Games and bitmap-heavy apps may use a fixed layout. Design it at the baseline resolution, scale it to fit, centre it and letterbox it.
- Colour the letterbox bars black to blend with the hardware, a neutral grey, or a colour matching the content.
- Supply vector or high-resolution assets. Keep adaptive controls such as the app bar outside the scaled area.

Pixel density:
- The system scales the interface to 100%, 140% or 180%. On Windows Phone the steps are 100%, 140% and 240%.
- Prefer vector graphics. Otherwise supply one bitmap per scale factor.
- Don't scale a 100% bitmap up. Scaling a larger bitmap down is acceptable for photographs.
- Give images explicit width and height so the layout doesn't jump when they load.
- Keep sizes to multiples of 5 px so nothing shifts when scaled.

## 5. Hierarchical navigation: the hub

Best for large collections or many distinct sections. It limits persistent controls such as tabs, so the content keeps the screen.

| Level | Page | Contents |
|---|---|---|
| 1 | Hub | The entry point. A horizontally panning overview with one section per category. Show variety and a taste of each section. |
| 2 | Section | The full contents of one category, in whatever layout suits it. May be grouped. |
| 3 | Detail | One item: an article, a photo, a product. The layout varies with the content. |

- The page header names the current page. A back button sits to its left on every page except the hub. Use the smaller back button at narrow widths.
- Hub section headers are interactive and lead to the section page. End the header text with a chevron. A cue such as "View all (24)" shows there is more than the hub displays.
- The first hub section can be a hero: one large image that survives cropping in landscape, portrait and narrow widths `[8.1]`.
- Reflow section content as the window changes size.
- Don't nest a hub inside a hub. Use an interactive header to reach another page instead.
- Add semantic zoom when a hub has many sections. It also helps at narrow widths.
- Choose hub imagery that works under overlaid text.

Global jumps between sections:
- In `[8]`, a header menu drops from the page title on every page. It lists every section, with a Home link last.
- In `[8.1]`, the top app bar is the navigation bar. It appears on every page at every level and shows sections as buttons or as thumbnails with labels. It may be split into rows, such as global navigation above categories. A "+" or a search box may sit on its right side.
- Either way, the canvas remains the main way to navigate. The bar is the secondary route.

## 6. Flat navigation

Best for a few peer pages with fast switching: browser tabs, documents, chat or game sessions.

- All pages sit at one level. The user switches through the top app bar or links in the content.
- There is no back button and no navigation stack.
- A "+" in the top app bar creates a new tab, page or session.
- Top app bar items are typically thumbnails.

## 7. Finding content: filter, pivot, sort, view

| Term | Meaning | Example |
|---|---|---|
| Filter | Hide items that don't match a criterion | Only adventure games |
| Pivot | Regroup the same items by another attribute | Songs by artist, album or genre |
| Sort | Change the order | Newest articles first |
| View | Change the presentation | Restaurants on a map instead of in a list |

- Put these controls on the canvas, in a row between the header and the content, when finding an item is the page's main task: a collection or a results page.
- Put them in the app bar when the app is mainly for browsing: a magazine, a shop.
- A drop-down filter shows the active choice as selected.
- A view switch in the app bar changes how the current content is shown. It is not navigation to another place.
- Use semantic zoom for long or grouped collections (`references/motion-and-touch.md`).

## 8. Phone: hub and pivot `[8.1]`

Phone hub (formerly "panorama"):
- Portrait only. A wide canvas that extends sideways beyond the screen, panned by touch.
- It is built from layers that move at different speeds: a background colour or image, the hub header, section headers and the sections.
- Use at most five sections, fewer when the content is complex. It wraps from last to first once it has three or more sections.
- On return visits, reopen at the section where the user left off.
- Background: dark, soft and low in contrast, a single colour or a gradient. A subtle photo works if a semi-transparent black or white rectangle is laid over it so text stays readable. Avoid photos with many bright colours.
- Header: plain text or a logo. It must stay readable over every part of the background, because the two move independently. Match it to the app's Start tile. Don't animate or resize it.
- Thumbnails: crop to an identifiable subject instead of shrinking a whole image. Add up to two lines of text if the image isn't self-explanatory.
- Keep an app bar in its minimised mode on a hub page.
- Don't put a pivot inside a hub. Don't put maps, sliders or other controls that respond to sideways gestures inside a section. Give them their own page.

Pivot:
- A full-screen set of views swiped side to side, typically filtered views of the same data: all mail, unread, flagged.
- Use at most four or five pivot items. It wraps from last to first.
- Keep each header to two words, so that the next header peeks in.
- All items show the same kind of data. A pivot is not for unrelated tasks.
- Don't remove an empty pivot item that could fill later. Show placeholder text such as "No unread messages".
- Don't nest pivots or put pannable controls inside one.

## 9. Expressing a brand

A brand varies seven things on the same grid and principles: colour, icons, images, grid, layout, logo, typography. Three of Microsoft's sample treatments `[8]`:

| Brand | Treatment |
|---|---|
| Bakery, indulgent | Two colours: brown as the neutral primary, pink as the accent. Photography is the focus. Small pink flags are the only icons. Cambria throughout. Standard grid, with images cut into shapes instead of square tiles. |
| Sandwich truck, hand-made | Warm dark grey, off-white and copper. No icons and no images: type does everything. A display face for the name and Segoe UI for body text. The grid is deliberately broken in two places, with a smaller top margin and a shifted left margin, to feel like a menu. |
| Food trucks, urban | Full-colour food photography with black and yellow accents. Star glyphs for ratings are the only icons. Full-bleed and overlapping content. Three type sizes and two colours. A logotype instead of a logo, aligned to the left margin. |

Four hub variations `[8.1]` make the same point:
- Modular: cool greys with one bold colour block, and full-bleed images cropped graphically.
- Edge-to-edge vertical panes: coloured columns of text and image, bridged by circular images and pull quotes.
- Structured columns: light neutrals, 1 px grey lines between groups, small type and much white space.
- Angular: a light palette with bold angular shapes, and a second display typeface for titles.

What can change in a hub: the number, size, order and spacing of sections, the content type in each, the header and body type, and the colours of the background, sections and headers.

Rules that hold across all of them:
- The logo sits at the top left on the grid and anchors the experience.
- Colour complements the content and never competes with it.
- Breaking the grid is acceptable only as a deliberate choice that serves the brand.
