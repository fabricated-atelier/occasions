package net.occasions.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.occasions.OccasionsMain;

@Mod(OccasionsMain.MOD_ID)
public class OccasionsMainNeoForge {

    public OccasionsMainNeoForge(IEventBus modBus) {
        OccasionsMain.init();
    }

}
