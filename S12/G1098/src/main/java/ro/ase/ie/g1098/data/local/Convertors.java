package ro.ase.ie.g1098.data.local;

import androidx.room.TypeConverter;

import java.util.Date;

public class Convertors {
    @TypeConverter
    public Long dateToLong(Date date) {
        return (date==null) ? null : date.getTime();
    }
    @TypeConverter
    public Date longToDate(Long timeStamp) {
       return (timeStamp==null) ? null : new Date(timeStamp);
    }
}
