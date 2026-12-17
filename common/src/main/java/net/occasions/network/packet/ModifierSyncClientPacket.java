package net.occasions.network.packet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.occasions.OccasionsMain;
import net.occasions.modifier.ModifiedMob;
import net.occasions.modifier.ModifierInstance;

public class ModifierSyncClientPacket {

    public static void handleModifierSync(ModifierSyncPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(payload.entityId()) instanceof ModifiedMob mob) {
            mob.occasions$setModifier(new ModifierInstance(payload.modifier(), payload.level()));
            mob.occasions$setColor(payload.color());
            OccasionsMain.LOGGER.debug("Received modifier {} level {} for entity {}", payload.modifier(), payload.level(), payload.entityId());
        }
    }
}
