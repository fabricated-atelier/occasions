package net.occasions.neoforge.platform;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.occasions.neoforge.OccasionsMainNeoForge;
import net.occasions.occasion.OccasionsData;
import net.occasions.platform.services.IPlatformHelper;

import java.util.List;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public boolean isModLoaded(String modId) {
        ModList modList = ModList.get();
        if (modList != null) {
            return modList.isLoaded(modId);
        }
        return FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
    }

    @Override
    public CreativeModeTab createCreativeModeTab(Component title, Supplier<ItemStack> icon, Supplier<List<Item>> items) {
        return CreativeModeTab.builder().title(title).icon(icon).displayItems((parameters, output) ->
                items.get().forEach(output::accept)
        ).build();
    }


    @Override
    public OccasionsData getOccasions(Level level) {
        return level.getData(OccasionsMainNeoForge.OCCASIONS_DATA);
    }

    @Override
    public void setOccasions(ServerLevel level, OccasionsData data) {
        level.setData(OccasionsMainNeoForge.OCCASIONS_DATA, data);
    }
}
