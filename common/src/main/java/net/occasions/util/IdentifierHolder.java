package net.occasions.util;

import net.minecraft.resources.Identifier;
import net.occasions.init.EntityEffectInit;
import net.occasions.init.SoundEventInit;

/**
 * A unifying common structure holding an Identifier and an entry for anything Registry and Registrar related.
 *
 * @see SoundEventInit
 * @see EntityEffectInit
 */
public record IdentifierHolder<T>(Identifier id, T entry) {
}
