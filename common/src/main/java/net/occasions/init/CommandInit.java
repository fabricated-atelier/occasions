package net.occasions.init;

import net.occasions.OccasionsMain;
import net.occasions.command.ModifierCommands;
import net.occasions.command.PhaseCommands;
import net.occasions.command.util.CommandProvider;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface CommandInit {
    List<IdentifierHolder<? extends CommandProvider>> ALL = new ArrayList<>();

    IdentifierHolder<PhaseCommands> PHASE = registerHolder("phase", new PhaseCommands());
    IdentifierHolder<ModifierCommands> MODIFIER = registerHolder("modifier", new ModifierCommands());

    @SuppressWarnings("SameParameterValue")
    private static <T extends CommandProvider> IdentifierHolder<T> registerHolder(String name, T commands) {
        IdentifierHolder<T> entry = new IdentifierHolder<>(OccasionsMain.identifierOf(name), commands);
        ALL.add(entry);
        return entry;
    }

    static void init() {
        // static initialisation
    }
}
