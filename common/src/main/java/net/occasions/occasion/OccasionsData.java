package net.occasions.occasion;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Optional;

public record OccasionsData(List<OccasionEntry> entries, Optional<OccasionEntry> previous) {
    public static final OccasionsData EMPTY = new OccasionsData(List.of(), Optional.empty());

    public static final MapCodec<OccasionsData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            OccasionEntry.CODEC.listOf().fieldOf("entries").forGetter(OccasionsData::entries),
            OccasionEntry.CODEC.optionalFieldOf("previous").forGetter(OccasionsData::previous)
    ).apply(i, OccasionsData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, OccasionsData> STREAM_CODEC = StreamCodec.composite(
            OccasionEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), OccasionsData::entries,
            ByteBufCodecs.optional(OccasionEntry.STREAM_CODEC), OccasionsData::previous,
            OccasionsData::new
    );
}
