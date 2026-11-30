package com.radaeli.createondemand.demand;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Immutable lookup index for a catalog of values grouped by their output key.
 *
 * <p>The key type is supplied by the platform module so this class does not
 * depend on Minecraft or a particular loader version.</p>
 */
public final class CatalogIndex<K, V> {
    private final List<V> entries;
    private final Map<K, List<V>> producersByOutput;

    public CatalogIndex(
            Collection<? extends V> entries,
            Function<? super V, ? extends K> keyExtractor,
            Comparator<? super V> producerOrder) {
        Objects.requireNonNull(entries, "entries");
        Objects.requireNonNull(keyExtractor, "keyExtractor");
        Objects.requireNonNull(producerOrder, "producerOrder");

        List<V> entrySnapshot = new ArrayList<>(entries.size());
        Map<K, List<V>> grouped = new HashMap<>();
        for (V entry : entries) {
            V value = Objects.requireNonNull(entry, "catalog entry");
            K key = Objects.requireNonNull(keyExtractor.apply(value), "catalog key");
            entrySnapshot.add(value);
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
        }

        grouped.replaceAll((key, producers) -> {
            producers.sort(producerOrder);
            return List.copyOf(producers);
        });

        this.entries = List.copyOf(entrySnapshot);
        this.producersByOutput = Collections.unmodifiableMap(grouped);
    }

    private CatalogIndex() {
        this.entries = List.of();
        this.producersByOutput = Map.of();
    }

    public static <K, V> CatalogIndex<K, V> empty() {
        return new CatalogIndex<>();
    }

    /** Returns all catalog entries in their original input order. */
    public List<V> entries() {
        return entries;
    }

    /** Returns the sorted producers for an output, or an empty list. */
    public List<V> producers(K key) {
        return producersByOutput.getOrDefault(Objects.requireNonNull(key, "key"), List.of());
    }

    /** Returns whether at least one catalog entry produces the given output. */
    public boolean craftable(K key) {
        return producersByOutput.containsKey(Objects.requireNonNull(key, "key"));
    }

    public int size() {
        return entries.size();
    }

    public int outputCount() {
        return producersByOutput.size();
    }
}
