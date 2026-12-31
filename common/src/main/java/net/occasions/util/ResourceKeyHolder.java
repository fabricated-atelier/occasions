package net.occasions.util;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * A unifying common structure holding an ResourceKey and an entry for anything Registry and Registrar related.
 *
 * @see net.occasions.init.OccasionInit
 */
public record ResourceKeyHolder<T, S extends T>(ResourceKey<T> key, S entry) {
    public Identifier getId() {
        return key.identifier();
    }

    public Holder.Reference<T> getHolder(Registry<T> registry) {
        return registry.get(key).orElseThrow();
    }
}
