# Sparks library and suite suggestions

Priorities after the current editor and playback features:

1. **Actual emitted light:** a validated backend on both versions, source cleanup, quality limits and explicit renderer/shader compatibility. Bright sprites alone do not satisfy this.
2. **Multiplayer lifecycle:** seeded simulation, authoritative instance catalog, start times, late joins, tracking-range transitions, dimension changes and reload recovery.
3. **Entity attachment API:** position/rotation offsets, moving and bone anchors, effect handles, immediate versus graceful stop, and declared overrides.
4. **Animation authoring:** keyframe tracks, easing, color/alpha/size curves, burst events, sub-emitters and reusable animation modules.
5. **Sprite asset workflow:** safe custom PNG import, sprite-sheet/frame animation, atlas integration, missing-asset diagnostics and managed user-asset deletion distinct from built-in resources.
6. **Project library:** named layers, folders/tags, thumbnail previews, favorites, reusable palettes and layer templates, autosave and crash recovery.
7. **Export pipeline:** complete data/resource-pack bundles, dependency collection, round-trip import, schema migrations and actionable nested-field validation errors.
8. **Particle extension contracts:** documented Java builders, provider capabilities for tint/lifetime/collision/light, stable versioned API and a separate consuming-mod example.
9. **Rendering parity:** an optional real world/scene preview for lighting, collision and third-party providers, alongside the deterministic scrub-friendly projection.
10. **Performance tools:** live particle/light counts, frame-time profiling, per-effect budgets, distance-based quality and fair scheduling before adding expensive render features.
11. **Suite polish:** keyboard shortcuts, multi-select layers, rename/reorder/group, transform gizmos, color picker/gradient editor, responsive layouts and accessibility narration.

Each item needs acceptance evidence on both Minecraft targets. Server command smoke tests do not establish two-client playback or visual correctness.
