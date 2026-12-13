# Copilot instructions for F0X Android

## Project goals

- Keep the app named **F0X**. It is the native Android implementation of a privacy-focused personal assistant.
- Prioritize a working local AI engine over cosmetic work. Preserve the existing visual identity and align with the F0X web project where practical.
- Treat offline operation as a core requirement. Do not add cloud inference, telemetry, or network access without explicit approval.

## Android development

- Use the existing Kotlin, Jetpack Compose, Material 3, Gradle, and Java 17 setup. Check the project files before changing versions or adding dependencies.
- Inspect the current code and local changes before editing. Search for existing llama.cpp, JNI, and `libfoxai.so` integration before changing inference code; preserve working native inference.
- Optimize for the TCL 50 LE (T510D), Android 14, and 4 GB physical RAM. Benchmark model memory, speed, and stability on the target device rather than assuming compatibility.
- Keep phone actions narrowly scoped, use Android APIs and permissions only as needed, and require confirmation for consequential actions.
- Store private data locally and provide clear user control over saved conversations and memory.

## Changes and validation

- Make small, focused changes and complete one validated development step at a time.
- Implement functional behavior rather than placeholder responses. Handle loading and failure states explicitly.
- Add or update focused tests when behavior changes, and update directly related documentation.
- Run the relevant Gradle build or tests using the repository wrapper. Do not claim validation succeeded if the environment lacks the required Java or Android SDK.
- Never add credentials, signing keys, or other secrets to the repository.
