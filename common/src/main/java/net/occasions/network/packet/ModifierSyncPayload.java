package net.occasions.network.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.occasions.OccasionsMain;
import net.occasions.modifier.ModifierInstance;

import java.util.Optional;

public record ModifierSyncPayload(int entityId, Optional<ModifierInstance> modifier, int color) implements CustomPacketPayload {

    public static final Type<ModifierSyncPayload> TYPE = new Type<>(OccasionsMain.identifierOf("modifier_sync"));

    public static final StreamCodec<ByteBuf, ModifierSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ModifierSyncPayload::entityId,
            ByteBufCodecs.optional(ModifierInstance.STREAM_CODEC), ModifierSyncPayload::modifier,
            ByteBufCodecs.INT, ModifierSyncPayload::color,
            ModifierSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
