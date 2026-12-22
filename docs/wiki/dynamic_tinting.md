# Dynamic Texturing & Tinting Integration Guide

This guide explains how mod authors can integrate their custom blocks with the dynamic texturing and tinting system used by Place Mats' Cabinetmaker's Table.

---

### Overview

When a block supports dynamic texturing and tinting:
- Players can place it in the **Cabinetmaker's Table** to swap its texture materials and apply custom **ARGB color tints** per texture layer. This information is saved in the block as NBT values, instead of creating any new blocks.
- Place Mats automatically wraps registered `IDynamicTexturedBlock` models at bake time, remapping textures and applying color tints across blockstate models, item inventory models, and in-world blocks without custom model loaders.

---

### Method 1: Direct Integration

Add Place Mats as a compile-time dependency and implement the provided interfaces.

#### 1. Implement `IDynamicTexturedBlock` on your `Block`

```java
...
import net.placemats.common.block.IDynamicTexturedBlock;

public class MyCustomBlock extends Block implements EntityBlock, IDynamicTexturedBlock {

    public MyCustomBlock(Properties properties) {
        super(properties);
    }

    // Number of remappable texture slots (1 to 5)
    @Override
    public int getTextureKeyCount() {
        return 2;
    }

    // Matches texture variable names in model JSON
    @Override
    public List<String> getTextureKeys() {
        return List.of("base", "trim");
    }

    @Override
    public ResourceLocation getDefaultTexture(String key) {
        if ("trim".equals(key)) {
            return ResourceLocation.fromNamespaceAndPath("mymod", "block/custom_trim");
        }
        return ResourceLocation.fromNamespaceAndPath("mymod", "block/custom_base");
    }

    // Translation keys are provided for each texture slot to tell the player which material they are changing out.
    @Override
    public Component getTextureKeyName(int keyIndex) {
        return keyIndex == 1
            ? Component.translatable("gui.mymod.slot.trim")
            : Component.translatable("gui.mymod.slot.base");
    }

    // v==== NBT Persistence ====v

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        onDynamicBlockPlacedBy(level, pos, stack);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return getDynamicCloneItemStack(super.getCloneItemStack(level, pos, state), level, pos);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        applyDynamicDrops(drops, params, this);
        return drops;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MyCustomBlockEntity(pos, state);
    }
}
```

#### 2. Create or Update your `BlockEntity`

Extend `DynamicTexturedBlockEntity` for client syncing, and `ModelData` handling:

```java
...
import net.placemats.common.blockentity.DynamicTexturedBlockEntity;

public class CustomBlockEntity extends DynamicTexturedBlockEntity {

    public CustomBlockEntity(BlockPos pos, BlockState state) {
        super(MyBlockEntities.MY_CUSTOM_BE.get(), pos, state);
    }
}
```

> **Note**: If your BlockEntity already extends another class, implement `IDynamicTexturedBlockEntity` directly and set `saveAdditional`, `load`, and `getModelData` using the default interface helper methods.

#### 3. Client Setup

Static colors and textures bake directly into chunk meshes. For animated colors and emissivity, register the generic `DynamicBlockEntityRenderer`:

```java
@Mod.EventBusSubscriber(modid = "mymod", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
            MyBlockEntities.MY_CUSTOM_BE.get(),
            DynamicBlockEntityRenderer::new
        );
    }
}
```

#### 4. Model JSON Format

Ensure your block model JSON files reference texture keys that match `getTextureKeys()`, and make sure to set the render type to `translucent` to support materials with transluceny such as stained-glass and alpha tinting. If you don't want to support translucent materials than you can set the render type to `cutout` to support textures like glass:

```json
{
  "render_type": "minecraft:translucent",
  "textures": {
    "base": "mymod:block/custom_base",
    "trim": "mymod:block/custom_trim",
    "particle": "#base"
  },
  ...
}
```

---

### Method 2: Optional Integration

If you do not want your mod to hard depend on Place Mats at compile or runtime, you can implement support using conditional classloading or NBT data tags.

#### 1. Conditional Class Loading

Keep Place Mats-specific implementations in separate classes and load them only if Place Mats is present:

```java
if (ModList.get().isLoaded("place_mats")) {
    PlaceMatsCompat.registerCompat();
}
```

#### 2. NBT Structure Reference

Dynamic textures and colors are stored in the `ItemStack` and `BlockEntity` root `CompoundTag` with the following format:

- **`DynamicTextures` (`CompoundTag`)**:
  - Keys: Texture slot identifiers (ex. `"0"`, `"base"`).
  - Values: `String` representing the `ResourceLocation` (ex. `"minecraft:block/oak_planks"`).

- **`DynamicColors` (`CompoundTag`)**:
  - Keys: Texture slot identifiers (ex. `"0"`, `"base"`).
  - Values: `Int` (32-bit ARGB, ex. `0xFF3AB3DA`).

##### Example Item NBT:
```snbt
{
  DynamicTextures: {
    base: "minecraft:block/spruce_planks",
    trim: "minecraft:block/gold_block"
  },
  DynamicColors: {
    base: -16777216,
    trim: 7859340
  }
}
```

##### Item Helper without Hard Dependency:
```java
public class SoftCompatUtils {

    public static void setDynamicTexture(ItemStack stack, String slotKey, String textureLocation) {
        CompoundTag tag = stack.getOrCreateTagElement("DynamicTextures");
        tag.putString(slotKey, textureLocation);
    }

    public static void setDynamicColor(ItemStack stack, String slotKey, int argbColor) {
        CompoundTag tag = stack.getOrCreateTagElement("DynamicColors");
        tag.putInt(slotKey, argbColor);
    }
}
```

---

### Checklist for Compatibility

If it helps, use this checklist to make sure you have covered everything needed for compat. Thank you for working with Place Mats!

- [ ] `Block` class implements `IDynamicTexturedBlock`.
- [ ] Model JSON textures have their keys exposed in your `Block` class.
- [ ] BlockEntity stores and synchronizes `DynamicTextures` and `DynamicColors` tags.
- [ ] Pick-block and drops preserve NBT via `applyDynamicDataToItemStack` / `applyDynamicDrops`. (Optional if you don't want to preserve material changes on broken blocks, but not recommended.)
- [ ] `DynamicBlockEntityRenderer` registered on the client for animated tint rendering.
- [ ] Add the `place_mats:dynamic_materials` block and item tags for recipe preview support.
