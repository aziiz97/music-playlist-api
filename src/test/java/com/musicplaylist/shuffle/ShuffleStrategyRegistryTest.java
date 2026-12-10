package com.musicplaylist.shuffle;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShuffleStrategyRegistryTest {

    private final Random random = new Random();

    @Test
    void resolvesEachMode() {
        ShuffleStrategyRegistry registry = new ShuffleStrategyRegistry(List.of(
                new RandomShuffleStrategy(random),
                new SmartShuffleStrategy(random),
                new GenreBalancedShuffleStrategy(random)));

        assertThat(registry.availableModes()).containsExactlyInAnyOrder(ShuffleMode.values());
        assertThat(registry.get(ShuffleMode.SMART)).isInstanceOf(SmartShuffleStrategy.class);
        assertThat(registry.get(ShuffleMode.GENRE_BALANCED)).isInstanceOf(GenreBalancedShuffleStrategy.class);
    }

    @Test
    void rejectsTwoStrategiesForTheSameMode() {
        assertThatThrownBy(() -> new ShuffleStrategyRegistry(List.of(
                new RandomShuffleStrategy(random),
                new RandomShuffleStrategy(random))))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void failsForMissingStrategy() {
        ShuffleStrategyRegistry registry = new ShuffleStrategyRegistry(List.of(new RandomShuffleStrategy(random)));

        assertThatThrownBy(() -> registry.get(ShuffleMode.SMART)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void parsesModeLeniently() {
        assertThat(ShuffleMode.fromValue("smart")).isEqualTo(ShuffleMode.SMART);
        assertThat(ShuffleMode.fromValue(" genre-balanced ")).isEqualTo(ShuffleMode.GENRE_BALANCED);
        assertThatThrownBy(() -> ShuffleMode.fromValue("loud")).isInstanceOf(IllegalArgumentException.class);
    }
}
