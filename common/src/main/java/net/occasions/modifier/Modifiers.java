package net.occasions.modifier;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.occasions.OccasionsMain;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierAttribute;

import java.util.List;
import java.util.Optional;

public class Modifiers {

    public static final String MODIFIER = "occasions:modifier";
    public static final String SPAWN_PENDING = "occasions:modifier_spawn_pending";

    public static Optional<ModifierInstance> get(Entity entity) {
        if (entity instanceof ModifiedMob modified) {
            return Optional.ofNullable(modified.occasions$getModifier());
        }
        return Optional.empty();
    }

    public static void apply(Mob mob, Identifier id, Modifier modifier, int level) {
        ModifiedMob modified = (ModifiedMob) mob;
        modified.occasions$setModifier(new ModifierInstance(id, level));
        modified.occasions$setColor(modifier.color());
        modified.occasions$setSpawnPending(true);
        List<ModifierAttribute> attributes = modifier.attributes();
        for (int i = 0; i < attributes.size(); i++) {
            ModifierAttribute attribute = attributes.get(i);
            AttributeInstance instance = mob.getAttribute(attribute.attribute());
            if (instance != null) {
                instance.addOrReplacePermanentModifier(new AttributeModifier(OccasionsMain.identifierOf("modifier/" + i), attribute.amount().calculate(level), attribute.operation()));
            }
        }
        mob.setHealth(mob.getMaxHealth());
    }

    public static Component displayName(ModifierInstance instance, Component typeName) {
        Component name = Component.translatable(Util.makeDescriptionId("modifier", instance.id()), typeName);
        return Component.translatable("occasions.modifier.name_with_level", name, Component.translatable("enchantment.level." + instance.level()));
    }
}
