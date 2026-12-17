package net.occasions.modifier;

public interface ModifiedMob {

    ModifierInstance occasions$getModifier();

    void occasions$setModifier(ModifierInstance modifier);

    int occasions$getColor();

    void occasions$setColor(int color);

    boolean occasions$isSpawnPending();

    void occasions$setSpawnPending(boolean pending);
}
