package net.occasions.fabric.datagen.provider;

import net.fabricmc.fabric.api.client.datagen.v1.builder.SoundTypeBuilder;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricSoundsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.occasions.OccasionsMain;
import net.occasions.init.SoundInit;

import java.util.concurrent.CompletableFuture;

public class OccasionsSoundsProvider extends FabricSoundsProvider {
    public OccasionsSoundsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registryLookup, SoundExporter exporter) {
        for (SoundEvent soundEvent : SoundInit.ALL) {
            Identifier soundId = soundEvent.location();
            String subtitle = "sound.%s.%s".formatted(OccasionsMain.MOD_ID, soundId.getPath());
            exporter.add(soundEvent, SoundTypeBuilder.of(soundEvent)
                    .sound(SoundTypeBuilder.RegistrationBuilder.ofEvent(soundEvent))
                    .subtitle(subtitle));
        }
    }

    @Override
    public String getName() {
        return "Occasions Sounds File Datagen";
    }
}
