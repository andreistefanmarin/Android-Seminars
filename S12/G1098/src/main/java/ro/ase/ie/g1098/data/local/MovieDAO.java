package ro.ase.ie.g1098.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import java.util.ArrayList;

import ro.ase.ie.g1098.model.Movie;

@Dao

public class MovieDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    public long[] insertAll(ArrayList<Movie> movieArray) {
        return null;
        //IMPLEMENT A METHOD IN ROOM
        //MAKE AN ASYNC COMMUNICATION
    }

}
