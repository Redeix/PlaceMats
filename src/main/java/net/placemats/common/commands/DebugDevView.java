package net.placemats.common.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.literal;

public class DebugDevView {
    public static boolean ENABLED = false;

    public static void register(LiteralArgumentBuilder<CommandSourceStack> parent) {
        parent.then(
                literal("devview")
                        .executes(ctx -> {
                            ENABLED = !ENABLED;
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("place_mats.command.debug_dev_view.switch", ENABLED),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        })
        );
    }
}
