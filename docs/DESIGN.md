# Sparks design report

Proposed product design, 2 December 2026. The workspace is a bootstrap; the editor, loader, playback API and lighting are future implementation work.

## Editor experience

Open the in-game editor, create an effect or select an existing one, choose a shape preset, add one or more particle layers, adjust appearance and movement, preview, and export. An effect combines emitters; a particle definition describes individual appearance and behavior. A ring can contain sparks, drifting embers and a halo with independent densities and lifetimes.

```text
Sparks | New  Open  Save  Undo  Redo                    Validate  Export
+------------------+----------------------------+-------------------------+
| Effects / Search |                            | Selected layer          |
| Presets          |    Live 3D world preview    | Shape / Emission        |
|                  |    orbit / pan / zoom      | Particles / Appearance  |
| Layers           |    grid / dark test room   | Motion / Lifetime       |
| [x] Spark ring   |                            | Animation / Lighting    |
| [x] Ember drift  | Play  Pause  Restart  Loop  | contextual controls     |
| + Add / Duplicate+----------------------------+-------------------------+
|                  | Timeline / keyframes / curves / gradients           |
+------------------+------------------------------------------------------+
| time | estimated particles | active lights | warnings | unsaved changes |
+-------------------------------------------------------------------------+
```

Selecting an effect opens a working copy. Built-in and other-mod effects use Save As. Local projects are editable, searchable and duplicable. A Particle tab edits sprite appearance and behavior; the Effect tab arranges layers. Start with Minecraft widgets and a world preview. A separate isolated preview scene can follow.

## Controls

| Area | Options |
| --- | --- |
| Shape presets | Point, ring, disc, blade/slash arc, line/beam, sphere/burst, cone, helix, orbit, trail; radius, thickness, sweep angle, orientation, offsets, scale |
| Particle selection | Multiple registered IDs or Sparks particle definitions; independent layers or weighted mixtures, with an explicit mixing mode |
| Density | Particles/second, burst count, points per shape, particles per block for trails; separate controls with units |
| Motion / float | Initial velocity/spread, gravity, upward buoyancy, drag, drift/noise, orbit, local/world coordinates, entity following |
| Despawn | Lifetime range, effect duration, looping, fade-out, collision action, stop spawning versus kill existing particles |
| Appearance | RGB/hex color, lifetime gradients, opacity, size curves, roll, aspect ratio, billboarding/fixed orientation, blending |
| Animation | Delay, bursts, loops, keyframes, easing, sprite frame order/duration, rotation, expansion, seeded variation |
| Lighting | Full-bright sprite, soft halo, and separate emitted-light enable, intensity, radius, falloff and lifetime curve |
| Workflow | Undo/redo, duplicate, solo/mute, numeric input, tooltips, live validation, save/load, preset reset |

A blade preset samples a swept arc or ribbon with length, thickness, sweep angle and timing. Show estimated particle and light costs while editing. Presets are copied into projects so updates do not silently change existing effects.

## Real emitted light

The supplied Aura example uses maximum lightmap values and overlapping quads. Those make particles bright and create halos; they do not illuminate nearby blocks. Sparks must expose those separately from emitted light.

Build a client lighting service with version-specific rendering adapters. A moving particle or emitter registers a source and nearby world surfaces must visibly brighten in darkness. Do not place temporary light blocks or mutate the server world. White illumination is the minimum; only expose colored world illumination if the renderer supports it.

This is the largest rendering uncertainty. Inspect the exact rendering hooks and prototype world-surface lighting on both versions before committing to the lighting UI. Choose an original integration or a compatible, license-reviewed dependency; Photon is excluded. Test rendering optimizers and shader packs explicitly. If a backend does not work, report an incomplete requirement rather than substituting full-bright quads.

Use configurable light budgets, distance culling, stable source selection and optional per-emitter grouping. Clean up on death, stop, unload and reload. Show intended settings and effective budgeted quality separately.

## Export and integration

Proposed schema version: 1. Store effects at `data/<namespace>/sparks/effects/<path>.json`, addressed as `<namespace>:<path>`. Custom particle appearance definitions live under `assets/<namespace>/sparks/particles/`; PNGs under `assets/<namespace>/textures/particle/`. Registered Minecraft particle sprite lists still use `assets/<namespace>/particles/`. The example in this folder is a proposed contract, not an implemented loader or finalized schema.

Offer Effect JSON and Pack Bundle exports. Bundles contain pack metadata, effects, particle definitions, sprite lists, textures and attribution. JSON-only export lists external dependencies. Other mods may bundle the same paths in their JARs. A server data pack alone cannot supply client textures; provide a matching resource pack when needed. Local projects and exports live in `sparks/projects` and `sparks/exports` under the game directory.

Load and validate authoritative definitions on server data reload. Bound file size/depth, counts, durations, numeric values, resource identifiers and schema versions. Reject non-finite values and unsupported fields with file/JSON-path errors. Publish a new immutable catalog after validation and report invalid entries without a server crash. Synchronize bounded validated definitions and hashes before playback, including joins and reloads. Textures remain resource-pack assets.

Proposed API, not yet implemented:

```java
EffectHandle handle = SparksEffects.play(level, effectId, position, options);
handle.stop(StopMode.FINISH_PARTICLES);
```

Also support entity attachment with offsets, declared parameter overrides and immediate stop. Keep local preview distinct from server-triggered playback. Send effect/catalog ID, hash, instance ID, seed, anchor, start time and bounded parameters; clients simulate locally. Handle tracking changes, late joins, dimension changes, removals, stops and missing resources. Avoid a packet per particle.

A generic registered Sparks particle with validated options powers data-authored sprites without registering a new Minecraft particle type for each JSON. Arbitrary third-party providers remain usable but their internal behavior cannot universally be overridden. Disable unsupported color/lifetime/size/lighting controls with an explanation and provide capability adapters.

## Applying the Aura example

Treat the pasted code as behavior guidance independent of gameplay: ember palettes become color ranges and layers; friction, gravity, lifetime, size, aspect ratio and fading become data; rings, orbits, beams and sphere bursts become emitter geometry and animation. Do not import Aura abilities, configuration or networking.

Verify sprite animation against actual particle atlas behavior. Explicit frame textures selected by particle age are the starting point; do not assume PNG `.mcmeta` alone provides age-based sequencing. No pasted code or textures were imported into the bootstrap.

## Delivery order

1. Workspace: pinned wrapper, shared Java 21 core, Java 21/25 adapters, two mod JARs and launch tasks.
2. Lighting feasibility: moving sources brighten nearby surfaces on both versions, with cleanup and measured budget cost.
3. Complete slice: load a ring JSON, play by command/API, edit density/color/lifetime, export, reload and replay the exact export.
4. Authoring: particle editor, layers, remaining presets, curves, gradients, timeline, undo/redo and bundles.
5. Integration: synchronization, attachments, consuming-mod example, reload/error handling, budgets and compatibility checks.

Required evidence: both builds; schema round-trip and malformed-data checks; dedicated-server classloading; two-client playback and late joining; visual checks of the editor, animation, lighting and cleanup. Compilation is not an in-game pass.

## References

Photon is excluded from implementation and dependencies. Magic Particles Lib and ParticleDrawing remain research references. Any future copied/adapted material requires exact upstream commit/file provenance, applicable license notices and README credits.
