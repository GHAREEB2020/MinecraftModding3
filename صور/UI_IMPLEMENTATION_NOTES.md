# Cultivation UI Direction → Forge Implementation

The three Xianxia UI images in this folder are treated as visual references, not
ready-made game screens. Their ornate framing, dark ink-like panels, lotus
accents, warm gold trim, and jade/teal energy colors are translated into the
mod's own GUI rendering and assets.

## Applied surfaces

- **Player profile and skill pages:** shared frame and ink panel; the existing
  character preview continues to render the local player's real Minecraft
  player model/skin and follows the cursor.
- **Origin selection:** shared scalable frame around the path-selection flow.
- **Qi/health HUD and HUD editor:** same frame language for both the in-game
  bars and their move/scale settings screen.
- **Mentor dialogue:** shared frame, retaining the real in-world villager model.

## Implementation

- `src/main/resources/assets/examplemod/textures/gui/cultivation_frame.png` is a
  transparent nine-slice frame. Its corners remain fixed while the edges stretch
  to the panel's calculated size.
- `CultivationUi.drawPanel(...)` paints the panel tint and renders the frame
  through Minecraft's `GuiGraphics`.
- Current screen layouts still calculate positions from the scaled Minecraft
  GUI width/height. The reference artwork itself is not drawn over the world.
- Regenerate the frame using `java tools/GenerateCultivationUiFrame.java`.

## Follow-up

- Visually test at multiple Minecraft GUI scales and small window sizes.
- The vanilla title screen and non-existent quest/map/sect screens are not
  replaced by static mockups; they need separate gameplay/UI design work.
