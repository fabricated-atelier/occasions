package net.occasions.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.occasions.client.ModifierBorderOverlay;
import net.occasions.network.packet.ModifierSyncClientPacket;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.network.packet.SyncOccasionS2CPayload;

@Environment(EnvType.CLIENT)
public class OccasionsFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ModifierSyncPayload.TYPE, (payload, context) -> context.client().execute(() -> ModifierSyncClientPacket.handleModifierSync(payload)));
        ClientPlayNetworking.registerGlobalReceiver(SyncOccasionS2CPayload.TYPE, (payload, context) ->
                context.client().execute(payload::apply)
        );

        ClientTickEvents.END_CLIENT_TICK.register(ModifierBorderOverlay::tick);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, ModifierBorderOverlay.ID, ModifierBorderOverlay::render);
    }

}
