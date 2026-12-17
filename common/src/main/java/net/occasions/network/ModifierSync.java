package net.occasions.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierLoader;
import net.occasions.modifier.Modifiers;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.platform.Services;

public class ModifierSync {

    public static void onStartSeen(Entity entity, ServerPlayer player) {
        Modifiers.get(entity).ifPresent(instance -> {
            int color = ModifierLoader.getModifier(instance.id()).map(Modifier::color).orElse(0xFFFFFF);
            Services.network().sendToPlayer(player, new ModifierSyncPayload(entity.getId(), instance.id(), instance.level(), color));
        });
    }
}
