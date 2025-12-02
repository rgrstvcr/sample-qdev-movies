package com.amazonaws.samples.qdevmovies.movies;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.ui.Model;
import org.springframework.ui.ExtendedModelMap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MoviesController including search functionality
 * Arrr! These tests be makin' sure our movie treasure huntin' controller works ship-shape!
 */
public class MoviesControllerTest {

    private MoviesController moviesController;
    private Model model;
    private MovieService mockMovieService;
    private ReviewService mockReviewService;

    @BeforeEach
    public void setUp() {
        moviesController = new MoviesController();
        model = new ExtendedModelMap();
        
        // Create mock services with test data
        mockMovieService = new MovieService() {
            private final List<Movie> testMovies = Arrays.asList(
                new Movie(1L, "The Test Movie", "Test Director", 2023, "Drama", "Test description", 120, 4.5),
                new Movie(2L, "Action Hero", "Action Director", 2022, "Action", "Action description", 110, 4.0),
                new Movie(3L, "The Comedy Show", "Comedy Director", 2021, "Comedy", "Comedy description", 95, 3.5)
            );
            
            @Override
            public List<Movie> getAllMovies() {
                return testMovies;
            }
            
            @Override
            public Optional<Movie> getMovieById(Long id) {
                return testMovies.stream().filter(m -> m.getId().equals(id)).findFirst();
            }
            
            @Override
            public List<Movie> searchMovies(String name, Long id, String genre) {
                return testMovies.stream()
                    .filter(movie -> name == null || name.trim().isEmpty() || 
                            movie.getMovieName().toLowerCase().contains(name.toLowerCase().trim()))
                    .filter(movie -> id == null || id <= 0 || movie.getId().equals(id))
                    .filter(movie -> genre == null || genre.trim().isEmpty() || 
                            movie.getGenre().toLowerCase().contains(genre.toLowerCase().trim()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            @Override
            public List<String> getAllGenres() {
                return Arrays.asList("Action", "Comedy", "Drama");
            }
        };
        
        mockReviewService = new ReviewService() {
            @Override
            public List<Review> getReviewsForMovie(long movieId) {
                return new ArrayList<>();
            }
        };
        
        // Inject mocks using reflection
        try {
            java.lang.reflect.Field movieServiceField = MoviesController.class.getDeclaredField("movieService");
            movieServiceField.setAccessible(true);
            movieServiceField.set(moviesController, mockMovieService);
            
            java.lang.reflect.Field reviewServiceField = MoviesController.class.getDeclaredField("reviewService");
            reviewServiceField.setAccessible(true);
            reviewServiceField.set(moviesController, mockReviewService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mock services", e);
        }
    }

    @Test
    @DisplayName("Should return movies page with all movies and genres")
    public void testGetMovies() {
        String result = moviesController.getMovies(model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        // Verify model attributes
        assertTrue(model.containsAttribute("movies"));
        assertTrue(model.containsAttribute("allGenres"));
        assertTrue(model.containsAttribute("isSearchResult"));
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(3, movies.size());
        
        assertFalse((Boolean) model.asMap().get("isSearchResult"));
    }

    @Test
    @DisplayName("Should search movies by name and return results")
    public void testSearchMovies_ByName() {
        String result = moviesController.searchMovies("test", null, null, model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        // Verify search results
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(1, movies.size());
        assertEquals("The Test Movie", movies.get(0).getMovieName());
        
        // Verify pirate message
        String searchMessage = (String) model.asMap().get("searchMessage");
        assertNotNull(searchMessage);
        assertTrue(searchMessage.contains("Ahoy!"));
        assertTrue(searchMessage.contains("1 movie"));
        
        // Verify search parameters are preserved
        assertEquals("test", model.asMap().get("searchName"));
        assertTrue((Boolean) model.asMap().get("isSearchResult"));
    }

    @Test
    @DisplayName("Should search movies by ID and return single result")
    public void testSearchMovies_ById() {
        String result = moviesController.searchMovies(null, 2L, null, model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(1, movies.size());
        assertEquals(2L, movies.get(0).getId().longValue());
        assertEquals("Action Hero", movies.get(0).getMovieName());
    }

    @Test
    @DisplayName("Should search movies by genre and return matching results")
    public void testSearchMovies_ByGenre() {
        String result = moviesController.searchMovies(null, null, "action", model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(1, movies.size());
        assertEquals("Action", movies.get(0).getGenre());
    }

    @Test
    @DisplayName("Should return all movies when no search criteria provided")
    public void testSearchMovies_EmptySearch() {
        String result = moviesController.searchMovies(null, null, null, model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(3, movies.size());
        
        // Verify pirate message for empty search
        String searchMessage = (String) model.asMap().get("searchMessage");
        assertNotNull(searchMessage);
        assertTrue(searchMessage.contains("Arrr!"));
        assertTrue(searchMessage.contains("didn't specify"));
    }

    @Test
    @DisplayName("Should handle invalid ID with pirate error message")
    public void testSearchMovies_InvalidId() {
        String result = moviesController.searchMovies(null, -1L, null, model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertTrue(movies.isEmpty());
        
        // Verify pirate error message
        String searchMessage = (String) model.asMap().get("searchMessage");
        assertNotNull(searchMessage);
        assertTrue(searchMessage.contains("Shiver me timbers!"));
        assertTrue(searchMessage.contains("invalid"));
        
        // Verify error flag
        assertTrue((Boolean) model.asMap().get("hasError"));
    }

    @Test
    @DisplayName("Should return empty results with pirate message when no matches found")
    public void testSearchMovies_NoMatches() {
        String result = moviesController.searchMovies("nonexistent", null, null, model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertTrue(movies.isEmpty());
        
        // Verify pirate no-results message
        String searchMessage = (String) model.asMap().get("searchMessage");
        assertNotNull(searchMessage);
        assertTrue(searchMessage.contains("Arrr!"));
        assertTrue(searchMessage.contains("No movies found"));
    }

    @Test
    @DisplayName("Should search with multiple criteria")
    public void testSearchMovies_MultipleCriteria() {
        String result = moviesController.searchMovies("the", null, "comedy", model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(1, movies.size());
        assertEquals("The Comedy Show", movies.get(0).getMovieName());
        assertEquals("Comedy", movies.get(0).getGenre());
    }

    @Test
    @DisplayName("Should preserve search parameters in model")
    public void testSearchMovies_ParameterPersistence() {
        String result = moviesController.searchMovies("test movie", 1L, "drama", model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        // Verify all search parameters are preserved
        assertEquals("test movie", model.asMap().get("searchName"));
        assertEquals("1", model.asMap().get("searchId"));
        assertEquals("drama", model.asMap().get("searchGenre"));
        
        // Verify genres list is available
        assertTrue(model.containsAttribute("allGenres"));
        @SuppressWarnings("unchecked")
        List<String> genres = (List<String>) model.asMap().get("allGenres");
        assertEquals(3, genres.size());
    }

    @Test
    @DisplayName("Should handle empty string parameters as null")
    public void testSearchMovies_EmptyStringParameters() {
        String result = moviesController.searchMovies("", null, "", model);
        
        assertNotNull(result);
        assertEquals("movies", result);
        
        // Should return all movies (empty strings treated as no criteria)
        @SuppressWarnings("unchecked")
        List<Movie> movies = (List<Movie>) model.asMap().get("movies");
        assertEquals(3, movies.size());
        
        // Verify empty parameters are preserved as empty strings
        assertEquals("", model.asMap().get("searchName"));
        assertEquals("", model.asMap().get("searchGenre"));
    }

    // Original tests
    @Test
    @DisplayName("Should return movie details page for valid ID")
    public void testGetMovieDetails() {
        String result = moviesController.getMovieDetails(1L, model);
        assertNotNull(result);
        assertEquals("movie-details", result);
    }

    @Test
    @DisplayName("Should return error page for invalid movie ID")
    public void testGetMovieDetailsNotFound() {
        String result = moviesController.getMovieDetails(999L, model);
        assertNotNull(result);
        assertEquals("error", result);
    }

    @Test
    @DisplayName("Should integrate with movie service correctly")
    public void testMovieServiceIntegration() {
        List<Movie> movies = mockMovieService.getAllMovies();
        assertEquals(3, movies.size());
        assertEquals("The Test Movie", movies.get(0).getMovieName());
    }
}
