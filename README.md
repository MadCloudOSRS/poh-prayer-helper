# PoH Prayer Helper

**Focus on Prayer. Keep your rhythm.**

PoH Prayer Helper makes Prayer training in player-owned houses easier to follow and faster to navigate. Clear target highlights, focused **Use** menus and an Offer indicator beside your inventory help you spend less time searching for the next click.

![Using the highlighted bone on the altar through the green Offer indicator](docs/images/offer-active.png)

*One highlighted bone, one clear altar target, a shorter trip between clicks.*

## Why use it?

- **Focus:** keep Phials, the House advertisement and the altar easy to spot, and remove unrelated targets while using bones.
- **Ease of use:** follow the highlighted standing tiles, align the camera using the coloured indicator and exchange notes with a configurable key.
- **Efficiency / speed:** use the suggested bone near the bottom of your inventory to reduce mouse travel during manual offering.

The plugin helps you choose and reach your targets. Every interaction still requires your own input; it does not offer bones automatically or change the game's experience rewards.

## See it in action

![Prayer training demonstration showing manual offering, the green Offer indicator and the moving gold bone highlight](docs/media/prayer-training.gif)

*The gold marker moves to another bone as the inventory empties. The Offer square stays beside the inventory, keeping the two click locations close together.*

## Getting started

1. Enable **PoH Prayer Helper** in RuneLite's plugin settings. Bring noted bones and enough coins for Phials.
2. In Rimmington, use your noted bones on the highlighted **Phials**. When the exchange choices appear, press **Space** to choose **All**, or use your configured key.
3. Use the highlighted **House advertisement** to choose a house, then go to its chapel altar.
4. Stand on either of the two cyan tiles in front of the altar.
5. Open your inventory and rotate or zoom the camera until the Offer square turns green and reads **Altar aligned**. No bone needs to be selected for this camera check.
6. Choose **Use** on the bone with the gold border. Move to the Offer square and click when the target is **Use … bones → Altar**.
7. Continue at your preferred pace. Return to Phials when you need more unnoted bones.

If a bone's inventory left-click is **Bury** rather than **Use**, choose **Use** from its right-click menu or configure RuneLite's Menu Entry Swapper separately. This plugin does not change your inventory left-click action.

## Features

### Find your next destination

Cyan highlights mark **Phials**, the **House advertisement**, the nearby supported chapel **altar** and **two standing tiles** in front of it. Both standing tiles remain walkable, as does the normal floor around the altar when bones are not selected.

![Phials and the House advertisement highlighted near the Rimmington house portal](docs/images/rimmington-targets.png)

The altar's front is detected automatically from the room layout. If the markers are on the wrong side in your house, change **Altar front** to **North**, **East**, **South** or **West**.

### Exchange notes with one familiar key

After using noted bones on Phials, press **Space** when the third exchange choice, **All**, is visible. You can change this in **Phials All key**.

The remap is limited to the recognised Phials exchange dialogue after your interaction with him. It does not remap Space throughout the game, and holding the key does not repeat the exchange selection.

![Phials has converted the noted bones into a fresh inventory of bones](docs/images/phials-exchange.png)

### Keep Use menus focused

With **Notes target Phials only** enabled and **noted bones** selected, world or item targets are restricted to **Use … bones → Phials** only outside a house, on the ground level in the Rimmington portal area, and within **20 tiles of Phials**. The player and Phials must both be in that area; instanced scenes are excluded.

With **Bones target altar only** enabled and **unnoted bones** selected, targets are restricted to **Use … bones → Altar** only inside a PoH, within **12 tiles of a supported chapel altar**, with building mode off. This requires an instanced house scene and a supported PoH altar in the same world view.

![The focused Phials context menu contains Use Dragon bones to Phials and Cancel](docs/images/phials-menu.png)

Player, pet/NPC, unrelated object and item targets are filtered out while the relevant selection is active. **Cancel** remains available, along with ordinary interface controls. If the correct target is not under your pointer, the plugin does not invent an action or redirect the click: cancel the selection or move to the real target.

The altar and Phials target filters can be switched off independently. Cancelling the selection or leaving the relevant location/range stops the selection-dependent target filter.

### Align the camera before selecting a bone

The **Offer indicator** is a visual square beside the inventory. Position the real altar behind it by adjusting your camera; the square does not move the altar or extend its clickable area.

| Indicator | What it tells you | Example |
| --- | --- | --- |
| **Red — Align altar** | The square is not aligned with the altar. Rotate or zoom the camera. | ![Red Offer indicator with the altar away from the square](docs/images/align-altar.png) |
| **Orange — Partial altar** | Only part of the square overlaps the altar's projected click area. Adjust the camera further. | ![Orange Offer indicator showing partial altar overlap](docs/images/partial-altar.png) |
| **Green — Altar aligned** | The whole square fits within the altar's projected click area. This works before selecting bones and while your mouse is elsewhere. | ![Green camera alignment indicator before hovering the square](docs/images/altar-aligned.png) |

Once an unnoted bone is selected and your pointer is inside the square, the actual menu target takes priority: **green — Offer** confirms **Use … bones → Altar** at that pointer position. A different target makes it red. An open right-click menu shows **Close menu**.

Camera alignment is a geometric preview. The live **Use** check confirms the actual target under your mouse. A red indicator is informational and does not block clicks.

You can adjust **Indicator size**, **Indicator X offset** and **Indicator Y offset**. The default X offset is **36**. The square stays within the game viewport and leaves room beside the inventory for the common HP/prayer bars.

### Follow the gold bone highlight

The plugin highlights one **unnoted bone** with a gold border:

1. It finds the lowest inventory row that still contains unnoted bones.
2. Within that row, it chooses the bone closest to the Offer square.
3. It updates the highlight as bones are used or the square is repositioned.

![Gold border around the recommended bone near the bottom of the inventory, beside the Offer indicator](docs/images/bone-highlight.png)

Noted bones and unrelated items are ignored. This is a visual suggestion; you still select and use the bone yourself. Turn **Highlight closest bottom bone** off if you prefer no inventory marker.

### Reduce altar misclicks

**Hide Pray** removes the altar's **Pray / Pray-at** options. **Hide Walk on altar** filters **Walk here** on the altar while keeping the two front-tile destinations available. **Block objects behind altar** removes object actions behind the altar in the same room, including accidental item-use targets on those objects.

These features apply around supported chapel altars, not every altar in the game. The altar helpers are inactive in building mode. While the altar-only bone target filter is active, cancel the bone selection before walking or interacting with another target.

## Settings at a glance

| Setting | Purpose | Default |
| --- | --- | --- |
| **Hide Pray** | Hide Pray / Pray-at on chapel altars | On |
| **Hide Walk on altar** | Limit walking misclicks directly on the altar | On |
| **Block objects behind altar** | Filter object actions behind the altar in its room | On |
| **Remap Phials All** | Enable the exchange-dialogue key remap | On |
| **Phials All key** | Key used for Phials' third exchange choice | Space |
| **Highlight targets** | Highlight Phials, the advertisement and the altar | On |
| **Mark two front tiles** | Show the two suggested standing tiles | On |
| **Altar front** | Automatic room-facing direction or a manual override | Auto |
| **Offer indicator** | Show the camera / live-target square | On |
| **Indicator size** | Square width and height in canvas pixels | 64 |
| **Indicator X offset** | Adjust horizontal placement | 36 |
| **Indicator Y offset** | Adjust vertical placement | 0 |
| **Notes target Phials only** | Restrict noted-bone targets only outside houses in the Rimmington portal area, within 20 tiles of Phials | On |
| **Highlight closest bottom bone** | Mark the recommended unnoted bone | On |
| **Bones target altar only** | Restrict unnoted-bone targets only inside a PoH, near a supported chapel altar | On |

## Installation

Plugin Hub publication is pending. Once approved, open RuneLite's **Plugin Hub**, search for **PoH Prayer Helper**, and install it.

## Development

With a full JDK 11 or newer installed, use `./gradlew clean build` to build and test or `./gradlew run` to launch a development client. On Windows, use `gradlew.bat`. RuneLite `latest.release` is used by default.

## Scope

PoH Prayer Helper supports manual Prayer training with chapel altars and Phials. It does not automate clicks, move the mouse, reposition the camera, expand game click areas or guarantee a particular XP rate. Menu filtering has not received Plugin Hub approval.

The screenshots show the plugin alongside other RuneLite overlays. XP trackers and other unrelated interface elements are not features of PoH Prayer Helper. All eight supplied screenshots are included at full resolution in [docs/images/full](docs/images/full); the images above use focused crops for readability. The GIF was converted from the supplied screen recording.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
