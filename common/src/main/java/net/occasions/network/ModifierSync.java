package net.occasions.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.occasions.data.Modifier;
import net.occasions.data.ModifierLoader;
import net.occasions.modifier.ModifierInstance;
import net.occasions.modifier.Modifiers;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.platform.Services;

import java.util.Optional;

public class ModifierSync {

    public static void onStartSeen(Entity entity, ServerPlayer player) {
        if (Modifiers.get(entity).isPresent()) {
            Services.network().sendToPlayer(player, createPayload(entity));
        }
    }

    public static void onModifierChanged(Entity entity) {
        Services.network().sendToTracking(entity, createPayload(entity));
    }

    private static ModifierSyncPayload createPayload(Entity entity) {
        Optional<ModifierInstance> instance = Modifiers.get(entity);
        int color = instance.flatMap(modifier -> ModifierLoader.getModifier(modifier.id())).map(Modifier::color).orElse(0xFFFFFF);
        return new ModifierSyncPayload(entity.getId(), instance, color);
    }
}
