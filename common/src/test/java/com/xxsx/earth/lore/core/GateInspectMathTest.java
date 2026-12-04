package com.xxsx.earth.lore.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GateInspectMathTest {
    @Test
    void emptyAndNullNodeListsReturnEmptyWithoutThrowing() {
        // Reproduces Issue #1: rejected-only gate has lockedByRejected=true with List.of() nodes
        assertEquals(Optional.empty(), GateInspectMath.selectPrimaryNode(List.of(), n -> false));
        assertEquals(Optional.empty(), GateInspectMath.selectPrimaryNode(null, n -> false));
    }

    @Test
    void prefersFirstUnknownNodeThenFallsBackToFirstKnown() {
        List<String> nodes = List.of("earth_lore:a", "earth_lore:b");
        assertEquals(Optional.of("earth_lore:b"),
                GateInspectMath.selectPrimaryNode(nodes, Set.of("earth_lore:a")::contains));
        assertEquals(Optional.of("earth_lore:a"),
                GateInspectMath.selectPrimaryNode(nodes, n -> true));
    }
}
