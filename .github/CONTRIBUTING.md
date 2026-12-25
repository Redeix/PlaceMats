# Contributing Guide

---

## 1. AI Use/Disclosure

Placemats has been developed without any AI generated assets or code. The use of AI/LLMs to generate code, bug reports, commits, or PRs is not permitted in this repository. If I suspect AI has been used to generate large portions of code, the PR will be closed without review. I will accept AI use for reviewing work, or troubleshooting. But all usage must be disclosed in the PR description.

---

## 2. Project Context
- **Purpose:** Placemats is a mod designed for creating dynamic and interactive furniture and shelves. Blocks included in this mod use the placemats interfaces which adds zones used to "place" 3D items in world. It also includes the ability to dynamically copy other textures and colors into shelf models through the cabinetmaker's table.
- **Experience:** As Placemats is a pretty complicated mod, assume that you must have some experience with Java modding and Git. If you are just working on placed model definitions, then you only really need to know datapack and resourcepack editing.
- **API First:** Everything in this mod must be expandable. Helper methods, records, and implements before any hard coded functions. The goal of this mod is to allow other addons to easily use and expand on our API.
    - **Dependencies:** All mods dependencies must be optional add-ons.
    - **KubeJS:** Expose custom recipe types, builders, and events to KubeJs to allow almost everything to be usable by modpack developers.
    - **Shaders:** Ensure all custom rendering (block entities, world-stage overlays, tinted meshes) adheres strictly to standard vertex formats and buffer-flushing rules so shaders render without artifacts.
- **Documentation:** As Placemats is intended to be expanded on by other mods and modpack authors, please make sure to document public API methods in `docs/*`. Also, feel free to read current documentation to understand our systems a bit more :3

---

## 3. Code Style & Comments
- **Constants Over Magic Numbers:** Avoid magic numbers. Extract important variables into `static final` constants.
- **Lombok:** Use Lombok annotations (especially `@Getter`, `@Setter`) wherever applicable to minimize boilerplate code.
- **Javadocs:** Add Javadocs to important utility methods and records. Explain the premise at the top and keep `@param`/`@return` descriptions short.

---

## 4. Registration & Datagen (Registrate)
- **Use [Registrate](https://github.com/tterrag1098/Registrate) Exclusively:** Avoid `DeferredRegister` unless it's the only option. Register all blocks, items, block entities, menus, entities, and tags through the project's Registrate instance.
- **Datagen via Registrate:** Configure blockstates, item/block models, loot tables, and tags inline via Registrate builder callbacks (`.blockstate(...)`, `.model(...)`, `.loot(...)`, `.tag(...)`). Then `runData` (datagen will not auto-close on finish, if you reach the `HashCache` line in the console it has completed, and you can close it).
- **Definition Datagen:** Placemats has built in datagen for placed model definitions. Datagen should be separated per mod into its own enum. `net.placemats.common.datagen.definitions.compat.<ExampleModDefinitions>`. Check out `Definition.java` for available methods and place helper definitions in `DefinitionHelpers.java`.

---

## 5. Text & Localization
- **Translation Strings by Default:** Always use `Component.translatable("place_mats....")` keys for any text containing words. Never use literals for words, so that text can be translated.
- **Symbols:** Placemats adds custom symbols through a font resourcepack. Feel free to add new ones, or use current ones when appropriate.
- **Translators:** For those willing to help translate text, translations will be done through Crowdin in the TerraFirmaGreg organization. Links will be provided when it is set up soon.
