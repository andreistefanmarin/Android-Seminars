/*
TEST SUBJECT:
1) After an add or update operation, implement a snackbar option to revert it and display a toast message accordingly.
   Also display a message when users clicks the back button on item activity.
2) A long press on a movie item (a row in the recyclerview) opens a pop up menu with two options: share and duplicate.
   The first option share will start an implicit ACTION_SEND intent through a chooser. The text that you send is title, genre, release and rating.
   The duplicate button will insert a copy of the movie directly below the original with the name title - copy.
*/
package ro.ase.ie.g1099.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import ro.ase.ie.g1099.R;
import ro.ase.ie.g1099.adapter.MovieAdapter;
import ro.ase.ie.g1099.model.Movie;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieListener {

    protected static final String POSITION_EXTRA = "position";
    protected static final String MOVIE_EXTRA = "movie";
    private FloatingActionButton fabInsert;
    private RecyclerView recyclerView;
    private ActivityResultLauncher<Intent> launcher;
    private final List<Movie> movies = new ArrayList<>();
    private MovieAdapter movieAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addSampleMovies();
        movieAdapter = new MovieAdapter(movies, this);

        initControls();
        initListeners();

        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == RESULT_OK && o.getData() != null) {
                            Intent intent = o.getData();
                            Movie incomingMovie = (Movie) intent.getSerializableExtra(MOVIE_EXTRA);
                            int position = intent.getIntExtra(POSITION_EXTRA, -1);

                            Movie backupMovie = (position != -1) ? movies.get(position) : null;
                            int finalPos = (position == -1) ? movies.size() : position;

                            if (position == -1) {
                                movies.add(incomingMovie);
                                movieAdapter.notifyItemInserted(finalPos);
                            } else {
                                movies.set(position, incomingMovie);
                                movieAdapter.notifyItemChanged(position);
                            }

                            String snackbarText = (position == -1) ? "Movie added" : "Movie updated";
                            Snackbar.make(recyclerView, snackbarText, Snackbar.LENGTH_LONG)
                                    .setAction("UNDO", v -> {
                                        if (position == -1) {
                                            movies.remove(finalPos);
                                            movieAdapter.notifyItemRemoved(finalPos);
                                            Toast.makeText(MainActivity.this, "Add reverted", Toast.LENGTH_SHORT).show();
                                        } else {
                                            movies.set(position, backupMovie);
                                            movieAdapter.notifyItemChanged(position);
                                            Toast.makeText(MainActivity.this, "Update reverted", Toast.LENGTH_SHORT).show();
                                        }
                                    }).show();
                        }
                    }
                });
    }

    private void initListeners() {
        fabInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ItemActivity.class);
                launcher.launch(intent);
            }
        });
    }

    private void initControls() {
        fabInsert = findViewById(R.id.floatingActionButton);
        recyclerView = findViewById(R.id.rvMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);
    }

    private void addSampleMovies() {
        movies.add(new Movie(
                "Inception",
                new GregorianCalendar(2010, Calendar.JULY, 16).getTime(),
                "Sci-Fi",
                160000000,
                148,
                4.5f,
                true,
                "PG-13",
                false,
                "https://example.com/posters/inception.jpg"));

        movies.add(new Movie(
                "Toy Story",
                new GregorianCalendar(1995, Calendar.NOVEMBER, 22).getTime(),
                "Animation",
                30000000,
                81,
                4f,
                true,
                "G",
                false,
                "https://example.com/posters/toy-story.jpg"));

        movies.add(new Movie(
                "The Matrix",
                new GregorianCalendar(1999, Calendar.MARCH, 31).getTime(),
                "Action",
                63000000,
                136,
                5f,
                false,
                "R",
                true,
                "https://example.com/posters/the-matrix.jpg"));
    }

    @Override
    public void onMovieClick(Movie movie, int position) {
        Intent intent = new Intent(MainActivity.this, ItemActivity.class);
        intent.putExtra(MOVIE_EXTRA, movies.get(position));
        intent.putExtra(POSITION_EXTRA, position);
        launcher.launch(intent);
    }
}