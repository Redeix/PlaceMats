# KubeJS Placemat Blocks & Zones

Placemats exposes a custom KubeJS block type (`tfg:place_mat`) backed by `net.placemats.compat.kjs.PlaceMatBlockBuilder`. It lets you create custom tables, shelves, mats, and chairs with one or more 3D placement zones.

## Registering a Placemat Block

Create placemat blocks inside `startup_scripts` using `StartupEvents.registry('block', ...)`:

```js
StartupEvents.registry('block', event => {
  event.create('my_pack:oak_shelf', 'tfg:place_mat')
    .displayName('Oak Shelf')
    .isCardinal(true)
    .containerSize(4)
    .dynamicItemShape()
    .addPlacementRange(range => {
      range.placementBounds(1, 8, 1, 15, 16, 15)
      range.maxStackSize(16)
    })
})
```

---

## Block-Level Methods (`PlaceMatBlockBuilder`)

These methods apply to the whole block instance. Individual placement zones can have their own set of methods detailed further down.

| Method | Parameters | Default | Description |
| :--- | :--- | :--- | :--- |
| `.containerSize(size)` | `int` | `12` | Maximum number of placed item slots (`PlacedItem` entries) the block entity can hold. |
| `.maxStackSize(size)` | `int` | `64` | Block-wide maximum stack size per slot. |
| `.maxItemSize(size)` | `string \| TFCItemSize \| Supplier` | `null` | Maximum TFC item size allowed on this block (`TINY`, `VERY_SMALL`, `SMALL`, `NORMAL`, `LARGE`, `VERY_LARGE`, `HUGE`). |
| `.maxItemWeight(weight)` | `string \| TFCItemWeight \| Supplier` | `null` | Maximum TFC item weight allowed on this block (`VERY_LIGHT`, `LIGHT`, `MEDIUM`, `HEAVY`, `VERY_HEAVY`). |
| `.disableExtraction()` | — | `false` | Prevents players and automation from extracting items. |
| `.disableInsertion()` | — | `false` | Prevents players and automation from inserting items. |
| `.isCardinal(cardinal)` | `boolean` | `false` | Enables horizontal `FACING` rotation on placement. |
| `.isTable(table)` / `.table()` | `boolean` / — | `false` | Special block type that creates another invisible placement zone block above this one. Used for tables that are a full block tall. |
| `.rotateZones(rotate)` / `.disableZoneRotation()` | `boolean` / — | `true` | Controls whether placement zones rotate with the block's `FACING`. |
| `.dynamicItemShape([enabled])` | `boolean` (opt.) | `false` | Dynamically expands the block's `VoxelShape` to include placed items' bounding boxes. |
| `.addFoodTrait(trait)` | `string \| ResourceLocation` | `null` | Applies a TFC food trait to all items placed on this block. |
| `.disableLayFlat()` | — | `false` | Forces items on this block not to lay flat. |
| `.disableCustomModels()` | — | `false` | Disables custom placement definition models on this block. |
| `.scaleMultiplier(scale)` | `float` | `1.0` | Multiplies the render scale of all items on this block. |
| `.setDisplayRotation(yaw, pitch, tilt)` | `int, int, int` | `0, 0, 0` | Sets default item rotation in degrees for all items on this block. |
| `.setDisplayElevation(elevation)` | `float` | `0` | Sets default vertical elevation offset for all items on this block. |

### TFC / BlockBehaviour Helpers (`PlaceMatBlockBuilders`)
- `.randomTicks()`: Enables random block ticks on `BlockBehaviour.Properties`.
- `.noLootTable()`: Disables the block's loot table.
- `.extendedProperties(consumer)`: Directly mutates `BlockBehaviour.Properties`.

---

## Defining Placement Zones

Each block can have multiple **Placement Zones** (`PlacementRange`), indexed in the order they are added (`0`, `1`, `2`, ...) or at an explicit `index`.

### Zone Registration Methods

| Method | Description |
| :--- | :--- |
| `.addPlacementRange([index], consumer)` | Adds a standard placement zone (optionally at `index`). |
| `.addPlacementRange([index], predicate, consumer)` | Adds a zone active only when `predicate.test(blockState)` is true. |
| `.addPlacementRange([index], property, valueOrValues, consumer)` | Adds a zone active when `blockState.getValue(property)` matches `value` (or is in `values`). |
| `.addRestrictedPlacementRange(...)` | Same overloads as above, but marks the zone **restricted** (holds a single unmovable, untransformable item stack). |
| `.addChairPlacementRange(...)` | Same overloads as above, but marks the zone as a **chair** (entities/players can sit on right-click). |

### Adjusting Existing Zones by BlockState

| Method | Description |
| :--- | :--- |
| `.addRangeAdjuster(adjuster)` | Registers a custom `(state, range, index) => range` adjuster. |
| `.adjustRange([rangeIndex,] predicate, bounds[, maxHeight])` | Replaces the bounding box (and optional `maxHeight`) when `predicate.test(state)` matches. `bounds` can be `AABB`, `VoxelShape`, or `x1, y1, z1, x2, y2, z2` (in `1/16`ths). |

---

## Zone Configuration (`PlacementRangeBuilder`)

Inside the `consumer` callback for any zone, you have access to `PlacementRangeBuilder`:

| Method | Parameters | Default | Description |
| :--- | :--- | :--- | :--- |
| `.placementBounds(x1, y1, z1, x2, y2, z2)` | `number` x6 (in `1/16`ths) or `VoxelShape` | `0-16` | Defines the 3D bounding box of the zone. `y2` also sets `maxHeight`. |
| `.adjustForState(predicate, bounds[, maxHeight])` | `Predicate<BlockState>`, `AABB \| VoxelShape \| coords` | — | Dynamically adjusts this specific zone's bounds when `predicate` matches. |
| `.disableRoll()` | — | `false` | Disables player roll adjustment on items in this zone. |
| `.disableYaw()` | — | `false` | Disables player yaw rotation on items in this zone. |
| `.disablePitch()` | — | `false` | Disables player pitch adjustment on items in this zone. |
| `.disableElevation()` | — | `false` | Disables player elevation adjustment on items in this zone. |
| `.disableStacking()` | — | `false` | Prevents items from stacking vertically in this zone. |
| `.disableCollision()` | — | `false` | Disables bounding-box collision checks between items in this zone. |
| `.disableExtraction()` | — | `false` | Prevents extracting items from this zone. |
| `.disableInsertion()` | — | `false` | Prevents inserting items into this zone. |
| `.maxStackSize(size)` | `int` | `64` | Maximum stack size for items in this zone. |
| `.maxItemSize(size)` | `string \| TFCItemSize \| Supplier` | `null` | Maximum TFC item size allowed in this zone (`TINY`, `VERY_SMALL`, `SMALL`, `NORMAL`, `LARGE`, `VERY_LARGE`, `HUGE`). |
| `.maxItemWeight(weight)` | `string \| TFCItemWeight \| Supplier` | `null` | Maximum TFC item weight allowed in this zone (`VERY_LIGHT`, `LIGHT`, `MEDIUM`, `HEAVY`, `VERY_HEAVY`). |
| `.addFoodTrait(trait)` | `string \| ResourceLocation` | `null` | Applies a TFC food trait to items placed in this zone. |
| `.whitelistTag(tag)` | `string \| TagKey<Item>` | `null` | Restricts placement in this zone to items matching the tag (with or without `#`). |
| `.disableLayFlat()` | — | `false` | Forces items in this zone not to lay flat. |
| `.disableCustomModels()` | — | `false` | Disables custom placement definition models in this zone. |
| `.snapToCenter()` | — | `false` | Snaps placed items to the center of the zone's vertical/horizontal axis. |
| `.scaleMultiplier(scale)` | `float` | `1.0` | Multiplies the render scale of items in this zone. |
| `.setDisplayRotation(yaw, pitch, tilt)` | `int, int, int` | `0, 0, 0` | Sets default item rotation in degrees for this zone. |
| `.setDisplayElevation(elevation)` | `float` | `0` | Sets default vertical elevation offset for this zone. |
| `.chair()` | — | `false` | Marks this zone as a sittable chair zone. |
| `.dynamicItemShape([enabled])` | `boolean` (opt.) | `false` | Enables dynamic block shape expansion for items placed in this zone. |

---

## Multi-Zone Example

```js
StartupEvents.registry('block', event => {
  event.create('my_pack:flower_bench', 'tfg:place_mat')
    .displayName('Flower Bench')
    .isCardinal(true)
    .dynamicItemShape()
    // Zone 0: Sittable seat
    .addChairPlacementRange(range => {
      range.placementBounds(0, 0, 0, 16, 8, 16)
      range.disableInsertion()
    })
    // Zone 1: Small item spot on the corner
    .addPlacementRange(1, range => {
      range.placementBounds(11, 8, 11, 15, 16, 15)
      range.whitelistTag('#minecraft:small_flowers')
      range.maxStackSize(1)
      range.snapToCenter()
    })
})
```
