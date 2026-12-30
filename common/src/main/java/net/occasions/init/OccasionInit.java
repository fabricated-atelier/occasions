package net.occasions.init;

import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.types.*;
import net.occasions.occasion.types.ViridianPhase;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface OccasionInit {
    List<IdentifierHolder<? extends OccasionType>> ALL = new ArrayList<>();

    IdentifierHolder<CrimsonPhase> CRIMSON = register("crimson_phase", new CrimsonPhase());
    IdentifierHolder<ViridianPhase> VIRIDIAN = register("viridian_phase", new ViridianPhase());
    IdentifierHolder<AzurePhase> AZURE = register("azure_phase", new AzurePhase());
    IdentifierHolder<AurumPhase> AURUM = register("aurum_phase", new AurumPhase());
    IdentifierHolder<GlacierPhase> GLACIER = register("glacier_phase", new GlacierPhase());
    IdentifierHolder<IonPhase> ION = register("ion_phase", new IonPhase());

    private static <T extends OccasionType> IdentifierHolder<T> register(String name, T occasion) {
        IdentifierHolder<T> entry = new IdentifierHolder<>(OccasionsMain.identifierOf(name), occasion);
        ALL.add(entry);
        return entry;
    }

    static void init() {
        // static initialisation
    }
}
