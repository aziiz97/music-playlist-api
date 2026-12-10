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
    void compatibleGenresAreTheGenresWithAPositiveCompatibility() {
        for (Genre genre : Genre.values()) {
            for (Genre other : Genre.values()) {
                assertThat(genre.compatibleGenres().contains(other))
                        .isEqualTo(genre.compatibilityWith(other) > 0);
            }
        }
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
