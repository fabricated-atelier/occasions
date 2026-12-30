package net.occasions.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.Vec3;
import net.occasions.command.util.CommandProvider;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierLoader;
import net.occasions.modifier.ModifierInstance;
import net.occasions.modifier.Modifiers;
import net.occasions.network.ModifierSync;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionType;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class ModifierCommands implements CommandProvider {
    private static final DynamicCommandExceptionType ERROR_UNKNOWN = new DynamicCommandExceptionType(id -> Component.translatable("commands.occasions.modifier.error.unknown", String.valueOf(id)));
    private static final Dynamic2CommandExceptionType ERROR_UNSUPPORTED = new Dynamic2CommandExceptionType((id, type) -> Component.translatable("commands.occasions.modifier.error.unsupported", String.valueOf(id), type));
    private static final DynamicCommandExceptionType ERROR_NONE_FITTING = new DynamicCommandExceptionType(type -> Component.translatable("commands.occasions.modifier.error.none_fitting", type));
    private static final Dynamic2CommandExceptionType ERROR_LEVEL = new Dynamic2CommandExceptionType((id, maxLevel) -> Component.translatable("commands.occasions.modifier.error.level", String.valueOf(id), maxLevel));
    private static final DynamicCommandExceptionType ERROR_NO_TARGETS = new DynamicCommandExceptionType(id -> Component.translatable("commands.occasions.modifier.error.no_targets", String.valueOf(id)));
    private static final SimpleCommandExceptionType ERROR_NOT_MODIFIED = new SimpleCommandExceptionType(Component.translatable("commands.occasions.modifier.error.not_modified"));
    private static final SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(Component.translatable("commands.occasions.modifier.error.empty"));

    private static final int MAX_SUGGESTED_LEVELS = 20;

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_FOR_ENTITY = (context, builder) -> {
        EntityType<?> type = ResourceArgument.getSummonableEntityType(context, "entity").value();
        return SharedSuggestionProvider.suggestResource(getIds(modifier -> modifier.supports(type)), builder);
    };
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_FOR_TARGETS = (context, builder) -> {
        List<EntityType<?>> types = EntityArgument.getOptionalEntities(context, "targets").stream().filter(Mob.class::isInstance).<EntityType<?>>map(Entity::getType).distinct().toList();
        return SharedSuggestionProvider.suggestResource(getIds(modifier -> types.stream().anyMatch(modifier::supports)), builder);
    };
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_LEVEL = (context, builder) -> {
        int maxLevel = ModifierLoader.getModifier(IdentifierArgument.getId(context, "modifier")).map(Modifier::maxLevel).orElse(0);
        return SharedSuggestionProvider.suggest(IntStream.rangeClosed(1, Math.min(maxLevel, MAX_SUGGESTED_LEVELS)).mapToObj(String::valueOf), builder);
    };

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection) {
        CommandProvider.getOrCreateBaseNode(dispatcher).addChild(
                literal("modifier")
                        .then(literal("summon")
                                .then(argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                        .suggests(SuggestionProviders.cast(SuggestionProviders.SUMMONABLE_ENTITIES))
                                        .executes(executeContext -> summon(executeContext, null, null, executeContext.getSource().getPosition()))
                                        .then(argument("modifier", IdentifierArgument.id())
                                                .suggests(SUGGEST_FOR_ENTITY)
                                                .executes(executeContext -> summon(executeContext, IdentifierArgument.getId(executeContext, "modifier"), null, executeContext.getSource().getPosition()))
                                                .then(argument("level", IntegerArgumentType.integer(1))
                                                        .suggests(SUGGEST_LEVEL)
                                                        .executes(executeContext -> summon(executeContext, IdentifierArgument.getId(executeContext, "modifier"), IntegerArgumentType.getInteger(executeContext, "level"), executeContext.getSource().getPosition()))
                                                        .then(argument("pos", Vec3Argument.vec3())
                                                                .executes(executeContext -> summon(executeContext, IdentifierArgument.getId(executeContext, "modifier"), IntegerArgumentType.getInteger(executeContext, "level"), Vec3Argument.getVec3(executeContext, "pos")))
                                                        )
                                                )
                                        )
                                )
                        )
                        .then(literal("apply")
                                .then(argument("targets", EntityArgument.entities())
                                        .then(argument("modifier", IdentifierArgument.id())
                                                .suggests(SUGGEST_FOR_TARGETS)
                                                .executes(executeContext -> apply(executeContext, null))
                                                .then(argument("level", IntegerArgumentType.integer(1))
                                                        .suggests(SUGGEST_LEVEL)
                                                        .executes(executeContext -> apply(executeContext, IntegerArgumentType.getInteger(executeContext, "level")))
                                                )
                                        )
                                )
                        )
                        .then(literal("clear")
                                .then(argument("targets", EntityArgument.entities())
                                        .executes(ModifierCommands::clear)
                                )
                        )
                        .then(literal("info")
                                .then(argument("target", EntityArgument.entity())
                                        .executes(ModifierCommands::info)
                                )
                        )
                        .then(literal("list")
                                .executes(executeContext -> list(executeContext, null))
                                .then(argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                                        .suggests(SuggestionProviders.cast(SuggestionProviders.SUMMONABLE_ENTITIES))
                                        .executes(executeContext -> list(executeContext, ResourceArgument.getResource(executeContext, "entity", Registries.ENTITY_TYPE).value()))
                                )
                        ).build()
        );
    }

    private static int summon(CommandContext<CommandSourceStack> context, @Nullable Identifier requestedId, @Nullable Integer level, Vec3 pos) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Holder.Reference<EntityType<?>> type = ResourceArgument.getSummonableEntityType(context, "entity");
        RandomSource random = source.getLevel().getRandom();
        Optional<Holder<OccasionType>> occasion = OccasionManager.getActiveEntry(source.getLevel(), OccasionManager.getData(source.getLevel())).map(OccasionEntry::type);
        Identifier id = requestedId != null ? requestedId : ModifierLoader.pickModifier(type.value(), source.getLevel().dimension(), occasion, random).orElseThrow(() -> ERROR_NONE_FITTING.create(type.value().getDescription()));
        Modifier modifier = getModifier(id, level);
        if (!modifier.supports(type.value())) {
            throw ERROR_UNSUPPORTED.create(id, type.value().getDescription());
        }
        if (!(SummonCommand.createEntity(source, type, pos, new CompoundTag(), true) instanceof Mob mob)) {
            throw ERROR_UNSUPPORTED.create(id, type.value().getDescription());
        }
        applyModifier(mob, id, modifier, level);
        source.sendSuccess(() -> Component.translatable("commands.summon.success", mob.getDisplayName()), true);
        return 1;
    }

    private static int apply(CommandContext<CommandSourceStack> context, @Nullable Integer level) throws CommandSyntaxException {
        Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");
        Identifier id = IdentifierArgument.getId(context, "modifier");
        Modifier modifier = getModifier(id, level);
        int applied = 0;
        for (Entity target : targets) {
            if (target instanceof Mob mob && modifier.supports(mob.getType())) {
                applyModifier(mob, id, modifier, level);
                applied++;
            }
        }
        if (applied == 0) {
            throw ERROR_NO_TARGETS.create(id);
        }
        int count = applied;
        int skipped = targets.size() - applied;
        context.getSource().sendSuccess(() -> skipped > 0
                ? Component.translatable("commands.occasions.modifier.apply.skipped", idComponent(id, modifier), count, skipped)
                : Component.translatable("commands.occasions.modifier.apply.success", idComponent(id, modifier), count), true);
        return applied;
    }

    private static int clear(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        int cleared = 0;
        for (Entity target : EntityArgument.getEntities(context, "targets")) {
            if (target instanceof Mob mob && Modifiers.get(mob).isPresent()) {
                Modifiers.clear(mob);
                ModifierSync.onModifierChanged(mob);
                cleared++;
            }
        }
        if (cleared == 0) {
            throw ERROR_NOT_MODIFIED.create();
        }
        int count = cleared;
        context.getSource().sendSuccess(() -> Component.translatable("commands.occasions.modifier.clear.success", count), true);
        return cleared;
    }

    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Entity target = EntityArgument.getEntity(context, "target");
        Optional<ModifierInstance> instance = Modifiers.get(target);
        if (instance.isEmpty() || !(target instanceof Mob mob)) {
            throw ERROR_NOT_MODIFIED.create();
        }
        Identifier id = instance.get().id();
        int level = instance.get().level();
        Optional<Modifier> modifier = ModifierLoader.getModifier(id);
        source.sendSuccess(() -> modifier
                .map(loaded -> Component.translatable("commands.occasions.modifier.info.modifier", mob.getDisplayName(), idComponent(id, loaded), level, loaded.maxLevel()))
                .orElseGet(() -> Component.translatable("commands.occasions.modifier.info.missing", mob.getDisplayName(), id.toString(), level)), false);
        for (Map.Entry<Holder<Attribute>, List<AttributeModifier>> entry : Modifiers.getAttributes(mob).entrySet()) {
            for (AttributeModifier attributeModifier : entry.getValue()) {
                source.sendSuccess(() -> attributeComponent(entry.getKey(), attributeModifier), false);
            }
        }
        if (mob.isPersistenceRequired()) {
            source.sendSuccess(() -> Component.translatable("commands.occasions.modifier.info.persistent"), false);
        }
        return level;
    }

    private static int list(CommandContext<CommandSourceStack> context, @Nullable EntityType<?> type) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<Identifier> ids = getIds(modifier -> type == null || modifier.supports(type));
        if (ids.isEmpty()) {
            throw type == null ? ERROR_EMPTY.create() : ERROR_NONE_FITTING.create(type.getDescription());
        }
        Optional<Holder<OccasionType>> occasion = OccasionManager.getActiveEntry(source.getLevel(), OccasionManager.getData(source.getLevel())).map(OccasionEntry::type);
        int totalWeight = ids.stream().map(ModifierLoader.allModifiers()::get).filter(modifier -> modifier.canAppear(source.getLevel().dimension(), occasion)).mapToInt(Modifier::weight).sum();
        source.sendSuccess(() -> Component.translatable("commands.occasions.modifier.list.header", ids.size()), false);
        for (Identifier id : ids) {
            Modifier modifier = ModifierLoader.allModifiers().get(id);
            if (type == null) {
                source.sendSuccess(() -> Component.translatable("commands.occasions.modifier.list.entry", idComponent(id, modifier), modifier.weight(), modifier.maxLevel()).append(occasionsComponent(modifier)).append(dimensionsComponent(modifier)), false);
            } else {
                String chance = String.format(Locale.ROOT, "%.1f", totalWeight > 0 && modifier.canAppear(source.getLevel().dimension(), occasion) ? modifier.weight() * 100.0F / totalWeight : 0.0F);
                source.sendSuccess(() -> Component.translatable("commands.occasions.modifier.list.entry_chance", idComponent(id, modifier), modifier.weight(), modifier.maxLevel(), chance).append(occasionsComponent(modifier)).append(dimensionsComponent(modifier)), false);
            }
        }
        return ids.size();
    }

    private static void applyModifier(Mob mob, Identifier id, Modifier modifier, @Nullable Integer level) {
        Modifiers.apply(mob, id, modifier, level != null ? level : modifier.rollLevel(mob.getRandom()));
        ModifierSync.onModifierChanged(mob);
    }

    private static Modifier getModifier(Identifier id, @Nullable Integer level) throws CommandSyntaxException {
        Modifier modifier = ModifierLoader.getModifier(id).orElseThrow(() -> ERROR_UNKNOWN.create(id));
        if (level != null && level > modifier.maxLevel()) {
            throw ERROR_LEVEL.create(id, modifier.maxLevel());
        }
        return modifier;
    }

    private static List<Identifier> getIds(Predicate<Modifier> filter) {
        return ModifierLoader.allModifiers().entrySet().stream().filter(entry -> filter.test(entry.getValue())).map(Map.Entry::getKey).sorted().toList();
    }

    private static Component idComponent(Identifier id, Modifier modifier) {
        return Component.literal(id.toString()).withColor(modifier.color());
    }

    private static Component occasionsComponent(Modifier modifier) {
        return modifier.occasions()
                .map(occasions -> Component.translatable("commands.occasions.modifier.list.occasions", occasions.stream().map(Holder::getRegisteredName).collect(Collectors.joining(", "))))
                .orElseGet(Component::empty);
    }

    private static Component dimensionsComponent(Modifier modifier) {
        if (modifier.dimensions().isEmpty()) {
            return Component.empty();
        }
        return Component.translatable("commands.occasions.modifier.list.dimensions", modifier.dimensions().stream().map(dimension -> dimension.identifier().toString()).collect(Collectors.joining(", ")));
    }

    private static Component attributeComponent(Holder<Attribute> attribute, AttributeModifier modifier) {
        double amount = modifier.operation() == AttributeModifier.Operation.ADD_VALUE ? modifier.amount() : modifier.amount() * 100.0;
        String key = "attribute.modifier." + (amount < 0.0 ? "take" : "plus") + "." + modifier.operation().id();
        return Component.translatable(key, ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(amount)), Component.translatable(attribute.value().getDescriptionId()));
    }
}
