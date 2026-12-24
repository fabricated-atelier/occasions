package net.occasions.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionManager;

public record SyncOccasionS2CPayload(OccasionManager manager) implements CustomPacketPayload {
    public static final Type<SyncOccasionS2CPayload> TYPE = new Type<>(OccasionsMain.identifierOf("occasion_manager_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncOccasionS2CPayload> STREAM_CODEC = StreamCodec.composite(
            OccasionManager.STREAM_CODEC, SyncOccasionS2CPayload::manager,
            SyncOccasionS2CPayload::new
    );

    public void apply() {
        OccasionManager clientManager = OccasionManager.getOrCreate();
        clientManager.setEntries(this.manager);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
