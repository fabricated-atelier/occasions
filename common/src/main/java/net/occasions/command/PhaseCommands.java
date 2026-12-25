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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.occasions.OccasionsMain;
import net.occasions.command.util.CommandProvider;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionType;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class PhaseCommands implements CommandProvider {
    private static final SimpleCommandExceptionType ERROR_TIME_RANGE_INTERSECTION = new SimpleCommandExceptionType(Component.translatable("commands.occasions.error.time_intersects"));
    private static final SimpleCommandExceptionType ERROR_TIME_IN_PAST = new SimpleCommandExceptionType(Component.translatable("commands.occasions.error.time_past"));
    private static final SimpleCommandExceptionType ERROR_NO_ENTRY = new SimpleCommandExceptionType(Component.translatable("commands.occasions.error.no_entry"));
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_CURRENT_TIME = (context, builder) -> {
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
                                                .suggests(SUGGEST_CURRENT_TIME)
                                                .then(argument("duration", LongArgumentType.longArg(1))
                                                        .executes(executeContext -> {
                                                            OccasionType type = ResourceArgument.getResource(executeContext, "type", OccasionsMain.OCCASIONS_REGISTRY_KEY).value();
                                                            long startTime = LongArgumentType.getLong(executeContext, "startTime");
                                                            long duration = LongArgumentType.getLong(executeContext, "duration");
                                                            return PhaseCommands.scheduleNewPhase(executeContext, type, startTime, duration);
                                                        })
                                                )
                                        )
                                )
                        )
                        .then(literal("clear")
                                .executes(PhaseCommands::clearAll)
                                .then(argument("time", LongArgumentType.longArg(-1))
                                        .suggests(SUGGEST_CURRENT_TIME)
                                        .executes(executeContext -> {
                                            long time = LongArgumentType.getLong(executeContext, "time");
                                            return PhaseCommands.clearByTime(executeContext, time, null);
                                        })
                                        .then(argument("dimension", DimensionArgument.dimension())
                                                .executes(executeContext -> {
                                                    long time = LongArgumentType.getLong(executeContext, "time");
                                                    ServerLevel dimension = DimensionArgument.getDimension(executeContext, "dimension");
                                                    return PhaseCommands.clearByTime(executeContext, time, dimension);
                                                })
                                        )
                                )
                        )
                        .then(literal("info")
                                .then(argument("dimension", DimensionArgument.dimension())
                                        .executes(executeContext -> {
                                            ServerLevel dimension = DimensionArgument.getDimension(executeContext, "dimension");
                                            return PhaseCommands.printAllDimension(executeContext, dimension);
                                        })
                                        .then(argument("time", LongArgumentType.longArg(-1))
                                                .suggests(SUGGEST_CURRENT_TIME)
                                                .executes(executeContext -> {
                                                    ServerLevel dimension = DimensionArgument.getDimension(executeContext, "dimension");
                                                    long time = LongArgumentType.getLong(executeContext, "time");
                                                    return PhaseCommands.printSingleDimension(executeContext, dimension, time);
                                                })
                                        )
                                )
                        ).build()
        );
    }

    private static int clearByTime(CommandContext<CommandSourceStack> context, long time, @Nullable ServerLevel dimension) throws CommandSyntaxException {
        ServerLevel level = dimension != null ? dimension : context.getSource().getLevel();

        if (!OccasionManager.removeIf(level, occasionEntry -> occasionEntry.isActive(time))) {
            throw ERROR_NO_ENTRY.create();
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.occasions.success.clear", 1), true);
        return 1;
    }

    private static int clearAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerLevel level = context.getSource().getLevel();
        int size = OccasionManager.size(level);
        if (size <= 0) {
            throw ERROR_NO_ENTRY.create();
        }
        OccasionManager.clear(level);
        context.getSource().sendSuccess(() -> Component.translatable("commands.occasions.success.clear", size), true);
        return size;
    }

    private static int printSingleDimension(CommandContext<CommandSourceStack> context, ServerLevel dimension, long time) throws CommandSyntaxException {
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(OccasionManager.getData(dimension), time);
        activeEntry.ifPresent(occasionEntry -> {
            Optional<String> typeName = occasionEntry.type().getRegisteredNameIfPresent();
            if (typeName.isEmpty()) return;
            MutableComponent typeNameComponent = Component.empty();
            typeNameComponent.append(Component.translatable("commands.occasions.print.type")).append(Component.translatable(typeName.get()));
            context.getSource().sendSuccess(() -> typeNameComponent, false);
            MutableComponent typeTimeComponent = Component.empty();
            typeTimeComponent.append(Component.translatable("commands.occasions.print.time", occasionEntry.startTime(), occasionEntry.duration()));
            context.getSource().sendSuccess(() -> typeTimeComponent, false);
        });
        throw ERROR_NO_ENTRY.create();
    }

    private static int printAllDimension(CommandContext<CommandSourceStack> context, ServerLevel dimension) throws CommandSyntaxException {
        context.getSource().sendSystemMessage(Component.literal("executed command is in development"));
        List<OccasionEntry> entries = OccasionManager.getFilteredEntries(dimension, occasionEntry -> occasionEntry.getType().isAllowedIn(dimension));
        if (entries.isEmpty()) throw ERROR_NO_ENTRY.create();
        context.getSource().sendSuccess(() -> Component.translatable("commands.occasions.print.header", entries.size()), false);

        for (OccasionEntry entry : entries) {
            Optional<String> typeName = entry.type().getRegisteredNameIfPresent();
            if (typeName.isEmpty()) continue;
            MutableComponent typeNameComponent = Component.empty();
            typeNameComponent.append(Component.translatable("commands.occasions.print.type")).append(Component.translatable(typeName.get()));
            context.getSource().sendSuccess(() -> typeNameComponent, false);
            MutableComponent typeTimeComponent = Component.empty();
            typeTimeComponent.append(Component.translatable("commands.occasions.print.time", entry.startTime(), entry.duration()));
            context.getSource().sendSuccess(() -> typeTimeComponent, false);
        }
        return entries.size();
    }

    private static int scheduleNewPhase(CommandContext<CommandSourceStack> context, OccasionType type, long startTime, long duration) throws CommandSyntaxException {
        ServerLevel level = context.getSource().getLevel();
        OccasionEntry entry = OccasionEntry.of(level, type, startTime, duration);
        if (entry.getEndTime() <= level.getGameTime()) {
            throw ERROR_TIME_IN_PAST.create();
        }
        if (!OccasionManager.add(level, entry)) {
            throw ERROR_TIME_RANGE_INTERSECTION.create();
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.occasions.success.entry_created"), true);
        return 1;
    }
}
