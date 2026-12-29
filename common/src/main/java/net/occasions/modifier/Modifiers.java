package net.occasions.modifier;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.occasions.OccasionsMain;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierAttribute;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Modifiers {

    public static final String MODIFIER = "occasions:modifier";
    public static final String SPAWN_PENDING = "occasions:modifier_spawn_pending";

    private static final String ATTRIBUTE_PREFIX = "modifier/";

    public static Optional<ModifierInstance> get(Entity entity) {
        if (entity instanceof ModifiedMob modified) {
            return Optional.ofNullable(modified.occasions$getModifier());
        }
        return Optional.empty();
    }

    public static void apply(Mob mob, Identifier id, Modifier modifier, int level) {
        removeAttributes(mob);
        ModifiedMob modified = (ModifiedMob) mob;
        modified.occasions$setModifier(new ModifierInstance(id, level));
        modified.occasions$setColor(modifier.color());
        modified.occasions$setSpawnPending(true);
        List<ModifierAttribute> attributes = modifier.attributes();
        for (int i = 0; i < attributes.size(); i++) {
            ModifierAttribute attribute = attributes.get(i);
            AttributeInstance instance = mob.getAttribute(attribute.attribute());
            if (instance != null) {
                instance.addOrReplacePermanentModifier(new AttributeModifier(OccasionsMain.identifierOf(ATTRIBUTE_PREFIX + i), attribute.amount().calculate(level), attribute.operation()));
            }
        }
        mob.setHealth(mob.getMaxHealth());
    }

    public static void clear(Mob mob) {
        removeAttributes(mob);
        ModifiedMob modified = (ModifiedMob) mob;
        modified.occasions$setModifier(null);
        modified.occasions$setColor(0xFFFFFF);
        modified.occasions$setSpawnPending(false);
        mob.setHealth(Math.min(mob.getHealth(), mob.getMaxHealth()));
    }

    public static Map<Holder<Attribute>, List<AttributeModifier>> getAttributes(Mob mob) {
        Map<Holder<Attribute>, List<AttributeModifier>> attributes = new LinkedHashMap<>();
        BuiltInRegistries.ATTRIBUTE.listElements().forEach(attribute -> {
            AttributeInstance instance = mob.getAttribute(attribute);
            if (instance != null) {
                List<AttributeModifier> modifiers = instance.getModifiers().stream().filter(modifier -> isModifierAttribute(modifier.id())).toList();
                if (!modifiers.isEmpty()) {
                    attributes.put(attribute, modifiers);
                }
            }
        });
        return attributes;
    }

    private static void removeAttributes(Mob mob) {
        getAttributes(mob).forEach((attribute, modifiers) -> modifiers.forEach(modifier -> mob.getAttribute(attribute).removeModifier(modifier.id())));
    }

    private static boolean isModifierAttribute(Identifier id) {
        return id.getNamespace().equals(OccasionsMain.MOD_ID) && id.getPath().startsWith(ATTRIBUTE_PREFIX);
    }

    public static Component displayName(ModifierInstance instance, Component typeName) {
        Component name = Component.translatable(Util.makeDescriptionId("modifier", instance.id()), typeName);
        return Component.translatable("occasions.modifier.name_with_level", name, Component.translatable("enchantment.level." + instance.level()));
    }
}
