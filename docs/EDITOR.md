# Sparks Studio editor

Open with /sparks_editor. The left pane contains a self-contained projected sprite preview, Play/Pause/Restart, loop control and a draggable timeline. Pausing freezes the preview; scrubbing evaluates a deterministic snapshot. Left-drag inside the preview to orbit horizontally and vertically, right/middle-drag to pan, scroll to zoom, and use Reset view to restore framing. Camera changes do not modify or export effect geometry and do not enter document undo history. Editing valid values updates that snapshot without spawning particles in the world or closing the editor.

The right sidebar has Shape, Parts, Sprites, Layers and Edit tabs. Lists are paginated to fit the window. Parts and Sprites have search fields; press Find to apply the filter. In Parts, toggle replace/add mode to assign a particle to the selected layer or add another layer. Layers lets you select, duplicate or delete a layer. Effects retain at least one layer.

Edit groups properties across three pages, pairing sliders with numeric inputs. Invalid intermediate input retains the last valid effect and reports a status message. Consecutive edits to one property are grouped into undo steps. Undo/Redo and project names survive tab changes and resizing. Valid changes hot-update the preview at its current time; paused edits stay paused.

Sprite thumbnails come from particle texture references in the active resource packs, rather than unrelated PNGs. Selecting a sprite switches the layer to Sparks-managed dust behavior so it can be used during actual runtime playback too. The optional sprite field is saved in effect JSON; older effects without it continue to load. Custom textures must already be included in a particle atlas by the supplying resource pack/mod.

Save/Open use the project name and sparks/projects directory; Export writes to sparks/exports. Select multiple particle types by adding independent layers. Third-party providers retain their own runtime behavior; the embedded preview approximates those providers with their first referenced sprite and Sparks geometry. This is a projected authoring preview, not a Minecraft world/shader rendering viewport.

Verification: both versions compile and run effect contract checks. Added checks cover deterministic snapshots, changing time, particle expiry, sprite round-tripping, selected sprites in snapshots and legacy effects without the new field. The 1.21.1 client visually displayed the editor and running embedded preview; that check exposed blur and compact toolbar overlaps, which were fixed afterward. Final fixes and the 26.3 renderer have not yet had a second visual pass. Real lighting remains outside this editor change.

## Preview rendering correction

The background pass (including any menu blur) now runs before editor content. The 1.21.1 adapter flushes that background before painting and renders widgets directly afterward, preventing a superclass background call after the preview. The 26.3 adapter isolates the editor in a later render stratum. Build checks cover both adapters; visual confirmation of this latest correction still requires a restarted client. Camera checks exercise rotation, vertical view, panning, zoom bounds and reset.

## Effect management and colors

The sidebar uses two rows of tabs, including Colors. Colors provides editable start/end hex RGB values, color swatches, palette buttons and selected-layer/all-layer scope. Per-layer colors preserve the other layers. Global edits apply to the document's layers; arbitrary third-party particle providers may still ignore tint at runtime.

Layers has a Delete button on each row and Delete selected. The last layer may be deleted, leaving an empty document that can be saved and reopened. Add layer creates a new default layer in an empty document. Deletions are undoable.

Sprites has Remove sprite from layer plus an X beside each resource. X removes that explicit sprite assignment from every layer in this effect, reverting those layers to their provider defaults. Minecraft/mod/resource-pack assets are not deleted from disk. These changes are undoable.

Discard asks for confirmation, then restores the last saved/opened document. A new unsaved effect becomes empty. Export does not mark the working project saved. Opening another effect and closing a dirty editor also ask before losing changes.

## Aura-style preset

Choose aura from Shape to create a three-layer looping ember effect, with warm light/mid/dark colors, rotating emission, sinusoidal radius/size pulsing and vertical bobbing. Edit's fourth property page exposes pulse amplitude, pulse speed (radians per tick) and spin. Both preview and runtime use those parameters. Optional pulse fields default to zero when loading older files.

This recreates the supplied Aura behavior description independently. The current local Aura checkout contains no particle Java sources; exact parity with the original effect has not been verified. No Aura code or textures were imported.

## Server commands

These require game-master command permissions and work from players, functions or the server console:

- /sparks particle spawn — plays the bundled sparks:aura at the command source.
- /sparks particle spawn <namespace:effect> — plays a data-driven effect.
- /sparks particle spawn <namespace:effect> <x> <y> <z> — accepts absolute or relative positions.
- /sparks particle clear — stops Sparks emitters and immediately removes Sparks-owned particles for players in the source dimension. It does not clear unrelated vanilla/other-mod particles.

The earlier /sparks play <namespace:effect> remains supported. Effects are read from data/<namespace>/sparks/effects/<path>.json.

Verification for this suite update: final builds and contract checks passed on 1.21.1 and 26.3. Both dedicated-server smoke tests executed the default Aura spawn, an ember-ring spawn at relative coordinates, and clear, then shut down with exit code 0. Editor visuals, exact Aura parity and two-client clear behavior have not been visually verified in this update.

## Supplied Aura source correction

The earlier Aura-style sinusoidal/bobbing preset has been superseded by the user-supplied expanding ring. See [Aura pulse-ring behavior and provenance](AURA.md). Radius is the maximum expanding radius; pulse_ticks controls expansion duration; spin is tangential speed for this shape. The preset uses the registered mid ember, while light/dark ember types remain available in the particle browser. The preview and runtime now include tangential movement and fading halo/core rendering.
