package net.occasions.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.occasions.OccasionsMain;

import java.util.ArrayList;
import java.util.List;

public class SoundInit {
    public static final List<SoundEvent> ALL = new ArrayList<>();



    private static SoundEvent register(String id, SoundEvent sound) {
        SoundEvent entry = Registry.register(BuiltInRegistries.SOUND_EVENT, OccasionsMain.identifierOf(id), sound);
        ALL.add(entry);
        return entry;
    }

    public static void init() {
        // static initialisation
    }
}
