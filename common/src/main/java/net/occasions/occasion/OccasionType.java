package net.occasions.occasion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public abstract class OccasionType {
    public abstract OccasionGrade getGrade();

    public abstract int getDefaultDuration();

    public abstract void onStart(Level level, OccasionEntry entry);

    public abstract void onActiveTick(Level level, OccasionEntry entry);

    public abstract void onFinish(Level level, OccasionEntry entry);

    public abstract void onPlayerJoinedWorldWhileActive(ServerPlayer player, OccasionEntry entry);

    public abstract void onPlayerLeftWorldWhileActive(ServerPlayer player, OccasionEntry entry);
}
