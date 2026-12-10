package com.musicplaylist.shuffle;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class ShuffleStrategyRegistry {

    private final Map<ShuffleMode, ShuffleStrategy> strategies = new EnumMap<>(ShuffleMode.class);

    public ShuffleStrategyRegistry(List<ShuffleStrategy> strategies) {
        for (ShuffleStrategy strategy : strategies) {
            ShuffleStrategy previous = this.strategies.put(strategy.mode(), strategy);
            if (previous != null) {
                throw new IllegalStateException("Two shuffle strategies registered for " + strategy.mode());
            }
        }
    }

    public ShuffleStrategy get(ShuffleMode mode) {
        ShuffleStrategy strategy = strategies.get(mode);
        if (strategy == null) {
            throw new IllegalStateException("No shuffle strategy registered for " + mode);
        }
        return strategy;
    }

    public Set<ShuffleMode> availableModes() {
        return strategies.keySet();
    }
}
