package movierecommendationsystem;

// Combo box'ta film adini gosteren sarmalayici (id'yi de tutar)
public class MovieItem {

    private final int movieId;
    private final String title;

    public MovieItem(int movieId, String title) {
        this.movieId = movieId;
        this.title = title;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}
