# Placemat Events & Interactions

Placemats provides both a KubeJS server event (`PlaceMatsServerEvents.placeMatInteraction`) and Java APIs (`PlaceMatInteractions` and `ISimulatedBlockHandler`) to customize what happens when players interact with placed items.

## Interactions

### Right-Click (`PlaceMatInteractions.handleInteraction`)
1. Checks `PlaceMatRecipe` (`tryRecipe`).
2. If a placed item is targeted:
   - Fires KubeJS `PlaceMatsServerEvents.placeMatInteraction`.
   - If unhandled and player's hand is empty, checks `SimulatedBlockRegistry.canPickup(...)` and picks up 1 item (`onPickup`) or the full stack while sneaking (`onStackPickup`).
3. If the targeted zone is a **chair**, sits a leashed mob or the player (or kicks the seated entity when sneaking).

### Left-Click (`PlaceMatInteractions.handleLeftClick`)
1. Checks `PlaceMatRecipe` with **off-hand**, then **main-hand**.
2. Fires KubeJS `PlaceMatsServerEvents.placeMatInteraction`.
3. Sends to `SimulatedBlockRegistry.interact(...)` with **main-hand**, then **off-hand** (ex. eating cake slices, slicing Firmalife cheese wheels).
4. Checks `handleThrowablePotion` (throws splash/lingering potions as `ThrownPotion` projectiles).
5. Checks `handleEatDrink` (eats edible food or drinks drinkable items).

---

## KubeJS Event (`PlaceMatInteractionEventJS`)

Listen to placemat interactions in `server_scripts` using `PlaceMatsServerEvents.placeMatInteraction`:

```js
PlaceMatsServerEvents.placeMatInteraction(event => {
    // Interacting with glowstone dust in zone 0 gives a diamond.
   if (event.item.id === 'minecraft:glowstone_dust' && event.zoneIndex === 0) {
    event.player.give('minecraft:diamond')
    event.remove(1)
   }
   // Interacting with TNT summons a primed TNT at the player's position.
   if (event.item.id === 'minecraft:tnt') {
      event.remove()
      event.level.runCommandSilent(`summon minecraft:tnt ${event.player.x} ${event.player.y} ${event.player.z} {Fuse:20}`)
   };
})


```

### Event Properties

| Property / Getter | Type | Description |
| :--- | :--- | :--- |
| `event.player` | `Player` | The player interacting with the placemat. |
| `event.item` (`getItem()`) | `ItemStack` | The targeted `PlacedItem` stack. |
| `event.zoneIndex` | `int` | The zone index containing the targeted item (`-1` if unknown). |
| `event.block` | `BlockContainerJS` | KubeJS block wrapper at the placemat's position. |
| `event.blockEntity` | `PlaceMatBlockEntity` | The underlying `PlaceMatBlockEntity`. |
| `event.level` | `Level` | The level containing the placemat. |
| `event.interactionHandled` | `boolean` | Whether an action method has marked the interaction as handled. |

### Event Action Methods

Calling any of these methods automatically sets `interactionHandled = true`, returning `InteractionResult.sidedSuccess` and cancelling default pickup/eat/simulation behavior:

| Method | Description |
| :--- | :--- |
| `event.remove()` | Removes the entire targeted `PlacedItem` entry from the placemat. |
| `event.remove(amount)` | Shrinks the targeted `PlacedItem` stack by `amount` (removing it if empty). |
| `event.pickup()` | Runs standard single-item pickup (`PlaceMatInteractions.onPickup`), including simulated loot table checks. |
| `event.pickupStack()` | Runs standard full-stack pickup (`PlaceMatInteractions.onStackPickup`). |
| `event.eat()` | Triggers `PlaceMatInteractions.handleEatDrink` for the targeted item. |
| `event.drink()` | Triggers `PlaceMatInteractions.handleEatDrink` for the targeted item. |

---

## Java API (`PlaceMatInteractions` & `SimulatedBlockRegistry`)

### `net.placemats.common.event.PlaceMatInteractions`
Addons can invoke or hook into the static helpers in `PlaceMatInteractions`:
- `handleInteraction(placeMat, player, hand, hit)`: Entry point for right-click interactions.
- `handleLeftClick(placeMat, player, hit)`: Entry point for left-click interactions.
- `tryRecipe(placeMat, player, hand, targeted)`: Evaluates `PlaceMatRecipe` matches.
- `onPickup(placeMat, player, targeted)` / `onStackPickup(placeMat, player, targeted)`: Extracts 1 item or a full stack, respecting `SimulatedBlockHelper.getSimulatedDrops`.
- `handleEatDrink(placeMat, player, targeted, level)`: Consumes food/drinks directly from the placemat.
- `handleThrowablePotion(placeMat, player, targeted, level)`: Launches `ThrowablePotionItem` as a `ThrownPotion`.
- `sitPlayer(level, pos, state, range, player)` / `sitEntity(...)` / `kickEntity(...)`: Chair zone helpers.

### Custom Simulated Block Handlers (`ISimulatedBlockHandler`)
For custom block-like left-click behavior, pickup rules, ticks, or Jade tooltips in Java, implement `net.placemats.common.simulation.ISimulatedBlockHandler` and register it with `SimulatedBlockRegistry.register(handler)`:
- `matches(PlaceMatBlockEntity, PlacedItem)`: Determines if the handler applies to the placed item.
- `interact(placeMat, targeted, player, hand, hit)`: Handles left-click interaction.
- `canPickup(placeMat, targeted)`: Controls whether empty-hand right-click pickup is allowed.
- `shouldDropOriginalItem(placeMat, targeted)`: Returns `true` when the original `ItemStack` should drop instead of the simulated loot table.
- `onClimateChanged(...)`, `tick(...)`, `addJadeInfo(...)`: Optional lifecycle and Jade tooltip hooks.
