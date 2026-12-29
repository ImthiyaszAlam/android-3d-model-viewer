# 3D Model Viewer

An Android app built with Kotlin, Jetpack Compose and Google Filament. It shows several 3D `.glb` models on one screen at the same time. Each model sits in its own card that can be dragged, resized, and switched into an interaction mode, where a drag rotates the model and a pinch zooms it. Part labels are read from each model's own file.


## Features

- Single activity with no fragments or second screen
- Five bundled `.glb` models, added from a picker
- Several models on screen at once, placed in a two-column grid so they don't cover each other
- Closed slots are reused, so a new model fills the first free space
- **Normal mode:** one-finger drag moves a card, pinch resizes it, and the 3D content scales with it
- **Interaction mode:** one-finger drag rotates the model, pinch zooms it, and the card stays still
- Modes never mix: a gesture does one thing depending on the mode
- Cards are always kept fully on screen, including after resize and rotation
- Only the model area responds to drag and pinch, so the control chips never move a card
- Part labels from `extras.prop`, drawn with leader lines and projected every frame so they stay attached to their parts
- Labels are hidden on load and toggled per model
- Close frees the model's GPU and memory resources

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose with Material 3 |
| 3D rendering | Google Filament 1.56 (`filament-android`, `gltfio-android`) |
| State | ViewModel with Compose state |
| Min SDK | 24 (Android 7.0) |


## Performance decisions

- **Redraw only when the picture changes.** Each card tracks whether its model needs rendering. Moving a card doesn't change the model, so it costs no 3D work. Rotating, zooming, resizing, and recreating the surface all trigger a redraw.
- **One shared engine.** A single `Engine`, `AssetLoader`, and `ResourceLoader` serve every model, so GPU state and shader caches are shared.
- **Cheap render path.** Anti-aliasing and post-processing are off, which are the largest GPU costs on weak devices.
- **Capped frame rate.** Each card renders at most 30 times per second.
- **Background file loading.** `.glb` files are read and their labels parsed on `Dispatchers.IO`.
- **Labels redraw without recomposing.** A frame counter is read only in the draw phase, so each rendered frame redraws the label canvas and nothing else.
- **Resources freed once.** Removing a card or clearing the ViewModel is the only path that destroys Filament objects.

## Performance results

Measured with Android Studio's Profiler, using Capture System Activities (System Trace) on a debug build. Five models were loaded in every drag and rotate test.

### Before and after the redraw change

| Test | Worst frame (target 16.6 ms) | Result |
|---|---|---|
| Drag, before the change | 250 to 330 ms | Visible stutter, many janky frames |
| Drag, after the change | No janky frames during the drag | Smooth |
| Rotate and zoom, after the change | 46 ms | Mostly on time, some frames slightly over budget |
| Idle, after the change | No janky frames after loading | Smooth |

### Other observations

- **Loading:** a small number of janky frames appear while the five models load. This is a one-time cost, not an ongoing stall.
- **Rotate and zoom:** most frames are within budget. Rotating is the heaviest interaction, because it redraws the model on every frame.

### Test device

| Device | RAM | Android version | Notes |
|---|---|---|---|
| Galaxy F06 5G | 6 GB | 17 | Debug build, five models |
## Trade-offs

- Each card has its own `SurfaceView`. This keeps cards independent and simple to move and resize, at the cost of one surface per model.
- Each card still runs its own render loop. Redraws are skipped when nothing changed, which kept drag smooth without a larger refactor.
- The Filament asset is created on the main thread, so the largest model can cause a brief pause when added.
- Label placement uses a fixed fan-out rather than collision avoidance, so dense models can have overlapping labels.

## Known limitations

- Rotate and zoom redraw the model every frame, so they are the most expensive interactions. Rendering at a lower resolution during a gesture would reduce this.
- The orbit camera is clamped at about ±83° pitch, so the model can't be viewed exactly from above or below.
- Labels assume the model's root node has no transform. All five bundled files meet this.
- Testing was done on one device. Results on a 2 to 3 GB phone may differ.

## What I would improve with more time

- **Lower-resolution rendering during gestures:** render at reduced resolution while rotating or zooming, then restore full resolution when the gesture ends.
- **Label collision avoidance:** adjust label positions so dense models don't produce overlapping labels.
- **Faster model loading:** reduce the main-thread cost of creating the Filament asset to remove the loading jank.
- **Testing on low-end hardware:** measure on 2–3 GB devices and tune the frame cap and render scale from those results.
- **Automated tests:** add unit tests for the mode and gesture logic, and instrumentation tests for model add and close.

## Demo

**Video walkthrough:** [App demo](https://www.loom.com/share/e798b54773f343aca8674064719c5336) · [Code walkthrough](https://www.loom.com/share/df3f140b82bc44a79572e609c421f982)