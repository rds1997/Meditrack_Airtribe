package com.airtribe.meditrack.util;

import java.util.*;

/**
 * DataStore<T> — generic in-memory store backed by a HashMap and ArrayList.
 *
 * Demonstrates: generics, bounded type parameters, iterators, comparators.
 *
 * @param <T> the type of entity stored (must provide a String key)
 */
public class DataStore<T> implements Iterable<T> {

    private final Map<String, T>  map;
    private final List<T>         list;   // preserves insertion order

    public DataStore() {
        this.map  = new HashMap<>();
        this.list = new ArrayList<>();
    }

    /** Add or replace an entity by key. */
    public void put(String key, T value) {
        if (!map.containsKey(key)) list.add(value);
        else list.set(list.indexOf(map.get(key)), value);
        map.put(key, value);
    }

    /** Retrieve by key. Returns null if not found. */
    public T get(String key) {
        return map.get(key);
    }

    /** Remove by key. Returns removed value or null. */
    public T remove(String key) {
        T val = map.remove(key);
        if (val != null) list.remove(val);
        return val;
    }

    public boolean contains(String key) { return map.containsKey(key); }
    public int     size()               { return map.size();           }
    public boolean isEmpty()            { return map.isEmpty();        }

    /** Returns an unmodifiable snapshot list. */
    public List<T> getAll() {
        return Collections.unmodifiableList(list);
    }

    /** Sort the internal list by a provided comparator and return it. */
    public List<T> getSorted(Comparator<T> comparator) {
        List<T> sorted = new ArrayList<>(list);
        sorted.sort(comparator);
        return sorted;
    }

    /** Iterator over stored values — demonstrates Iterator pattern. */
    @Override
    public Iterator<T> iterator() {
        return list.iterator();
    }

    /** Clear all entries. */
    public void clear() {
        map.clear();
        list.clear();
    }

    @Override
    public String toString() {
        return "DataStore{size=" + size() + "}";
    }
}
