package net.occasions.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.occasions.OccasionsMain;
import net.occasions.effect.AuraEffect;

import java.util.function.BiConsumer;

public class EffectInit {

    public static void register(BiConsumer<Identifier, MapCodec<? extends EnchantmentEntityEffect>> registrar) {
        registrar.accept(OccasionsMain.identifierOf("aura"), AuraEffect.CODEC);
    }
}
