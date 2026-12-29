package net.occasions.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.occasions.modifier.Modifiers;

import java.util.Optional;
import java.util.Set;

public record ModifierLevelProvider(LevelBasedValue amount) implements ContextFloatProvider, LootContextUser {

    public static final MapCodec<ModifierLevelProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.optionalFieldOf("amount", LevelBasedValue.perLevel(1.0F)).forGetter(ModifierLevelProvider::amount)
    ).apply(instance, ModifierLevelProvider::new));

    @Override
    public float getFloatUnsafe(LootContext context) {
        return Optional.ofNullable(context.getOptional(LootContextParams.THIS_ENTITY)).flatMap(Modifiers::get).map(modifier -> this.amount.calculate(modifier.level())).orElse(0.0F);
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public MapCodec<ModifierLevelProvider> codec() {
        return CODEC;
    }
}
