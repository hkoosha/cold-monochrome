# Commands and surfaces

Tags: `[8]` Windows 8 guidelines, `[8.1]` Windows 8.1 guidelines. Where they differ, follow `[8.1]`. The table that assigns each need to a surface is in `SKILL.md` under "Where things go".

## Contents

1. Charms
2. App bar
3. Context menus
4. Flyouts
5. Message dialogs
6. Errors and warnings
7. Settings
8. Sign-in
9. Search

## 1. Charms

The charms are five system buttons on the right edge, available in every app: Search, Share, Start, Devices and Settings. Apps plug into them instead of building their own versions.

| Charm | What the app does with it |
|---|---|
| Search | Lets users search the app's content from anywhere in the system |
| Share | Sends content to other apps and people, and receives shared content |
| Devices | Streams media to other devices, and prints |
| Settings | Holds all of the app's settings, accounts, help and about information |

Don't duplicate a charm's function on the canvas or in the app bar.

## 2. App bar

Behaviour:
- Hidden by default. It appears on a swipe from the top or bottom edge, on right-click, or on Windows key + Z, and it covers content.
- It closes when the user taps a command, taps the canvas, or swipes again.
- When an item is selected, show the bar automatically and make it sticky, so it stays while the user works on the selection. Release it when the selection clears. The user can still hide a sticky bar with an edge swipe.
- Keep the bottom bar for commands and the top bar for navigation `[8.1]`. Every item in the bottom bar acts on what is in view.
- Commands needed to finish a workflow, such as buying a product or taking a picture, go on the canvas instead.
- Never put sign in or out, account management or settings in the app bar. They belong in the settings flyout.

Organising commands:
1. List every command and where it applies: the whole app, certain pages, or a charm.
2. Group related commands into sets: view switches, filter and sort, selection commands, new-item commands. The bar shows each set as a unit with a divider between sets.
3. If the bar is crowded, or a set needs longer labels or controls, turn the set into a menu behind one button.

Placement:
1. Start with commands on the right.
2. With two distinct sets, put one on each side. With more, keep similar sets on the same side with a separator between them.
3. Keep each command in the same place on every page where it appears.
4. Commands that appear on selection go at the far left and push existing left-side commands over. A "Select all" command sits there before anything is selected. Most people are right-handed, so the left side stays visible while the right hand selects.
5. "New" (+) goes at the far right edge, where thumbs reach it. Related commands sit to its left.
6. View switches group together at the far left `[8.1]`.
7. Order pairs as Delete then New, Remove then Add, and Accept/Yes/OK then Reject/No/Cancel.
8. Use Delete/New for entities that exist outside the app, such as mail and photos. Use Remove/Add for entries in a list, such as cities in a weather app. Use Clear for everything at once, and name what is cleared: "Clear selection".
9. Hide commands that don't apply. Their absence must not reorder the rest.
10. Keep labels short. Choose icons that are easy to understand. Give every command a tooltip, because labels drop at narrow widths.

Capacity of one row `[8.1]`:

| Window width | Buttons with labels | Buttons without labels |
|---|---|---|
| 1366 px | 13 | 22 |
| 1024 px | 10 | 16 |
| 768 px | 7 | 12 |
| 500 px | 5 | 8 |
| 320 px | 3 | 5 |

- With ten commands or fewer, the system drops labels and tightens padding by itself. Commands that still don't fit wrap to a second row.
- Design a full-size bar and a reduced bar. Group commands for the smaller one, and put leftovers behind an ellipsis button.
- When a horizontally scrolling page has a sticky app bar, shrink the scroll area so the bar doesn't cover the scrollbar.

Right mouse button: it opens the app bar. An app that needs right-click for something else, such as a game, should still open the bar when the user right-clicks an area that has no other use.

## 3. Context menus

- Use them for clipboard commands on text and for commands on objects that can't be selected, such as an image in a page or a message in a chat.
- A context menu is never the main command surface. Don't repeat a command that is on the app bar or available by direct manipulation. A command that has only a keyboard shortcut, such as copy, may be repeated.
- Show the fewest commands possible: at most 5 `[8]` or 6 `[8.1]`.
- Order custom commands by importance, with the most important nearest the bottom. Keep Cut, Copy, Paste together in that order at the bottom, divided from the custom commands by a separator.
- Use sentence case and short names. About 50 characters fit before truncation.
- There is no disabled state. Leave out commands that don't apply, and never show one that would fail.
- Centre the menu above the object it acts on.
- Don't open one for the page background or for an object that fills the screen.
- Close it when its context no longer exists.

## 4. Flyouts

A flyout is a light pop-up for something the user just asked for. It never blocks.

- Open one only in response to a tap or click. Anchor it to the control that opened it, centred above or below, or to the side if that would hide important content.
- Never centre one on the screen. The user would have to hunt for it, might dismiss it by accident, and would expect a Close button.
- It closes when the user taps outside it or presses Esc. Close it in code only when the user presses a command button or picks a menu item in it. Toggling a setting inside does not close it.
- Make it as small as its content. Add no padding of your own, no Close or OK button, and no title unless one is needed.
- Set a sensible Tab order inside it that doesn't overlap the page's.

| Use | Title | Content | Buttons |
|---|---|---|---|
| Collect information | None | Only the fields needed. Changes commit as they are made. | Only when the button starts an action (Sign in, Save) or commits typed text |
| Warn or confirm | None | The warning as a statement, not a question | Only the action the user started, such as Delete. No Cancel: tapping away cancels. |
| Menu from a button | None | The menu items | None |
| More information | Optional | The information | Optional follow-up actions |

Don't use a flyout for:
- anything the user didn't just ask for, such as update notices, expired trials or lost connections
- long or multi-step tasks, or long lists of settings: put those on the canvas
- the app's main command list: that is the app bar
- commands on a text selection: that is a context menu

## 5. Message dialogs

A dialog is modal. It dims the app and demands an answer.

- Use one for urgent information that must be acknowledged, for a blocking question the app can't answer for the user, for an app-wide critical error such as lost connectivity, and before the user permanently alters or deletes something valuable or risks the system's security.
- Don't use one to confirm an ordinary action (use a flyout) or for an error tied to one place on the page (show it inline).
- State the user's objective in the first line.
- The title is optional and short, since long titles are cut off. If there is a title, the content adds detail and doesn't repeat it. The title must relate to the buttons.
- Use one to three buttons, labelled with specific responses ("Allow", "Block"). Avoid generic pairs such as OK and Cancel.
- The default button is the action you most want taken. If none is set it is the leftmost. Put the safest choice at the far right.
- The background is always white. Controls take the app's primary colour.

## 6. Errors and warnings

| Situation | Surface | Form |
|---|---|---|
| Non-critical, tied to one element, fixable by the user | Inline text beside the element | Text only. Disappears by itself when it no longer applies. |
| Non-critical, applies to the whole app | Text at the top of the page | Text only. Removed by the app. |
| Significant but non-critical, and the app can suggest a fix | Error or warning bar near the top of the page | Text with two buttons. Dismissed by the user. |
| Critical, blocks use of the app | Message dialog | Text, one to three buttons, optional title |

- Inline text is the first choice. Align it with the control it concerns and give it space. It carries no actions.
- A bar says what happened, why, and how to fix it. Don't use a bar for a message that needs no action.
- A bar uses one palette colour and one layout for every message. Don't vary colour or add shields or exclamation marks by severity. Close it with a labelled button, not an "×" glyph.
- Never show errors in flyouts, toasts or custom surfaces.

## 7. Settings

- Put in settings: options that rarely change, user preferences (sound, theme, units), accounts, help, about, version and the privacy policy.
- Keep out of settings: anything used in the normal workflow, such as a brush size. Those go on the app bar or canvas.
- Keep settings few, with sensible defaults. Apply each change immediately. There is no Save or Apply button.
- Use toggle switches for on/off, radio buttons for one of up to five options, text boxes for text, links for navigation, and buttons only for immediate actions.
- Lay content out in one column, top to bottom. It should scroll no more than two screen heights. Nest no deeper than two levels.
- Say why above any disabled control.

The settings pane and its flyouts `[8.1]`:
- The Settings charm opens a pane that lists the app's entry points. Each entry point opens a settings flyout.
- Use at most four entry points, each ideally one word: "Accounts", "Options", "About". Show the same entry points on every page. Group rarely used items under one.
- An entry point never performs an action or navigates the app. Mark one that leads to the web: "Help (online)".
- A settings flyout slides in from the same edge as the charms, at full screen height, 346 px wide or 646 px wide. Use no other widths.
- Its header holds a back button, the entry point's name and the app icon. The header background matches the app tile's background. The border is the same colour, 20% darker. The content sits on white.
- It closes when the user taps outside it. The user must then be exactly where they were in the app.
- Content animates in as one block after the header, with a 100 px offset from the left.

## 8. Sign-in `[8]`

- When sign-in is required, make it the first screen. Once signed in, no sign-in controls remain on screen.
- When sign-in is recommended, place it inline in the landing page as the first section, where it scrolls away with the content.
- When sign-in is optional, keep it in the settings flyout.
- When one feature needs sign-in, such as posting a comment, put a sign-in button at that place. It opens the settings flyout.
- Sign-out always lives in the settings flyout.
- Don't keep the user's identity on the canvas permanently. Once signed in, show personal content instead of generic content.

## 9. Search

- Add search only when the app has content worth searching. Calculators and most games don't.
- In `[8]`, search goes through the Search charm, and an app shouldn't build its own search box. In `[8.1]`, an app may use an in-app search box or the charm's search pane, but not both.
- When search is a main route to content, put a search box on the canvas, ideally on every page. It may also sit in the app bar. When space is short, show the search glyph and expand it on demand `[8.1]`.
- Never let the box cover the back button or clip the page title.
- Use placeholder text to state what can be searched: "Album, artist or song name". Show it only while the box is empty.
- Offer query suggestions, which complete what was typed, and result suggestions, which are direct answers. The limit is 25 in total, and separators count. The suggestions list is at least 270 px wide and 200 px tall, and 300 px tall at most by default.
- Don't use suggestions to filter. Filters and scopes belong on the results page.
- On the results page: title it, keep the query in the box, order by relevance, show why each result matched, and highlight the matched terms.
- Let keyboard users start a search just by typing on the main page and the results page.
