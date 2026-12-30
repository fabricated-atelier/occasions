package net.occasions.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.*;
import net.occasions.OccasionsMain;
import net.occasions.command.util.CommandProvider;
import net.occasions.data.ModifierLoader;
import net.occasions.data.OccasionSettingsLoader;
import net.occasions.init.*;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.types.AurumPhase;

import java.util.function.Supplier;

@Mod(OccasionsMain.MOD_ID)
public class OccasionsMainNeoForge {
    public static Supplier<AttachmentType<OccasionsData>> OCCASIONS_DATA;


    public OccasionsMainNeoForge(IEventBus modBus) {
        OccasionsMain.init();

        modBus.addListener(RegisterPayloadHandlersEvent.class, event ->
                event.registrar("1").optional().playToClient(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC)
        );

        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> {
            HolderLookup.Provider registries = event.getServerResources().getRegistryLookup();
            event.addListener(ModifierLoader.ID, new ModifierLoader(_ -> registries));
            event.addListener(OccasionSettingsLoader.ID, new OccasionSettingsLoader());
        });
        modBus.addListener(NewRegistryEvent.class, event ->
                event.register(
                        new RegistryBuilder<>(OccasionsMain.OCCASIONS_REGISTRY_KEY)
                                .sync(true)
                                .create()
                )
        );

        modBus.addListener(RegisterEvent.class, event ->
                event.register(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, helper ->
                        EntityEffectInit.ALL.forEach(holder ->
                                helper.register(holder.id(), holder.entry())
                        )
                )
        );

        modBus.addListener(RegisterEvent.class, event ->
                event.register(Registries.CONTEXT_FLOAT_PROVIDER_TYPE, helper ->
                        ProviderInit.ALL.forEach(holder ->
                                helper.register(holder.id(), holder.entry())
                        )
                )
        );

        modBus.addListener(RegisterEvent.class, event ->
                event.register(Registries.MOB_EFFECT, helper ->
                        MobEffectInit.ALL.forEach(holder ->
                                helper.register(holder.id(), holder.entry())
                        )
                )
        );

        modBus.addListener(RegisterEvent.class, event ->
                event.register(Registries.SOUND_EVENT, helper ->
                        SoundEventInit.ALL.forEach(holder ->
                                helper.register(holder.id(), holder.entry())
                        )
                )
        );

        modBus.addListener(RegisterEvent.class, event ->
                event.register(OccasionsMain.OCCASIONS_REGISTRY_KEY, helper ->
                        OccasionInit.ALL.forEach(holder -> helper.register(holder.id(), holder.entry()))
                )
        );

        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event ->
                CommandInit.ALL.forEach(holder -> {
                            CommandProvider.getOrCreateBaseNode(event.getDispatcher());
                            holder.entry().register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
                        }
                )
        );

        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                AurumPhase.onPlayerJoin(player);
            }
        });

        DeferredRegister<AttachmentType<?>> attachmentTypes = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, OccasionsMain.MOD_ID);
        attachmentTypes.register(modBus);
        OCCASIONS_DATA = attachmentTypes.register("occasions", () -> AttachmentType
                .builder(() -> OccasionsData.EMPTY)
                .serialize(OccasionsData.CODEC)
                .sync(OccasionsData.STREAM_CODEC).build()
        );
    }
}
