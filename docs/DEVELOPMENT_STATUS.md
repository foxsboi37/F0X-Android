# F0X development status

This report distinguishes source changes from behavior that has actually been run.

## Implemented in the current branch

- Replaced the scripted chat response with a truthful conversation surface. Typed messages stay in app memory for the current process only; no AI response is fabricated.
- Added a reusable vector-drawn fox component with independently drawn ears, eyes, brows, muzzle, and mouth.
- Added explicit character expressions: idle, listening, thinking, speaking, happy, laughing, curious, confused, concerned, serious, excited, resting, attention, and error.
- Added idle breathing, blinking, ear movement, listening ear lift, and state-driven gaze/brow changes. Idle animation is suppressed when Android animator animations are disabled.
- Added a mouth input API for a future TTS integration: viseme-style mouth poses and normalized audio amplitude. The mouth stays closed outside speaking/laughing states.
- Added navigation surfaces for conversations, model management, voice, memory, knowledge, research, skills, self-development, backup, personality, phone integrations, permissions, background activity, privacy, and about.
- Unavailable features are identified as unavailable. Microphone and speech-output controls are disabled; the app has no model, TTS, ASR, persistence, network, or Android phone-action integration yet.
- Added focused unit tests for mouth-state gating, viseme input, amplitude input, and clamping.

## Validation performed

- `actionlint` 1.7.12 was downloaded from the official `rhysd/actionlint` GitHub release and its SHA-256 was checked against that release's checksum file.
- `actionlint .github/workflows/android.yml` passes.
- `git diff --check` passes.
- The Android Gradle build was attempted with JDK 17 but stops while resolving Android Gradle Plugin 8.13.2 from Google Maven. Kotlin compilation and the added unit tests therefore have not run.
- GitHub Actions run `49169648309` ended as `action_required` without starting jobs. The workflow-run approval endpoint is not applicable to this event. No hosted APK build has been verified.

## Not yet implemented or verified

- No llama.cpp/JNI inference, verified model metadata/download/install, or model initialization.
- No offline speech recognition, TTS playback, audio-amplitude feed, phoneme timing, or lip-sync integration.
- No persistent conversation, user-controlled memory, personality configuration, knowledge store, backup/restore, phone tools, or background work.
- No emulator or physical-device validation, including TCL 50 LE rendering, performance, memory use, or reduced-motion behavior.
- No APK artifact has been produced.
