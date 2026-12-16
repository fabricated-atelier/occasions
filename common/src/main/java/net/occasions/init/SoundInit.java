package net.occasions.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.occasions.OccasionsMain;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface SoundInit {
    List<SoundEvent> ALL = new ArrayList<>();

    SoundEvent MAGIC_CHARGE_UP = register("magic_charge_up");
    SoundEvent MAGIC_CHARGE_DOWN = register("magic_charge_down");
    SoundEvent MAGIC_CHARGE_UP_CRUSHED = register("magic_charge_up_crushed");
    SoundEvent MAGIC_CHARGE_DOWN_CRUSHED = register("magic_charge_down_crushed");

    private static SoundEvent register(String name) {
        Identifier id = OccasionsMain.identifierOf(name);
        SoundEvent entry = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
        ALL.add(entry);
        return entry;
    }

    static void init() {
        // static initialisation
    }
}
