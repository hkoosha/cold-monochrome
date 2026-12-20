# Motion and touch

Tags: `[8]` Windows 8 guidelines, `[8.1]` Windows 8.1 guidelines. Where they differ, follow `[8.1]`.

## Contents

1. Motion: which animation for which change
2. Page transition regions
3. Touch principles
4. Gestures
5. Targets and timing
6. Posture and placement
7. Panning, snap points and semantic zoom
8. Feedback

## 1. Motion: which animation for which change

Motion explains change. Each animation has one job, and using the right one keeps the interface predictable. The sources give distances and ordering but no durations or easing curves, because the platform's built-in animations supplied those. If you need a duration, choose one, use it everywhere, and say it is your choice.

| Animation | Use for | Rules |
|---|---|---|
| Page transition | The first page after launch, and moving between pages | Split the page into 2 to 5 regions that enter one after another, each offset 100 px (less in narrow layouts). Slide in against the reading direction: from the right in left-to-right layouts. Elements shared by both pages stay still. Fade the background if it differs. |
| Content transition | Replacing content inside a container that stays put, and content that arrives late | New content slides in against the reading direction while fading in. Old content fades out. Several containers update together with no stagger. Bring the most important piece in last. Not for a refresh. |
| Fade in, fade out, crossfade | Controls appearing in place, refreshed content, custom tooltips and dialogs, anything with no specific animation | Between unrelated or text-heavy content, fade out fully and then fade in. Crossfade between items of different sizes or over a large refreshed area. |
| Add and delete | Items joining or leaving a collection that is already on screen | Several items move at the same moment. Always pair the two. Not for whole collections or containers. |
| Reposition | Moving elements to a new place | Not for edge UI. |
| Pointer down and up | Feedback for tap and click | The item shrinks slightly on press and restores on release. The restore must start instantly, even if the action it triggers is slow. |
| Pop-up | Context menus, flyouts and other contextual UI above the page | Travels 50 px as it appears. Not for content that is part of the page. |
| Edge UI | App bars and message bars that slide in a short way | Leaves by the edge it entered from. |
| Panel | Task panes and custom keyboards that slide far in | Same edge rule. If the page must resize, fade the resize: after the panel on entry, together with it on exit. |
| Drag | Picking up, moving and dropping | Starts after 20 px of movement, so a tap isn't mistaken for a drag. Neighbours part by 40 px to show a drop slot. Always finish with the drag-end animation, then let the list close up with the add animation. |
| Swipe select | Feedback for cross-slide selection | Moves 15 px vertically or 23 px horizontally in the direction of the gesture. Returns to rest if the threshold wasn't reached. |
| Semantic zoom | Changing zoom level | A crossfade combined with a scale. |

More rules:
- Start entrance animations only after the splash screen has gone.
- Don't run page transitions when the window is resized.
- Don't animate notifications with edge animations.
- If late content isn't ready, bring in what is ready with the page transition, show progress if needed, then bring in the rest with a content transition (large areas) or a fade (small areas).
- A dropped item that disappears into its target, such as a file onto a folder, fades out.
- Nothing may flash more than three times a second.

One conflict: `[8]` assigns the pop-up animation to dialogs and tooltips. `[8.1]` assigns them a fade. Follow `[8.1]`.

## 2. Page transition regions `[8.1]`

Divide the page along its natural boundaries and bring the regions in against the reading order.

| Regions | Order |
|---|---|
| 2 | Header, content |
| 3 | Header, top content, bottom content |
| 3, with a new back button | Back button, header, content |
| 4, with a new back button | Back button, header, top content, bottom content |

When the back button is on both pages it stays still. When it is new it is its own region and enters first.

## 3. Touch principles `[8]`

Design for touch first. Mouse, pen and keyboard then work on the same interface.

1. Use the standard gesture set. Never redefine or duplicate a standard gesture, because users carry what they learned from one app to the next.
2. Make targets large and directly manipulable. Fingers are imprecise.
3. Browse by panning and semantic zoom on large canvases, not by many tabs or pages.
4. Give immediate visual feedback on every touch. Interactive elements change colour or size, or move.
5. Content follows the finger. A button returns to rest when the finger slides off it.
6. Keep interactions reversible, and show what will happen on release. That makes the app safe to explore.
7. The number of fingers never changes what a gesture means.
8. Avoid timed gestures such as double tap. They trigger by accident and are hard to time. Press and hold is the one exception, and it is for learning only.

## 4. Gestures

| Gesture | Meaning |
|---|---|
| Tap | Primary action |
| Press and hold | Reveal information: tooltip or context menu. It never commits an action. |
| Slide | Pan. Also move, draw, write, or scrub across packed targets. |
| Swipe a short way across the panning direction (cross-slide) | Select an item, and show the app bar with commands for it. Drag past a threshold to pick the item up and move it. |
| Pinch and stretch | Zoom, optical or semantic |
| Turn | Rotate |
| Swipe from the top or bottom edge | Show app commands |
| Swipe from the right edge | System charms |
| Swipe from the left edge | Switch apps |
| Drag from the top edge to the bottom | Close the app. Dragging down and then sideways snaps it. |

Pan, zoom and rotate can happen at the same time, with any number of fingers.

Mouse and keyboard equivalents:
- Right-click equals press and hold. It also opens the app bar.
- Ctrl with the mouse wheel, or Ctrl with plus and minus, zooms.
- Tab and arrow keys move focus. Space and Enter activate.

Rotation comes in three kinds: free (stays where released, for drawing and layout), constrained (snaps to 90-degree steps on release, the common case for photos and browsers), and combined (free, with snap zones near each 90 degrees). Rotate around one of the touch points, or the object stops feeling directly held.

## 5. Targets and timing

Sizes are physical. At the reference density of 135 pixels per inch and 100% scale, 9 mm is 48 px.

| Component | Minimum | Recommended |
|---|---|---|
| Actual touch target | 7×7 mm (about 37 px, derived) | 9×9 mm (48 px) or larger |
| Padding between targets | 2 mm (about 11 px, derived) | |
| Visible part of the target | 60% of the actual target | 90 to 100% |
| Target plus padding | 11×11 mm (about 60 px, three grid units) | 13.5×13.5 mm (72 px) |
| Scrubbing target (a date in a calendar) | 20 px (3.75 mm) | |

- Use 9 mm or more for frequent actions and for actions that are costly to hit by mistake: close, delete. Give those extra padding and keep them away from edges.
- `[8]` allows 5×5 mm (about 27 px, derived) when space is very tight, if a mistake costs one gesture to undo and 2 mm padding is kept.
- A visible target under 4.2 mm doesn't look touchable.
- Size matters by consequence: a wrong tap that takes more than two gestures or five seconds to correct deserves the larger target `[8]`.
- A touch counts as a tap when it moves less than 2.7 mm and lifts within 0.1 s.

Press-and-hold timing:

| Result | Delay | Activates on release |
|---|---|---|
| Tooltip for small or scrubbed targets | 0 ms | Yes |
| Tooltip for commands | 200 ms | Yes |
| Rich tooltip, self-revealing hint, context menu | About 2000 ms | No |

## 6. Posture and placement `[8]`

- Tablets are held at the sides. The bottom corners and the left and right edges are the easiest places to reach. The middle is the hardest.
- The top half of the screen is easiest to read. Hands hide the bottom.
- Most people touch with the right hand. Controls on the right are easier to reach and don't cover the content.
- A docked device is touched from a distance. Use larger targets, and avoid the top of the screen.
- Place menus and pop-ups above the finger. Offset tooltips for small targets so the finger doesn't hide them.

## 7. Panning, snap points and semantic zoom

Panning:
- Pan one axis at a time: vertical for a list, horizontal for a grid.
- Two-axis content such as web pages uses rails: a pan that starts along one axis locks to it. Photos and maps pan freely.
- Sliding moves content one-to-one with the finger. A swipe continues with inertia and a slight bounce at the end.
- A pannable region nested in another must pan the perpendicular axis and have clear space around it. Never nest two regions that pan the same way.

Snap points make imprecise swipes land well and act as paging:
- Mandatory snap points suit pages and other discrete items, each sized to fill the view. The pan always stops on one.
- Proximity snap points suit section headers and other places the user is likely to stop. The pan stops on one only if it ends nearby.
- Don't make snap points mandatory when users need to stop in between.

Semantic zoom:
- It shows the same content at two levels: items when zoomed in, group names or an index when zoomed out. Tapping a group zooms in at that place.
- Good subjects: contacts by letter, photos by date, products by category.
- Use the structure the content already has: group names, sort order, pages.
- Keep the same layout and panning direction at both zoom levels.
- Keep the zoomed-out view to three screens at most. More panning defeats the purpose.
- Never change scope: a photo album must not become a folder view.
- Leave empty space around a collection so there is room to start a pinch.
- It is different from optical zoom, which only magnifies.

## 8. Feedback

- Every touch gets instant feedback, however brief, and only on the element that was touched.
- Don't add feedback during panning or dragging. The movement is the feedback.
- When the finger slides off an element without lifting, keep showing which element is still active.
- Small, dense targets such as links are disambiguated by a tooltip while the finger rests or rocks. Activation happens on release.
- Use handles (grippers) for precise work such as text selection, cropping and resizing.
- Text selection: a tap places the cursor or selects a word, and dragging a handle adjusts the selection.
