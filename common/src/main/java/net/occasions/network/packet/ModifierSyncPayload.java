package net.occasions.network.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.occasions.OccasionsMain;

public record ModifierSyncPayload(int entityId, Identifier modifier, int level, int color) implements CustomPacketPayload {

    public static final Type<ModifierSyncPayload> TYPE = new Type<>(OccasionsMain.identifierOf("modifier_sync"));

    public static final StreamCodec<ByteBuf, ModifierSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ModifierSyncPayload::entityId,
            Identifier.STREAM_CODEC, ModifierSyncPayload::modifier,
            ByteBufCodecs.VAR_INT, ModifierSyncPayload::level,
            ByteBufCodecs.INT, ModifierSyncPayload::color,
            ModifierSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
