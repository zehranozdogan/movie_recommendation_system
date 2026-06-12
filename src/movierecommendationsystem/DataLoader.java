package movierecommendationsystem;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 3 CSV dosyasini okur: main_data (600 kullanici), target_user (10), movies (id -> ad)
public class DataLoader {

    public static final String MAIN_FILE = "main_data.csv";
    public static final String TARGET_FILE = "target_user.csv";
    public static final String MOVIES_FILE = "movies.csv";

    private static File baseDir = null;   // file chooser ile secilen klasor

    private int[] movieIds;                         // movieIds[c] = c. kolonun film id'si
    private Map<Integer, Integer> columnOfMovieId;  // film id -> kolon
    private List<User> mainUsers;
    private List<User> targetUsers;
    private Map<Integer, String> movieTitles;

    public static void setBaseDir(File dir) {
        baseDir = dir;
    }

    public void loadAll() throws IOException {
        this.movieTitles = readMovies(resolve(MOVIES_FILE));
        this.mainUsers = readMatrix(resolve(MAIN_FILE));
        this.targetUsers = readMatrix(resolve(TARGET_FILE));
    }

    public List<User> getMainUsers() {
        return mainUsers;
    }

    public List<User> getTargetUsers() {
        return targetUsers;
    }

    public int[] getMovieIds() {
        return movieIds;
    }

    public int getMovieCount() {
        return movieIds == null ? 0 : movieIds.length;
    }

    public Map<Integer, String> getMovieTitles() {
        return movieTitles;
    }

    public String movieName(int movieId) {
        String title = movieTitles.get(movieId);
        return (title != null && !title.isEmpty()) ? title : ("Movie #" + movieId);
    }

    // movies.csv'de adi olan film mi (kolonlarin yaklasik %40'inin adi yok)
    public boolean hasTitle(int movieId) {
        String title = movieTitles.get(movieId);
        return title != null && !title.isEmpty();
    }

    public User getTargetUser(int id) {
        for (User u : targetUsers) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    public int columnOf(int movieId) {
        Integer c = columnOfMovieId.get(movieId);
        return (c == null) ? -1 : c;
    }

    // matris dosyasini okur (ilk cagri header'daki film id'lerini de kaydeder)
    private List<User> readMatrix(File file) throws IOException {
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String headerLine = br.readLine();
            if (headerLine == null) {
                throw new IOException("Empty file: " + file.getName());
            }
            if (movieIds == null) {
                // FIX: header'daki \r karakterini temizle
                String[] header = headerLine.replace("\r", "").split(",", -1);
                movieIds = new int[header.length - 1];
                columnOfMovieId = new HashMap<>();
                for (int c = 1; c < header.length; c++) {
                    int id = Integer.parseInt(header[c].trim());
                    movieIds[c - 1] = id;
                    columnOfMovieId.put(id, c - 1);
                }
            }
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                // FIX: satir sonundaki \r karakterini temizle
                String[] tokens = line.replace("\r", "").split(",", -1);
                int userId = Integer.parseInt(tokens[0].trim());
                int[] ratings = new int[movieIds.length];
                for (int c = 0; c < movieIds.length; c++) {
                    // FIX: token'dan \r temizle, bos ise 0 yaz
                    String t = tokens[c + 1].trim().replace("\r", "");
                    ratings[c] = t.isEmpty() ? 0 : Integer.parseInt(t);
                }
                users.add(new User(userId, ratings));
            }
        }
        return users;
    }

    private Map<Integer, String> readMovies(File file) throws IOException {
        Map<Integer, String> titles = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                List<String> fields = parseCsvLine(line);
                if (fields.size() < 2) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(fields.get(0).trim());
                    // FIX: title sonundaki \r karakterini temizle
                    String title = fields.get(1).trim().replace("\r", "");
                    titles.put(id, title);
                } catch (NumberFormatException ignore) {
                }
            }
        }
        return titles;
    }

    // tirnak icindeki virgulleri korur: 9008,"Invisible Man Returns, The (1940)",...
    static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    result.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(ch);
                }
            }
        }
        result.add(sb.toString());
        return result;
    }

    // CSV'leri calisma dizini, ust klasorler ve JAR'in yaninda arar
    private File resolve(String fileName) throws IOException {
        List<File> candidates = new ArrayList<>();
        if (baseDir != null) {
            candidates.add(new File(baseDir, fileName));
        }
        candidates.add(new File(fileName));
        candidates.add(new File("MovieRecommendationSystem", fileName));
        candidates.add(new File("..", fileName));
        candidates.add(new File("../..", fileName));

        File codeDir = codeSourceDir();
        for (int up = 0; up < 4 && codeDir != null; up++) {
            candidates.add(new File(codeDir, fileName));
            codeDir = codeDir.getParentFile();
        }

        for (File f : candidates) {
            if (f.isFile()) {
                return f;
            }
        }
        throw new IOException("Could not find data file: " + fileName);
    }

    private static File codeSourceDir() {
        try {
            java.net.URL url = DataLoader.class.getProtectionDomain()
                    .getCodeSource().getLocation();
            File f = new File(url.toURI());
            return f.isFile() ? f.getParentFile() : f;
        } catch (Exception e) {
            return null;
        }
    }
}