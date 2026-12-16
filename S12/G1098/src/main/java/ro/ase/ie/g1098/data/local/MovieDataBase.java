package ro.ase.ie.g1098.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import ro.ase.ie.g1098.model.Movie;

@Database(version = 1, entities = {Movie.class}, exportSchema = false)
@TypeConverters(Convertors.class)

public abstract class MovieDataBase extends RoomDatabase {
   private static final String dbName = "movies.db";
   private volatile static MovieDataBase instance;

   private MovieDAO movieDAO;

   public MovieDAO getMovieDAO() {
       return movieDAO;
   }
   public static MovieDataBase getInstance(Context context) {
       if(instance == null) {
           //create instance
           synchronized (MovieDataBase.class) {
               if(instance == null) {
                   instance = Room.databaseBuilder(context, MovieDataBase.class, dbName).build();
               }
           }
       }
       return instance;
   }
}
