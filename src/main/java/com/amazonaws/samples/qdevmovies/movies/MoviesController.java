package com.amazonaws.samples.qdevmovies.movies;

import com.amazonaws.samples.qdevmovies.utils.MovieIconUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

@Controller
public class MoviesController {
    private static final Logger logger = LogManager.getLogger(MoviesController.class);

    @Autowired
    private MovieService movieService;

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/movies")
    public String getMovies(org.springframework.ui.Model model) {
        logger.info("Fetching movies");
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("allGenres", movieService.getAllGenres());
        model.addAttribute("isSearchResult", false);
        return "movies";
    }

    @GetMapping("/movies/search")
    public String searchMovies(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "id", required = false) Long id,
            @RequestParam(value = "genre", required = false) String genre,
            org.springframework.ui.Model model) {
        
        logger.info("Ahoy! Searchin' for movies with name: '{}', id: '{}', genre: '{}'", name, id, genre);
        
        // Validate parameters
        if (isEmptySearch(name, id, genre)) {
            logger.info("Empty search parameters, showin' all movies in the treasure chest!");
            model.addAttribute("movies", movieService.getAllMovies());
            model.addAttribute("searchMessage", "Arrr! Ye didn't specify any search criteria, so here be all our treasures!");
        } else {
            // Validate ID parameter if provided
            if (id != null && id <= 0) {
                logger.warn("Invalid movie ID provided: {}", id);
                model.addAttribute("movies", List.of());
                model.addAttribute("searchMessage", "Shiver me timbers! That ID be invalid, matey. Try a number greater than 0!");
                model.addAttribute("hasError", true);
            } else {
                List<Movie> searchResults = movieService.searchMovies(name, id, genre);
                model.addAttribute("movies", searchResults);
                
                if (searchResults.isEmpty()) {
                    model.addAttribute("searchMessage", "Arrr! No movies found with those criteria, me hearty. Try adjustin' yer search!");
                } else {
                    String resultMessage = String.format("Ahoy! Found %d movie%s matchin' yer search criteria!", 
                        searchResults.size(), searchResults.size() == 1 ? "" : "s");
                    model.addAttribute("searchMessage", resultMessage);
                }
            }
        }
        
        // Add search parameters back to model for form persistence
        addSearchAttributesToModel(model, name, id, genre);
        
        return "movies";
    }

    /**
     * Optimized helper method to add search-related attributes to the model
     */
    private void addSearchAttributesToModel(org.springframework.ui.Model model, String name, Long id, String genre) {
        model.addAttribute("searchName", name == null ? "" : name);
        model.addAttribute("searchId", id == null ? "" : id.toString());
        model.addAttribute("searchGenre", genre == null ? "" : genre);
        model.addAttribute("allGenres", movieService.getAllGenres());
        model.addAttribute("isSearchResult", true);
    }

    /**
     * Checks if all search parameters are empty or null
     */
    private boolean isEmptySearch(String name, Long id, String genre) {
        return (name == null || name.trim().isEmpty()) && 
               (id == null) && 
               (genre == null || genre.trim().isEmpty());
    }

    @GetMapping("/movies/{id}/details")
    public String getMovieDetails(@PathVariable("id") Long movieId, org.springframework.ui.Model model) {
        logger.info("Fetching details for movie ID: {}", movieId);
        
        Optional<Movie> movieOpt = movieService.getMovieById(movieId);
        if (!movieOpt.isPresent()) {
            logger.warn("Movie with ID {} not found", movieId);
            model.addAttribute("title", "Movie Not Found");
            model.addAttribute("message", "Movie with ID " + movieId + " was not found.");
            return "error";
        }
        
        Movie movie = movieOpt.get();
        model.addAttribute("movie", movie);
        model.addAttribute("movieIcon", MovieIconUtils.getMovieIcon(movie.getMovieName()));
        model.addAttribute("allReviews", reviewService.getReviewsForMovie(movie.getId()));
        
        return "movie-details";
    }
}