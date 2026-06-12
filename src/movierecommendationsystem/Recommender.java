package movierecommendationsystem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Oneri motoru: similarity -> kullanici heap'i -> X kullanici -> her birinden K film
public class Recommender {

    private final DataLoader data;

    public Recommender(DataLoader data) {
        this.data = data;
    }

    // Bir benzer kullanicidan gelen onerileri gruplu tutar
    public static class UserMovies {
        public final int userId;
        public final double similarity;
        public final List<String> movies;

        public UserMovies(int userId, double similarity, List<String> movies) {
            this.userId = userId;
            this.similarity = similarity;
            this.movies = movies;
        }
    }

    public List<UserMovies> recommendDetailed(int[] targetVector, int x, int k) {
        // tum kullanicilari similarity'ye gore heap'e ekle
        MaxHeap<User> userHeap = new MaxHeap<>(data.getMainUsers().size());
        for (User u : data.getMainUsers()) {
            double sim = CosineSimilarity.cosine(targetVector, u.getRatings());
            u.setSimilarity(sim);
            userHeap.insert(u);
        }

        List<UserMovies> groups = new ArrayList<>();
        int[] movieIds = data.getMovieIds();

        // FIX: tum kullanicilar arasinda duplicate film onerisini engelle
        Set<String> globalSeen = new HashSet<>();

        // en benzer X kullaniciyi cek
        for (int i = 0; i < x && !userHeap.isEmpty(); i++) {
            User user = userHeap.extractMax();

            // bu kullanicinin filmlerini rating'e gore ikinci bir heap'e koy
            MaxHeap<MovieRating> movieHeap = new MaxHeap<>();
            int[] ratings = user.getRatings();
            for (int c = 0; c < ratings.length; c++) {
                // izlemis + adi olan + hedefin henuz izlemedigi filmler
                if (ratings[c] > 0
                        && data.hasTitle(movieIds[c])
                        && targetVector[c] == 0) {
                    movieHeap.insert(new MovieRating(movieIds[c], ratings[c]));
                }
            }

            // FIX: collected sayaci ile tam K film topla;
            // globalSeen duplicate'leri atlarken sayaci ilerletme
            List<String> movies = new ArrayList<>();
            int collected = 0;
            while (collected < k && !movieHeap.isEmpty()) {
                MovieRating mr = movieHeap.extractMax();
                String name = data.movieName(mr.getMovieId());
                if (globalSeen.add(name)) {
                    movies.add(name);
                    collected++;
                }
            }

            groups.add(new UserMovies(user.getId(), user.getSimilarity(), movies));
        }
        return groups;
    }

    public List<String> recommend(int[] targetVector, int x, int k) {
        List<String> flat = new ArrayList<>();
        for (UserMovies group : recommendDetailed(targetVector, x, k)) {
            flat.addAll(group.movies);
        }
        return flat;
    }

    // Tab B: secilen filmlerden kullanici vektoru olustur (digerleri 0)
    public int[] buildUserVector(int[] selectedMovieIds, int[] selectedRatings) {
        int[] vector = new int[data.getMovieCount()];
        for (int i = 0; i < selectedMovieIds.length; i++) {
            int col = data.columnOf(selectedMovieIds[i]);
            if (col >= 0) {
                vector[col] = selectedRatings[i];
            }
        }
        return vector;
    }
}