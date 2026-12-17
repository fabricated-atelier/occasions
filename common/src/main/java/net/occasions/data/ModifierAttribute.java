package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.LevelBasedValue;

public record ModifierAttribute(Holder<Attribute> attribute, AttributeModifier.Operation operation, LevelBasedValue amount) {

    public static final Codec<ModifierAttribute> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(ModifierAttribute::attribute),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(ModifierAttribute::operation),
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(ModifierAttribute::amount)).apply(instance, ModifierAttribute::new));
}
