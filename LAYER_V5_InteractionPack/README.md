# LAYER V5 Interaction Pack

This is a handoff, not an APK, not a production deployment. The original LAYER_DesignPack remains untouched.

## Google AI Studio
Use AI_STUDIO_PROMPT_JA.md as the next message. Fetch this exact branch/path, read AI_STUDIO_PROMPT.md and all other files. Merge the reference Kotlin files into the existing Android project; wire them to actual state and verify. The detailed English spec is the acceptance contract. Do not replace the app with a demo, overwrite auth, or copy private config into this public repository.

## Files
- AI_STUDIO_PROMPT.md — source audit, implementation design and test gates
- AI_STUDIO_PROMPT_JA.md — Japanese handoff
- design-tokens.json — visual and motion targets
- android_overlay/.../Layer5Motion.kt — reference transitions, poster alpha normalization, bounded Canvas burst (uses original V4 assets, not a network sender)
- android_overlay/.../LabelAsset.kt — opt-in Japanese artwork with native fallback
- labels/ — 9 original SVG text sources and manifest
- tools/build_labels.py — optional deterministic local PNG generation from SVG using Inkscape (requires installed, appropriately licensed Japanese font), source/output hashes

## Limits
The overlay code has not been compiled against the real Android SDK here. It does not modify the existing repository/backend or send any message by itself; the true bilateral delivery, shared transitions, trusted validation, lifecycle-safe event wiring, user verification and Firestore migrations need integration and tests in the actual project. SVG sources need export before the Android resource is usable. The public repo must contain no credentials or personal user data.
