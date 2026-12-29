package net.occasions.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.occasions.OccasionsMain;
import net.occasions.effect.ApplyStatusEffect;
import net.occasions.effect.AuraEffect;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface EntityEffectInit {
    List<IdentifierHolder<? extends MapCodec<? extends EnchantmentEntityEffect>>> ALL = new ArrayList<>();

    IdentifierHolder<MapCodec<AuraEffect>> AURA = register("aura", AuraEffect.CODEC);
    IdentifierHolder<MapCodec<ApplyStatusEffect>> APPLY_MOB_EFFECT = register("apply_mob_effect", ApplyStatusEffect.CODEC);

    static <T extends EnchantmentEntityEffect> IdentifierHolder<MapCodec<T>> register(String name, MapCodec<T> effect) {
        IdentifierHolder<MapCodec<T>> holder = new IdentifierHolder<>(OccasionsMain.identifierOf(name), effect);
        ALL.add(holder);
        return holder;
    }

    static void init() {
        // static initialisation
    }
}
