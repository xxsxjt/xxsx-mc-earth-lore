package com.xxsx.earth.lore.core;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Pure selection logic for picking the primary knowledge node to inspect for a gated item.
 * Handles rejected-only gates (where {@code lockedByRejected == true} and {@code nodes.isEmpty()})
 * safely without throwing {@link IndexOutOfBoundsException}.
 */
public final class GateInspectMath {
    private GateInspectMath() {
    }

    public static <T> Optional<T> selectPrimaryNode(List<T> nodes, Predicate<T> knows) {
        if (nodes == null || nodes.isEmpty()) {
            return Optional.empty();
        }
        for (T node : nodes) {
            if (node != null && !knows.test(node)) {
                return Optional.of(node);
            }
        }
        return Optional.ofNullable(nodes.get(0));
    }
}
