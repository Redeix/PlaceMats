package net.placemats.common.data.resource;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.phys.Vec2;
import net.placemats.PlaceMatMain;
import net.placemats.common.data.resource.DefinitionManager.PlaceMatDefinition;
import net.placemats.compat.tfc.TFCCompat;
import org.joml.Vector3f;

/**
 * Default placement definitions for special items.
 */
public final class DefaultPlaceMatDefinitions {

    public static final ResourceLocation DEFAULT_BUCKET_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "render/minecraft/iron_bucket");
    public static final ResourceLocation DEFAULT_POTION_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "render/bottles/potionpotion_bottle");
    public static final ResourceLocation DEFAULT_SPLASH_POTION_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "render/bottles/splashsplash_bottle");
    public static final ResourceLocation DEFAULT_LINGERING_POTION_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "render/bottles/lingeringlingering_bottle");
    public static final ResourceLocation TFC_INGOT_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "special/tfc_ingot");
    public static final ResourceLocation TFC_DOUBLE_INGOT_MODEL = ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "special/tfc_double_ingot");

    public static final PlaceMatDefinition DEFAULT_BUCKET = new PlaceMatDefinition(
            new Vec2(5 / 16f, 5 / 16f),
            DEFAULT_BUCKET_MODEL,
            null,
            1f,
            false,
            6 / 16f,
            true,
            true,
            1,
            false,
            "1",
            Map.of(),
            new Vector3f(0, -0.26f, 0.075f),
            null,
            false,
            false,
            false,
            null,
            List.of()
    );

    public static final PlaceMatDefinition DEFAULT_POTION = createDefaultPotion(DEFAULT_POTION_MODEL);
    public static final PlaceMatDefinition DEFAULT_SPLASH_POTION = createDefaultPotion(DEFAULT_SPLASH_POTION_MODEL);
    public static final PlaceMatDefinition DEFAULT_LINGERING_POTION = createDefaultPotion(DEFAULT_LINGERING_POTION_MODEL);

    public static final PlaceMatDefinition TFC_INGOT = new PlaceMatDefinition(
            new Vec2(0.188f, 0.188f),
            TFC_INGOT_MODEL,
            null,
            0.9f,
            false,
            0.11f,
            true,
            true,
            64,
            false,
            null,
            Map.of(),
            new Vector3f(-0.116f, 0f, -0.639f),
            null,
            false,
            false,
            false,
            null,
            List.of()
    );

    public static final PlaceMatDefinition TFC_DOUBLE_INGOT = new PlaceMatDefinition(
            new Vec2(0.282f, 0.282f),
            TFC_DOUBLE_INGOT_MODEL,
            null,
            0.9f,
            false,
            0.141f,
            true,
            true,
            64,
            false,
            null,
            Map.of(),
            new Vector3f(-0.073f, 0f, -0.594f),
            null,
            false,
            false,
            false,
            null,
            List.of()
    );

    public static final PlaceMatDefinition DEFAULT_CAKE = new PlaceMatDefinition(
            new Vec2(0.45f, 0.45f),
            null,
            null,
            0.5f,
            false,
            0.25f,
            true,
            true,
            1,
            false,
            null,
            Map.of(),
            null,
            null,
            true,
            true,
            true,
            null,
            List.of()
    );

    public static final PlaceMatDefinition DEFAULT_CAKE_ROTTEN = new PlaceMatDefinition(
            new Vec2(0.45f, 0.45f),
            null,
            null,
            0.5f,
            false,
            0.25f,
            true,
            true,
            1,
            false,
            null,
            Map.of(-1, 0x6062D300),
            null,
            null,
            true,
            true,
            true,
            null,
            List.of()
    );

    private DefaultPlaceMatDefinitions() {}

    private static PlaceMatDefinition createDefaultPotion(ResourceLocation model) {
        return new PlaceMatDefinition(
                new Vec2(3 / 16f, 3 / 16f),
                model,
                null,
                1.2f,
                false,
                0.24f,
                true,
                true,
                1,
                false,
                null,
                Map.of(),
                null,
                null,
                false,
                false,
                false,
                null,
                List.of()
        );
    }

    public static boolean isNotVirtualModel(ResourceLocation loc) {
        return !TFC_INGOT_MODEL.equals(loc) && !TFC_DOUBLE_INGOT_MODEL.equals(loc);
    }

    public static void registerModels(Consumer<ResourceLocation> consumer) {
        consumer.accept(DEFAULT_BUCKET_MODEL);
        consumer.accept(DEFAULT_POTION_MODEL);
        consumer.accept(DEFAULT_SPLASH_POTION_MODEL);
        consumer.accept(DEFAULT_LINGERING_POTION_MODEL);
    }

    public static PlaceMatDefinition get(Item item) {
        return get(new ItemStack(item));
    }

    public static PlaceMatDefinition get(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof BucketItem || item instanceof MilkBucketItem) {
            return DEFAULT_BUCKET;
        }
        if (item instanceof LingeringPotionItem) {
            return DEFAULT_LINGERING_POTION;
        }
        if (item instanceof SplashPotionItem) {
            return DEFAULT_SPLASH_POTION;
        }
        if (item instanceof PotionItem) {
            return DEFAULT_POTION;
        }
        if (TFCCompat.INSTANCE.isDoubleIngot(stack)) {
            return TFC_DOUBLE_INGOT;
        }
        if (TFCCompat.INSTANCE.isIngot(stack)) {
            return TFC_INGOT;
        }
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof CakeBlock) {
            return TFCCompat.INSTANCE.isRotten(stack) ? DEFAULT_CAKE_ROTTEN : DEFAULT_CAKE;
        }
        return standardDefault(item);
    }

    public static PlaceMatDefinition standardDefault(Item item) {
        boolean isBlock = item instanceof BlockItem;
        boolean isFood = item.isEdible();
        boolean flat = !isBlock || isFood;
        float scale = flat ? 0.375f : 0.5f;
        float size = flat ? 0.1875f : 0.25f;
        return new PlaceMatDefinition(new Vec2(size, size), null, null, scale, flat, null, true, true, 64, false, null, Map.of(), null, null, false, false, false, null, List.of());
    }
}
