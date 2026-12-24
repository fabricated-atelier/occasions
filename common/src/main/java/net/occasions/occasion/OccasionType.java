package net.occasions.occasion;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;

public abstract class OccasionType {
    public static final Codec<Holder<OccasionType>> CODEC =
            RegistryCodecs.holder(OccasionsMain.OCCASIONS_REGISTRY_KEY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<OccasionType>> STREAM_CODEC =
            ByteBufCodecs.holderRegistry(OccasionsMain.OCCASIONS_REGISTRY_KEY);


    public abstract OccasionGrade getGrade();

    public abstract int getDefaultDuration();

    public abstract void onStart(Level level, OccasionEntry entry);

    public abstract void onActiveTick(Level level, OccasionEntry entry);

    public abstract void onFinish(Level level, OccasionEntry entry);

    public abstract void onPlayerJoinedWorldWhileActive(ServerPlayer player, OccasionEntry entry);

    public abstract void onPlayerLeftWorldWhileActive(ServerPlayer player, OccasionEntry entry);
}
