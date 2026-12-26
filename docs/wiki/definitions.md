# Placed Item Definitions

Placed item definitions control how items are sized, positioned, rotated, scaled, tinted, rendered, and simulated when placed onto a placemat block.

## Where Definitions Live

### JSON (Datapack & Resource Pack)

> **⚠️Important:** JSON definition files **must be copied into both** the `assets` and `data` folders:

- **Client (rendering, models, placement preview):** `assets/<namespace>/place_mat_definitions/<path>.json`
- **Server (hitboxes, stacking, simulation, sync):** `data/<namespace>/place_mat_definitions/<path>.json`

Both files should contain the exact same JSON. When using KubeJS (`PlaceMatsStartupEvents.placeMatDefinitions`), both `assets` and `data` files are handled automatically.

### Automatic Fallbacks
If an item has no explicit item or tag definition, `DefinitionManager` falls back to:
- **Buckets (`BucketItem`, `MilkBucketItem`):** Shared 3D iron bucket model (`place_mats:render/minecraft/iron_bucket`) with `fluid_texture_index: "1"` and `max_stack_size: 1`.
- **Potions (`PotionItem`, `SplashPotionItem`, `LingeringPotionItem`):** Shared bottle models with `max_stack_size: 1` and dynamic potion color tinting on tint index `1`.
- **TFC Ingots & Double Ingots (when TerraFirmaCraft is loaded):** Items matching TFC's pile-able ingots tags automatically use TFC's `IngotPileBlockModel` or `DoubleIngotPileBlockModel`. If TFC is not loaded or the item does not match, it falls back to standard rendering.
- **Other Items / Blocks:** Generic default sizing and flat/standing placement rules using the base item model.

---

## JSON Format Reference

```json
{
  "item": "minecraft:apple",
  "size": [0.19, 0.19, 0.25],
  "model": "place_mats:render/minecraft/food/apple",
  "scale": 1.0,
  "lay_flat": false,
  "stackable": true,
  "allows_stacking_on_top": true,
  "max_stack_size": 64,
  "pos": [0.0, 0.0, 0.0],
  "rot": [0.0, 0.0, 0.0],
  "ignore_item_tints": false,
  "fluid_texture_index": "1",
  "tint_colors": {
    "1": -15053892
  },
  "simulate_block_state": false,
  "simulate_loot_table": false,
  "simulate_interaction": false,
  "simulated_block": "minecraft:cake",
  "conditions": []
}
```

### Root Properties

| Key | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `item` | `string` | — | Item ID (ex. `"minecraft:apple"`). Use `"tag"` instead for tag definitions. |
| `tag` | `string` | — | Item tag ID without `#` (ex. `"forge:ingots/iron"`). |
| `size` | `number[]` | `[0.25, 0.25]` | `[width, depth]` or `[width, depth, height]` in block ratio (`1/16ths`). Controls the items hitbox size. |
| `item_width` / `item_depth` / `item_height` | `number` | `0.25` | Alternative individual size keys. |
| `model` | `string` | `null` | Custom `ResourceLocation` model used when placed. (ex. `minecraft:block/cake`) |
| `scale` | `number` | `0.375` (flat) / `0.5` | Render scale multiplier for the model. |
| `lay_flat` | `boolean` | `true` | Whether the item lays flat on the surface by default. Used for generic items. |
| `stackable` | `boolean` | `true` | Whether multiple copies of this item can stack in one placed slot. |
| `allows_stacking_on_top` | `boolean` | `true` | Whether other items can be placed/stacked on top of this item. |
| `max_stack_size` | `integer` | `64` | Maximum stack size allowed in a single placed slot. |
| `pos` | `number[]` | `[0, 0, 0]` | `[x, y, z]` manual model position offset (`1/16ths`). Used to reposition offset models. |
| `rot` | `number[]` | `[0, 0, 0]` | `[roll, pitch, yaw]` manual model rotation offset in degrees. |
| `ignore_item_tints` | `boolean` | `false` | Ignores base `ItemColors` tints when rendering. |
| `fluid_texture_index` | `string` | `null` | Quad `tintindex` whose texture and color are dynamically replaced by the contained fluid. |
| `tint_colors` | `object` | `{}` | Map of tint index (`"0"`, `"1"`, ...) to ARGB integer (or hex string in builders). |
| `simulate_block_state` | `boolean` | `false` | Initializes and stores a simulated `BlockState` on the placed item. Only supported by custom Java handlers. Used for cakes for example.|
| `simulate_loot_table` | `boolean` | `false` | Evaluates the simulated `BlockState` loot table on pickup/break/extraction. |
| `simulate_interaction` | `boolean` | `false` | Sends left-click interactions to `SimulatedBlockRegistry` (ex. eating cake, slicing cheese). |
| `simulated_block` | `string` | `null` | Optional `Block` ID to simulate instead of the item's `BlockItem` block. |
| `conditions` | `array` | `[]` | List of conditional overrides evaluated at runtime (see [Conditions](#conditions)). |

---

## KubeJS (`PlaceMatDefinitionBuilder`)

Definitions are registered in `startup_scripts` via `PlaceMatsStartupEvents.placeMatDefinitions`.

```js
PlaceMatsStartupEvents.placeMatDefinitions(event => {
  event.register('my_pack:custom_apple')
    .item('minecraft:apple')
    .size(0.19, 0.19, 0.25)
    .scale(1.0)
    .layFlat(false)
    .model('place_mats:render/3x3_food')
    .modelTexture('0', 'place_mats:item/render/tfc/food/red_apple')
})
```

### Builder Methods (`PlaceMatDefinitionBuilder`)

| Method | Parameters | Description |
| :--- | :--- | :--- |
| `.item(item)` | `string \| ResourceLocation` | Target item ID, or tag prefixed with `#` (ex. `'#forge:gems'`). |
| `.width(w)` / `.depth(d)` / `.height(h)` | `float` | Sets individual bounding box dimensions (`1/16ths`). |
| `.size(w, d)` / `.size(w, d, h)` | `float, float, [float]` | Sets width, depth, and optionally height together for item bounding box. |
| `.pos(x, y, z)` | `float, float, float` | Sets manual model offsets (`1/16ths`). |
| `.rot(roll, pitch, yaw)` / `.rotation(...)` | `float, float, float` | Sets manual model rotation offset in degrees. |
| `.model(id)` | `string \| ResourceLocation` | Sets custom placed model (or parent model when using `.modelTexture`). |
| `.tfcIngotModel()` | — | Uses TFC's `IngotPileBlockModel` when TFC is loaded and the item has the `#tfc:pileable_ingots` tag. |
| `.tfcDoubleIngotModel()` | — | Uses TFC's `DoubleIngotPileBlockModel` when TFC is loaded and the item has the `#tfc:pileable_double_ingots` tag. |
| `.modelRotten(id)` | `string \| ResourceLocation` | Sets custom model when item is rotten. |
| `.modelTexture(layer, texture)` | `string, string` | Generates a child model in `assets/place_mats/models/place_mat_item/<path>.json` overriding `layer` with `texture`. |
| `.modelRottenTexture(layer, texture)` | `string, string` | Same as `.modelTexture`, for the `_rotten` model variant. |
| `.scale(scale)` | `float` | Sets render scale multiplier. |
| `.layFlat(layFlat)` / `.flat(layFlat)` | `boolean` | Sets whether the item lays flat by default. |
| `.stackable(stackable)` | `boolean` | Sets whether multiple copies can stack in one placed slot. |
| `.disableStacking()` | — | Sets `stackable = false`. |
| `.allowsStackingOnTop(allows)` | `boolean` | Sets whether other items can stack on top of this item. |
| `.preventStackingOnTop()` | — | Sets `allowsStackingOnTop = false`. |
| `.maxStackSize(size)` | `int` | Sets max placed stack size (clamped to `>= 1`). |
| `.ignoreItemTints([ignore])` / `.overrideTints([override])` | `boolean` (optional, default `true`) | Ignores base `ItemColors` tints. |
| `.fluidTexture(idx)` / `.fluidTextureIndex(idx)` | `int \| string` | Sets quad tint index to dynamically replace with contained fluid texture & tint. |
| `.tint(idx, ...)` / `.color(idx, ...)` | `(int, int)` \| `(int, r, g, b)` \| `(int, a, r, g, b)` \| `(int, hex)` | Sets a custom tint color for `tintIndex`. Hex strings like `'#fc8c03'` are supported. |
| `.tints(map)` / `.colors(map)` | `Map<Integer, Integer>` | Sets multiple tint index overrides at once. |
| `.simulateBlockState([simulate])` | `boolean` (optional, default `true`) | Enables/disables `BlockState` simulation. |
| `.simulateLootTable([simulate])` | `boolean` (optional, default `true`) | Enables/disables loot table evaluation on pickup/break. |
| `.simulateInteraction([simulate])` | `boolean` (optional, default `true`) | Enables/disables simulated left-click interactions. |
| `.simulatedBlock(blockId)` | `string \| ResourceLocation` | Overrides which `Block` to simulate. |
| `.simulateBlock()` | — | Shorthand enabling `simulateBlockState`, `simulateLootTable`, and `simulateInteraction`. |

`PlaceMatDefinitionBuilder` also supports all conditional override methods (`.isRotten(...)`, `.isBlockState(...)`, `.isPlacementRange(...)`, `.stackSize(...)`, etc.). See [Conditions](#conditions).

---

## Conditions

Conditions allow a definition to override any property (`model`, `scale`, `pos`, `rot`, `size`, `tint_colors`, etc.) when specific runtime criteria match.

### Condition Types

| JSON `condition` / `type` | Parameters | Java / KubeJS Helper | Description |
| :--- | :--- | :--- | :--- |
| `place_mats:is_placement_range` | `range` / `range_index` (`int`) | `.isPlacementRange(idx, d -> ...)` / `.notPlacementRange(...)` | Matches when placed in a specific zone index. |
| `place_mats:is_stack_size` | `count` (`int`) or `percentage` (`float` `0..1`) | `.stackSize(countOrPct, d -> ...)` / `.notStackSize(...)` | Matches when stack size is `>= count` or `>= percentage` of max stack. |
| `place_mats:has_fluid` | — | `.hasFluid(d -> ...)` / `.notHasFluid(...)` (or `.containsFluid` / `.notContainsFluid`) | Matches when the item holds a non-empty fluid. |
| `place_mats:is_fluid_container` | `require_not_empty` (`boolean`, optional) | `.isFluidContainer([requireNotEmpty,] d -> ...)` / `.notFluidContainer(...)` | Matches items with fluid capability (or bucket/milk). |
| `place_mats:has_trait` | `trait` (`string` `ResourceLocation`) | `.hasTrait(trait, d -> ...)` / `.notTrait(...)` | Matches items with a specific TFC food trait. |
| `place_mats:is_rotten` | — | `.isRotten(d -> ...)` / `.notRotten(...)` | Matches items with TFC's rotten food trait. |
| `place_mats:is_placemat_block` | `block` or `tag` (`string`) | `.isPlacematBlock(blockOrTag, d -> ...)` / `.notPlacematBlock(...)` | Matches the placemat block or block tag. |
| `place_mats:is_item` | `item` or `tag` (`string`) | `.isItem(itemOrTag, d -> ...)` / `.notItem(...)` | Matches the placed item or item tag (useful inside tag definitions). |
| `place_mats:is_block_state` | `property` (`string`), `value` (`string`) | `.isBlockState(prop, val, d -> ...)` / `.notBlockState(...)` | Matches a property on the item's `simulatedState`. |
| `place_mats:not` | `value` (`Condition` object) | `.notCondition(cond, d -> ...)` | Negates any nested condition. |

### KubeJS Condition Example

```js
PlaceMatsStartupEvents.placeMatDefinitions(event => {
  event.register('my_pack:custom_cake')
    .item('minecraft:cake')
    .size(0.45, 0.45, 0.25)
    .scale(0.5)
    .layFlat(false)
    .maxStackSize(1)
    .simulateBlock()
    .isBlockState('bites', '3', cond => {
      cond.scale(0.55)
    })
    .isRotten(cond => {
      cond.tint(0, '#5a6b32')
    })
})
```

### JSON Condition Example

```json
{
  "item": "minecraft:cake",
  "size": [0.45, 0.45, 0.25],
  "scale": 0.5,
  "lay_flat": false,
  "max_stack_size": 1,
  "simulate_block_state": true,
  "simulate_loot_table": true,
  "simulate_interaction": true,
  "conditions": [
    {
      "condition": "place_mats:is_block_state",
      "property": "bites",
      "value": "3",
      "scale": 0.55
    }
  ]
}
```

---

> **NOTES**: 
> - Definitions that relate to fluid conditions depend on the item using standard forge capabilities. If the item's mod used non-standard capabilities then it is unlikely to work.
> - Definitions related to tinting model indexes require the model part to have a [tintindex](https://minecraft.wiki/w/Model) provided.
> - Definitions follow normal model rules for rendering. So make sure to specify any unique [render-types](https://docs.minecraftforge.net/en/latest/rendering/modelextensions/rendertypes/) in the model Json. Especially for translucent or cutout textures.
