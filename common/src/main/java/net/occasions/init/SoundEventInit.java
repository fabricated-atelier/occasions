package net.occasions.init;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.occasions.OccasionsMain;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface SoundEventInit {
    List<IdentifierHolder<SoundEvent>> ALL = new ArrayList<>();

    IdentifierHolder<SoundEvent> MAGIC_CHARGE_UP = register("magic_charge_up");
    IdentifierHolder<SoundEvent> MAGIC_CHARGE_DOWN = register("magic_charge_down");
    IdentifierHolder<SoundEvent> MAGIC_CHARGE_UP_CRUSHED = register("magic_charge_up_crushed");
    IdentifierHolder<SoundEvent> MAGIC_CHARGE_DOWN_CRUSHED = register("magic_charge_down_crushed");

    private static IdentifierHolder<SoundEvent> register(String name) {
        Identifier id = OccasionsMain.identifierOf(name);
        IdentifierHolder<SoundEvent> holder = new IdentifierHolder<>(id, SoundEvent.createVariableRangeEvent(id));
        ALL.add(holder);
        return holder;
    }

    static void init() {
        // static initialisation
    }
}
