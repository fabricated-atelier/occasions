package net.occasions.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.occasions.OccasionsMain;
import net.occasions.data.ModifierLoader;

@Mod(OccasionsMain.MOD_ID)
public class OccasionsMainNeoForge {

    public OccasionsMainNeoForge(IEventBus modBus) {
        OccasionsMain.init();
        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> {
            event.addListener(ModifierLoader.ID, new ModifierLoader());
        });
    }

}
