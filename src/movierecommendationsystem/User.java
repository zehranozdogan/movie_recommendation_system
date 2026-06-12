package movierecommendationsystem;

// main_data / target_user'daki bir kullanici. Heap similarity'ye gore siralar.
public class User implements Comparable<User> {

    private final int id;
    private final int[] ratings;
    private double similarity;

    public User(int id, int[] ratings) {
        this.id = id;
        this.ratings = ratings;
        this.similarity = 0.0;
    }

    public int getId() {
        return id;
    }

    public int[] getRatings() {
        return ratings;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

    @Override
    public int compareTo(User other) {
        return Double.compare(this.similarity, other.similarity);
    }

    @Override
    public String toString() {
        return "User " + id + " (sim=" + String.format("%.4f", similarity) + ")";
    }
}
