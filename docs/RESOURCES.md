# F0X Android resources and dependency decisions

This document records what is present, verified, selected, and still blocked. A candidate is not considered integrated or device-tested until the corresponding checks are complete.

## Existing Android build

| Component | Current project value | Source / status |
| --- | --- | --- |
| Android Gradle Plugin | 8.13.2 | `build.gradle.kts`; required plugin artifact is not cached in the current environment |
| Gradle | 8.13 | `gradle/wrapper/gradle-wrapper.properties` |
| Kotlin | 2.2.20 | `build.gradle.kts` |
| Android compile SDK | 36 | `app/build.gradle.kts`; SDK Platform 36 is not installed locally |
| Android target SDK | 35 | `app/build.gradle.kts` |
| Java bytecode target | 17 | `app/build.gradle.kts` |
| Compose BOM | 2025.10.00 | `app/build.gradle.kts` |

These versions are preserved. Do not downgrade them to work around an unavailable artifact source.

## Native inference candidate

| Component | Verified information | Decision |
| --- | --- | --- |
| llama.cpp | Official source: [ggml-org/llama.cpp](https://github.com/ggml-org/llama.cpp). MIT license. The inspected upstream revision is `5e2a182d83913362371493031fe8f3a0c3aa1d82`; it includes `examples/llama.android` with a JNI/CMake integration. | Preferred inference engine. The upstream Android example uses CMake 3.31.6, NDK 29.0.13113456, and supports `arm64-v8a` and `x86_64`. It is reference material, not yet integrated or validated in F0X. |
| Native ABI | No connected device or `adb` is available in this environment. | Build `arm64-v8a` as the initial phone target, but do not claim TCL compatibility until the device ABI and an on-device run are verified. |

## Offline voice candidate

| Component | Verified information | Decision |
| --- | --- | --- |
| sherpa-onnx | Official source: [k2-fsa/sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx). The repository identifies Apache-2.0 licensing and documents offline Android speech recognition and synthesis. It includes Android Kotlin examples and an Android AAR build. | Preferred candidate for offline ASR and TTS. Exact AAR version, model choices, model licenses, sizes, and checksums must be pinned before integration. No voice feature is currently implemented. |

Android platform `TextToSpeech` remains a possible lightweight fallback, but an installed voice must be checked for `Voice.isNetworkConnectionRequired` before F0X reports that speech works offline.

## Language model

| Candidate | Verification status |
| --- | --- |
| Qwen2.5-1.5B-Instruct, GGUF Q4_K_M | Not selected yet. The model host could not be resolved from the development environment, so the exact repository, file, license, byte size, and SHA-256 could not be independently verified. Do not ship a guessed URL or checksum. |
| Smaller fallback | Not selected. It requires the same source, license, checksum, and memory validation. |

Model download metadata must be pinned in the app only after these facts are verified. Runtime compatibility and memory/speed claims require testing on the TCL 50 LE.

## Secondary device: Amazon Fire HD 8 (9th generation)

Compatibility is not verified. The exact Fire OS build/API level, CPU ABI, physical RAM, storage, GPU behavior, offline speech availability, and Google Play services status have not been confirmed from the tablet or an accessible authoritative source. Official Amazon documentation lookup was blocked by DNS resolution in this environment.

The app currently declares `minSdk = 26`, so an OS below API 26 is unsupported. Keep the existing minimum until the actual Fire OS level and the minimum requirements of every AndroidX/native dependency are verified. The current Android app has no Google Play services dependency.

## GitHub Actions

The Android workflow uses standard GitHub-hosted `ubuntu-latest` runners, Java 17, Android SDK Platform 36, Build Tools 36.0.0, CMake 3.31.6, and NDK 29.0.13113456. Third-party actions are pinned to verified release commit SHAs in `.github/workflows/android.yml`; the workflow requests only `contents: read`.

GitHub Actions run `49171027253` successfully set up Java 17 and the official Android SDK components, then ran `test lint assembleDebug` and uploaded a debug APK artifact for commit `ec56eb4`. Newer conversation-history changes must be revalidated in a subsequent run.

## Current environment blockers

- The current environment has no Android SDK, SDK Manager, NDK, CMake, or cached Android Gradle Plugin 8.13.2.
- The Google Maven host is unavailable from this environment; the Android build cannot resolve AGP here.
- GitHub Actions can provide the official SDK/toolchain, subject to the repository's workflow permissions and a successful runner execution.
