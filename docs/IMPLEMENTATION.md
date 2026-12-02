# Current implementation

The editor has since been redesigned; see [current editor usage and checks](EDITOR.md). The remaining implementation notes below describe the earlier runtime slice and its outstanding requirements.

## Try it

Launch the appropriate development client using the workspace instructions. Join a world and run `/sparks_editor`. The editor is client-only; authoring does not require server command permissions. The server playback command requires game-master permissions.

- Preset buttons create ring, blade arc, sphere, beam, cone, helix, disc, orbit and trail starting points.
- Edit particle ID, radius, shape sample count, emission rate, lifetime, size, gravity, buoyancy, drag, spin and two endpoint colors. Hover numeric fields for their labels. Click Apply layer to validate and restart the world preview.
- Add layer duplicates the first layer. Next layer switches the inspector. Layer definitions can also be edited through JSON.
- Preview emits ahead of your player, in the actual world. The editor does not pause simulation. Stop ends preview emission; already emitted particles expire normally.
- Save/Open use the project name field and `<game directory>/sparks/projects/<name>.json`.
- Export JSON writes `<game directory>/sparks/exports/<name>.json`.
- Copy/Paste JSON allows external multiline editing. Apply JSON validates the document. Undo/redo tracks applied changes, not every keystroke.
- Names accept lowercase letters, digits, hyphens and underscores, with a maximum of 64 characters.

To use an export from another mod, copy it into `src/main/resources/data/<your namespace>/sparks/effects/<name>.json`. Then call:

```java
var handle = SparksEffects.play(serverLevel, "yourmod:name", position);
// Stop further emission; existing particles finish their lifetime.
handle.stop();
```

Import `com.revilo.sparks.SparksEffects`. Bundle Sparks as a required dependency in the consuming mod's metadata. Install matching Sparks versions on the server and clients. The same resource path works in a server data pack. Files are read and validated when playback is requested, so a data-pack reload makes replacements available to future plays. Already running instances retain their definition.

Try `/sparks play sparks:ember_ring` for the bundled example.

## Implemented model and runtime

Schema version 1 currently uses `layers`, as shown in `docs/examples/ember_ring.json`; the earlier speculative `emitters` example is superseded. Effect data is immutable. Root and layer fields are checked, values bounded, non-finite numbers rejected, files limited to 128 KiB, and JSON nesting limited to 32 levels. The layer decoder requires all layer fields. Animation currently means shape spin and linear color interpolation over particle lifetime.

Server-triggered start messages carry a validated definition, instance ID and position; stop messages reference that instance. Clients evaluate the same geometry used by editor preview. Limits are 64 running network effects, 32 layers per effect, 2,000 spawns per client tick and 10,000 managed dust particles. A world transition clears client effect state. Spawn budgets are applied in insertion order; fair scheduling is not implemented.

`minecraft:dust` supports the managed lifetime, size, color transition and vertical motion controls. Other simple registered particle types use their own provider behavior; unsupported inspector controls become uneditable after application. Types requiring custom options are not supported by this slice. Missing or unsupported IDs currently emit nothing. No third-party particle implementation was copied.

Trail currently samples a line; it does not record a moving anchor's history. Orbit currently rotates a sampled ring. The blade is an arc rather than a textured ribbon mesh.

## Not implemented yet

- Real world-surface illumination, glow halos, lighting backends and renderer compatibility checks.
- A custom data-authored particle provider, sprite import, sprite animation, alpha/size curves and general particle capability adapters.
- Visual timeline, curve/gradient widgets, weighted mixtures, bursts, collision actions and richer shape transforms.
- Full effect browser, responsive layout/scrolling, labeled inspector polish, mute/solo/delete and dirty-document confirmation. The current inspector needs enough screen space for its fixed layout.
- Self-contained data/resource-pack bundle export and custom asset dependency collection.
- Entity attachments, declared parameter overrides, immediate particle deletion, seeded random variation, start-time/catalog hashes, late joins, tracking-range changes and authoritative instance recovery.
- Complete reload catalogs and precise nested JSON-path diagnostics.
- Two-client integration and visual client verification.

These are requirements still outstanding, not optional features claimed complete. The mod is not release-ready.

## Checks performed

Both target builds and executable contract checks pass. Contract checks cover all geometry presets for finite samples, definition JSON round-trips, file round-trips, malformed values/fields and traversal-resistant filenames. The Gradle `verifyEffects` tasks run these checks without a JUnit dependency.

Both dedicated-server smoke checks reached ready state and exited successfully after receiving `stop`. Logs are in ignored `build/smoke-1.21.1.log` and `build/smoke-26.3.log`. The smoke script is Windows-only, needs Node, and accepts optional `SPARKS_JDK_PATHS` for local toolchain discovery. No client, multiplayer or actual-lighting pass is claimed.
