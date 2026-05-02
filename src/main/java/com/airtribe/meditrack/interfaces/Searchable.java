package com.airtribe.meditrack.interfaces;

import java.util.List;

/**
 * Searchable — generic search contract.
 * @param <T> the type of entity returned by searches
 */
public interface Searchable<T> {

    /** Search by unique ID. */
    T searchById(String id);

    /** Search by name (partial match allowed). */
    List<T> searchByName(String name);

    /** Default method: search by age (implementations may override). */
    default List<T> searchByAge(int age) {
        throw new UnsupportedOperationException("searchByAge not implemented for this type");
    }
}
