
<br/>
<div align="center">
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/assets/placemats_text_2048x464p.png?raw=true" alt="PlaceMats" height="232"/>
</div>
<br/>

> **📢 NOTE**: PlaceMats is currently in early development! Features are prioritized for use in the [TerraFirmaGreg](https://www.curseforge.com/minecraft/modpacks/terrafirmagreg-modern) modpack. Much more content is planned for future versions.

---

**PlaceMats** brings storage to life! Now you are able to freely place items anywhere on customizable shelves with in-depth interaction and event handling. Placemat furniture adds placement zones, which allow placement of items with player controlled transformations like rotation, location, and elevation. Placed item models are incredibly dynamic and can be fully customized with resource packs and data packs. All furniture can be placed inside the **Cabinetmaker's Table** to retexture individual parts with any texture in the game. Parts can even be recolored!

PlaceMats has been developed without any AI generated assets or code.

---

<br/>
<div align="center">
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/assets/placemats_dynamic_placement_banner_1080x96p.png?raw=true" alt="Dynamic Placement" height="108"/>
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/gallery/interactions.gif?raw=true" alt="Dynamic Placement" height="454"/><br>
  <sub><em>Example GIF showing placement and consumption of cake and water bottles in <a href="https://www.curseforge.com/minecraft/modpacks/terrafirmagreg-modern">TerraFirmaGreg</a>.</em></sub>
</div>
<br/>

While holding an item and looking at a placement zone, you can adjust the placement position with your cursor and change transformations with re-assignable keybinds. When placed, items will take up a footprint on the shelf relative to their size. Most items can even be stacked on top of one another given enough space!

Most control functions can be customized within the keybinds menu or in the client configs. Including hiding overlays like the placement compass or the instructions tab.

Placed items can be picked back up or even interacted with in certain cases. For example, food items and drinks can be consumed in place by left-clicking them.

<br/>
<div align="center">
    <h2>Automation</h2>
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/gallery/automation.gif?raw=true" alt="Automation" height="454"/><br>
  <sub><em>Example GIF showing automatic placement of items using a hopper in <a href="https://www.curseforge.com/minecraft/modpacks/terrafirmagreg-modern">TerraFirmaGreg</a>.</em></sub>
</div>
<br/>

Placemat furniture supports automatic placement and extraction of items using logistics like hoppers, pipes, etc. In order to lock furniture from being interacted with automatically or by players, you can craft a *Key*. Holding a key will display the locked state of nearby placemats and right-clicking them with the key will toggle their state.

---

<br/>
<div align="center">
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/assets/placemats_customizable_banner_1080x96p.png?raw=true" alt="Customizable" height="108"/>
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/gallery/customization.gif?raw=true" alt="Customizable" height="454"/><br>
  <sub><em>Example GIF showing editing a table in a cabinetmaker's table using textures from random blocks and tinting individual sections.</em></sub>
</div>
<br/>

The **Cabinetmaker's Table** is your one-stop shop for customizing furniture. You can edit the textures of individual parts of furniture by dragging any block or item into key slots. A drop-down will be shown listing all the available textures to choose from. From there you can open up the coloring tab to re-tint individual keys in full color spectrum, including opacity and emissivity controls!

PlaceMats even supports most Connected Texture formats for the first key slot, including Create, Gregtech, Ad Astra, and more CTM textures!

**Notes**:
- Tinting textures adds the color value to the existing texture, so to achieve pure colors you may want to use textures that are mostly black and white. PlaceMats adds extra texture swatch bundles to choose from textures designed to be retinted!
- If you prefer that the Cabinetmaker's Table actually consumes materials for texture keys you can enable the option in PlaceMats server configs.

---

<br/>
<div align="center">
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/assets/placemats_compatibility_banner_1080x96p.png?raw=true" alt="Compatibility" height="108"/>
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/gallery/cellar.png?raw=true" alt="Compatibility" height="454"/><br>
  <sub><em>Image showcasing compatibility with <a href="https://www.curseforge.com/minecraft/mc-mods/firmalife">Firmalife</a> cellars for preserving food and aging cheese.</em></sub>
</div>
<br/>

Although technically not required, the following mods are highly recommended for their important integrations:

- **[EMI](https://www.curseforge.com/minecraft/mc-mods/emi)**: Includes custom recipe displays explaining Cabinetmaker's Table mechanics and shows any recipes using PlaceMats interactions system.
- **[Jade](https://www.curseforge.com/minecraft/mc-mods/jade)**: Showcases custom hover information when looking at placed items on furniture.
- **[KubeJS](https://www.curseforge.com/minecraft/mc-mods/kubejs)**: For modpack developers. PlaceMats includes deep integration with KubeJS for creating custom furniture blocks, declaring placed item model definitions, writing interaction recipes, and reading interaction events.

| Mod | Compatibility Description | Custom Model Progress |
| -------- | -------- | -------- |
| Minecraft  | Well... y'know  | ██░░░░░░░░ Low   |
| [TerraFirmaCraft](https://www.curseforge.com/minecraft/mc-mods/terrafirmacraft)  | Custom models. Special model states for rotten food. Recipe support for food items. Size & Weight restrictions for furniture and zones.  | ██████░░░░ Medium  |
| [FirmaLife](https://www.curseforge.com/minecraft/mc-mods/firmalife)  | Custom models. PlaceMats provide cellar buffs to placed food items. PlaceMats allow for aging and slicing cheese.  | ██████░░░░ Medium  |
| [TaCZ](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero)  | Support for TaCZ special action keybind for placing items on PlaceMats.  | NA  |
| Shaders  | PlaceMats has been insured to function and render properly with most shaders.  | NA  |

If you would like to suggest additional mod compatibility, or report issues with mod compatibility, please open an issue on [GitHub](https://github.com/Redeix/PlaceMats/issues).

<br/>
<div align="center">
    <h3>Future Plans</h3>
</div>

Currently, my goals are the following:

- Add compatibility for most mods in the TerraFirmaGreg modpack and other popular mods in the form of placed item models or other.
- Forward port PlaceMats to more modern and established versions of Minecraft.
- Add many more furniture options including cloches, chairs, benches, couches, peg boards, cabinets, display cases, and more.
- Add the ability for PlaceMats to be converted to shop stands with currency exchanges.
- Add wardrobes and vending machines.
- Much, much, more! ^. .^₎

---

<br/>
<div align="center">
    <img src="https://github.com/Redeix/PlaceMats/blob/master/.github/assets/placemats_developer_info_banner_1080x96p.png?raw=true" alt="Developer Info" height="108"/>
</div>

PlaceMats had been developed with extensibility in mind, allowing for easy integration with other mods. I welcome any addon mods for expanding on the furniture system! I only ask that PlaceMats be included as a dependency and that this mod not be forked and ported to more modern versions as I am planning on eventually releasing official updates to more Minecraft versions. I also recommend that if you have made custom placed model definitions or furniture you can directly submit them to PlaceMats. I will gladly accept help in developing models so long as they match Minecraft's general [art style](https://blockbench.net/wiki/guides/minecraft-style-guide/).

If you are a developer interested in working on PlaceMats please check out [Contributing Guide](https://github.com/Redeix/PlaceMats/blob/master/.github/CONTRIBUTING.md). Feel free to join our organizations [Discord](https://discord.gg/AEaCzCTUwQ) and ping me (Redeix) with serious questions ദ്ദി˙∇˙)ว

<div align="center">
    <h3>Useful Tags</h3>
</div>

- `#place_mats:place_mat_blacklist`: Prevents items from being placeable in Placemat zones.


- `#place_mats:cabinet_maker_material_blacklist`: Prevents items from being usable as texture suppliers in the Cabinetmaker's Table.


- `#place_mats:key`: All locking functions are controlled by the key tag, not the item itself.

<div align="center">
    <h3>Commands</h3>
</div>

- `/placemats debug devview`: Clientside debug toggle command to view:
  - Invisible baked collision for placed items.
  - Placed item transformation variables in [Jade]([Jade](https://www.curseforge.com/minecraft/mc-mods/jade)).
  - Dynamic textured block attributes in Jade.
  - Block performance impact in Jade.

<div align="center">
    <h3>Guide Documentation</h3>
</div>

- **[Model Definition Guide](https://github.com/Redeix/PlaceMats/blob/master/docs/wiki/definitions.md)**: A guide for creating custom placed model definitions for PlaceMats. Definitions control when and how custom item models are displayed.
---
- **[Dynamic Texture Guide](https://github.com/Redeix/PlaceMats/blob/master/docs/wiki/dynamic_tinting.md)**: A guide for how other mods can use PlaceMats dynamic texture and tinting system for their own blocks. Placemat furniture or not.
---
- **[Placemat Events Guide](https://github.com/Redeix/PlaceMats/blob/master/docs/wiki/events.md)**: A guide for how developers can hook into PlaceMats interaction system in Java and KubeJS.
---
- **[Block Creation Guide](https://github.com/Redeix/PlaceMats/blob/master/docs/wiki/placemat-blocks.md)**: A guide for how modpack developers can create their own Placemat blocks using KubeJS.
---
- **[Placemat Recipes Guide](https://github.com/Redeix/PlaceMats/blob/master/docs/wiki/recipes.md)**: A guide for how to create custom interaction recipes for Placemat blocks.
---