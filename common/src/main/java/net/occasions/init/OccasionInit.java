package net.occasions.init;

import net.minecraft.resources.ResourceKey;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.types.*;
import net.occasions.occasion.types.ViridianPhase;
import net.occasions.util.IdentifierHolder;
import net.occasions.util.ResourceKeyHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface OccasionInit {
    List<ResourceKeyHolder<OccasionType, ? extends OccasionType>> ALL = new ArrayList<>();

    ResourceKeyHolder<OccasionType, CrimsonPhase> CRIMSON = register("crimson", new CrimsonPhase());
    ResourceKeyHolder<OccasionType, ViridianPhase> VIRIDIAN = register("viridian", new ViridianPhase());
    ResourceKeyHolder<OccasionType, AzurePhase> AZURE = register("azure", new AzurePhase());
    ResourceKeyHolder<OccasionType, AurumPhase> AURUM = register("aurum", new AurumPhase());
    ResourceKeyHolder<OccasionType, GlacierPhase> GLACIER = register("glacier", new GlacierPhase());
    ResourceKeyHolder<OccasionType, IonPhase> ION = register("ion", new IonPhase());

    private static <S extends OccasionType> ResourceKeyHolder<OccasionType, S> register(String name, S occasion) {
        ResourceKey<OccasionType> key = ResourceKey.create(OccasionsMain.OCCASIONS_REGISTRY_KEY, OccasionsMain.identifierOf(name));
        ResourceKeyHolder<OccasionType, S> entry = new ResourceKeyHolder<>(key, occasion);
        ALL.add(entry);
        return entry;
    }

    static void init() {
        // static initialisation
    }
}
