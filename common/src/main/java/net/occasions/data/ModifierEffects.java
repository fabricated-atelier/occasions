package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record ModifierEffects(List<ModifierEffect> spawn, List<TickEffect> tick, List<ModifierEffect> postAttack, List<ModifierEffect> postHurt, List<ModifierEffect> death,
                              List<ModifierEffect> kill) {

    public static final ModifierEffects EMPTY = new ModifierEffects(List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

    public static final Codec<ModifierEffects> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ModifierEffect.CODEC.listOf().optionalFieldOf("spawn", List.of()).forGetter(ModifierEffects::spawn),
            TickEffect.CODEC.listOf().optionalFieldOf("tick", List.of()).forGetter(ModifierEffects::tick),
            ModifierEffect.CODEC.listOf().optionalFieldOf("post_attack", List.of()).forGetter(ModifierEffects::postAttack),
            ModifierEffect.CODEC.listOf().optionalFieldOf("post_hurt", List.of()).forGetter(ModifierEffects::postHurt),
            ModifierEffect.CODEC.listOf().optionalFieldOf("death", List.of()).forGetter(ModifierEffects::death),
            ModifierEffect.CODEC.listOf().optionalFieldOf("kill", List.of()).forGetter(ModifierEffects::kill)).apply(instance, ModifierEffects::new));
}
