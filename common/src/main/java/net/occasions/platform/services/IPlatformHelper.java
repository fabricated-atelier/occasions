package net.occasions.platform.services;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionsData;

import java.util.List;
import java.util.function.Supplier;

public interface IPlatformHelper {

    boolean isModLoaded(String modId);

    CreativeModeTab createCreativeModeTab(Component title, Supplier<ItemStack> icon, Supplier<List<Item>> items);

    OccasionsData getOccasions(Level level);

    void setOccasions(ServerLevel level, OccasionsData data);
}
