# Public API / source references (verified documentation, 2026-12-21)

The shipped graphics and Kotlin adapters are original implementations. No Bump APK, source, trademarks, screenshots or artwork have been bundled. The Bump screenshots provided by the user were used only for visual analysis.

| API / source | Role | Link |
|---|---|---|
| Bump | Publicly visible interaction reference | https://get.amo.co/ja/bump |
| Bump Android screenshots | Map and social interaction reference | https://play.google.com/store/apps/details?id=co.amo.android.location |
| Compose animation | Spring, interruptible animation | https://developer.android.com/develop/ui/compose/animation/customize |
| Compose shared elements | Expand icons, profile and content | https://developer.android.com/develop/ui/compose/animation/shared-elements |
| Compose graphicsLayer | Local rendering transforms | https://developer.android.com/develop/ui/compose/graphics/draw/modifiers |
| Compose samples | Public source, Jetpack sample patterns | https://github.com/android/compose-samples |
| Jetsnack | Shared element transitions | https://github.com/android/compose-samples/blob/main/Jetsnack/app/src/main/java/com/example/jetsnack/ui/snackdetail/SnackDetail.kt |
| MapLibre | Camera flight | https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-map-libre-map/animate-camera.html |
| MapLibre | Image registration | https://maplibre.org/maplibre-native/android/api/-map-libre%20-native%20-android/org.maplibre.android.maps/-style/add-image.html |
| MapLibre Style Spec | Layer and label priority | https://maplibre.org/maplibre-style-spec/layers/ |
| Filament | GPU PBR rendering, optional | https://google.github.io/filament/ |
| Filament v1.81.1 | ModelViewer public code | https://github.com/google/filament/blob/v1.81.1/android/filament-utils-android/src/main/java/com/google/android/filament/utils/ModelViewer.kt |
| Filament license | Apache-2.0 | https://github.com/google/filament/blob/v1.81.1/LICENSE |
| Filament cmgen | Environment lighting preprocessing | https://github.com/google/filament/blob/main/BUILDING.md |
| Rive Android | Optional interactive vector engine | https://github.com/rive-app/rive-android |
| Rive license | MIT | https://github.com/rive-app/rive-android/blob/master/LICENSE |
| Lottie Android | Optional preauthored animations | https://github.com/airbnb/lottie-android |
| Khronos glTF | Model format | https://www.khronos.org/gltf/ |
| WCAG contrast | Text legibility | https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html |

The container could read upstream documentation/source via web access, but could not download the raw source files directly. Run `bash docs/fetch_upstream.sh` from the unpacked folder on a network-enabled machine to fetch the pinned public reference source and its license. This is not required for the bundled original Compose/sprite implementation. Do not treat third-party example code as part of the app until license and compatibility have been reviewed.

## Optional real-time GLB rendering

The 30 included GLBs contain real mesh geometry, PBR metallic/roughness materials, separate nodes and one 1.2 s animation track named `interact_loop`. The default Android integration uses 24-frame pre-rendered alpha atlases, not a Filament runtime, so it requires no new dependency.

For large hero/detail art only, consider Filament 1.81.1 (not automatically installed). Verify its three artifacts are compatible with the existing Gradle and Android SDK configuration, and use the same version throughout:

```kotlin
implementation("com.google.android.filament:filament-android:1.81.1")
implementation("com.google.android.filament:gltfio-android:1.81.1")
implementation("com.google.android.filament:filament-utils-android:1.81.1")
```

Use the public `ModelViewer` TextureView constructor, a nonopaque UiHelper/TextureView, transparent clear color and translucent blending. Load `layer/models/<key>.glb` through `loadModelGlb` with a direct ByteBuffer, normalize size with `transformToUnitCube()`, provide image-based lighting (IBL, no visible skybox), and play the glTF animation via the viewer's animator. `Choreographer` must render only during lifecycle-resumed visibility; stop the callback on pause/detach and let the viewer's lifecycle destroy the GL resources exactly once. Follow the versioned `ModelViewer.kt` source. Validate clear alpha composition on both themes and the GPU before enabling. If any renderer or IBL is unavailable, retain the included transparent sprite/poster fallback. Do not launch a renderer per marker or utility icon.
