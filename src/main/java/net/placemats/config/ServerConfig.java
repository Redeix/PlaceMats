package net.placemats.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.placemats.compat.tfc.TFCItemSize;
import net.placemats.compat.tfc.TFCItemWeight;

public class ServerConfig  {

    public final ForgeConfigSpec.BooleanValue consumeCabinetMakerMaterials;

    public final ForgeConfigSpec.IntValue placeMatSlots;
    public final ForgeConfigSpec.IntValue placeMatStackSize;
    public final ForgeConfigSpec.IntValue storageRackSlots;
    public final ForgeConfigSpec.IntValue storageRackStackSize;
    public final ForgeConfigSpec.IntValue largeShelfSlots;
    public final ForgeConfigSpec.IntValue largeShelfStackSize;
    public final ForgeConfigSpec.IntValue doubleShelfSlots;
    public final ForgeConfigSpec.IntValue doubleShelfStackSize;
    public final ForgeConfigSpec.IntValue coffeeTableSlots;
    public final ForgeConfigSpec.IntValue coffeeTableStackSize;
    public final ForgeConfigSpec.IntValue diningTableSlots;
    public final ForgeConfigSpec.IntValue diningTableStackSize;

    public final ForgeConfigSpec.EnumValue<TFCItemSize> placeMatMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> placeMatMaxWeight;
    public final ForgeConfigSpec.EnumValue<TFCItemSize> storageRackMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> storageRackMaxWeight;
    public final ForgeConfigSpec.EnumValue<TFCItemSize> largeShelfMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> largeShelfMaxWeight;
    public final ForgeConfigSpec.EnumValue<TFCItemSize> doubleShelfMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> doubleShelfMaxWeight;
    public final ForgeConfigSpec.EnumValue<TFCItemSize> coffeeTableMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> coffeeTableMaxWeight;
    public final ForgeConfigSpec.EnumValue<TFCItemSize> diningTableMaxSize;
    public final ForgeConfigSpec.EnumValue<TFCItemWeight> diningTableMaxWeight;

    ServerConfig(ForgeConfigSpec.Builder builder) {

        builder.push("Cabinetmaker's Table");
        consumeCabinetMakerMaterials = builder
                .comment("\nWhether the cabinetmaker's table consumes actual material items instead of using ghost items. (Default: false)")
                .define("Consume Cabinetmaker's Table Materials", false);

        builder.pop().push("Storage Limits");
        placeMatSlots = builder
                .comment("\nHow many individual item stacks can be placed in a basic place mat. (Default: 18)")
                .defineInRange("Place Mat Slots", 18, 1, 64);
        placeMatStackSize = builder
                .comment("\nMax stack size allowed in a basic place mat slot. (Default: 64)")
                .defineInRange("Place Mat Stack Size", 64, 1, 64);
        storageRackSlots = builder
                .comment("\n\nHow many individual item stacks can be placed in a storage rack. (Default: 18)")
                .defineInRange("Storage Rack Slots", 18, 1, 64);
        storageRackStackSize = builder
                .comment("\nMax stack size allowed in a storage rack slot. (Default: 64)")
                .defineInRange("Storage Rack Stack Size", 64, 1, 64);
        largeShelfSlots = builder
                .comment("\n\nHow many individual item stacks can be placed in a large shelf. (Default: 18)")
                .defineInRange("Large Shelf Slots", 18, 1, 64);
        largeShelfStackSize = builder
                .comment("\nnMax stack size allowed in a large shelf slot. (Default: 64)")
                .defineInRange("Large Shelf Stack Size", 64, 1, 64);
        doubleShelfSlots = builder
                .comment("\n\nHow many individual item stacks can be placed in a double shelf. (Default: 18)")
                .defineInRange("Double Shelf Slots", 18, 1, 64);
        doubleShelfStackSize = builder
                .comment("\nMax stack size allowed in a double shelf slot. (Default: 64)")
                .defineInRange("Double Shelf Stack Size", 64, 1, 64);
        coffeeTableSlots = builder
                .comment("\n\nHow many individual item stacks can be placed in a coffee table. (Default: 18)")
                .defineInRange("Coffee Table Slots", 18, 1, 64);
        coffeeTableStackSize = builder
                .comment("\nMax stack size allowed in a coffee table slot. (Default: 64)")
                .defineInRange("Coffee Table Stack Size", 64, 1, 64);
        diningTableSlots = builder
                .comment("\n\nHow many individual item stacks can be placed in a dining table. (Default: 18)")
                .defineInRange("Dining Table Slots", 18, 1, 64);
        diningTableStackSize = builder
                .comment("\nMax stack size allowed in a dining table slot. (Default: 64)")
                .defineInRange("Dining Table Stack Size", 64, 1, 64);

        builder.pop().push("TFC Size & Weight Limits (If TerraFirmaCraft is installed)");
        placeMatMaxSize = builder
                .comment("\nMaximum TFC item size allowed in a basic place mat. (Default: HUGE)")
                .defineEnum("Place Mat Max Size", TFCItemSize.HUGE);
        placeMatMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed in a basic place mat. (Default: VERY_HEAVY)")
                .defineEnum("Place Mat Max Weight", TFCItemWeight.VERY_HEAVY);
        storageRackMaxSize = builder
                .comment("\n\nMaximum TFC item size allowed in a storage rack. (Default: HUGE)")
                .defineEnum("Storage Rack Max Size", TFCItemSize.HUGE);
        storageRackMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed in a storage rack. (Default: VERY_HEAVY)")
                .defineEnum("Storage Rack Max Weight", TFCItemWeight.VERY_HEAVY);
        largeShelfMaxSize = builder
                .comment("\n\nMaximum TFC item size allowed in a large shelf. (Default: HUGE)")
                .defineEnum("Large Shelf Max Size", TFCItemSize.HUGE);
        largeShelfMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed in a large shelf. (Default: VERY_HEAVY)")
                .defineEnum("Large Shelf Max Weight", TFCItemWeight.VERY_HEAVY);
        doubleShelfMaxSize = builder
                .comment("\n\nMaximum TFC item size allowed in a double shelf. (Default: HUGE)")
                .defineEnum("Double Shelf Max Size", TFCItemSize.HUGE);
        doubleShelfMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed in a double shelf. (Default: VERY_HEAVY)")
                .defineEnum("Double Shelf Max Weight", TFCItemWeight.VERY_HEAVY);
        coffeeTableMaxSize = builder
                .comment("\n\nMaximum TFC item size allowed on a coffee table. (Default: HUGE)")
                .defineEnum("Coffee Table Max Size", TFCItemSize.HUGE);
        coffeeTableMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed on a coffee table. (Default: VERY_HEAVY)")
                .defineEnum("Coffee Table Max Weight", TFCItemWeight.VERY_HEAVY);
        diningTableMaxSize = builder
                .comment("\n\nMaximum TFC item size allowed on a dining table. (Default: HUGE)")
                .defineEnum("Dining Table Max Size", TFCItemSize.HUGE);
        diningTableMaxWeight = builder
                .comment("\nMaximum TFC item weight allowed on a dining table. (Default: VERY_HEAVY)")
                .defineEnum("Dining Table Max Weight", TFCItemWeight.VERY_HEAVY);
        builder.pop();
    }
}
