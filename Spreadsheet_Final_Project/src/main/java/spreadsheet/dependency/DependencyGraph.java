package spreadsheet.dependency;

import spreadsheet.model.CellAddress;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Records which cells each formula reads and prevents circular references. */
public final class DependencyGraph {
    private final Map<CellAddress, Set<CellAddress>> references;
    private final Map<CellAddress, Set<CellAddress>> dependents = new HashMap<>();

    public DependencyGraph(Map<CellAddress, Set<CellAddress>> references) {
        this.references = new HashMap<>();
        for (var entry : references.entrySet()) {
            this.references.put(entry.getKey(), Set.copyOf(entry.getValue()));
            for (CellAddress reference : entry.getValue()) {
                dependents.computeIfAbsent(reference, key -> new HashSet<>()).add(entry.getKey());
            }
        }
        verifyAcyclic();
    }

    public Set<CellAddress> referencesOf(CellAddress address) {
        return references.getOrDefault(address, Set.of());
    }

    public Set<CellAddress> affectedBy(CellAddress changed) {
        Set<CellAddress> affected = new HashSet<>();
        Deque<CellAddress> pending = new ArrayDeque<>();
        pending.add(changed);
        while (!pending.isEmpty()) {
            for (CellAddress dependent : dependents.getOrDefault(pending.remove(), Set.of())) {
                if (affected.add(dependent)) {
                    pending.add(dependent);
                }
            }
        }
        return affected;
    }

    private void verifyAcyclic() {
        // Kahn's algorithm: process cells whose formula dependencies are already known.
        Map<CellAddress, Integer> pending = new HashMap<>();
        for (CellAddress cell : references.keySet()) {
            pending.put(cell, 0);
        }
        for (var entry : references.entrySet()) {
            for (CellAddress ref : entry.getValue()) {
                if (references.containsKey(ref)) {
                    pending.put(entry.getKey(), pending.get(entry.getKey()) + 1);
                }
            }
        }

        Deque<CellAddress> ready = new ArrayDeque<>();
        for (var entry : pending.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }
        int processed = 0;
        while (!ready.isEmpty()) {
            CellAddress cell = ready.remove();
            processed++;
            for (CellAddress dependent : dependents.getOrDefault(cell, Set.of())) {
                int count = pending.get(dependent) - 1;
                pending.put(dependent, count);
                if (count == 0) {
                    ready.add(dependent);
                }
            }
        }
        if (processed != pending.size()) {
            for (var entry : pending.entrySet()) {
                if (entry.getValue() > 0) {
                    throw new IllegalArgumentException("Circular dependency involving " + entry.getKey());
                }
            }
        }
    }
}
