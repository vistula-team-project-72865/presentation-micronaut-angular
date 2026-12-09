package com.example.library;

import com.example.library.stats.GenreStats;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest(transactional = false)
class StatsAndInfoTest {

    @Inject
    LibraryClient client;

    @Test
    void genreStatsAreAggregatedBySql() {
        List<GenreStats> stats = client.genreStats();
        GenreStats novels = stats.stream().filter(s -> s.genre().equals("NOVEL")).findFirst().orElseThrow();
        assertTrue(novels.bookCount() >= 5);
        assertTrue(novels.unavailableTitles() >= 1); // The Brothers Karamazov has 0 copies
    }

    @Test
    void infoShowsAuthorsAndTestEnvironment() {
        Map<String, Object> info = client.info();
        assertEquals("72865, 73586", info.get("studentIds"));
        assertTrue(String.valueOf(info.get("environments")).contains("test"));
    }
}
