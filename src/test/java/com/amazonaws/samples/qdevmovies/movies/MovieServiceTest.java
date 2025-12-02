package com.amazonaws.samples.qdevmovies.movies;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MovieService search functionality
 * Arrr! These tests be makin' sure our treasure huntin' works properly!
 */
public class MovieServiceTest {

    private MovieService movieService;

    @BeforeEach
    public void setUp() {
        movieService = new MovieService();
    }

    @Test
    @DisplayName("Should return all movies when no search criteria provided")
    public void testSearchMovies_NoSearchCriteria() {
        List<Movie> results = movieService.searchMovies(null, null, null);
        
        assertNotNull(results);
        assertEquals(movieService.getAllMovies().size(), results.size());
    }

    @Test
    @DisplayName("Should return all movies when empty search criteria provided")
    public void testSearchMovies_EmptySearchCriteria() {
        List<Movie> results = movieService.searchMovies("", null, "");
        
        assertNotNull(results);
        assertEquals(movieService.getAllMovies().size(), results.size());
    }

    @Test
    @DisplayName("Should find movies by partial name match (case insensitive)")
    public void testSearchMovies_ByName() {
        // Search for movies containing "the" (should find multiple)
        List<Movie> results = movieService.searchMovies("the", null, null);
        
        assertNotNull(results);
        assertTrue(results.size() > 0);
        
        // Verify all results contain "the" in the name (case insensitive)
        for (Movie movie : results) {
            assertTrue(movie.getMovieName().toLowerCase().contains("the"));
        }
    }

    @Test
    @DisplayName("Should find movies by exact ID")
    public void testSearchMovies_ById() {
        List<Movie> results = movieService.searchMovies(null, 1L, null);
        
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(1L, results.get(0).getId());
    }

    @Test
    @DisplayName("Should find movies by genre (partial match, case insensitive)")
    public void testSearchMovies_ByGenre() {
        // Search for "drama" genre
        List<Movie> results = movieService.searchMovies(null, null, "drama");
        
        assertNotNull(results);
        assertTrue(results.size() > 0);
        
        // Verify all results contain "drama" in the genre (case insensitive)
        for (Movie movie : results) {
            assertTrue(movie.getGenre().toLowerCase().contains("drama"));
        }
    }

    @Test
    @DisplayName("Should find movies matching multiple criteria")
    public void testSearchMovies_MultipleCriteria() {
        // Search for movies with "the" in name AND "action" in genre
        List<Movie> results = movieService.searchMovies("the", null, "action");
        
        assertNotNull(results);
        
        // Verify all results match both criteria
        for (Movie movie : results) {
            assertTrue(movie.getMovieName().toLowerCase().contains("the"));
            assertTrue(movie.getGenre().toLowerCase().contains("action"));
        }
    }

    @Test
    @DisplayName("Should return empty list when no movies match criteria")
    public void testSearchMovies_NoMatches() {
        List<Movie> results = movieService.searchMovies("nonexistentmovie", null, null);
        
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list for invalid ID")
    public void testSearchMovies_InvalidId() {
        List<Movie> results = movieService.searchMovies(null, 999L, null);
        
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    @DisplayName("Should handle whitespace in search parameters")
    public void testSearchMovies_WithWhitespace() {
        List<Movie> results = movieService.searchMovies("  the  ", null, "  drama  ");
        
        assertNotNull(results);
        
        // Should find movies despite whitespace
        for (Movie movie : results) {
            assertTrue(movie.getMovieName().toLowerCase().contains("the"));
            assertTrue(movie.getGenre().toLowerCase().contains("drama"));
        }
    }

    @Test
    @DisplayName("Should return all unique genres")
    public void testGetAllGenres() {
        List<String> genres = movieService.getAllGenres();
        
        assertNotNull(genres);
        assertTrue(genres.size() > 0);
        
        // Verify no duplicates
        assertEquals(genres.size(), genres.stream().distinct().count());
        
        // Verify genres are sorted
        for (int i = 1; i < genres.size(); i++) {
            assertTrue(genres.get(i - 1).compareTo(genres.get(i)) <= 0);
        }
    }

    @Test
    @DisplayName("Should handle case insensitive genre search")
    public void testSearchMovies_CaseInsensitiveGenre() {
        List<Movie> lowerCaseResults = movieService.searchMovies(null, null, "drama");
        List<Movie> upperCaseResults = movieService.searchMovies(null, null, "DRAMA");
        List<Movie> mixedCaseResults = movieService.searchMovies(null, null, "DrAmA");
        
        assertNotNull(lowerCaseResults);
        assertNotNull(upperCaseResults);
        assertNotNull(mixedCaseResults);
        
        // All should return the same results
        assertEquals(lowerCaseResults.size(), upperCaseResults.size());
        assertEquals(lowerCaseResults.size(), mixedCaseResults.size());
    }

    @Test
    @DisplayName("Should handle case insensitive name search")
    public void testSearchMovies_CaseInsensitiveName() {
        List<Movie> lowerCaseResults = movieService.searchMovies("the", null, null);
        List<Movie> upperCaseResults = movieService.searchMovies("THE", null, null);
        List<Movie> mixedCaseResults = movieService.searchMovies("ThE", null, null);
        
        assertNotNull(lowerCaseResults);
        assertNotNull(upperCaseResults);
        assertNotNull(mixedCaseResults);
        
        // All should return the same results
        assertEquals(lowerCaseResults.size(), upperCaseResults.size());
        assertEquals(lowerCaseResults.size(), mixedCaseResults.size());
    }

    @Test
    @DisplayName("Should handle zero and negative IDs gracefully")
    public void testSearchMovies_EdgeCaseIds() {
        List<Movie> zeroIdResults = movieService.searchMovies(null, 0L, null);
        List<Movie> negativeIdResults = movieService.searchMovies(null, -1L, null);
        
        assertNotNull(zeroIdResults);
        assertNotNull(negativeIdResults);
        
        // Should return all movies when ID is invalid (0 or negative)
        assertEquals(movieService.getAllMovies().size(), zeroIdResults.size());
        assertEquals(movieService.getAllMovies().size(), negativeIdResults.size());
    }
}