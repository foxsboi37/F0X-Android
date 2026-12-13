# F0X development status

This report distinguishes source changes from behavior that has actually been run.

## Implemented in the current branch

- Replaced the scripted chat response with a truthful conversation surface. Typed messages stay in app memory for the current process only; no AI response is fabricated.
- Added a reusable vector-drawn fox component with independently drawn ears, eyes, brows, muzzle, and mouth.
- Added explicit character expressions: idle, listening, thinking, speaking, happy, laughing, curious, confused, concerned, serious, excited, resting, attention, and error.
- Added idle breathing, blinking, ear movement, listening ear lift, and state-driven gaze/brow changes. Idle animation is suppressed when Android animator animations are disabled.
- Added a mouth input API for a future TTS integration: viseme-style mouth poses and normalized audio amplitude. The mouth stays closed outside speaking/laughing states.
- Added navigation surfaces for conversations, model management, voice, memory, knowledge, research, skills, self-development, backup, personality, phone integrations, permissions, background activity, privacy, and about.
- Added private SQLite conversation storage, enabled by default with a user-controlled setting, asynchronous database access, a 500-message in-memory display limit, and confirmed clear-history behavior. This is conversation history, not long-term memory.
- Unavailable features are identified as unavailable. Microphone and speech-output controls are disabled; the app has no model, TTS, ASR, long-term memory, network, or Android phone-action integration yet.
- Added focused unit tests for mouth-state gating, viseme input, amplitude input, and clamping.

## Validation performed

- `actionlint` 1.7.12 was downloaded from the official `rhysd/actionlint` GitHub release and its SHA-256 was checked against that release's checksum file.
- `actionlint .github/workflows/android.yml` passes.
- `git diff --check` passes.
- A local Android Gradle build with JDK 17 stops while resolving Android Gradle Plugin 8.13.2 from Google Maven.
- GitHub Actions run `49171027253` succeeded for commit `ec56eb4`, running `test`, `lint`, and `assembleDebug`, and uploaded the `f0x-debug-apk` artifact.
- The latest SQLite conversation-history changes have not yet been built or tested by CI.
- Push-triggered runs ended `action_required` without starting jobs; manually dispatched workflow runs execute successfully.

## Not yet implemented or verified

- No llama.cpp/JNI inference, verified model metadata/download/install, or model initialization.
- No offline speech recognition, TTS playback, audio-amplitude feed, phoneme timing, or lip-sync integration.
- No long-term user-approved memory, personality configuration, knowledge store, backup/restore, phone tools, permission onboarding, or background work. SQLite conversation-history changes are implemented but await CI validation.
- No emulator or physical-device validation, including TCL 50 LE rendering, performance, memory use, or reduced-motion behavior.
- A debug APK was produced and uploaded for commit `6be7ad1`; it has not been installed or tested on either device.

## Fire HD 8 (9th generation) compatibility

- Compatibility is not established. The exact Fire OS build, Android API level, ABI, available RAM/storage, graphics behavior, speech APIs, and Google Play services status have not been verified from the tablet or an accessible authoritative source.
- The project currently declares `minSdk = 26`; devices below API 26 cannot install this build. Do not lower this requirement until the tablet's actual platform and all dependencies are checked.
- The app currently has no Google Play services dependency. No claim is made about device-side speech engines or sideload installation behavior.
- Requests to official Amazon developer documentation could not be resolved from this environment, and no Fire tablet is connected for direct inspection.
