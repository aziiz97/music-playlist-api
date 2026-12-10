package com.musicplaylist.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GenreTest {

    @Test
    void sameGenreIsFullyCompatible() {
        assertThat(Genre.JAZZ.compatibilityWith(Genre.JAZZ)).isEqualTo(1.0);
    }

    @Test
    void relatedGenresArePartiallyCompatible() {
        assertThat(Genre.ROCK.compatibilityWith(Genre.METAL)).isEqualTo(0.5);
    }

    @Test
    void unrelatedGenresAreNotCompatible() {
        assertThat(Genre.CLASSICAL.compatibilityWith(Genre.METAL)).isZero();
    }

    @Test
    void compatibilityIsSymmetric() {
        for (Genre a : Genre.values()) {
            for (Genre b : Genre.values()) {
                assertThat(a.compatibilityWith(b)).isEqualTo(b.compatibilityWith(a));
            }
        }
    }
}
