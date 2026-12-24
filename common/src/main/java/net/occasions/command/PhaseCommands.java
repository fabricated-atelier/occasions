package net.occasions.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.occasions.OccasionsMain;
import net.occasions.command.util.CommandProvider;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class PhaseCommands implements CommandProvider {
    private static final SimpleCommandExceptionType ERROR_INVALID_DIMENSION = new SimpleCommandExceptionType(Component.translatable("commands.occasions.dimension.invalid"));
    private static final SuggestionProvider<CommandSourceStack> CURRENT_TIME_SUGGESTION = (context, builder) -> {
        ServerLevel level = context.getSource().getLevel();
        builder.suggest(String.valueOf(level.getGameTime()));
        return builder.buildFuture();
    };


    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection) {
        CommandProvider.getOrCreateBaseNode(dispatcher).addChild(
                literal("phase")
                        .then(literal("schedule")
                                .then(argument("type", ResourceArgument.resource(context, OccasionsMain.OCCASIONS_REGISTRY_KEY))
                                        .then(argument("startTime", LongArgumentType.longArg(-1))
                                                .suggests(CURRENT_TIME_SUGGESTION)
                                                .then(argument("duration", LongArgumentType.longArg(0))
                                                        .executes(PhaseCommands::scheduleNewPhase)
                                                )
                                        )

                                )
                        )
                        .then(literal("info")
                                .then(argument("dimension", DimensionArgument.dimension())
                                        .executes(PhaseCommands::printInfo)
                                )
                        ).build()
        );
    }

    private static int printInfo(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSystemMessage(Component.literal("executed command is in development"));

        return 1;
    }

    private static int scheduleNewPhase(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        context.getSource().sendSystemMessage(Component.literal("executed command is in development"));
        throw ERROR_INVALID_DIMENSION.create();
        // return 1;
    }
}
