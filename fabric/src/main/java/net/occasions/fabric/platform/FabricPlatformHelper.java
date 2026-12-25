package net.occasions.fabric.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.occasions.fabric.OccasionsMainFabric;
import net.occasions.occasion.OccasionsData;
import net.occasions.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public CreativeModeTab createCreativeModeTab(Component title, Supplier<ItemStack> icon, Supplier<List<Item>> items) {
        return FabricCreativeModeTab.builder().title(title).icon(icon).displayItems((parameters, output) -> items.get().forEach(item -> output.accept(item))).build();
    }

    @Override
    public OccasionsData getOccasions(Level level) {
        return level.getAttachedOrElse(OccasionsMainFabric.OCCASIONS_DATA, OccasionsData.EMPTY);
    }

    @Override
    public void setOccasions(ServerLevel level, OccasionsData data) {
        level.setAttached(OccasionsMainFabric.OCCASIONS_DATA, data);
    }
}
