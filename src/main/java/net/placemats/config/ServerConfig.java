package net.placemats.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ServerConfig  {

    public final ForgeConfigSpec.BooleanValue consumeCabinetMakerMaterials;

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

    ServerConfig(ForgeConfigSpec.Builder builder) {

        builder.push("Cabinetmaker's Table");
        consumeCabinetMakerMaterials = builder
                .comment("\nWhether the cabinetmaker's table consumes actual material items instead of using ghost items. (Default: false)")
                .define("Consume Cabinetmaker's Table Materials", false);

        builder.pop().push("Storage Limits");
        storageRackSlots = builder
                .comment("\nHow many individual item stacks can be placed in a storage rack. (Default: 18)")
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
        builder.pop();
    }
}
