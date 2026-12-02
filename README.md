# Sparks

Minecraft particle creator, editor and reusable effects library by ReviloDev.

**Status:** early implementation. Both targets build with an in-game editor, JSON effects and networked playback. Real emitted light, advanced authoring and multiplayer lifecycle support remain incomplete. See [current implementation status](docs/IMPLEMENTATION.md).

## Workspace

| Module | Target | Java |
| --- | --- | --- |
| core | Shared format identity; future model, validation and simulation | 21 |
| neoforge-1.21.1 | Minecraft 1.21.1 / NeoForge 21.1.266 | 21 |
| neoforge-26.3 | Minecraft 26.3 / NeoForge 26.3.0.114 | 25 |

Open root settings.gradle in IntelliJ and import Gradle. Build with gradlew.bat build on Windows or ./gradlew build elsewhere. Install JDK 21 and 25. See [workspace setup and checks](docs/WORKSPACE.md).

## Design

An in-game editor will create/open effects, apply ring/blade and other presets, combine particles, tune density, motion, despawn, color and animation, and export reusable data. Emitted light must brighten nearby world surfaces, separately from full-bright sprites and halos.

- [Editor and architecture report](docs/DESIGN.md)
- [Implementation prompt](docs/BUILD_PROMPT.md)
- [Proposed effect JSON](docs/examples/ember_ring.json) — illustrative, not loadable yet

## References and credits

- [Magic Particles Lib by klikli-dev](https://github.com/klikli-dev/magic-particles-lib): reusable sprite and 3D magic effects. Its README identifies MIT code, CC-BY-4.0 assets and per-file third-party exceptions tracked through REUSE.
- [ParticleDrawing by NekoWs](https://github.com/NekoWs/ParticleDrawing): shapes, emitters, editor exports and server-triggered client animation; its README lists both requested targets and Apache-2.0.


Aura preset update: the user-supplied `spawnAuraPulseRing` source excerpt from Aura by ReviloDev was adapted into Sparks geometry and motion. See [Aura provenance and behavior](docs/AURA.md). The full referenced source files and original texture were not present locally.
