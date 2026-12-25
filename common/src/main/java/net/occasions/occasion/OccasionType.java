package net.occasions.occasion;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import org.joml.Vector4f;

public abstract class OccasionType {
    public static final Codec<Holder<OccasionType>> CODEC =
            RegistryCodecs.holder(OccasionsMain.OCCASIONS_REGISTRY_KEY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<OccasionType>> STREAM_CODEC =
            ByteBufCodecs.holderRegistry(OccasionsMain.OCCASIONS_REGISTRY_KEY);


    public abstract OccasionGrade getGrade();

    public boolean isAllowedIn(ServerLevel level) {
        return level.dimension().equals(ServerLevel.OVERWORLD);
    }

    public abstract int getDefaultDuration();

    public abstract void onStart(Level level, OccasionEntry entry);

    public abstract void onActiveServerTick(Level level, OccasionEntry entry);

    public abstract void onFinish(Level level, OccasionEntry entry);

    public void adjustFogColor(Level level, OccasionEntry entry, Vector4f color, float partialTicks) {
    }
}
