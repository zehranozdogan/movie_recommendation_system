package movierecommendationsystem;

// (film id, rating) cifti. Heap rating'e gore siralar (en yuksek rootta).
public class MovieRating implements Comparable<MovieRating> {

    private final int movieId;
    private final int rating;

    public MovieRating(int movieId, int rating) {
        this.movieId = movieId;
        this.rating = rating;
    }

    public int getMovieId() {
        return movieId;
    }

    public int getRating() {
        return rating;
    }

    @Override
    public int compareTo(MovieRating other) {
        return Integer.compare(this.rating, other.rating);
    }

    @Override
    public String toString() {
        return "movie " + movieId + " -> " + rating;
    }
}
