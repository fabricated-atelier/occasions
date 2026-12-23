package net.occasions.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.occasions.OccasionsMain;
import net.occasions.data.ModifierLoader;
import net.occasions.init.EntityEffectInit;
import net.occasions.init.MobEffectInit;
import net.occasions.init.OccasionInit;
import net.occasions.init.SoundEventInit;
import net.occasions.network.packet.ModifierSyncPayload;

@Mod(OccasionsMain.MOD_ID)
public class OccasionsMainNeoForge {

    public OccasionsMainNeoForge(IEventBus modBus) {
        OccasionsMain.init();

        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional().playToClient(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC));
        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> {
            HolderLookup.Provider registries = event.getServerResources().getRegistryLookup();
            event.addListener(ModifierLoader.ID, new ModifierLoader(state -> registries));
        });
        modBus.addListener(NewRegistryEvent.class, event ->
                event.register(
                        new RegistryBuilder<>(OccasionsMain.OCCASIONS_REGISTRY_KEY)
                                .sync(true)
                                .create()
                )
        );

        EntityEffectInit.ALL.forEach(entryHolder ->
                modBus.addListener(RegisterEvent.class, event ->
                        event.register(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, helper ->
                                helper.register(entryHolder.id(), entryHolder.entry()))
                )
        );

        MobEffectInit.ALL.forEach(entryHolder ->
                modBus.addListener(RegisterEvent.class, event ->
                        event.register(Registries.MOB_EFFECT, helper ->
                                helper.register(entryHolder.id(), entryHolder.entry()))
                )
        );

        SoundEventInit.ALL.forEach(entryHolder ->
                modBus.addListener(RegisterEvent.class, event ->
                        event.register(Registries.SOUND_EVENT, helper ->
                                helper.register(entryHolder.id(), entryHolder.entry()))
                )
        );

        OccasionInit.ALL.forEach(holder ->
                modBus.addListener(RegisterEvent.class, event ->
                        event.register(OccasionsMain.OCCASIONS_REGISTRY_KEY, helper ->
                                helper.register(holder.id(), holder.entry())
                        )
                )
        );


    }

}
