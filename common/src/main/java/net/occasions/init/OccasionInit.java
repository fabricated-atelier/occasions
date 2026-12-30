package net.occasions.init;

import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.types.CrimsonPhase;
import net.occasions.occasion.types.MaroonPhase;
import net.occasions.occasion.types.ViridianPhase;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface OccasionInit {
    List<IdentifierHolder<? extends OccasionType>> ALL = new ArrayList<>();

    IdentifierHolder<CrimsonPhase> CRIMSON = register("crimson_phase", new CrimsonPhase());
    IdentifierHolder<MaroonPhase> MAROON = register("maroon_phase", new MaroonPhase());
    IdentifierHolder<ViridianPhase> VIRIDIAN = register("viridian_phase", new ViridianPhase());

    private static <T extends OccasionType> IdentifierHolder<T> register(String name, T occasion) {
        IdentifierHolder<T> entry = new IdentifierHolder<>(OccasionsMain.identifierOf(name), occasion);
        ALL.add(entry);
        return entry;
    }

    static void init() {
        // static initialisation
    }
}
