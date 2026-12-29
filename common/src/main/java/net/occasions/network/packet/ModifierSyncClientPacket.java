package net.occasions.network.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.occasions.OccasionsMain;
import net.occasions.modifier.ModifiedMob;

public class ModifierSyncClientPacket {

    public static void handleModifierSync(ModifierSyncPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(payload.entityId()) instanceof ModifiedMob mob) {
            mob.occasions$setModifier(payload.modifier().orElse(null));
            mob.occasions$setColor(payload.color());
            OccasionsMain.LOGGER.debug("Received modifier {} for entity {}", payload.modifier(), payload.entityId());
        }
    }
}
