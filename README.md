# Movie Service - Spring Boot Demo Application

A simple movie catalog web application built with Spring Boot, demonstrating Java application development best practices with a swashbuckling pirate theme! 🏴‍☠️

## Features

- **Movie Catalog**: Browse 12 classic movies with detailed information
- **Movie Details**: View comprehensive information including director, year, genre, duration, and description
- **🏴‍☠️ Movie Search**: Search the treasure chest of movies by name, ID, or genre with pirate flair!
- **Customer Reviews**: Each movie includes authentic customer reviews with ratings and avatars
- **Responsive Design**: Mobile-first design that works on all devices
- **Modern UI**: Dark theme with gradient backgrounds and smooth animations
- **Pirate Language**: Arrr! Experience movie searching with authentic pirate language and messaging

## Technology Stack

- **Java 8**
- **Spring Boot 2.0.5**
- **Maven** for dependency management
- **Log4j 2.20.0**
- **JUnit 5.8.2**
- **Thymeleaf** for templating

## Quick Start

### Prerequisites

- Java 8 or higher
- Maven 3.6+

### Run the Application

```bash
git clone https://github.com/<youruser>/sample-qdev-movies.git
cd sample-qdev-movies
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access the Application

- **Movie List**: http://localhost:8080/movies
- **Movie Details**: http://localhost:8080/movies/{id}/details (where {id} is 1-12)
- **🏴‍☠️ Movie Search**: http://localhost:8080/movies/search (with query parameters)

## Building for Production

```bash
mvn clean package
java -jar target/sample-qdev-movies-0.1.0.jar
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/amazonaws/samples/qdevmovies/
│   │       ├── movies/
│   │       │   ├── MoviesApplication.java    # Main Spring Boot application
│   │       │   ├── MoviesController.java     # REST controller for movie endpoints
│   │       │   ├── MovieService.java         # Business logic with search functionality
│   │       │   ├── Movie.java                # Movie data model
│   │       │   ├── Review.java               # Review data model
│   │       │   └── ReviewService.java        # Review business logic
│   │       └── utils/
│   │           ├── MovieIconUtils.java       # Movie icon utilities
│   │           └── MovieUtils.java           # Movie validation utilities
│   └── resources/
│       ├── application.yml                   # Application configuration
│       ├── movies.json                       # Movie data (12 movies)
│       ├── mock-reviews.json                 # Mock review data
│       ├── log4j2.xml                        # Logging configuration
│       └── templates/
│           ├── movies.html                   # Movie list with search form
│           └── movie-details.html            # Movie details page
└── test/                                     # Comprehensive unit tests
    └── java/
        └── com/amazonaws/samples/qdevmovies/movies/
            ├── MovieServiceTest.java         # Service layer tests
            └── MoviesControllerTest.java     # Controller tests with search
```

## API Endpoints

### Get All Movies
```
GET /movies
```
Returns an HTML page displaying all movies with ratings, basic information, and a pirate-themed search form.

**Response**: HTML page with movie grid and search interface

### 🏴‍☠️ Search Movies (New!)
```
GET /movies/search
```
Ahoy! Search through our treasure chest of movies using various criteria, matey!

**Query Parameters:**
- `name` (optional): Movie name to search for (partial match, case-insensitive)
- `id` (optional): Exact movie ID to find (1-12)
- `genre` (optional): Genre to search for (partial match, case-insensitive)

**Examples:**
```
# Search by movie name
http://localhost:8080/movies/search?name=the

# Search by exact ID
http://localhost:8080/movies/search?id=1

# Search by genre
http://localhost:8080/movies/search?genre=drama

# Search with multiple criteria
http://localhost:8080/movies/search?name=the&genre=action

# Search with all criteria
http://localhost:8080/movies/search?name=hero&id=2&genre=action
```

**Response**: HTML page with filtered movie results and pirate-themed messaging

**Pirate Messages:**
- Success: "Ahoy! Found X movies matchin' yer search criteria!"
- No results: "Arrr! No movies found with those criteria, me hearty. Try adjustin' yer search!"
- Invalid ID: "Shiver me timbers! That ID be invalid, matey. Try a number greater than 0!"
- Empty search: "Arrr! Ye didn't specify any search criteria, so here be all our treasures!"

### Get Movie Details
```
GET /movies/{id}/details
```
Returns an HTML page with detailed movie information and customer reviews.

**Parameters:**
- `id` (path parameter): Movie ID (1-12)

**Example:**
```
http://localhost:8080/movies/1/details
```

## Search Functionality Features

### 🏴‍☠️ Pirate-Themed Interface
- Search form styled with pirate colors (gold, brown, cream)
- Pirate emojis and nautical terminology throughout
- Error messages and success messages in pirate language
- "Search the Treasure Chest" themed interface

### Advanced Search Capabilities
- **Name Search**: Partial, case-insensitive matching
- **ID Search**: Exact match with validation
- **Genre Search**: Partial, case-insensitive matching
- **Multi-criteria**: Combine any or all search parameters
- **Form Persistence**: Search parameters are preserved after search
- **Genre Dropdown**: Pre-populated with all available genres

### Edge Case Handling
- Empty search criteria returns all movies
- Invalid IDs (negative, zero) show appropriate error messages
- No results found displays helpful pirate-themed message
- Whitespace trimming for robust search
- Parameter validation with user-friendly feedback

### Responsive Design
- Mobile-friendly search form
- Grid layout adapts to screen size
- Touch-friendly buttons and inputs
- Consistent styling with existing movie cards

## Available Movie Data

The application includes 12 movies across various genres:
- **Drama**: The Prison Escape, Life Journey, The Factory Owner
- **Crime/Drama**: The Family Boss, Urban Stories, The Wise Guys
- **Action/Crime**: The Masked Hero
- **Action/Sci-Fi**: Dream Heist, The Virtual World
- **Adventure/Fantasy**: The Quest for the Ring
- **Adventure/Sci-Fi**: Space Wars: The Beginning
- **Drama/Thriller**: Underground Club

## Testing

Run the comprehensive test suite:

```bash
# Run all tests
mvn test

# Run specific test classes
mvn test -Dtest=MovieServiceTest
mvn test -Dtest=MoviesControllerTest
```

**Test Coverage:**
- **MovieServiceTest**: 15+ test cases covering all search scenarios
- **MoviesControllerTest**: 12+ test cases covering controller endpoints
- **Edge Cases**: Invalid parameters, empty results, pirate messaging
- **Integration**: End-to-end search workflow testing

## Troubleshooting

### Port 8080 already in use

Run on a different port:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Build failures

Clean and rebuild:
```bash
mvn clean compile
```

### Search not working

1. Check that all movies are loaded: `GET /movies`
2. Verify search parameters are properly encoded in URL
3. Check application logs for pirate-themed debug messages
4. Ensure JavaScript is enabled for enhanced form experience

## Contributing

This project is designed as a demonstration application. Feel free to:
- Add more movies to the catalog (`movies.json`)
- Enhance the UI/UX with more pirate themes
- Add new search features (rating range, year range, director search)
- Improve the responsive design
- Add more pirate language and nautical terminology
- Implement advanced filtering options

### Adding New Movies

To add movies to the treasure chest:
1. Edit `src/main/resources/movies.json`
2. Follow the existing JSON structure
3. Ensure unique IDs
4. Restart the application

### Extending Search Functionality

The search system is designed to be easily extensible:
- Add new search parameters to `MovieService.searchMovies()`
- Update the HTML form in `movies.html`
- Add corresponding controller parameters
- Write tests for new functionality

## License

This sample code is licensed under the MIT-0 License. See the LICENSE file.

---

**Arrr! May fair winds fill yer sails as ye explore this treasure chest of movies! 🏴‍☠️⚓**
