# CleaarQuote — on-device object detection (Android)

This project is a small native Android app built for a coding exercise. Users pick an image from the system photo picker or capture one with the camera. The app runs **object detection** locally, then shows a thumbnail of the original image and a second image with **bounding boxes**, **class labels**, and **confidence as a percentage** for each detection.

## How to build and run

Requirements: Android Studio Otter / recent AGP, JDK 17+, Android SDK with API 36 (or adjust `compileSdk` in `app/build.gradle.kts` if your SDK lags).

1. Clone the repository.
2. Open the project in Android Studio (Gradle sync will download dependencies and the Gradle distribution on first run).
3. Run on an emulator or device: **Run ▸ Run 'app'** (or `./gradlew :app:installDebug` with a connected device / running emulator).

No API keys, Firebase projects, or manual model downloads are required. The EfficientDet Lite0 TensorFlow Lite model is committed under `app/src/main/assets/efficientdet-lite0.tflite` (about 14 MB) so CI and reviewers get a reproducible build.

## Object detection API choice

The app uses **Google MediaPipe Tasks Vision** (`com.google.mediapipe:tasks-vision`) with the **EfficientDet Lite0** object detector shipped in MediaPipe’s public model zoo. This is the same family of API Google documents for on-device vision tasks (see the [MediaPipe object detection Android sample](https://github.com/google-ai-edge/mediapipe-samples/tree/main/examples/object_detection/android)).

### Trade-offs (why this instead of a hosted REST API or raw TFLite only)

| Approach | Why we chose / did not choose it |
|----------|----------------------------------|
| **MediaPipe Tasks + bundled TFLite** | Single Gradle dependency, stable JNI surface, metadata-aware models, and **no secrets** in the repo. Meets the “clone, build, run on emulator with zero manual steps” bar. |
| **Hosted cloud API** | Typically needs API keys, billing, or extra Gradle tasks to inject secrets—easy to fail the zero-manual requirement and weaker for privacy on real photos. |
| **TensorFlow Lite interpreter only** | Maximum control, but you own preprocessing, output tensor parsing, NMS, label files, and GPU delegate quirks. MediaPipe wraps that with a smaller, review-friendly surface. |

Detections run on a **worker thread** (`Dispatchers.Default` / `IO`); the UI thread only observes `StateFlow` state.

## Architecture (high level)

- **`MainActivity`** wires the photo picker, camera capture (`FileProvider` + `TakePicture`), and runtime camera permission.
- **`DetectionViewModel`** owns detector lifecycle (`close` in `onCleared`), decodes the `Uri` with EXIF-aware orientation (`BitmapLoader`), runs inference, and exposes a small `DetectionUiState` sealed hierarchy.
- **`DetectionOverlayRenderer`** draws a new bitmap: stroked rectangles plus label chips (`Label 85%` style) with deterministic per-class colors from a hash of the label.
- **UI** is Jetpack Compose (Material 3). Home vs. results is a simple state switch (no navigation graph) to keep the flow obvious in review.

## Permissions

- **Camera** — requested only when the user taps “Take photo”. Library picks use the system **Photo Picker** where available (no broad storage permission on modern Android).

## Limitations / honesty for reviewers

- The model is **COCO-style**; labels and scores depend on what EfficientDet returns. Very small or occluded objects may be missed; thresholds are tuned for a balance of recall vs. clutter (`scoreThreshold` in `MediaPipeObjectDetector`).
- Large images are downsampled before decode (`BitmapLoader`) to reduce memory spikes on real devices; the annotated output uses the same working resolution as inference.

## License

App code in this repository is written for the exercise. MediaPipe and the bundled model follow their respective upstream licenses (Apache 2.0 for MediaPipe components used here).
