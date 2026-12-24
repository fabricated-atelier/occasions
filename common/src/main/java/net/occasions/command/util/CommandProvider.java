package net.occasions.command.util;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.occasions.OccasionsMain;

import static net.minecraft.commands.Commands.literal;

public interface CommandProvider {
    static CommandNode<CommandSourceStack> getOrCreateBaseNode(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandNode<CommandSourceStack> node = dispatcher.getRoot().getChild(OccasionsMain.MOD_ID);
        if (node == null) {
            node = dispatcher.register(literal(OccasionsMain.MOD_ID).requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)));
        }
        return node;
    }

    void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection);
}
