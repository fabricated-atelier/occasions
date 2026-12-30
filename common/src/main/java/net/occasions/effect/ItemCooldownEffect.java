package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record ItemCooldownEffect(HolderSet<Item> items, LevelBasedValue duration) implements EnchantmentEntityEffect {

    public static final MapCodec<ItemCooldownEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RegistryCodecs.holderSet(Registries.ITEM).fieldOf("items").forGetter(ItemCooldownEffect::items),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(ItemCooldownEffect::duration)).apply(instance, ItemCooldownEffect::new));

    private static final float TICKS_PER_SECOND = 20.0F;

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        int ticks = Math.round(this.duration.calculate(enchantmentLevel) * TICKS_PER_SECOND);
        if (ticks <= 0 || !(entity instanceof Player player)) {
            return;
        }
        for (Holder<Item> holder : this.items) {
            player.getCooldowns().addCooldown(new ItemStack(holder), ticks);
        }
    }

    @Override
    public MapCodec<ItemCooldownEffect> codec() {
        return CODEC;
    }
}
