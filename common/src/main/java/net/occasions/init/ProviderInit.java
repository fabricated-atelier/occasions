package net.occasions.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.occasions.OccasionsMain;
import net.occasions.loot.ModifierLevelProvider;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface ProviderInit {
    List<IdentifierHolder<? extends MapCodec<? extends ContextFloatProvider>>> ALL = new ArrayList<>();

    IdentifierHolder<MapCodec<ModifierLevelProvider>> MODIFIER_LEVEL = register("modifier_level", ModifierLevelProvider.CODEC);

    static <T extends ContextFloatProvider> IdentifierHolder<MapCodec<T>> register(String name, MapCodec<T> provider) {
        IdentifierHolder<MapCodec<T>> holder = new IdentifierHolder<>(OccasionsMain.identifierOf(name), provider);
        ALL.add(holder);
        return holder;
    }

    static void init() {
    }
}
