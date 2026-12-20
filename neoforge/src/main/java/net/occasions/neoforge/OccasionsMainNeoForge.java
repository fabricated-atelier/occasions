package net.occasions.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.occasions.OccasionsMain;
import net.occasions.data.ModifierLoader;
import net.occasions.init.EffectInit;
import net.occasions.init.SoundInit;
import net.occasions.network.packet.ModifierSyncPayload;

@Mod(OccasionsMain.MOD_ID)
public class OccasionsMainNeoForge {

    public OccasionsMainNeoForge(IEventBus modBus) {
        OccasionsMain.init();
        modBus.addListener(RegisterEvent.class, event -> event.register(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, helper -> EffectInit.register(helper::register)));
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional().playToClient(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC));
        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> {
            HolderLookup.Provider registries = event.getServerResources().getRegistryLookup();
            event.addListener(ModifierLoader.ID, new ModifierLoader(state -> registries));
        });
        SoundInit.ALL.forEach(soundEvent ->
                modBus.addListener(RegisterEvent.class, event ->
                        event.register(Registries.SOUND_EVENT, helper ->
                                helper.register(soundEvent.location(), soundEvent))
                )
        );
    }

}
