# Sparks implementation prompt

Build Sparks in this repository: a Minecraft NeoForge particle authoring mod and reusable effects library for 1.21.1 and 26.3. Read README.md, docs/WORKSPACE.md, docs/DESIGN.md and docs/examples/ember_ring.json first. Preserve user changes and existing staged deletions. The current workspace is only a bootstrap.

## Product

Create an in-game editor where users create/open effects, choose ring, blade/slash, beam, sphere, cone, helix, orbit and trail presets, select one or multiple particles and tune density, floating motion, despawn, colors, animations and real emitted light. Export data files that Sparks loads. Other mods play these effects by namespaced ID without implementing particle geometry or networking.

## Boundaries

- Keep data, validation, geometry and animation logic in the Java 21 core. Keep Minecraft rendering, networking and UI adapters in the two platform modules, targeting Java 21 and Java 25 respectively. Both artifacts use mod ID `sparks`; install only the artifact matching Minecraft.
- Exclude Photon completely. Magic Particles Lib and ParticleDrawing are references. Before copying/adapting anything, inspect file-specific licenses, retain notices/license texts, and add author, source URL, commit, destination files and modifications to README credits.
- Remain independent of Aura abilities, gameplay, configuration and networking. Its example provides desired behavior: animated sparks, layered embers, oriented shards, orbs, rings, bursts, beams and lightning.

## Implement in milestones

1. Verify the workspace and both builds before feature work. Preserve unrelated files and the user's license choice.
2. Resolve emitted-light feasibility early. Demonstrate a moving client light brightening actual world surfaces on both targets. Full-bright sprites, halos and additive blending do not satisfy this. Do not place light blocks. Cull and bound lights; clean up on death/stop/unload/reload. White illumination is required; claim colored lighting only after demonstrating it. Test renderer compatibility. Report unresolved lighting accurately while continuing independent work.
3. Finalize schema version 1 from the proposed example. Implement immutable definitions, strict validation/codecs, bounded values, schema-version policy, reload and seeded simulation. Reject non-finite numbers. Give file/JSON-path errors. Test round-trip, malformed data, missing IDs and unsupported versions/fields.
4. Complete a ring slice: command/API playback, editor opening, live density/color/motion/lifetime/light changes, export, reload and playback of the exact exported file. Preview and runtime must use the same model/simulation.
5. Add browser, New/Open/Save/Save As, duplicate/mute/solo layers, undo/redo, world preview with play/pause/restart/loop, units/tooltips, gradients/curves/timeline and separate Particle/Effect views. Presets are editable starting points. Blade is a swept arc/ribbon. No decorative or nonfunctional controls claimed as complete.
6. Support independent layers and weighted mixes. Distinguish emission rate, burst count, shape sample count and trail spacing. Include buoyancy/gravity/drag/noise, lifetime ranges, collision/death actions, transforms, sprite animation, opacity/size/color over lifetime, duration and loops. Existing providers expose only supported capabilities, with clear UI explanations; provide generic data-driven Sparks particles and an adapter API.
7. Export JSON and pack bundles using the documented data/assets paths. Include version-correct metadata, dependencies and attribution. Prevent path traversal and arbitrary scripts. Keep local projects/exports under `sparks/projects` and `sparks/exports`; built-ins and other-mod resources use Save As.
8. Expose and document play-by-ID, entity attachment/offset, declared overrides and stop modes through instance handles. Implement server-authoritative start/stop, bounded catalog synchronization and client simulation. Include seeds, instance IDs, start times and catalog hashes. Handle joins, reloads, tracking, dimension changes, removals and missing resources. Dedicated servers must not load client classes. Avoid networking individual particles.
9. Add example presets and a minimal consuming-mod example. Finish usability, budgets for effects/particles/lights/network payloads, quality settings and statistics.

## Acceptance

- Both builds pass and produce version-specific Sparks JARs.
- A user creates layered ring and blade effects, saves/reopens them and exports files matching runtime playback.
- Another mod plays an exported ID and attaches/stops it without reimplementing emitters.
- Moving particles visibly illuminate world geometry; cleanup leaves no residual light or world mutations.
- Dedicated server boot, two-client start/stop, reload and late joins work.
- Invalid data gives actionable errors and budgets prevent runaway particles/lights.
- Record actual checks and remaining limitations. Do not infer visual or multiplayer success from compilation.

Proceed through reviewable milestones, asking only for genuinely blocking information. Do not publish or push without authorization.
