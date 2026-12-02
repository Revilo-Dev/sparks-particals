# Aura pulse ring

The default sparks:aura effect now follows the spawnAuraPulseRing excerpt supplied by the user, replacing the earlier stationary sine-pulsing approximation.

- One mid-ember layer, matching the particle selected by the supplied function.
- Each pulse expands linearly from zero to its maximum radius, then repeats.
- Default maximum radius: 3 blocks; default expansion duration: 40 ticks. These defaults were chosen because the excerpt does not specify the outer ability's timing or maxRadius.
- At each tick, points = max(24, ceil(currentRadius * 12)). The ring is sampled evenly at y + 0.05.
- Initial horizontal velocity is (-sin(angle) * 0.11, 0, cos(angle) * 0.11). Spin is tangential movement, not rotating spawn coordinates.
- Short ember lifetimes vary from 9 to 15 ticks around the default 12. Drag is configurable; the default is 0.12 per tick.
- A dedicated translucent billboard renderer draws a larger faint halo and smaller colored core, with quadratic alpha fading. It is full-bright, not an implementation of world-surface illumination.

Three particle IDs are registered under Sparks: sparks:fire_aura_ember_light, sparks:fire_aura_ember_mid, sparks:fire_aura_ember_dark. They can be selected from the particle browser or used by vanilla particle commands. Their providers use warm light/mid/dark defaults. The authored effect can override color, size and lifetime. This implementation uses Minecraft's generic_0 sprite because Aura's original base texture was not supplied.

In the editor, Shape > aura creates the preset. Radius means maximum pulse radius. The animation property page exposes pulse_ticks (expansion duration) and spin (tangential speed in blocks/tick for Aura). Points/rate controls are disabled for Aura because its density follows the supplied radius formula. Preview and runtime use the same count, geometry, velocity and lifetime calculations. The preview also draws fading halo/core layers; terrain collision remains a runtime-only behavior.

Play with /sparks particle spawn sparks:aura. Clear with /sparks particle clear.

## Provenance and changes

Source project: Aura by ReviloDev, identified by the user. Source excerpt: AbilityLogic.java, spawnAuraPulseRing, pasted in this chat. The user identified src/main/java/net/revilodev/aura/abilities/logic/AbilityLogic.java:930 and client/particle/FireAuraEmberParticle.java:18; these files are absent from the available checkout. An exact upstream commit and full renderer source could not be verified.

Adapted formula destinations: core Geometry.java (ring sampling, point count and tangential velocity), Effect.java (preset), and both data/sparks/sparks/effects/aura.json files. The client AuraEmberParticle renderers and provider registration are new Sparks implementations based on the described behavior and earlier supplied ember example. No original Aura textures were imported. Changes: version-specific client renderers; data-driven settings; server-authoritative start/stop with local client simulation instead of one server particle packet per sample; configurable expansion timing; editor preview support.

The omitted AbilityElement/finalForm branches and original ability activation/player-follow lifecycle are not inferred from this excerpt. Full visual parity with those missing portions is not claimed. Existing effects without pulse_ticks default to 40 ticks for that field; other shapes retain their previous behavior.

Validation: both final platform builds and formula/contract checks passed. Both dedicated-server smoke tests spawned and cleared the Aura effect successfully. The 26.3 development client loaded the registered particle providers and particle atlas without missing-texture/provider errors. A visual comparison against the original Aura renderer/texture has not been performed.
