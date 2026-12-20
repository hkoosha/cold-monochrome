# Controls

Tags: `[8]` Windows 8 guidelines, `[8.1]` Windows 8.1 guidelines. The visual form of each control (flat, square-cornered, accent-filled) is in `SKILL.md` under "Shapes and surfaces".

## Contents

1. Choosing a control
2. Buttons and links
3. Check boxes, radio buttons, toggle switches
4. Sliders
5. Lists, grids and collections
6. Progress
7. Tooltips
8. Forms and text input
9. Other controls

## 1. Choosing a control

| The user needs to | Use |
|---|---|
| Start an immediate action | Button |
| Go somewhere | Link, never a button. Wizard Back and Next are the exception. |
| Switch something on or off, effective at once | Toggle switch |
| Make a yes/no choice that is committed later, pick several options, or show a mixed state | Check box |
| Pick one of 2 to 8 exclusive options | Radio buttons |
| Pick one of many single-line options of secondary importance | Drop-down list |
| Pick from 3 to 9 options that deserve attention | List box |
| Set a relative quantity or a value in a range of four or more, with instant feedback | Slider |
| Enter an exact number | Numeric text box |
| Enter a date or a time | Date picker, time picker |
| Enter free text | Text box, with the right input type (email, URL, telephone, number, password) |
| Browse a collection | List view or grid view |
| Step through up to about 25 items one at a time | Flip view |
| Jump around a long, grouped collection | Semantic zoom |

Prefer a selection control to a text box whenever the valid values can be listed.

## 2. Buttons and links

- Label a button with a specific verb, usually one word. Give text buttons a minimum width. Avoid narrow, short or tall ones.
- Show one or two buttons at a time. Mark the most likely action as the default.
- A button shows its state: normal, hover, pressed, disabled. It usually fires on release.
- Don't use a button to set state. Don't change its label at run time. Put no more than an icon and some text inside it.
- Put an action that is needed on several pages in the app bar instead of repeating a button.
- A link only navigates. Keep its text short. Give it a tooltip saying where it leads. For an external site, show the top-level domain in the tooltip in the secondary text colour.
- Keep links far enough apart to tap.
- Navigation links need no "visited" style.
- Rethink a button embedded in a sentence. If it navigates, make it a link. If it acts, move it out of the sentence.

## 3. Check boxes, radio buttons, toggle switches

- Check box: word the label as a statement that the tick makes true. Use at most two lines. If the meaning of the cleared state is unclear ("Landscape"), use two radio buttons instead.
- The indeterminate state means "some of the sub-items", shown together with the sub-items. It is never a third option the user can choose.
- Radio buttons: at most eight options, or five in settings. Use one line of text each, with the label after the circle. With two options, prefer a check box or toggle. With numbers in fixed steps, prefer a slider. With options that change at run time, prefer a list box.
- Toggle switch: for changes that take effect immediately, like a physical switch. If the user must press Submit afterwards, use a check box.
- Keep a toggle's On and Off labels unless a clearer pair of three or four characters exists (Show/Hide).
- Make the whole label tappable for check boxes and radio buttons. It enlarges the target.
- Separate neighbouring groups with group labels.
- An unselected radio button looks unused, not disabled. Keep visual effects for touch feedback and the selected state.

## 4. Sliders

- Use a slider for values people think of as relative, such as volume or brightness. Never use one for a binary setting or as a progress indicator.
- Label both ends with one parallel word each (Low/High). Put the range labels above or beside the track, not below, where a finger hides them. Put a value label, with units, below and centred.
- The thumb is covered while it is dragged, so show the current value some other way too.
- Use steps when only certain values are valid, and make the last step land on the maximum. Use tick marks for significant values.
- Put the lower value on the left, or on the right in right-to-left layouts. Media seek bars always run from the left. On a vertical slider the largest value is at the top.
- Keep the default thumb size. Keep the slider away from screen edges.

## 5. Lists, grids and collections

- A list view is one column that pans vertically. Use it for narrow or portrait windows, to save space, when grouping isn't needed, and for the master pane of a master/detail layout.
- A grid view pans horizontally, filling top to bottom and then left to right. Use it for content libraries and grouped collections.
- Four interaction patterns exist. Pick one per collection, and make every item behave the same way:

| Pattern | Tap | Selection |
|---|---|---|
| Content library | Opens the item | By cross-slide, a short swipe across the panning direction. Single or multiple. |
| Master/detail | Selects the item and shows it in the details pane | Single, by tap. Cross-slide when multiple. |
| Picker | Selects | Tap and cross-slide |
| Static | Nothing | None |

- Don't show selection check marks when only one item can be selected.
- Use semantic zoom for grouped collections, with a grid layout at both zoom levels.
- When a grid becomes narrow or portrait, switch it to a list and show the groups first. Keep the user's position across the change.
- Don't use list or grid views for page layout or to build toolbars.
- Drop-down lists and list boxes: one line of text per item, sorted logically (alphabetical, numeric, chronological, or most common first). Leave 27 px of padding on the right so the scrollbar doesn't cover the content.
- With fewer than five options, consider radio buttons or check boxes instead of a drop-down.
- A list box draws attention to the full set of options. A drop-down saves space and keeps a secondary choice out of the way. Choose by how important the choice is.
- Flip view: under 10 items needs no position indicator. From 10 to 25 items, add one, such as a thumbnail strip, that lets users jump. Larger collections need a list or grid.

## 6. Progress

Decide in this order:
1. If the user doesn't need to know, show nothing.
2. If the work finishes in under two seconds, show nothing. If it usually takes longer but sometimes doesn't, wait 500 ms before showing progress, to avoid a flicker.
3. If the content can show its own arrival, as images appearing one by one do, let it.
4. If the duration is known, use a determinate bar. Offer Cancel from the start when the task blocks the user for more than 10 seconds.
5. If the duration is unknown and the task blocks the user, use an indeterminate ring, near where the action started or where the result will appear, with status text to its right in the same colour.
6. If the duration is unknown and the task doesn't block, use an indeterminate bar across the full width of the top of the window or flyout.
7. For a minor background task, use status text with an ellipsis in an upper corner.

Rules:
- Show one indicator for a group of related tasks.
- Never move or resize an indicator while it runs. Never decrease progress. Don't restart from zero unless the next step is obvious.
- Space updates evenly. Don't stall near the end.
- Put the label above the bar and the status below it. Write status as a gerund ("downloading") or a past participle ("paused", "download failed"). Don't repeat the percentage in text. Don't add an ellipsis when a control is showing.
- Show paused and error states on the bar itself.
- A task started from the app bar that blocks the user shows its progress in the app bar.
- Don't use a wait cursor. Touch users never see it.
- A partly blocking task that blocks for less than two seconds counts as non-blocking.
- Progress controls are for the computer's progress, not the user's progress through a task.

## 7. Tooltips

- Use them sparingly, for supplementary information only, in one short sentence or fragment. A tooltip interrupts.
- Controls that have only a glyph, such as app bar buttons, need one.
- A tooltip never repeats visible text, never holds interactive content, and never carries errors or status.
- It appears on hover or press-and-hold and disappears on movement.
- A tooltip can hold an image, such as a preview of a linked page.

## 8. Forms and text input

Layout `[8.1]`:
- One column when the order matters, when the form spans pages, when the window is tall and narrow, or when notes and instructions sit beside the form.
- Two columns only for short forms with little vertical panning, with a generous gutter. In a long two-column form the user has to travel to the bottom of one column and back to the top of the next.
- Three or more columns only for fixed or horizontally panning screens where the order of entry doesn't matter.
- Break a long form into labelled groups or a sequence of pages.
- Put labels above their controls, left-aligned, and always so in multi-column forms. Labels to the left are acceptable in a single column when all are short and similar in length.
- Use one label style throughout a form. A label is a noun or short noun phrase with no colon.
- Placeholder text may replace a label in a short, familiar form such as sign-in. Never use placeholder text to pre-fill a value.
- Right-align the form's buttons, unless they sit among left-aligned controls.
- Keep at least 30 px between the focused control and the screen edge or the top of the touch keyboard.
- Keep important elements fixed and let only the form fields pan.
- Don't open the touch keyboard until the user taps a text field. It stays open while the user moves between fields.

Sizes read from the dimensioned diagram in `[8.1]`:

| Row | Stack from top to bottom | Row pitch |
|---|---|---|
| Text box, drop-down | Label 20 px, gap 4 px, field 32 px, space 24 px | 80 px |
| Slider | Label 20 px, gap 15 px, track 11 px, space 34 px | 80 px |
| Rating | | 80 px |
| Toggle switch | | 70 px |
| Radio button list | Glyph about 23 px, gap about 17 px | 40 px |

Text boxes:
- Make a box slightly wider than the longest expected entry. Set a maximum length. Split an over-wide field in two, such as address lines 1 and 2.
- Use a single line by default. Use multiple lines only for long text, with a fixed height that doesn't grow as the user types.
- Set the input type so the touch keyboard shows the right keys.
- For a length limit, show a live counter near the box.
- Use plain text unless the user needs formatting.
- Use one password box for sign-in and two for creating an account. Leave space beside it so the reveal button isn't hit by accident. Respond to a PIN as soon as the last digit is entered.

## 9. Other controls

- Date picker: for a single date. Limit the year range to 200 years. Not for ranges.
- Rating: to show an average alongside the user's own rating, add a text string ("average: 3.5") or a second control.
- Maps: give a map most or all of the screen unless it is a static illustration.
- Scrollbars: with touch, show thin panning indicators only while a finger is in the region. With a mouse, show scrollbars only while the pointer is in the region `[8]`.
- Back button: only in hierarchical navigation. Use the smaller size at narrow widths.
