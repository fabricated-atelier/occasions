package net.occasions.occasion;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum OccasionGrade implements StringRepresentable {
    DANGEROUS, NEUTRAL, BENEFICIAL;


    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
