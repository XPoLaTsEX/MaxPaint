# PLAN.md - Max Paint (kids paint app, Android, Java only)

## Decisions
- Name: Max Paint. Languages: Greek + English.
- Android only, Google Play, aiming for Designed for Families.
- Offline: no INTERNET permission, no ads, no tracking.
- Parent gate: PIN (set on first launch).
- Screen pinning (lock task) requested on first launch.
- Tools (Windows Paint style, kid-friendly): pencil, brush, marker, spray, fill bucket, eraser, stamped shapes (circle, square, triangle, star). 8 most common colors. Undo, eraser, clear all (clear all only in parent menu).
- Sounds: paint sound and erase sound. Mute behind PIN.
- Gallery: save drawings in app-private storage.
- Stickers: drawn in Java, placed once (no move/resize/delete; undo removes). Flood fill inside outlines.
- Modes: Free paint (white), Sticker mode (animals), Family mode (people, house, garden, mountains on sky + grass background).
- Build: command-line Gradle. Test device: Xiaomi tablet. minSdk 24, targetSdk 36.
- Phase budget: ~160k tokens each, minimal chatter.

## Detailed decisions (grilling session 2026-12-20)
- Toolchain: Android cmdline SDK in ~/Android/Sdk + Gradle wrapper (Claude installs). Package com.polatse.maxpaint. minSdk 24, targetSdk 36.
- Test device: Xiaomi tablet, latest HyperOS (needs USB debugging + Install via USB + USB debugging (Security settings)).
- Kiosk: screen pinning only (no device owner). Auto-pin on launch, ON by default, toggle in parent menu. First-launch help points to enabling app pinning.
- Kiosk (2026-12-20, tested on tablet): the system unpin gesture can't be blocked without device owner. It is guarded by "lock screen before unpinning", and auto-pin re-pins on resume after unlock. Device owner was rejected: it needs all 8 accounts removed from the family tablet.
- Parent gate: 4-digit PIN on big 0-9 keypad. Backup: multiplication question (e.g. 7x8) on same keypad -> lets parent set new PIN.
- Gate entry: faint lock icon top-right, hold 3s with progress ring. That zone never draws.
- Parent menu (big icons): exit, mute, auto-pin toggle, change PIN, clear all, gallery delete/star. Clear all lives ONLY here.
- Language: follow system locale (en/el), no toggle.
- Canvas: square bitmap sized to longest screen side; rotation shows a different region, nothing lost.
- Multi-touch: every finger (up to 5) draws its own stroke; simultaneous strokes = one undo step.
- Undo: action replay (strokes, fills, stamps, stickers). Max 30 steps, checkpoint bitmap every 10 actions.
- Toolbar: colors strip + tools strip (side columns in landscape, top/bottom rows in portrait). No size buttons; each tool has fixed size. Home button in tool strip; gallery reached from home screen.
- Shapes: circle, square, triangle, star. Tap to stamp fixed size centered on finger, thick outline in current color.
- Sounds: generated in Java at startup: paint hiss, eraser squeak, "pop" for fill/stamp/sticker. One mute flag.
- Save: auto-save on clear, mode change, going to background. Skip blank canvases. Keep newest 60; starred never auto-deleted.
- Saved drawing = paint-layer PNG + mode tag + composite thumbnail. Reopening restores its mode + background.
- Launch: home screen (Free, Sticker, Family + big gallery button). Each mode reopens its own last drawing.
- Gallery: child can browse and reopen; delete/star behind PIN.
- Gallery (2026-12-20, Phase 6): home button opens the gallery until Phase 7. Child has a "new drawing" toolbar button: saves to gallery, then blank page. Reopened drawings save as a new entry on change. Parent star/delete via parent menu gallery button.
- Layers (Sticker/Family): background layer separate; paint+stickers share one layer. Eraser reveals background (can erase stickers). Fill reads composite, writes paint layer.
- Layers (changed 2026-12-20, Phase 10): ONE paint bitmap. Family background (sky gradient, hills, grass, fixed yellow sun top-left) is painted into it as the start page. Eraser paints the background back. Bucket does nothing on pixels that still show the background. Family PNGs save background pixels as transparent; reopening draws the current background under them.
- Stickers (changed 2026-12-20 after tablet test): one tap places one copy, then the tool goes back to brush. Stickers are uncoloured (white inside, black outline) for the child to colour. Fixed after placement. Proportional sizes (mountains big, adults taller than kids). User will send their own sketches to replace the Java drawings.
- Animal stickers: horse, dog, cat, cow, pig, duck, fish, bird.
- Colouring mode (2026-12-20): 5th home button. Child picks an animal from a big grid; it fills the page as an outline (same Java drawings as the stickers). Undo stops at the outline. New-drawing button shows the picker again. Eraser can erase the outline (paint layer only).
- Family stickers (Phase 10): mom, dad, brother, sister, house, tree, mountains, cloud, flower. Family mode shows only these. Sun is part of the background, not a sticker. People follow the user's reference style: round-cornered heads, big round eyes with pupils, hair, arms at the sides; thinner outline than animals.
- Family depth (Phase 11): back to front clouds, mountains, house, tree, people + flowers. A sticker placed later is cut out where nearer stickers stand; same depth = placing order. Clouds snap up into the sky (above the hills). Placed family stickers are saved per drawing (id.front).
- Sticker repeat (Phase 11): hold a sticker button 2 s (orange ring) to keep it; every tap places a copy until a tool or another sticker is picked.
- Cars mode (Phase 12, 2026-12-21): 6th home button, shown only when car pages exist. Pages are the user's own downloaded car drawings, cut one car per PNG by tools/make_cars.py into the git-ignored app/src/main/assets/cars/. The public GitHub repo and APK never contain them (copyright); without them the button hides. Fixed sky + road page; the car sits on the road. Every tool (pencil, brush, marker, spray, eraser, shapes) is clipped to the car region where the touch started; the bucket fills that whole region; touches on the sky, road or a line do nothing. Zoom with big + and - buttons (1x to 4x) and a hand tool to drag; no pinch, so multi-finger drawing stays. Tool sizes stay the same on screen, so zoomed strokes are finer. Saved drawings keep the car name and place (id.car).
- Car paint areas (2026-12-21): smaller regions, so strokes stop at inner lines (hood, door, decals) even where a line has a small gap. tools/make_cars.py closes gaps up to ~20 px, merges cuts no line backs (tyre necks) and writes a region map per page to the git-ignored assets/carmaps/; CarPage reads it and falls back to runtime labelling without it. Line art stays under the paint; portrait layout and car_02 crop unchanged.
- Car paint inside switch (2026-12-21): parent menu button, on by default. Off: pens, spray, shapes and stickers go anywhere on the car page (older kids stay inside the lines themselves); bucket and eraser still keep to one car part. Region boxes are padded and rounded to whole pixels, so no thin straight paint lines are left at box edges.
- Release: privacy policy ("no data collected") on GitHub Pages from docs/index.html: https://xpolatsex.github.io/MaxPaint/ (English + Greek, 2026-12-21). App icon: user-provided artwork (foreground 432x432 PNG, safe zone central 264x264, or SVG; background color/PNG; 512x512 Play PNG). Placeholder icon until Phase 11.

## Phases
0. Setup: Gradle project, package, manifest (no INTERNET), en/el strings, empty MainActivity, build passes.
1. Free canvas: white full-screen DrawView, finger drawing with Bitmap backing, multi-touch safe, round brush.
2. Colors and tools: 8 large color buttons, tool bar (pencil, brush, marker, spray, eraser), fixed size per tool, home button.
3. Undo, clear, shapes, fill bucket: undo by action replay (30 steps, checkpoint every 10), clear all (placeholder PIN gate stub), stamp circle/square/triangle/star, flood fill.
4. Sounds: SoundPool paint, erase, pop sounds generated in Java, throttled; mute flag.
5. Kiosk and PIN gate: immersive sticky mode, startLockTask on first launch with setup help screen, block back button, PIN set/enter screen, parent exit, hold-corner 3s to open gate.
6. Gallery: save current drawing to private storage, thumbnail grid (big), open/delete behind PIN.
7. Home screen and modes: big icon buttons for Free, Sticker, Family modes. Mode switching.
8. Sticker mode: Sticker interface + Java-drawn horse, dog, cat, etc.; picker strip; tap to place once at touch point.
9. Paint inside stickers: flood fill limited by outline (stickers drawn with black outline; fill respects outline pixels).
10. Family mode: sky + grass background, stickers for mom, dad, brother, sister, house, tree, mountains, sun; reuse sticker system.
11. Polish and release: app icon, tablet layouts, edge cases (rotation, low memory), signed release AAB, Play listing notes, Families policy checklist (target audience, privacy policy, no ads SDK, data safety = no data collected).

12. Cars mode: car picker, sky + road page, region-clipped tools, zoom buttons + hand tool, gallery reopen.

## Phase prompt template
Read CLAUDE.md and PLAN.md. Do ONLY Phase N: <title>. Minimal talk. Build with ./gradlew assembleDebug. End with <=5 bullets: changes + how to test.
