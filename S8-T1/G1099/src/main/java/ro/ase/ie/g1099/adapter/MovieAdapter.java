package ro.ase.ie.g1099.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import ro.ase.ie.g1099.R;
import ro.ase.ie.g1099.model.Movie;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    /** Optional callbacks so the activity can react to taps. */
    public interface OnMovieListener {
        void onMovieClick(Movie movie, int position);
    }

    private final List<Movie> movies;
    private final OnMovieListener listener;   // may be null

    private static final SimpleDateFormat YEAR = new SimpleDateFormat("yyyy", Locale.US);
    private static final SimpleDateFormat FULL_DATE = new SimpleDateFormat("dd/MM/yyyy", Locale.US);

    public MovieAdapter(List<Movie> movies, OnMovieListener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.movie_item, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder h, int position) {
        Movie m = movies.get(position);

        h.title.setText(m.getTitle());

        String year = (m.getRelease() != null) ? YEAR.format(m.getRelease()) : "—";
        h.subtitle.setText(m.getGenre() + " · " + year);
        h.rating.setRating(m.getRating());
        h.ratingValue.setText(String.format(Locale.US, "%.1f", m.getRating()));
        h.facts.setText(m.getDuration() + " min  · " + formatBudget(m.getBudget()));
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    // ---- helpers ----

    private String formatBudget(double budget) {
        if (budget >= 1_000_000)   return String.format(Locale.US, "$%.0fM", budget / 1_000_000);
        if (budget >= 1_000)       return String.format(Locale.US, "$%.0fK", budget / 1_000);
        return String.format(Locale.US, "$%.0f", budget);
    }

    class MovieViewHolder extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView title;
        final TextView subtitle;
        final RatingBar rating;
        final TextView ratingValue;
        final TextView facts;
        final Chip chipApproval;
        final Chip chipWatched;
        final Chip chipWatchlist;

        MovieViewHolder(@NonNull View v) {
            super(v);
            poster       = v.findViewById(R.id.moviePoster);
            title        = v.findViewById(R.id.movieTitle);
            subtitle     = v.findViewById(R.id.movieSubtitle);
            rating       = v.findViewById(R.id.movieRating);
            ratingValue  = v.findViewById(R.id.movieRatingValue);
            facts        = v.findViewById(R.id.movieFacts);
            chipApproval = v.findViewById(R.id.chipApproval);
            chipWatched  = v.findViewById(R.id.chipWatched);
            chipWatchlist= v.findViewById(R.id.chipWatchlist);

            v.setOnClickListener(click -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onMovieClick(movies.get(pos), pos);
                }
            });

            v.setOnLongClickListener(longClickView -> {
                int pos = getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return false;
                Movie currentMovie = movies.get(pos);

                PopupMenu popup = new PopupMenu(v.getContext(), v);
                popup.getMenu().add("Share");
                popup.getMenu().add("Duplicate");

                popup.setOnMenuItemClickListener(item -> {
                    if ("Share".equals(item.getTitle())) {
                        Intent sendIntent = new Intent(Intent.ACTION_SEND);
                        sendIntent.setType("text/plain");

                        String releaseStr = (currentMovie.getRelease() != null)
                                ? FULL_DATE.format(currentMovie.getRelease())
                                : "N/A";

                        String shareText = "Title: " + currentMovie.getTitle() +
                                "\nGenre: " + currentMovie.getGenre() +
                                "\nRelease: " + releaseStr +
                                "\nRating: " + currentMovie.getRating();
                        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);

                        v.getContext().startActivity(Intent.createChooser(sendIntent, "Share movie via..."));
                        return true;

                    } else if ("Duplicate".equals(item.getTitle())) {
                        Movie copy = new Movie(
                                currentMovie.getTitle() + " - copy",
                                currentMovie.getRelease(),
                                currentMovie.getGenre(),
                                currentMovie.getBudget(),
                                currentMovie.getDuration(),
                                currentMovie.getRating(),
                                currentMovie.isWatched(),
                                currentMovie.getApproval(),
                                currentMovie.isOnWatchlist(),
                                currentMovie.getPosterUrl()
                        );

                        movies.add(pos + 1, copy);
                        notifyItemInserted(pos + 1);
                        return true;
                    }
                    return false;
                });

                popup.show();
                return true;
            });
        }
    }
}