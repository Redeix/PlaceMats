package net.placemats.common.data;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.placemats.common.commands.*;

import static net.minecraft.commands.Commands.literal;

public class PlaceMatCommands {

    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> debug = literal("debug")
                .requires(c -> c.hasPermission(2));

        // Register server-side commands.

        dispatcher.register(literal("placemats").then(debug));
    }

    public static void registerClient(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> debug = literal("debug");

        // Register client-side debug commands.
        DebugDevView.register(debug);

        dispatcher.register(literal("placemats").then(debug));
    }
}
