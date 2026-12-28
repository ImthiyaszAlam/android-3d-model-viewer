# 3D Model Viewer

An Android app built with Kotlin, Jetpack Compose and Google Filament. It shows several 3D `.glb` models on one screen at the same time. Each model sits in its own card that can be dragged, resized, and switched into an interaction mode, where a drag rotates the model and a pinch zooms it. Part labels are read from each model's own file.

> Built as a Level 1 technical screening task for Infusory Future Tech Labs.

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

## Project structure

```
app/src/main/java/com/infusory/modelviewer/
├── MainActivity.kt
├── filament/          Native rendering only
│   ├── FilamentHost.kt       Shared engine and glTF loaders
│   ├── ModelRenderer.kt      Per-model swap chain, view, scene, camera, asset
│   ├── OrbitCamera.kt        Yaw, pitch and zoom around the model centre
│   └── Math3D.kt             Matrix helpers for label projection
├── model/             Data and state
│   ├── ModelAsset.kt         The five bundled models
│   ├── GlbLabelParser.kt     Reads extras.prop and computes node positions
│   ├── CardLayout.kt         Two-column grid slots for new cards
│   └── ModelCardState.kt     UI state for one card, including redraw tracking
├── viewmodel/
│   └── ModelViewerViewModel.kt   Owns every native resource
└── ui/                Compose only
    ├── ModelViewerScreen.kt  Scaffold, top bar, FAB and picker
    ├── ModelCard.kt          Gestures, surface, render loop and controls
    └── LabelLayer.kt         Label drawing on a Compose Canvas
```

Native objects are owned by the ViewModel, so they are freed once and survive rotation. Composables only read state and send events.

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
| [Device model] | [RAM] | [Android version] | Debug build, five models |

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

## Getting started

Requirements: Android Studio Ladybug (2024.2.1) or newer, JDK 17, and an Android device or emulator on API 24+.

1. Clone the repository.
2. Open the `ModelViewerCompose` folder in Android Studio.
3. Let Gradle sync, then press **Run**.

## Building a signed APK

1. In Android Studio, choose **Build > Generate Signed App Bundle / APK > APK**.
2. Create or select a keystore. Keep it out of the repository. `.gitignore` already excludes `*.jks` and `*.keystore`.
3. Choose the `release` build variant.

## Demo

Video walkthrough: [link once recorded]