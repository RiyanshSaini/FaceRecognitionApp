# Face Recognition Gallery 📸

An Android application that displays photos from the device gallery and automatically detects and highlights images containing human faces — built with **Kotlin, MVVM, and Clean Architecture**, using **Google ML Kit** for on-device face detection.

---

## ✨ Features

- 📱 Displays device photos in a responsive grid (RecyclerView + GridLayoutManager)
- 🧠 On-device face detection using **Google ML Kit** (async, non-blocking)
- 🏷️ Visual badge indicator on thumbnails containing detected faces
- 🔍 Filter toggle — **All Photos** / **Photos with Faces**
- 🖼️ Detail screen with **bounding boxes** drawn around detected faces
- ⚡ Local caching (Room DB) — avoids re-scanning previously processed images
- 🔐 Full runtime permission handling, including Android 14's **Limited Photo Access**
- 🚦 Loading, empty, and error states handled explicitly throughout

---

## 🏗️ Architecture — MVVM + Clean Architecture (Multi-Module)

The project is split into independent Gradle modules, enforcing a strict one-way dependency flow:

```
app  →  ui  →  domain
              ↑
data ─────────┘
```

| Module | Responsibility |
|---|---|
| **`domain`** | Pure Kotlin (no Android framework dependency). Holds business models (`GalleryImage`) and repository *contracts* (`GalleryRepository` interface). Fully unit-testable without an emulator. |
| **`data`** | Implements the domain contracts. Talks to `MediaStore` (gallery images), `ML Kit` (face detection), and `Room` (local cache). Orchestrates all three in `GalleryRepositoryImpl`. |
| **`ui`** | ViewModels, UI state (sealed classes), RecyclerView Adapter, and screen logic — Android-aware but framework-glue-free. |
| **`app`** | Composition root. Hosts `Application` class, `MainActivity`, `DetailActivity`, permission handling, and wires everything together via **Koin**. |

**Why this structure:** `domain` defines *what* the app needs (`suspend fun getGalleryImages()`); `data` defines *how* (MediaStore query → ML Kit scan → Room cache lookup). The `ViewModel` never touches `MediaStore`, `ML Kit`, or `Room` directly — it only depends on the `GalleryRepository` interface. This keeps business logic decoupled from Android/SDK specifics and easy to test or swap out.

### State Management

UI state is modeled as a single **sealed class** (`GalleryUiState`: `Loading`, `Success`, `Empty`, `Error`) exposed via `StateFlow`, rather than multiple separate `LiveData` flags. This guarantees the UI can only ever be in one state at a time — no risk of "loading" and "error" showing simultaneously.

---

## 📚 Libraries Used

| Library | Purpose |
|---|---|
| **Kotlin Coroutines & Flow** | Async work, background processing, reactive UI state |
| **Koin** | Dependency injection across all modules |
| **Google ML Kit — Face Detection** | On-device face detection (`com.google.mlkit:face-detection`) |
| **Room** | Local caching of face-detection results |
| **Glide** | Efficient image loading & thumbnail rendering in RecyclerView |
| **AndroidX ViewBinding** | Type-safe view access (no `findViewById`) |
| **Material Components** | `MaterialButtonToggleGroup` for the filter UI |
| **AndroidX Activity Result API** | Modern runtime permission handling |

---

## ⚙️ How It Works

1. **Permission check** — requests `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE` (below API 33), with full handling for rationale dialogs, permanent denial → Settings redirect, and Android 14's **partial/limited access** (`READ_MEDIA_VISUAL_USER_SELECTED`).
2. **Gallery load** — `MediaStoreDataSource` queries the device's `MediaStore.Images` content provider on `Dispatchers.IO`.
3. **Face detection** — Each image is checked against the local **Room cache** first. If not cached, it's passed to **ML Kit's Face Detector** (`Dispatchers.Default`, batched in chunks of 10 to control memory usage) and the result is cached for future launches.
4. **Display** — Results stream into the UI via `StateFlow`, rendered in a 3-column grid using `ListAdapter` + `DiffUtil` for efficient, minimal re-binding.
5. **Filter** — Toggling "With Faces" filters the already-loaded in-memory list — **no re-query, no re-scan.**
6. **Detail view** — Tapping a photo opens a full-screen view where ML Kit re-runs on the full-resolution bitmap and draws bounding boxes directly onto the image via `Canvas`.

---

## ⚠️ Known Limitations

- **Full gallery access with a very large photo library (100s–1000s of images) can be slow on first scan.** Each image requires ML Kit inference the first time it's seen; while batching (chunks of 10) prevents crashes/OOM, total scan time still scales with photo count. Subsequent launches are significantly faster since results are cached in Room.
  - **Recommendation: for the smoothest demo experience, grant "Allow limited access" and select ~10–20 photos** rather than full gallery access. This keeps the initial scan fast while still fully exercising all app features (detection, badges, filtering, bounding boxes).
- The detail screen currently re-runs face detection on the full-resolution image rather than reusing the cached thumbnail-level result, since it needs precise bounding-box coordinates. For a single tapped image this is a negligible one-off cost.
- No pagination — all images are loaded into memory at once. Fine for typical galleries; a production version would page results via `Paging 3`.
- Face detection is single-model (bundled ML Kit model, `PERFORMANCE_MODE_FAST`) — optimized for speed over precision. Some false negatives are possible on small, angled, or partially obscured faces.
- No automated tests included due to the time-boxed nature of this assignment; `domain` module is structured to be easily unit-testable if extended.

---

## 🔐 Permissions

| Permission | API Level | Purpose |
|---|---|---|
| `READ_MEDIA_IMAGES` | 33+ | Full photo library access |
| `READ_MEDIA_VISUAL_USER_SELECTED` | 34+ | Android 14 "limited access" support |
| `READ_EXTERNAL_STORAGE` | < 33 | Legacy photo access |

---

## 🚀 Setup

1. Clone the repo
2. Open in Android Studio (Giraffe or newer recommended)
3. Sync Gradle
4. Run on a device/emulator (API 24+)
5. Grant photo access when prompted — **"Allow limited access" recommended for large galleries** (see Known Limitations above)

---

## 🧩 Tech Stack Summary

**Language:** Kotlin
**Architecture:** MVVM + Clean Architecture (multi-module)
**Async:** Coroutines + Flow
**DI:** Koin
**Min SDK:** 24
