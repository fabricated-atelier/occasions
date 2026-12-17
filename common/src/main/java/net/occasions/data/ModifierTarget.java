package net.occasions.data;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum ModifierTarget implements StringRepresentable {
    SELF("self"),
    OTHER("other");

    public static final Codec<ModifierTarget> CODEC = StringRepresentable.fromEnum(ModifierTarget::values);

    private final String name;

    ModifierTarget(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
