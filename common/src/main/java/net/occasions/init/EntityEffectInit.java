package net.occasions.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.occasions.OccasionsMain;
import net.occasions.effect.ApplyStatusEffect;
import net.occasions.effect.AuraEffect;
import net.occasions.effect.DrainExperienceEffect;
import net.occasions.effect.HealEffect;
import net.occasions.effect.ItemCooldownEffect;
import net.occasions.effect.PushEffect;
import net.occasions.effect.RandomTeleportEffect;
import net.occasions.effect.SwapEffect;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface EntityEffectInit {
    List<IdentifierHolder<? extends MapCodec<? extends EnchantmentEntityEffect>>> ALL = new ArrayList<>();

    IdentifierHolder<MapCodec<AuraEffect>> AURA = register("aura", AuraEffect.CODEC);
    IdentifierHolder<MapCodec<ApplyStatusEffect>> APPLY_MOB_EFFECT = register("apply_mob_effect", ApplyStatusEffect.CODEC);
    IdentifierHolder<MapCodec<PushEffect>> PUSH = register("push", PushEffect.CODEC);
    IdentifierHolder<MapCodec<HealEffect>> HEAL = register("heal", HealEffect.CODEC);
    IdentifierHolder<MapCodec<DrainExperienceEffect>> DRAIN_EXPERIENCE = register("drain_experience", DrainExperienceEffect.CODEC);
    IdentifierHolder<MapCodec<SwapEffect>> SWAP = register("swap", SwapEffect.CODEC);
    IdentifierHolder<MapCodec<RandomTeleportEffect>> RANDOM_TELEPORT = register("random_teleport", RandomTeleportEffect.CODEC);
    IdentifierHolder<MapCodec<ItemCooldownEffect>> ITEM_COOLDOWN = register("item_cooldown", ItemCooldownEffect.CODEC);

    static <T extends EnchantmentEntityEffect> IdentifierHolder<MapCodec<T>> register(String name, MapCodec<T> effect) {
        IdentifierHolder<MapCodec<T>> holder = new IdentifierHolder<>(OccasionsMain.identifierOf(name), effect);
        ALL.add(holder);
        return holder;
    }

    static void init() {
        // static initialisation
    }
}
