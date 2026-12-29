package net.occasions.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.core.Holder;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierEffect;
import net.occasions.data.ModifierLoader;
import net.occasions.data.ModifierTarget;
import net.occasions.data.TickEffect;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ModifierEvents {

    private static int applyCheck;

    // These names are just crappy
    public static void onServerAiStep(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        withModifier(mob, (instance, modifier) -> {
            ModifiedMob modified = (ModifiedMob) mob;
            if (modified.occasions$isSpawnPending()) {
                modified.occasions$setSpawnPending(false);
                runModifier(level, mob, instance, modifier.effects().spawn(), () -> entityContext(level, instance.level(), mob), null);
            }
            for (TickEffect tick : modifier.effects().tick()) {
                if ((mob.tickCount + mob.getId()) % tick.interval() == 0 && matches(tick.requirements(), entityContext(level, instance.level(), mob))) {
                    apply(level, mob, instance, tick.effect(), mob);
                }
            }
        });
    }

    public static void onHurt(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (applyCheck > 0) {
            return;
        }
        Entity attacker = source.getEntity();
        if (attacker instanceof Mob mob && attacker != victim) {
            withModifier(mob, (instance, modifier) -> runModifier(level, mob, instance, modifier.effects().postAttack(), () -> Enchantment.damageContext(level, instance.level(), victim, source), victim));
        }
        if (victim instanceof Mob mob) {
            withModifier(mob, (instance, modifier) -> runModifier(level, mob, instance, modifier.effects().postHurt(), () -> Enchantment.damageContext(level, instance.level(), victim, source), attacker));
        }
    }

    public static void onDeath(LivingEntity victim, DamageSource source) {
        if (victim instanceof Mob mob && mob.level() instanceof ServerLevel level) {
            withModifier(mob, (instance, modifier) -> runModifier(level, mob, instance, modifier.effects().death(), () -> Enchantment.damageContext(level, instance.level(), victim, source), source.getEntity()));
        }
    }

    public static void onKill(Entity killer, Entity victim, DamageSource source) {
        if (!(killer instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || Modifiers.get(mob).isEmpty()) {
            return;
        }
        if (victim instanceof Player) {
            mob.setPersistenceRequired();
        }
        withModifier(mob, (instance, modifier) -> runModifier(level, mob, instance, modifier.effects().kill(), () -> Enchantment.damageContext(level, instance.level(), victim, source), victim));
    }

    public static void onDropLoot(ServerLevel level, LivingEntity entity, DamageSource source, boolean playerKill) {
        if (entity instanceof Mob mob) {
            withModifier(mob, (instance, modifier) -> modifier.lootTable().ifPresent(lootTable -> mob.dropFromLootTable(level, source, playerKill, lootTable)));
        }
    }

    public static int modifyExperience(LivingEntity entity, int experience) {
        return Modifiers.get(entity)
                .flatMap(instance -> ModifierLoader.getModifier(instance.id()).map(modifier -> experience + Math.max(Math.round(modifier.experience().calculate(instance.level())), 0)))
                .orElse(experience);
    }

    private static void withModifier(Mob mob, BiConsumer<ModifierInstance, Modifier> action) {
        Modifiers.get(mob).ifPresent(instance -> ModifierLoader.getModifier(instance.id()).ifPresent(modifier -> action.accept(instance, modifier)));
    }

    private static void runModifier(ServerLevel level, Mob owner, ModifierInstance instance, List<ModifierEffect> effects, Supplier<LootContext> context, Entity other) {
        if (effects.isEmpty()) {
            return;
        }
        LootContext lootContext = context.get();
        for (ModifierEffect effect : effects) {
            if (!matches(effect.requirements(), lootContext)) {
                continue;
            }
            Entity target = effect.affected() == ModifierTarget.SELF ? owner : other;
            if (target != null) {
                apply(level, owner, instance, effect.effect(), target);
            }
        }
    }

    private static boolean matches(Optional<Holder<LootItemCondition>> requirements, LootContext context) {
        return requirements.map(requirement -> requirement.value().test(context)).orElse(true);
    }

    private static void apply(ServerLevel level, Mob owner, ModifierInstance instance, EnchantmentEntityEffect effect, Entity target) {
        applyCheck++;
        try {
            effect.apply(level, instance.level(), new EnchantedItemInUse(owner.getMainHandItem(), EquipmentSlot.MAINHAND, owner), target, target.position());
        } finally {
            applyCheck--;
        }
    }

    private static LootContext entityContext(ServerLevel level, int modifierLevel, Entity entity) {
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, modifierLevel)
                .withParameter(LootContextParams.ORIGIN, entity.position()).create(LootContextParamSets.ENCHANTED_ENTITY);
        return new LootContext.Builder(params).create(Optional.empty());
    }
}
