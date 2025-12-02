package com.amazonaws.samples.qdevmovies.movies;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

@Service
public class MovieService {
    private static final Logger logger = LogManager.getLogger(MovieService.class);
    private final List<Movie> movies;
    private final Map<Long, Movie> movieMap;

    public MovieService() {
        this.movies = loadMoviesFromJson();
        this.movieMap = new HashMap<>();
        for (Movie movie : movies) {
            movieMap.put(movie.getId(), movie);
        }
    }

    private List<Movie> loadMoviesFromJson() {
        List<Movie> movieList = new ArrayList<>();
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("movies.json");
            if (inputStream != null) {
                Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8.name());
                String jsonContent = scanner.useDelimiter("\\A").next();
                scanner.close();
                
                JSONArray moviesArray = new JSONArray(jsonContent);
                for (int i = 0; i < moviesArray.length(); i++) {
                    JSONObject movieObj = moviesArray.getJSONObject(i);
                    movieList.add(new Movie(
                        movieObj.getLong("id"),
                        movieObj.getString("movieName"),
                        movieObj.getString("director"),
                        movieObj.getInt("year"),
                        movieObj.getString("genre"),
                        movieObj.getString("description"),
                        movieObj.getInt("duration"),
                        movieObj.getDouble("imdbRating")
                    ));
                }
            }
        } catch (Exception e) {
            logger.error("Failed to load movies from JSON: {}", e.getMessage());
        }
        return movieList;
    }

    public List<Movie> getAllMovies() {
        return movies;
    }

    public Optional<Movie> getMovieById(Long id) {
        if (id == null || id <= 0) {
            return Optional.empty();
        }
        return Optional.ofNullable(movieMap.get(id));
    }

    /**
     * Searches for movies based on provided criteria with pirate flair!
     * Arrr! This method be searchin' through our treasure chest of movies, matey!
     * 
     * @param name Movie name to search for (partial match, case-insensitive)
     * @param id Exact movie ID to find
     * @param genre Genre to search for (partial match, case-insensitive)
     * @return List of movies matching the search criteria
     */
    public List<Movie> searchMovies(String name, Long id, String genre) {
        logger.info("Ahoy! Searchin' for movies with name: '{}', id: '{}', genre: '{}'", name, id, genre);
        
        List<Movie> results = movies.stream()
            .filter(movie -> matchesName(movie, name))
            .filter(movie -> matchesId(movie, id))
            .filter(movie -> matchesGenre(movie, genre))
            .collect(Collectors.toList());
        
        if (results.isEmpty()) {
            logger.info("Arrr! No treasure found with those search criteria, me hearty!");
        } else {
            logger.info("Shiver me timbers! Found {} movies in our treasure chest!", results.size());
        }
        
        return results;
    }

    /**
     * Checks if movie name matches the search criteria
     */
    private boolean matchesName(Movie movie, String name) {
        if (name == null || name.trim().isEmpty()) {
            return true; // No name filter applied
        }
        return movie.getMovieName().toLowerCase().contains(name.toLowerCase().trim());
    }

    /**
     * Checks if movie ID matches the search criteria
     */
    private boolean matchesId(Movie movie, Long id) {
        if (id == null || id <= 0) {
            return true; // No ID filter applied
        }
        return movie.getId() == id;
    }

    /**
     * Checks if movie genre matches the search criteria
     */
    private boolean matchesGenre(Movie movie, String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            return true; // No genre filter applied
        }
        return movie.getGenre().toLowerCase().contains(genre.toLowerCase().trim());
    }

    /**
     * Gets all unique genres from the movie collection
     * Useful for populating search form dropdowns
     */
    public List<String> getAllGenres() {
        return movies.stream()
            .map(Movie::getGenre)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }
}
