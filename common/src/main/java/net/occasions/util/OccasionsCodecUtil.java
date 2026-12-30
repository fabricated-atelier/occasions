package net.occasions.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.joml.*;

public class OccasionsCodecUtil {
    public static Codec<Vector4fc> CODEC_VECTOR4FC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.FLOAT.fieldOf("x").forGetter(Vector4fc::x),
                    Codec.FLOAT.fieldOf("y").forGetter(Vector4fc::y),
                    Codec.FLOAT.fieldOf("z").forGetter(Vector4fc::z),
                    Codec.FLOAT.fieldOf("w").forGetter(Vector4fc::w)
            ).apply(instance, Vector4f::new)
    );
    public static Codec<Vector3fc> CODEC_VECTOR3FC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.FLOAT.fieldOf("x").forGetter(Vector3fc::x),
                    Codec.FLOAT.fieldOf("y").forGetter(Vector3fc::y),
                    Codec.FLOAT.fieldOf("z").forGetter(Vector3fc::z)
            ).apply(instance, Vector3f::new)
    );

    public static Codec<Vector2dc> CODEC_VECTOR2DC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.DOUBLE.fieldOf("x").forGetter(Vector2dc::x),
                    Codec.DOUBLE.fieldOf("y").forGetter(Vector2dc::y)
            ).apply(instance, Vector2d::new)
    );

    public static StreamCodec<RegistryFriendlyByteBuf, Vector4fc> STREAM_CODEC_VECTOR4FC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, Vector4fc::x,
            ByteBufCodecs.FLOAT, Vector4fc::y,
            ByteBufCodecs.FLOAT, Vector4fc::z,
            ByteBufCodecs.FLOAT, Vector4fc::w,
            Vector4f::new
    );
    public static StreamCodec<RegistryFriendlyByteBuf, Vector3fc> STREAM_CODEC_VECTOR3FC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, Vector3fc::x,
            ByteBufCodecs.FLOAT, Vector3fc::y,
            ByteBufCodecs.FLOAT, Vector3fc::z,
            Vector3f::new
    );
    public static StreamCodec<RegistryFriendlyByteBuf, Vector2dc> STREAM_CODEC_VECTOR2D = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vector2dc::x,
            ByteBufCodecs.DOUBLE, Vector2dc::y,
            Vector2d::new
    );
}
