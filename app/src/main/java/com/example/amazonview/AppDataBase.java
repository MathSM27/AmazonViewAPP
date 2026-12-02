package com.example.amazonview;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
@Database(
        entities = {Regiao.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDataBase extends RoomDatabase {
    private static volatile AppDataBase INSTANCIA;
    public abstract RegiaoDao RegiaoDao();
    public static AppDataBase getDatabase(Context context){
        if(INSTANCIA == null){
            synchronized (AppDataBase.class){
                if(INSTANCIA == null){
                    INSTANCIA = Room.databaseBuilder(
                            context.getApplicationContext(),AppDataBase.class,"agenda.db"
                    ).build();
                }
            }
        }
        return INSTANCIA;
    }
}