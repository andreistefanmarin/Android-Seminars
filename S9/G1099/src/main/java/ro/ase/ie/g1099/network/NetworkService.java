package ro.ase.ie.g1099.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlin.NotImplementedError;
import ro.ase.ie.g1099.model.Movie;

/**
 * Everything about the network lives here: the background thread, the HTTP request
 * and the JSON parsing. The activity only calls {@link #loadMovies(MoviesCallback)}
 * and receives the result on the main thread.
 */
public class NetworkService {

    // The JSON file published in the course repository
    private static final String MOVIES_URL =
            "https://raw.githubusercontent.com/mihaidoinea/DMA2026/main/data/movies.json";
    private static final int TIMEOUT_MS = 10_000;

    /** Exactly one method is called, always on the main thread, so it can update the views. */
    public interface MoviesCallback {
        void onSuccess(List<Movie> movies);

        void onError(String message);
    }

    // Network work must not run on the main thread: one background thread is enough
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    // Posts results back to the main thread
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ---------- Public API ----------

    public void loadMovies(MoviesCallback callback) {
        executor.execute(() -> {
            try {
                String json = downloadText(MOVIES_URL);
                List<Movie> movies = parseMovies(json);
                mainHandler.post(() -> callback.onSuccess(movies));
            } catch (IOException e) {
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (JSONException e) {
                mainHandler.post(() -> callback.onError("JSON error: " + e.getMessage()));
            } catch (ParseException e) {
                mainHandler.post(() -> callback.onError("Date parse error: " + e.getMessage()));
            }
        });
    }

    /** Call from the activity's onDestroy: stops a running download and drops undelivered results. */
    public void shutdown() {
        executor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
    }

    // ---------- HTTP ----------

    /** Reads the whole response body as text. Runs on the background thread. */
    private String downloadText(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);

        try {
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + responseCode);
            }

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    builder.append(line).append("\n");
                }
                return builder.toString();
            }
        } finally {
            connection.disconnect();
        }
    }

    // ---------- JSON ----------

    /** Turns the JSON array into Movie objects. The keys match the Movie fields. */
    private List<Movie> parseMovies(String json) throws JSONException, ParseException {
        List<Movie> result = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.getJSONObject(i);

            Movie movie = new Movie();
            movie.setTitle(o.getString("title"));
            movie.setRelease(dateFormat.parse(o.getString("release")));
            movie.setGenre(o.getString("genre"));
            movie.setBudget(o.getDouble("budget"));
            movie.setDuration(o.getInt("duration"));
            movie.setRating((float) o.getDouble("rating"));
            movie.setWatched(o.getBoolean("watched"));
            movie.setApproval(o.getString("approval"));
            movie.setOnWatchlist(o.getBoolean("onWatchlist"));
            movie.setPoster(o.optString("poster", ""));

            result.add(movie);
        }
        return result;
    }
}