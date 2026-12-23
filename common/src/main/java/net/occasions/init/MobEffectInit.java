package net.occasions.init;

import net.minecraft.world.effect.MobEffect;
import net.occasions.OccasionsMain;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

public interface MobEffectInit {
    List<IdentifierHolder<? extends MobEffect>> ALL = new ArrayList<>();

    // TODO: add new entries here...

    private static <T extends MobEffect> IdentifierHolder<T> register(String name, T effect) {
        IdentifierHolder<T> holder = new IdentifierHolder<>(OccasionsMain.identifierOf(name), effect);
        ALL.add(holder);
        return holder;
    }

    static void init() {
        // static initialisation
    }
}
