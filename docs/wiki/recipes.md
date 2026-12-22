# Placemat Recipes

Placemat recipes (`place_mats:place_mat`) allow players to transform or craft items directly in-world by interacting with a placemat block while holding an `input` item and targeting a placed `target_input` item (or an empty zone).

## How Recipes Trigger

When a player **right-clicks** or **left-clicks** a placemat:
1. On **left-click**, Placemats checks recipes using the **off-hand** first, then the **main-hand**.
2. On **right-click**, Placemats checks recipes using the active interaction hand.
3. A recipe matches when:
   - The placemat block matches `block` (or `#block_tag`), if specified.
   - The targeted zone index matches `zone_index`, if specified.
   - The held item matches `input` (and is not rotten if TFC is installed), with at least `input_count` items (or `input_count` remaining durability if the item is damageable).
   - The targeted placed item matches `target_input` (and is not rotten), with at least `target_input_count` items.
4. On success, `input` is consumed (or damaged if damageable) and `target_input` is replaced/consumed, spawning the `result` item(s) and optionally playing `sound`.

---

## JSON Format

Place recipe JSONs in `data/<namespace>/recipes/<path>.json`:

```json
{
  "type": "place_mats:place_mat",
  "block": "#place_mats:tables",
  "zone_index": 0,
  "input": {
    "tag": "tfc:knives"
  },
  "input_count": 1,
  "target_input": {
    "item": "minecraft:melon"
  },
  "target_input_count": 1,
  "result": [
    {
      "item": "minecraft:melon_slice",
      "count": 4
    }
  ],
  "sound": "minecraft:entity.sheep.shear",
  "volume": 1.0,
  "pitch": 1.0
}
```

### JSON Fields

| Key | Type | Required | Default | Description |
| :--- | :--- | :--- | :--- | :--- |
| `type` | `string` | ✓ | — | Must be `"place_mats:place_mat"`. |
| `block` | `string` | ✗ | Any | Block ID (ex. `"place_mats:oak_table"`) or block tag prefixed with `#` (ex. `"#place_mats:tables"`). |
| `zone_index` | `integer` | ✗ | Any | Specific placement zone index on the placemat block. |
| `input` | `Ingredient` | ✗ | Empty | Held item ingredient. |
| `input_count` | `integer` | ✗ | `1` | Amount of held item (or durability for damageable tools) consumed. |
| `target_input` | `Ingredient` | ✗ | Empty | Placed item ingredient being targeted. |
| `target_input_count` | `integer` | ✗ | `1` | Amount of placed item consumed. |
| `result` | `object \| string \| array` | ✓ | — | Output item(s). First entry supports TFC `ItemStackProvider` JSON. Additional entries are standard `ItemStack` objects or item IDs. |
| `sound` | `string` | ✗ | `null` | `SoundEvent` ID played when the recipe completes. |
| `volume` | `number` | ✗ | `1.0` | Sound volume. |
| `pitch` | `number` | ✗ | `1.0` | Sound pitch. |

---

## KubeJS (`PlaceMatRecipeJS`)

Placemat recipes are registered in `server_scripts` under `event.recipes.place_mats.place_mat()` (or `event.custom({ type: 'place_mats:place_mat', ... })`).

```js
ServerEvents.recipes(event => {
  event.recipes.place_mats.place_mat()
    .block('#place_mats:tables')
    .zoneIndex(0)
    .input('#tfc:knives')
    .targetInput('minecraft:melon')
    .result('4x minecraft:melon_slice')
    .sound('minecraft:entity.sheep.shear')
    .volume(0.8)
    .pitch(1.1)
    .id('my_pack:slice_melon_on_table')
})
```

### Builder Methods (`PlaceMatRecipeJS`)

| Method | Parameters | Description |
| :--- | :--- | :--- |
| `.block(block)` | `string` | Block ID or `#tag` required for the recipe. |
| `.zoneIndex(index)` | `int` | Restricts the recipe to a specific placement zone index. |
| `.input(input[, count])` | `string \| object \| map` [, `int`] | Sets held `input` ingredient and `input_count`. Supports `"2x <item>"`, `"#tag"`, JSON strings, or objects. |
| `.targetInput(input[, count])` | `string \| object \| map` [, `int`] | Sets placed `target_input` ingredient and `target_input_count`. Supports `"2x <item>"`, `"#tag"`, JSON strings, or objects. |
| `.result(result[, count])` | `string \| object \| array \| list` [, `int`] | Sets output `result`. Supports `"4x <item>"`, arrays/lists of outputs, and TFC `ItemStackProviderJS`. |
| `.sound(sound)` | `string` | `SoundEvent` ID to play on completion. |
| `.volume(volume)` | `float` | Sound volume (default `1.0`). |
| `.pitch(pitch)` | `float` | Sound pitch (default `1.0`). |
| `.id(id)` | `string` | Optional custom recipe ID. |
