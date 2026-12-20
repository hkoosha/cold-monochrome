# Tiles, notifications and the system around an app

Tags: `[8]` Windows 8 guidelines, `[8.1]` Windows 8.1 guidelines, `[IT]` Windows 8.1 IT overview.

Outside Windows, apply these rules only where the target has an equivalent: an app icon, a home-screen widget, a system notification, a launch screen. The content rules carry over even when the sizes don't.

## Contents

1. Tiles
2. Badges
3. Lock screen
4. Splash screen
5. Toasts
6. Suspend, resume and teaching the interface
7. The Windows shell around an app

## 1. Tiles

A tile is the app's front door on the Start screen. It is static, or live when notifications update it. A good live tile shows fresh, personal content that makes the user want to open the app.

| Size | Pixels at 100% | Notes |
|---|---|---|
| Small | 70×70 | Added in Windows 8.1. Shows the logo and a badge, never the app name or live content. Eight fit in the space of one wide tile `[IT]`. |
| Medium | 150×150 | The Windows 8 "square" tile. Always available. Its image is required. |
| Wide | 310×150 | Optional. Only for live content. |
| Large | 310×310 | Added in Windows 8.1. Optional, and requires wide. Twice the height of wide `[IT]`. |

Choosing sizes:
- The user chooses the size and can turn live updates off at any time. Design every supported size to stand alone.
- Offer wide and large only if the content is new, interesting and updated at least weekly. Otherwise use small and medium, with a badge at most.
- Use medium only when updates shouldn't be shown in detail on the Start screen, such as a pay slip.
- Use large for several stories at once, longer lists, or images worth seeing bigger.
- Medium shows less than wide. Prioritise, and don't cram.

Default tile:
- It is a canvas for the logo. Centre the logo horizontally, at the same vertical position in medium and wide, and at the same proportional position in large.
- The app name goes at the bottom, unless the logo already contains it. Never show both.
- Keep the logo to about 80×80 px on medium and wide tiles so a two-line name doesn't touch it.
- Leave the area around the logo transparent so that the brand colour shows through.
- A short name fits about 40 characters over two lines. Shorter is better.

Live content:
- Branding sits in one fixed lower corner, as the name or the logo. Choose one and keep it, so users find the tile at a glance. Don't spend a live update or a peek frame on branding.
- No advertisements. No "Click me". No text baked into images. Nothing that looks like a button or link, because the whole tile is one target.
- Use absolute times ("11:00 A.M."), not relative ones, because the tile doesn't update as time passes.
- Update personalised content as it changes. Update non-personalised content no more than every 30 minutes.
- Typical rhythms: a busy social app every 15 minutes, weather every two hours, news a few times a day, offers daily.
- Give every notification an expiry so stale content disappears.
- A tile opens the app's landing page, so show content the user can find there.
- A tile is not for urgent, real-time information. Use a toast.
- Don't use a live tile when there is nothing new to show: a calculator, a tool whose only news is the user's last state.

Peek templates alternate an image frame and a text frame within the tile:
- Use them only when each frame makes sense alone, since the animation can rest on either.
- Don't use them when the key fact, such as a temperature, would scroll out of view.
- Don't use them when the text is needed to explain the image.

## 2. Badges

- A badge is a number from 1 to 99 or a status glyph: activity, alert, available, away, busy, new message, paused, playing, unavailable, error, attention. The set of glyphs is fixed.
- Show a number only when it is small enough to mean something. If it would usually be 50 or more, or always at the maximum, use the new-message glyph.
- Show the count since the last launch, not the all-time count.
- Use a glyph when a number would be ambiguous: "10" on a social app could mean messages, requests or both.
- Don't repeat the number inside the tile. The two can fall out of step.
- A glyph shows a passing state, never permanent branding.

## 3. Lock screen `[8.1]`

- At most seven apps show a badge there, each with a single-colour icon. One of them may also show the text of its latest tile update, without images.
- The user decides which apps appear. An app may ask once.
- Show only what can be read at a glance, is always current, is understandable without context, and is personal.
- Showing nothing beats showing a status that never changes.
- Only toasts make a sound.

## 4. Splash screen

- One image centred on a solid background colour. Only the background stretches to fit the screen.
- The image is 620×300 px at 100%, 868×420 px at 140% and 1116×540 px at 180%. Use a transparent PNG so the background colour shows through.
- It identifies the app and nothing else: no advertisements, no version or "about" text, no sequence of different images.
- If loading takes more than a few seconds, show an extended splash screen: the same image in the same position on the same colour, plus an indeterminate progress ring and at most one line of text.
- Start entrance animations, dialogs and other interface only after the splash screen has gone.

## 5. Toasts

A toast is a notification shown while the user is somewhere else.

- Use one for time-sensitive, personally relevant events the user has asked to hear about: a call, a message, a reminder. Users opt in and can turn toasts off.
- Tapping a toast opens the relevant place in the app. It is an invitation to switch context.
- Give important information another home too, such as the tile or the app itself.
- Combine several simultaneous updates into one toast.
- Use the simplest wording, with no headline when the message is complete without one.
- Add an image only when it adds meaning, such as the sender's photo. Don't add a generic icon or the app logo.
- Don't say "click here". Don't put the app name in the text `[8.1]`.
- Hide a toast that is no longer valid, such as a call that has ended.
- Never use a toast for critical information, errors, lost connections, high-volume updates, routine maintenance, things the user didn't ask about, or anything the app can show inline while it is in front.

## 6. Suspend, resume and teaching the interface

- Resuming after a short absence returns the user exactly where they were. After a long absence, return to the landing page with fresh content.
- A resumed app should look as if it had been running all along.
- Don't add Close or Exit buttons. The system manages the app's lifetime `[8.1]`.
- Don't restore state after a crash or after the user closed the app deliberately.

Instructional hints `[8.1]`:
- Use them to introduce what the app can do, to teach an unfamiliar touch interaction, or to point out what changed after an update.
- Teach in context, one idea at a time, with images where possible.
- Don't block the app while a hint shows.
- Remove a hint once it has been seen. Don't show it again.
- Use hints sparingly. They are not a substitute for a clear design.

## 7. The Windows shell around an app

This explains the surfaces that the guidelines take for granted.

- The Start screen is a set of tiles arranged in groups, which the user can name `[IT]`.
- Apps run full screen with no window frame, menus or borders. Most commands sit in the hidden app bar `[IT]`.
- Edge gestures belong to the system: the right edge shows the charms, the left edge switches apps, the top and bottom edges show the app bar, and a drag from top to bottom closes the app.
- With a mouse, each screen corner has a function, and the charms appear from the right-hand corners `[IT]`.
- The charms are Search, Share, Start, Devices and Settings. Settings is the standard home for every app's options.
- In Windows 8 one app could be snapped to a narrow strip beside another. In Windows 8.1 app widths are adjustable, and up to four apps fit side by side on a large display. Height is never adjustable `[IT]`.
