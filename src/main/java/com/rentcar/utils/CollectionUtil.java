package com.rentcar.utils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Provides utility methods for working with {@link Collection} types. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CollectionUtil {

    /**
     * Checks if the provided collection has any duplicate elements.
     *
     * @param collection an instance of {@link Collection}
     * @return {@code true} if the collection contains duplicates, {@code false} otherwise
     */
    public static boolean hasDuplicates(Collection<?> collection) {
        if (isNullOrEmpty(collection)) {
            return false;
        }

        // Preallocate a HashSet with the expected size to minimize rehashing
        Set<Object> seen = HashSet.newHashSet(collection.size());
        for (Object element : collection) {
            if (!seen.add(element)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Checks if the provided collection is null or empty (no elements).
     *
     * @param collection an instance of {@link Collection}
     * @return {@code true} if the collection is null or empty, {@code false} otherwise
     */
    public static boolean isNullOrEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
}
