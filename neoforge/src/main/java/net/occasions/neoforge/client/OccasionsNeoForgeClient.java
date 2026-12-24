package net.occasions.neoforge.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.occasions.OccasionsMain;
import net.occasions.client.ModifierBorderOverlay;
import net.occasions.network.packet.ModifierSyncClientPacket;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.network.packet.SyncOccasionS2CPayload;

@Mod(value = OccasionsMain.MOD_ID, dist = Dist.CLIENT)
public class OccasionsNeoForgeClient {

    public OccasionsNeoForgeClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event ->
                event.register(ModifierSyncPayload.TYPE, (payload, context) ->
                        ModifierSyncClientPacket.handleModifierSync(payload)
                )
        );
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event ->
                event.register(SyncOccasionS2CPayload.TYPE, (payload, context) ->
                        payload.apply()
                )
        );

        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, ModifierBorderOverlay.ID, ModifierBorderOverlay::render));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> ModifierBorderOverlay.tick(Minecraft.getInstance()));
    }

}
